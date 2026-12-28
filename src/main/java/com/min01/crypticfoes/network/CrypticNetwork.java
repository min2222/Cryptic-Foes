package com.min01.crypticfoes.network;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class CrypticNetwork 
{
	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(CrypticFoes.location("main"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	
	public static void registerMessages()
	{
		int id = 0;
		CHANNEL.registerMessage(id++, UpdateModelPartPosPacket.class, UpdateModelPartPosPacket::write, UpdateModelPartPosPacket::read, UpdateModelPartPosPacket::handle);
		CHANNEL.registerMessage(id++, UpdateSilencingBlendPacket.class, UpdateSilencingBlendPacket::write, UpdateSilencingBlendPacket::read, UpdateSilencingBlendPacket::handle);
	}
	
    public static <MSG> void sendToServer(MSG message) 
    {
    	CHANNEL.sendToServer(message);
    }
    
    public static <MSG> void sendToAll(Level level, MSG message)
    {
    	if(level instanceof ServerLevel serverLevel)
    	{
        	for(ServerPlayer player : serverLevel.players()) 
        	{
        		sendToPlayer(message, player);
        	}
    	}
    }
    
    public static <MSG> void sendToPlayer(MSG msg, ServerPlayer player) 
    {
        CHANNEL.sendTo(msg, player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
    }
}
