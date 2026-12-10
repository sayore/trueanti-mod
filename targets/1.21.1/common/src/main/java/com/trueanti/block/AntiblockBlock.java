package com.trueanti.block;

import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.platform.TrueAntiClientHooks;
import com.trueanti.item.ChromaWandItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

public class AntiblockBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final TagKey<Item> C_WRENCHES =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/wrench"));

    public AntiblockBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(1.5f, 6.0f)
                .sound(SoundType.GLASS)
                .lightLevel(state -> state.getValue(LIT) ? 15 : 0)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AntiblockBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
            TrueAntiPlatform.WandSettings saved = stack.get(TrueAntiPlatform.wandSettingsType());
            if (saved != null) {
                be.applySettings(saved.colorRgb(), saved.shaderId(), saved.lit());
            }
        }
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
            stack.set(TrueAntiPlatform.wandSettingsType(),
                    new TrueAntiPlatform.WandSettings(be.getColorRgb(), be.getShaderId(), be.isLit()));
        }
        return stack;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof ChromaWandItem) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
                if (player.isShiftKeyDown()) {
                    stack.set(TrueAntiPlatform.wandSettingsType(),
                            new TrueAntiPlatform.WandSettings(be.getColorRgb(), be.getShaderId(), be.isLit()));
                    player.displayClientMessage(Component.translatable("message.trueanti.wand_copied"), true);
                    return ItemInteractionResult.SUCCESS;
                }
                TrueAntiPlatform.WandSettings saved = stack.get(TrueAntiPlatform.wandSettingsType());
                if (saved != null) {
                    be.applySettings(saved.colorRgb(), saved.shaderId(), saved.lit());
                    player.displayClientMessage(Component.translatable("message.trueanti.wand_applied"), true);
                    return ItemInteractionResult.SUCCESS;
                }
            }
            if (level.isClientSide && !player.isShiftKeyDown()
                    && stack.get(TrueAntiPlatform.wandSettingsType()) == null) {
                openScreenClient(pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (stack.is(C_WRENCHES)) {
            if (player.isShiftKeyDown()) {
                if (!level.isClientSide && level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
                    boolean nextLit = !be.isLit();
                    be.applySettings(be.getColorRgb(), be.getShaderId(), nextLit);
                    player.displayClientMessage(Component.translatable(
                            nextLit ? "message.trueanti.light_on" : "message.trueanti.light_off"), true);
                }
            } else if (level.isClientSide) {
                openScreenClient(pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        DyeColor dye = TrueAntiPlatform.getDyeColor(stack);
        if (dye != null) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
                int rgb = dye.getTextureDiffuseColor() & 0xFFFFFF;
                be.applySettings(rgb, be.getShaderId(), be.isLit());
                player.displayClientMessage(Component.translatable("message.trueanti.dyed",
                        String.format("#%06X", rgb)), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                             Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
                be.applySettings(be.getColorRgb(), be.getShaderId(), !be.isLit());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) {
            openScreenClient(pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void openScreenClient(BlockPos pos) {
        TrueAntiClientHooks.openScreen(pos);
    }
}
