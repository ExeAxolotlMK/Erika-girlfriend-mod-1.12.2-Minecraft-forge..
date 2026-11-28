package com.example.erikamod;

import com.example.erikamod.ai.ErikaBrain;
import com.example.erikamod.entity.EntityErika;
import com.example.erikamod.events.ErikaEventHandler;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod(
    modid = ErikaMod.MODID,
    name = ErikaMod.NAME,
    version = ErikaMod.VERSION
)
public class ErikaMod {

    public static final String MODID = "erikamod";
    public static final String NAME = "Erika AI Companion";
    public static final String VERSION = "1.1.0";

    @SidedProxy(
        clientSide = "com.example.erikamod.client.ClientProxy",
        serverSide = "com.example.erikamod.client.CommonProxy"
    )
    public static com.example.erikamod.client.CommonProxy proxy;

    public static final ErikaBrain BRAIN = new ErikaBrain();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        EntityRegistry.registerModEntity(
            new ResourceLocation(MODID, "erika"),
            EntityErika.class,
            "erika",
            1,
            this,
            80,
            3,
            true,
            0xF4B2CC,
            0x2A2A30
        );
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new ErikaEventHandler());
    }

    @Mod.EventHandler
    public void onServerStopping(FMLServerStoppingEvent event) {
        BRAIN.flushJournal();
    }
  }
