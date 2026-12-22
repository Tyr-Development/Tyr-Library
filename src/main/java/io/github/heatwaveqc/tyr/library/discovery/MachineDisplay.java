package io.github.heatwaveqc.tyr.library.discovery;

import java.util.List;
import java.util.Objects;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/** One read-only process. Retained inputs are catalysts. Notes describe costs and conditional results. */
public record MachineDisplay(ResourceLocation source, List<Slot> retained, List<Slot> consumed, List<Slot> outputs) {
    public static final int MAX_SIDE = 6;
    static final StreamCodec<RegistryFriendlyByteBuf, MachineDisplay> CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, MachineDisplay::source,
        Slot.LIST, MachineDisplay::retained, Slot.LIST, MachineDisplay::consumed,
        Slot.LIST, MachineDisplay::outputs, MachineDisplay::new);

    public MachineDisplay {
        Objects.requireNonNull(source);
        retained = List.copyOf(retained);
        consumed = List.copyOf(consumed);
        outputs = List.copyOf(outputs);
        int inputs = retained.size() + consumed.size();
        if (inputs == 0 || inputs > MAX_SIDE || outputs.isEmpty() || outputs.size() > MAX_SIDE)
            throw new IllegalArgumentException("Expected 1–6 inputs and 1–6 outputs");
    }

    /** A single native item or fluid. Keep explanatory text out of searchable stack components. */
    public record Slot(ItemStack item, FluidStack fluid, List<Component> notes) {
        private static final int MAX_NOTES = 16;
        private static final StreamCodec<RegistryFriendlyByteBuf, List<Slot>> LIST = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, Slot::item, FluidStack.OPTIONAL_STREAM_CODEC, Slot::fluid,
            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_NOTES)), Slot::notes,
            Slot::new).apply(ByteBufCodecs.list(MAX_SIDE));

        public Slot {
            if (item.isEmpty() == fluid.isEmpty() || notes.size() > MAX_NOTES)
                throw new IllegalArgumentException("Expected one item or fluid and at most 16 notes");
            item = item.copy();
            fluid = fluid.copy();
            notes = copy(notes);
        }
        public Slot(ItemStack item, List<Component> notes) { this(item, FluidStack.EMPTY, notes); }
        public Slot(FluidStack fluid, List<Component> notes) { this(ItemStack.EMPTY, fluid, notes); }
        private static List<Component> copy(List<Component> lines) {
            return lines.stream().<Component>map(Component::copy).toList();
        }
        @Override public ItemStack item() { return item.copy(); }
        @Override public FluidStack fluid() { return fluid.copy(); }
        @Override public List<Component> notes() { return copy(notes); }
    }
}
