package com.trueanti.block;

import com.trueanti.item.ChromaWandItem;
import com.trueanti.platform.TrueAntiClientHooks;
import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class AntiblockBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    private static final TagKey<Item> C_WRENCH =
            TagKey.create(Registries.ITEM, new ResourceLocation("c", "tools/wrench"));
    private static final TagKey<Item> FORGE_WRENCH =
            TagKey.create(Registries.ITEM, new ResourceLocation("forge", "tools/wrench"));

    public AntiblockBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(1.5f, 6.0f)
                .sound(SoundType.GLASS)
                .noOcclusion()
                .lightLevel(state -> state.getValue(LIT) ? 15 : 0));
        registerDefaultState(stateDefinition.any().setValue(LIT, true));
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
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
            TrueAntiPlatform.WandSettings saved = TrueAntiPlatform.WandSettings.fromStack(stack);
            if (saved != null) {
                be.applySettings(saved.colorRgb(), saved.shaderId(), saved.lit());
            }
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
            TrueAntiPlatform.WandSettings.writeToStack(stack,
                    new TrueAntiPlatform.WandSettings(be.getColorRgb(), be.getShaderId(), be.isLit()));
        }
        return stack;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level.getBlockEntity(pos) instanceof AntiblockBlockEntity be)) {
            return InteractionResult.PASS;
        }

        if (stack.getItem() instanceof ChromaWandItem) {
            if (player.isShiftKeyDown()) {
                if (!level.isClientSide) {
                    TrueAntiPlatform.WandSettings.writeToStack(stack,
                            new TrueAntiPlatform.WandSettings(be.getColorRgb(), be.getShaderId(), be.isLit()));
                    player.displayClientMessage(Component.literal(
                            String.format("Copied: %s | #%06X | Light: %s",
                                    be.getShaderType().displayName(), be.getColorRgb(), be.isLit() ? "ON" : "OFF")), true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            } else {
                TrueAntiPlatform.WandSettings saved = TrueAntiPlatform.WandSettings.fromStack(stack);
                if (saved != null) {
                    if (!level.isClientSide) {
                        be.applySettings(saved.colorRgb(), saved.shaderId(), saved.lit());
                    }
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
                if (level.isClientSide) {
                    TrueAntiClientHooks.openScreen(pos);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        if (stack.is(C_WRENCH) || stack.is(FORGE_WRENCH)) {
            if (!level.isClientSide) {
                if (player.isShiftKeyDown()) {
                    be.applySettings(be.getColorRgb(), be.getShaderId(), !be.isLit());
                } else {
                    int next = (be.getShaderId() + 1) % AntiShaderType.values().length;
                    be.applySettings(be.getColorRgb(), next, be.isLit());
                    player.displayClientMessage(Component.literal(
                            "Shader: " + AntiShaderType.byId(next).displayName()), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        DyeColor dye = TrueAntiPlatform.getDyeColor(stack);
        if (dye != null) {
            if (!level.isClientSide) {
                be.applySettings(TrueAntiPlatform.dyeColorToRgb(dye), be.getShaderId(), be.isLit());
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (stack.isEmpty() || !player.isShiftKeyDown()) {
            if (level.isClientSide) {
                TrueAntiClientHooks.openScreen(pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }
}
