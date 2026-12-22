package io.github.heatwaveqc.tyr.library.discovery;

import io.netty.buffer.Unpooled;
import io.netty.util.DefaultAttributeMap;
import java.util.*;
import java.util.function.Function;
import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static io.github.heatwaveqc.tyr.library.discovery.MachineDisplay.Slot;

class MachineDiscoveryTest {
    private static final ResourceLocation STATION = ResourceLocation.parse("minecraft:cauldron");
    private static final ResourceLocation SOURCE = ResourceLocation.parse("example:materials/hot");

    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static MachineDisplay sample() {
        var retained = new Slot(new FluidStack(Fluids.WATER, 1000), List.of(Component.literal("Retained")));
        var paid = new Slot(new FluidStack(Fluids.LAVA, 250), List.of(Component.literal("External")));
        ItemStack result = new ItemStack(Items.STONE);
        result.set(DataComponents.CUSTOM_NAME, Component.literal("Sample"));
        return new MachineDisplay(SOURCE, List.of(retained), List.of(paid), List.of(
            new Slot(result, List.of(Component.translatable("example.normal"))),
            new Slot(new ItemStack(Items.COBBLESTONE), List.of(Component.literal("1/800")))));
    }

    @Test void nativeCodecRetainsRolesComponentsAndNotesWithoutViewerClasses() {
        var pages = new MachinePages(STATION, List.of(sample()));
        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(),
            RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY), ConnectionType.NEOFORGE);
        try {
            MachineDiscovery.Sync.CODEC.encode(buf, new MachineDiscovery.Sync(List.of(pages)));
            var received = MachineDiscovery.Sync.CODEC.decode(buf).pages().getFirst();
            assertFalse(buf.isReadable());
            assertEquals(STATION, received.station());
            var row = received.rows().getFirst();
            assertEquals(SOURCE, row.source());
            assertEquals(Fluids.WATER, row.retained().getFirst().fluid().getFluid());
            assertEquals(250, row.consumed().getFirst().fluid().getAmount());
            assertEquals("Sample", row.outputs().getFirst().item().getHoverName().getString());
            assertEquals("1/800", row.outputs().getLast().notes().getFirst().getString());
            assertEquals(pages.displayId(sample()), received.displayId(row));
            assertTrue(received.displayId(row).getPath().startsWith("/"));
        } finally { buf.release(); }
    }

    @Test void playerAndReloadSnapshotsAreIsolated() {
        var first = new DefaultAttributeMap();
        var second = new DefaultAttributeMap();
        var sync = new MachineDiscovery.Sync(List.of(new MachinePages(STATION, List.of(sample()))));
        MachineDiscovery.replace(first, sync);
        assertTrue(MachineDiscovery.pages(second).isEmpty());
        assertEquals(1, MachineDiscovery.pages(first).size());
        MachineDiscovery.replace(first, new MachineDiscovery.Sync(List.of()));
        assertTrue(MachineDiscovery.pages(first).isEmpty());
    }

    @Test void invalidSourceDoesNotShadowAnotherProvider() {
        var sources = new LinkedHashMap<ResourceLocation, Function<ServerPlayer, List<MachineDisplay>>>();
        sources.put(ResourceLocation.parse("minecraft:anvil"), player -> List.of(sample(), sample()));
        sources.put(ResourceLocation.parse("minecraft:furnace"), player -> List.of());
        sources.put(ResourceLocation.parse("absent:device"), player -> List.of(sample()));
        sources.put(STATION, player -> List.of(sample()));
        var snapshot = MachineDiscovery.collect(sources, null);
        assertEquals(List.of(STATION), snapshot.pages().stream().map(MachinePages::station).toList());
    }

    @Test void nativeStacksAreSnapshotsAndRecipeIdentityIsScoped() {
        var stack = new ItemStack(Items.COAL, 2);
        var slot = new Slot(stack, List.of());
        stack.shrink(1);
        slot.item().shrink(1);
        assertEquals(2, slot.item().getCount());
        var row = sample();
        row.retained().getFirst().fluid().shrink(250);
        assertEquals(1000, row.retained().getFirst().fluid().getAmount());
        var a = new MachinePages(STATION, List.of(row));
        var b = new MachinePages(ResourceLocation.parse("minecraft:furnace"), List.of(row));
        assertNotEquals(a.displayId(row), b.displayId(row));
        assertThrows(UnsupportedOperationException.class, () -> a.rows().clear());
    }

    @Test void rejectAmbiguousSlotsAndImpossibleGrids() {
        var row = sample();
        assertThrows(IllegalArgumentException.class, () -> new Slot(ItemStack.EMPTY, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Slot(new ItemStack(Items.COAL),
            new FluidStack(Fluids.WATER, 1), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new MachinePages(STATION, List.of(row, row)));
        assertThrows(IllegalArgumentException.class, () -> new MachineDisplay(SOURCE, List.of(), List.of(), row.outputs()));
        assertThrows(IllegalArgumentException.class, () -> new MachineDisplay(SOURCE, row.retained(),
            Collections.nCopies(6, row.consumed().getFirst()), row.outputs()));
        assertThrows(IllegalArgumentException.class, () -> new MachineDisplay(SOURCE, row.retained(), List.of(), List.of()));
    }
}
