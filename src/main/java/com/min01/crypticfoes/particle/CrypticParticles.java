package com.min01.crypticfoes.particle;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.particle.OverrideParticleOption;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticParticles 
{
	public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, CrypticFoes.MOD_ID);
	
	public static final Supplier<SimpleParticleType> SILENCING = PARTICLES.register("silencing", () -> new SimpleParticleType(false));
	public static final Supplier<SimpleParticleType> STUNNED = PARTICLES.register("stunned", () -> new SimpleParticleType(false));
	
	public static final Supplier<ParticleType<OverrideParticleOption>> HOWLER_SHOCKWAVE = PARTICLES.register("howler_shockwave", () -> new ParticleType<OverrideParticleOption>(false) 
	{
        @Override
        public MapCodec<OverrideParticleOption> codec()
        {
            return OverrideParticleOption.codec(HOWLER_SHOCKWAVE.get());
        }

		@Override
		public StreamCodec<? super RegistryFriendlyByteBuf, OverrideParticleOption> streamCodec()
		{
			return OverrideParticleOption.streamCodec(HOWLER_SHOCKWAVE.get());
		}
    });
	public static final Supplier<ParticleType<BlockParticleOption>> DUST_PILLAR = PARTICLES.register("dust_pillar", () -> new ParticleType<BlockParticleOption>(false) 
	{
        @Override
        public MapCodec<BlockParticleOption> codec()
        {
            return BlockParticleOption.codec(DUST_PILLAR.get());
        }

		@Override
		public StreamCodec<? super RegistryFriendlyByteBuf, BlockParticleOption> streamCodec()
		{
			return BlockParticleOption.streamCodec(DUST_PILLAR.get());
		}
    });
}
