package cn.mlus.bettervannilafishes.event;

import cn.mlus.bettervannilafishes.BetterVannilaFishes;
import cn.mlus.bettervannilafishes.block.FishSpecimen;
import cn.mlus.bettervannilafishes.init.BvfItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BetterVannilaFishes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SpecimenCraftHandler {
    @SubscribeEvent
    public static void onCrafting(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player == null) return;

        Container inv = event.getInventory();
        ItemStack result = event.getCrafting();

        if (result.getItem() instanceof BlockItem item && item.getBlock() instanceof FishSpecimen) {
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack stack = inv.getItem(i);
                if(!stack.is(ItemTags.FISHES) && !stack.is(BvfItems.CHELONIA_MYDAS.get()))
                    continue;
                if (stack.hasTag() && stack.getTag().contains("Scale")) {
                    result.getOrCreateTag().put("Scale", stack.getTag().get("Scale"));
                }
                if (stack.hasTag() && stack.getTag().contains("Variant")) {
                    result.getOrCreateTag().put("Variant", stack.getTag().get("Variant"));
                }
                if (stack.hasTag() && (stack.getTag().contains("Scale") || stack.getTag().contains("Variant"))) {
                    break;
                }
            }
        }
    }
}
