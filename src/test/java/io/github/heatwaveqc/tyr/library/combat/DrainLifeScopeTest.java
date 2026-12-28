package io.github.heatwaveqc.tyr.library.combat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DrainLifeScopeTest {
    private final DrainLifeScope<Object, Object> scope = new DrainLifeScope<>();
    private final Object victim = new Object(), alice = new Object(), bob = new Object(), source = new Object();

    @Test void onlyTheFirstMatchingTerminalHitHasAnOwnerEvenIfDamageIsVetoed() {
        for (boolean fallback : new boolean[]{false, true}) {
            scope.attack(victim, alice, fallback, () -> {
                assertNull(scope.owner(victim, source));
                assertFalse(scope.hurt(victim, alice, source, !fallback, fallback, () -> {
                    assertSame(alice, scope.owner(victim, source));
                    assertNull(scope.owner(new Object(), source));
                    assertNull(scope.owner(victim, new Object()));
                    return false;
                }));
                assertNull(scope.owner(victim, source));
                scope.hurt(victim, alice, source, !fallback, fallback, this::unattributed);
            });
            assertNull(scope.owner(victim, source));
        }
    }

    @Test void nestedOwnersAndUnresolvedDamageNeverBorrowTheOuterHit() {
        scope.attack(victim, alice, false, () -> scope.hurt(victim, alice, source, true, false, () -> {
            scope.hurt(victim, alice, source, true, false, this::unattributed);
            scope.attack(victim, null, false, () -> scope.hurt(victim, alice, source, true, false, this::unattributed));
            assertThrows(IllegalStateException.class, () -> scope.attack(victim, bob, true, () ->
                scope.hurt(victim, bob, source, false, true, () -> {
                    assertSame(bob, scope.owner(victim, source));
                    throw new IllegalStateException();
                })));
            assertSame(alice, scope.owner(victim, source));
            return true;
        }));
        assertNull(scope.owner(victim, source));
    }

    @Test void wrongCasterVictimOrDamageKindCannotEstablishCredit() {
        scope.attack(victim, alice, false, () -> scope.hurt(victim, bob, source, true, false, this::unattributed));
        scope.attack(victim, alice, true, () -> scope.hurt(victim, alice, source, true, false, this::unattributed));
        scope.attack(victim, alice, false, () -> scope.hurt(victim, alice, source, false, true, this::unattributed));
        Object other = new Object();
        scope.attack(victim, alice, false, () -> scope.hurt(other, alice, source, true, false, () -> {
            assertNull(scope.owner(other, source));
            return unattributed();
        }));
    }

    private boolean unattributed() {
        assertNull(scope.owner(victim, source));
        return true;
    }
}
