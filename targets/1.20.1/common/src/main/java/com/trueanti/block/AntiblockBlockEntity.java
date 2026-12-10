package com.trueanti.block;

import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.core.BlockPos;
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

    public int getColorRgb() { return colorRgb; }
    public int getShaderId() { return shaderId; }
    public boolean isLit() { return lit; }

    public AntiShaderType getShaderType() {
        return AntiShaderType.byId(shaderId);
    }

    public void applySettings(int colorRgb, int shaderId, boolean lit) {
        this.colorRgb = colorRgb & 0xFFFFFF;
        this.shaderId = Math.max(0, Math.min(31, shaderId));
        this.lit = lit;
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState cur = getBlockState();
            if (cur.hasProperty(AntiblockBlock.LIT) && cur.getValue(AntiblockBlock.LIT) != lit) {
                level.setBlock(worldPosition, cur.setValue(AntiblockBlock.LIT, lit), Block.UPDATE_ALL);
            } else {
                level.sendBlockUpdated(worldPosition, cur, cur, Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("ColorRgb", colorRgb);
        tag.putInt("ShaderId", shaderId);
        tag.putBoolean("Lit", lit);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("ColorRgb")) colorRgb = tag.getInt("ColorRgb") & 0xFFFFFF;
        if (tag.contains("ShaderId")) shaderId = Math.max(0, Math.min(31, tag.getInt("ShaderId")));
        if (tag.contains("Lit")) lit = tag.getBoolean("Lit");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
