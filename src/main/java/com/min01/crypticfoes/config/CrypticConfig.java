package com.min01.crypticfoes.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class CrypticConfig 
{
	public static final ForgeConfigSpec CONFIG_SPEC = build();
	
	//client;
	public static ForgeConfigSpec.BooleanValue cameraShakes;
	public static ForgeConfigSpec.BooleanValue debugHowlerRange;
	
	//common;
	public static ForgeConfigSpec.BooleanValue enableFarmersDelightCompat;
	public static ForgeConfigSpec.BooleanValue useFullHowlerRange;
	
    public static ForgeConfigSpec build() 
    {
    	ForgeConfigSpec.Builder config = new ForgeConfigSpec.Builder();
    	
    	config.push("Client");
    	cameraShakes = config.comment("whether camera shaking effects should be enabled in various situations.").define("cameraShakes", true);
    	debugHowlerRange = config.comment("whether display debug particles for detection range of howler.").define("debugHowlerRange", false);
        config.pop();
        
        config.push("Common");
    	useFullHowlerRange = config.comment("whether to use full bounding box for detection range of howler.").define("useFullHowlerRange", false);
        enableFarmersDelightCompat = config.comment("whether enable farmer's delight compat for some foods.").define("enableFarmersDelightCompat", true);
        config.pop();
        
        return config.build();
    }
}
