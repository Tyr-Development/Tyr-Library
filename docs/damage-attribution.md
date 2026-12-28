# Damage attribution · Library #53

For Minecraft 1.21.1, NeoForge 21.1.265, Java 21 and official names.
Call `DamageAttribution.resolve(victim, source)` on the server thread during the actual damage call.
Use the native source for the responsible and direct entities. The result adds a kind and a nullable
online player. A fake player stays fake even if its UUID matches a connected player. A stale native
player cannot be exchanged for a new session. No proximity, last hitter or general pet traversal.

## Consumers

- [Progression #109](https://github.com/Tyr-Development/Tyr-Progression/issues/109) retains the native
  selectors, liveness, ally, creative, spectator and self checks. Ordinary practitioner credit uses
  the original native player or an exact MAHOU_DRAIN_LIFE result. Neither an empty hand nor a held
  weapon turns indirect damage into a fist or weapon hit. Hunter keeps its stricter rules and its
  own Neo Well scope. No extra settlement listener.
- [Vengeance #35](https://github.com/Tyr-Development/Traders-Vengeance/issues/35) checks actual harm
  or completed death, then applies its own crime and service rules once. Never accuse or pardon
  from FAKE_PLAYER or UNKNOWN. Do not rewrite damage, gossip, native loot credit or permissions.

Attribution alone does not mean a hit succeeded. Check actual damage, immunity and cancellation
in the consumer. Never carry the result into a later event, tick or save.

## Verified provider boundaries

- **Mahou Tsukai 1.21.1-v1.36.31** passes the caster to EffectUtil but sends ownerless magic or
  generic damage to hurt. The optional hook binds the tile's caster UUID and actual caster instance
  to the exact victim and terminal source. The scheduled resistant-target operation establishes
  its own scope. The pair stays off for unknown versions or while either legacy Progression
  hook class is present. After an immutable Library release, remove both donor hooks in the
  Progression migration and check that exactly one pair is active before consumer cutover.
- **Ars Nouveau 5.14.0** checks for a real player before summoning wolves and skeletons and sets
  their OwnableEntity UUID in AbstractEffect.summonLivingEntity. Only these verified classes
  qualify. A missing or self UUID cannot identify a player. Ordinary projectiles use the native
  cause first, then at most their immediate player owner when the cause is absent or the projectile.
- **Spell turrets** may remember the last spell setter, but shoot through a fake player.
  BasicSpellTurretTile also exposes a mutable SpellCaster capability. Neither that profile nor
  the setter alone proves who owns the device or triggered a later action. No promotion to a real
  player, including after reconfiguration, replacement or reload.

## Matched gameplay checks pending

Compare native melee and arrows, two independent casters, both Drain Life paths, offline casters,
a later fire death, canceled and zero damage, and a summoned wolf and skeleton before and after reload.
Check a normal pet and unowned, programmed, reprogrammed and replaced turrets as negative controls.
Repeat without either optional mod, with the old donor and after donor removal. Record exact
artifacts and each consumer's before/after counts, including a player in another dimension.
