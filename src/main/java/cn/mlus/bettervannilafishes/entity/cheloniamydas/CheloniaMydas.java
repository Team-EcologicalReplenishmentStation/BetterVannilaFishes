package cn.mlus.bettervannilafishes.entity.cheloniamydas;

import cn.mlus.bettervannilafishes.entity.dermochelyscoriacea.DermochelysCoriacea;
import cn.mlus.bettervannilafishes.init.BvfItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CheloniaMydas extends DermochelysCoriacea {
    private static final EntityDataAccessor<Boolean> WATER_IDLE =
            SynchedEntityData.defineId(CheloniaMydas.class, EntityDataSerializers.BOOLEAN);

    public CheloniaMydas(EntityType<? extends CheloniaMydas> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(BASE_MOVEMENT_SPEED * 0.8D)
                .add(Attributes.MAX_HEALTH, 15.0D)
                .add(Attributes.ARMOR, 6.0D);
    }

    @Override
    protected double getMaxHealthForAge() {
        return 15.0D;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.getType().getDimensions().scale(this.isBaby() ? 0.65F : 1.0F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(WATER_IDLE, true);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 10.0F, 1.8D, 2.0D) {
            @Override
            public void start() {
                super.start();
                CheloniaMydas.this.setEscaping(true);
            }

            @Override
            public void stop() {
                super.stop();
                CheloniaMydas.this.setEscaping(false);
            }
        });
    }

    @Override
    protected void registerWanderGoals() {
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0D, 100, false) {
            @Override
            public boolean canUse() {
                return CheloniaMydas.this.isInWater() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return CheloniaMydas.this.isInWater() && super.canContinueToUse();
            }

            @Override
            protected @Nullable Vec3 getPosition() {
                return BehaviorUtils.getRandomSwimmablePos(CheloniaMydas.this, 10, 7);
            }
        });
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.7D, 120, false) {
            @Override
            public boolean canUse() {
                return !CheloniaMydas.this.isInWater() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !CheloniaMydas.this.isInWater() && super.canContinueToUse();
            }
        });
    }

    @Override
    protected boolean swimsContinuously() {
        return false;
    }

    @Override
    protected float getLandTurnSpeedMultiplier() {
        return 0.5F;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.entityData.set(WATER_IDLE, this.getNavigation().isDone() && !this.isSprinting());
        }
    }

    @Override
    protected String getWaterAnimation() {
        return this.entityData.get(WATER_IDLE) ? "animation.swim_idle" : super.getWaterAnimation();
    }

    @Override
    protected int getBabyWalkCycleLength() {
        return 20;
    }

    @Override
    protected int getVariantCount() {
        return 3;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(BvfItems.CHELONIA_MYDAS_BUCKET.get());
    }

    @Override
    public @Nullable ItemEntity spawnAtLocation(ItemStack stack) {
        if (stack.is(BvfItems.CHELONIA_MYDAS.get())) {
            stack.getOrCreateTag().putInt("Variant", this.getVariant());
        }
        return super.spawnAtLocation(stack);
    }
}
