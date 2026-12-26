package com.example.minigames;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class MemoryScreen extends BaseScreen {
    private static final String[] SIGNS = {"★", "♥", "♦", "♣", "♠", "☀", "♫", "✿"};
    private static int best;
    private final List<Integer> cards = new ArrayList<>();
    private final boolean[] done = new boolean[16];
    private int first = -1, second = -1, found, moves, wait;

    MemoryScreen(Screen parent) {
        super("Найди пару", parent);
        for (int i = 0; i < 16; i++) cards.add(i / 2);
        Collections.shuffle(cards);
    }

    @Override
    public void tick() {
        if (wait > 0 && --wait == 0) first = second = -1;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (found == 8) {
            client.setScreen(new MemoryScreen(parent));
            return true;
        }
        double x = click.x() - (width / 2 - 72), y = click.y() - 30;
        if (wait == 0 && x >= 0 && y >= 0 && x < 144 && y < 144) {
            int i = (int) y / 36 * 4 + (int) x / 36;
            if (done[i] || i == first) return true;
            if (first < 0) {
                first = i;
                return true;
            }
            second = i;
            moves++;
            if (cards.get(first).equals(cards.get(second))) {
                done[first] = done[second] = true;
                found++;
                if (found == 8 && (best == 0 || moves < best)) best = moves;
                first = second = -1;
            } else {
                wait = 15;
            }
        }
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        for (int i = 0; i < 16; i++) {
            int x = width / 2 - 72 + i % 4 * 36, y = 30 + i / 4 * 36;
            boolean shown = done[i] || i == first || i == second;
            ctx.fill(x + 1, y + 1, x + 35, y + 35, done[i] ? 0xFF2E7D4F : shown ? 0xFF3A66AA : 0xFF666677);
            ctx.drawCenteredTextWithShadow(textRenderer, shown ? SIGNS[cards.get(i)] : "?", x + 18, y + 14, 0xFFFFFFFF);
        }
        center(ctx, found == 8 ? "Победа за " + moves + " ходов! Клик — заново" : "Ходов: " + moves + (best > 0 ? "  |  Рекорд: " + best : ""), height - 16);
    }
}
