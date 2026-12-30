# Changelog

All notable changes to this project will be documented in this file.

## [1.0.1.6] - 2026-12-30

### Added
- **Player-Targeted `openScreen` Overloads (`common-api` & `1.21.1-neoforge`)**: Added `PlayerAccess.openScreen(ResourceId, BlockPos)` and `WorldAccess.openScreen(PlayerAccess, ResourceId, BlockPos)` so mods can open block container screens for the exact interacting player instead of falling back to `getNearestPlayer(...)`.

## [1.0.1.5] - 2026-12-29

### Added
- **Zero-Conversion Native Inventory Backing (`common-api` & `1.21.1-neoforge`)**: Added `ItemInventory.getNativeInventory()` and `ItemInventory.mapToNativeSlot(int)`. When backed by a NeoForge `IItemHandler`, `RevelContainerMenu` now reads, extracts, inserts, validates, and quick-stacks native `ItemStack` instances directly without `ItemStackData` round-trips—eliminating modded item data loss and resets.
- **Create-Style Native `InventorySummary` Grouping (`1.21.1-neoforge`)**: Replaced partial client slot-hiding with Create's exact `InventorySummary` / `BigItemStack` grouping algorithm over NeoForge's native `IItemHandler` (bucketing by `Item`, matching via `ItemStack.isSameItemSameComponents`, keeping container stacks legal `<= maxStackSize`, and sending full-vault totals via `revel_summary_counts` on the initial `openMenu` packet with zero `64` flash). Fixed Shift+Drag client desync by routing machine slots through `slotClicked`, and made single-stack Shift+Click opt-in via `revel_single_stack_quick_move`.
- **Generic `onSlotClick(SlotClickContext)` Hook (`common-api` & `1.21.1-neoforge`)**: Added `SlotClickType`, `SlotClickContext`, and default `onSlotClick(SlotClickContext)` on `ScreenHandler` and `EntityScreenHandler` (returning `false` by default for standard vanilla behavior), exposing lossless native slot actions (`takeToCursor`, `moveSlotToPlayer`, `depositCursor`, `depositPlayerSlot`, `dropFromSlot`, `swapWithHotbar`).
- **Typed `ScreenOptions` & Lifecycle Hooks (`common-api` & `1.21.1-neoforge`)**: Added `ScreenOptions` (vanilla-by-default builder replacing undocumented magic keys), `ProgressBarWidget.Style` (`DEFAULT`, `FLAT`, `FURNACE_ARROW`, `FURNACE_FLAME`), and default `getScreenOptions`, `onOpen`, `onClose`, and `canInteract` hooks on `ScreenHandler` and `EntityScreenHandler`. Made Shift+Double-Click (`revel_shift_double_click`) and Shift+Drag (`revel_shift_drag`) strictly opt-in.
- **Open Per-Mod Config, Item & Mount Customization (`common-api` & `1.21.1-neoforge`)**:
  - `ConfigService`: added `setAutoConfigScreenEnabled` / `isAutoConfigScreenEnabled` so mods can opt out of automatic `RevelConfigScreen` registration.
  - `ConfigSpec`: added custom `fileName(...)`, entry `label(...)`, and `sectionLabel(...)` support; `NeoForgeConfigService.save` now fires registered reload listeners immediately.
  - `ItemSettings`: added opt-in `suppressReequipAnimation(boolean)` (default `false` = vanilla re-equip animation).
  - `MountControlProfile`: added configurable `stepHeight(float)` (`<= 0` leaves vanilla step height untouched) and `doubleTapWindowMs(int)`.

## [1.0.1.4] - 2026-12-28

### Added
- **Section Comments in `ConfigSpec` (`common-api`)**: Added `sectionComments()`, `sectionComment(String)`, and `Builder.push(String, String)` (plus `.comment(...).push(...)` support) so config sections can carry hover tooltips.
- **Scrollable & Labeled `RevelConfigScreen` (`1.21.1-neoforge`)**: Replaced the fixed config list with a scissor-clipped scrollable viewport (mouse wheel and draggable `6px` scrollbar), responsive row width (`200–280px`), click protection outside viewport bounds, scroll preservation on toggle, section button tooltips, labeled `EditBox` rows with hover tooltips, and comma-separated `List<?>` editing.

