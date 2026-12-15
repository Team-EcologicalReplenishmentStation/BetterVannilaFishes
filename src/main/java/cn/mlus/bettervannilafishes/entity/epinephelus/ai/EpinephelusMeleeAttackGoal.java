package cn.mlus.bettervannilafishes.entity.epinephelus.ai;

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

public class EpinephelusMeleeAttackGoal extends MeleeAttackGoal {
    BvfWaterAnimal mob;
    public EpinephelusMeleeAttackGoal(BvfWaterAnimal pMob, double pSpeedModifier, boolean pFollowingTargetEvenIfNotSeen) {
        super(pMob, pSpeedModifier, pFollowingTargetEvenIfNotSeen);
        this.mob = pMob;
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
        this.mob.getAttribute(ForgeMod.SWIM_SPEED.get()).setBaseValue(2);
    }

    @Override
    public void stop() {
        super.stop();
        LivingEntity livingentity = this.mob.getTarget();
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingentity)) {
            this.mob.setTarget(null);
        }

        this.mob.setAggressive(false);
        this.mob.getAttribute(ForgeMod.SWIM_SPEED.get()).setBaseValue(0.8);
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
                BvfBleedingEffect.giveBleedingEffect(pEnemy,1,4);
                this.ticksUntilNextPathRecalculation = 60 + this.mob.getRandom().nextInt(10);
                // Captured passengers may return the squid's navigation instead of their own.
                if (this.mob.getNavigation() instanceof SharkNavigation navigation) {
                    navigation.alterCreatePath(pEnemy, 0, -1);
                }
            }
        });
    }
}
