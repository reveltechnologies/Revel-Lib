package com.reveltechnologies.revel_lib.api.ui;

public sealed interface UiWidget permits LabelWidget, ProgressBarWidget, ButtonWidget, PanelWidget, ItemIconWidget, SlotWidget, TextFieldWidget, ToggleWidget, SliderWidget, FluidTankWidget, TextureWidget, TabButtonWidget, EntityRenderWidget {
    String id();

    int x();

    int y();
}
