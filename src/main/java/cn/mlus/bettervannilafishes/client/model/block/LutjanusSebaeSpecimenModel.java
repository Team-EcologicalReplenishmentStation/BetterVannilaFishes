package cn.mlus.bettervannilafishes.client.model.block;

import cn.mlus.bettervannilafishes.BetterVannilaFishes;
import cn.mlus.bettervannilafishes.block.FishSpecimen;
import cn.mlus.bettervannilafishes.block.be.FishSpecimenBlockEntity;
import cn.mlus.bettervannilafishes.entity.lutjanus.LutjanusSebaeEntity;
import net.minecraft.resources.ResourceLocation;

public class LutjanusSebaeSpecimenModel extends SpecimenModel<FishSpecimenBlockEntity> {
    @Override
    public ResourceLocation getTextureResource(FishSpecimenBlockEntity entity) {
        String pose = switch (entity.getBlockState().getValue(FishSpecimen.HANGING)) {
            case 1 -> "_wall";
            case 2 -> "_hanging";
            default -> "";
        };
        return BetterVannilaFishes.prefix("textures/block/lutjanus_sebae_specimen"
                + LutjanusSebaeEntity.getTextureSuffix(entity.getVariant()) + pose + ".png");
    }
}
