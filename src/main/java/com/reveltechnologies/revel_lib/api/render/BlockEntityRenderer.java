package com.reveltechnologies.revel_lib.api.render;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityInstance;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.List;

@FunctionalInterface
public interface BlockEntityRenderer {
    void render(BlockEntityInstance entity, WorldAccess world, BlockPos pos, float partialTick, List<RenderCommand> out);
}
