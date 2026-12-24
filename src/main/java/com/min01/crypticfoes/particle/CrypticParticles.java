package com.min01.crypticfoes.particle;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.particle.OverrideParticleOption;
import com.mojang.serialization.Codec;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CrypticParticles 
{
	public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, CrypticFoes.MOD_ID);
	
	public static final RegistryObject<SimpleParticleType> SILENCING = PARTICLES.register("silencing", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> STUNNED = PARTICLES.register("stunned", () -> new SimpleParticleType(false));

	public static final RegistryObject<ParticleType<OverrideParticleOption>> HOWLER_SHOCKWAVE = PARTICLES.register("howler_shockwave", () -> new ParticleType<OverrideParticleOption>(false, OverrideParticleOption.DESERIALIZER) 
	{
        @Override
        public Codec<OverrideParticleOption> codec()
        {
            return OverrideParticleOption.codec(HOWLER_SHOCKWAVE.get());
        }
    });
	public static final RegistryObject<ParticleType<BlockParticleOption>> DUST_PILLAR = PARTICLES.register("dust_pillar", () -> new ParticleType<BlockParticleOption>(false, BlockParticleOption.DESERIALIZER) 
	{
        @Override
        public Codec<BlockParticleOption> codec()
        {
            return BlockParticleOption.codec(DUST_PILLAR.get());
        }
    });
}
