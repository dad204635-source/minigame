package com.example.minigames;

import java.util.Arrays;
import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

class Game2048Screen extends BaseScreen {
    private final int[] g = new int[16];
    private final Random random = new Random();
    private int score, oldScore;
    private int[] undo;
    private static int best;

    Game2048Screen(Screen parent) {
        super("2048", parent);
        add();
        add();
    }

    private void add() {
        int[] free = new int[16];
        int n = 0;
        for (int i = 0; i < 16; i++) if (g[i] == 0) free[n++] = i;
        if (n > 0) g[free[random.nextInt(n)]] = random.nextInt(10) == 0 ? 4 : 2;
    }

    // dir: 0 влево, 1 вправо, 2 вверх, 3 вниз
    private static int index(int dir, int line, int i) {
        return switch (dir) {
            case 0 -> line * 4 + i;
            case 1 -> line * 4 + 3 - i;
            case 2 -> i * 4 + line;
            default -> (3 - i) * 4 + line;
        };
    }

    private void slide(int dir) {
        int[] before = g.clone();
        int scoreBefore = score;
        for (int line = 0; line < 4; line++) {
            int[] out = new int[4];
            int n = 0;
            boolean merged = false;
            for (int i = 0; i < 4; i++) {
                int v = g[index(dir, line, i)];
                if (v == 0) continue;
                if (n > 0 && out[n - 1] == v && !merged) {
                    out[n - 1] *= 2;
                    score += out[n - 1];
                    merged = true;
                } else {
                    out[n++] = v;
                    merged = false;
                }
            }
            for (int i = 0; i < 4; i++) g[index(dir, line, i)] = out[i];
        }
        if (!Arrays.equals(before, g)) {
            undo = before;
            oldScore = scoreBefore;
            best = Math.max(best, score);
            add();
        }
    }

    private boolean over() {
        for (int i = 0; i < 16; i++) {
            if (g[i] == 0) return false;
            if (i % 4 < 3 && g[i] == g[i + 1]) return false;
            if (i < 12 && g[i] == g[i + 4]) return false;
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int k = input.key();
        if (k == GLFW.GLFW_KEY_LEFT || k == GLFW.GLFW_KEY_A) { slide(0); return true; }
        if (k == GLFW.GLFW_KEY_RIGHT || k == GLFW.GLFW_KEY_D) { slide(1); return true; }
        if (k == GLFW.GLFW_KEY_UP || k == GLFW.GLFW_KEY_W) { slide(2); return true; }
        if (k == GLFW.GLFW_KEY_DOWN || k == GLFW.GLFW_KEY_S) { slide(3); return true; }
        if (k == GLFW.GLFW_KEY_Z && undo != null) {
            System.arraycopy(undo, 0, g, 0, 16);
            score = oldScore;
            undo = null;
            return true;
        }
        if (k == GLFW.GLFW_KEY_R) {
            client.setScreen(new Game2048Screen(parent));
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int s = Math.min(50, (height - 60) / 4);
        int ox = width / 2 - 2 * s, oy = 30;
        for (int i = 0; i < 16; i++) {
            int x = ox + i % 4 * s, y = oy + i / 4 * s;
            int level = g[i] == 0 ? 0 : Integer.numberOfTrailingZeros(g[i]);
            int color = g[i] == 0 ? 0xFF333333 : 0xFF000000 | (200 << 16) | (Math.max(40, 200 - level * 18) << 8) | 50;
            ctx.fill(x + 1, y + 1, x + s - 1, y + s - 1, color);
            if (g[i] != 0) ctx.drawCenteredTextWithShadow(textRenderer, String.valueOf(g[i]), x + s / 2, y + s / 2 - 4, 0xFFFFFFFF);
        }
        center(ctx, (over() ? "Конец! " : "") + "Счёт: " + score + "  Рекорд: " + best + "  (R — заново, Z — отмена)", height - 16);
    }
}
