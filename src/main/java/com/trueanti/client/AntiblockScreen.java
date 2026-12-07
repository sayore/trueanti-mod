package com.trueanti.client;

import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.network.UpdateAntiblockPayload;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

public class AntiblockScreen extends Screen {
    private static final int PANEL_W = 400;
    private static final int PANEL_H = 224;

    private static final int[] DYE_SWATCHES = {
            0xFFFFFF, 0xD87F33, 0xB24CD8, 0x6699D8,
            0xE5E533, 0x7FCC19, 0xF27FA5, 0x4C4C4C,
            0x999999, 0x4C7F99, 0x7F3FB2, 0x334CB2,
            0x664C33, 0x667F33, 0x993333, 0x191919
    };

    private final BlockPos pos;
    private int red;
    private int green;
    private int blue;
    private int shaderId;
    private boolean lit;
    private AntiShaderType.Category activeCategory;
    private int draggingChannel = -1; // 0=R, 1=G, 2=B

    private int left;
    private int top;

    public AntiblockScreen(BlockPos pos, int colorRgb, int shaderId, boolean lit) {
        super(Component.literal("TrueAnti Chroma Configurator"));
        this.pos = pos;
        this.red = (colorRgb >> 16) & 0xFF;
        this.green = (colorRgb >> 8) & 0xFF;
        this.blue = colorRgb & 0xFF;
        this.shaderId = shaderId;
        this.lit = lit;
        this.activeCategory = AntiShaderType.byId(shaderId).category();
    }

