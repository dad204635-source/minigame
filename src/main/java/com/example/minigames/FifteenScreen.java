package com.example.minigames;

import java.util.Random;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class FifteenScreen extends BaseScreen {
    private static int best;
    private final int[] g = new int[16];
    private int moves;

    FifteenScreen(Screen parent) {
        super("Пятнашки", parent);
        for (int i = 0; i < 16; i++) g[i] = (i + 1) % 16;
        Random r = new Random();
        // перемешиваем ходами, поэтому расклад всегда решаемый
        do {
            for (int i = 0; i < 400; i++) slide(r.nextInt(16));
        } while (solved());
    }

    private boolean slide(int i) {
        for (int j : new int[]{i - 4, i + 4, i % 4 > 0 ? i - 1 : -1, i % 4 < 3 ? i + 1 : -1})
            if (j >= 0 && j < 16 && g[j] == 0) {
                g[j] = g[i];
                g[i] = 0;
                return true;
            }
        return false;
    }

    private boolean solved() {
        for (int i = 0; i < 16; i++) if (g[i] != (i + 1) % 16) return false;
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (solved()) {
            client.setScreen(new FifteenScreen(parent));
            return true;
        }
        double x = click.x() - (width / 2 - 72), y = click.y() - 30;
        if (x >= 0 && y >= 0 && x < 144 && y < 144) {
            int i = (int) y / 36 * 4 + (int) x / 36;
            if (g[i] != 0 && slide(i)) {
                moves++;
                if (solved() && (best == 0 || moves < best)) best = moves;
            }
        }
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        for (int i = 0; i < 16; i++) {
            if (g[i] == 0) continue;
            int x = width / 2 - 72 + i % 4 * 36, y = 30 + i / 4 * 36;
            ctx.fill(x + 1, y + 1, x + 35, y + 35, g[i] == i + 1 ? 0xFF2E7D4F : 0xFF3A66AA);
            ctx.drawCenteredTextWithShadow(textRenderer, String.valueOf(g[i]), x + 18, y + 14, 0xFFFFFFFF);
        }
        center(ctx, solved() ? "Собрано за " + moves + " ходов! Клик — заново"
                : "Ходов: " + moves + (best > 0 ? "  |  Рекорд: " + best : ""), height - 16);
    }
}