### Fixed
- **Client Layout Flag Merging & 3D Slot Positioning (`1.21.1-neoforge`)**: `RevelContainerMenu` now merges client-only visual/layout keys on top of server sync data during construction and `applySyncedData`, `RevelContainerScreen.rebuildSettings` preserves server-synced metadata, `renderBg` honors custom `revel_player_inv_y` / `revel_hotbar_y` for 3D player slots, and `revel_bulk_slot_clicks` refreshes and syncs slots after taking items.

## [1.0.1.3] - 2026-12-28

### Added
- **Generic Entity AI, Alliance, Mount & Visual Profiles (`common-api`)**:
  - Added `EntityAccess` (extending entity access with `EquipmentSlot.BODY`, `getCustomData` / `setCustomData`, `saveNbt`, `isHumanoidArmorUser`, `supportsBodyArmor`, `supportsHands`, `supportsChestStorage`, `setVanillaSaddled`, `isVanillaChested` / `setVanillaChested`, `resetTemporaryCombatState`, `clearEffects`, `setInvulnerableTicks`, `playAmbientSound()`, and `setAllianceSpec` / `setAiProfile` / `setMountProfile` / `setVisualProfile`).
  - Added `EntityAllianceSpec` (owner and allied player protection, owner/ally friendly-fire prevention, hostile targeting suppression, and sleep-blocking opt-out), `MobAiProfile` (`MovementMode`, `CombatStance`, follow/teleport/anchor parameters, ranged preference, ally defense, retaliation), `MountControlProfile` (`WALK` / `FLIGHT` / `SWIM` steering with `allowModeSwitch` walk-to-flight toggling and `flyVerticalSpeeds(ascent, descent)`), `EntityVisualProfile` (boss bar hiding, sitting pose forcing, tinted accessory straps, glint, custom eye overlays), and `EntityTypeSummary`.
- **Generic Entity, Explosion & Client Events (`common-api`)**:
  - Added `EntityInteractEvent`, `EntityTargetEvent`, `EntityMountEvent`, `MountModeChangeEvent`, `EntityRemoveEvent`, `ExplosionDetonateEvent`, `ClientChatReceiveEvent`, and `ClientInteractionEvent`.
  - Added backwards-compatible `EntityAccess` / attacker overloads on `LivingDamageEvent`, `LivingDeathEvent`, and `EntitySpawnEvent`.
- **Entity Screens & Enhanced Widgets (`common-api`)**:
  - Added `EntityScreenHandler`, `TabButtonWidget`, and `EntityRenderWidget`.
  - Enhanced `SlotWidget` (`withEmptySprite`, `withActive`), `SliderWidget` (`withPrecision`, `withUnit`, `withTooltip`, `withVisible`), `ToggleWidget` (`withTooltip`, `withEnabled`), `ButtonWidget` (`withEnabled`), and `revel_hide_player_inv` sync toggle.
- **Gravity Blocks, Entity Tags, Commands, Keys & World Helpers (`common-api`)**:
  - Added `EntityTagSpec` + `RegistryService.registerEntityTag` + `AutoResourceGenerator.generateEntityTagData` (dual `entity_types/` and `entity_type/` generation).
  - Added `BlockSettings.Builder#fallingBlock(boolean)`, `BlockBehavior#onAttack(BlockEventContext)`, `CommandArgType` (`VEC3`, `ENTITY_TYPE`, `DATA_TAG`), `KeyCodes` mouse button constants + `KeyMappingSpec.mouse`, `RegistryService.registerDynamicRecipeViewerInfo`, and helpers on `WorldAccess`, `PlayerAccess`, and `ClientService`.
