package com.min01.crypticfoes.api.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

//for override parameters when using ServerLevel#sendParticles;
public class OverrideParticleOption implements ParticleOptions
{
	public static MapCodec<OverrideParticleOption> codec(ParticleType<OverrideParticleOption> particleType)
	{
		return RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.DOUBLE.fieldOf("xPos").forGetter(t -> t.xPos), 
				Codec.DOUBLE.fieldOf("yPos").forGetter(t -> t.yPos), 
				Codec.DOUBLE.fieldOf("zPos").forGetter(t -> t.zPos),
				Codec.DOUBLE.fieldOf("xSpeed").forGetter(t -> t.xSpeed), 
				Codec.DOUBLE.fieldOf("ySpeed").forGetter(t -> t.ySpeed), 
				Codec.DOUBLE.fieldOf("zSpeed").forGetter(t -> t.zSpeed), 
				Codec.INT.fieldOf("lifeTime").forGetter(t -> t.lifeTime), 
				Codec.INT.fieldOf("overrideType").forGetter(t -> t.overrideType)).apply(instance, (xPos, yPos, zPos, xSpeed, ySpeed, zSpeed, lifeTime, overrideType) -> new OverrideParticleOption(particleType, xPos, yPos, zPos, xSpeed, ySpeed, zSpeed, lifeTime, OverrideType.byId(overrideType))));
	}
	
	public static StreamCodec<? super RegistryFriendlyByteBuf, OverrideParticleOption> streamCodec(ParticleType<OverrideParticleOption> particleType)
	{
		return StreamCodec.of((buffer, value) -> 
		{
			buffer.writeDouble(value.xPos);
			buffer.writeDouble(value.yPos);
			buffer.writeDouble(value.zPos);
			buffer.writeDouble(value.xSpeed);
			buffer.writeDouble(value.ySpeed);
			buffer.writeDouble(value.zSpeed);
			buffer.writeInt(value.lifeTime);
			buffer.writeInt(value.overrideType);
		}, buffer -> 
		{
			return new OverrideParticleOption(particleType, buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readInt(), OverrideType.byId(buffer.readInt()));
		});
	}
	
	public final ParticleType<OverrideParticleOption> type;
	   
	public final double xPos;
	public final double yPos;
	public final double zPos;
	
	public final double xSpeed;
	public final double ySpeed;
	public final double zSpeed;
	
	public final int lifeTime;

	public final int overrideType;
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type)
	{
		this(type, 0, 0, 0, 0, 0, 0, 0, OverrideType.NO_OVERRIDE);
    }
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type, int lifeTime)
	{
		this(type, 0, 0, 0, 0, 0, 0, lifeTime, OverrideType.ONLY_LIFE_TIME);
    }
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type, double xPos, double yPos, double zPos, double xSpeed, double ySpeed, double zSpeed)
	{
		this(type, xPos, yPos, zPos, xSpeed, ySpeed, zSpeed, 0, OverrideType.ONLY_POS_AND_MOTION);
    }
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type, double xPos, double yPos, double zPos, double xSpeed, double ySpeed, double zSpeed, int lifeTime)
	{
		this(type, xPos, yPos, zPos, xSpeed, ySpeed, zSpeed, lifeTime, OverrideType.FULL_OVERRIDE);
    }
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type, double xPos, double yPos, double zPos, double xSpeed, double ySpeed, double zSpeed, int lifeTime, OverrideType overrideType)
	{
		this.type = type;
        this.xPos = xPos;
        this.yPos = yPos;
        this.zPos = zPos;
        this.xSpeed = xSpeed;
        this.ySpeed = ySpeed;
        this.zSpeed = zSpeed;
        this.lifeTime = lifeTime;
        this.overrideType = overrideType.ordinal();
    }

	@Override
	public ParticleType<OverrideParticleOption> getType()
	{
		return this.type;
	}
	
	public double getXPos()
	{
		return this.xPos;
	}
	
	public double getYPos()
	{
		return this.yPos;
	}
	
	public double getZPos()
	{
		return this.zPos;
	}
	
	public double getXSpeed()
	{
		return this.xSpeed;
	}
	
	public double getYSpeed()
	{
		return this.ySpeed;
	}
	
	public double getZSpeed()
	{
		return this.zSpeed;
	}
	
	public int getLifeTime()
	{
		return this.lifeTime;
	}
	
	public OverrideType getOverrideType()
	{
		return OverrideType.byId(this.overrideType);
	}
	
	public static enum OverrideType implements StringRepresentable
	{
		NO_OVERRIDE("no_override"),
		ONLY_LIFE_TIME("only_life_time"),
		ONLY_POS_AND_MOTION("only_pos_and_motion"),
		FULL_OVERRIDE("full_override");
		
		private String name;
		
		private OverrideType(String name)
		{
			this.name = name;
		}
		
		public static OverrideType byId(int id)
		{
			return OverrideType.values()[id];
		}
		
		public static OverrideType byName(String name)
		{
			for(OverrideType type : OverrideType.values())
			{
				if(type.name.equals(name))
				{
					return type;
				}
			}
			return NO_OVERRIDE;
		}

		@Override
		public String getSerializedName()
		{
			return this.name;
		}
	}
}
