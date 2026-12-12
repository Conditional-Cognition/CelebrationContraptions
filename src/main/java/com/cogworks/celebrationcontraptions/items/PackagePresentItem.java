package com.cogworks.celebrationcontraptions.items;

import com.cogworks.celebrationcontraptions.registry.CreCelConItems;
import com.cogworks.celebrationcontraptions.registry.PackagePresentData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;

public class PackagePresentItem extends BlockItem {
    public PackagePresentItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            openInHand(context.getLevel(), player, context.getHand(), context.getItemInHand());
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            openInHand(level, player, hand, stack);
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    private void openInHand(Level level, Player player, InteractionHand hand, ItemStack stack) {
        if (level.isClientSide) {
            return;
        }
        ItemStack stored = stack.getOrDefault(PackagePresentData.STORED_ITEM, ItemStack.EMPTY).copy();
        if (PackagePresentData.isEmptyOrAir(stored)) {
            player.setItemInHand(hand, new ItemStack(CreCelConItems.OPEN_PRESENT, stack.getCount()));
        } else if (player.getAbilities().instabuild) {
            PackagePresentData.unpack(level, player, stored);
        } else {
            player.setItemInHand(hand, stored);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide && entity instanceof Player player) {
            ItemStack stored = stack.getOrDefault(PackagePresentData.STORED_ITEM, ItemStack.EMPTY);
            if (PackagePresentData.isEmptyOrAir(stored)) {
                ItemStack openStack = new ItemStack(CreCelConItems.OPEN_PRESENT, stack.getCount());
                player.getInventory().setItem(slotId, openStack);
            }
        }
    }
}