- **NeoForge `1.21.1` Runtime (`1.0.1.3.1`)**:
  - Added `RevelEntityManager` (direct O(1) `RevelEntityStateHolder` entity caching via `RevelEntityMixin`, persistent `PersistentData["revel_lib"]` storage, `ClassValue<MethodHandle>` external owner lookup, summoned minion/projectile root-owner alliance propagation, native sitting pose sync for Tamable/Fox/Panda/Camel, visual state packet sync).
  - Added `RevelMobAiController` (Brain-mob sit locking, flying `MoveControl` steering across follow/wander/anchor/combat, exponential path-failure backoff for large mobs, native/modded attack goal respect, freshness checks on retaliation/owner-assist targeting).
  - Added `RevelMountController` & `RevelPlayerMixin` (double-tap Space Walk ↔ Flight, `NoGravity` save/restore, configurable ascent/descent speeds, smooth airborne/underwater Sneak descent without mid-air dismount, clamped ground/swim speeds, rider + mount fall-damage protection, clean `stepUp` restore).
  - Added `RevelFallingBlock`, `EntityAccessoryRenderLayer`, `RevelBossBarAccessor`, `RevelJeiPlugin`, `revel_glint` foil support, Illager sitting pose support, 1.21.1 atlas/horse slot sprite rendering without double-drawing custom backgrounds, `ClientChatReceiveEvent` action-bar overlay detection, gray/key-aware `RevelItem` tooltips, and supporting NeoForge mixins (`RevelWitherBossMixin` suppresses side-head unsolicited targeting and `destroyBlocksTick`).
- **Generic Item Component Round-Trip & Container UX**:
  - Added structural `DataTag.equals` / `hashCode` and list-safe `ItemStackData.copyTag` (delegating to `DataTag.copy()`).
  - Added backwards-compatible `ItemInventory.insertDirect(ItemStackData, boolean)` and `ItemInventory.containsMatching(ItemStackData)` default hooks for virtual, paginated, or aggregated inventories.
  - Preserved full lossless 1.21.1 `ItemStack` `DataComponentPatch` serialization (enchantments, stored enchantments, durability, custom names, potions, shulker contents, modded components, and `CUSTOM_DATA` mutation compatibility) in `NeoForgeTypeConverters`.
  - Added generic `RevelContainerMenu` / `RevelContainerScreen` opt-in sync keys (`revel_direct_deposit`, `revel_deposit_matching_action`, `revel_custom_slot_textures`, `revel_inv_label_y`, `revel_bottom_margin`), automatic recipe-viewer (EMI/JEI) bottom-margin `topPos` clearance, search box right-click clear and outside-click unfocus, and per-player `playerUuid` targeting in screen actions.

## [1.0.1.2] - 2026-12-27

### Added
- **Mods-Menu Config Screen**: Added automatic `RevelConfigScreen` registration via `IConfigScreenFactory` for mods registering a Revel Lib `ConfigSpec` that do not already define their own config screen (supports booleans, enums, numbers, strings, tooltips, Reset Defaults, section submenus, `[when:key=VALUE]` conditional entry visibility, and saving). Categorizes entries into `Client`, `Common`, and `Server` tabs, restricting `Server` configs to singleplayer worlds and disabling `Common` editing while connected to multiplayer servers.
- **Large Stacked Slot Support & Opt-In Container UI Controls**: Allowed container slots backed by `ItemInventory` with `getMaxStackSize > 64` to hold combined counts above 64, safely taking half a standard stack on right-click, up to one standard stack to cursor on middle-click (`CLONE`), and dropping one standard stack on `Ctrl+Q`. Added generic opt-in `DataTag` sync keys for custom containers while keeping default vanilla behavior for existing mods:
  - `revel_single_item_take`: left-click takes `1`, middle-click takes a full stack.
  - `revel_slot_bounce`: plays a subtle click bounce animation on machine slots.
  - `revel_scrollbar_x` / `y` / `w` / `h` / `revel_scrollbar_action`: enables mouse scrollbar hit-testing and dragging for the given bounds.
  - `revel_count_font_texture` (plus UV/step/height/suffix parameters): renders compact counts (`K`/`M`/`B`) using a custom bitmap font texture.
  - `revel_recipe_viewer_sync`: enables reflective JEI/EMI search synchronization (fallback `jeiSync`) across all 4 sync modes (`both`, `from viewer`, `to viewer`, `none`).
  - `revel_player_inv_x` / `revel_inv_label_color`: overrides the player inventory X offset and inventory label color.
  - `revel_panel_bezel` / `revel_slot_style` (`light_3d` / `dark_3d`) / `revel_flat_progress_bar` (`revel_progress_bg_rgb`, `revel_progress_border_rgb`): enables crisp 2px vanilla panel bezels, 3D recessed slots, and flat outlined progress bars.
  - `revel_bulk_slot_clicks`: enables left-click take stack, right-click take `1`, and click-with-cursor deposit into machine slots.
  - `revel_compact_slot_counts`: draws compact scaled count text (`k`/`M`) in the bottom-right corner of machine slots.
