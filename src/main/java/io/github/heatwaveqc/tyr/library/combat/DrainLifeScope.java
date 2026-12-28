package io.github.heatwaveqc.tyr.library.combat;

import io.github.heatwaveqc.tyr.library.scope.InvocationScope;
import java.util.function.Supplier;

/** Bind one boundary invocation to its terminal hurt. A nested call hides even an identical outer hit. */
final class DrainLifeScope<E, S> {
    private static final class Frame<E, S> {
        final E victim, owner;
        final boolean fallback;
        boolean used;
        S source;

        Frame(E victim, E owner, boolean fallback) {
            this.victim = victim;
            this.owner = owner;
            this.fallback = fallback;
        }
    }

    private final InvocationScope<Frame<E, S>> current = new InvocationScope<>();

    void attack(E victim, E verifiedCaster, boolean fallback, Runnable action) {
        current.run(new Frame<>(victim, verifiedCaster, fallback), action);
    }

    boolean hurt(E victim, E caster, S source, boolean magic, boolean generic, Supplier<Boolean> action) {
        var frame = current.current();
        if (frame == null) return action.get();
        S outer = frame.source;
        boolean matches = !frame.used && frame.victim == victim && frame.owner == caster
            && (frame.fallback ? generic : magic);
        frame.used = true;
        frame.source = matches ? source : null;
        try {
            return action.get();
        } finally {
            frame.source = outer;
        }
    }

    E owner(E victim, S source) {
        var frame = current.current();
        return frame != null && frame.victim == victim && source != null && frame.source == source
            ? frame.owner : null;
    }
}
