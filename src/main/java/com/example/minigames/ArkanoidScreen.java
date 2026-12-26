package com.example.minigames;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class ArkanoidScreen extends ActionScreen {
    private static final int[] COLORS = {0xFFEE3355, 0xFFFF9933, 0xFFFFDD33, 0xFF33CC66, 0xFF3399FF};
    private final boolean[] broken = new boolean[50];
    private float x = 98, y = 120, vx = 60, vy = -90, paddle = 80;
    private int lives = 3, left = 50, level = 1;

    ArkanoidScreen(Screen parent) {
        super("Арканоид", parent);
    }

    @Override protected ActionScreen fresh() { return new ArkanoidScreen(parent); }
    @Override protected String help() { return "Двигай мышью, клик — старт"; }

    @Override
    protected void update(float dt) {
        paddle = Math.max(0, Math.min(FW - 36, mouseFieldX - 18));
        float speed = 1 + (level - 1) * 0.15f;
        x += vx * speed * dt;
        y += vy * speed * dt;
        if (x < 0) vx = Math.abs(vx);
        if (x > FW - 4) vx = -Math.abs(vx);
        if (y < 0) vy = Math.abs(vy);
        if (vy > 0 && y >= 136 && y <= 142 && x + 4 >= paddle && x <= paddle + 36) {
            vy = -Math.abs(vy);
            vx = (x + 2 - paddle - 18) * 6;
        }
        int col = (int) (x + 2) / 20, row = (int) Math.floor((y + 2 - 15) / 9);
        if (col >= 0 && col < 10 && row >= 0 && row < 5 && !broken[row * 10 + col]) {
            broken[row * 10 + col] = true;
            vy = -vy;
            score += 10;
            if (--left == 0) {
                level++;
                left = 50;
                java.util.Arrays.fill(broken, false);
                lives = Math.min(5, lives + 1);
                x = paddle + 16;
                y = 120;
                vy = -90;
                started = false;
            }
        }
        if (y > FH) {
            if (--lives == 0) over = true;
            x = paddle + 16;
            y = 120;
            vy = -90;
            started = false;
        }
    }

    @Override
    protected void draw(DrawContext ctx) {
        for (int i = 0; i < 50; i++)
            if (!broken[i]) rect(ctx, i % 10 * 20 + 1, 15 + i / 10 * 9, 18, 7, COLORS[i / 10]);
        rect(ctx, paddle, 140, 36, 4, 0xFFFFFFFF);
        rect(ctx, x, y, 4, 4, 0xFF66EEFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "Уровень " + level, 100, 3, 0xFFFFFFFF);
        for (int i = 0; i < lives; i++) rect(ctx, 3 + i * 7, 3, 4, 4, 0xFFEE3355);
    }
}
