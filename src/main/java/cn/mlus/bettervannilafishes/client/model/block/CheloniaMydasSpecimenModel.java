package cn.mlus.bettervannilafishes.client.model.block;

import cn.mlus.bettervannilafishes.BetterVannilaFishes;
import cn.mlus.bettervannilafishes.block.FishSpecimen;
import cn.mlus.bettervannilafishes.block.be.FishSpecimenBlockEntity;
import net.minecraft.resources.ResourceLocation;

public class CheloniaMydasSpecimenModel extends SpecimenModel<FishSpecimenBlockEntity> {
    @Override
    public ResourceLocation getTextureResource(FishSpecimenBlockEntity entity) {
        String suffix = switch (entity.getVariant()) {
            case 1 -> "_olive";
            case 2 -> "_black";
            default -> "";
        };
        if (entity.getBlockState().getValue(FishSpecimen.HANGING) == 1) suffix += "_wall";
        return BetterVannilaFishes.prefix("textures/block/chelonia_mydas_specimen" + suffix + ".png");
    }

    @Override
    public ResourceLocation getModelResource(FishSpecimenBlockEntity entity) {
        String suffix = entity.getBlockState().getValue(FishSpecimen.HANGING) == 1 ? "_wall" : "";
        return BetterVannilaFishes.prefix("geo/block/chelonia_mydas_specimen" + suffix + ".geo.json");
    }
}
