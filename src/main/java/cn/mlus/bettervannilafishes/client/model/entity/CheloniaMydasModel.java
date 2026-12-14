package cn.mlus.bettervannilafishes.client.model.entity;

import cn.mlus.bettervannilafishes.BetterVannilaFishes;
import cn.mlus.bettervannilafishes.entity.dermochelyscoriacea.DermochelysCoriacea;
import net.minecraft.resources.ResourceLocation;

public class CheloniaMydasModel extends DermochelysCoriaceaModel {
    @Override
    protected String getResourceName() {
        return "chelonia_mydas";
    }

    @Override
    public ResourceLocation getTextureResource(DermochelysCoriacea entity) {
        String suffix = entity.isBaby() ? "_baby" : switch (entity.getVariant()) {
            case 1 -> "_olive";
            case 2 -> "_black";
            default -> "";
        };
        return BetterVannilaFishes.prefix("textures/entity/chelonia_mydas" + suffix + ".png");
    }
}
