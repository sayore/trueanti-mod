package com.trueanti.neoforge;

import com.trueanti.client.AntiblockScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.io.File;

public class VisualTestRunner {
    private enum Stage {
        INIT,
        CREATING_WORLD,
        WAIT_WORLD,
        RUN_GALLERY,
        SHOT_1_GALLERY,
        SHOT_2_ROOM,
        SHOT_3_UI,
        DONE
    }

    private Stage stage = Stage.INIT;
    private int waitTicks = 0;

    @SubscribeEvent
    public void onScreenInit(ScreenEvent.Init.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getScreen() instanceof AccessibilityOnboardingScreen) {
            mc.options.onboardAccessibility = false;
            mc.options.save();
            mc.setScreen(new TitleScreen());
        } else if (stage == Stage.INIT && event.getScreen() instanceof TitleScreen) {
            mc.options.pauseOnLostFocus = false;
            mc.options.tutorialStep = TutorialSteps.NONE;
            mc.getTutorial().stop();
            mc.options.save();
            stage = Stage.CREATING_WORLD;
            waitTicks = 10;
        }
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        switch (stage) {
            case CREATING_WORLD -> {
                stage = Stage.WAIT_WORLD;
                String worldName = "trueanti_visual_test_" + System.currentTimeMillis();
                mc.createWorldOpenFlows().createFreshLevel(
                        worldName,
                        new net.minecraft.world.level.LevelSettings(
                                worldName,
                                net.minecraft.world.level.GameType.CREATIVE,
                                false,
                                net.minecraft.world.Difficulty.PEACEFUL,
                                true,
                                new net.minecraft.world.level.GameRules(),
                                net.minecraft.world.level.WorldDataConfiguration.DEFAULT
                        ),
                        new net.minecraft.world.level.levelgen.WorldOptions(12345L, false, false),
                        registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
                                .getHolderOrThrow(WorldPresets.FLAT)
                                .value()
                                .createWorldDimensions(),
                        mc.screen
                );
            }
            case WAIT_WORLD -> {
                if (mc.player != null && mc.level != null && mc.screen == null) {
                    stage = Stage.RUN_GALLERY;
                    waitTicks = 20;
                }
            }
            case RUN_GALLERY -> {
                if (mc.player != null) {
                    mc.player.connection.sendCommand("tp @s 0 -55 0");
                    mc.player.connection.sendCommand("trueanti gallery");
                    mc.player.connection.sendCommand("time set noon");
                    mc.options.hideGui = true;
                    stage = Stage.SHOT_1_GALLERY;
                    waitTicks = 30;
                }
            }
            case SHOT_1_GALLERY -> {
                if (mc.player != null) {
                    mc.player.setPos(0.5, -53.0, -9.0);
                    mc.player.setYRot(0.0f);
                    mc.player.setXRot(2.0f);
                    takeShot(mc, "trueanti_01_gallery_32.png");
                    // Move inside the walk-in False-Infinity Room (roomOrigin = (18, -60, 7))
                    mc.player.setPos(23.5, -58.0, 12.5);
                    mc.player.setYRot(-45.0f);
                    mc.player.setXRot(-10.0f);
                    stage = Stage.SHOT_2_ROOM;
                    waitTicks = 20;
                }
            }
            case SHOT_2_ROOM -> {
                takeShot(mc, "trueanti_02_infinity_room.png");
                if (mc.player != null) {
                    mc.player.setPos(0.5, -53.0, -9.0);
                    mc.player.setYRot(0.0f);
                    mc.player.setXRot(2.0f);
                    mc.options.hideGui = false;
                    // Open AntiblockScreen on one of the gallery antiblocks
                    AntiblockScreen.openFor(new BlockPos(-1, -58, 12));
                    stage = Stage.SHOT_3_UI;
                    waitTicks = 15;
                }
            }
            case SHOT_3_UI -> {
                takeShot(mc, "trueanti_03_chroma_ui.png");
                stage = Stage.DONE;
                mc.stop();
            }
            default -> {}
        }
    }

    private static void takeShot(Minecraft mc, String fileName) {
        File dir = new File(mc.gameDirectory, "screenshots");
        if (!dir.exists()) dir.mkdirs();
        Screenshot.grab(mc.gameDirectory, fileName, mc.getMainRenderTarget(), msg -> {});
    }
}
