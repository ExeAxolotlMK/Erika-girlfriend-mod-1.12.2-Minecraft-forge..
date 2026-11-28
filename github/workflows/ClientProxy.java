package com.example.erikamod.client;

import com.example.erikamod.entity.EntityErika;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityErika.class, RenderErika::new);
    }
}
