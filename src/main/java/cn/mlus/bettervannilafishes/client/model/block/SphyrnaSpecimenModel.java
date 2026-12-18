package cn.mlus.bettervannilafishes.client.model.block;

import cn.mlus.bettervannilafishes.block.FishSpecimen;
import cn.mlus.bettervannilafishes.block.be.FishSpecimenBlockEntity;
import net.minecraft.resources.ResourceLocation;

public class SphyrnaSpecimenModel extends SpecimenModel<FishSpecimenBlockEntity> {
    @Override
    public ResourceLocation getModelResource(FishSpecimenBlockEntity entity) {
        int hanging = entity.getBlockState().getValue(FishSpecimen.HANGING);
        if (hanging == 2 && entity.getBlockState().getValue(FishSpecimen.FACING).get2DDataValue() % 2 == 0)
            return super.getModelResource(entity).withPath(path -> path.replace(".geo.json", "_ew.geo.json"));
        return super.getModelResource(entity);
    }

    @Override
    public ResourceLocation getTextureResource(FishSpecimenBlockEntity entity) {
        ResourceLocation texture = super.getTextureResource(entity);
        return entity.getVariant() == 1
                ? texture.withPath(path -> path.replace(".png", "_dark.png")) : texture;
    }
}
