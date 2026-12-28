package io.github.heatwaveqc.tyr.library.mixin;

import io.github.heatwaveqc.tyr.library.compat.NeoForgeProviderVersions;
import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Install the verified pair only when no legacy donor owns these same call sites. */
public final class MahouMixinPlugin implements IMixinConfigPlugin {
    private static final String DONOR = "io/github/heatwaveqc/tyr/progression/mxp/mixin/";
    private boolean enabled;

    @Override public void onLoad(String mixinPackage) {
        var mods = LoadingModList.get();
        enabled = mods != null && NeoForgeProviderVersions.early().exact("mahoutsukai", "1.21.1-v1.36.31")
            && mods.findResource(DONOR + "MahouBoundaryDamageMixin.class") == null
            && mods.findResource(DONOR + "MahouTerminalDamageMixin.class") == null;
    }

    @Override public boolean shouldApplyMixin(String target, String mixin) { return enabled; }
    @Override public String getRefMapperConfig() { return null; }
    @Override public List<String> getMixins() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
