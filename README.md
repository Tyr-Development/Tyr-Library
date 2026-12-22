# Tyr Library

**By heatwaveqc, ChatGPT, and the Tyr Library contributors.**

Original Tyr software is licensed under [MIT](LICENSE), subject to applicable third-party rights and [notices](THIRD_PARTY_NOTICES.md). License selection does not authorize distribution; release gates and consumer cutover remain separate.
Minecraft 1.21.1, NeoForge 21.1.265, Java 21. Source version 0.3.0, mod ID tyr_library. See [verified releases](https://github.com/heatwaveqc/Tyr-Library/releases) for available immutable binaries; source version does not imply publication.
Owner approved common library architecture in standards issue #8, Nov 30 2026.
Owner decision Dec 1: Tyr-Library is the canonical independent source repository (history-preserving import from standards `libraries/tyr-library` completed in #1/#3). It is an independently versioned and built Minecraft mod, not a runtime dependency on the governance documents or other standards tools. Consumer adoption and distribution require their own reviewed artifact and acceptance gates.

## Migration priority
Coordinate with [Tyr-Progression #1](https://github.com/heatwaveqc/Tyr-Progression/issues/1) and #4: import/refactor in destination repositories rather than finish embedded refactors then migrate again. Extract shared infrastructure only with concrete consumer evidence, narrow contracts and compatibility tests. Preserve existing discoverability APIs; never depend on Progression or other consuming mods. TMM retains its installed implementation until reviewed, versioned artifacts and authorized QA/cutover. No new runtime or publishing authority.

## First capability: viewer discoverability
* Public content: use PublicItems.populate in an owned creative tab displayItems callback; pass mod namespace, mod-owned deferred item holders (including block items), explicit visibility predicate, and valid representative stack factory. No JEI/EMI per-item registration. Never feed the entire global registry.
* Standard vanilla recipe types: native viewers discover them; no adapter needed.
* Special crafting: implement DiscoverableCraftingRecipe in the authoritative recipe class. Supply bounded, valid concrete sample grids only, not duplicate result definitions. The library scans the live recipe manager at each viewer registration, checks matches, derives assemble and remaining items from native methods, and exposes display-only pages. Samples are pure client-safe projections of already known content; gated recipes must return no samples until eligible. Never read arbitrary remote/player state, mutate gameplay, or run side-effectful recipe callbacks for discovery.
* One optional @JeiPlugin and @EmiEntrypoint for the entire family. Native EMI takes precedence when installed (including JEI/EMI coexistence or JEI bridge) to avoid duplicate pages. The standalone JEI-only case has its own adapter. Custom display category, no recipe-transfer handler; EMI recipe tree disabled. No synthetic server recipes. Rebuild on viewer recipe reload, no durable client cache. If a visibility predicate changes outside reload, consumer must arrange appropriate viewer reindex; dynamic progression refresh is not implemented yet.
### Machine pages

Call `MachineDiscovery.register(workstationItemId, player -> rows)` once in the consumer mod constructor. Use a registered block item or item as the workstation. Derive rows from the authoritative loaded definitions visible to this player. Return an empty list when disabled. Keep the callback pure and inexpensive. A visibility change outside login or datapack reload needs a new synchronization and viewer reindex.

Each `MachineDisplay` has a stable source ID, retained catalysts, consumed inputs and possible outputs. A `MachineDisplay.Slot` holds one native item or fluid stack plus up to 16 tooltip lines. Preserve stack components and fluid amounts. Use notes for costs, weights and harvest conditions without changing search identity. Only list mandatory costs as consumed inputs. Include all possible products and explain mutually exclusive outcomes. The two 3×2 grids allow up to six combined inputs and six outputs. Each of at most 32 workstations can publish up to 512 distinct sources. Keep snapshots small enough for the native play payload.

The server sends a full optional snapshot to supported connections before vanilla recipe sync. Replacement also clears disabled pages. The two client adapters use the connection's snapshot and mark the workstation and retained entries as catalysts. The pages are informational and provide no transfer or recipe-tree automation. Native crafting remains independent.

## Adoption
Consumer declares tyr_library dependency only when versioned artifact published/approved. Compile against matching version; do not shade a second copy. For BloodCuisineRecipe, sample one verified ordinary full blood bottle and each bounded valid finished food representative (both classes/serializers handled by same class), keep actual matching/assembly/return rules, do not synthesize partial/special blood. Existing #450 writer owns implementation, #823 viewer stack owner owns pack integration. No integration or release here.

## Verification
Gradle 8.14.3, JDK21: gradle check jar (module-only, no game launch). Pinned compile-only Modrinth version IDs JEI iv3KiVkE (19.64.0.455) and EMI 5sIPA1To (1.1.24). Full JARs not bundled. CI must establish API compilation; source inspections alone are not compilation. Runtime matrix: no viewers/server, JEI-only, EMI-only, both, TMRV, reload, hidden state, valid component stack, recipe source IDs and no duplicates. Publish only independently reviewed immutable versions after applicable rights and artifact checks. Consumers pin a reviewed source commit and matching versioned artifact; never build from a floating main reference.

## Ecosystem class discovery

The [central class index](https://github.com/heatwaveqc/Tyr-Library/blob/catalog/docs/CLASS-INDEX.md) is generated on the dedicated catalog branch from tracked main Java sources and verified immutable module releases, including Library itself. The [shared catalog contract](https://github.com/heatwaveqc/Tyr-Development-Standards/blob/main/docs/class-catalog.md) defines scope, freshness, source links and reuse checks. Catalog refresh runs every three hours, manually or after successful Library release verification; it does not create a binary or change dependency versions. Missing/stale coverage requires targeted source inspection.
