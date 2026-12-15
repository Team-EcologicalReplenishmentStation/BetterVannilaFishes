package cn.mlus.bettervannilafishes.entity.galeocerdo.ai;

import cn.mlus.bettervannilafishes.effect.BvfBleedingEffect;
import cn.mlus.bettervannilafishes.entity.BvfWaterAnimal;
import cn.mlus.bettervannilafishes.entity.galeocerdo.navigation.SharkNavigation;
import cn.mlus.bettervannilafishes.util.TickHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.NotNull;

public class SharkMeleeAttackGoal extends MeleeAttackGoal {
    BvfWaterAnimal mob;
    private final int bleedingStep;
    private final int maxBleedingAmp;

    public SharkMeleeAttackGoal(BvfWaterAnimal pMob, double pSpeedModifier, boolean pFollowingTargetEvenIfNotSeen) {
        this(pMob, pSpeedModifier, pFollowingTargetEvenIfNotSeen, 2, 5);
    }

    public SharkMeleeAttackGoal(BvfWaterAnimal pMob, double pSpeedModifier, boolean pFollowingTargetEvenIfNotSeen, int bleedingStep, int maxBleedingAmp) {
        super(pMob, pSpeedModifier, pFollowingTargetEvenIfNotSeen);
        this.mob = pMob;
        this.bleedingStep = bleedingStep;
        this.maxBleedingAmp = maxBleedingAmp;
    }

    @Override
    public boolean canUse() {
        return super.canUse() && mob.getTarget().isInWater();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && mob.getTarget().isInWater();
    }

    @Override
    public void start() {
        super.start();
        this.mob.getAttribute(ForgeMod.SWIM_SPEED.get()).setBaseValue(4);
    }

    @Override
    public void stop() {
        super.stop();
        LivingEntity livingentity = this.mob.getTarget();
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingentity)) {
            this.mob.setTarget(null);
        }

        this.mob.setAggressive(false);
        this.mob.getAttribute(ForgeMod.SWIM_SPEED.get()).setBaseValue(1);
    }

    @Override
    protected void resetAttackCooldown() {
        this.ticksUntilNextAttack = 60;
    }

    @Override
    protected void checkAndPerformAttack(@NotNull LivingEntity pEnemy, double pDistToEnemySqr) {
        if (pDistToEnemySqr > this.getAttackReachSqr(pEnemy) || this.getTicksUntilNextAttack() > 0) {
            return;
        }

        this.resetAttackCooldown();
        this.mob.triggerAnim("extra","attack");

        TickHelper.tickLater(this.mob.level(),15, () ->{
            if (pEnemy.isAlive() && this.mob.distanceToSqr(pEnemy) <= this.getAttackReachSqr(pEnemy) + 1.0D) {
                this.mob.swing(InteractionHand.MAIN_HAND);
                this.mob.doHurtTarget(pEnemy);
                if (this.bleedingStep > 0) {
                    BvfBleedingEffect.giveBleedingEffect(pEnemy, this.bleedingStep, this.maxBleedingAmp);
                }
                this.ticksUntilNextPathRecalculation = 60 + this.mob.getRandom().nextInt(10);
                // Captured passengers may return the squid's navigation instead of their own.
                if (this.mob.getNavigation() instanceof SharkNavigation navigation) {
                    navigation.alterCreatePath(pEnemy, 0, -1);
                }
            }
        });
    }
}
