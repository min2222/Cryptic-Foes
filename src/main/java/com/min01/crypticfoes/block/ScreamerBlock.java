package com.min01.crypticfoes.block;

import java.util.List;

import com.min01.crypticfoes.api.particle.OverrideParticleOption;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.block.entity.CrypticBlockEntities;
import com.min01.crypticfoes.block.entity.ScreamerBlockEntity;
import com.min01.crypticfoes.effect.CrypticMobEffects;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.sound.CrypticSounds;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ScreamerBlock extends BaseEntityBlock
{
    public static final MapCodec<ScreamerBlock> CODEC = simpleCodec(ScreamerBlock::new);
    
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty CHARGED = BooleanProperty.create("charged");
	public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");
	public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;

	public static final VoxelShape SHAPE = Shapes.or(Block.box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D), Block.box(3.0D, 4.0D, 3.0D, 13.0D, 13.0D, 13.0D));

	public ScreamerBlock(BlockBehaviour.Properties pProperties)
	{
		super(pProperties);
		this.registerDefaultState(this.stateDefinition.any().setValue(CHARGED, false).setValue(ACTIVATED, false).setValue(TRIGGERED, false));
	}

	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return SHAPE;
	}
	
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec()
	{
		return CODEC;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		Direction direction = pContext.getHorizontalDirection().getOpposite();
		return this.defaultBlockState().setValue(FACING, direction);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return new ScreamerBlockEntity(pPos, pState);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		if(pLevel.isClientSide) 
		{
			return createTickerHelper(pBlockEntityType, CrypticBlockEntities.SCREAMER.get(), ScreamerBlockEntity::tick);
		}
		return null;
	}
	
	@Override
	public void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom)
	{
		Vec3 pos = Vec3.atBottomCenterOf(pPos);
		boolean isCharged = pState.getValue(CHARGED);
		boolean isTriggered = pState.getValue(TRIGGERED);
		
		if(isTriggered)
		{
			pLevel.sendParticles(new OverrideParticleOption(CrypticParticles.HOWLER_SHOCKWAVE.get(), 80), pPos.getX() + 0.5F, pPos.getY() + 0.01F, pPos.getZ() + 0.5F, 1, 0, 0, 0, 0);
			
	    	List<LivingEntity> list = pLevel.getEntitiesOfClass(LivingEntity.class, new AABB(-6.0F, 0.0F, -6.0F, 6.0F, 6.0F, 6.0F).move(pPos), EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(t -> !(t instanceof HowlerEntity)));
	    	list.forEach(t -> 
	    	{
	    		Vec3 motion = CommonUtil.getVectorToward(pos, t.position().add(0.0F, 1.0F, 0.0F), 1.0F);
	    		t.setDeltaMovement(motion.x, motion.y, motion.z);
	    		t.hurtMarked = true;
				if(isCharged)
				{
					MobEffectInstance instance = new MobEffectInstance(CrypticMobEffects.STUNNED, 100);
					if(t.addEffect(instance))
					{
				    	for(ServerPlayer player : pLevel.players()) 
				    	{
							//manual send for sync with client;
					    	player.connection.send(new ClientboundUpdateMobEffectPacket(t.getId(), instance, false));
				    	}
					}
				}
	    	});
			pLevel.scheduleTick(pPos, this, 11);
			pLevel.setBlockAndUpdate(pPos, pState.setValue(TRIGGERED, false).setValue(CHARGED, false));
		}
		else
		{
			pLevel.setBlockAndUpdate(pPos, pState.setValue(ACTIVATED, false));
		}
	}

	@Override
	public void neighborChanged(BlockState pState, Level pLevel, BlockPos pPos, Block pNeighborBlock, BlockPos pNeighborPos, boolean pMovedByPiston)
	{
		boolean hasSignal = pLevel.hasNeighborSignal(pPos);
		boolean isActivated = pState.getValue(ACTIVATED);
		if(hasSignal && !isActivated)
		{
			pLevel.scheduleTick(pPos, this, 34);
			pLevel.playSound(null, pPos, CrypticSounds.SCREAMER_WORK.get(), SoundSource.BLOCKS, 0.7F, 1.0F);
			pLevel.setBlockAndUpdate(pPos, pState.setValue(ACTIVATED, true).setValue(TRIGGERED, true));
		}
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder)
	{
		pBuilder.add(FACING, CHARGED, ACTIVATED, TRIGGERED);
	}

	@Override
	public BlockState rotate(BlockState pState, Rotation pRotation)
	{
		return pState.setValue(FACING, pRotation.rotate(pState.getValue(FACING)));
	}

	@SuppressWarnings("deprecation")
	@Override
	public BlockState mirror(BlockState pState, Mirror pMirror)
	{
		return pState.rotate(pMirror.getRotation(pState.getValue(FACING)));
	}

	@Override
	public void onProjectileHit(Level pLevel, BlockState pState, BlockHitResult pHit, Projectile pProjectile)
	{
		if(pProjectile instanceof HowlerScreamEntity && !pState.getValue(CHARGED))
		{
			pLevel.playSound(null, pHit.getBlockPos(), CrypticSounds.SCREAMER_SWITCH.get(), SoundSource.BLOCKS, 0.7F, 1.0F);
			pLevel.setBlockAndUpdate(pHit.getBlockPos(), pState.setValue(CHARGED, true));
		}
	}
}
