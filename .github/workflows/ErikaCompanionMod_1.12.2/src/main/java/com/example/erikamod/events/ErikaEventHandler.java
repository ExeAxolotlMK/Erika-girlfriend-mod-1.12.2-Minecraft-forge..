package com.example.erikamod.events;

import com.example.erikamod.ErikaMod;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ErikaEventHandler {

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ErikaMod.BRAIN.tick(FMLCommonHandler.instance().getMinecraftServerInstance());
        }
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        if (event.getPlayer() != null && event.getMessage() != null) {
            ErikaMod.BRAIN.onPlayerChat(event.getPlayer(), event.getMessage());
        }
    }

    @SubscribeEvent
    public void onPlayerHurt(LivingHurtEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();
            ErikaMod.BRAIN.onPlayerHurt(player, event.getAmount());
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.getPlayer();
            String blockName = event.getState().getBlock().getLocalizedName();
            ErikaMod.BRAIN.onBlockBroken(player, blockName);
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            ErikaMod.BRAIN.onPlayerLogin((EntityPlayerMP) event.player);
        }
    }
    }
