package io.github.heatwaveqc.tyr.library.combat;

import io.github.heatwaveqc.tyr.library.compat.OptionalReflection;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Internal bridge from the two verified Mahou boundary operations to the actual hurt arguments. */
public final class MahouDrainLife {
    private static final DrainLifeScope<LivingEntity, DamageSource> SCOPE = new DrainLifeScope<>();

    private MahouDrainLife() {}

    public static void attack(Object boundary, LivingEntity victim, LivingEntity caster,
                              boolean fallback, Runnable original) {
        boolean verified = victim.level() instanceof ServerLevel level && level.getServer().isSameThread()
            && boundary instanceof BlockEntity tile && tile.getLevel() == level && !tile.isRemoved()
            && caster instanceof ServerPlayer player
            && player.getUUID().equals(OptionalReflection.call(tile, "getCasterUUID"));
        SCOPE.attack(victim, verified ? caster : null, fallback, original);
    }

    public static boolean hurt(LivingEntity victim, DamageSource source, LivingEntity caster,
                               Supplier<Boolean> original) {
        return SCOPE.hurt(victim, caster, source, source.is(DamageTypes.MAGIC), source.is(DamageTypes.GENERIC), original);
    }

    static ServerPlayer owner(LivingEntity victim, DamageSource source) {
        return SCOPE.owner(victim, source) instanceof ServerPlayer player ? player : null;
    }
}
