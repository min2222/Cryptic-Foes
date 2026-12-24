package com.min01.crypticfoes.item.component;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticDataComponentTypes
{
	public static final DeferredRegister.DataComponents  DATA_COMPONENT_TYPES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CrypticFoes.MOD_ID);

	public static final Supplier<DataComponentType<HornCharge>> HORN_CHARGE = DATA_COMPONENT_TYPES.registerComponentType("horn_charge", builder -> builder.persistent(HornCharge.CODEC).networkSynchronized(HornCharge.STREAM_CODEC));
}
