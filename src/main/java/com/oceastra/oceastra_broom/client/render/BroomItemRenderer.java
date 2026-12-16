package com.oceastra.oceastra_broom.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.oceastra.oceastra_broom.ModMain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class BroomItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation BROOM_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "textures/entity/broom.png");

    private BroomEntityModel<?> model;

    public BroomItemRenderer() {
        super(
                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels()
        );
    }

    private void ensureModel() {
        if (model == null) {
            ModelPart root = Minecraft.getInstance()
                    .getEntityModels()
                    .bakeLayer(BroomEntityModel.LAYER_LOCATION);
            model = new BroomEntityModel<>(root);
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {

        ensureModel();

        poseStack.pushPose();

        applyTransforms(poseStack, displayContext);

        VertexConsumer vertexConsumer = ItemRenderer.getFoilBuffer(
                buffer, model.renderType(BROOM_TEXTURE), false, stack.hasFoil()
        );

        model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, -1);

        poseStack.popPose();
    }

    private void applyTransforms(PoseStack poseStack, ItemDisplayContext context) {
        switch (context) {
            case GUI -> {
                // Centered in inventory slot, angled for 3D display
                poseStack.translate(0.5, 0.5, 0);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                poseStack.mulPose(Axis.XN.rotationDegrees(45));
                poseStack.mulPose(Axis.YN.rotationDegrees(45));
            }
            case THIRD_PERSON_RIGHT_HAND -> {
                // Right hand: +X moves right
                poseStack.translate(0.5, 0.36, 0.4);
                poseStack.scale(0.8f, 0.8f, 0.8f);
                poseStack.mulPose(Axis.YP.rotationDegrees(180));
                poseStack.mulPose(Axis.XN.rotationDegrees(90));
            }
            case THIRD_PERSON_LEFT_HAND -> {
                // Left hand: -X so it moves left (mirrored from right hand)
                poseStack.translate(0.5, 0.36, 0.4);
                poseStack.scale(0.8f, 0.8f, 0.8f);
                poseStack.mulPose(Axis.YP.rotationDegrees(180));
                poseStack.mulPose(Axis.XN.rotationDegrees(90));
            }
            case FIRST_PERSON_RIGHT_HAND -> {
                // 无论左手还是右手基准x偏移为0.5，才能把模型调整到枢轴中心
                poseStack.translate(1.0, -0.2, -0.5);
                poseStack.scale(1.0f, 1.0f, 1.0f);
                poseStack.mulPose(Axis.XN.rotationDegrees(120));
                poseStack.mulPose(Axis.ZP.rotationDegrees(180));
            }
            case FIRST_PERSON_LEFT_HAND -> {
                poseStack.translate(0.0, -0.2, -0.5);
                poseStack.scale(1.0f, 1.0f, 1.0f);
                poseStack.mulPose(Axis.XN.rotationDegrees(120));
                poseStack.mulPose(Axis.ZP.rotationDegrees(180));
            }
            case GROUND -> {
                // 掉落物形态
                poseStack.translate(0.5, 0.15, 0.5);
                poseStack.scale(0.5f, 0.5f, 0.5f);
            }
            case FIXED -> {
                // 在物品展示框中
                poseStack.translate(0.5, 0.5, 0);
                poseStack.scale(0.4f, 0.4f, 0.4f);
            }
//            case HEAD -> {
//                // Worn on head
//                poseStack.translate(0.5, -0.5, -0.3);
//                poseStack.scale(0.5f, 0.5f, 0.5f);
//            }
            default -> {
                // Catch-all
                poseStack.translate(0.5, 0.5, 0);
                poseStack.scale(0.4f, 0.4f, 0.4f);
            }
        }
    }
}
