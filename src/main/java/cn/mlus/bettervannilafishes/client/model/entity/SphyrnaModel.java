package cn.mlus.bettervannilafishes.client.model.entity;

import cn.mlus.bettervannilafishes.entity.sphyrna.SphyrnaEntity;
import net.minecraft.resources.ResourceLocation;

public class SphyrnaModel extends BvfModel<SphyrnaEntity> {
    @Override
    public ResourceLocation getTextureResource(SphyrnaEntity entity) {
        ResourceLocation texture = super.getTextureResource(entity);
        return entity.getVariant() == SphyrnaEntity.Variant.DARK
                ? texture.withPath(path -> path.replace(".png", "_dark.png")) : texture;
    }
}
