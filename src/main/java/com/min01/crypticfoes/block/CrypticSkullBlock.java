package com.min01.crypticfoes.block;

import javax.annotation.Nullable;

import com.min01.crypticfoes.block.entity.CrypticBlockEntities;
import com.min01.crypticfoes.block.entity.CrypticSkullBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

//TODO custom shader when wear;
public class CrypticSkullBlock extends SkullBlock
{
	protected static final VoxelShape HOLWER_SHAPE = Block.box(2.0D, 0.0D, 1.5D, 14.0D, 10.0D, 14.5D);
	protected static final VoxelShape HOLWER_SHAPE2 = Block.box(1.5D, 0.0D, 2.0D, 14.5D, 10.0D, 14.0D);
	   
	public CrypticSkullBlock(SkullBlock.Type pType, BlockBehaviour.Properties pProperties) 
	{
		super(pType, pProperties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) 
	{
		return new CrypticSkullBlockEntity(pPos, pState);
	}
	
	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) 
	{
		if(pLevel.isClientSide && pState.is(CrypticBlocks.HOWLER_HEAD.get())) 
		{
			return createTickerHelper(pBlockEntityType, CrypticBlockEntities.CRYPTIC_SKULL.get(), CrypticSkullBlockEntity::tick);
		}
		return null;
	}
	
	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) 
	{
		if(this.getType() == CrypticSkullTypes.HOWLER)
		{
			int rotation = pState.getValue(ROTATION);
			if(rotation == 4 || rotation == 12)
			{
				return HOLWER_SHAPE;
			}
			return HOLWER_SHAPE2;
		}
		return super.getShape(pState, pLevel, pPos, pContext);
	}
	
	public static enum CrypticSkullTypes implements SkullBlock.Type
	{
		HOWLER("howler");

		private final String name;

		private CrypticSkullTypes(String name)
		{
			this.name = name;
			TYPES.put(name, this);
		}

		@Override
		public String getSerializedName()
		{
			return this.name;
		}
	}
}
