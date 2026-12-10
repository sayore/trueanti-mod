package com.trueanti.network;

import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.platform.TrueAntiPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record UpdateAntiblockPayload(BlockPos pos, int colorRgb, int shaderId, boolean lit) {
    public static final ResourceLocation ID = new ResourceLocation(TrueAntiPlatform.MOD_ID, "update_antiblock");

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeInt(colorRgb);
        buf.writeVarInt(shaderId);
        buf.writeBoolean(lit);
    }

    public static UpdateAntiblockPayload decode(FriendlyByteBuf buf) {
        return new UpdateAntiblockPayload(buf.readBlockPos(), buf.readInt(), buf.readVarInt(), buf.readBoolean());
    }

    public static void handleOnServer(UpdateAntiblockPayload payload, ServerPlayer player) {
        if (player == null) return;
        if (player.blockPosition().distSqr(payload.pos()) > 144.0) return;
        if (player.level().getBlockEntity(payload.pos()) instanceof AntiblockBlockEntity be) {
            be.applySettings(payload.colorRgb(), payload.shaderId(), payload.lit());
        }
    }
}
