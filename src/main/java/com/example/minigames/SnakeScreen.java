package com.example.minigames;

import java.util.ArrayDeque;
import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

class SnakeScreen extends BaseScreen {
    private static final int N = 20;
    private final ArrayDeque<Integer> body = new ArrayDeque<>();
    private final Random random = new Random();
    private int dx = 1, dy = 0, lastDx = 1, lastDy = 0, food, ticks;
    private boolean over;
    private static int best;
    private final java.util.HashSet<Integer> rocks = new java.util.HashSet<>();

    SnakeScreen(Screen parent) {
        super("Змейка", parent);
        body.add(10 * N + 5);
        placeFood();
    }

    private void placeFood() {
        do food = random.nextInt(N * N);
        while (body.contains(food) || rocks.contains(food));
    }

    @Override
    public void tick() {
        if (over || ++ticks < Math.max(1, 4 - body.size() / 8)) return;
        ticks = 0;
        lastDx = dx;
        lastDy = dy;
        int head = body.peekFirst();
        int x = head % N + dx, y = head / N + dy;
        int next = y * N + x;
        if (next != food) {
            int tail = body.pollLast();
            if (x < 0 || y < 0 || x >= N || y >= N || body.contains(next) || rocks.contains(next)) {
                body.addLast(tail);
                over = true;
                return;
            }
            body.addFirst(next);
        } else {
            body.addFirst(next);
            if (body.size() == N * N) over = true;
            else {
                placeFood();
                best = Math.max(best, body.size() - 1);
                if ((body.size() - 1) % 4 == 0) addRock();
            }
        }
    }

    private void addRock() {
        int head = body.peekFirst(), r;
        do r = random.nextInt(N * N);
        while (r == food || body.contains(r) || Math.abs(r % N - head % N) + Math.abs(r / N - head / N) < 5);
        rocks.add(r);
    }

    private void turn(int x, int y) {
        if (x == -lastDx && y == -lastDy) return;
        dx = x;
        dy = y;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int k = input.key();
        if (k == GLFW.GLFW_KEY_LEFT || k == GLFW.GLFW_KEY_A) { turn(-1, 0); return true; }
        if (k == GLFW.GLFW_KEY_RIGHT || k == GLFW.GLFW_KEY_D) { turn(1, 0); return true; }
        if (k == GLFW.GLFW_KEY_UP || k == GLFW.GLFW_KEY_W) { turn(0, -1); return true; }
        if (k == GLFW.GLFW_KEY_DOWN || k == GLFW.GLFW_KEY_S) { turn(0, 1); return true; }
        if (over && k == GLFW.GLFW_KEY_R) {
            client.setScreen(new SnakeScreen(parent));
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int s = Math.max(4, (height - 60) / N);
        int ox = width / 2 - N * s / 2, oy = 28;
        ctx.fill(ox - 2, oy - 2, ox + N * s + 2, oy + N * s + 2, 0xFF888888);
        ctx.fill(ox, oy, ox + N * s, oy + N * s, 0xFF111111);
        for (int c : body) cell(ctx, ox, oy, s, c, 0xFF33CC33);
        for (int c : rocks) cell(ctx, ox, oy, s, c, 0xFF777788);
        cell(ctx, ox, oy, s, body.peekFirst(), 0xFF99FF66);
        cell(ctx, ox, oy, s, food, 0xFFEE3333);
        int score = body.size() - 1;
        center(ctx, over ? "Конец! Счёт: " + score + "  (R — заново)" : "Счёт: " + score + "  |  Рекорд: " + best, height - 16);
    }

    private void cell(DrawContext ctx, int ox, int oy, int s, int c, int color) {
        int x = ox + c % N * s, y = oy + c / N * s;
        ctx.fill(x, y, x + s - 1, y + s - 1, color);
    }
}
