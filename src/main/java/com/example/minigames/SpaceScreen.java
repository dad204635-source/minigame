package com.example.minigames;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class SpaceScreen extends ActionScreen {
    private final Random random = new Random();
    private final List<float[]> shots = new ArrayList<>(), enemies = new ArrayList<>();
    private float ship = 95, reload, spawn, time;
    private int lives = 3;

    SpaceScreen(Screen parent) {
        super("Космос", parent);
    }

    @Override protected ActionScreen fresh() { return new SpaceScreen(parent); }
    @Override protected String help() { return "Двигай мышью, стрельба сама. Клик — старт"; }

    @Override
    protected void update(float dt) {
        time += dt;
        ship = Math.max(0, Math.min(FW - 10, mouseFieldX - 5));
        if ((reload -= dt) <= 0) {
            reload = 0.25f;
            shots.add(new float[]{ship + 4, 132});
        }
        if ((spawn -= dt) <= 0) {
            spawn = Math.max(0.3f, 1.1f - time / 80);
            enemies.add(new float[]{random.nextInt(FW - 10), -10, time > 15 && random.nextInt(4) == 0 ? 3 : 1});
        }
        for (float[] s : shots) s[1] -= 180 * dt;
        shots.removeIf(s -> s[1] < 0);
        for (float[] e : enemies) {
            e[1] += (30 + time / 2) * dt;
            if (e[2] > 0 && (e[1] > FH - 10 || (e[1] > 126 && Math.abs(e[0] - ship) < 10))) {
                e[2] = 0;
                if (--lives <= 0) over = true;
            }
        }
        enemies.removeIf(e -> {
            boolean hit = shots.removeIf(s -> s[0] + 2 > e[0] && s[0] < e[0] + 10 && s[1] < e[1] + 8 && s[1] + 5 > e[1]);
            if (hit && e[2] > 0 && --e[2] == 0) score++;
            return e[2] <= 0;
        });
    }

    @Override
    protected void draw(DrawContext ctx) {
        for (int i = 0; i < 25; i++) rect(ctx, i * 73 % FW, (i * 41 + time * 25) % FH, 1, 1, 0xFF8888AA);
        for (float[] s : shots) rect(ctx, s[0], Math.max(0, s[1]), 2, 5, 0xFFFFFF55);
        for (float[] e : enemies)
            if (e[1] >= 0 && e[1] <= FH - 8) rect(ctx, e[0], e[1], 10, 8, e[2] > 1 ? 0xFFAA44DD : 0xFFEE4477);
        rect(ctx, ship, 137, 10, 6, 0xFF66EEFF);
        rect(ctx, ship + 3, 131, 4, 6, 0xFF66EEFF);
        for (int i = 0; i < lives; i++) rect(ctx, 3 + i * 7, 3, 4, 4, 0xFFEE3355);
    }
}
