package com.mao.barbequesdelight.block;

import com.mao.barbequesdelight.BBQBlocks;
import com.mao.barbequesdelight.BBQItems;
import com.mao.barbequesdelight.item.SeasoningItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.registry.ModSounds;

/** Two skewers over a fire: from a campfire of its own, or from any heat source below. */
public class GrillBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty HAS_CAMPFIRE = BooleanProperty.create("has_campfire");
    private static final VoxelShape SHAPE = Shapes.join(Shapes.block(), Block.box(1, 15, 1, 15, 16, 15), BooleanOp.ONLY_FIRST);

    public GrillBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HAS_CAMPFIRE, false));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(HAS_CAMPFIRE) && held.is(Items.CAMPFIRE) && hit.getDirection().getAxis() != Direction.Axis.Y) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(HAS_CAMPFIRE, true));
                held.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        int slot = grill.slotAt(state, hit);
        if (slot < 0) return InteractionResult.TRY_WITH_EMPTY_HAND;
        ItemStack grilling = grill.item(slot);
        if (grilling.isEmpty()) {
            if (level instanceof ServerLevel server) {
                return grill.put(server, slot, held, player) ? InteractionResult.SUCCESS_SERVER : InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            return held.is(BBQItems.RAW_SKEWERS) ? InteractionResult.SUCCESS : InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (held.getItem() instanceof SeasoningItem seasoning && SeasoningItem.canSeason(grilling)) {
            if (level instanceof ServerLevel server) {
                seasoning.sprinkle(held, server, hit.getLocation(), grilling, player, hand);
                grill.changed();
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) return InteractionResult.PASS;
        int slot = grill.slotAt(state, hit);
        if (slot < 0 || grill.item(slot).isEmpty()) return InteractionResult.PASS;
        if (player.isSecondaryUseActive()) {
            if (!grill.canFlip(slot)) return InteractionResult.CONSUME;
            if (!level.isClientSide()) grill.flip(slot);
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide()) {
            ItemStack taken = grill.take(slot);
            if (player.getMainHandItem().isEmpty()) player.setItemInHand(InteractionHand.MAIN_HAND, taken);
            else player.getInventory().placeItemBackInInventory(taken, Prediction.SERVER_ONLY);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0 && level.getBlockEntity(pos) instanceof GrillBlockEntity grill && grill.isGrilling()) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, ModSounds.BLOCK_SKILLET_SIZZLE.get(),
                    SoundSource.BLOCKS, 0.4F, random.nextFloat() * 0.2F + 0.9F, false);
        }
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, BBQBlocks.GRILL_ENTITY, (l, p, s, grill) -> grill.tick(l));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrillBlockEntity(pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HAS_CAMPFIRE);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
