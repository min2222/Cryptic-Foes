package com.min01.crypticfoes.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class CrypticConfig 
{
	public static final ModConfigSpec CONFIG_SPEC = build();
	
	public static ModConfigSpec.BooleanValue cameraShakes;
	public static ModConfigSpec.BooleanValue enableFarmersDelightCompat;
	
    public static ModConfigSpec build() 
    {
    	ModConfigSpec.Builder config = new ModConfigSpec.Builder();
    	
    	config.push("Client");
    	cameraShakes = config.comment("whether camera shaking effects should be enabled in various situations.").define("cameraShakes", true);
        config.pop();
        
        config.push("Common");
        enableFarmersDelightCompat = config.comment("whether enable farmer's delight compat for some foods.").define("enableFarmersDelightCompat", true);
        config.pop();
        
        return config.build();
    }
}
