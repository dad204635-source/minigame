package com.example.minigames;

import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class FlappyScreen extends ActionScreen {
    private static int best;
    private final Random random = new Random();
    private float y = 70, speed;
    private final float[] px = {200, 310}, gap = {50, 70};
    private final boolean[] passed = new boolean[2];

    FlappyScreen(Screen parent) {
        super("Флаппи", parent);
    }

    @Override protected ActionScreen fresh() { return new FlappyScreen(parent); }
    @Override protected String help() { return "Клик или пробел — взмах. Рекорд: " + best; }
    @Override protected void action() { speed = -105; }

    @Override
    protected void update(float dt) {
        speed += 300 * dt;
        y += speed * dt;
        if (y < 0 || y > FH - 8) over = true;
        for (int i = 0; i < 2; i++) {
            px[i] -= Math.min(120, 65 + score * 2) * dt;
            if (px[i] < -20) {
                px[i] += 220;
                gap[i] = 15 + random.nextInt(75);
                passed[i] = false;
            }
            if (40 + 8 > px[i] && 40 < px[i] + 20 && (y < gap[i] || y + 8 > gap[i] + hole())) over = true;
            if (!passed[i] && px[i] + 20 < 40) {
                passed[i] = true;
                best = Math.max(best, ++score);
            }
        }
    }

    private int hole() {
        return Math.max(36, 52 - score / 2);
    }

    @Override
    protected void draw(DrawContext ctx) {
        for (int i = 0; i < 2; i++) {
            int x = (int) px[i], g = (int) gap[i];
            int a = Math.max(0, x), b = Math.min(FW, x + 20);
            if (b <= a) continue;
            ctx.fill(a, 0, b, g, 0xFF33CC66);
            ctx.fill(a, g + hole(), b, FH, 0xFF33CC66);
        }
        rect(ctx, 40, y, 8, 8, 0xFFFFDD33);
        rect(ctx, 45, y + 2, 2, 2, 0xFF000000);
    }
}
