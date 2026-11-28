package com.example.erikamod.client;

import com.example.erikamod.ErikaMod;
import com.example.erikamod.entity.EntityErika;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

public class RenderErika extends RenderBiped<EntityErika> {

    private static final ResourceLocation ERIKA_TEXTURE =
        new ResourceLocation(ErikaMod.MODID, "textures/entity/erika.png");

    public RenderErika(RenderManager renderManager) {
        super(renderManager, new ModelErika(), 0.5F);
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityErika entity) {
        return ERIKA_TEXTURE;
    }
}
