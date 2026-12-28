<p align="center">
  <a name="revel-wiki-banner"><img src="https://raw.githubusercontent.com/reveltechnologies/Revel-Lib/common-api/docs/images/revel_wiki_banner.png" alt="Revel Wiki" width="460" /></a>
</p>

# Revel Lib Documentation

**Revel Lib** is a cross-loader Minecraft library mod by Revel Technologies providing a unified, domain-agnostic Java API (`common-api`) that runs across **Forge**, **NeoForge**, and **Fabric** without loader-specific code in your common module.

> **New to Revel Lib?** Start with [Getting Started](Getting-Started) or jump right in with the ready-to-build [revel-lib-mod-template](https://github.com/reveltechnologies/revel-lib-mod-template) (includes example items, block/block entity, recipes, and `./gradlew runclient` support).

---

### [1.0.1.3] Additions (`Home.md` Quick Links)

| Goal | Go To |
| :--- | :--- |
| Attach AI, alliance, mount, or visual profiles to existing entities | [Entities & Villagers](Entities-and-Villagers#entity-controllers--profiles) |
| Register custom entity screens (`EntityScreenHandler`, tabs, models) | [UI & Screens](UI-and-Screens#entity-screens-entityscreenhandler) |
| Register entity tags (`EntityTagSpec`) or dynamic JEI info | [Recipes, Tags, Advancements & Worldgen](Recipes-Tags-Advancements-and-Worldgen#entity-tags-entitytagspec) |

### What Are You Trying to Build?

| Goal | Go To |
| :--- | :--- |
| Set up Gradle, `RevelLibMod`, `RegistryService`, or launch a dev client | [Getting Started](Getting-Started) |
| Add TOML configs or custom slash commands | [Configuration & Commands](Configuration-and-Commands) |
| Register blocks with custom hitboxes, states, redstone, or mining tiers | [Custom Blocks](Custom-Blocks) |
| Register items, tools, armor/wearables, food, tooltips, or held beams | [Custom Items](Custom-Items) |
| Create sorted creative tabs or add items to vanilla tabs | [Creative Tabs](Creative-Tabs) |
| Build machines with NBT data, inventories, or custom animated renderers | [Block Entities & Rendering](Block-Entities-and-Rendering) |
| Expose sided capabilities, surface wires, 3D pipes, or graph traversal | [Capabilities & Wires](Capabilities-and-Wires) |
| Add custom fluids, fluid tanks, kinetic compat, or JEI/REI info | [Fluids & Compat](Fluids-and-Compat) |
| Register custom entities, AI goals, spawns, villagers, or trades | [Entities & Villagers](Entities-and-Villagers) |
| Create status effects, potions, or custom enchantments | [Effects, Potions & Enchantments](Effects-Potions-and-Enchantments) |
| Listen to server, world, player, block, entity, or loot events | [Events](Events) |
| Query blocks, time, weather, light, raycasts, or deal custom damage | [World & Raycasting](World-and-Raycasting) |
| Build menus, screens, interactive widgets, or custom network packets | [UI & Screens](UI-and-Screens) |
| Draw look-at HUD overlays, wireframes, or bind custom keys | [HUD & Client Input](HUD-and-Client-Input) |
| Register sounds, particles, particle bursts, or laser/beam effects | [Sounds & Particles](Sounds-and-Particles) |
| Use single-folder Blockbench assets, loot specs, or auto-generated JSON | [Unified Assets](Unified-Assets) |
| Register recipes, tags, advancements, or ore world generation | [Recipes, Tags, Advancements & Worldgen](Recipes-Tags-Advancements-and-Worldgen) |

---

## Documentation Index

### Start Here
- [Getting Started](Getting-Started) — Gradle setup, `RevelLibMod` entrypoint, complete `RegistryService` reference, core types (`ResourceId`, `BlockPos`, `Vec3`, `Direction`, `InteractionResult`, `PlatformInfo`, `DataTag`), running a loader client, and `buildCommon`.
- [Configuration & Commands](Configuration-and-Commands) — `ConfigService`, `ConfigSpec`, `ConfigSide`, `ConfigValue`, `CommandSpec`, `CommandArgType`, and `CommandContext`.

### Core Content
- [Custom Blocks](Custom-Blocks) — `BlockSettings`, `BlockBehavior`, custom hitboxes (`BlockShape`, `VoxelBox`), models/textures (`BlockModelSpec`), render layers, sound groups, mining tools/tiers, block state properties, tinting, redstone, and comparator outputs.
- [Custom Items](Custom-Items) — `ItemSettings`, `ItemBehavior`, durability, rarity, food & status effects, fuel, tools & tiers, wearables, models, tooltips, held beams, and usage hooks.
- [Creative Tabs](Creative-Tabs) — `CreativeTabSettings`, `CreativeTabEntry`, explicit sort order, `BEFORE`/`AFTER` anchoring, visibility, and adding entries to vanilla tabs.

### Gameplay Systems
- [Block Entities & Rendering](Block-Entities-and-Rendering) — `BlockEntityInstance`, `BlockEntityTypeSettings`, `DataTag` persistence/sync, `ItemInventory`, and `BlockEntityRenderer` (`PartTransform`, `RenderCommand`).
- [Capabilities & Wires](Capabilities-and-Wires) — Sided capabilities, `ItemInventory`, `FluidStorage`, `BlockConnectionSpec` (`SURFACE_WIRE` / `PIPE_3D`), and `findConnectedBlocks`.
- [Fluids & Compat](Fluids-and-Compat) — `FluidSettings`, `FluidStackData`, `FluidStorage`, `KineticInput`, `KineticOutput`, and `RecipeViewerInfoSpec`.
- [Entities & Villagers](Entities-and-Villagers) — `EntitySettings`, `EntityBehavior`, `EntityAttributes`, `EntityCategory`, `EntityGoalSpec`, `EntitySpawnRule`, `EntityAllianceSpec`, `MobAiProfile`, `MountControlProfile`, `EntityVisualProfile`, `EntityTypeSummary`, `VillagerProfessionSpec`, and `VillagerTradeSpec`.
- [Effects, Potions & Enchantments](Effects-Potions-and-Enchantments) — `StatusEffectSettings`, `StatusEffectBehavior`, `EffectCategory`, `AttributeModifierSpec`, `PotionSettings`, `EnchantmentSettings`, `EnchantmentBehavior`, and `EnchantmentTarget`.
- [Events](Events) — `EventBus`, `EventResult`, `EventSubscription`, `CancellableEvent`, and all gameplay, lifecycle, entity, explosion, and client events (`EntityInteractEvent`, `EntityTargetEvent`, `EntityMountEvent`, `MountModeChangeEvent`, `EntityRemoveEvent`, `ExplosionDetonateEvent`, `ClientChatReceiveEvent`, `ClientInteractionEvent`, and more).
- [World & Raycasting](World-and-Raycasting) — `WorldAccess`, `PlayerAccess`, `EntityAccess`, `EntitySnapshot`, `DamageSpec`, `SmeltingRecipeResult`, `WorldEvents`, `RayFilter`, `RayHitResult`, `isAngleClear`, and `isDirectionClear`.

### Client, UI & Media
- [UI & Screens](UI-and-Screens) — `ScreenHandler`, `EntityScreenHandler`, `ScreenSettings`, `UiWidget` (including `TabButtonWidget`, `EntityRenderWidget`, and enhanced `SliderWidget` / `ToggleWidget` / `SlotWidget`), `NetworkService`, and `PacketHandler`.
- [HUD & Client Input](HUD-and-Client-Input) — `HudOverlaySpec`, `HudOverlayProvider`, `HudLookContext`, `ClientService`, `KeyMappingSpec` (keyboard & mouse), and `KeyCodes`.
- [Sounds & Particles](Sounds-and-Particles) — `SoundEventSettings`, `ParticleSettings`, `ParticleSpawnSpec`, and `BeamEffectSpec`.

### Resources & Worldgen
- [Unified Assets](Unified-Assets) — Single-folder `assets/<modid>/revel/` Blockbench models & PNGs (`BlockbenchModelSpec`), `BlockModelSpec.surfaceWire()`, declarative `BlockLootSpec`, and `AutoResourceGenerator`.
- [Recipes, Tags, Advancements & Worldgen](Recipes-Tags-Advancements-and-Worldgen) — `RecipeSpec`, `DynamicRecipeHandler`, `BlockTagSpec`, `ItemTagSpec`, `EntityTagSpec`, `AdvancementSpec`, and `OreGenerationSpec`.

---

## Architecture Overview

1. **Common Module (`common-api`)** — Your mod implements `RevelLibMod` and registers content exclusively through `RegistryService.INSTANCE`, `EventBus.INSTANCE`, `ConfigService.INSTANCE`, `NetworkService.INSTANCE`, and `ClientService.INSTANCE`.
2. **ServiceLoader Bridge** — Each loader adapter (**Forge**, **NeoForge**, **Fabric**) provides platform implementations loaded automatically at runtime via Java `ServiceLoader`.
3. **Auto-Generated Resources** — Declarative specs (`BlockModelSpec`, `BlockbenchModelSpec`, `BlockLootSpec`, `RecipeSpec`, tags, advancements, ore generation) remove repetitive hand-written JSON across versions and loaders.

---

## Links

- **Modrinth:** [modrinth.com/mod/revel-lib](https://modrinth.com/mod/revel-lib)
- **CurseForge:** [curseforge.com/minecraft/mc-mods/revel-lib](https://www.curseforge.com/minecraft/mc-mods/revel-lib)
- **Mod Template:** [reveltechnologies/revel-lib-mod-template](https://github.com/reveltechnologies/revel-lib-mod-template)
- **Packages:** [GitHub Packages](https://github.com/reveltechnologies/Revel-Lib/packages/3471382)
- **Source:** [GitHub Repository](https://github.com/reveltechnologies/Revel-Lib)
- **Issues:** [GitHub Issues](https://github.com/reveltechnologies/Revel-Lib/issues)
- **Discord:** [Join our Discord](https://discord.gg/WE4vFTRwcV)
