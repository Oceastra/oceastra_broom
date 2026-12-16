package com.oceastra.oceastra_broom.client.render;
// Made with Blockbench 5.1.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

import static com.oceastra.oceastra_broom.ModMain.MODID;

import javax.annotation.Nonnull;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class MarisaPendantModel<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(MODID, "marisa_pendant"), "main");
	private final ModelPart moveable;
	private final ModelPart chains;
	private final ModelPart marisa;

	public MarisaPendantModel(ModelPart root) {
		this.moveable = root.getChild("moveable");
		this.chains = this.moveable.getChild("chains");
		this.marisa = this.moveable.getChild("marisa");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition moveable = partdefinition.addOrReplaceChild("moveable", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition chains = moveable.addOrReplaceChild("chains", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r1 = chains.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(58, 54).addBox(7.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(58, 56).addBox(7.0F, -4.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 61).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(4, 61).addBox(9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3F, -10.0F, -7.9F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r2 = chains.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(58, 58).addBox(7.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 59).addBox(7.0F, -4.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 61).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 61).addBox(9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.2F, -8.0F, -0.5F, 3.1416F, 0.0F, 0.0F));

		PartDefinition cube_r3 = chains.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(52, 59).addBox(7.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(60, 0).addBox(7.0F, -4.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(16, 61).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(20, 61).addBox(9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3F, -6.0F, -7.9F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r4 = chains.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(60, 2).addBox(7.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(24, 61).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(44, 61).addBox(9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.2F, -4.0F, -0.5F, 3.1416F, 0.0F, 0.0F));

		PartDefinition cube_r5 = chains.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(60, 4).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.2F, -0.5F, 0.0F, 3.1416F, 0.0F, 0.0F));

		PartDefinition marisa = moveable.addOrReplaceChild("marisa", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition body_r1 = marisa.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(40, 35).addBox(-2.0F, -14.0F, -2.0F, 2.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(24, 25).addBox(-3.0F, -18.0F, -3.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(18, 36).addBox(-1.0F, -9.0F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(58, 10).addBox(-1.0F, -5.0F, 1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(40, 53).addBox(-1.0F, -9.0F, -2.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(52, 57).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(48, 16).addBox(-4.0F, -20.0F, 5.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 0).addBox(-5.0F, -20.0F, -5.0F, 8.0F, 1.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(22, 35).addBox(3.0F, -20.0F, -4.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(50, 0).addBox(4.0F, -20.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(30, 58).addBox(-2.0F, -20.0F, 6.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(24, 11).addBox(-4.0F, -21.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(20, 54).addBox(-3.0F, -21.0F, -4.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(48, 18).addBox(-4.0F, -20.0F, -6.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(58, 52).addBox(-2.0F, -20.0F, -7.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(50, 5).addBox(-7.0F, -20.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(0, 36).addBox(-6.0F, -20.0F, -4.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(44, 51).addBox(-5.0F, -21.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(24, 18).addBox(-4.0F, -22.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(18, 44).addBox(-3.0F, -23.0F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(48, 20).addBox(-3.0F, -24.0F, -1.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
				.texOffs(10, 45).addBox(-3.0F, -25.0F, 0.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(54, 30).addBox(-3.0F, -26.0F, 1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(54, 24).addBox(-3.0F, -21.0F, 3.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 51).addBox(2.0F, -21.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(28, 65).addBox(-2.0F, -14.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 64).addBox(-2.0F, -13.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(60, 64).addBox(-2.0F, -12.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 58).addBox(-2.0F, -11.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 54).addBox(-2.0F, -12.0F, 4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 56).addBox(-2.0F, -11.0F, 4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 52).addBox(-2.0F, -13.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 50).addBox(-2.0F, -14.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(54, 52).addBox(1.0F, -18.0F, 3.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(36, 55).addBox(0.0F, -18.0F, 4.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 29).addBox(-3.0F, -19.0F, -3.0F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(62, 34).addBox(1.0F, -18.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 36).addBox(1.0F, -18.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(18, 56).addBox(1.0F, -18.0F, -4.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 16).addBox(1.0F, -14.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(48, 61).addBox(1.0F, -14.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(60, 50).addBox(0.0F, -14.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(52, 61).addBox(-2.0F, -14.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(14, 56).addBox(-1.0F, -18.0F, 3.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(10, 54).addBox(-3.0F, -19.0F, 3.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(6, 56).addBox(-2.0F, -18.0F, 4.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(10, 56).addBox(-3.0F, -18.0F, 3.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(36, 0).addBox(-4.0F, -18.0F, -3.0F, 1.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(34, 60).addBox(-3.0F, -14.0F, 2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(54, 44).addBox(-4.0F, -14.0F, 0.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(54, 48).addBox(-5.0F, -12.0F, 0.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(30, 49).addBox(-4.0F, -14.0F, -2.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(40, 58).addBox(-5.0F, -12.0F, -3.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(60, 47).addBox(-3.0F, -14.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(44, 44).addBox(-5.0F, -17.0F, -2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(60, 44).addBox(-3.0F, -14.0F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(48, 56).addBox(-3.0F, -18.0F, -4.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(44, 56).addBox(-2.0F, -18.0F, -5.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(30, 53).addBox(-3.0F, -19.0F, -4.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(22, 56).addBox(0.0F, -18.0F, -5.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(26, 56).addBox(-1.0F, -18.0F, -4.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 32).addBox(0.0F, -14.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(32, 65).addBox(0.0F, -13.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(58, 60).addBox(-3.0F, -14.0F, -5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(48, 65).addBox(1.0F, -12.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 18).addBox(-1.0F, -14.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 30).addBox(-2.0F, -14.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.1F, -33.5F, 1.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r6 = marisa.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(38, 62).addBox(0.0F, -11.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 38).addBox(0.0F, -11.0F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(10, 49).addBox(0.0F, -10.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(0, 45).addBox(1.0F, -9.0F, -2.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(18, 41).addBox(0.0F, -9.0F, 2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 62).addBox(1.0F, -7.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(48, 63).addBox(0.0F, -7.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 64).addBox(-1.0F, -7.0F, 4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(4, 64).addBox(-2.0F, -7.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 6).addBox(-3.0F, -7.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 64).addBox(-3.0F, -7.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 48).addBox(-4.0F, -7.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 26).addBox(-4.0F, -6.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 28).addBox(-4.0F, -6.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(36, 64).addBox(-4.0F, -6.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(40, 64).addBox(-4.0F, -6.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 8).addBox(-5.0F, -7.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 10).addBox(-4.0F, -7.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 64).addBox(-5.0F, -7.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 12).addBox(-4.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(52, 39).addBox(-5.0F, -6.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(64, 14).addBox(-4.0F, -7.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(16, 64).addBox(-3.0F, -7.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 44).addBox(-2.0F, -7.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 46).addBox(-3.0F, -6.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(20, 64).addBox(-2.0F, -7.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 60).addBox(1.0F, -7.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 42).addBox(2.0F, -7.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(30, 55).addBox(-2.0F, -9.0F, 3.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(58, 12).addBox(-2.0F, -10.0F, 2.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(20, 49).addBox(-3.0F, -10.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(60, 6).addBox(-3.0F, -9.0F, 2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(48, 10).addBox(-4.0F, -9.0F, -2.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(60, 20).addBox(-3.0F, -9.0F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(58, 14).addBox(-2.0F, -10.0F, -3.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 56).addBox(-2.0F, -9.0F, -4.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(30, 60).addBox(0.0F, -9.0F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(32, 63).addBox(0.0F, -7.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(44, 64).addBox(1.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 20).addBox(1.0F, -6.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 22).addBox(1.0F, -6.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(24, 64).addBox(1.0F, -6.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(64, 24).addBox(1.0F, -6.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(54, 28).addBox(-3.0F, -6.0F, 4.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(52, 63).addBox(0.0F, -7.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(56, 63).addBox(-1.0F, -7.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(54, 26).addBox(-3.0F, -6.0F, -5.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(62, 40).addBox(2.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(28, 63).addBox(1.0F, -7.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(52, 34).addBox(2.0F, -6.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.1F, -32.5F, 1.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r7 = marisa.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(0, 5).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.9F, -12.5F, 4.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r8 = marisa.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(4, 4).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.9F, -13.5F, 5.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r9 = marisa.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(4, 6).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.9F, -11.5F, 3.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r10 = marisa.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.9F, -12.5F, 3.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r11 = marisa.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(4, 8).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.9F, -12.5F, 2.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r12 = marisa.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(0, 11).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.9F, -11.5F, 2.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r13 = marisa.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(4, 11).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.9F, -10.5F, 2.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r14 = marisa.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(4, 0).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.9F, -12.5F, 5.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r15 = marisa.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(3, 2).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.1F, -12.5F, 6.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r16 = marisa.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.9F, -13.5F, 6.4F, 0.0F, -1.5708F, -3.1416F));

		PartDefinition cube_r17 = marisa.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(0, 3).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.9F, -14.5F, 6.4F, 0.0F, -1.5708F, -3.1416F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}
	@Override
	public void setupAnim(@Nonnull Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(@Nonnull PoseStack poseStack, @Nonnull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int packedColor) {
		moveable.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
		//strip.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
	}
}