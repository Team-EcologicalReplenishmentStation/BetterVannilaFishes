package cn.mlus.bettervannilafishes.entity.lutjanus;

import cn.mlus.bettervannilafishes.entity.BvfAbstractFish;
import cn.mlus.bettervannilafishes.entity.cichlid.BvfCichlidEntity;
import cn.mlus.bettervannilafishes.init.BvfItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LutjanusSebaeEntity extends BvfCichlidEntity {
    private static final String[] TEXTURE_SUFFIXES = {"", "_red", "_yellow", "_brown"};

    public LutjanusSebaeEntity(EntityType<? extends AbstractFish> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return BvfCichlidEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, BvfAbstractFish.createAttributes().build().getValue(Attributes.MAX_HEALTH));
    }

    @Override
    public void aiStep() {
        if (!this.isInWater()) {
            this.setOnGround(false);
            this.hasImpulse = false;
        }
        super.aiStep();
    }

    @Override
    public float getSpeed() {
        if (!isInWater()) {
            return super.getSpeed();
        }
        return super.getSpeed() * (isSprinting() ? 1.15F : 1.1F);
    }

    @Override
    public float getMinScale() {
        return 1.0f;
    }

    @Override
    public float getMaxScale() {
        return 1.2f;
    }

    @Override
    public int getMaxSchoolSize() {
        return 3;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return getMaxSchoolSize();
    }

    @Override
    public void pathToLeader() {
        if (!isSprinting()) {
            super.pathToLeader();
        }
    }

    @Override
    public @NotNull ItemStack getBucketItemStack() {
        return new ItemStack(BvfItems.LUTJANUS_SEBAE_BUCKET.get());
    }

    public int getVariant() {
        return entityData.get(DATA_VARIANT);
    }

    public static String getTextureSuffix(int variant) {
        return TEXTURE_SUFFIXES[Mth.clamp(variant, 0, TEXTURE_SUFFIXES.length - 1)];
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty,
                                                  @NotNull MobSpawnType reason, @Nullable SpawnGroupData spawnData) {
        if (reason != MobSpawnType.BUCKET) {
            entityData.set(DATA_VARIANT, random.nextInt(TEXTURE_SUFFIXES.length));
        }
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", getVariant());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DATA_VARIANT, Mth.clamp(tag.getInt("Variant"), 0, TEXTURE_SUFFIXES.length - 1));
    }

    @Override
    public @Nullable ItemEntity spawnAtLocation(@NotNull ItemStack stack) {
        if (stack.is(BvfItems.LUTJANUS_SEBAE.get())) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("Variant", getVariant()));
        }
        return super.spawnAtLocation(stack);
    }
}
