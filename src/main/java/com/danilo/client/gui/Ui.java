package com.danilo.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public class Ui {
    public static final Identifier BG = new Identifier("danilo", "textures/gui/menu_bg.png");
    public static final int BG_W = 304, BG_H = 298;
    public static final int ORANGE = 0xFFF08A24, GREEN = 0xFF86D12B;

    public static float ease(long start, float ms) {
        float p = Math.min(1f, (System.currentTimeMillis() - start) / ms);
        return 1f - (1f - p) * (1f - p) * (1f - p);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 255, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    /** Foto de fundo: cobre a tela, mexe um pouco com o mouse e faz um zoom lento. */
    public static void background(DrawContext ctx, int w, int h, int mx, int my, float open) {
        double t = System.currentTimeMillis() / 1000.0;
        double zoom = 1.07 + 0.012 * Math.sin(t * 0.5) + (1 - open) * 0.12;
        double sc = Math.max(w / (double) BG_W, h / (double) BG_H) * zoom;
        int dw = (int) Math.ceil(BG_W * sc), dh = (int) Math.ceil(BG_H * sc);
        double parX = (mx - w / 2.0) / w * -18, parY = (my - h / 2.0) / h * -10;
        int x = (int) ((w - dw) / 2.0 + parX);
        int y = (int) (-(dh - h) * 0.2 + parY);
        x = Math.max(w - dw, Math.min(0, x));
        y = Math.max(h - dh, Math.min(0, y));
        ctx.fill(0, 0, w, h, 0xFF000000);
        ctx.drawTexture(BG, x, y, dw, dh, 0f, 0f, BG_W, BG_H, BG_W, BG_H);
        ctx.fillGradient(0, 0, w, h, 0x10000000, 0x90000000);
    }
}
