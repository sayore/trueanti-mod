package com.trueanti.command;

import com.mojang.brigadier.CommandDispatcher;
import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class GalleryCommand {
    private GalleryCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("trueanti")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("gallery")
                        .executes(ctx -> {
                            CommandSourceStack src = ctx.getSource();
                            ServerLevel level = src.getLevel();
                            BlockPos base = BlockPos.containing(src.getPosition());
                            buildGallery(level, new BlockPos(base.getX(), -60, base.getZ() + 12));
                            src.sendSuccess(() -> Component.literal("TrueAnti 32-Shader Gallery & Infinity Room built!"), true);
                            return 1;
                        })));
    }

    public static void buildGallery(ServerLevel level, BlockPos origin) {
        BlockState frame = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState anti = TrueAntiPlatform.antiblock().defaultBlockState();

        // 1. 8x4 Gallery Wall of 2x2 shader panels (width: 8*3 + 1 = 25, height: 4*3 + 1 = 13)
        int wallW = 25;
        int wallH = 13;
        for (int x = 0; x < wallW; x++) {
            for (int y = 0; y < wallH; y++) {
                level.setBlockAndUpdate(origin.offset(x - wallW / 2, y, 0), frame);
            }
        }

        AntiShaderType[] all = AntiShaderType.values();
        for (int i = 0; i < all.length; i++) {
            int col = i % 8;
            int row = 3 - (i / 8); // top row = 0..7, bottom row = 24..31
            int px = (col * 3 + 1) - wallW / 2;
            int py = row * 3 + 1;
            AntiShaderType st = all[i];
            for (int dx = 0; dx < 2; dx++) {
                for (int dy = 0; dy < 2; dy++) {
                    BlockPos p = origin.offset(px + dx, py + dy, 0);
                    level.setBlockAndUpdate(p, anti);
                    if (level.getBlockEntity(p) instanceof AntiblockBlockEntity be) {
                        be.applySettings(st.defaultRgb(), st.id(), true);
                    }
                }
            }
        }

        // 2. Walk-in 11x7x11 False-Infinity Room to the right of the gallery wall
        BlockPos roomOrigin = origin.offset(18, 0, -5);
        int rw = 11;
        int rh = 7;
        int rd = 11;
        for (int x = 0; x < rw; x++) {
            for (int y = 0; y < rh; y++) {
                for (int z = 0; z < rd; z++) {
                    BlockPos p = roomOrigin.offset(x, y, z);
                    boolean isWall = x == 0 || x == rw - 1 || z == 0 || z == rd - 1 || y == 0 || y == rh - 1;
                    if (!isWall) {
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    // Doorway on the west side (x == 0, z == 5, y == 1..3)
                    if (x == 0 && z == 5 && y >= 1 && y <= 3) {
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    level.setBlockAndUpdate(p, anti);
                    if (level.getBlockEntity(p) instanceof AntiblockBlockEntity be) {
                        if (y == 0) {
                            be.applySettings(AntiShaderType.CYBER_GRID_INFINITY.defaultRgb(),
                                    AntiShaderType.CYBER_GRID_INFINITY.id(), true);
                        } else {
                            be.applySettings(AntiShaderType.AURORA_BOREALIS.defaultRgb(),
                                    AntiShaderType.AURORA_BOREALIS.id(), true);
                        }
                    }
                }
            }
        }
    }
}
