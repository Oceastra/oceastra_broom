package com.oceastra.oceastra_broom.client.render;

// Made with Blockbench 5.1.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.oceastra.oceastra_broom.ModMain;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nonnull;

public class LanternPendantModel<T extends Entity> extends EntityModel<T> {
    // This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "lantern_pendant"), "main");
    private final ModelPart moveable;
    private final ModelPart chains;
    private final ModelPart lantern;

    public LanternPendantModel(ModelPart root) {
        this.moveable = root.getChild("moveable");
        this.chains = this.moveable.getChild("chains");
        this.lantern = this.moveable.getChild("lantern");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition moveable = partdefinition.addOrReplaceChild("moveable", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition chains = moveable.addOrReplaceChild("chains", CubeListBuilder.create(), PartPose.offset(0.2F, 0.0F, 0.0F));

        PartDefinition cube_r1 = chains.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(16, 13).addBox(7.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 15).addBox(7.0F, -4.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(6, 21).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(10, 21).addBox(9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3F, -10.0F, -7.9F, 0.0F, -1.5708F, -3.1416F));

        PartDefinition cube_r2 = chains.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(6, 19).addBox(7.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(12, 19).addBox(7.0F, -4.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(14, 21).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(18, 21).addBox(9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.2F, -8.0F, -0.5F, 3.1416F, 0.0F, 0.0F));

        PartDefinition cube_r3 = chains.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(16, 17).addBox(7.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 19).addBox(7.0F, -4.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 13).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 16).addBox(9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3F, -6.0F, -7.9F, 0.0F, -1.5708F, -3.1416F));

        PartDefinition cube_r4 = chains.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(18, 19).addBox(7.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 21).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 23).addBox(9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.2F, -4.0F, -0.5F, 3.1416F, 0.0F, 0.0F));

        PartDefinition cube_r5 = chains.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, 21).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.2F, -0.5F, 0.0F, 3.1416F, 0.0F, 0.0F));

        PartDefinition lantern = moveable.addOrReplaceChild("lantern", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -1.25F, -3.0F, 6.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 13).addBox(-2.0F, -3.25F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -13.35F, 0.0F, 0.0F, 0.0F, -3.1416F));

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

    }

    @Override
    public void renderToBuffer(@Nonnull PoseStack poseStack, @Nonnull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int packedColor) {
        moveable.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
    }
}