package com.mao.barbequesdelight.client;

import com.mao.barbequesdelight.BBQBlocks;
import com.mao.barbequesdelight.BarbequesDelight;
import com.mao.barbequesdelight.block.GrillBlockEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;

public class BarbequesDelightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var renderers = (WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
        BlockEntityRenderers.register(renderers, BBQBlocks.GRILL_ENTITY, GrillRenderer::new);
        BlockEntityRenderers.register(renderers, BBQBlocks.BASIN_ENTITY, StorageRenderer::new);
        BlockEntityRenderers.register(renderers, BBQBlocks.TRAY_ENTITY, StorageRenderer::new);
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, BarbequesDelight.id("grill_status"), BarbequesDelightClient::grillStatus);
    }

    /** Tells how the skewer under the crosshair is doing. */
    private static void grillStatus(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || !(client.hitResult instanceof BlockHitResult hit)
                || !(client.level.getBlockEntity(hit.getBlockPos()) instanceof GrillBlockEntity grill)) return;
        int slot = grill.slotAt(grill.getBlockState(), hit);
        Component text = slot < 0 ? null : grill.status(slot);
        if (text != null) graphics.centeredText(client.font, text, graphics.guiWidth() / 2, graphics.guiHeight() / 2 + 14, 0xFFFFFFFF);
    }
}
