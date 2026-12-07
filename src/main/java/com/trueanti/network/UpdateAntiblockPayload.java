package com.trueanti.network;

import com.trueanti.TrueAntiMod;
import com.trueanti.block.AntiblockBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateAntiblockPayload(BlockPos pos, int colorRgb, int shaderId, boolean lit)
        implements CustomPacketPayload {

    public static final Type<UpdateAntiblockPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrueAntiMod.MOD_ID, "update_antiblock"));

    public static final StreamCodec<ByteBuf, UpdateAntiblockPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UpdateAntiblockPayload::pos,
            ByteBufCodecs.INT, UpdateAntiblockPayload::colorRgb,
            ByteBufCodecs.INT, UpdateAntiblockPayload::shaderId,
            ByteBufCodecs.BOOL, UpdateAntiblockPayload::lit,
            UpdateAntiblockPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(UpdateAntiblockPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (player.blockPosition().distSqr(payload.pos()) > 144.0) return;
            if (player.level().getBlockEntity(payload.pos()) instanceof AntiblockBlockEntity be) {
                be.applySettings(payload.colorRgb(), payload.shaderId(), payload.lit());
            }
        });
    }
}
