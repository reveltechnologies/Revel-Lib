# Changelog

All notable changes to this project will be documented in this file.

## [1.0.0.8]

### Added
- **Mod-Agnostic Core Specs**: Added `ItemResourceSpec`, `HeldBeamSpec`, `WorldEvents`, `BeamEffectSpec`, `DamageSpec`, and `HudLookContext` to replace mod-specific energy, laser, lightning, and electric APIs with reusable primitives for any mod.

### Changed
- **Item APIs**: Replaced `ItemSettings` energy/laser fields with `resource(ItemResourceSpec)` and `heldBeam(HeldBeamSpec)`, replaced `ItemModelSpec` depleted/active textures with generic `predicateTextures` (`PREDICATE_EMPTY`, `PREDICATE_ACTIVE`), replaced `WearableSettings.depletedArmorLayerTexture` with `stateTextures`, and replaced `ItemTooltipLine.energyBar` / `energyReadout` with `progressBar` / `resourceReadout`.
- **Block & World APIs**: Replaced `BlockSettings.attractsLightning` with `poiTags`, replaced `BlockBehavior.onLightningStrike` with `onWorldEvent(ResourceId, BlockEventContext)`, and replaced `WorldAccess.spawnLightning` / `spawnElectricArc` / energy-style `damageEntity` with `triggerWorldEffect`, `spawnBeamEffect`, and `damageEntity(int, DamageSpec)`.
- **HUD Overlay API**: Unified `HudOverlayProvider` into a single `evaluate(HudLookContext)` method and renamed `HudOverlaySpec` warning/alert fields to `triggerActive`, `triggerSound`, `triggerSoundId`, `triggerVolume`, and `triggerPitch`.

### Removed
- Removed `LaserBeamSpec` (replaced by `HeldBeamSpec`).

## [1.0.0.7]

### Added
- **Dynamic Segmented Item Tooltips**: Added `ItemTooltipLine` (with `energyBar(stored, capacity, barWidth)` and `energyReadout(stored, capacity)` helpers), `ItemTooltipProvider`, and `ItemSettings.Builder.tooltipProvider(...)` for rendering live color-coded `[||||||||||||||||||||||||||||||]` energy bars and numeric readouts on rechargeable items.
- **Waterlogging & Neighbor Connection Flags**: Added `waterloggable(boolean)` / `waterloggable()` and `connectableByNeighbors(boolean)` on `BlockSettings.Builder` (allowing non-solid/holographic blocks to support waterlogging and prevent other blocks like fences, walls, and panes from attaching to them).
- **Directional Redstone Output**: Added `RedstoneOutputProvider` and `BlockSettings.Builder.redstoneOutput(...)` for blocks that emit sided redstone signals (`0..15`).
- **Electric Damage, Arcs & Entity Queries**: Added `Vec3.subtract(Vec3)`, `EntitySnapshot`, `WorldAccess.findLivingEntities(min, max)`, `WorldAccess.damageEntity(entityId, damageType, amount, flashColorRgb)` (supporting custom electric-blue hurt flashes), and `WorldAccess.spawnElectricArc(from, to, colorRgb, width, durationTicks)`.

## [1.0.0.6]

