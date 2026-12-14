package cn.mlus.bettervannilafishes.entity.latimeria;

import cn.mlus.bettervannilafishes.init.BvfItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class LatimeriaMenadoensis extends LatimeriaEntity {
    public LatimeriaMenadoensis(EntityType<? extends WaterAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected Item getBucketItem() {
        return BvfItems.LATIMERIA_MENADOENSIS_BUCKET.get();
    }

    @Override
    public float getMinScale() {
        return 0.95F;
    }

    @Override
    public float getMaxScale() {
        return 1.05F;
    }
}
