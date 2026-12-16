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
import org.jetbrains.annotations.NotNull;

public class BroomEntityModel<T extends Entity> extends EntityModel<T> {
    // This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "oceastra_broom"), "main");
    private final ModelPart all;
    private final ModelPart stick;
    private final ModelPart ring;
    private final ModelPart bag;
    private final ModelPart tail;
    private final ModelPart tie;

    public BroomEntityModel(ModelPart root) {
        this.all = root.getChild("all");
        this.stick = this.all.getChild("stick");
        this.ring = this.all.getChild("ring");
        this.bag = this.all.getChild("bag");
        this.tail = this.all.getChild("tail");
        this.tie = this.all.getChild("tie");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition all = partdefinition.addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 2.0F, -5.0F, -0.0436F, 0.0F, -3.1416F));

        PartDefinition stick = all.addOrReplaceChild("stick", CubeListBuilder.create().texOffs(18, 14).addBox(-1.0F, -2.0F, -8.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 1.0F));

        PartDefinition cube_r1 = stick.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(46, 60).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0212F, 24.5578F, -0.9076F, 0.0F, 0.0F));

        PartDefinition cube_r2 = stick.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(60, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.9531F, 24.0402F, 1.7104F, 0.0F, 0.0F));

        PartDefinition cube_r3 = stick.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.9154F, 12.9667F, 0.2618F, 0.0F, 0.0F));

        PartDefinition cube_r4 = stick.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.3053F, 5.9933F, 0.0873F, 0.0F, 0.0F));

        PartDefinition cube_r5 = stick.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, 23).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0436F, 0.0F, 0.0F));

        PartDefinition ring = all.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(42, 10).addBox(-0.65F, 0.35F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(44, 51).addBox(-1.45F, -1.35F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(50, 63).addBox(0.35F, -1.35F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(14, 32).addBox(-1.45F, -0.65F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.05F, -2.0045F, 21.6903F, 0.2618F, 0.0F, 0.0F));

        PartDefinition bag = all.addOrReplaceChild("bag", CubeListBuilder.create().texOffs(16, 55).addBox(-1.0F, -3.5035F, -7.5886F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 52).addBox(-1.0F, -2.1471F, 2.6383F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, -7.0F));

        PartDefinition cube_r6 = bag.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(20, 51).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.1471F, 0.0F, 2.6383F, 0.0F, 0.0F, -1.5708F));

        PartDefinition cube_r7 = bag.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(24, 58).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 0.0F, 1.0F, 0.6109F, 0.0F, -1.5708F));

        PartDefinition cube_r8 = bag.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(28, 51).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.1471F, 2.6383F, 0.0F, 0.0F, -3.1416F));

        PartDefinition cube_r9 = bag.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(32, 58).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, 1.0F, 0.6109F, 0.0F, -3.1416F));

        PartDefinition cube_r10 = bag.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(36, 51).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.1471F, 0.0F, 2.6383F, 0.0F, 0.0F, 1.5708F));

        PartDefinition cube_r11 = bag.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(58, 41).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 0.0F, 1.0F, 0.6109F, 0.0F, 1.5708F));

        PartDefinition cube_r12 = bag.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(0, 59).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 1.0F, 0.6109F, 0.0F, 0.0F));

        PartDefinition cube_r13 = bag.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(56, 25).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.495F, -0.495F, 0.0F, -0.7854F, 0.0F, -0.7854F));

        PartDefinition cube_r14 = bag.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.995F, -1.995F, -0.7071F, -0.2182F, 0.0F, -0.7854F));

        PartDefinition cube_r15 = bag.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(56, 28).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.7602F, -2.7602F, -5.5886F, 0.0F, 0.0F, -0.7854F));

        PartDefinition cube_r16 = bag.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(56, 31).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5657F, -0.5657F, 0.0F, -0.7854F, 0.0F, 0.7854F));

        PartDefinition cube_r17 = bag.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(32, 23).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0657F, -2.0657F, -0.7071F, -0.2182F, 0.0F, 0.7854F));

        PartDefinition cube_r18 = bag.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(40, 57).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.8309F, -2.8309F, -5.5886F, 0.0F, 0.0F, 0.7854F));

        PartDefinition cube_r19 = bag.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(48, 57).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5657F, 0.5657F, 0.0F, -0.7854F, 0.0F, -2.3562F));

        PartDefinition cube_r20 = bag.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(32, 29).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0657F, 2.0657F, -0.7071F, -0.2182F, 0.0F, -2.3562F));

        PartDefinition cube_r21 = bag.addOrReplaceChild("cube_r21", CubeListBuilder.create().texOffs(56, 57).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.8309F, 2.8309F, -5.5886F, 0.0F, 0.0F, -2.3562F));

        PartDefinition cube_r22 = bag.addOrReplaceChild("cube_r22", CubeListBuilder.create().texOffs(8, 58).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5657F, 0.5657F, 0.0F, -0.7854F, 0.0F, 2.3562F));

        PartDefinition cube_r23 = bag.addOrReplaceChild("cube_r23", CubeListBuilder.create().texOffs(14, 35).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0657F, 2.0657F, -0.7071F, -0.2182F, 0.0F, 2.3562F));

        PartDefinition cube_r24 = bag.addOrReplaceChild("cube_r24", CubeListBuilder.create().texOffs(52, 38).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.8309F, 2.8309F, -5.5886F, 0.0F, 0.0F, 2.3562F));

        PartDefinition cube_r25 = bag.addOrReplaceChild("cube_r25", CubeListBuilder.create().texOffs(8, 55).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.3F, 0.0F, -0.7854F, 0.0F, 0.0F));

        PartDefinition cube_r26 = bag.addOrReplaceChild("cube_r26", CubeListBuilder.create().texOffs(18, 23).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.4213F, -0.7071F, -0.2182F, 0.0F, 0.0F));

        PartDefinition cube_r27 = bag.addOrReplaceChild("cube_r27", CubeListBuilder.create().texOffs(24, 55).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3F, 0.0F, 0.0F, -0.7854F, 0.0F, 1.5708F));

        PartDefinition cube_r28 = bag.addOrReplaceChild("cube_r28", CubeListBuilder.create().texOffs(28, 0).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.4213F, 0.0F, -0.7071F, -0.2182F, 0.0F, 1.5708F));

        PartDefinition cube_r29 = bag.addOrReplaceChild("cube_r29", CubeListBuilder.create().texOffs(32, 55).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5035F, 0.0F, -5.5886F, 0.0F, 0.0F, 1.5708F));

        PartDefinition cube_r30 = bag.addOrReplaceChild("cube_r30", CubeListBuilder.create().texOffs(0, 56).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.3F, 0.0F, 0.0F, -0.7854F, 0.0F, -1.5708F));

        PartDefinition cube_r31 = bag.addOrReplaceChild("cube_r31", CubeListBuilder.create().texOffs(28, 6).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.4213F, 0.0F, -0.7071F, -0.2182F, 0.0F, -1.5708F));

        PartDefinition cube_r32 = bag.addOrReplaceChild("cube_r32", CubeListBuilder.create().texOffs(56, 4).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5035F, 0.0F, -5.5886F, 0.0F, 0.0F, -1.5708F));

        PartDefinition cube_r33 = bag.addOrReplaceChild("cube_r33", CubeListBuilder.create().texOffs(56, 7).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -0.7854F, 0.0F, -3.1416F));

        PartDefinition cube_r34 = bag.addOrReplaceChild("cube_r34", CubeListBuilder.create().texOffs(18, 29).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.4213F, -0.7071F, -0.2182F, 0.0F, -3.1416F));

        PartDefinition cube_r35 = bag.addOrReplaceChild("cube_r35", CubeListBuilder.create().texOffs(56, 22).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.5035F, -5.5886F, 0.0F, 0.0F, -3.1416F));

        PartDefinition cube_r36 = bag.addOrReplaceChild("cube_r36", CubeListBuilder.create().texOffs(60, 51).addBox(0.0F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -3.5035F, -5.5886F, 0.0F, 0.0F, 0.2618F));

        PartDefinition cube_r37 = bag.addOrReplaceChild("cube_r37", CubeListBuilder.create().texOffs(36, 12).addBox(0.0F, 0.0F, -5.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -2.4213F, -0.7071F, -0.211F, 0.056F, 0.2559F));

        PartDefinition cube_r38 = bag.addOrReplaceChild("cube_r38", CubeListBuilder.create().texOffs(52, 60).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -3.5035F, -5.5886F, 0.0F, 0.0F, -0.3491F));

        PartDefinition cube_r39 = bag.addOrReplaceChild("cube_r39", CubeListBuilder.create().texOffs(28, 35).addBox(-1.0F, 0.0F, -5.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -2.4213F, -0.7071F, -0.2054F, -0.0741F, -0.3414F));

        PartDefinition cube_r40 = bag.addOrReplaceChild("cube_r40", CubeListBuilder.create().texOffs(60, 54).addBox(0.0F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5035F, 1.0F, -5.5886F, 0.0F, 0.0F, 1.8326F));

        PartDefinition cube_r41 = bag.addOrReplaceChild("cube_r41", CubeListBuilder.create().texOffs(0, 38).addBox(0.0F, 0.0F, -5.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.4213F, 1.0F, -0.7071F, -0.211F, 0.056F, 1.8267F));

        PartDefinition cube_r42 = bag.addOrReplaceChild("cube_r42", CubeListBuilder.create().texOffs(58, 60).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5035F, -1.0F, -5.5886F, 0.0F, 0.0F, 1.309F));

        PartDefinition cube_r43 = bag.addOrReplaceChild("cube_r43", CubeListBuilder.create().texOffs(40, 35).addBox(-1.0F, 0.0F, -5.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.4213F, -1.0F, -0.7071F, -0.211F, -0.056F, 1.3149F));

        PartDefinition cube_r44 = bag.addOrReplaceChild("cube_r44", CubeListBuilder.create().texOffs(8, 61).addBox(0.0F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 3.5035F, -5.5886F, 0.0F, 0.0F, -2.8798F));

        PartDefinition cube_r45 = bag.addOrReplaceChild("cube_r45", CubeListBuilder.create().texOffs(12, 41).addBox(0.0F, 0.0F, -5.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 2.4213F, -0.7071F, -0.211F, 0.056F, -2.8857F));

        PartDefinition cube_r46 = bag.addOrReplaceChild("cube_r46", CubeListBuilder.create().texOffs(14, 61).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 3.5035F, -5.5886F, 0.0F, 0.0F, 2.8798F));

        PartDefinition cube_r47 = bag.addOrReplaceChild("cube_r47", CubeListBuilder.create().texOffs(24, 41).addBox(-1.0F, 0.0F, -5.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 2.4213F, -0.7071F, -0.211F, -0.056F, 2.8857F));

        PartDefinition cube_r48 = bag.addOrReplaceChild("cube_r48", CubeListBuilder.create().texOffs(20, 61).addBox(0.0F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5035F, -1.0F, -5.5886F, 0.0F, 0.0F, -1.2217F));

        PartDefinition cube_r49 = bag.addOrReplaceChild("cube_r49", CubeListBuilder.create().texOffs(36, 41).addBox(0.0F, 0.0F, -5.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.4213F, -1.0F, -0.7071F, -0.2066F, 0.0705F, -1.2465F));

        PartDefinition cube_r50 = bag.addOrReplaceChild("cube_r50", CubeListBuilder.create().texOffs(26, 61).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5035F, 1.0F, -5.5886F, 0.0F, 0.0F, -1.8326F));

        PartDefinition cube_r51 = bag.addOrReplaceChild("cube_r51", CubeListBuilder.create().texOffs(42, 0).addBox(-1.0F, 0.0F, -5.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.4213F, 1.0F, -0.7071F, -0.211F, -0.056F, -1.8267F));

        PartDefinition tail = all.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(58, 10).addBox(-1.0F, -2.2F, -4.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(60, 34).addBox(-0.5F, 0.4F, -4.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, -14.0F));

        PartDefinition cube_r52 = tail.addOrReplaceChild("cube_r52", CubeListBuilder.create().texOffs(46, 26).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.1213F, -2.1213F, 0.0F, -0.2618F, 0.0F, -0.7854F));

        PartDefinition cube_r53 = tail.addOrReplaceChild("cube_r53", CubeListBuilder.create().texOffs(46, 30).addBox(-1.0F, 1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.1213F, -2.1213F, 0.0F, -0.4363F, 0.0F, -0.7854F));

        PartDefinition cube_r54 = tail.addOrReplaceChild("cube_r54", CubeListBuilder.create().texOffs(50, 49).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.1213F, 2.1213F, 0.0F, -0.2618F, 0.0F, 2.3562F));

        PartDefinition cube_r55 = tail.addOrReplaceChild("cube_r55", CubeListBuilder.create().texOffs(10, 51).addBox(-1.0F, 1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.1213F, 2.1213F, 0.0F, -0.4363F, 0.0F, 2.3562F));

        PartDefinition cube_r56 = tail.addOrReplaceChild("cube_r56", CubeListBuilder.create().texOffs(0, 48).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, -0.2618F, 0.0F, -1.5708F));

        PartDefinition cube_r57 = tail.addOrReplaceChild("cube_r57", CubeListBuilder.create().texOffs(48, 10).addBox(-1.0F, 1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, -0.4363F, 0.0F, -1.5708F));

        PartDefinition cube_r58 = tail.addOrReplaceChild("cube_r58", CubeListBuilder.create().texOffs(50, 18).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, -0.2618F, 0.0F, 1.5708F));

        PartDefinition cube_r59 = tail.addOrReplaceChild("cube_r59", CubeListBuilder.create().texOffs(50, 45).addBox(-1.0F, 1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, -0.4363F, 0.0F, 1.5708F));

        PartDefinition cube_r60 = tail.addOrReplaceChild("cube_r60", CubeListBuilder.create().texOffs(30, 47).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.1213F, 2.1213F, 0.0F, -0.2618F, 0.0F, -2.3562F));

        PartDefinition cube_r61 = tail.addOrReplaceChild("cube_r61", CubeListBuilder.create().texOffs(40, 47).addBox(-1.0F, 1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.1213F, 2.1213F, 0.0F, -0.4363F, 0.0F, -2.3562F));

        PartDefinition cube_r62 = tail.addOrReplaceChild("cube_r62", CubeListBuilder.create().texOffs(48, 14).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.1213F, -2.1213F, 0.0F, -0.2618F, 0.0F, 0.7854F));

        PartDefinition cube_r63 = tail.addOrReplaceChild("cube_r63", CubeListBuilder.create().texOffs(48, 41).addBox(-1.0F, 1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.1213F, -2.1213F, 0.0F, -0.4363F, 0.0F, 0.7854F));

        PartDefinition cube_r64 = tail.addOrReplaceChild("cube_r64", CubeListBuilder.create().texOffs(10, 47).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.2618F, 0.0F, -3.1416F));

        PartDefinition cube_r65 = tail.addOrReplaceChild("cube_r65", CubeListBuilder.create().texOffs(20, 47).addBox(-1.0F, 1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.4363F, 0.0F, -3.1416F));

        PartDefinition cube_r66 = tail.addOrReplaceChild("cube_r66", CubeListBuilder.create().texOffs(0, 44).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.2618F, 0.0F, 0.0F));

        PartDefinition cube_r67 = tail.addOrReplaceChild("cube_r67", CubeListBuilder.create().texOffs(46, 22).addBox(-1.0F, 1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.4363F, 0.0F, 0.0F));

        PartDefinition cube_r68 = tail.addOrReplaceChild("cube_r68", CubeListBuilder.create().texOffs(58, 13).addBox(-1.0F, -2.2F, -19.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 15.0F, 0.0F, 0.0F, 2.0944F));

        PartDefinition cube_r69 = tail.addOrReplaceChild("cube_r69", CubeListBuilder.create().texOffs(40, 60).addBox(-0.5F, -2.4F, -2.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, -1.0472F));

        PartDefinition cube_r70 = tail.addOrReplaceChild("cube_r70", CubeListBuilder.create().texOffs(60, 44).addBox(-0.5F, -2.4F, -2.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 1.0472F));

        PartDefinition cube_r71 = tail.addOrReplaceChild("cube_r71", CubeListBuilder.create().texOffs(16, 58).addBox(-1.0F, -2.2F, -19.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 15.0F, 0.0F, 0.0F, -2.0944F));

        PartDefinition tie = all.addOrReplaceChild("tie", CubeListBuilder.create().texOffs(40, 55).addBox(0.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(62, 0).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(46, 63).addBox(-2.0F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(28, 12).addBox(-2.0F, -1.0F, -1.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5F, 0.5F, -5.5F));

        PartDefinition cube_r72 = tie.addOrReplaceChild("cube_r72", CubeListBuilder.create().texOffs(60, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -0.7958F, -0.5581F, -0.48F, 0.0F, 0.0F));

        PartDefinition cube_r73 = tie.addOrReplaceChild("cube_r73", CubeListBuilder.create().texOffs(36, 18).addBox(0.0F, -1.0F, -1.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.5958F, 1.748F, -1.8824F, -0.4031F, -0.268F, -0.5558F));

        PartDefinition cube_r74 = tie.addOrReplaceChild("cube_r74", CubeListBuilder.create().texOffs(42, 6).addBox(-4.0F, -1.0F, -1.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5958F, 1.748F, -1.8824F, -0.4031F, 0.268F, 0.5558F));

        PartDefinition cube_r75 = tie.addOrReplaceChild("cube_r75", CubeListBuilder.create().texOffs(60, 19).addBox(0.0F, -1.0F, -1.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.4283F, -0.4822F, -0.1577F, -0.6015F, -0.6283F, 0.2361F));

        PartDefinition cube_r76 = tie.addOrReplaceChild("cube_r76", CubeListBuilder.create().texOffs(32, 61).addBox(1.0F, -1.0F, -3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.4283F, 0.2104F, 1.1728F, -0.4765F, -0.0603F, -0.1163F));

        PartDefinition cube_r77 = tie.addOrReplaceChild("cube_r77", CubeListBuilder.create().texOffs(44, 53).addBox(0.0F, -1.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.4283F, -0.944F, -1.0447F, -0.7492F, -0.8337F, 0.4558F));

        PartDefinition cube_r78 = tie.addOrReplaceChild("cube_r78", CubeListBuilder.create().texOffs(52, 34).addBox(1.0F, -1.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5631F, -0.1362F, 0.7896F, -0.4765F, -0.0603F, -0.1163F));

        PartDefinition cube_r79 = tie.addOrReplaceChild("cube_r79", CubeListBuilder.create().texOffs(60, 38).addBox(0.0F, -1.0F, -1.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5717F, -0.944F, -1.0447F, -2.5878F, 0.5146F, -2.6988F));

        PartDefinition cube_r80 = tie.addOrReplaceChild("cube_r80", CubeListBuilder.create().texOffs(0, 62).addBox(1.0F, -1.0F, -3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5716F, -1.6366F, -2.3752F, -2.6651F, -0.0603F, -3.0253F));

        PartDefinition cube_r81 = tie.addOrReplaceChild("cube_r81", CubeListBuilder.create().texOffs(52, 53).addBox(0.0F, -1.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5717F, -0.4822F, -0.1577F, -2.4799F, 0.7302F, -2.5151F));

        PartDefinition cube_r82 = tie.addOrReplaceChild("cube_r82", CubeListBuilder.create().texOffs(54, 0).addBox(1.0F, -1.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5631F, -1.5215F, -1.8714F, -2.6651F, -0.0603F, -3.0253F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(@NotNull Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay, int packedColor) {
        all.render(poseStack, vertexConsumer, packedLight, packedOverlay);
    }
}