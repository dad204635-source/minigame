package com.example.minigames;

import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class DinoScreen extends ActionScreen {
    private static int best;
    private final Random random = new Random();
    private float y = 110, speed, cactus = 220, run = 90, distance;
    private int tall = 20, jumps;

    DinoScreen(Screen parent) {
        super("Динозаврик", parent);
    }

    @Override protected ActionScreen fresh() { return new DinoScreen(parent); }
    @Override protected String help() { return "Клик или пробел — прыжок (есть двойной). Рекорд: " + best; }
    @Override protected void action() {
        if (y >= 110) jumps = 0;
        if (jumps < 2) {
            jumps++;
            speed = -160;
        }
    }

    @Override
    protected void update(float dt) {
        speed += 450 * dt;
        y = Math.min(110, y + speed * dt);
        run += 3 * dt;
        cactus -= run * dt;
        if (cactus < -10) {
            cactus = FW + random.nextInt(90);
            tall = 12 + random.nextInt(14);
        }
        distance += run * dt / 10;
        score = (int) distance;
        best = Math.max(best, score);
        if (cactus < 36 && cactus + 8 > 24 && y + 16 > 126 - tall) over = true;
    }

    @Override
    protected void draw(DrawContext ctx) {
        for (int i = 0; i < 3; i++) rect(ctx, 180 - (distance * 2 + i * 70) % 180, 20 + i * 14, 20, 6, 0xFF3A4060);
        ctx.fill(0, 126, FW, 128, 0xFFAAAAAA);
        rect(ctx, 24, y, 12, 16, 0xFF66DD66);
        rect(ctx, 32, y + 3, 2, 2, 0xFF000000);
        int a = Math.max(0, (int) cactus), b = Math.min(FW, (int) cactus + 8);
        if (b > a) ctx.fill(a, 126 - tall, b, 126, 0xFF228844);
    }
}
