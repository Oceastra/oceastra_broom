package com.oceastra.oceastra_broom.entity;


import com.mojang.logging.LogUtils;
import com.oceastra.oceastra_broom.*;
import com.oceastra.oceastra_broom.client.particle.StarParticleOptions;
import com.oceastra.oceastra_broom.client.render.BroomEntityRenderer;
import com.oceastra.oceastra_broom.client.sound.EjectingSoundInstance;
import com.oceastra.oceastra_broom.client.sound.FlyingSoundInstance;
import com.oceastra.oceastra_broom.gui.BroomMenu;
import com.oceastra.oceastra_broom.gui.BroomMenuProvider;
import com.oceastra.oceastra_broom.item.BellItem;
import com.oceastra.oceastra_broom.item.BroomItem;
import com.oceastra.oceastra_broom.network.packet.C2SBroomSyncPacket;
import com.oceastra.oceastra_broom.util.TrailManager;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

import javax.annotation.Nullable;
import java.util.*;

public class BroomEntity extends Entity {
    public static BroomEntity createBroomEntity(ServerLevel level, ServerPlayer player, ItemStack stack, Vec3 pos) {
        return ModEntities.BROOM_ENTITY.get().create(level,
                (entity) -> {
                    // 在实体生成前设置初始数据
                    entity.loadFromItem(stack);
                    entity.setPos(pos);
                    // 默认YRot 和玩家视角垂直 只有通过快捷键召唤的才加载物品保存的YRot
                    entity.setYRot(player.getYRot() - 90F);
                    entity.setXRot(0F);
                },
                BlockPos.containing(pos), // 传给 create() 内部需要 BlockPos
                MobSpawnType.MOB_SUMMONED, // 或 SPAWN_EGG，根据需要选择
                true, // 是否做碰撞检查
                true  // 是否在生成时播放声音/效果
        );
    }

    // 浮点数精度相关
    public static final double EPSILON = 1e-6d;

    // 用于渲染和控制的 侧倾角
    // 仿自 Entity
    public float zRotO = 0f;
    protected float zRot = 0f;
    // 我需要用来插值的 zRot
    protected double lerpZRot = 0f;
    protected int myLerpSteps = 0;

    // 上下漂浮的偏移量
    public double swingOffsetO = 0d;
    public double swingOffset = 0d;

    public float getZRot() {
        return zRot;
    }

    public void setZRot(float zRot) {
        if (!Float.isFinite(zRot)) {
            Util.logAndPauseIfInIde("Invalid entity rotation: " + zRot + ", discarding.");
        } else {
            this.zRot = zRot;
        }
    }

    // 扫帚飞行模式枚举型
    public enum SitMode {
        LEFT,   // 左侧侧坐
        FRONT,  // 正面跨坐
        RIGHT,
        //ROCKET  // 正面跨坐 趴下
    }

    // 扫帚漂浮模式枚举型
    public enum HoverMode {
        //ALWAYS,
        NEVER,
        ALWAYS,
        SMART
    }

    // 粒子/拖尾特效模式
    public enum EffectMode {
        ALL_OFF,        // 全部关闭
        PARTICLES_ONLY, // 仅粒子
        TRAIL_ONLY,     // 仅拖尾
        ALL_ON          // 全部开启
    }

