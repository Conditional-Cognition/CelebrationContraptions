package com.cogworks.celebrationcontraptions.items;

import com.cogworks.celebrationcontraptions.registry.PackagePresentData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class OpenPresentItem extends Item {
    public OpenPresentItem(Properties properties) {
        super(properties);
    }

    public ItemStack pack(ItemStack itemToPack) {
        return PackagePresentData.createSealedPresent(itemToPack.copyWithCount(1));
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack openStack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }

        ItemStack target = slot.getItem();
        if (PackagePresentData.isEmptyOrAir(target) || target.getItem() instanceof OpenPresentItem) {
            return false;
        }

        ItemStack taken = slot.safeTake(1, 1, player);
        if (taken.isEmpty()) {
            return false;
        }

        ItemStack sealed = pack(taken);
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);

        if (openStack.getCount() == 1) {
            player.containerMenu.setCarried(sealed);
        } else {
            openStack.shrink(1);
            if (!player.getInventory().add(sealed)) {
                player.drop(sealed, false);
            }
        }

        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(
        ItemStack openStack,
        ItemStack carriedStack,
        Slot slot,
        ClickAction action,
        Player player,
        SlotAccess carriedAccess
    ) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }

        if (PackagePresentData.isEmptyOrAir(carriedStack) || carriedStack.getItem() instanceof OpenPresentItem) {
            return false;
        }

        ItemStack oneItem = carriedStack.split(1);
        carriedAccess.set(carriedStack);

        ItemStack sealed = pack(oneItem);
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);

        if (openStack.getCount() == 1) {
            slot.set(sealed);
        } else {
            openStack.shrink(1);
            if (!player.getInventory().add(sealed)) {
                player.drop(sealed, false);
            }
        }

        return true;
    }
}