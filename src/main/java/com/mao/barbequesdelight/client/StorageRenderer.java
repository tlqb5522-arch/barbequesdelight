package com.mao.barbequesdelight.client;

import com.mao.barbequesdelight.block.StorageBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Random;

/** Items leaning against each other in a row, more of them the fuller the stack. */
class StorageRenderer<T extends StorageBlockEntity> implements BlockEntityRenderer<T, ItemsRenderState> {
    private static final int[] STEPS = {0, 1, 2, 4, 6, 8, 12, 16, 24, 32, 40, 56};
    private final ItemModelResolver models;
    private final Random random = new Random();

    StorageRenderer(BlockEntityRendererProvider.Context context) {
        models = context.itemModelResolver();
    }

    private static int copies(ItemStack stack) {
        int copies = 0;
        while (copies < STEPS.length && stack.getCount() > STEPS[copies]) copies++;
        return copies;
    }

    @Override
    public ItemsRenderState createRenderState() {
        return new ItemsRenderState();
    }

    @Override
    public void extractRenderState(T storage, ItemsRenderState state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(storage, state, partialTicks, camera, breaking);
        state.reset(storage);
        for (int slot = 0; slot < storage.slots(); slot++) {
            ItemStack stack = storage.getItem(slot);
            state.add(models, storage, stack, slot, storage.offset(slot), copies(stack), false);
        }
    }

    @Override
    public void submit(ItemsRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (ItemsRenderState.Entry entry : state.entries) {
            random.setSeed(entry.seed());
            for (int i = 0; i < entry.copies(); i++) {
                pose.pushPose();
                pose.translate(0.5F, 0.2F, 0.5F);
                pose.rotateDegrees(Axis.YP, state.angle);
                pose.translate(entry.offset() + (random.nextFloat() * 2 - 1) * 0.03F, 0.0F, 0.35F - i * 0.05F);
                pose.rotateDegrees(Axis.XP, 20.0F + i * 4);
                pose.scale(0.375F, 0.375F, 0.375F);
                entry.model().submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
        }
    }
}
