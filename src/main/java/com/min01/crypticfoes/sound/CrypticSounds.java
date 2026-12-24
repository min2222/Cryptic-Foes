package com.min01.crypticfoes.sound;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticSounds 
{
	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, CrypticFoes.MOD_ID);

	public static final Supplier<SoundEvent> HOWLER_IDLE = registerSound("howler_idle");
	public static final Supplier<SoundEvent> HOWLER_HURT = registerSound("howler_hurt");
	public static final Supplier<SoundEvent> HOWLER_DEATH = registerSound("howler_death");
	public static final Supplier<SoundEvent> HOWLER_SCREAM = registerSound("howler_scream");
	public static final Supplier<SoundEvent> HOWLER_LAND = registerSound("howler_land");
	public static final Supplier<SoundEvent> HOWLER_SLEEP = registerSound("howler_sleep");
	public static final Supplier<SoundEvent> HOWLER_PUNCH = registerSound("howler_punch");
	public static final Supplier<SoundEvent> HOWLER_FLY = registerSound("howler_fly");
	public static final Supplier<SoundEvent> HOWLER_FLY_START = registerSound("howler_fly_start");
	public static final Supplier<SoundEvent> HOWLER_FLY_END = registerSound("howler_fly_end");
	
	public static final Supplier<SoundEvent> CAVE_SALAD_BURP = registerSound("cave_salad_burp");
	
	public static final Supplier<SoundEvent> MONSTROUS_HORN_INHALE = registerSound("monstrous_horn_inhale");
	public static final Supplier<SoundEvent> MONSTROUS_HORN_SCREAM = registerSound("monstrous_horn_scream");
	
	public static final Supplier<SoundEvent> SCREAMER_WORK = registerSound("screamer_work");
	public static final Supplier<SoundEvent> SCREAMER_SWITCH = registerSound("screamer_switch");
	
	public static final Supplier<SoundEvent> SILENCING_BLEND_OFF = registerSound("silencing_blend_off");
	public static final Supplier<SoundEvent> SILENCING_BLEND_ON = registerSound("silencing_blend_on");
	
	public static Supplier<SoundEvent> registerSound(String name) 
	{
		return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(CrypticFoes.location(name)));
    }
}
