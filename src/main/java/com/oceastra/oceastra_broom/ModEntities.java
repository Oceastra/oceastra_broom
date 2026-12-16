package com.oceastra.oceastra_broom;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.oceastra.oceastra_broom.ModMain.MODID;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MODID);

    public static final Supplier<EntityType<BroomEntity>> BROOM_ENTITY = ENTITIES.register("broom",
            () -> EntityType.Builder.of(BroomEntity::new, MobCategory.MISC)
                    .clientTrackingRange(10)
                    .sized(0.90F, 0.25F) // 设置实体的碰撞箱大小
                    .build("broom")
    );
}
