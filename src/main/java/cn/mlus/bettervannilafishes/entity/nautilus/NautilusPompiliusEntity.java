package cn.mlus.bettervannilafishes.entity.nautilus;

import cn.mlus.bettervannilafishes.client.animator.BvfNautilusPompiliusAnimator;
import cn.mlus.bettervannilafishes.client.animator.GeneralAnimator;
import cn.mlus.bettervannilafishes.entity.BvfEntity;
import cn.mlus.bettervannilafishes.entity.GeneralBodyControl;
import cn.mlus.bettervannilafishes.entity.ai.BvfFollowOwnerGoal;
import cn.mlus.bettervannilafishes.init.BvfItems;
import cn.mlus.bettervannilafishes.init.BvfMobEffects;
import cn.mlus.bettervannilafishes.util.BvfUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Predicate;

public class NautilusPompiliusEntity extends TamableAnimal implements GeoEntity, BvfEntity<NautilusPompiliusEntity>, Bucketable {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.idle");
    private static final RawAnimation SWIMMING = RawAnimation.begin().thenLoop("animation.swimming");
    private static final RawAnimation IDLE_FEEDING = RawAnimation.begin().thenLoop("animation.idle_feeding");
    private static final RawAnimation SWIMMING_FEEDING = RawAnimation.begin().thenLoop("animation.swimming_feeding");
    private static final RawAnimation FLOP = RawAnimation.begin().thenLoop("animation.flop");
    private static final RawAnimation SHELTER = RawAnimation.begin().thenPlayAndHold("animation.shelter");
    private static final RawAnimation SHELTER_OUT = RawAnimation.begin().thenPlay("animation.shelter_out");

    public NautilusPompiliusEntity(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        animator = new BvfNautilusPompiliusAnimator(this);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10,0.02F,0.1F,true);
        this.lookControl = new SmoothSwimmingLookControl(this,10);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    protected @NotNull PathNavigation createNavigation(@NotNull Level pLevel) {
        return new WaterBoundPathNavigation(this, pLevel);
    }

    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(NautilusPompiliusEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> FEEDING_TICK = SynchedEntityData.defineId(NautilusPompiliusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SHELTER_TICK = SynchedEntityData.defineId(NautilusPompiliusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COMMAND = SynchedEntityData.defineId(NautilusPompiliusEntity.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final GeneralAnimator<NautilusPompiliusEntity> animator;
    private static final Predicate<LivingEntity> SCARY_MOB;
    static final TargetingConditions targetingConditions;

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new GeneralBodyControl(this);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.MOVEMENT_SPEED,0.4)
                .add(NeoForgeMod.SWIM_SPEED,1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FROM_BUCKET, false);
        builder.define(FEEDING_TICK, 0);
        builder.define(SHELTER_TICK, 0);
        builder.define(COMMAND,0);
    }

    public boolean fromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    public void setFromBucket(boolean pFromBucket) {
        this.entityData.set(FROM_BUCKET, pFromBucket);
    }

    public int getFeedingTick(){
        return this.entityData.get(FEEDING_TICK);
    }

    public void setFeedingTick(int tick){
        this.entityData.set(FEEDING_TICK, tick);
    }

    public int getShelterTick(){
        return this.entityData.get(SHELTER_TICK);
    }

    public void setShelterTick(int tick){
        this.entityData.set(SHELTER_TICK, tick);
    }

    public void setCommand(int command) {
        this.entityData.set(COMMAND, command);
    }

    public int getCommand() {
        return this.entityData.get(COMMAND);
    }

    @Override
    public void saveToBucketTag(@NotNull ItemStack pStack) {
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA,pStack,this::addAdditionalSaveData);
    }
    @Override
    public void loadFromBucketTag(@NotNull CompoundTag pTag) {
        this.readAdditionalSaveData(pTag);
    }

    public void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("FromBucket", this.fromBucket());
        pCompound.putInt("Command", this.getCommand());
    }

