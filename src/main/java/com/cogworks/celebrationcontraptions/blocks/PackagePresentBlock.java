package com.cogworks.celebrationcontraptions.blocks;

import com.cogworks.celebrationcontraptions.registry.CreCelConItems;
import com.cogworks.celebrationcontraptions.registry.PackagePresentData;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PackagePresentBlock extends BaseEntityBlock {
    public static final MapCodec<PackagePresentBlock> CODEC = simpleCodec(PackagePresentBlock::new);

    public PackagePresentBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PackagePresentBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        ItemStack stored = getStoredCopy(level, pos);

        if (player.isShiftKeyDown()) {
            level.removeBlock(pos, false);
            if (!PackagePresentData.isEmptyOrAir(stored)) {
                dispenseOrUnpack(level, pos, player, stored);
            }
        } else {
            ItemStack presentStack = toPresentItemStack(stored);
            level.removeBlock(pos, false);
            giveOrDrop(level, pos, player, presentStack);
        }

        return InteractionResult.CONSUME;
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        if (player.isShiftKeyDown() || PackagePresentData.isEmptyOrAir(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!(level.getBlockEntity(pos) instanceof PackagePresentBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (PackagePresentData.isEmptyOrAir(be.getStoredItem())) {
            if (!level.isClientSide) {
                ItemStack sealed = CreCelConItems.OPEN_PRESENT.pack(stack);
                ItemStack packedInner = sealed.getOrDefault(PackagePresentData.STORED_ITEM, ItemStack.EMPTY);
                be.setStoredItem(packedInner);
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);

                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        ItemStack stored = ItemStack.EMPTY;
        if (be instanceof PackagePresentBlockEntity presentBe) {
            stored = presentBe.getStoredItem().copy();
        }
        return List.of(toPresentItemStack(stored));
    }

    private ItemStack getStoredCopy(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof PackagePresentBlockEntity be) {
            return be.getStoredItem().copy();
        }
        return ItemStack.EMPTY;
    }

    private ItemStack toPresentItemStack(ItemStack stored) {
        if (PackagePresentData.isEmptyOrAir(stored)) {
            return new ItemStack(CreCelConItems.OPEN_PRESENT);
        }
        return PackagePresentData.createSealedPresent(stored);
    }

    private void giveOrDrop(Level level, BlockPos pos, Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(stack)) {
            dropAsItemEntity(level, pos, stack);
        }
    }

    private void dispenseOrUnpack(Level level, BlockPos pos, Player player, ItemStack innerStack) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DispenseItemBehavior behavior = DispenserBlock.DISPENSER_REGISTRY.get(innerStack.getItem());
        boolean useDefaultBehavior = innerStack.is(Items.TNT) || innerStack.getItem() instanceof SpawnEggItem;
        if (behavior != null
            && behavior != DispenseItemBehavior.NOOP
            && (useDefaultBehavior || !(behavior instanceof DefaultDispenseItemBehavior))) {
            Direction facing = Direction.getNearest(
                player.getLookAngle().x,
                player.getLookAngle().y,
                player.getLookAngle().z
            );
            BlockState pseudoDispenserState = Blocks.DISPENSER.defaultBlockState()
                .setValue(DispenserBlock.FACING, facing);
            BlockPos dispenserPos = useDefaultBehavior ? pos.relative(facing.getOpposite()) : pos;
            BlockSource source = new BlockSource(serverLevel, dispenserPos, pseudoDispenserState, null);

            ItemStack singleInner = innerStack.copy();
            singleInner.setCount(1);
            behavior.dispense(source, singleInner);
            return;
        }

        PackagePresentData.unpack(serverLevel, player, innerStack);
    }

    private void dropAsItemEntity(Level level, BlockPos pos, ItemStack stack) {
        if (!(level instanceof ServerLevel serverLevel) || stack.isEmpty()) {
            return;
        }

        ItemEntity itemEntity = new ItemEntity(
            serverLevel,
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            stack.copy()
        );
        itemEntity.setPickUpDelay(10);
        serverLevel.addFreshEntity(itemEntity);
    }
}