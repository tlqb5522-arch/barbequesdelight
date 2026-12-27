package com.mao.barbequesdelight;

import com.mao.barbequesdelight.block.BasinBlock;
import com.mao.barbequesdelight.block.BasinBlockEntity;
import com.mao.barbequesdelight.block.GrillBlock;
import com.mao.barbequesdelight.block.GrillBlockEntity;
import com.mao.barbequesdelight.block.TrayBlock;
import com.mao.barbequesdelight.block.TrayBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;

public final class BBQBlocks {
    public static final Block GRILL = block("grill", GrillBlock::new, BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(0.5F, 6.0F).sound(BlockSoundSets.LANTERN).noOcclusion()
            .lightLevel(state -> state.getValue(GrillBlock.HAS_CAMPFIRE) ? 15 : 0));
    public static final Block BASIN = block("basin", BasinBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion());
    public static final Block TRAY = block("tray", TrayBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion());

    public static final BlockEntityType<GrillBlockEntity> GRILL_ENTITY = entity("grill", GrillBlockEntity::new, GRILL);
    public static final BlockEntityType<BasinBlockEntity> BASIN_ENTITY = entity("basin", BasinBlockEntity::new, BASIN);
    public static final BlockEntityType<TrayBlockEntity> TRAY_ENTITY = entity("tray", TrayBlockEntity::new, TRAY);

    private BBQBlocks() {
    }

    static void init() {
    }

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, BarbequesDelight.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    private static <T extends BlockEntity> BlockEntityType<T> entity(String name, FabricBlockEntityTypeBuilder.Factory<T> factory, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, BarbequesDelight.id(name),
                FabricBlockEntityTypeBuilder.create(factory, block).build());
    }
}
