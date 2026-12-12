package com.cogworks.celebrationcontraptions.registry;

import com.cogworks.celebrationcontraptions.CreateCelebrationContraptions;
import com.cogworks.celebrationcontraptions.items.OpenPresentItem;
import com.cogworks.celebrationcontraptions.items.PackagePresentItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.RegisterEvent;

public class CreCelConItems {
    public static PackagePresentItem PACKAGE_PRESENT;
    public static OpenPresentItem OPEN_PRESENT;

    public static void register(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> {
            PACKAGE_PRESENT = new PackagePresentItem(
                CreCelConBlocks.PACKAGE_PRESENT,
                new Item.Properties().stacksTo(1)
            );
            OPEN_PRESENT = new OpenPresentItem(
                new Item.Properties().stacksTo(16)
            );

            helper.register(
                ResourceLocation.fromNamespaceAndPath(CreateCelebrationContraptions.MODID, "package_present"),
                PACKAGE_PRESENT
            );
            helper.register(
                ResourceLocation.fromNamespaceAndPath(CreateCelebrationContraptions.MODID, "open_present"),
                OPEN_PRESENT
            );
        });
    }
}