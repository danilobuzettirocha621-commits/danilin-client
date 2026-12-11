package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Module;
import com.danilo.client.module.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    private static final int ROW = 26, PW = 340;

    private final Screen parent;
    private final Module mod;
    private Setting dragging;
    private double scroll = 0;

    public SettingsScreen(Screen parent, Module mod) {
        super(Text.literal(mod.name));
        this.parent = parent;
        this.mod = mod;
    }

    private int px() { return (width - PW) / 2; }
    private int top() { return 44; }
    private int bottom() { return height - 40; }
    private int rowY(int i) { return top() + 6 + i * ROW - (int) scroll; }
    private int sliderX() { return px() + 150; }
    private int sliderW() { return 120; }
    private int maxScroll() { return Math.max(0, (mod.settings.size() + 1) * ROW + 12 - (bottom() - top())); }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        Ui.background(ctx, width, height, mx, my, 1f);
        ctx.fill(px() - 10, 12, px() + PW + 10, height - 12, 0x66080A0E);
        ctx.fill(px() - 10, 12, px() + PW + 10, 14, Ui.ORANGE);
        ctx.drawCenteredTextWithShadow(textRenderer, mod.name, width / 2, 24, 0xFFF08A24);

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        ctx.enableScissor(px() - 10, top(), px() + PW + 10, bottom());

        // linha 0: ligar/desligar
        int y0 = rowY(0);
        ctx.drawText(textRenderer, "Ativado", px() + 10, y0 + 5, 0xFFFFFFFF, false);
        drawToggle(ctx, px() + PW - 70, y0, mod.enabled);

        for (int i = 0; i < mod.settings.size(); i++) {
            Setting s = mod.settings.get(i);
            int y = rowY(i + 1);
            ctx.drawText(textRenderer, s.name, px() + 10, y + 5, 0xFFD0D3D8, false);
            if (s.bool) {
                drawToggle(ctx, px() + PW - 70, y, s.b());
            } else {
                int sx = sliderX(), sw = sliderW();
                ctx.fill(sx, y + 8, sx + sw, y + 12, 0xFF262A31);
                double frac = (s.value - s.min) / (s.max - s.min);
                int fx = (int) (sx + sw * frac);
                ctx.fill(sx, y + 8, fx, y + 12, 0xFF86D12B);
                ctx.fill(fx - 2, y + 4, fx + 2, y + 16, 0xFFFFFFFF);
                ctx.drawText(textRenderer, s.display(), sx + sw + 10, y + 5, 0xFFFFFFFF, false);
            }
        }
        ctx.disableScissor();

        int bx = width / 2 - 40, by = height - 32;
        boolean hov = in(mx, my, bx, by, 80, 20);
        ctx.fill(bx, by, bx + 80, by + 20, hov ? 0xFFF08A24 : 0xFF22252B);
        ctx.drawCenteredTextWithShadow(textRenderer, "Voltar", width / 2, by + 6, 0xFFFFFFFF);
    }

    private void drawToggle(DrawContext ctx, int x, int y, boolean on) {
        ctx.fill(x, y + 1, x + 60, y + 19, on ? 0xFF86D12B : 0xFF262A31);
        ctx.drawCenteredTextWithShadow(textRenderer, on ? "ON" : "OFF", x + 30, y + 6, on ? 0xFFFFFFFF : 0xFF8A8F98);
    }

    private void applySlider(Setting s, double mx) {
        double frac = (mx - sliderX()) / sliderW();
        frac = Math.max(0, Math.min(1, frac));
        s.set(s.min + frac * (s.max - s.min));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (in(mx, my, width / 2 - 40, height - 32, 80, 20)) { close(); return true; }
        if (my < top() || my > bottom()) return super.mouseClicked(mx, my, button);

        if (in(mx, my, px() + PW - 70, rowY(0), 60, 20)) { mod.enabled = !mod.enabled; return true; }

        for (int i = 0; i < mod.settings.size(); i++) {
            Setting s = mod.settings.get(i);
            int y = rowY(i + 1);
            if (s.bool) {
                if (in(mx, my, px() + PW - 70, y, 60, 20)) { s.set(s.b() ? 0 : 1); return true; }
            } else if (in(mx, my, sliderX() - 4, y, sliderW() + 8, 20)) {
                dragging = s;
                applySlider(s, mx);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { applySlider(dragging, mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll = Math.max(0, Math.min(scroll - amount * 20, maxScroll()));
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
