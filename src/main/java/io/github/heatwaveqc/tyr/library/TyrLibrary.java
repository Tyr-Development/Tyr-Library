package io.github.heatwaveqc.tyr.library;
import net.neoforged.fml.common.Mod;
import io.github.heatwaveqc.tyr.library.discovery.MachineDiscovery;
import net.neoforged.bus.api.IEventBus;
@Mod(TyrLibrary.ID)
public final class TyrLibrary {
    public static final String ID = "tyr_library";
    public TyrLibrary(IEventBus bus) { MachineDiscovery.install(bus); }
}
