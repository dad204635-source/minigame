package com.example.minigames;

import java.util.Random;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class MoleScreen extends BaseScreen {
    private static int best;
    private final Random random = new Random();
    private int mole = 4, wait = 20, left = 600, score;

    MoleScreen(Screen parent) {
        super("Ударь крота", parent);
    }

    private void jump() {
        mole = (mole + 1 + random.nextInt(8)) % 9;
        wait = Math.max(9, 22 - score / 3);
    }

    @Override
    public void tick() {
        if (left > 0) {
            left--;
            if (--wait <= 0) jump();
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (left == 0) {
            client.setScreen(new MoleScreen(parent));
            return true;
        }
        double x = click.x() - (width / 2 - 66), y = click.y() - 34;
        if (x >= 0 && y >= 0 && x < 132 && y < 132) {
            if ((int) y / 44 * 3 + (int) x / 44 == mole) {
                best = Math.max(best, ++score);
                jump();
            } else {
                score = Math.max(0, score - 1);
            }
        }
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        for (int i = 0; i < 9; i++) {
            int x = width / 2 - 66 + i % 3 * 44, y = 34 + i / 3 * 44;
            ctx.fill(x + 3, y + 3, x + 41, y + 41, 0xFF3D2817);
            if (i == mole && left > 0) {
                ctx.fill(x + 10, y + 10, x + 34, y + 38, 0xFFA0724A);
                ctx.fill(x + 15, y + 17, x + 18, y + 20, 0xFF000000);
                ctx.fill(x + 26, y + 17, x + 29, y + 20, 0xFF000000);
                ctx.fill(x + 19, y + 23, x + 25, y + 27, 0xFFFF8899);
            }
        }
        center(ctx, left == 0 ? "Время! Счёт: " + score + "  Рекорд: " + best + " (клик)"
                : "Счёт: " + score + "  |  " + (left + 19) / 20 + " сек", height - 16);
    }
}
