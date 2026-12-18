package cn.mlus.bettervannilafishes.entity.latimeria;

import cn.mlus.bettervannilafishes.entity.epinephelus.BvfEpinephelusEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import net.minecraftforge.common.ForgeMod;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;

public abstract class LatimeriaEntity extends BvfEpinephelusEntity {
    private int fleeUntilTick;
    private Vec3 threatPosition;

    protected LatimeriaEntity(EntityType<? extends WaterAnimal> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new MoveControl(this) {
            @Override
            public void tick() {
                if (!LatimeriaEntity.this.isInWater() || this.operation != Operation.MOVE_TO
                        || this.mob.getNavigation().isDone()) {
                    this.mob.setSpeed(0.0F);
                    this.mob.setZza(0.0F);
                    this.mob.setYya(0.0F);
                    return;
                }
                double dx = this.wantedX - this.mob.getX();
                double dy = this.wantedY - this.mob.getY();
                double dz = this.wantedZ - this.mob.getZ();
                if (dx * dx + dy * dy + dz * dz < 0.25D) {
                    this.operation = Operation.WAIT;
                    this.mob.setSpeed(0.0F);
                    this.mob.setZza(0.0F);
                    this.mob.setYya(0.0F);
                    return;
                }
                float yaw = (float)(Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float pitch = Mth.clamp((float)(-Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz))
                        * Mth.RAD_TO_DEG), -85.0F, 85.0F);
                this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 5.0F));
                this.mob.setXRot(this.rotlerp(this.mob.getXRot(), pitch, 2.5F));
                this.mob.yBodyRot = this.mob.getYRot();
                this.mob.yHeadRot = this.mob.getYRot();
                // Apply movement speed once; unit inputs avoid squaring the slow swim speed.
                double swimFactor = this.mob.isAggressive() || this.mob.isSprinting() ? 0.05D : 0.04D;
                this.mob.setSpeed((float)(this.speedModifier
                        * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * swimFactor));
                this.mob.setZza(Mth.cos(this.mob.getXRot() * Mth.DEG_TO_RAD));
                this.mob.setYya(-Mth.sin(this.mob.getXRot() * Mth.DEG_TO_RAD));
            }
        };
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            String animation;
            if (!this.isInWater()) {
                animation = "animation.flop";
            } else if (state.isMoving() || this.getDeltaMovement().lengthSqr() > 1.0E-6D) {
                animation = this.isAggressive() || this.isSprinting()
                        ? "animation.quickly_swim" : "animation.swim";
            } else {
                animation = "animation.idle";
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
        }));
        controllers.add(new AnimationController<>(this, "extra", 4, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.attack")));
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new Goal() {
            private int nextPathTick;

            {
                this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
            }

            @Override
            public boolean canUse() {
                return LatimeriaEntity.this.isInWater() && LatimeriaEntity.this.wasRecentlyHurt();
            }

            @Override
            public boolean canContinueToUse() {
                return this.canUse();
            }

            @Override
            public void start() {
                LatimeriaEntity.this.setTarget(null);
                LatimeriaEntity.this.setAggressive(false);
                LatimeriaEntity.this.setSprinting(true);
                this.nextPathTick = 0;
                this.tick();
            }

            @Override
            public void tick() {
                if (LatimeriaEntity.this.tickCount < this.nextPathTick) return;
                this.nextPathTick = LatimeriaEntity.this.tickCount + 10;
                Vec3 threat = LatimeriaEntity.this.threatPosition;
                Vec3 destination = null;
                double bestDistance = LatimeriaEntity.this.position().distanceToSqr(threat);
                for (int i = 0; i < 16; i++) {
                    Vec3 candidate = BehaviorUtils.getRandomSwimmablePos(LatimeriaEntity.this, 12, 5);
                    if (candidate != null && candidate.distanceToSqr(threat) > bestDistance) {
                        bestDistance = candidate.distanceToSqr(threat);
                        destination = candidate;
                    }
                }
                if (destination != null) {
                    LatimeriaEntity.this.getNavigation().moveTo(destination.x, destination.y, destination.z, 2.0D);
                }
            }

            @Override
            public void stop() {
                LatimeriaEntity.this.setSprinting(false);
                LatimeriaEntity.this.getNavigation().stop();
                LatimeriaEntity.this.getMoveControl().setWantedPosition(
                        LatimeriaEntity.this.getX(), LatimeriaEntity.this.getY(), LatimeriaEntity.this.getZ(), 0.0D);
            }
        });
    }

    private boolean wasRecentlyHurt() {
        return this.tickCount < this.fleeUntilTick;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !this.level().isClientSide) {
            this.fleeUntilTick = this.tickCount + 100;
            this.threatPosition = source.getSourcePosition();
            if (this.threatPosition == null) {
                this.threatPosition = this.position().subtract(this.getLookAngle());
            }
            this.setTarget(null);
            this.setAggressive(false);
            this.getNavigation().stop();
        }
        return damaged;
    }

    @Override
    protected boolean canRetaliate() {
        return false;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 15.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.18)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(ForgeMod.SWIM_SPEED.get(), 0.4);
    }

    @Override
    protected boolean canHunt(AbstractFish fish) {
        return !this.wasRecentlyHurt() && fish.getBbWidth() <= 0.8F;
    }
}
