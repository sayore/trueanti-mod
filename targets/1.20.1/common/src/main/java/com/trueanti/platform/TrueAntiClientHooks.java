package com.trueanti.platform;

import net.minecraft.core.BlockPos;

import java.util.function.Consumer;

public final class TrueAntiClientHooks {
    private static Consumer<BlockPos> openScreenHandler = pos -> {};

    private TrueAntiClientHooks() {}

    public static void setOpenScreenHandler(Consumer<BlockPos> handler) {
        openScreenHandler = handler != null ? handler : pos -> {};
    }

    public static void openScreen(BlockPos pos) {
        openScreenHandler.accept(pos);
    }
}
