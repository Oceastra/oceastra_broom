package com.oceastra.oceastra_broom.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererMixin {
    public LivingEntityRendererMixin() {
    }

    @Inject(
            method = {"render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V",
                    ordinal = 1
            )}
    )
    public void render(LivingEntity entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        Entity vehicle = entity.getVehicle();
        if (vehicle instanceof BroomEntity broom) {

            /*
            float deltaMovementY = Mth.lerp(partialTicks, (float)broom.deltaMovementOld.y(), (float)broom.getDeltaMovement().y());
            float deltaRotation = Math.clamp(Mth.lerp(partialTicks, broom.deltaRotationOld, broom.deltaRotation), -13.0F + broom.deltaRotation / 22.5F, 13.0F + broom.deltaRotation / 22.5F);
             */
            float broomRoll = Mth.rotLerp(partialTicks, broom.zRotO, broom.getZRot());
            float broomPitch = Mth.rotLerp(partialTicks, broom.xRotO, broom.getXRot());

            Vec3 broomPos = broom.position();
            Vec3 entityPos = entity.position();

            matrixStack.translate(
                    broomPos.x - entityPos.x,
                    broomPos.y - entityPos.y,
                    broomPos.z - entityPos.z
            );

            BroomEntity.SitMode mode = broom.getSitMode();

            switch (mode) {
                case LEFT -> {
                    matrixStack.mulPose(Axis.XP.rotationDegrees(broomRoll));
                    matrixStack.mulPose(Axis.ZP.rotationDegrees(-broomPitch));
                }
                case RIGHT -> {
                    matrixStack.mulPose(Axis.XP.rotationDegrees(-broomRoll));
                    matrixStack.mulPose(Axis.ZP.rotationDegrees(broomPitch));
                }
                case FRONT -> {
                    matrixStack.mulPose(Axis.XP.rotationDegrees(-broomPitch));
                    matrixStack.mulPose(Axis.ZP.rotationDegrees(-broomRoll));
                }
            }

            matrixStack.translate(
                    entityPos.x - broomPos.x,
                    entityPos.y - broomPos.y,
                    entityPos.z - broomPos.z
            );

            //matrixStack.translate(0.0F, -entity.getBbHeight() / 2.5F, 0.0F);
        }

    }
}
