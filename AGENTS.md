# Mod architecture
- BackRenderPolicy owns cape/glider exclusivity; vanilla layer mixins apply it only to the local avatar so other players remain untouched.
- Capture elytra rotations before deferred submission; reuse cape materials for the glider without changing flight mechanics.
- EverydayClothes and OutfitDetails render articulated clothing; separately equipped armor takes precedence to prevent overlapping garments.
- Cover price and back ownership rules in src/clientTest; run clientTest before shipping changes.
