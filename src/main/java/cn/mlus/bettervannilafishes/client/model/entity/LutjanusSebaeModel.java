package cn.mlus.bettervannilafishes.client.model.entity;

import cn.mlus.bettervannilafishes.BetterVannilaFishes;
import cn.mlus.bettervannilafishes.entity.cichlid.BvfCichlidEntity;
import cn.mlus.bettervannilafishes.entity.lutjanus.LutjanusSebaeEntity;
import net.minecraft.resources.ResourceLocation;

public class LutjanusSebaeModel extends BvfModel<BvfCichlidEntity> {
    @Override
    public ResourceLocation getTextureResource(BvfCichlidEntity entity) {
        LutjanusSebaeEntity snapper = (LutjanusSebaeEntity) entity;
        return BetterVannilaFishes.prefix("textures/entity/lutjanus_sebae"
                + LutjanusSebaeEntity.getTextureSuffix(snapper.getVariant()) + ".png");
    }
}