### Added
- **Multi-index Block Tinting**: Added `BlockTintProvider` (`(BlockStateSnapshot, int tintIndex)`) overload on `BlockSettings.Builder.tintProvider(...)` for independently tinting multiple parts of a single block model.
- **Sided Redstone & Wire Connections**: Added `BlockSettings.Builder.redstoneConnectSides(...)`, `BlockConnectionSpec.NeighborPredicate` (`connectsTo((neighborId, neighborState, side) -> ...)`), `WorldAccess.getRedstoneSignal(pos, side)`, and `Direction.clockWise()` / `Direction.counterClockWise()`.
- **Machine Inventories, UI Slots & Smelting Recipes**: Added `ItemStackData`, `ItemInventory` capability (`revel_lib:item_inventory`), `SlotWidget` (`input(...)`, `output(...)`), `ScreenSettings.Builder.showPlayerInventory(...)`, `SmeltingRecipeResult`, and `WorldAccess.findSmeltingRecipe(itemId)`.
- **State-Variant Textures**: Added `BlockbenchModelSpec.Builder.stateTexture(propertyName, propertyValue, textureId)` and `BlockbenchModelSpec.partModelId(blockId, partName, stateValue)` with full `AutoResourceGenerator` synthesis of facing × state blockstate variants, per-state block and dynamic part models, unified texture aliases, and `.png.mcmeta` animation metadata aliasing.
- **Zero-JSON Standard Block & Item Shortcuts**: Added `ORIENTABLE`, `SLAB`, `STAIRS`, `WALL`, `FENCE`, `PANE`, and `CARPET` templates plus `withStateTexture(...)` / `withStateTextures(...)` on `BlockModelSpec`; added `cubeAll`, `orientable`, `slabModel`, `stairsModel`, `wallModel`, `fenceModel`, `paneModel`, `carpetModel`, `crossModel`, and `surfaceWireModel` shortcuts on `BlockSettings.Builder`; added `flatIcon(itemId)` and `handheldIcon(itemId)` shortcuts on `ItemSettings.Builder`; extended `AutoResourceGenerator` to synthesize all matching blockstates, models, item models, and unified texture aliases.
- **HUD Overlay & Wireframe API** (`com.reveltechnologies.revel_lib.api.hud`): Added `HudOverlaySpec` (title, bars, lines, through-wall wireframe highlights, ambient/alert sound cues), `HudOverlayProvider` (with `ItemStackData` and `headItem` overloads), and `RegistryService.registerHudOverlay(...)`.
- **Rechargeable Items & In-World Rendering**: Added `DataTag` metadata support to `ItemStackData`, `ItemSettings.Builder.maxEnergy(long)`, `ItemModelSpec.withDepletedTexture(ResourceId)` (generating `revel_lib:depleted` item overrides & unified texture aliases), held-item access/replacement on `BlockUseContext`, and `RenderCommand.item(itemId, transform)`.
- **Wearable Equipment**: Added `EquipmentSlot`, `WearableSettings` (slot, emissive/translucent armor layer texture, optional depleted texture, defense, toughness, optional `accessorySlot` for Curios/Trinkets compatibility, and optional animated worn armor layers via `WearableSettings.Builder.animated(frameCount, frameTimeTicks)` for vertical-strip `64×(32*N)` textures), `ItemSettings.Builder.wearable(...)`, unified armor-layer texture aliasing in `AutoResourceGenerator`, and `AutoResourceGenerator.generateItemData(...)` to auto-synthesize dual-version `1.20.1` (`data/<ns>/tags/items/<slot>.json`) and `1.21.1` (`data/<ns>/tags/item/<slot>.json`) Curios and Fabric Trinkets item tags from `WearableSettings.accessorySlot(...)`.
- **Lightning, Explosions & Registry Checks**: Added `WorldAccess.isBlockRegistered(ResourceId)`, `WorldAccess.removeBlock(BlockPos)`, `WorldAccess.spawnLightning(BlockPos, boolean)`, `WorldAccess.explode(BlockPos, float, boolean, boolean)`, `BlockBehavior.onLightningStrike(BlockEventContext)`, and `BlockSettings.Builder.attractsLightning(...)` (for vanilla-style 128-block lightning rod POI redirection).
- **Hologram & Armor Rendering**: Added `RenderCommand.translucentGlowingModel(...)`, `RenderCommand.armorPiece(...)` (`Kind.ARMOR_PIECE`), and `WorldAccess.getArmorSlot(ResourceId)`.
- **Comparator Output API**: Added `ComparatorOutputProvider`, `BlockSettings.Builder.comparatorOutput(...)`, and `WorldAccess.updateComparatorOutput(BlockPos)` for dynamic `0..15` analog redstone comparator outputs.
- **Kinetic Compatibility**: Added `com.reveltechnologies.revel_lib.api.compat.KineticOutput` (`revel_lib:kinetic_output`) and `KineticInput` (`revel_lib:kinetic_input`) capabilities for optional Create SU/RPM and cogwheel integration.
- **Fuel, Screen Opening & Scaled Icons**: Added `WorldAccess.getFuelBurnTime(ResourceId)`, `WorldAccess.openScreen(ResourceId, BlockPos)`, `ItemIconWidget.scaled(...)`, and `ButtonWidget.colored(...)` for dynamic variant UIs, directional routing UIs, and fuel generators.
- **Laser Beam & Active Item APIs**: Added `LaserBeamSpec` (including `projectOtherHandBlock(boolean)` for multiplayer holographic ghost-block previews), `ItemSettings.Builder.laserBeam(...)`, `ItemModelSpec.withActiveTexture(...)` (generating `revel_lib:active` item overrides & unified texture aliases), `ItemTickContext`, `ItemBehavior.onInventoryTick(...)`, and `ItemUseContext.setHeldItem(...)`.
- **Zero-JSON Custom Item Tags & Dual-Version Recipes**: Added `ItemSettings.Builder.addTag(...)` / `addTags(...)` / `itemTags(...)`, `RecipeSpec` (`SHAPELESS` and `SHAPED`), `RegistryService.registerRecipe(RecipeSpec)`, and `AutoResourceGenerator.generateRecipeData(...)` so mods can declare item tags and crafting recipes once in Java and auto-synthesize both `1.20.1` (`tags/items/`, `recipes/` with `"item"`) and `1.21.1` (`tags/item/`, `recipe/` with `"id"`) JSON files.
- **Crafting Energy Cost**: Added `ItemSettings.Builder.craftEnergyCost(long)` and `ItemSettings.craftEnergyCost()` for rechargeable items/tools that stay in the crafting grid and drain energy instead of being consumed.
- **Dynamic Crafting Recipes**: Added `DynamicRecipeHandler` and `RecipeSpec.dynamic(ResourceId, DynamicRecipeHandler)` (`RecipeSpec.Type.DYNAMIC`) for crafting recipes whose output and remaining items depend on item metadata in the grid.
- **Smelting, Blasting & Ore Worldgen**: Added `RecipeSpec.smelting(...)` / `RecipeSpec.blasting(...)` (dual-version `1.20.1` string result and `1.21.1` `{"id": ...}` result), `OreGenerationSpec`, `RegistryService.registerOreGeneration(...)`, and `AutoResourceGenerator.generateOreWorldgenData(...)`.
- **Optional & Nested Item Tag Specs**: Added `ItemTagSpec`, `RegistryService.registerItemTag(...)`, and `AutoResourceGenerator.generateItemTagData(...)` supporting nested `#tag` references and `required: false` optional entries for cross-mod `#c:*` / `#forge:*` compatibility.
- **Recipe Viewer (JEI / REI / EMI) Display APIs**: Added `DynamicRecipeHandler.DisplayExample` / `getDisplayExamples()`, `RecipeViewerInfoSpec`, and `RegistryService.registerRecipeViewerInfo(...)` so dynamic crafting recipes and machine charging workflows appear in JEI-style recipe viewers with concrete input/output metadata and indicator tooltips.

