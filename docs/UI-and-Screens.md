[← Back to Wiki Home](Home)

# UI & Screens

Revel Lib provides a cross-platform screen and widget API for building live-synced block-entity GUIs alongside a lightweight custom packet layer for client/server messaging.

## On This Page

- [Quick Start](#quick-start)
- [Screens (`ScreenHandler` & `ScreenSettings`)](#screens-screenhandler--screensettings)
- [Widget Reference (`UiWidget`)](#widget-reference-uiwidget)
  - [`ButtonWidget`](#buttonwidget)
  - [`FluidTankWidget`](#fluidtankwidget)
  - [`ItemIconWidget`](#itemiconwidget)
  - [`LabelWidget`](#labelwidget)
  - [`PanelWidget`](#panelwidget)
  - [`ProgressBarWidget`](#progressbarwidget)
  - [`SliderWidget`](#sliderwidget)
  - [`SlotWidget`](#slotwidget)
  - [`TextFieldWidget`](#textfieldwidget)
  - [`TextureWidget`](#texturewidget)
  - [`ToggleWidget`](#togglewidget)
- [Networking (`NetworkService` & `PacketHandler`)](#networking-networkservice--packethandler)
- [Practical Recipes](#practical-recipes)
- [Common Pitfalls & Tips](#common-pitfalls--tips)

## Quick Start

Register a `ScreenHandler` with `RegistryService.INSTANCE.registerScreen(...)`, sync state through `DataTag`, and return a `ScreenSettings` layout built from `UiWidget` instances.

```java
import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.RegistryService;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.ui.ButtonWidget;
import com.reveltechnologies.revel_lib.api.ui.LabelWidget;
import com.reveltechnologies.revel_lib.api.ui.PanelWidget;
import com.reveltechnologies.revel_lib.api.ui.ProgressBarWidget;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenSettings;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

ResourceId screenId = ResourceId.of("mymod", "status_screen");

RegistryService.INSTANCE.registerScreen(screenId, new ScreenHandler() {
    @Override
    public void writeSyncData(WorldAccess world, BlockPos pos, DataTag out) {
        out.putInt("energy", 420);
        out.putInt("capacity", 1000);
    }

    @Override
    public ScreenSettings buildScreen(WorldAccess world, BlockPos pos, DataTag syncData) {
        int energy = syncData.getInt("energy");
        int capacity = Math.max(1, syncData.getInt("capacity"));
        float ratio = (float) energy / (float) capacity;

        return ScreenSettings.builder("screen.mymod.status")
                .size(176, 120)
                .syncIntervalTicks(5)
                .addWidget(new PanelWidget("bg", 6, 18, 164, 96, 0x222222, 0x555555))
                .addWidget(ProgressBarWidget.verticalBar(
                        "energy_bar", 14, 26, 16, 72, ratio, 0x33CC66, energy + " / " + capacity))
                .addWidget(LabelWidget.of("energy_label", 40, 32, "Energy: " + energy))
                .addWidget(ButtonWidget.of("refresh", 40, 56, 60, 20, "Refresh", "refresh"))
                .build();
    }

    @Override
    public void onButtonClick(WorldAccess world, BlockPos pos, String actionId) {
        if ("refresh".equals(actionId)) {
            world.syncBlockEntity(pos);
        }
    }
});
```

## Screens (`ScreenHandler` & `ScreenSettings`)

### `ScreenHandler`

Package: `com.reveltechnologies.revel_lib.api.ui.ScreenHandler`

Implement this interface and register it via `RegistryService.INSTANCE.registerScreen(ResourceId, ScreenHandler)` or `registerScreen(String modId, String name, ScreenHandler)`.

| Method | Signature | Description |
| --- | --- | --- |
| `buildScreen` | `ScreenSettings buildScreen(WorldAccess world, BlockPos pos, DataTag syncData)` | **Required.** Builds the screen layout and widgets from the latest synced `DataTag`. |
| `writeSyncData` | `default void writeSyncData(WorldAccess world, BlockPos pos, DataTag out)` | Populates `out` with data to sync to open screens. Default is a no-op. |
| `onButtonClick` | `default void onButtonClick(WorldAccess world, BlockPos pos, String actionId)` | Called when a `ButtonWidget` with the matching `actionId` is clicked. Default is a no-op. |
| `onTextChanged` | `default void onTextChanged(WorldAccess world, BlockPos pos, String actionId, String value)` | Called when a `TextFieldWidget` value changes. Default is a no-op. |
| `onToggleChanged` | `default void onToggleChanged(WorldAccess world, BlockPos pos, String actionId, boolean checked)` | Called when a `ToggleWidget` state changes. Default is a no-op. |
| `onSliderChanged` | `default void onSliderChanged(WorldAccess world, BlockPos pos, String actionId, double value)` | Called when a `SliderWidget` value changes. Default is a no-op. |
| `onMouseScroll` | `default void onMouseScroll(WorldAccess world, BlockPos pos, double deltaY)` | Called when the player scrolls the mouse wheel inside the screen. Default is a no-op. |
| `getInventory` | `default ItemInventory getInventory(WorldAccess world, BlockPos pos)` | Optional custom inventory backing `SlotWidget`s (useful for external blocks/multiblocks). Default returns `null`. |
| `onSlotClick` | `default boolean onSlotClick(SlotClickContext ctx)` | Optional hook to customize container slot clicks. Return `true` if handled; return `false` (default) for standard vanilla container behavior. |
| `getScreenOptions` | `default ScreenOptions getScreenOptions(WorldAccess world, BlockPos pos, DataTag syncData)` | Returns typed, vanilla-by-default layout/UX options (`ScreenOptions.vanillaDefaults()`). |
| `onOpen` | `default void onOpen(PlayerAccess player, WorldAccess world, BlockPos pos)` | Server-side callback invoked when the screen opens. |
| `onClose` | `default void onClose(PlayerAccess player, WorldAccess world, BlockPos pos)` | Server-side callback invoked when the screen closes. |
| `canInteract` | `default boolean canInteract(PlayerAccess player, WorldAccess world, BlockPos pos)` | Server-side validity check (`stillValid`). Defaults to `<= 8.0` blocks from block center. |

### `SlotClickContext` & `ScreenOptions`

- **`SlotClickContext` (`com.reveltechnologies.revel_lib.api.ui.SlotClickContext`)**: Passed to `onSlotClick` on both `ScreenHandler` and `EntityScreenHandler` with read-only context (`world`, `pos`, `player`, `slotIndex`, `isMachineSlot`, `button`, `clickType`, `hasSlotItem`, `slotCount`, `slotMaxStackSize`, `hasCursorItem`, `cursorCount`, `cursorMatchesSlot`) and lossless native actions (`takeToCursor`, `moveSlotToPlayer`, `depositCursor`, `depositPlayerSlot`, `dropFromSlot`, `swapWithHotbar`).
- **`ScreenOptions` (`com.reveltechnologies.revel_lib.api.ui.ScreenOptions`)**: Immutable builder replacing undocumented magic keys. All options default to standard vanilla Minecraft behavior (`ScreenOptions.vanillaDefaults()`), including:
  - `playerInventory(x, y, hotbarY)` / `inventoryLabel(y, colorRgb)` / `hidePlayerInventory(boolean)` / `bottomMargin(pixels)`
  - `slotStyle(SlotStyle)` (`VANILLA`, `CUSTOM_TEXTURE`, `LIGHT_3D`, `DARK_3D`) / `panelBezel(boolean)` / `flatProgressBar(bgRgb, borderRgb)`
  - `slotBounce(boolean)` / `compactSlotCounts(boolean)` / `bitmapCountFont(...)` / `scrollbar(x, y, w, h, actionId)` / `recipeViewerSyncMode(mode)`
  - `shiftDoubleClick(boolean)` & `shiftDrag(boolean)` (both **opt-in**, default `false` = vanilla)
  - `nativeSummaryGrouping(enabled, columns, order)` (Create-style `InventorySummary` grouping over native `IItemHandler` with `revel_summary_counts` sent on the initial `openMenu` packet) and `depositMatchingAction(actionId)`
- **Zero-Conversion Native Inventory (`ItemInventory`)**: Override `getNativeInventory()` (e.g. returning a NeoForge `IItemHandler`) and `mapToNativeSlot(int)` so containers read/extract/insert native `ItemStack` instances directly without `ItemStackData` round-trips.

> **Tip:** Both `LabelWidget` text and `ButtonWidget.withTooltip(...)` lines support the `"key:<translation_key>"` prefix to render localized Minecraft/mod translation keys on the client. Empty-label `ButtonWidget`s render transparently with a subtle hover highlight so you can layer them over a `TextureWidget`.

- **`EntityScreenHandler`**: Register via `RegistryService.INSTANCE.registerEntityScreen(ResourceId, EntityScreenHandler)` and open via `PlayerAccess.openEntityScreen(ResourceId, EntityAccess)`. Mirrors `ScreenHandler`, receiving `(PlayerAccess, EntityAccess, ...)` for dynamic entity GUIs and inventories.
- **`TabButtonWidget` & `EntityRenderWidget`**: Render recipe-book style side tabs (`TabButtonWidget.recipeBookTab(...)`) and live interactive 3D entity previews (`EntityRenderWidget.of(...)` / `.scaled(...)`).
- **Enhanced Controls (`SliderWidget`, `ToggleWidget`, `ButtonWidget`, `SlotWidget`)**: `SliderWidget` supports `withPrecision`, `withUnit`, `withTooltip`, and `withVisible`; `ToggleWidget` and `ButtonWidget` support `withTooltip` and `withEnabled`; `SlotWidget` supports `withEmptySprite(ResourceId)` and `withActive(boolean)`. Use `"revel_hide_player_inv"` in `writeSyncData` to hide player inventory slots on secondary tabs cleanly.

### `TextureWidget`

Package: `com.reveltechnologies.revel_lib.api.ui.TextureWidget`

Draws a UV region from any mod's texture sheet, with optional RGB tinting. Widgets whose `id` starts with `"bg"` replace the default vanilla panel/inventory frame.

| Method / Field | Signature | Description |
| --- | --- | --- |
| `of` | `TextureWidget.of(id, x, y, width, height, texture, u, v)` | Creates a texture widget assuming a `256×256` sheet and no tint (`0xFFFFFF`). |
| `withTint` | `withTint(int tintRgb)` | Returns a copy tinted with the given RGB color (e.g. for accent-tinted UI variants). |
| `textureWidth` / `textureHeight` | `int` | Full texture sheet dimensions in pixels. |

### `ScreenSettings`

Package: `com.reveltechnologies.revel_lib.api.ui.ScreenSettings`

Immutable screen configuration created via `ScreenSettings.builder(String titleKey)`.

| Accessor | Return Type | Default | Description |
| --- | --- | --- | --- |
| `titleKey()` | `String` | *(required)* | Translation key for the screen title (non-null). |
| `width()` | `int` | `176` | Screen width in pixels (must be `> 0`). |
| `height()` | `int` | `166` | Screen height in pixels (must be `> 0`). |
| `backgroundTexture()` | `ResourceId` | `null` | Optional custom background texture ID. |
| `syncIntervalTicks()` | `int` | `5` | How often `writeSyncData` syncs, in ticks (must be `> 0`). |
| `showPlayerInventory()` | `boolean` | `false` | Whether to render the player inventory slots. |
| `widgets()` | `List<UiWidget>` | `List.of()` | Immutable list of widgets in draw order. |

**`ScreenSettings.Builder` methods:**

| Method | Description |
| --- | --- |
| `new Builder(String titleKey)` / `ScreenSettings.builder(String titleKey)` | Creates a builder with the required non-null `titleKey`. |
| `size(int width, int height)` | Sets screen dimensions. Throws `IllegalArgumentException` if `width <= 0` or `height <= 0`. |
| `backgroundTexture(ResourceId backgroundTexture)` | Sets an optional background texture. |
| `syncIntervalTicks(int ticks)` | Sets sync interval in ticks. Throws `IllegalArgumentException` if `ticks <= 0`. |
| `showPlayerInventory()` | Convenience overload equivalent to `showPlayerInventory(true)`. |
| `showPlayerInventory(boolean showPlayerInventory)` | Enables or disables player inventory rendering. |
| `addWidget(UiWidget widget)` | Appends a non-null widget to the screen. |
| `widgets(List<UiWidget> widgets)` | Replaces the current widget list (clearing existing widgets first; ignores `null` list). |
| `build()` | Returns an immutable `ScreenSettings` instance. |

## Widget Reference (`UiWidget`)

`UiWidget` (`com.reveltechnologies.revel_lib.api.ui.UiWidget`) is a `sealed interface` permitting exactly 10 record implementations (11 types total in the hierarchy):

- `ButtonWidget`
- `FluidTankWidget`
- `ItemIconWidget`
- `LabelWidget`
- `PanelWidget`
- `ProgressBarWidget`
- `SliderWidget`
- `SlotWidget`
- `TextFieldWidget`
- `ToggleWidget`

Common methods on every `UiWidget`:

| Method | Return Type | Description |
| --- | --- | --- |
| `id()` | `String` | Unique widget identifier within the screen. |
| `x()` | `int` | X offset in pixels relative to the screen origin. |
| `y()` | `int` | Y offset in pixels relative to the screen origin. |

### `ButtonWidget`

Clickable button that triggers `ScreenHandler.onButtonClick(world, pos, actionId)`.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `width`, `height` | `int` | Must be `> 0`. |
| `label` | `String` | Non-null button text. |
| `actionId` | `String` | Non-null action identifier sent to `onButtonClick`. |
| `enabled` | `boolean` | Whether the button is interactive. |
| `colorRgb` | `int` | RGB tint; `-1` uses default styling. |

**Constructors & factory methods:**

- `new ButtonWidget(id, x, y, width, height, label, actionId, enabled, colorRgb)`
- `new ButtonWidget(id, x, y, width, height, label, actionId, enabled)` — defaults `colorRgb` to `-1`.
- `ButtonWidget.of(id, x, y, width, height, label, actionId)` — defaults `enabled = true`, `colorRgb = -1`.
- `ButtonWidget.colored(id, x, y, width, height, label, actionId, colorRgb)` — defaults `enabled = true`, masks `colorRgb & 0xFFFFFF`.

### `FluidTankWidget`

Displays a fluid level gauge inside a screen.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `width`, `height` | `int` | Must be `>= 1`. |
| `fluidId` | `ResourceId` | Non-null fluid ID. |
| `amountMb` | `int` | Must be `>= 0`. |
| `capacityMb` | `int` | Must be `>= 0`. |
| `tintColorRgb` | `int` | Masked with `0xFFFFFF`. |

**Helper method:**

- `fillRatio()` — returns `float` clamped to `[0.0, 1.0]`, or `0.0f` when `capacityMb <= 0`.

### `ItemIconWidget`

Renders an item stack icon with an optional tooltip and scale factor.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `itemId` | `ResourceId` | Non-null item ID. |
| `tooltip` | `String` | Optional hover tooltip (may be `null`). |
| `style` | `ProgressBarWidget.Style` | Rendering style: `DEFAULT`, `FLAT`, `FURNACE_ARROW`, or `FURNACE_FLAME` (via `.withStyle(Style)`). |
| `scale` | `float` | Must be `> 0.0f`. |

**Constructors & factory methods:**

- `new ItemIconWidget(id, x, y, itemId, tooltip, scale)`
- `new ItemIconWidget(id, x, y, itemId, tooltip)` — defaults `scale` to `1.0f`.
- `ItemIconWidget.scaled(id, x, y, itemId, scale, tooltip)` — note parameter order: `scale` before `tooltip`.

### `LabelWidget`

Draws static or dynamic text.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `text` | `String` | Non-null display text. |
| `colorRgb` | `int` | Masked with `0xFFFFFF`. |
| `centered` | `boolean` | Centers text horizontally if `true`. |
| `shadow` | `boolean` | Renders text drop shadow if `true`. |

**Factory methods:**

- `LabelWidget.of(id, x, y, text)` — uses `colorRgb = 0x404040`, `centered = false`, `shadow = false`.
- `LabelWidget.colored(id, x, y, text, colorRgb)` — uses `centered = false`, `shadow = true`.

### `PanelWidget`

Draws a solid rectangular panel with a 1-pixel border, useful for grouping widgets.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `width`, `height` | `int` | Must be `> 0`. |
| `backgroundColorRgb` | `int` | Masked with `0xFFFFFF`. |
| `borderColorRgb` | `int` | Masked with `0xFFFFFF`. |

### `ProgressBarWidget`

Draws a horizontal or vertical progress bar with an optional hover tooltip.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `width`, `height` | `int` | Must be `> 0`. |
| `progress` | `float` | Clamped to `[0.0f, 1.0f]`. |
| `fillColorRgb` | `int` | Masked with `0xFFFFFF`. |
| `backgroundColorRgb` | `int` | Masked with `0xFFFFFF`. |
| `vertical` | `boolean` | `true` for vertical fill, `false` for horizontal. |
| `tooltip` | `String` | Optional hover tooltip (may be `null`). |
| `style` | `ProgressBarWidget.Style` | Rendering style: `DEFAULT`, `FLAT`, `FURNACE_ARROW`, or `FURNACE_FLAME` (via `.withStyle(Style)`). |

**Factory methods:**

- `ProgressBarWidget.verticalBar(id, x, y, width, height, ratio, fillColorRgb, tooltip)` — `backgroundColorRgb = 0x222222`, `vertical = true`.
- `ProgressBarWidget.horizontalBar(id, x, y, width, height, ratio, fillColorRgb, tooltip)` — `backgroundColorRgb = 0x222222`, `vertical = false`.

### `SliderWidget`

Interactive numeric slider that triggers `ScreenHandler.onSliderChanged(world, pos, actionId, value)`.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `width`, `height` | `int` | Must be `>= 1`. |
| `label` | `String` | Non-null display label. |
| `min` | `double` | Must be `<= max`. |
| `max` | `double` | Must be `>= min`. |
| `value` | `double` | Clamped to `[min, max]`. |
| `actionId` | `String` | Non-null action identifier sent to `onSliderChanged`. |

**Factory method:**

- `SliderWidget.of(id, x, y, width, height, label, min, max, value, actionId)`

### `SlotWidget`

Binds an inventory slot index from the block entity's container into the screen.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `slotIndex` | `int` | Must be `>= 0`. |
| `x`, `y` | `int` | Screen-relative position. |
| `allowInsert` | `boolean` | Whether players may place items into this slot. |
| `allowExtract` | `boolean` | Whether players may take items out of this slot. |

**Factory methods:**

- `SlotWidget.input(id, slotIndex, x, y)` — `allowInsert = true`, `allowExtract = true`.
- `SlotWidget.output(id, slotIndex, x, y)` — `allowInsert = false`, `allowExtract = true`.

### `TextFieldWidget`

Editable text input box that triggers `ScreenHandler.onTextChanged(world, pos, actionId, value)`.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `width`, `height` | `int` | Must be `>= 1`. |
| `value` | `String` | `null` is normalized to `""`. |
| `placeholder` | `String` | `null` is normalized to `""`. |
| `maxLength` | `int` | Must be `>= 1`. |
| `actionId` | `String` | Non-null action identifier sent to `onTextChanged`. |

**Factory method:**

- `TextFieldWidget.of(id, x, y, width, height, value, actionId)` — defaults `placeholder = ""`, `maxLength = 64`.

### `ToggleWidget`

Boolean checkbox/toggle button that triggers `ScreenHandler.onToggleChanged(world, pos, actionId, checked)`.

**Record components:**

| Component | Type | Validation / Notes |
| --- | --- | --- |
| `id` | `String` | Non-null. |
| `x`, `y` | `int` | Screen-relative position. |
| `width`, `height` | `int` | Must be `>= 1`. |
| `label` | `String` | Non-null display label. |
| `checked` | `boolean` | Initial checked state. |
| `actionId` | `String` | Non-null action identifier sent to `onToggleChanged`. |

**Factory method:**

- `ToggleWidget.of(id, x, y, width, height, label, checked, actionId)`

## Networking (`NetworkService` & `PacketHandler`)

Packages:
- `com.reveltechnologies.revel_lib.api.network.NetworkService`
- `com.reveltechnologies.revel_lib.api.network.PacketHandler`

`NetworkService.INSTANCE` is loaded via `ServiceLoader` for sending `DataTag` payloads between client and server without platform-specific packet classes. If no platform adapter implements a method, it throws `UnsupportedOperationException`.

### `PacketHandler`

```java
@FunctionalInterface
public interface PacketHandler {
    void handle(DataTag payload, boolean isClientSide);
}
```

### `NetworkService` Methods

| Method | Signature | Direction / Target |
| --- | --- | --- |
| `registerPacket` | `void registerPacket(ResourceId packetId, PacketHandler handler)` | Registers a handler for `packetId`. |
| `sendToServer` | `void sendToServer(ResourceId packetId, DataTag payload)` | Client → Server. |
| `sendToTracking` | `void sendToTracking(BlockPos pos, ResourceId packetId, DataTag payload)` | Server → players tracking the chunk containing `pos`. |
| `sendToPlayer` | `void sendToPlayer(UUID playerUuid, ResourceId packetId, DataTag payload)` | Server → single player by UUID. |
| `sendToAllPlayers` | `void sendToAllPlayers(ResourceId packetId, DataTag payload)` | Server → every connected player. |
| `sendToDimension` | `void sendToDimension(ResourceId dimensionId, ResourceId packetId, DataTag payload)` | Server → all players in `dimensionId`. |
| `sendToNearby` | `void sendToNearby(ResourceId dimensionId, Vec3 center, double radius, ResourceId packetId, DataTag payload)` | Server → players in `dimensionId` within `radius` of `center`. |

## Practical Recipes

### Machine Screen with Slots, Fluid Tank, and Controls

```java
import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.ui.FluidTankWidget;
import com.reveltechnologies.revel_lib.api.ui.ItemIconWidget;
import com.reveltechnologies.revel_lib.api.ui.ProgressBarWidget;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenSettings;
import com.reveltechnologies.revel_lib.api.ui.SliderWidget;
import com.reveltechnologies.revel_lib.api.ui.SlotWidget;
import com.reveltechnologies.revel_lib.api.ui.TextFieldWidget;
import com.reveltechnologies.revel_lib.api.ui.ToggleWidget;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

public class MachineScreenHandler implements ScreenHandler {
    @Override
    public ScreenSettings buildScreen(WorldAccess world, BlockPos pos, DataTag syncData) {
        int fluidMb = syncData.getInt("fluid_mb");
        boolean active = syncData.getBoolean("active");
        double targetSpeed = syncData.getDouble("speed");
        String customName = syncData.getString("name");

        return ScreenSettings.builder("screen.mymod.machine")
                .size(176, 166)
                .showPlayerInventory()
                .addWidget(SlotWidget.input("in_slot", 0, 44, 35))
                .addWidget(SlotWidget.output("out_slot", 1, 116, 35))
                .addWidget(new FluidTankWidget(
                        "water_tank", 12, 18, 16, 52,
                        ResourceId.minecraft("water"), fluidMb, 4000, 0x3399FF))
                .addWidget(ProgressBarWidget.horizontalBar(
                        "progress", 72, 39, 32, 8, 0.5f, 0xFFAA00, "50%"))
                .addWidget(ItemIconWidget.scaled(
                        "icon", 78, 16, ResourceId.minecraft("blaze_powder"), 0.75f, "Catalyst"))
                .addWidget(ToggleWidget.of("enabled", 38, 60, 58, 14, "Active", active, "toggle_active"))
                .addWidget(SliderWidget.of("speed", 100, 58, 66, 16, "Speed", 1.0, 10.0, targetSpeed, "set_speed"))
                .addWidget(TextFieldWidget.of("label", 38, 16, 36, 14, customName, "rename"))
                .build();
    }

    @Override
    public void onToggleChanged(WorldAccess world, BlockPos pos, String actionId, boolean checked) {
        if ("toggle_active".equals(actionId)) {
            world.syncBlockEntity(pos);
        }
    }

    @Override
    public void onSliderChanged(WorldAccess world, BlockPos pos, String actionId, double value) {
        if ("set_speed".equals(actionId)) {
            world.syncBlockEntity(pos);
        }
    }

    @Override
    public void onTextChanged(WorldAccess world, BlockPos pos, String actionId, String value) {
        if ("rename".equals(actionId)) {
            world.syncBlockEntity(pos);
        }
    }
}
```

### Registering and Sending a Custom Packet

```java
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.network.NetworkService;

ResourceId pingPacket = ResourceId.of("mymod", "pulse_fx");

NetworkService.INSTANCE.registerPacket(pingPacket, (payload, isClientSide) -> {
    if (isClientSide) {
        int intensity = payload.getInt("intensity");
        // Trigger client visual effect using intensity
    }
});

DataTag payload = new DataTag();
payload.putInt("intensity", 5);
NetworkService.INSTANCE.sendToNearby(
        ResourceId.minecraft("overworld"),
        new Vec3(10.5, 64.0, -4.5),
        32.0,
        pingPacket,
        payload
);
```

## Common Pitfalls & Tips

- **Widget colors are masked to 24-bit RGB (`0xRRGGBB`):** Do not pass alpha bits; `LabelWidget`, `PanelWidget`, `ProgressBarWidget`, `FluidTankWidget`, and `ButtonWidget.colored(...)` apply `& 0xFFFFFF`.
- **`ButtonWidget` default color is `-1`:** Only `ButtonWidget` uses `-1` as a sentinel for the default style; use `ButtonWidget.colored(...)` when you want a custom RGB color.
- **Keep `syncIntervalTicks` reasonable:** The default is `5` ticks (4 updates/sec). Use larger intervals for screens showing slow-changing data.
- **Match `actionId` strings exactly:** `onButtonClick`, `onTextChanged`, `onToggleChanged`, and `onSliderChanged` route events by the widget's `actionId`, not its `id`.
- **Exhaustive pattern matching on `UiWidget`:** Because `UiWidget` is a `sealed interface`, Java 17/21 `switch` expressions over `UiWidget` cover all 10 concrete widget records without needing a `default` branch.

---

**Previous:** [World & Raycasting](World-and-Raycasting) | **Next:** [HUD & Client Input](HUD-and-Client-Input)
