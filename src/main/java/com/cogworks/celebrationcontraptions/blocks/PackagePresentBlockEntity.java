package com.cogworks.celebrationcontraptions.blocks;

import com.cogworks.celebrationcontraptions.registry.CreCelConBlocks;
import com.cogworks.celebrationcontraptions.registry.PackagePresentData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PackagePresentBlockEntity extends BlockEntity {
    private ItemStack storedItem = ItemStack.EMPTY;

    public PackagePresentBlockEntity(BlockPos pos, BlockState state) {
        super(CreCelConBlocks.PACKAGE_PRESENT_BE, pos, state);
    }

    public ItemStack getStoredItem() {
        return storedItem;
    }

    public void setStoredItem(ItemStack stack) {
        this.storedItem = stack.copy();
        setChanged();
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.storedItem = input.getOrDefault(PackagePresentData.STORED_ITEM, ItemStack.EMPTY).copy();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (!this.storedItem.isEmpty()) {
            builder.set(PackagePresentData.STORED_ITEM, this.storedItem.copy());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.storedItem.isEmpty()) {
            tag.put("StoredItem", this.storedItem.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.storedItem = tag.contains("StoredItem")
            ? ItemStack.parseOptional(registries, tag.getCompound("StoredItem"))
            : ItemStack.EMPTY;
    }
}