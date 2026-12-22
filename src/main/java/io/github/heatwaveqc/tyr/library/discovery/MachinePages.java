package io.github.heatwaveqc.tyr.library.discovery;

import java.util.List;
import java.util.Objects;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/** Viewer category for a registered workstation item, with stable, category-local source identities. */
public record MachinePages(ResourceLocation station, List<MachineDisplay> rows) {
    public static final int MAX_ROWS = 512;
    static final StreamCodec<RegistryFriendlyByteBuf, MachinePages> CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, MachinePages::station,
        MachineDisplay.CODEC.apply(ByteBufCodecs.list(MAX_ROWS)), MachinePages::rows, MachinePages::new);

    public MachinePages {
        Objects.requireNonNull(station);
        rows = List.copyOf(rows);
        if (rows.size() > MAX_ROWS || rows.stream().map(MachineDisplay::source).distinct().count() != rows.size())
            throw new IllegalArgumentException("Oversized or duplicate machine displays for " + station);
    }

    public ResourceLocation category() { return station.withPrefix("machine/"); }
    public ResourceLocation displayId(MachineDisplay row) {
        return ResourceLocation.fromNamespaceAndPath(station.getNamespace(), "/machine/" + station.getPath().length() + "/"
            + station.getPath() + "/" + row.source().getNamespace() + "/" + row.source().getPath());
    }
}
