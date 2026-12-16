package com.oceastra.oceastra_broom.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.oceastra.oceastra_broom.ClientConfigHolder;
import com.oceastra.oceastra_broom.ModItems;
import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class BroomEntityRenderer extends EntityRenderer<BroomEntity> {
    private final BroomEntityModel<BroomEntity> model;
    private final MarisaPendantModel<BroomEntity> marisaPendant;
    private final LanternPendantModel<BroomEntity> lanternPendant;

    public BroomEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new BroomEntityModel<>(ctx.bakeLayer(BroomEntityModel.LAYER_LOCATION));
        this.marisaPendant = new MarisaPendantModel<>(ctx.bakeLayer(MarisaPendantModel.LAYER_LOCATION));
        this.lanternPendant = new LanternPendantModel<>(ctx.bakeLayer(LanternPendantModel.LAYER_LOCATION));
    }

    @Override
    public void render(@NotNull BroomEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        // 你的实体的具体渲染
        poseStack.pushPose();
        // 记住初始旋转中心在 《实体碰撞箱的底部中心》

        float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw)); //180F - entityYaw

        float pitch = Mth.rotLerp(partialTicks, entity.xRotO, entity.getXRot());
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));

        float roll = Mth.rotLerp(partialTicks, entity.zRotO, entity.getZRot());
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));

        // 上下浮动
        double swing = Mth.lerp(partialTicks, entity.swingOffsetO, entity.swingOffset);
        poseStack.translate(0d, swing, 0d);

        // 插值渲染侧倾，leanAngle0应当是上一物理帧的侧倾角，getLeanAngle()应当是这一物理帧的侧倾角
        // Mth.lerp(partialTicks, entity.leanAngle0, entity.getLeanAngle());

        // 渲染blockbench模型
        VertexConsumer vertexConsumer = bufferSource.getBuffer(
                this.model.renderType(getTextureLocation(entity))
        );
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, -1);

        // 渲染挂件
        ItemStack pendant = entity.getContainerItem(0);
        if (!pendant.isEmpty()) {
            poseStack.pushPose();
            // 等比例缩放为1/4
            poseStack.scale(0.25f, 0.25f, 0.25f);
            // 调整与扫帚的相对位置
            final double ty = 1.5D; // 调整旋转中心到锁链顶端
            poseStack.translate(PENDANT_OFFSET.x(), PENDANT_OFFSET.y() + ty, PENDANT_OFFSET.z());
            // poseStack.translate(0, ty, 0); 本来两行，压缩为一个translate，减少矩阵运算量

            // 首先给Z、X轴逆序还原回去（视觉效果就是保持重力）
            poseStack.mulPose(Axis.ZN.rotationDegrees(roll));
            poseStack.mulPose(Axis.XN.rotationDegrees(pitch));

            // 渲染挂件的晃动
            float pendantPitch = Mth.rotLerp(partialTicks, entity.pendantPitchO, entity.pendantPitch);
            poseStack.mulPose(Axis.XP.rotationDegrees(pendantPitch));
            float pendantRoll = Mth.rotLerp(partialTicks, entity.pendantRollO, entity.pendantRoll);
            poseStack.mulPose(Axis.ZP.rotationDegrees(pendantRoll));

            // 与前面的ty对应
            poseStack.translate(0, -ty, 0);

            if(pendant.is(ModItems.MARISA_PENDANT_ITEM)) {
                // 渲染魔理沙挂件
                VertexConsumer pendaVertexConsumer = bufferSource.getBuffer(
                        this.marisaPendant.renderType(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "textures/entity/marisa.png"))
                );
                this.marisaPendant.renderToBuffer(poseStack, pendaVertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
            } else if(pendant.is(Items.LANTERN)) {
                // 渲染灯笼挂件
                VertexConsumer pendaVertexConsumer = bufferSource.getBuffer(
                        this.lanternPendant.renderType(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "textures/entity/lantern.png"))
                );
                this.lanternPendant.renderToBuffer(poseStack, pendaVertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
            } else if(pendant.is(Items.SOUL_LANTERN)) {
                // 渲染灵魂灯笼
                VertexConsumer pendaVertexConsumer = bufferSource.getBuffer(
                        this.lanternPendant.renderType(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "textures/entity/soul_lantern.png"))
                );
                this.lanternPendant.renderToBuffer(poseStack, pendaVertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
            }
            poseStack.popPose();
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    // 挂件所在位置相对扫帚的偏移 （缩放之后）
    public static final Vec3 PENDANT_OFFSET = new Vec3(0, -1, 4.2);
    // 挂件所在位置相对扫帚中心的偏移长度 （缩放之前，用于计算扫帚挂件的速度，作为常量先计算出来，省的每次tick都计算）
    public static final double PENDANT_DISTANCE = PENDANT_OFFSET.length() / 4;

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull BroomEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "textures/entity/broom.png");
    }
}
