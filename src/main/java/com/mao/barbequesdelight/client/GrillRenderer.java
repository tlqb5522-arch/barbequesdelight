package com.mao.barbequesdelight.client;

import com.mao.barbequesdelight.block.GrillBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Skewers lying flat on the grill, turned over once flipped. */
class GrillRenderer implements BlockEntityRenderer<GrillBlockEntity, ItemsRenderState> {
    private final ItemModelResolver models;

    GrillRenderer(BlockEntityRendererProvider.Context context) {
        models = context.itemModelResolver();
    }

    @Override
    public ItemsRenderState createRenderState() {
        return new ItemsRenderState();
    }

    @Override
    public void extractRenderState(GrillBlockEntity grill, ItemsRenderState state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(grill, state, partialTicks, camera, breaking);
        state.reset(grill);
        for (int slot = 0; slot < grill.slots(); slot++) {
            state.add(models, grill, grill.item(slot), slot, grill.offset(slot), 1, grill.isFlipped(slot));
        }
    }

    @Override
    public void submit(ItemsRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (ItemsRenderState.Entry entry : state.entries) {
            pose.pushPose();
            pose.translate(0.5F, 0.96F, 0.5F);
            pose.rotateDegrees(Axis.YP, state.angle);
            pose.rotateDegrees(Axis.XP, 90.0F);
            pose.translate(entry.offset(), 0.0F, 0.0F);
            pose.scale(0.4F, 0.4F, 0.4F);
            if (entry.flipped()) pose.rotateDegrees(Axis.YP, 180.0F);
            entry.model().submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
