package io.github.heatwaveqc.tyr.library.discovery;

import com.mojang.logging.LogUtils;
import io.github.heatwaveqc.tyr.library.TyrLibrary;
import io.github.heatwaveqc.tyr.library.registry.RegistrationCatalog;
import io.netty.util.AttributeKey;
import io.netty.util.AttributeMap;
import java.util.*;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Publishes server-approved pages before vanilla recipe sync, scoped to the receiving connection. */
public final class MachineDiscovery {
    private static final int MAX_STATIONS = 32;
    private static final RegistrationCatalog<ResourceLocation, Function<ServerPlayer, List<MachineDisplay>>> SOURCES =
        new RegistrationCatalog<>();
    private static final AttributeKey<List<MachinePages>> PAGES = AttributeKey.valueOf("tyr_library:machine_pages");
    private MachineDiscovery() {}

    /** Call once per workstation during mod construction. Return only rows visible to this player, or none. */
    public static synchronized void register(ResourceLocation station, Function<ServerPlayer, List<MachineDisplay>> source) {
        if (SOURCES.snapshot().size() >= MAX_STATIONS) throw new IllegalStateException("Too many workstations");
        SOURCES.register(station, source);
    }

    public static void install(IEventBus bus) {
        bus.addListener((RegisterPayloadHandlersEvent event) ->
            event.registrar("1").optional().playToClient(Sync.TYPE, Sync.CODEC,
                (sync, context) -> replace(context.connection().channel(), sync)));
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> {
            var sources = new TreeMap<>(SOURCES.snapshot());
            if (sources.isEmpty()) return;
            event.getRelevantPlayers().filter(player -> NetworkRegistry.hasChannel(player.connection, Sync.TYPE.id()))
                .forEach(player -> PacketDistributor.sendToPlayer(player, collect(sources, player)));
        });
    }

    static Sync collect(Map<ResourceLocation, Function<ServerPlayer, List<MachineDisplay>>> sources, ServerPlayer player) {
        var pages = new ArrayList<MachinePages>();
        sources.forEach((id, provider) -> {
            try {
                if (BuiltInRegistries.ITEM.get(id) == Items.AIR) return;
                var group = new MachinePages(id, provider.apply(player));
                if (!group.rows().isEmpty()) pages.add(group);
            } catch (RuntimeException | LinkageError error) {
                LogUtils.getLogger().warn("Skipping invalid machine pages for {}", id, error);
            }
        });
        return new Sync(pages);
    }

    static void replace(AttributeMap channel, Sync sync) {
        channel.attr(PAGES).set(sync.pages());
    }

    public static List<MachinePages> pages(AttributeMap channel) {
        return Objects.requireNonNullElse(channel.attr(PAGES).get(), List.of());
    }

    /** An empty snapshot clears the last visible category on reload. */
    record Sync(List<MachinePages> pages) implements CustomPacketPayload {
        static final Type<Sync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TyrLibrary.ID, "machine_pages"));
        static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC =
            MachinePages.CODEC.apply(ByteBufCodecs.list(MAX_STATIONS)).map(Sync::new, Sync::pages);
        Sync { pages = List.copyOf(pages); }
        @Override public Type<Sync> type() { return TYPE; }
    }
}
