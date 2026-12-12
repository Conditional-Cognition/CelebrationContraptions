package com.cogworks.celebrationcontraptions.registry;

import com.cogworks.celebrationcontraptions.CreateCelebrationContraptions;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

public class PackagePresentData {
    public static DataComponentType<ItemStack> STORED_ITEM;

    public static void register(RegisterEvent event) {
        event.register(Registries.DATA_COMPONENT_TYPE, helper -> {
            STORED_ITEM = DataComponentType.<ItemStack>builder()
                .persistent(ItemStack.OPTIONAL_CODEC)
                .networkSynchronized(ItemStack.OPTIONAL_STREAM_CODEC)
                .build();
            helper.register(
                ResourceLocation.fromNamespaceAndPath(CreateCelebrationContraptions.MODID, "stored_item"),
                STORED_ITEM
            );
        });
    }

    public static boolean isEmptyOrAir(@Nullable ItemStack stack) {
        return stack == null || stack.isEmpty() || stack.is(Items.AIR);
    }

    public static ItemStack sanitizePackageStack(ItemStack packageStack) {
        ItemStack stored = packageStack.getOrDefault(STORED_ITEM, ItemStack.EMPTY);
        if (isEmptyOrAir(stored)) {
            ItemStack open = new ItemStack(CreCelConItems.OPEN_PRESENT, packageStack.getCount());
            return open;
        }
        return packageStack;
    }

    public static ItemStack createSealedPresent(ItemStack itemToStore) {
        ItemStack sealed = new ItemStack(CreCelConItems.PACKAGE_PRESENT);
        sealed.set(STORED_ITEM, itemToStore.copy());
        return sealed;
    }

    public static void unpack(Level level, Player player, @Nullable ItemStack stored) {
        if (level.isClientSide || isEmptyOrAir(stored)) {
            return;
        }

        ItemStack toGive = stored.copy();
        if (!player.getInventory().add(toGive)) {
            player.drop(toGive, false);
        }
    }
}