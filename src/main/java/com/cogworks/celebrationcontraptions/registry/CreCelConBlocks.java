package com.cogworks.celebrationcontraptions.registry;

import com.cogworks.celebrationcontraptions.CreateCelebrationContraptions;
import com.cogworks.celebrationcontraptions.blocks.PackagePresentBlock;
import com.cogworks.celebrationcontraptions.blocks.PackagePresentBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.RegisterEvent;

public class CreCelConBlocks {
    public static Block PACKAGE_PRESENT;
    public static BlockEntityType<PackagePresentBlockEntity> PACKAGE_PRESENT_BE;

    public static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> {
            PACKAGE_PRESENT = new PackagePresentBlock(
                BlockBehaviour.Properties.of()
                    .strength(0.8f)
                    .sound(SoundType.WOOD)
            );
            helper.register(
                ResourceLocation.fromNamespaceAndPath(CreateCelebrationContraptions.MODID, "package_present"),
                PACKAGE_PRESENT
            );
        });

        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
            PACKAGE_PRESENT_BE = BlockEntityType.Builder
                .of(PackagePresentBlockEntity::new, PACKAGE_PRESENT)
                .build(null);
            helper.register(
                ResourceLocation.fromNamespaceAndPath(CreateCelebrationContraptions.MODID, "package_present"),
                PACKAGE_PRESENT_BE
            );
        });
    }
}