### Changed
- **Unified Asset Folder Naming**: Replaced the `assets/<modid>/revel/` folder convention with vanilla-like `assets/<modid>/blocks/` (for blocks) and `assets/<modid>/items/` (for items and wearables) across `BlockbenchModelSpec`, `ItemModelSpec`, and `AutoResourceGenerator`.

## [1.0.0.5]

### Added
- **Unified Single-Folder Assets & Auto-Resources** (`com.reveltechnologies.revel_lib.api.resource`):
  - `BlockbenchModelSpec`: Reference a single Blockbench `.json` + `.png` pair in `assets/<modid>/revel/`, with optional group splitting (`baseGroup`, `partGroup`) for `BlockEntityRenderer` and automatic blockstate & item model synthesis.
  - `BlockLootSpec`: Declarative block drops (`dropSelf()`, `dropItem(...)`, `none()`, `custom(...)`) on `BlockSettings` (`loot(...)`, `dropsSelf()`, `dropsItem(...)`, `dropsNothing()`) with smart defaults (e.g. `placedByItem` automatically drops that item).
  - `AutoResourceGenerator`: Pure-Java synthesizer generating blockstates, split/sanitized Blockbench models, surface-wire multiparts, item models, zero-copy unified PNG texture aliases, and dual `1.20.1`/`1.21.1` loot tables.
