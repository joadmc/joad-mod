# Mod architecture
- BackRenderPolicy owns cape/glider exclusivity; vanilla layer mixins apply it only to managed avatars (the local player, or remote players whose cosmetics arrived via SyncPayload) so players without Joad data remain untouched.
- Multiplayer: client sends EquipPayload (category -> id) when equipment changes; server (JoadNetwork) relays SyncPayload to other modded clients. RemoteCosmetics.lookup(entityId) is the single source for what to draw on any avatar.
- Item/category/rarity/crate names go through Tr with keys in assets/joad/lang; add es_es and en_us keys for every new cosmetic.
- Releases: the workflow reads `version` from gradle.properties and publishes tag v<version> with RELEASE_NOTES.md as body; bump both for each release.
- Capture elytra rotations before deferred submission; reuse cape materials for the glider without changing flight mechanics.
- Clothing was removed in v2.0.0. Hats live in the HATS category; new models go in ExtraModels (wings, capes, hats, spells, auras) and ExtraPets. CosmeticsConfig moves saved items to their current category. The Divine Crate is DIVINE-only (CatalogTest). BackRenderPolicy.wingDepth keeps wings outside cape and chest armor.
- Cover price and back ownership rules in src/clientTest; run clientTest before shipping changes.
- Divine/Unique armor, hats, accessories, pets, auras and spells are Blockbench models in assets/joad/bbmodels/divine, drawn by DivineModels with the shared atlas in textures/cosmetics/divine. Root group names pick the anchor (head, body, right_arm, left_arm, right_leg, left_leg, root, pet). Regenerate them with tools/blockbench_divine/build.py; editable copies live in blockbench/divine.
