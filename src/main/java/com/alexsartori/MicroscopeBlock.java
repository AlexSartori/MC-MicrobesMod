package com.alexsartori;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;


public class MicroscopeBlock extends BaseEntityBlock {

    private static final VoxelShape NORTH = Block.box(1, 0, 1, 15, 16, 16);
    private static final VoxelShape SOUTH = Block.box(1, 0, 0, 15, 16, 15);
    private static final VoxelShape WEST  = Block.box(1, 0, 1, 16, 16, 15);
    private static final VoxelShape EAST  = Block.box(0, 0, 1, 15, 16, 15);
    
    public MicroscopeBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }
    
    @Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MicroscopeBlockEntity(pos, state);
	}

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(HorizontalDirectionalBlock.FACING)) {
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> NORTH;
        };
    }
    
	// @Override
    // protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    //     if (!(world.getBlockEntity(pos) instanceof MicroscopeBlockEntity microscopeBlockEntity)) {
    //         return super.useWithoutItem(state, world, pos, player, hit);
    //     }

    //     if (world.isClientSide()) {
    //         player.sendOverlayMessage(
    //             Component.literal("Hai pincionato col microscopio!")
    //         );
    //     }
        
    //     if (!player.getItemInHand(hand).isEmpty() && microscopeBlockEntity.isEmpty()) {
    //         microscopeBlockEntity.setItem(0, player.getItemInHand(hand).copy());
    //         player.getItemInHand(hand).setCount(0);
    //     }

    //     return InteractionResult.SUCCESS;
    // }
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MicroscopeBlockEntity microscope) {
            player.openMenu(microscope);
        }

        return InteractionResult.SUCCESS;
    }
}