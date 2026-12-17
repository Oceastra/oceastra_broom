package com.oceastra.oceastra_broom.client.particle;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.LightTexture;

public class StarParticle extends TextureSheetParticle {

    private final SpriteSet spriteSet;

    private final float baseSize;

    private final float rotSpeed;

    protected StarParticle(ClientLevel level, double x, double y, double z,
                           double xSpeed, double ySpeed, double zSpeed,
                           StarParticleOptions options, SpriteSet spriteSet) {
        super(level, x, y, z);
        this.spriteSet = spriteSet;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.lifetime = 10;                   // 存活 10 tick，正常为半秒
        this.baseSize = options.scale();
        this.quadSize = 0f;
        this.rotSpeed = (float) Math.toRadians(options.dRot());
        this.setSpriteFromAge(spriteSet);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.oRoll = this.roll;
        super.tick();

        this.xd *= BroomEntity.DEFAULT_HORIZONTAL_FRICTION;
        this.zd *= BroomEntity.DEFAULT_HORIZONTAL_FRICTION;
        this.yd *= BroomEntity.VERTICAL_FRICTION;

        float t = (float) this.age / (this.lifetime / 4f);
        if (t < 1f) {   // 还没变到最大
            float startSize = this.baseSize / 10f;
            this.quadSize = startSize + (this.baseSize - startSize) * (1 - (t - 1) * (t - 1));
        }

        this.roll += this.rotSpeed;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }
}