    public void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.setFromBucket(pCompound.getBoolean("FromBucket"));
        this.setCommand(pCompound.getInt("Command"));
    }

    @Override
    public @NotNull ItemStack getBucketItemStack() {
        return new ItemStack(BvfItems.NAUTILUS_POMPILIUS_BUCKET);
    }

    @Override
    public @NotNull SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    @Override
    public void tick() {
        super.tick();
        if(level().isClientSide){
            animator.tick();
        }else {
            if(temptGoal != null && temptGoal.isRunning()){
                setFeedingTick(getFeedingTick() + 1);
            }else {
                setFeedingTick(Math.max(0, getFeedingTick() - 1));
            }

            if(getShelterTick() > 0){
                navigation.stop();
                setShelterTick(getShelterTick() - 1);
            }

            if(isTame() && tickCount % 100 == 0){
                List<Entity> entities = level().getEntities(this, this.getBoundingBox().inflate(8.0),
                        entity -> entity instanceof Player);
                entities.forEach(entity -> {
                    if (entity instanceof Player player) {
                       player.addEffect(new MobEffectInstance(BvfMobEffects.NAUTILUS_POMPILIUS_BLESSING,200,0,false,false,true));
                    }
                });
            }

            if(tickCount % 400 == 0){
                heal(1);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "main", 10, state -> {
            if (getShelterTick() > 0) {
                return state.setAndContinue(SHELTER);
            }
            if (state.isCurrentAnimation(SHELTER)
                    || (state.isCurrentAnimation(SHELTER_OUT) && !state.getController().hasAnimationFinished())) {
                return state.setAndContinue(SHELTER_OUT);
            }
            if (!isInWater()) {
                return state.setAndContinue(FLOP);
            }
            boolean moving = state.isMoving() || BvfUtils.isYMoving(this);
            if (getFeedingTick() > 0) {
                return state.setAndContinue(moving ? SWIMMING_FEEDING : IDLE_FEEDING);
            }
            return state.setAndContinue(moving ? SWIMMING : IDLE);
        }));
    }

    public TemptGoal temptGoal;

    @Override
    protected void registerGoals() {
        temptGoal = new TemptGoal(this, 1.25, Ingredient.of(Items.TROPICAL_FISH), false);
        this.goalSelector.addGoal(0, new PanicGoal(this, 0){
            @Override
            public void start() {
                super.start();
                setShelterTick(1200);
                NautilusPompiliusEntity.this.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,1200,5,false,false,true));
            }
        });
        this.goalSelector.addGoal(0, new ShelterGoal(this));
        this.goalSelector.addGoal(1, new BvfFollowOwnerGoal(this, 6.0F, 3.0F, false){
            @Override
            public boolean canUse() {
                return super.canUse() && getShelterTick() == 0 && getCommand() == 0;
            }
        });
        this.goalSelector.addGoal(3, temptGoal);
        this.goalSelector.addGoal(4, new RandomSwimmingGoal(this,1,40){
            @Override
            public boolean canUse() {
                return super.canUse() && getShelterTick() == 0;
            }
        });
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand pHand) {
        if (player.getMainHandItem().getItem() == Items.WATER_BUCKET && (!this.isTame() || this.isOwnedBy(player))) {
            return Bucketable.bucketMobPickup(player, pHand, this).orElse(InteractionResult.PASS);
        }

        if (!level().isClientSide() && isFood(player.getMainHandItem()) && getShelterTick() == 0) {
            if (this.random.nextInt(3) == 0 && !EventHooks.onAnimalTame(this, player)){
                this.tame(player);
                this.level().broadcastEntityEvent(this, (byte)7);
            }else{
                this.level().broadcastEntityEvent(this, (byte)6);
            }
        }

        if (pHand == InteractionHand.MAIN_HAND && this.isTame() && this.isOwnedBy(player) && !isFood(player.getMainHandItem()))
        {
            if (!level().isClientSide()) {
                this.setCommand(this.getCommand() + 1);
                if (this.getCommand() == 2) {
                    this.setCommand(0);
                }
            }
            String commandText = "follow";
            if (this.getCommand() == 1) {
                commandText = "hanging";
            }
            player.displayClientMessage(Component.translatable("bvc.command." + commandText), true);
        }
        return super.mobInteract(player, pHand);
    }

    @Override
    public boolean isFood(@NotNull ItemStack pStack) {
        return pStack.is(Items.TROPICAL_FISH);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public GeneralAnimator<NautilusPompiliusEntity> getAnimator() {
        return animator;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(@NotNull ServerLevel serverLevel, @NotNull AgeableMob ageableMob) {
        return null;
    }

    static {
        SCARY_MOB = (p_289442_) -> {
            if (p_289442_ instanceof Player player) {
                return !player.isCreative() && !player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.TROPICAL_FISH);
            } else {
                return !p_289442_.getType().is(EntityTypeTags.NOT_SCARY_FOR_PUFFERFISH);
            }
        };
        targetingConditions = TargetingConditions.forNonCombat().ignoreInvisibilityTesting().ignoreLineOfSight().selector(SCARY_MOB);
    }

    private class ShelterGoal extends Goal {
        private final NautilusPompiliusEntity fish;

        public ShelterGoal(NautilusPompiliusEntity pFish) {
            this.fish = pFish;
        }

        public boolean canUse() {
            List<LivingEntity> $$0 = this.fish.level().getEntitiesOfClass(LivingEntity.class, this.fish.getBoundingBox().inflate(2.0), (p_149015_) -> targetingConditions.test(this.fish, p_149015_));
            if($$0.size() == 1 && $$0.get(0) instanceof Player player){
               return !fish.isOwnedBy(player);
            }
            return !$$0.isEmpty();
        }

        public void start() {
           setShelterTick(1200);
           fish.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,1200,5,false,false,true));
        }
    }

    public boolean checkSpawnObstruction(LevelReader pLevel) {
        return pLevel.isUnobstructed(this);
    }
}
