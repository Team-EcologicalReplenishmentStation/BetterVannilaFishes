package cn.mlus.bettervannilafishes.client.model.block;

import cn.mlus.bettervannilafishes.BetterVannilaFishes;
import cn.mlus.bettervannilafishes.block.FishSpecimen;
import cn.mlus.bettervannilafishes.block.be.FishSpecimenBlockEntity;
import net.minecraft.resources.ResourceLocation;

public class IsurusOxyrinchusSpecimenModel extends SpecimenModel<FishSpecimenBlockEntity> {
    @Override
    public ResourceLocation getModelResource(FishSpecimenBlockEntity entity) {
        int hanging = entity.getBlockState().getValue(FishSpecimen.HANGING);
        if (hanging == 2 && entity.getBlockState().getValue(FishSpecimen.FACING).get2DDataValue() % 2 == 0)
            return BetterVannilaFishes.prefix("geo/block/isurus_oxyrinchus_specimen_hanging_ew.geo.json");
        return super.getModelResource(entity);
    }
}
