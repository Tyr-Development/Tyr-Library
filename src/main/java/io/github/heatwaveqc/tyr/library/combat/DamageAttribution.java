package io.github.heatwaveqc.tyr.library.combat;

import io.github.heatwaveqc.tyr.library.compat.NeoForgeProviderVersions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.common.util.FakePlayer;

/**
 * Evidence for this server damage call only. The player is null for fake and unknown causes.
 * Consumers decide eligibility, actual harm and settlement. Never retain this across events.
 */
public record DamageAttribution(Kind kind, ServerPlayer player) {
    public enum Kind { DIRECT, INDIRECT, PROJECTILE, ARS_SUMMON, MAHOU_DRAIN_LIFE, FAKE_PLAYER, UNKNOWN }

    private static final DamageAttribution UNKNOWN = new DamageAttribution(Kind.UNKNOWN, null);
    private static final DamageAttribution FAKE = new DamageAttribution(Kind.FAKE_PLAYER, null);

    public static DamageAttribution resolve(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level) || !level.getServer().isSameThread()) return UNKNOWN;
        Entity cause = source.getEntity();
        Entity direct = source.getDirectEntity();
        if (cause instanceof ServerPlayer player) {
            Kind kind = direct == player ? Kind.DIRECT : direct instanceof Projectile ? Kind.PROJECTILE : Kind.INDIRECT;
            return identify(level, player, kind);
        }
        if (cause == null && direct == null) {
            return identify(level, MahouDrainLife.owner(victim, source), Kind.MAHOU_DRAIN_LIFE);
        }
        if (cause == null && direct instanceof ServerPlayer player) {
            return identify(level, player, Kind.DIRECT);
        }
        // Only the immediate projectile owner may fill an absent cause. No recursive owner walk.
        if (direct instanceof Projectile projectile && (cause == null || cause == direct)) {
            if (projectile.getOwner() instanceof ServerPlayer player) {
                return identify(level, player, Kind.PROJECTILE);
            }
            return UNKNOWN;
        }
        if (cause instanceof OwnableEntity summon && isArsSummon(cause)) {
            var id = summon.getOwnerUUID();
            if (id != null && !id.equals(cause.getUUID())) {
                return identify(level, level.getServer().getPlayerList().getPlayer(id), Kind.ARS_SUMMON);
            }
        }
        return UNKNOWN;
    }

    private static boolean isArsSummon(Entity entity) {
        return switch (entity.getClass().getName()) {
            case "com.hollingsworth.arsnouveau.common.entity.SummonWolf",
                 "com.hollingsworth.arsnouveau.common.entity.SummonSkeleton" ->
                NeoForgeProviderVersions.runtime().exact("ars_nouveau", "5.14.0");
            default -> false;
        };
    }

    private static DamageAttribution identify(ServerLevel level, ServerPlayer player, Kind kind) {
        if (player instanceof FakePlayer) return FAKE;
        if (player == null || level.getServer().getPlayerList().getPlayer(player.getUUID()) != player) return UNKNOWN;
        return new DamageAttribution(kind, player);
    }
}
