package com.min01.crypticfoes.item.component;

import java.util.Objects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record HornCharge(boolean isScreaming, int screamingTick, int hornCharge, int stunCount)
{
	public static final HornCharge DEFAULT = new HornCharge(false, 0, 0, 0);
	
	public static final Codec<HornCharge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.BOOL.fieldOf("is_screaming").forGetter(HornCharge::isScreaming), 
			Codec.INT.fieldOf("screaming_tick").forGetter(HornCharge::screamingTick), 
			Codec.INT.fieldOf("horn_charge").forGetter(HornCharge::hornCharge), 
			Codec.INT.fieldOf("stun_count").forGetter(HornCharge::stunCount)).apply(instance, HornCharge::new));
	
	public static final StreamCodec<ByteBuf, HornCharge> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, HornCharge::isScreaming, 
			ByteBufCodecs.INT, HornCharge::screamingTick, 
			ByteBufCodecs.INT, HornCharge::hornCharge, 
			ByteBufCodecs.INT, HornCharge::stunCount, HornCharge::new);
	
	public HornCharge setScreaming(boolean isScreaming)
	{
		return new HornCharge(isScreaming, this.screamingTick, this.hornCharge, this.stunCount);
	}
	
	public HornCharge setScreamingTick(int screamingTick)
	{
		return new HornCharge(this.isScreaming, screamingTick, this.hornCharge, this.stunCount);
	}
	
	public HornCharge setHornCharge(int hornCharge)
	{
		return new HornCharge(this.isScreaming, this.screamingTick, hornCharge, this.stunCount);
	}
	
	public HornCharge setStunCount(int stunCount)
	{
		return new HornCharge(this.isScreaming, this.screamingTick, this.hornCharge, stunCount);
	}

    @Override
    public int hashCode()
    {
        return Objects.hash(this.isScreaming, this.screamingTick, this.hornCharge, this.stunCount);
    }
	
    @Override
    public boolean equals(Object obj)
    {
        if(obj == this)
        {
            return true;
        } 
        else 
        {
            return obj instanceof HornCharge charge && this.isScreaming == charge.isScreaming && this.screamingTick == charge.screamingTick && this.hornCharge == charge.hornCharge && this.stunCount == charge.stunCount;
        }
    }
}