    // 数据同步key
    public static final EntityDataAccessor<Integer> DATA_CONTROL_MODE = SynchedEntityData.defineId(BroomEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_FLOAT_MODE = SynchedEntityData.defineId(BroomEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_EFFECT_MODE = SynchedEntityData.defineId(BroomEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_PARTICLE_VOLUME = SynchedEntityData.defineId(BroomEntity.class, EntityDataSerializers.INT);

    // 容器物品同步key（扩容时在此添加）
    public static final EntityDataAccessor<ItemStack> DATA_CONTAINER_ITEM_0 = SynchedEntityData.defineId(BroomEntity.class, EntityDataSerializers.ITEM_STACK);
    public static final EntityDataAccessor<ItemStack> DATA_CONTAINER_ITEM_1 = SynchedEntityData.defineId(BroomEntity.class, EntityDataSerializers.ITEM_STACK);
    public static final EntityDataAccessor<ItemStack> DATA_CONTAINER_ITEM_2 = SynchedEntityData.defineId(BroomEntity.class, EntityDataSerializers.ITEM_STACK);


    // 默认的模式
    public static final SitMode DEFAULT_CONTROL_MODE = SitMode.LEFT;
    public static final HoverMode DEFAULT_FLOAT_MODE = HoverMode.SMART;
    public static final EffectMode DEFAULT_EFFECT_MODE = EffectMode.ALL_OFF;

    public BroomEntity(EntityType<? extends BroomEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        // 不将摔落伤害转发给乘客
        return false;
    }

    // 自动步上的高度
    @Override
    public float maxUpStep() {
        return STEP_HEIGHT;
    }

    /* 现已转移到EntityMixin中，不污染onGround语义
    @Override
    public boolean onGround() {
        // this.isVehicle() 是为了启用auto-step
        // 但也因此onGround()在扫帚上面有人的时候含义变了————永远为true
        // 扫帚上面没人的时候才是正常含义
        return this.isVehicle() || super.onGround();
    }
    */

    public SitMode getSitMode() {
        int index = entityData.get(DATA_CONTROL_MODE);
        SitMode[] modes = SitMode.values();
        if (index >= 0 && index < modes.length) {
            return modes[index];
        } else {
            return DEFAULT_CONTROL_MODE; // 安全回退默认
        }
    }

    public void setSitMode(SitMode mode) {
        entityData.set(DATA_CONTROL_MODE, mode.ordinal());
    }

    public HoverMode getHoverMode() {
        int index = entityData.get(DATA_FLOAT_MODE);
        HoverMode[] modes = HoverMode.values();
        if (index >= 0 && index < modes.length) {
            return modes[index];
        } else {
            return DEFAULT_FLOAT_MODE;
        }
    }

    public void setHoverMode(HoverMode mode) {
        entityData.set(DATA_FLOAT_MODE, mode.ordinal());
        this.upperPlayers = null;
    }

    public void setEffectMode(EffectMode mode) {
        entityData.set(DATA_EFFECT_MODE, mode.ordinal());
    }

    public EffectMode getEffectMode() {
        int index = entityData.get(DATA_EFFECT_MODE);
        EffectMode[] modes = EffectMode.values();
        if (index >= 0 && index < modes.length) {
            return modes[index];
        }
        return DEFAULT_EFFECT_MODE;
    }

    public void setParticleVolume(int volume) {
        entityData.set(DATA_PARTICLE_VOLUME, volume);
    }

    public int getParticleVolume() {
        return entityData.get(DATA_PARTICLE_VOLUME);
    }

    // 容器物品数组（不做数据同步，只用于持久化）
    private final ItemStack[] containerItems;

    {
        containerItems = new ItemStack[BroomMenu.CONTAINER_SIZE];
        for (int i = 0; i < containerItems.length; i++) {
            containerItems[i] = ItemStack.EMPTY;
        }
    }

    /**
     * 获取指定槽位的物品（从同步数据读取，客户端可用），索引越界返回 ItemStack.EMPTY
     */
    public ItemStack getContainerItem(int index) {
        return switch (index) {
            case 0 -> entityData.get(DATA_CONTAINER_ITEM_0);
            case 1 -> entityData.get(DATA_CONTAINER_ITEM_1);
            case 2 -> entityData.get(DATA_CONTAINER_ITEM_2);
            default -> ItemStack.EMPTY;
        };
    }

    /**
     * 设置指定槽位的物品（同时写入持久化字段和同步数据），索引越界则忽略
     */
    public void setContainerItem(int index, ItemStack item) {
        if (index < 0 || index >= this.containerItems.length) return;
        ItemStack copy = item.copy();
        this.containerItems[index] = copy;
        switch (index) {
            case 0 -> entityData.set(DATA_CONTAINER_ITEM_0, copy);
            case 1 -> entityData.set(DATA_CONTAINER_ITEM_1, copy);
            case 2 -> entityData.set(DATA_CONTAINER_ITEM_2, copy);
        }
    }

    /**
     * 容器容量，与 BroomMenu.CONTAINER_SIZE 保持一致
     */
    public int getContainerSize() {
        return this.containerItems.length;
    }

    // 从物品形式的扫帚种加载数据
    public void loadFromItem(ItemStack stack) {
        // 加载 UUID 信息，如果没有，则不用管，Entity 父类自己生成的就好
        UUID broomUUID = BroomItem.getBroomUUID(stack);
        if (broomUUID != null) {
            this.setUUID(broomUUID);
        }
        // 加载 SitMode 信息
        this.setSitMode(BroomItem.getBroomSitMode(stack));
        // 加载 HoverMode 信息
        this.setHoverMode(BroomItem.getBroomHoverMode(stack));
        // 加载 EffectMode
        this.setEffectMode(BroomItem.getBroomEffectMode(stack));
        // 加载YRot 不要在这里加载YRot，只有通过快捷键召唤的才加载YRot
        // this.setYRot(BroomItem.getBroomYRot(stack));
        // 加载容器物品
        ItemStack[] items = BroomItem.getBroomContainerItems(this.level().registryAccess(), stack);
        for (int i = 0; i < this.containerItems.length && i < items.length; i++) {
            this.setContainerItem(i, items[i]);
        }
    }

    public ItemStack toItemStack() {
        ItemStack stack = new ItemStack(ModItems.BROOM_ITEM.get());
        // 1. 写入 UUID（身份绑定）
        BroomItem.setBroomUUID(stack, this.getUUID());
        // 2. 写入当前控制模式（避免回收后丢失模式）
        BroomItem.setBroomSitMode(stack, this.getSitMode());
        // 3. 写入当前漂浮模式
        BroomItem.setBroomHoverMode(stack, this.getHoverMode());
        // 4. 写入当前特效模式
        BroomItem.setBroomEffectMode(stack, this.getEffectMode());
        // 5. 写入当前YRot，用于快捷召唤之后不会乱转向
        BroomItem.setBroomYRot(stack, this.getYRot());
        // 6. 写入容器物品
        BroomItem.setBroomContainerItems(this.level().registryAccess(), stack, this.containerItems);

        return stack;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        Entity entity = source.getEntity();
        if (this.isRemoved() || !(entity instanceof ServerPlayer player) || !player.isShiftKeyDown())
            return false; // true/false 对客户端只影响打击音效
        // 将实体数据转换为物品堆
        ItemStack broomStack = this.toItemStack();
        // 尝试在玩家背包里面直接生成，如果失败则就地生成凋落物
        if (!player.getInventory().add(broomStack)) {
            this.spawnAtLocation(broomStack);
        }
        this.discard();
        return true;
    }

    // DataComponent 读写
    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        // 坐姿
        if (tag.contains("SitMode")) {
            int index = tag.getInt("SitMode");
            SitMode[] modes = SitMode.values();
            if (index >= 0 && index < modes.length) {
                this.setSitMode(modes[index]);
            } else {
                this.setSitMode(DEFAULT_CONTROL_MODE);
            }
        }
        // 悬停模式
        if (tag.contains("HoverMode")) {
            int index = tag.getInt("HoverMode");
            HoverMode[] modes = HoverMode.values();
            if (index >= 0 && index < modes.length) {
                this.setHoverMode(modes[index]);
            } else {
                this.setHoverMode(DEFAULT_FLOAT_MODE);
            }
        }
        // 特效模式
        if (tag.contains("EffectMode")) {
            int index = tag.getInt("EffectMode");
            EffectMode[] modes = EffectMode.values();
            if (index >= 0 && index < modes.length) {
                this.setEffectMode(modes[index]);
            } else {
                this.setEffectMode(DEFAULT_EFFECT_MODE);
            }
        }
        // 粒子浓度
        if (tag.contains("ParticleVolume")) {
            this.setParticleVolume(tag.getInt("ParticleVolume"));
        }
        // 容器物品（每个非空物品附带 Slot 索引，防止重载错位）
        if (tag.contains("ContainerItems", Tag.TAG_LIST)) {
            var list = tag.getList("ContainerItems", Tag.TAG_COMPOUND);
            // 先清空所有槽位
            for (int i = 0; i < this.containerItems.length; i++) {
                this.containerItems[i] = ItemStack.EMPTY;
            }
            for (int i = 0; i < list.size(); i++) {
                CompoundTag slotTag = list.getCompound(i);
                int slot = slotTag.getInt("Slot");
                if (slot >= 0 && slot < this.containerItems.length) {
                    slotTag.remove("Slot");
                    ItemStack item = ItemStack.parse(this.registryAccess(), slotTag).orElse(ItemStack.EMPTY);
                    this.containerItems[slot] = item;
                    switch (slot) {
                        case 0 -> entityData.set(DATA_CONTAINER_ITEM_0, item);
                        case 1 -> entityData.set(DATA_CONTAINER_ITEM_1, item);
                        case 2 -> entityData.set(DATA_CONTAINER_ITEM_2, item);
                    }
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putInt("SitMode", this.getSitMode().ordinal());
        tag.putInt("HoverMode", this.getHoverMode().ordinal());
        tag.putInt("EffectMode", this.getEffectMode().ordinal());
        tag.putInt("ParticleVolume", this.getParticleVolume());
        // 容器物品（非空物品附带 Slot 索引，防止重载错位）
        ListTag containerList = new ListTag();
        for (int i = 0; i < this.containerItems.length; i++) {
            ItemStack item = this.containerItems[i];
            if (!item.isEmpty()) {
                CompoundTag slotTag = (CompoundTag) item.save(this.registryAccess());
                slotTag.putInt("Slot", i);
                containerList.add(slotTag);
            }
        }
        tag.put("ContainerItems", containerList);
    }

    // 定义同步数据的初始值
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_CONTROL_MODE, DEFAULT_CONTROL_MODE.ordinal());
        builder.define(DATA_FLOAT_MODE, DEFAULT_FLOAT_MODE.ordinal());
        builder.define(DATA_EFFECT_MODE, DEFAULT_EFFECT_MODE.ordinal());
        builder.define(DATA_PARTICLE_VOLUME, 0);
        // 容器物品同步（扩容时在此添加）
        builder.define(DATA_CONTAINER_ITEM_0, ItemStack.EMPTY);
        builder.define(DATA_CONTAINER_ITEM_1, ItemStack.EMPTY);
        builder.define(DATA_CONTAINER_ITEM_2, ItemStack.EMPTY);
    }

    @Override
    public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ModItems.BELL_ITEM)) {
            // 手持铃铛右键
            if (player.level().isClientSide) {
                //playSound();
                return InteractionResult.SUCCESS;
            } else {
                BellItem.setBroomUUID(stack, this.getUUID());
                return InteractionResult.CONSUME;
            }
        } else {
            // 非铃铛右键
            // 把扫帚停下
            this.setDeltaMovement(Vec3.ZERO);
            if (this.level().isClientSide) {
                // 客户端
                return InteractionResult.SUCCESS;
            } else {
                // 服务端
                if (player.isShiftKeyDown()) {
                    // 非铃铛Shift右键
                    player.openMenu(new BroomMenuProvider(this));
                    return InteractionResult.CONSUME;
                } else {
                    // 非铃铛右键
                    return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
                }
            }
        }
    }

