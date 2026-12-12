package com.cogworks.celebrationcontraptions;

import org.slf4j.Logger;

import com.cogworks.celebrationcontraptions.registry.CreCelConBlocks;
import com.cogworks.celebrationcontraptions.registry.CreCelConItems;
import com.cogworks.celebrationcontraptions.registry.PackagePresentData;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(CreateCelebrationContraptions.MODID)
public class CreateCelebrationContraptions {
    public static final String MODID = "celebrationcontraptions";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateCelebrationContraptions(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(PackagePresentData::register);
        modEventBus.addListener(CreCelConBlocks::register);
        modEventBus.addListener(CreCelConItems::register);
    }
}