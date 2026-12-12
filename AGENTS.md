# Mod architecture
- BackRenderPolicy owns cape/glider exclusivity; vanilla layer mixins apply it only to managed avatars (the local player, or remote players whose cosmetics arrived via SyncPayload) so players without Joad data remain untouched.
- Multiplayer: client sends EquipPayload (category -> id) when equipment changes; server (JoadNetwork) relays SyncPayload to other modded clients. RemoteCosmetics.lookup(entityId) is the single source for what to draw on any avatar.
- Item/category/rarity/crate names go through Tr with keys in assets/joad/lang; add es_es and en_us keys for every new cosmetic.
- Releases: the workflow reads `version` from gradle.properties and publishes tag v<version> with RELEASE_NOTES.md as body; bump both for each release.
- Capture elytra rotations before deferred submission; reuse cape materials for the glider without changing flight mechanics.
- EverydayClothes and OutfitDetails render articulated clothing; separately equipped armor takes precedence to prevent overlapping garments.
- Cover price and back ownership rules in src/clientTest; run clientTest before shipping changes.
