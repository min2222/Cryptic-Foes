package com.min01.crypticfoes.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class CrypticConfig 
{
	public static final ModConfigSpec CONFIG_SPEC = build();

	//client;
	public static ModConfigSpec.BooleanValue cameraShakes;
	public static ModConfigSpec.BooleanValue debugHowlerRange;
	
	//common;
	public static ModConfigSpec.BooleanValue enableFarmersDelightCompat;
	public static ModConfigSpec.BooleanValue useFullHowlerRange;
	
    public static ModConfigSpec build() 
    {
    	ModConfigSpec.Builder config = new ModConfigSpec.Builder();
    	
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