    @Override
    public boolean canCollideWith(@NotNull Entity entity) {
        return canVehicleCollide(this, entity);
    }

    public static boolean canVehicleCollide(Entity vehicle, Entity entity) {
        return (entity.canBeCollidedWith() || entity.isPushable()) && !vehicle.isPassengerOfSameVehicle(entity);
    }

    // 重写可以被攻击
    @Override
    public boolean isAttackable() {
        return true;
    }

    // 允许实体被碰撞
    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    // 不跳过攻击交互
    @Override
    public boolean skipAttackInteraction(@NotNull Entity entity) {
        return false;
    }

    // 可以被鼠标中键选中，如果不重载这个，连攻击交互都无法进行，不知道为什么
    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    // 中键选中返回默认的扫帚物品
    @Override
    public ItemStack getPickResult() {
        return (ModItems.BROOM_ITEM.get()).getDefaultInstance();
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        Entity rider = this.getFirstPassenger();
        if (rider instanceof Player player) {
            return player;
        } else {
            return null;
        }

    }

    // 下车位置的方法，默认的下车位置有可能使扫帚碰撞箱和玩家碰撞箱卡在一起而移动缓慢
    private static final double DISMOUNT_OFFSET = 0.1D; // 相比默认下车位置在Y轴的偏移量

    @Override
    public @NotNull Vec3 getDismountLocationForPassenger(@NotNull LivingEntity entity) {
        Vec3 defaultPos = super.getDismountLocationForPassenger(entity);
        return defaultPos.add(0D, DISMOUNT_OFFSET, 0D);
    }

    @Override
    public void push(@NotNull Entity entityIn) {
        super.push(entityIn);

        // 抄自 Boat#push
        /*
        if (entityIn instanceof BroomEntity) {
            if (entityIn.getBoundingBox().minY < this.getBoundingBox().maxY) {
                super.push(entityIn);
            }
        } else if (entityIn.getBoundingBox().minY <= this.getBoundingBox().minY) {
            super.push(entityIn);
        }
        */
    }

    @Override
    public @NotNull Vec3 getPassengerRidingPosition(@NotNull Entity entity) {
        return super.getPassengerRidingPosition(entity);
    }

    protected int getMaxPassengers() {
        return 1;
    }

    // 抄自 Boat#positionRider 让扫帚上的生物能跟随转动
    protected void positionRider(@NotNull Entity passenger, Entity.@NotNull MoveFunction callback) {
        super.positionRider(passenger, callback);
        if (!passenger.getType().is(EntityTypeTags.CAN_TURN_IN_BOATS)) {
            passenger.setYRot((float) (passenger.getYRot() + this.deltaYRot));
            passenger.setYHeadRot((float) (passenger.getYHeadRot() + this.deltaYRot));
            this.clampRotation(passenger);
            Vec3 offset = getPassengerOffset(passenger);
            callback.accept(passenger, this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z);
        }
    }

    // 针对不同类型的实体乘客给与不同的偏移量，目前只能有玩家
    protected Vec3 getPassengerOffset(@NotNull Entity passenger) {
        double offsetX = 0d;
        double offsetY = this.swingOffset - 0.5D;
        double offsetZ = 0d;
        return new Vec3(offsetX, offsetY, offsetZ);
    }

    // 限制生物旋转 改自Boat#clampRotation
    protected void clampRotation(@NotNull Entity entityToUpdate) {
        float baseRot = this.getYRot();
        switch (this.getSitMode()) {
            case LEFT -> {
                // 左侧是逆时针旋转90度
                baseRot -= 90f;
            }
            case RIGHT -> {
                // 右侧是顺时针旋转90度
                baseRot += 90f;
            }
            case FRONT -> {
            }
        }
        entityToUpdate.setYBodyRot(baseRot);
        float f = Mth.wrapDegrees(entityToUpdate.getYRot() - baseRot);
        float f1 = Mth.clamp(f, -105.0F, 105.0F);
        // 沉浸式切换坐姿最终废案，软限制视角会导致画面抖动，很不舒服，除非以后哪天找到个解决抖动以及解决rotLerp经常视角转一圈的办法再做
        // 硬限制视角
        float delta = f1 - f;
        entityToUpdate.yRotO += delta;
        entityToUpdate.setYRot(entityToUpdate.getYRot() + delta);
        entityToUpdate.setYHeadRot(entityToUpdate.getYRot());
    }

    // 应该是乘客视角转动就会调用 抄自 Boat#onPassengerTurned
    public void onPassengerTurned(@NotNull Entity entityToUpdate) {
        this.clampRotation(entityToUpdate);
    }

