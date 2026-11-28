package com.example.erikamod.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelErika extends ModelBiped {

    private final ModelRenderer chestDetail;

    public ModelErika() {
        super(0.0F, 0.0F, 64, 64);

        chestDetail = new ModelRenderer(this, 18, 22);
        chestDetail.setRotationPoint(0.0F, 0.0F, 0.0F);
        chestDetail.cubeList.add(new ModelBox(chestDetail, 18, 22, -3.0F, 2.5F, -2.6F, 6, 3, 2, -0.25F, false));
        this.bipedBody.addChild(chestDetail);
    }

    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
        this.bipedHead.render(scale);
        this.bipedBody.render(scale);
        this.bipedRightArm.render(scale);
        this.bipedLeftArm.render(scale);
        this.bipedRightLeg.render(scale);
        this.bipedLeftLeg.render(scale);
        if (this.bipedHeadwear != null) {
            this.bipedHeadwear.render(scale);
        }
    }
}
