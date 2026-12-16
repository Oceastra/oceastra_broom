package com.oceastra.oceastra_broom.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.logging.LogUtils;
import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.ModShaders;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.util.TrailManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

import java.util.ArrayList;

@EventBusSubscriber(modid = ModMain.MODID, value = Dist.CLIENT)
public class TrailRenderer {

    private static final ResourceLocation TRAIL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "textures/particle/magic_trail_strip.png");
    private static final int SUBDIVISIONS_PER_TICK = 4;
    private static final float TRAIL_U = 0.75f;

    private record TrailSection(Vector3f left, Vector3f center, Vector3f right, float alpha) {}

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        // 只关心 RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS
        // 拖尾是半透明的，必须在所有不透明物体和半透明方块之后渲染，才能正确混合透明度（否则会被方块遮挡）
        //if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator() || mc.level == null) return;

        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();

        // 准备着色器
        ShaderInstance shader = ModShaders.magicTrailShader;
        if (shader == null) return;

        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, TRAIL_TEXTURE);
        // 对应 glEnable(GL_BLEND) 启用透明度混合
        // 在 Minecraft 中，很多物体是不透明的，所以默认混合是关闭的。只有渲染半透明物体（水、玻璃、粒子、拖尾）时才需要打开混合。
        RenderSystem.enableBlend();
        // 据设定的混合函数，把即将绘制的像素颜色（源颜色）和已经存在于帧缓冲中的像素颜色（目标颜色）按规则混合，否则半透明物体会变成完全遮挡后面的东西。
        //RenderSystem.defaultBlendFunc();
        // 加法混合，更亮
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        // 禁止深度写入，防止完全掩盖云和粒子效果等
        RenderSystem.depthMask(false);

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);

        /* AI生成的乱七八糟的没用到的代码
        // 设置 time 和 alpha uniform（使用游戏时间实现呼吸）
        //float time = (mc.level.getGameTime() + partialTick) * 0.05f;
        //float alpha = 1.0f; // 可改为正弦波呼吸
        // 给GPU的shader程序传递数据 对应magic_trail.fsh中的uniform变量
        //shader.safeGetUniform("Time").set(0);
        //shader.safeGetUniform("TrailAlpha").set(alpha);
         */

        var trails = TrailManager.getTrails();

        if (mc.level.getGameTime() % 20 == 0) {
            // 每20物理帧把多余的轨迹清理掉
            var toRemove = new ArrayList<Integer>();
            for (var entry : trails.entrySet()) {
                if (!(mc.level.getEntity(entry.getKey()) instanceof BroomEntity)) {
                    toRemove.add(entry.getKey());
                }
            }
            for (int id : toRemove) {
                trails.remove(id);
            }
        }

        // 客户端先 tickEntities() 采样，再 tickTime() 把世界时间加一。
        // 渲染从上一次采样走向最新采样，尾尖也使用同一条时间线。
        long latestSampleTick = mc.level.getGameTime() - 1L;
        double renderTime = latestSampleTick - 1.0 + partialTick;
        for (var trail : trails.values()) {
            trail.pruneExpired(renderTime);
            if (trail.size() < 2) continue;
            double tailTime = Math.max(trail.sampleTimeAt(0), renderTime - TrailManager.LIFETIME_TICKS);
            double headTime = Math.min(trail.sampleTimeAt(trail.size() - 1), renderTime);
            if (headTime <= tailTime) continue;
            // 每段用两个相邻的四边形画出左右半带，一次提交整条拖尾。
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

            float width = 0.3f; // 尾迹半宽
            // 整个可见时间窗逐帧滑动，收尖进度与历史点的增删解耦。
            int totalSteps = TrailManager.LIFETIME_TICKS * SUBDIVISIONS_PER_TICK;
            TrailSection previous = null;
            Vec3 point = trail.positionAt(tailTime, headTime);
            Vec3 before = point;
            for (int i = 0; i <= totalSteps; i++) {
                double nextTime = tailTime + (headTime - tailTime) * (i + 1) / totalSteps;
                Vec3 after = i == totalSteps ? point : trail.positionAt(nextTime, headTime);
                // 计算相对相机坐标，作为OpenGL渲染坐标
                double dx = point.x - camPos.x;
                double dy = point.y - camPos.y;
                double dz = point.z - camPos.z;

                // 计算垂直于前进方向和平面的左右偏移向量
                // 用曲线上相邻截面估算切线，两端采用单侧差分。
                Vec3 forward = after.subtract(before).normalize();
                // Vector3f camLook3f = camera.getLookVector();

                // Vec3 camLook = new Vec3(camLook3f.x, camLook3f.y, camLook3f.z);
                // Vec3 up = new Vec3(0, 1, 0);
                // Vec3 rightUp = forward.cross(up).normalize();

                Vec3 cross = forward.cross(camPos.subtract(point));

                /*
                if (cross.lengthSqr() < 1.0E-6) {
                    // 退化：视线与切线平行，用世界up叉积兜底（此时拖尾会变窄，但不会消失）
                    cross = forward.cross(new Vec3(0, 1, 0));
                    // 如果连世界up都平行（垂直飞行），再兜底一个固定方向
                    if (cross.lengthSqr() < 1.0E-6) {
                        cross = new Vec3(1, 0, 0);
                    }
                }
                */

                Vec3 right = cross.normalize();

                // 越靠近尾巴的点越细、越透明
                float progress = i / (float) totalSteps;
                // 从扫帚端向尾端逐渐收细，接近尾端时收细得更快。
                float distanceFromHead = 1.0f - progress;
                float currentWidth = width * (1.0f - (float) Math.pow(distanceFromHead, 4));
                float alphaValue = progress; // 从0到1

                // 截面中心为 V = 0.5，沿共享边插值，避免收尖时亮芯随四边形对角线偏移。
                Vector3f leftPos = new Vector3f(
                        (float) (dx - right.x * currentWidth),
                        (float) (dy - right.y * currentWidth),
                        (float) (dz - right.z * currentWidth)
                );
                Vector3f rightPos = new Vector3f(
                        (float) (dx + right.x * currentWidth),
                        (float) (dy + right.y * currentWidth),
                        (float) (dz + right.z * currentWidth)
                );

                Vector3f centerPos = new Vector3f((float) dx, (float) dy, (float) dz);
                TrailSection current = new TrailSection(leftPos, centerPos, rightPos, alphaValue);
                if (previous != null) {
                    addTrailVertex(builder, previous.left(), 0.0f, previous.alpha());
                    addTrailVertex(builder, previous.center(), 0.5f, previous.alpha());
                    addTrailVertex(builder, current.center(), 0.5f, current.alpha());
                    addTrailVertex(builder, current.left(), 0.0f, current.alpha());

                    addTrailVertex(builder, previous.center(), 0.5f, previous.alpha());
                    addTrailVertex(builder, previous.right(), 1.0f, previous.alpha());
                    addTrailVertex(builder, current.right(), 1.0f, current.alpha());
                    addTrailVertex(builder, current.center(), 0.5f, current.alpha());
                }
                previous = current;
                before = point;
                point = after;
            }

            BufferUploader.drawWithShader(builder.buildOrThrow());
        }

        // 恢复设置
        RenderSystem.depthMask(true);
        // 关闭混合，避免影响后续渲染
        RenderSystem.disableBlend();
    }

    private static void addTrailVertex(BufferBuilder builder, Vector3f position, float v, float alpha) {
        builder.addVertex(position).setUv(TRAIL_U, v).setColor(1.0f, 0.84f, 0.0f, alpha);
    }
}