    public static void openFor(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof AntiblockBlockEntity be) {
            mc.setScreen(new AntiblockScreen(pos, be.getColorRgb(), be.getShaderId(), be.isLit()));
        }
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int currentRgb() {
        return ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF);
    }

    private void syncToServer() {
        PacketDistributor.sendToServer(new UpdateAntiblockPayload(pos, currentRgb(), shaderId, lit));
    }

    private List<AntiShaderType> shadersInActiveCategory() {
        List<AntiShaderType> list = new ArrayList<>(8);
        for (AntiShaderType type : AntiShaderType.values()) {
            if (type.category() == activeCategory) {
                list.add(type);
            }
        }
        return list;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Call renderBackground FIRST so 1.21.1 blur does not obscure our custom panel
        super.renderBackground(g, mouseX, mouseY, partialTick);

        // Main panel frame
        g.fill(left, top, left + PANEL_W, top + PANEL_H, 0xEE12151C);
        g.renderOutline(left, top, PANEL_W, PANEL_H, 0xFF3A4458);

        // Header bar
        g.fill(left + 1, top + 1, left + PANEL_W - 1, top + 20, 0xFF1A202C);
        g.drawString(font, "TrueAnti Chroma & Shader Configurator", left + 8, top + 6, 0xFFEAEFF7, false);
        String hex = String.format("#%06X", currentRgb());
        g.drawString(font, hex, left + PANEL_W - 54, top + 6, 0xFF99CCFF, false);

        // Category tabs (4 tabs)
        AntiShaderType.Category[] cats = AntiShaderType.Category.values();
        int tabW = 54;
        for (int i = 0; i < cats.length; i++) {
            int tx = left + 8 + i * (tabW + 4);
            int ty = top + 25;
            boolean active = cats[i] == activeCategory;
            g.fill(tx, ty, tx + tabW, ty + 16, active ? 0xFF2D4B73 : 0xFF1D2330);
            g.renderOutline(tx, ty, tabW, 16, active ? 0xFF66AAFF : 0xFF333D4F);
            g.drawCenteredString(font, cats[i].label(), tx + tabW / 2, ty + 4, active ? 0xFFFFFFFF : 0xFFAAB4C4);
        }

        // 8 Shader cards in 2x4 grid on the left
        List<AntiShaderType> list = shadersInActiveCategory();
        int cardW = 112;
        int cardH = 38;
        for (int i = 0; i < list.size(); i++) {
            AntiShaderType st = list.get(i);
            int col = i % 2;
            int row = i / 2;
            int cx = left + 8 + col * (cardW + 6);
            int cy = top + 46 + row * (cardH + 4);
            boolean selected = st.id() == shaderId;
            boolean hovered = mouseX >= cx && mouseX < cx + cardW && mouseY >= cy && mouseY < cy + cardH;
            int bg = selected ? 0xFF243B55 : (hovered ? 0xFF1F2736 : 0xFF171C26);
            g.fill(cx, cy, cx + cardW, cy + cardH, bg);
            g.renderOutline(cx, cy, cardW, cardH, selected ? 0xFF55BBFF : 0xFF2F3848);
            // Color dot preview
            g.fill(cx + 5, cy + 6, cx + 15, cy + 16, 0xFF000000 | st.defaultRgb());
            g.drawString(font, "#" + st.id(), cx + 19, cy + 7, 0xFF8899AA, false);
            g.drawString(font, st.displayName(), cx + 5, cy + 22, selected ? 0xFFFFFFFF : 0xFFD0D8E4, false);
        }

        // Right column: Color preview, RGB sliders, 16 Dye Swatches, Light Toggle, Close
        int rx = left + 244;
        int rw = 148;

        // Live color preview box
        g.fill(rx, top + 25, rx + rw, top + 45, 0xFF000000 | currentRgb());
        g.renderOutline(rx, top + 25, rw, 20, 0xFF55627A);

        // R / G / B Sliders
        drawSlider(g, rx, top + 52, rw, "R", red, 0xFFFF5555);
        drawSlider(g, rx, top + 72, rw, "G", green, 0xFF55FF55);
        drawSlider(g, rx, top + 92, rw, "B", blue, 0xFF5599FF);

        // 16 Quick Dye Swatches (8x2)
        g.drawString(font, "Quick Swatches", rx, top + 114, 0xFFAAB4C4, false);
        for (int i = 0; i < DYE_SWATCHES.length; i++) {
            int sc = i % 8;
            int sr = i / 8;
            int sx = rx + sc * 18;
            int sy = top + 126 + sr * 18;
            g.fill(sx, sy, sx + 15, sy + 15, 0xFF000000 | DYE_SWATCHES[i]);
            g.renderOutline(sx, sy, 15, 15, 0xFF3A4458);
        }

        // Light toggle button
        int lby = top + 168;
        g.fill(rx, lby, rx + rw, lby + 20, lit ? 0xFF3A5A28 : 0xFF2B2F3A);
        g.renderOutline(rx, lby, rw, 20, lit ? 0xFF88EE55 : 0xFF4A5264);
        g.drawCenteredString(font, lit ? "Light: ON (15)" : "Light: OFF (0)", rx + rw / 2, lby + 6, 0xFFFFFFFF);

        // Done button
        int dby = top + 194;
        g.fill(rx, dby, rx + rw, dby + 20, 0xFF263B59);
        g.renderOutline(rx, dby, rw, 20, 0xFF5588CC);
        g.drawCenteredString(font, "Done", rx + rw / 2, dby + 6, 0xFFFFFFFF);
    }

    private void drawSlider(GuiGraphics g, int x, int y, int w, String label, int val, int barColor) {
        g.drawString(font, label, x, y + 3, 0xFFD0D8E4, false);
        int bx = x + 12;
        int bw = w - 38;
        g.fill(bx, y + 2, bx + bw, y + 12, 0xFF0E1117);
        g.renderOutline(bx, y + 2, bw, 10, 0xFF3A4458);
        int fillW = (int) ((val / 255.0f) * bw);
        g.fill(bx + 1, y + 3, bx + Math.max(1, fillW), y + 11, barColor);
        g.drawString(font, String.valueOf(val), bx + bw + 4, y + 3, 0xFFD0D8E4, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        // Category tabs
        AntiShaderType.Category[] cats = AntiShaderType.Category.values();
        int tabW = 54;
        for (int i = 0; i < cats.length; i++) {
            int tx = left + 8 + i * (tabW + 4);
            int ty = top + 25;
            if (mouseX >= tx && mouseX < tx + tabW && mouseY >= ty && mouseY < ty + 16) {
                activeCategory = cats[i];
                return true;
            }
        }

        // Shader cards
        List<AntiShaderType> list = shadersInActiveCategory();
        int cardW = 112;
        int cardH = 38;
        for (int i = 0; i < list.size(); i++) {
            int col = i % 2;
            int row = i / 2;
            int cx = left + 8 + col * (cardW + 6);
            int cy = top + 46 + row * (cardH + 4);
            if (mouseX >= cx && mouseX < cx + cardW && mouseY >= cy && mouseY < cy + cardH) {
                AntiShaderType chosen = list.get(i);
                this.shaderId = chosen.id();
                this.red = (chosen.defaultRgb() >> 16) & 0xFF;
                this.green = (chosen.defaultRgb() >> 8) & 0xFF;
                this.blue = chosen.defaultRgb() & 0xFF;
                syncToServer();
                return true;
            }
        }

        int rx = left + 244;
        int rw = 148;

        // Sliders
        for (int c = 0; c < 3; c++) {
            int sy = top + 52 + c * 20;
            if (mouseX >= rx + 12 && mouseX <= rx + rw - 26 && mouseY >= sy && mouseY <= sy + 14) {
                draggingChannel = c;
                updateSlider(c, mouseX, rx + 12, rw - 38);
                return true;
            }
        }

        // Dye swatches
        for (int i = 0; i < DYE_SWATCHES.length; i++) {
            int sc = i % 8;
            int sr = i / 8;
            int sx = rx + sc * 18;
            int sy = top + 126 + sr * 18;
            if (mouseX >= sx && mouseX < sx + 15 && mouseY >= sy && mouseY < sy + 15) {
                int rgb = DYE_SWATCHES[i];
                this.red = (rgb >> 16) & 0xFF;
                this.green = (rgb >> 8) & 0xFF;
                this.blue = rgb & 0xFF;
                syncToServer();
                return true;
            }
        }

        // Light toggle
        int lby = top + 168;
        if (mouseX >= rx && mouseX < rx + rw && mouseY >= lby && mouseY < lby + 20) {
            lit = !lit;
            syncToServer();
            return true;
        }

        // Done
        int dby = top + 194;
        if (mouseX >= rx && mouseX < rx + rw && mouseY >= dby && mouseY < dby + 20) {
            onClose();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingChannel >= 0) {
            updateSlider(draggingChannel, mouseX, left + 244 + 12, 148 - 38);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingChannel >= 0) {
            draggingChannel = -1;
            syncToServer();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateSlider(int channel, double mouseX, int bx, int bw) {
        double frac = Math.max(0.0, Math.min(1.0, (mouseX - bx) / (double) bw));
        int val = (int) Math.round(frac * 255.0);
        if (channel == 0) red = val;
        else if (channel == 1) green = val;
        else if (channel == 2) blue = val;
    }
}