    // 脚下的扫帚分两步追到目标，连续收到位置时从当前进度接着走。
    private static final int SMART_FOLLOW_LERP_TICKS = 2;
    private double lerpX, lerpY, lerpZ;
    private float lerpXRot, lerpYRot;
    private int lerpSteps;
    private boolean awaitingDismountPosition;
    private boolean absoluteSyncRequested;

    // 服务端追踪器在发包时消费一次请求，同时更新相对移动的发送基准。
    public boolean consumeAbsoluteSyncRequest() {
        boolean requested = this.absoluteSyncRequested;
        this.absoluteSyncRequested = false;
        return requested;
    }

    // 原版的移动包可能只带位置或只带旋转，缺少的分量要沿用上一个目标，不能取插值途中的值。
    @Override
    public double lerpTargetX() {
        return this.lerpSteps > 0 ? this.lerpX : this.getX();
    }

    @Override
    public double lerpTargetY() {
        return this.lerpSteps > 0 ? this.lerpY : this.getY();
    }

    @Override
    public double lerpTargetZ() {
        return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return this.lerpSteps > 0 ? this.lerpYRot : this.getYRot();
    }

    @Override
    public float lerpTargetXRot() {
        return this.lerpSteps > 0 ? this.lerpXRot : this.getXRot();
    }