- **Color, Scale, Truncation & Translation Prefixes**: Added generic color/style prefixes (`white:`, `gray:`, `dark_gray:`, `red:`, `gold:`, `green:`, `underline:`, `#RRGGBB:`) for tooltips and action-bar messages, plus `scale:<float>:` and `maxw:<int>:` prefixes on `LabelWidget` text.

### Changed
- **Backwards-Compatible Default Behavior**: Existing Revel Lib mods keep vanilla left-click slot behavior, default item count rendering, and their own `IConfigScreenFactory` if registered.

### Fixed
- **In-Place Stack Merge Data Loss**: Added a live `ItemStack[]` cache with dirty writeback in `RevelInventoryContainer.setChanged()` so vanilla `safeInsert`/`moveItemStackTo` in-place mutations are persisted back to `ItemInventory` instead of disappearing when stacking above `64`.

## [1.0.1.1] - 2026-12-27

### Added
- **`TextureWidget`**: Added `TextureWidget` (UV region blitting from any mod's textures) with optional `tintRgb` and `withTint(int)` support for custom-styled and accent-tinted UIs.
- **`ButtonWidget` Tooltips**: Added optional `tooltip` field and `withTooltip(String)` helper with multi-line and `"key:"` translation key support; empty-label buttons render as transparent icon hit-targets with hover highlight.
- **Custom Screen Inventory & Scrolling**: Added `ScreenHandler.onMouseScroll(WorldAccess, BlockPos, double)` and `ScreenHandler.getInventory(WorldAccess, BlockPos)` default hooks so screens can bind interactive slots to non-`RevelBlockEntity` blocks.
- **Translatable Labels**: Added `"key:"` translation key prefix support in `LabelWidget` rendering (`Component.translatable(...)`).
- **Container Visuals & QoL**: Added compact bitmap count font rendering, click bounce animation, optional single-item left-click take, mouse scrollbar drag handling, and Shift+drag quick-move across slots.
- **Author Metadata**: Added `Revel Technologies` to `build.gradle` POM developers and `neoforge.mods.toml`.

### Changed
- **Container Layout**: Centered player inventory X offset and computed dynamic Y positions (`height - 82` / `height - 24`) so custom-sized screens align cleanly.
- **Custom Backgrounds**: Skipped default vanilla panel/slot drawing when custom `bg*` `TextureWidget`s are present, and made compact (`height <= 12`) text fields borderless on custom backgrounds.
- **Build Compatibility**: Switched `common-api` `build.gradle` to `options.release = 17` for JDK 17+ toolchain compatibility.

### Fixed
- **ESC Closing**: Ensured pressing `ESC` always clears focus and closes `RevelContainerScreen` cleanly.
- **Right-Click Hand Swing**: Added `InteractionResult.sidedSuccess` and hand swing animation when a `BlockInteractEvent` is cancelled.
- **Empty Screen Title**: Skipped drawing the screen title when `titleKey` is empty.

## [1.0.1.0]

### Added
- **Platform & Player APIs**: Added `PlatformInfo` (`ServiceLoader` singleton for loader name, Minecraft version, mod checks, dev/client flags, config/game paths) and `PlayerAccess`.
- **Event Bus** (`com.reveltechnologies.revel_lib.api.event`): Added `EventBus` (with in-memory default), `EventResult`, `CancellableEvent`, `EventSubscription`, `ServerLifecycleEvent`, `ServerTickEvent`, `WorldTickEvent`, `ChunkLoadEvent`, `PlayerEvent`, `BlockInteractEvent`, `BlockBreakEvent`, `BlockPlaceEvent`, `LivingDamageEvent`, `LivingDeathEvent`, `EntitySpawnEvent`, `LootTableModifyEvent`, and `ClientTickEvent`.
- **Config API** (`com.reveltechnologies.revel_lib.api.config`): Added `ConfigSide`, `ConfigValue`, `ConfigSpec` (push/pop sections, comments, boolean/int/long/double/string/list/enum entries), and `ConfigService`.
- **Commands API** (`com.reveltechnologies.revel_lib.api.command`): Added `CommandArgType`, `CommandContext`, and fluent `CommandSpec` builder.
- **Entities API** (`com.reveltechnologies.revel_lib.api.entity`): Added `EntityCategory`, `EntityAttributes`, `EntityGoalSpec`, `EntitySpawnRule`, `EntityContext`, `EntityBehavior`, and `EntitySettings`.
- **Effects & Potions API** (`com.reveltechnologies.revel_lib.api.effect`): Added `EffectCategory`, `AttributeModifierSpec`, `StatusEffectBehavior`, `StatusEffectSettings`, and `PotionSettings`.
- **Fluids API** (`com.reveltechnologies.revel_lib.api.fluid`): Added `FluidStackData`, `FluidStorage` (`revel_lib:fluid_storage`), and `FluidSettings`.
- **Enchantments API** (`com.reveltechnologies.revel_lib.api.enchantment`): Added `EnchantmentTarget`, `EnchantmentBehavior`, and `EnchantmentSettings` (plus 1.21.1 JSON generation in `AutoResourceGenerator`).
- **Client API** (`com.reveltechnologies.revel_lib.api.client`): Added `KeyCodes`, `KeyMappingSpec`, and `ClientService`.
- **Villager Trades API** (`com.reveltechnologies.revel_lib.api.trade`): Added `VillagerTradeSpec` and `VillagerProfessionSpec`.
- **Tools & Item Attributes**: Added `ToolTierSpec`, `ToolType`, `ToolSettings`, and `ItemAttributeModifier` plus `ItemSettings.Builder.tool(...)` / `addAttributeModifier(...)` and `ItemBehavior` hooks (`onAttackEntity`, `onMineBlock`, `onInteractEntity`, `onReleaseUsing`).
- **Expanded UI Widgets**: Added `TextFieldWidget`, `ToggleWidget`, `SliderWidget`, and `FluidTankWidget`, updated `UiWidget` permits, and added `ScreenHandler.onTextChanged` / `onToggleChanged` / `onSliderChanged`.
- **Block Tags, Advancements & Ore Loot**: Added `BlockTagSpec`, `AdvancementSpec`, `BlockLootSpec.Mode.DROP_ORE` (Silk Touch + Fortune), and `BlockSettings` helpers (`flammability`, `compostChance`, `strippedBlock`, `oxidizesTo`, `waxedBlock`, `addTag`, `dropsOre`).
- **More Recipe Types**: Extended `RecipeSpec` and `AutoResourceGenerator` with `SMOKING`, `CAMPFIRE_COOKING`, `STONECUTTING`, and `SMITHING_TRANSFORM`.
- **Expanded Core APIs**: Added `DataTag` UUID/BlockPos/ResourceId/list/deep `copy()` helpers, `NetworkService` player/dimension/nearby send helpers, `WorldAccess` dimension/biome/drop/entity/player/effect/velocity/saved-data/scheduled-tick helpers, `BlockBehavior` neighbor/entity/explosion/projectile hooks, and `RegistryService` registration methods for all new systems.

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
