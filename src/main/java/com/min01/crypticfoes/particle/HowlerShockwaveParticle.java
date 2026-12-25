package com.min01.crypticfoes.particle;

import org.joml.Quaternionf;

import com.min01.crypticfoes.api.particle.OverrideParticleOption;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class HowlerShockwaveParticle extends TextureSheetParticle
{
	public HowlerShockwaveParticle(ClientLevel pLevel, double pX, double pY, double pZ, int lifeTime, SpriteSet sprites)
	{
		super(pLevel, pX, pY, pZ, 0.0D, 0.0D, 0.0D);
		this.quadSize = 0.0F;
		this.lifetime = lifeTime;
		this.pickSprite(sprites);
	}

	@Override
	public ParticleRenderType getRenderType()
	{
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	public void tick()
	{
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		if(this.age++ >= this.lifetime)
		{
			this.remove();
		}
		else
		{
			if(this.lifetime >= 60)
			{
				this.quadSize += 0.25F;
				this.alpha = Mth.lerp(this.age / 100.0F, this.alpha, 0.0F);
			}
			else
			{
				this.quadSize += 0.15F;
				if(this.alpha > 0.0F)
				{
					this.alpha -= 0.05F;
				}
			}
		}
	}

	@Override
	public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks)
	{
		Quaternionf quaternionf = Axis.XN.rotationDegrees(90.0F);
		this.renderRotatedQuad(buffer, renderInfo, quaternionf, partialTicks);
	}

	@OnlyIn(Dist.CLIENT)
	public static class Provider implements ParticleProvider<OverrideParticleOption>
	{
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites)
		{
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(OverrideParticleOption pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed)
		{
			return new HowlerShockwaveParticle(pLevel, pX, pY, pZ, pType.getLifeTime(), this.sprites);
		}
	}
}