    @Override // 改自 Boat#lerpTo
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (this.awaitingDismountPosition) {
            // 原骑手的预测位置可能已超前。与下车时的玩家位置校正一起落位，避免脚下平台慢慢回滑。
            this.awaitingDismountPosition = false;
            this.lerpSteps = 0;
            this.moveTo(x, y, z, yRot, xRot);
            return;
        }
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYRot = yRot;
        this.lerpXRot = xRot;
        this.lerpSteps = 10;
    }

    @OnlyIn(Dist.CLIENT)
    private boolean isLocalSmartFollow() {
        if (this.isVehicle() || this.getHoverMode() != HoverMode.SMART) {
            return false;
        }
        // upperPlayers 只在服务端维护。只有脚下的扫帚要快速跟上，远处旁观者仍使用普通插值。
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.level() != this.level() || !player.isAlive() || player.isSpectator() || player.isPassenger()) {
            return false;
        }
        // 客户端显示的位置可能已经落后，玩家仍在服务端目标位置的上方。
        AABB above = this.getAboveSearchBox();
        AABB playerBox = player.getBoundingBox();
        return (above.intersects(playerBox)
                || above.move(this.lerpX - this.getX(), this.lerpY - this.getY(), this.lerpZ - this.getZ()).intersects(playerBox))
                && this.isAboveGround();
    }

    public void myLerpTo(float zRot) {
        this.lerpZRot = zRot;
        this.myLerpSteps = 10;
    }

    // 改自Boat#tickLerp
    private void tickLerp() {
        if (this.isControlledByLocalInstance()) {
            // 取消插值并设置同步位置基准点
            this.lerpSteps = 0;
            this.myLerpSteps = 0;
            this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
        }
        if (this.lerpSteps > 0) {
            if (this.lerpSteps > SMART_FOLLOW_LERP_TICKS && this.level().isClientSide && this.isLocalSmartFollow()) {
                this.lerpSteps = SMART_FOLLOW_LERP_TICKS;
            }
            this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
            --this.lerpSteps;
        }
        if (this.myLerpSteps > 0) {
            // 仿自 Boat#lerpPositionAndRotationStep
            double d0 = 1.0d / this.myLerpSteps;
            float f3 = (float) Mth.rotLerp(d0, this.getZRot(), this.lerpZRot);
            this.setZRot(f3);
            --this.myLerpSteps;
        }
    }

    @Override
    protected void lerpPositionAndRotationStep(int steps, double targetX, double targetY, double targetZ, double targetYRot, double targetXRot) {
        double d0 = (double) 1.0F / (double) steps;
        double d1 = Mth.lerp(d0, this.getX(), targetX);
        double d2 = Mth.lerp(d0, this.getY(), targetY);
        double d3 = Mth.lerp(d0, this.getZ(), targetZ);
        float f = (float) Mth.rotLerp(d0, (double) this.getYRot(), targetYRot);
        // 重写了这一行 Mth.lerp 改为了 Mth.rotLerp
        // float f1 = (float)Mth.lerp(d0, (double)this.getXRot(), targetXRot);
        float f1 = (float) Mth.rotLerp(d0, (double) this.getXRot(), targetXRot);
        this.setPos(d1, d2, d3);
        this.setRot(f, f1);
    }

    @Override
    public void addPassenger(@NotNull Entity passenger) {
        super.addPassenger(passenger);
        if (this.level().isClientSide) {
            this.clientOnAddPassenger(passenger);
        }
        if (passenger instanceof Player) {
            // 不强制覆盖 EffectMode——让用户在 GUI 里设置的模式保持持久
            this.setParticleVolume(PARTICLE_SLOW);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void clientOnAddPassenger(Entity passenger) {
        if (passenger instanceof LocalPlayer localPlayer) {
            this.awaitingDismountPosition = false;

            // 当本地玩家骑上来时播放音乐
            Minecraft.getInstance().getSoundManager().play(new FlyingSoundInstance(localPlayer));
        }
    }

    @Override
    public void removePassenger(@NotNull Entity passenger) {
        super.removePassenger(passenger);
        if (!this.isVehicle()) {
            if (this.level().isClientSide) {
                this.awaitingDismountPosition = passenger instanceof Player player && player.isLocalPlayer();
            } else {
                this.upperPlayers = null;
                this.absoluteSyncRequested = true;
            }
            this.onRiderOff();
        }
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        super.remove(reason);
    }

    @Override
    public boolean canAddPassenger(@NotNull Entity passenger) {
        // 只让玩家骑乘
        return super.canAddPassenger(passenger) && (passenger instanceof Player) && getPassengers().size() < getMaxPassengers();
    }

    // 渲染挂件晃动用的欧拉角
    public float pendantPitchO;
    public float pendantPitch;
    public float pendantRollO;
    public float pendantRoll;

    // 保存上一帧的渲染用数据
    @OnlyIn(Dist.CLIENT)
    private void saveRenderParam() {
        this.zRotO = this.zRot;
        this.swingOffsetO = this.swingOffset;
        this.nitrogenO = this.nitrogen;

        this.pendantPitchO = this.pendantPitch;
        this.pendantRollO = this.pendantRoll;
    }

    // 速度达到软上限时的挂件晃动基础角度
    private static final double MAX_ANGLE = 40d;
    // 速度达到软上限时的挂件晃动振幅
    private static final double MAX_AMPLITUDE = 5d;
    // 速度达到软上限时的挂件晃动频率
    private static final double MAX_FREQUENCY = 0.04d;
    // 用于扫帚角速度对挂件晃动的影响（按实际计算晃动太小了）
    private static final double PENDANT_YAW_FACTOR = 3.0;

    // 更新挂件物理
    private void updatePendantPhysics() {
        // 只有存在挂件时进行挂件晃动的计算，减少不必要计算量
        if (!getContainerItem(0).isEmpty()) {
            double yaw = Math.toRadians(this.getYRot());
            double speedZ = this.getDeltaMovement().z();
            double speedX = this.getDeltaMovement().x();
            double pendantForwardSpeed = Math.cos(yaw) * speedZ - Math.sin(yaw) * speedX;
            // 侧向速度以右方为正 方便挂件渲染
            double pendantLateralSpeed = -Math.sin(yaw) * speedZ + -Math.cos(yaw) * speedX;
            // 侧向速度还要算上角速度带来的线速度
            pendantLateralSpeed += Math.toRadians(deltaYRot) * BroomEntityRenderer.PENDANT_DISTANCE * PENDANT_YAW_FACTOR;

            // 获取速度软上限
            double maxHorizontalSpeed = ClientConfigHolder.getMaxHorizontalSpeed();
            double factorPitch = pendantForwardSpeed / maxHorizontalSpeed;
            double factorRoll = pendantLateralSpeed / maxHorizontalSpeed;
            double limitedFactorPitch = Math.min(1, factorPitch);
            double limitedFactorRoll = Math.min(1, factorRoll);
            // 如果速度不快则不晃动
            double frequencyPitch = factorPitch > 0.5d ? MAX_FREQUENCY * limitedFactorPitch : 0;
            double frequencyRoll = factorRoll > 0.5d ? MAX_FREQUENCY * limitedFactorRoll : 0;
            // 基础角度到了速度软上限还能继续变大，振幅和频率不要变大了
            this.pendantPitch = (float) (factorPitch * MAX_ANGLE + limitedFactorPitch * MAX_AMPLITUDE * Math.sin(this.tickCount * frequencyPitch));
            this.pendantRoll = (float) (factorRoll * MAX_ANGLE + limitedFactorRoll * MAX_AMPLITUDE * Math.sin(this.tickCount * frequencyRoll));
        }
    }

    // 当玩家刚下扫帚的处理
    public void onRiderOff() {
        // 这些参数实际上只有本地玩家在操作时用的上，所以不需要同步
        this.sprinting = false;
        this.nitrogen = 0d;
        this.ejectingNitrogen = 0d;
        this.deltaXRot = 0d;
        this.deltaYRot = 0d;
        this.deltaZRot = 0d;
        this.pendantPitch = 0f;
        this.pendantRoll = 0f;
        // 保留还没走完的位置和朝向，避免旧的俯仰和侧倾在下车后又被插值写回。
        this.lerpXRot = 0f;
        this.myLerpSteps = 0;
        this.setXRot(0f);
        this.setZRot(0f);
        this.setParticleVolume(0);
    }

    public void tick() {
        // 所有的 @Onlyin
        if (this.level().isClientSide) {
            this.saveRenderParam();
        }

        super.tick();
        this.tickLerp();
        this.updateSwing();

        /*
        if (this.tickCount % 5 == 0) {
            ModMain.LOGGER.info("Pos: {}", this.position());
        }
        */

        if (this.isControlledByLocalInstance()) {
            if (this.level().isClientSide) {
                // 由客户端操控
                this.controlBroom();
                this.updateNitrogen();
                this.updateMotion();
                // 只有客户端操控时才更新挂件摆动
                this.updatePendantPhysics();
                // 判断只有各角度有变化才向服务器发送同步包
                if (Math.abs(this.getZRot() - this.zRotO) > EPSILON
                        || Math.abs(this.pendantPitch - this.pendantPitchO) > EPSILON
                        || Math.abs(this.pendantRoll - this.pendantRollO) > EPSILON)
                    PacketDistributor.sendToServer(new C2SBroomSyncPacket(this.getId(), this.getZRot(), this.pendantPitch, this.pendantRoll));
            } else {
                // 由服务端操控 上面必没有玩家
                this.floating();
                this.updateMotion();
            }
        } else {
            this.setDeltaMovement(Vec3.ZERO);
            if (!this.level().isClientSide) {
                if (this.isVehicle()) {
                    if (this.getControllingPassenger() instanceof Player player) {
                        player.setShiftKeyDown(false);
                    }
                }
            }
        }

        this.applyEffects();
    }


    // 粒子量，0-10级，会每（11-particleVolume）tick 产生一个粒子
    public static final int PARTICLE_SLOW = 9;
    public static final int PARTICLE_SPRINT = 10;
    private boolean wasRenderingTrail = false;

    // 模型局部坐标，帚穗中心比实体原点高约 0.1 格。
    private static final double TRAIL_DISTANCE = 1.25;
    private static final double TRAIL_HEIGHT = 0.1;

    private Vec3 getTrailAnchor() {
        // 对应 BroomEntityRenderer 的 Y、X、Z 旋转和平移，作用于局部点时逆序执行。
        Vector3d offset = new Vector3d(0.0, TRAIL_HEIGHT + swingOffset, -TRAIL_DISTANCE)
                .rotateZ(Math.toRadians(getZRot()))
                .rotateX(Math.toRadians(getXRot()))
                .rotateY(Math.toRadians(-getYRot()));
        return position().add(offset.x, offset.y, offset.z);
    }

    // 应用粒子效果和拖尾
    private void applyEffects() {
        if (!this.level().isClientSide) return;
        // 没乘客时不渲染特效（防止下车后 EffectMode 残留导致特效不停）
        if (!this.isVehicle()) {
            if (this.wasRenderingTrail) {
                this.wasRenderingTrail = false;
                TrailManager.removeTrail(this.getId());
            }
            return;
        }

        EffectMode mode = this.getEffectMode();
        boolean particles = mode == EffectMode.PARTICLES_ONLY || mode == EffectMode.ALL_ON;
        boolean trail = mode == EffectMode.TRAIL_ONLY || mode == EffectMode.ALL_ON;

        // 拖尾
        if (trail) {
            this.wasRenderingTrail = true;
            TrailManager.addPoint(this.getId(), getTrailAnchor(), this.level().getGameTime());
        } else if (this.wasRenderingTrail) {
            this.wasRenderingTrail = false;
            TrailManager.removeTrail(this.getId());
        }

        // 粒子 (独立于拖尾)
        if (particles && this.getParticleVolume() > 0) {
            // 旁观端只插值坐标，物理速度为零。用本 tick 的实际位移驱动粒子，不回写实体速度。
            Vec3 movement = this.isControlledByLocalInstance()
                    ? this.getDeltaMovement()
                    : this.position().subtract(this.xo, this.yo, this.zo);
            double horizontalSpeed = movement.horizontalDistance();
            // 如果水平速度几乎没有则不生成粒子
            if (horizontalSpeed < EPSILON) {
                return;
            }
            double speedRatio = horizontalSpeed / ClientConfigHolder.getMaxHorizontalSpeed();
            speedRatio = Mth.clamp(speedRatio, 0.0, 1.0);
            int addInterval = 11 - (int) (this.getParticleVolume() * speedRatio);
            addInterval = Math.max(addInterval, 1);
            if (this.tickCount % addInterval == 0) {
                double yaw = Math.toRadians(getYRot());
                Vec3 tailPos = position().add(1.5 * Math.sin(yaw), 0.0, -1.5 * Math.cos(yaw));
                Vec3 n = tailPos.subtract(this.position()).normalize();
                // 粒子以 tailPos 为圆心，在垂直于 n 的平面上旋转
                Vec3 up = new Vec3(0, 1, 0);
                if (Math.abs(n.dot(up)) > 0.99) {
                    up = new Vec3(1, 0, 0);
                }
                Vec3 u = up.cross(n).normalize();
                Vec3 v = n.cross(u);
                double angle = Math.toRadians(this.tickCount * 15);
                double radius = 0.15d + Math.random() * 0.2d;
                double cos = Math.cos(angle) * radius;
                double sin = Math.sin(angle) * radius;
                double px = tailPos.x + u.x * cos + v.x * sin;
                double py = tailPos.y + u.y * cos + v.y * sin;
                double pz = tailPos.z + u.z * cos + v.z * sin;
                StarParticleOptions options = new StarParticleOptions(3f, 0.15f);
                this.level().addParticle(options, px, py, pz, movement.x, movement.y, movement.z);
            }
        }
    }

    // 重力加速度
    private static final double GRAVITY_ACC = 0.02d;

    private void falling() {
        // 缓缓下降
        if (!this.onGround() && this.getDeltaMovement().y > -0.15) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, -GRAVITY_ACC, 0));
        }
        // 落地后速度归零
        if (this.onGround() || this.verticalCollision) {
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    // 智能漂浮模式下自动跟随速度因子
    private static final double FLOAT_FOLLOW_FACTOR = 0.6d;
    // 扫帚上方玩家的缓存
    private List<Player> upperPlayers = null;

    private void floating() {
        // 为服务端专用控制扫帚悬浮的方法
        if (this.level().isClientSide) {
            return;
        }
        HoverMode mode = this.getHoverMode();
        switch (mode) {
            case NEVER -> {
                this.falling();
            }
            // 下车时由追踪器对齐一次位置，悬停期间无需反复发传送包。
            case ALWAYS -> this.setDeltaMovement(Vec3.ZERO);
            case SMART -> {
                // 如果距离地面只有一格则自然下落
                if (!this.isAboveGround()) {
                    this.upperPlayers = null;
                    falling();
                    return;
                }

                int checkInterval = ClientConfigHolder.getCheckInterval();
                if (this.tickCount % checkInterval == 0 || this.upperPlayers == null) {
                    this.upperPlayers = this.getPlayersAbove();
                }
                // 使用缓存前先剔除掉无效的
                this.upperPlayers.removeIf(p -> !p.isAlive() || !this.isPlayerAbove(p)); // 自定义快速检测
                // 脚下碰撞需要精确的 Y。让追踪器统一校正，不能单独改某个客户端的解码基准。
                if (this.tickCount % checkInterval == 0 && !this.upperPlayers.isEmpty()) {
                    this.absoluteSyncRequested = true;
                    for (Player player : this.upperPlayers) {
                        if (player instanceof ServerPlayer serverPlayer) {
                            if (serverPlayer.getBoundingBox().minY < this.getBoundingBox().maxY) {
                                // 给玩家补偿一些高度使得不卡碰撞箱
                                serverPlayer.setPos(
                                        serverPlayer.getX(),
                                        this.getBoundingBox().maxY + DISMOUNT_OFFSET,
                                        serverPlayer.getZ()
                                );
                            }
                        }
                    }
                }

                if (this.upperPlayers.isEmpty()) {
                    this.falling();
                } else {
                    if (this.upperPlayers.size() == 1) {
                        // 在空中时跟随玩家；在地面上时保持静止
                        Player player = this.upperPlayers.getFirst();
                        double speedZ = (player.getZ() - this.getZ()) * FLOAT_FOLLOW_FACTOR;
                        double speedX = (player.getX() - this.getX()) * FLOAT_FOLLOW_FACTOR;
                        this.setDeltaMovement(speedX, 0d, speedZ);
                        // 持续跟随时每 tick 检查位移，避免两步插值走完后停住等包。
                        if (Math.abs(speedX) >= EPSILON || Math.abs(speedZ) >= EPSILON) {
                            this.hasImpulse = true;
                        }
                    }
                    // else {} 如果扫帚上面的玩家数量超过1个则依旧悬停不动
                }
            }
        }
    }

    /**
     * 检查扫帚是否在空中（正下方 1 格内无固体方块）。
     * 用于替代 {@code onGround()}，避免实体刚生成或 Y 速度为 0 时 onGround flag 不准确的问题。
     */
    private boolean isAboveGround() {
        return this.level().getBlockState(this.blockPosition().below()).isAir();
    }

    /**
     * 检测扫帚底部到下方最近固体方块的距离。
     * 向下扫描 {@link #NEAR_GROUND_THRESHOLD} 格，返回距离。
     * 找不到固体方块时返回 {@link Double#MAX_VALUE}。
     */
    private double getGroundDistance() {
        AABB box = this.getBoundingBox();
        double broomBottom = box.minY;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // 从扫帚正下方开始，每次下移0.25格扫描
        for (double y = broomBottom; y >= broomBottom - NEAR_GROUND_THRESHOLD; y -= 0.25) {
            pos.set(this.getBlockX(), (int) Math.floor(y), this.getBlockZ());
            if (!this.level().getBlockState(pos).isAir()) {
                // 获取该方块碰撞箱的实际顶部高度
                VoxelShape shape = this.level().getBlockState(pos).getCollisionShape(this.level(), pos);
                double blockTop = shape.isEmpty() ? pos.getY() + 1.0 : shape.max(Direction.Axis.Y) + pos.getY();
                return broomBottom - blockTop;
            }
        }
        return Double.MAX_VALUE;
    }

    // 判定玩家是否在扫帚上方时的高度方向扩展
    private static final double HEIGHT_OFFSET = 1.1d;

    private AABB getAboveSearchBox() {
        AABB box = this.getBoundingBox();
        return box.expandTowards(0d, HEIGHT_OFFSET, 0d);
//        return new AABB(
//                box.minX, box.minY + HEIGHT_OFFSET, box.minZ,
//                box.maxX, box.maxY + HEIGHT_OFFSET, box.maxZ
//                );
    }

    // 用于获取扫帚上方的玩家列表
    private @NotNull List<Player> getPlayersAbove() {
        AABB searchBox = this.getAboveSearchBox();
        return this.level().getEntitiesOfClass(
                Player.class,
                searchBox,
                player -> !player.isSpectator() && !player.isPassenger() // 排除旁观者和骑乘者
        );
    }

    // 用于判断扫帚上方玩家缓存中的玩家还在不在扫帚上方
    private boolean isPlayerAbove(@NotNull Player player) {
        return player.getBoundingBox().intersects(this.getAboveSearchBox());
    }

    protected void updateSwing() {
        // 只有有乘客并且是客户端才上下飘动
        if (this.level().isClientSide && this.isVehicle()) {
            // 为了使同一个画面的两把扫帚漂浮节奏不一样
            float phase = (this.getId() % 1000) * 0.1f;
            this.swingOffset = Math.sin((this.tickCount * 0.1d) + phase) * 0.1d;
            // 增加一个偏移，减少穿模
            this.swingOffset += 0.05D;
        } else {
            this.swingOffset = 0;
        }
    }

    public boolean canUseNitrogen() {
        return sprinting && nitrogen > maxNitrogen / 2D && tickCount - lastUseNitrogenTick > nitrogenCoolDown;
    }

    private void updateNitrogen() {
        // 每tick扣除氮气 （目的是不漂移或者漂移的不够就消耗）
        this.nitrogen -= nitrogenWaste;
        if (this.nitrogen < EPSILON) this.nitrogen = 0;

        // 只有已经在冲刺状态，并且没有正在释放氮气才获得氮气
        if (this.sprinting && this.ejectingNitrogen == 0d) {
            // 通过侧滑的速度获取氮气
            double speedZ = this.getDeltaMovement().z();
            double speedX = this.getDeltaMovement().x();
            double yaw = Math.toRadians(this.getYRot());
            double driftSpeed = Math.abs(Math.sin(yaw) * speedZ + Math.cos(yaw) * speedX);
            this.nitrogen += driftSpeed * driftSpeedToNitrogenEfficiency;
            if (this.nitrogen > maxNitrogen) {
                this.nitrogen = maxNitrogen;
            }
            if (nitrogen == maxNitrogen && nitrogenO < maxNitrogen) {
                lastFullNitrogenTick = tickCount;
            }
        }
    }

    private void updateMotion() {
        double speedY = this.getDeltaMovement().y();
        double speedX = this.getDeltaMovement().x();
        double speedZ = this.getDeltaMovement().z();

        speedY *= frictionVertical;
        if (sprinting) {
            speedX *= sprintingFrictionHorizontal;
            speedZ *= sprintingFrictionHorizontal;
            this.deltaYRot *= sprintingFrictionYRot;
        } else {
            speedX *= defaultFrictionHorizontal;
            speedZ *= defaultFrictionHorizontal;
            this.deltaYRot *= defaultFrictionYRot;
        }

        this.deltaXRot *= frictionXZRot;
        this.deltaZRot *= frictionXZRot;

        // 使极小的速度归零
        if (Math.abs(speedX) < EPSILON) speedX = 0d;
        if (Math.abs(speedY) < EPSILON) speedY = 0d;
        if (Math.abs(speedZ) < EPSILON) speedZ = 0d;
        if (Math.abs(this.deltaXRot) < EPSILON) this.deltaXRot = 0d;
        if (Math.abs(this.deltaYRot) < EPSILON) this.deltaYRot = 0d;
        if (Math.abs(this.deltaZRot) < EPSILON) this.deltaZRot = 0d;

        // double speedHorizontal = Math.sqrt(speedX * speedX + speedZ * speedZ);
        // 改为平方，少算一次开方节省性能
        double speedHorizontal2 = speedX * speedX + speedZ * speedZ;
        if (speedHorizontal2 > getMaxHorizontalSpeed() * getMaxHorizontalSpeed()) {
            speedX *= defaultFrictionHorizontal;
            speedZ *= defaultFrictionHorizontal;
        }

        this.setDeltaMovement(speedX, speedY, speedZ);
        this.setYRot((float) (this.getYRot() + this.deltaYRot) % 360f);
        this.setXRot((float) ((this.getXRot() + this.deltaXRot) * xzRotRecover) % 360f);
        this.setZRot((float) ((this.getZRot() + this.deltaZRot) * xzRotRecover) % 360f);

        // 这里直接加上 hoverSpeedY
        this.move(MoverType.SELF, this.getDeltaMovement().add(0, this.hoverSpeedY, 0));
        // 然后马上清除 表现为达到指定高度以后瞬间停止上升
        this.hoverSpeedY = 0d;
    }

    // 一些操控数据
    public double deltaYRot = 0d; // Y 角速度
    public double deltaXRot = 0d; // X 角速度
    public double deltaZRot = 0d; // Z 角速度
    // 用于保持冲刺
    public boolean sprinting = false;
    // 是否正在氮气加速 同时用来获取释放瞬间的氮气值
    public double ejectingNitrogen = 0d;
    // 用漂移量积攒氮气 同时也可以用氮气量判断现在是否还在漂移
    public double nitrogenO = 0d; // 用于渲染氮气槽GUI使用的上一物理帧氮气值
    public double nitrogen = 0d;
    protected int lastUseNitrogenTick = 0; // 上次使用氮气加速时间
    public int lastFullNitrogenTick = -20;
    public static final int nitrogenCoolDown = 40; // 氮气加速冷却ticks
    public static final int nitrogenLasting = 20; // 氮气加速持续时间
    public static final double nitrogenWaste = 0.2D; // 每tick自动消耗氮气量
    public static final double maxNitrogen = 4.0D; // 最大氮气量 直接对应持续时间内总共能获得的速度

    public static final double driftSpeedToNitrogenEfficiency = 0.3D; // 侧滑速度转化为氮气的系数

    public static final double accForward = 0.06D;
    public static final double accBackward = 0.03D;
    public static final double accLateral = 0.03D; // 侧方平移加速度
    public static final double accRotation = 1.5D; // 转向角加速度
    public static final double accVertical = 0.06D;

    public static double getMaxHorizontalSpeed() {
        return ClientConfigHolder.getMaxHorizontalSpeed();
    }

    public static final double sprintingAccVertical = 0.12D; // 冲刺状态下的垂直速度
    // 默认阻尼 因为冲刺键会减小阻尼
    public static final double defaultFrictionHorizontal = 0.9D;
    public static final double defaultFrictionYRot = 0.9D;
    // 加速时 飘移用的阻尼系数
    public static final double sprintingFrictionHorizontal = 0.98D;
    public static final double sprintingFrictionYRot = 0.96D;
    // 旋转方向的阻尼
    public static final double frictionXZRot = 0.8D;
    public static final double frictionVertical = 0.9D;
    // 俯仰、滚转恢复系数
    public static final double xzRotRecover = 0.75D;
    // 水平速度系数因子
    public static double horizontalSpeedFactor = 1.2D;

    // 近地悬浮系统常量
    private static final double NEAR_GROUND_THRESHOLD = 1.0D;  // 近地状态判定距离（格）
    private static final double HOVER_ACTIVATE_THRESHOLD = 0.25D; // 悬浮力激活距离（格）
    private static final double HOVER_SPEED = 0.02D;            // 悬浮升高速度
    private static final float STEP_HEIGHT = 1.0F; // 步上高度（格）
    private double hoverSpeedY = 0; // 用于近地悬浮时修正Y轴速度的分量

    // 近地状态（每tick在controlBroom中计算，用于判断是否提供悬浮速度）
    private boolean isNearGround = false;

    /*
     * MC坐标系： X向东 Z向南 Y向上
     * getYRot() 返回一个 以正南为0度，顺时针增加的角度数
     * */

    @OnlyIn(Dist.CLIENT)
    private void controlBroom() {
        var defaultKeys = Minecraft.getInstance().options;
        boolean hasHorizontalInputThisTick = false;
        double accLinearFactor = ClientConfigHolder.getAccLinearFactor();
        double accAngularFactor = ClientConfigHolder.getAccAngularFactor();

        if (defaultKeys.keySprint.isDown()) {
            // 使用氮气加速
            if (canUseNitrogen()) {
                if (Minecraft.getInstance().player != null) {
                    Minecraft.getInstance().getSoundManager().play(new EjectingSoundInstance(Minecraft.getInstance().player));
                }
                this.lastUseNitrogenTick = this.tickCount;
                this.ejectingNitrogen = this.nitrogen / (double) nitrogenLasting;
                this.nitrogen = 0d;
            }
            sprinting = true;
            hasHorizontalInputThisTick = true;
        }
        if (defaultKeys.keyUp.isDown()) {
            this.addForwardSpeed(accForward * accLinearFactor);
            hasHorizontalInputThisTick = true;
        }
        if (defaultKeys.keyDown.isDown()) {
            this.addBackwardSpeed(accBackward * accLinearFactor);
            hasHorizontalInputThisTick = true;
        }
        if (defaultKeys.keyLeft.isDown()) {
            this.deltaYRot -= accRotation * accAngularFactor;
            this.deltaZRot -= accRotation * accAngularFactor;
            this.addForwardSpeed((accRotation / 80D) * accLinearFactor);
            hasHorizontalInputThisTick = true;
        }
        if (defaultKeys.keyRight.isDown()) {
            this.deltaYRot += accRotation * accAngularFactor;
            this.deltaZRot += accRotation * accAngularFactor;
            this.addForwardSpeed((accRotation / 80D) * accLinearFactor);
            hasHorizontalInputThisTick = true;
        }
        if (ModKeys.keyAscend.isDown()) {
            if (this.sprinting) {
                this.addVerticalSpeed(sprintingAccVertical * accLinearFactor);
                this.deltaXRot -= accRotation * accAngularFactor;
            } else {
                this.addVerticalSpeed(accVertical * accLinearFactor);
                this.deltaXRot -= (accRotation / 1.5D) * accAngularFactor;
            }
        }
        if (ModKeys.keyDescend.isDown()) {
            if (this.sprinting) {
                this.addVerticalSpeed(-sprintingAccVertical * accLinearFactor);
                this.deltaXRot += accRotation * accAngularFactor;
            } else {
                this.addVerticalSpeed(-accVertical * accLinearFactor);
                this.deltaXRot += (accRotation / 1.5D) * accAngularFactor;
            }
        }
        if (!hasHorizontalInputThisTick) {
            this.sprinting = false;
        }
        // 正在氮气加速
        if (this.ejectingNitrogen > 0) {
            this.addForwardSpeed(this.ejectingNitrogen);
            if (this.tickCount - this.lastUseNitrogenTick > nitrogenLasting) {
                this.ejectingNitrogen = 0d;
            }
        }

        // === 近地悬浮系统 ===
        double groundDistance = this.getGroundDistance();
        this.isNearGround = groundDistance < NEAR_GROUND_THRESHOLD;

        // 近地悬浮：离地太近时给微量向上速度
        if (this.isNearGround && groundDistance < HOVER_ACTIVATE_THRESHOLD) {
            // double factor = 1.0 - (groundDistance / HOVER_ACTIVATE_THRESHOLD);
            this.hoverSpeedY = HOVER_SPEED; //* factor;
        }
        // 避障系统：通过重写maxUpStep()和onGround()启用原版auto-step，
        // Entity.collide()会自动处理步上——无需在此额外处理
    }

    private void addForwardSpeed(double acc) {
        // 只设置速度不应用，在updateMotion里面统一应用
        double yaw = Math.toRadians(this.getYRot());    // yaw被转为了弧度，需要度数直接用getYRot()
        double deltaSpeedX = -Math.sin(yaw) * acc * horizontalSpeedFactor;
        double deltaSpeedZ = Math.cos(yaw) * acc * horizontalSpeedFactor;
        this.addDeltaMovement(new Vec3(deltaSpeedX, 0, deltaSpeedZ));
    }

    private void addBackwardSpeed(double acc) {
        double yaw = Math.toRadians(this.getYRot());    // yaw被转为了弧度，需要度数直接用getYRot()
        double deltaSpeedX = Math.sin(yaw) * acc * horizontalSpeedFactor;
        double deltaSpeedZ = -Math.cos(yaw) * acc * horizontalSpeedFactor;
        this.addDeltaMovement(new Vec3(deltaSpeedX, 0, deltaSpeedZ));
    }

    private void addLeftSpeed(double acc) {
        double yaw = Math.toRadians(this.getYRot());
        double deltaSpeedX = Math.cos(yaw) * acc * horizontalSpeedFactor;
        double deltaSpeedZ = Math.sin(yaw) * acc * horizontalSpeedFactor;
        this.addDeltaMovement(new Vec3(deltaSpeedX, 0, deltaSpeedZ));
    }

    private void addRightSpeed(double acc) {
        double yaw = Math.toRadians(this.getYRot());
        double deltaSpeedX = -Math.cos(yaw) * acc * horizontalSpeedFactor;
        double deltaSpeedZ = -Math.sin(yaw) * acc * horizontalSpeedFactor;
        this.addDeltaMovement(new Vec3(deltaSpeedX, 0, deltaSpeedZ));
    }

    private void addVerticalSpeed(double acc) {
        this.addDeltaMovement(new Vec3(0, acc, 0));
    }
}
