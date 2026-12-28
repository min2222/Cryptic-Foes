package com.min01.crypticfoes.capabilities;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;

public class CrypticCapabilities
{
	public static final Capability<ISilencingBlendCapability> SILENCING_BLEND = CapabilityManager.get(new CapabilityToken<>() {});

	public static void onAttachLevelCapabilities(AttachCapabilitiesEvent<Level> event)
	{
		event.addCapability(SilencingBlendCapabilityImpl.ID, new ICapabilitySerializable<CompoundTag>()
		{
			private final LazyOptional<ISilencingBlendCapability> inst = LazyOptional.of(() ->
			{
				SilencingBlendCapabilityImpl impl = new SilencingBlendCapabilityImpl();
				impl.setLevel(event.getObject());
				return impl;
			});

			@NotNull
			@Override
			public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
			{
				return SILENCING_BLEND.orEmpty(cap, this.inst.cast());
			}

			@Override
			public CompoundTag serializeNBT()
			{
				return this.inst.orElseThrow(NullPointerException::new).serializeNBT();
			}

			@Override
			public void deserializeNBT(CompoundTag nbt)
			{
				this.inst.orElseThrow(NullPointerException::new).deserializeNBT(nbt);
			}
		});
	}
	
}
