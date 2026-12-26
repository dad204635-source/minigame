package com.example.minigames;

import java.util.Random;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

class MinesScreen extends BaseScreen {
    private static final int N = 9;
    private static int level;
    private final int mines = 10 + level * 6;
    private int ticks;
    private final boolean[] mine = new boolean[N * N], open = new boolean[N * N], flag = new boolean[N * N];
    private boolean placed, lost;
    private int opened;

    MinesScreen(Screen parent) {
        super("Сапёр", parent);
    }

    @Override
    protected void init() {
        super.init();
        button("Мин: " + (10 + level * 6), width - 76, 6, 70, () -> {
            level = (level + 1) % 3;
            client.setScreen(new MinesScreen(parent));
        });
    }

    @Override
    public void tick() {
        if (placed && !lost && opened < N * N - mines) ticks++;
    }

    private void place(int safe) {
        Random r = new Random();
        for (int n = 0; n < mines; ) {
            int i = r.nextInt(N * N);
            if (i != safe && !mine[i]) {
                mine[i] = true;
                n++;
            }
        }
        placed = true;
    }

    private int around(int i) {
        int n = 0;
        for (int y = i / N - 1; y <= i / N + 1; y++)
            for (int x = i % N - 1; x <= i % N + 1; x++)
                if (x >= 0 && y >= 0 && x < N && y < N && mine[y * N + x]) n++;
        return n;
    }

    private void reveal(int i) {
        if (open[i] || flag[i]) return;
        open[i] = true;
        if (mine[i]) {
            lost = true;
            return;
        }
        opened++;
        if (around(i) != 0) return;
        for (int y = i / N - 1; y <= i / N + 1; y++)
            for (int x = i % N - 1; x <= i % N + 1; x++)
                if (x >= 0 && y >= 0 && x < N && y < N) reveal(y * N + x);
    }

    private int size() {
        return Math.min(22, (height - 60) / N);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int s = size();
        double x = click.x() - (width / 2 - N * s / 2), y = click.y() - 30;
        if (!lost && opened < N * N - mines && x >= 0 && y >= 0 && x < N * s && y < N * s) {
            int i = (int) y / s * N + (int) x / s;
            if (click.button() == 1) {
                if (!open[i]) flag[i] = !flag[i];
            } else if (!flag[i]) {
                if (!placed) place(i);
                reveal(i);
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_R) {
            client.setScreen(new MinesScreen(parent));
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int s = size(), ox = width / 2 - N * s / 2;
        for (int i = 0; i < N * N; i++) {
            int x = ox + i % N * s, y = 30 + i / N * s;
            boolean boom = lost && mine[i];
            ctx.fill(x, y, x + s - 1, y + s - 1, boom ? 0xFFCC2222 : open[i] ? 0xFF333333 : 0xFF999999);
            String t = boom ? "*" : flag[i] ? "F" : open[i] && around(i) > 0 ? String.valueOf(around(i)) : "";
            ctx.drawCenteredTextWithShadow(textRenderer, t, x + s / 2, y + s / 2 - 4, 0xFFFFFFFF);
        }
        center(ctx, lost ? "Взрыв! (R — заново)" : opened == N * N - mines ? "Победа! (R — заново)"
                : "ЛКМ — открыть, ПКМ — флаг  |  " + ticks / 20 + " сек", height - 16);
    }
}
