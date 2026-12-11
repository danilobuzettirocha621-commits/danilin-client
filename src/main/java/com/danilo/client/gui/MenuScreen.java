package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"All", "HUD", "PvP", "Cosmetics"};
    private static final int COLS = 3, GAP = 8, CH = 100, TAB_W = 66, TAB_H = 20;
    private static int lastTab = 0;

    private final long openTime = System.currentTimeMillis();
    private final Map<Module, Float> hov = new HashMap<>();
    private final Map<Module, Float> on = new HashMap<>();
    private int tab = lastTab;
    private float tabSel = lastTab;
    private double scroll = 0, scrollTarget = 0;
    private int px, py, pw, ph;

    public MenuScreen() {
        super(Text.literal("Danilo Client"));
    }

    private void layout(float ease) {
        pw = Math.min(480, width - 20);
        px = (width - pw) / 2;
        py = 20 + (int) ((1f - ease) * 22);
        ph = height - 40;
    }

    private List<Module> visible() {
        List<Module> list = new ArrayList<>();
        for (Module m : Modules.ALL) if (tab == 0 || m.category.equals(TABS[tab])) list.add(m);
        return list;
    }

    private int cw() { return (pw - GAP * (COLS + 1)) / COLS; }
    private int cx(int i) { return px + GAP + (i % COLS) * (cw() + GAP); }
    private int cy(int i) { return viewTop() + GAP + (i / COLS) * (CH + GAP) - (int) scroll; }
    private int viewTop() { return py + 40; }
    private int viewBottom() { return py + ph - 4; }

    private int maxScroll(int count) {
        int rows = (count + COLS - 1) / COLS;
        int content = rows * (CH + GAP) + GAP;
        return Math.max(0, content - (viewBottom() - viewTop()));
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float ease = Ui.ease(openTime, 380f);
        layout(ease);
        Ui.background(ctx, width, height, mx, my, ease);

        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(width / 2f, height / 2f, 0);
        ms.scale(8, 8, 1);
        String bgText = "Danilo Rei";
        ctx.drawText(textRenderer, bgText, -textRenderer.getWidth(bgText) / 2, -4, 0x20FFFFFF, false);
        ms.pop();

        // painel
        ctx.fill(px, py, px + pw, py + ph, 0x30080A0E);
        ctx.fill(px, py, px + pw, py + 2, Ui.ORANGE);
        String title = "DANILO CLIENT";
        ctx.drawText(textRenderer, title, px + pw - 10 - textRenderer.getWidth(title), py + 14, 0xFFF08A24, false);

        // abas com sublinhado animado
        tabSel += (tab - tabSel) * 0.25f;
        for (int t = 0; t < TABS.length; t++) {
            int x = px + 8 + t * (TAB_W + 6), y = py + 8;
            boolean hv = in(mx, my, x, y, TAB_W, TAB_H);
            int col = t == tab ? 0xFFFFFFFF : (hv ? 0xFFD0D3D8 : 0xFF8A8F98);
            ctx.drawCenteredTextWithShadow(textRenderer, TABS[t], x + TAB_W / 2, y + 6, col);
        }
        int ux = px + 8 + Math.round(tabSel * (TAB_W + 6));
        ctx.fill(ux, py + 8 + TAB_H + 1, ux + TAB_W, py + 8 + TAB_H + 3, Ui.ORANGE);

        List<Module> list = visible();
        scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll(list.size())));
        scroll += (scrollTarget - scroll) * 0.3;

        ctx.enableScissor(px, viewTop(), px + pw, viewBottom());
        long now = System.currentTimeMillis();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cx(i), y = cy(i), w = cw();
            if (y + CH < viewTop() - 4 || y > viewBottom()) continue;

            boolean hovered = in(mx, my, x, y, w, CH) && my >= viewTop() && my <= viewBottom();
            float h0 = hov.getOrDefault(m, 0f);
            h0 += ((hovered ? 1f : 0f) - h0) * 0.3f;
            hov.put(m, h0);
            float o0 = on.getOrDefault(m, m.enabled ? 1f : 0f);
            o0 += ((m.enabled ? 1f : 0f) - o0) * 0.25f;
            on.put(m, o0);

            int yy = y - Math.round(h0 * 3);
            ctx.fill(x, yy, x + w, yy + CH, Ui.lerp(0x5510131A, 0x8826303A, h0));
            if (o0 > 0.02f) ctx.fill(x, yy, x + 3, yy + CH, Ui.lerp(0x00F08A24, 0xFFF08A24, o0));
            ctx.drawText(textRenderer, m.name, x + 10, yy + 8, Ui.lerp(0xFFB0B5BE, 0xFFFFFFFF, o0), true);

            float bob = (float) Math.sin(now / 350.0 + i) * 2f * o0;
            ms.push();
            ms.translate(x + w / 2f - 16, yy + 28 + bob, 0);
            ms.scale(2, 2, 1);
            ctx.drawItem(new ItemStack(m.icon), 0, 0);
            ms.pop();

            int by = yy + CH - 28;
            boolean hg = in(mx, my, x + 8, y + CH - 28, 26, 20);
            ctx.fill(x + 8, by, x + 34, by + 20, hg ? 0xCC3A404A : 0x99262A31);
            ctx.drawCenteredTextWithShadow(textRenderer, "Cfg", x + 21, by + 6, 0xFFCCCCCC);

            int tx = x + 40, tw = w - 48;
            ctx.fill(tx, by, tx + tw, by + 20, Ui.lerp(0x99262A31, 0xE086D12B, o0));
            ctx.drawCenteredTextWithShadow(textRenderer, m.enabled ? "Enabled" : "Disabled",
                    tx + tw / 2, by + 6, Ui.lerp(0xFF8A8F98, 0xFFFFFFFF, o0));
        }
        ctx.disableScissor();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        layout(1f);
        for (int t = 0; t < TABS.length; t++) {
            int x = px + 8 + t * (TAB_W + 6), y = py + 8;
            if (in(mx, my, x, y, TAB_W, TAB_H)) {
                tab = t; lastTab = t; scroll = 0; scrollTarget = 0;
                return true;
            }
        }
        if (my < viewTop() || my > viewBottom()) return super.mouseClicked(mx, my, button);
        List<Module> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cx(i), y = cy(i), w = cw(), by = y + CH - 28;
            if (in(mx, my, x + 8, by, 26, 20)) {
                client.setScreen(new SettingsScreen(this, m));
                return true;
            }
            if (in(mx, my, x + 40, by, w - 48, 20)) {
                m.enabled = !m.enabled;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scrollTarget = Math.max(0, Math.min(scrollTarget - amount * 30, maxScroll(visible().size())));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
