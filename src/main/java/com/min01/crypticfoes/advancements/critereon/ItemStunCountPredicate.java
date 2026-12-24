package com.min01.crypticfoes.advancements.critereon;

import java.util.function.Predicate;

import com.min01.crypticfoes.item.component.CrypticDataComponentTypes;
import com.min01.crypticfoes.item.component.HornCharge;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.critereon.SingleComponentItemPredicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

public record ItemStunCountPredicate(ItemStunCountPredicate.StunCountPredicate predicate) implements SingleComponentItemPredicate<HornCharge>
{
	public static final Codec<ItemStunCountPredicate> CODEC = ItemStunCountPredicate.StunCountPredicate.CODEC.xmap(ItemStunCountPredicate::new, ItemStunCountPredicate::predicate);

	@Override
	public DataComponentType<HornCharge> componentType()
	{
		return CrypticDataComponentTypes.HORN_CHARGE.get();
	}

	@Override
	public boolean matches(ItemStack stack, HornCharge value)
	{
		return this.predicate.test(value);
	}

	public static record StunCountPredicate(int stunCount) implements Predicate<HornCharge>
	{
		public static final Codec<ItemStunCountPredicate.StunCountPredicate> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("stun_count").forGetter(ItemStunCountPredicate.StunCountPredicate::stunCount)).apply(instance, ItemStunCountPredicate.StunCountPredicate::new));

		@Override
		public boolean test(HornCharge charge)
		{
			return this.stunCount == charge.stunCount();
		}
	}
}