- **`BlockModelSpec`**: Added `BlockModelSpec.blockbench(BlockbenchModelSpec)` and `BlockModelSpec.surfaceWire()`.
- **`ItemModelSpec`**: Added `unifiedGenerated(ResourceId)` and `unifiedHandheld(ResourceId)` helpers for single-folder `assets/<modid>/revel/` item textures.

## [1.0.0.4]

### Added
- **`BlockSettings`**: Added `lightLevelProvider(ToIntFunction<BlockStateSnapshot>)` for dynamic per-state light emission, `tintProvider(ToIntFunction<BlockStateSnapshot>)` for dynamic per-state RGB tinting, and `placedByItem(ResourceId)` to bind an existing/vanilla item to place a custom block.
- **`WorldAccess`**: Added `getBlockState(BlockPos)` and `setBlockStateProperty(BlockPos, BlockStateProperty<T>, T)` for reading and updating custom block state properties.

## [1.0.0.3]

### Added
- **Core API types**: `ResourceId`, `BlockPos`, `Vec3`, `Direction`, and `InteractionResult`.
- **Blocks API** (`com.reveltechnologies.revel_lib.api.block`): `BlockSettings` builder, `VoxelBox`, `BlockShape`, `BlockModelSpec`, `BlockRenderLayer`, `BlockSoundGroup` (vanilla presets + custom sound groups), `MiningTool`, `MiningTier`, `PushReaction`, `BlockBehavior`, `BlockUseContext`, and `BlockEventContext`.
- **Items & Creative Tabs API** (`com.reveltechnologies.revel_lib.api.item`): `ItemSettings` builder (durability, rarity, food, fuel, craft remainder, use animation/duration, glint, tooltips, models, sounds, particles, behavior), `FoodProperties`, `StatusEffectSpec`, `ItemModelSpec`, `ItemRarity`, `UseAnimation`, `ItemBehavior`, `ItemUseContext`, `CreativeTabSettings` (explicit item ordering, `before`/`after` anchoring, search bar, custom background, tab placement), and `CreativeTabEntry`.
- **Media API** (`com.reveltechnologies.revel_lib.api.media`): `SoundEventSettings`, `ParticleSettings`, and `ParticleSpawnSpec`.
- **World, Persistence & Block Entities** (`...api.world`, `...api.data`, `...api.blockentity`): `WorldAccess` (time, weather, sky/sun angle, light, redstone, block solidity/opacity, generic raycasting & line-of-sight checks via `RayFilter`/`RayHitResult`, sided capabilities, connected block graph traversal), `DataTag`, `BlockEntityInstance`, and `BlockEntityTypeSettings`.
- **Dynamic Rendering, Block States & Connections** (`...api.render`, `...api.block`): `BlockEntityRenderer`, `RenderCommand`, `PartTransform`, `BlockStateProperty`, `BlockStateSnapshot`, `BlockShapeProvider`, and `BlockConnectionSpec` (`SURFACE_WIRE` / `PIPE_3D`).
- **UI & Networking** (`...api.ui`, `...api.network`): `ScreenHandler`, `ScreenSettings`, `UiWidget` (`LabelWidget`, `ProgressBarWidget`, `ButtonWidget`, `PanelWidget`, `ItemIconWidget`), `NetworkService`, and `PacketHandler`.
- **RegistryService**: Added `registerBlock`, `registerBlockEntity`, `registerScreen`, `registerSound`, `registerParticle`, `registerCreativeTab`, and `addToCreativeTab` methods (with `ResourceId` overloads).

## [1.0.0.2]

### Changed
- Sync GitHub Releases from `CHANGELOG.md` with Full Changelog compare links and package/project links.

## [1.0.0.1]

### Changed
- Test package publish with automated `CHANGELOG.md` description and links.

## [1.0.0]

### Added
- Initial `common-api` starter classes: `RevelLibMod`, `ItemSettings`, and `RegistryService` (`ServiceLoader` bridge).
- Gradle `java-library` and `maven-publish` configuration for GitHub Packages.
- `update.json` for version tracking.
