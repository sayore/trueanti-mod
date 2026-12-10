package com.trueanti.block;

import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class AntiblockBlockEntity extends BlockEntity {
    private int colorRgb = 0xFFFFFF;
    private int shaderId = 0;
    private boolean lit = true;

    public AntiblockBlockEntity(BlockPos pos, BlockState state) {
        super(TrueAntiPlatform.antiblockBe(), pos, state);
    }

    public int getColorRgb() {
        return colorRgb;
    }

    public int getShaderId() {
        return shaderId;
    }

    public boolean isLit() {
        return lit;
    }

    public void applySettings(int colorRgb, int shaderId, boolean lit) {
        this.colorRgb = colorRgb & 0xFFFFFF;
        this.shaderId = Math.max(0, Math.min(AntiShaderType.values().length - 1, shaderId));
        this.lit = lit;
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            BlockState newState = state.hasProperty(AntiblockBlock.LIT) && state.getValue(AntiblockBlock.LIT) != lit
                    ? state.setValue(AntiblockBlock.LIT, lit)
                    : state;
            if (newState != state) {
                level.setBlock(worldPosition, newState, Block.UPDATE_ALL);
            }
            level.sendBlockUpdated(worldPosition, state, newState, Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ColorRgb", colorRgb);
        tag.putInt("ShaderId", shaderId);
        tag.putBoolean("Lit", lit);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("ColorRgb")) colorRgb = tag.getInt("ColorRgb") & 0xFFFFFF;
        if (tag.contains("ShaderId")) shaderId = tag.getInt("ShaderId");
        if (tag.contains("Lit")) lit = tag.getBoolean("Lit");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
