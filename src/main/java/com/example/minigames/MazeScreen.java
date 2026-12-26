package com.example.minigames;

import java.util.ArrayDeque;
import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

class MazeScreen extends BaseScreen {
    private static final int W = 25, H = 17;
    private static int level = 1;
    private final boolean[][] open = new boolean[H][W];
    private int x = 1, y = 1, ticks;

    MazeScreen(Screen parent) {
        super("Лабиринт", parent);
        Random random = new Random();
        ArrayDeque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{1, 1});
        open[1][1] = true;
        int[][] dirs = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}};
        while (!stack.isEmpty()) {
            int[] c = stack.peek();
            int[][] free = new int[4][];
            int n = 0;
            for (int[] d : dirs) {
                int nx = c[0] + d[0], ny = c[1] + d[1];
                if (nx > 0 && ny > 0 && nx < W && ny < H && !open[ny][nx]) free[n++] = d;
            }
            if (n == 0) {
                stack.pop();
                continue;
            }
            int[] d = free[random.nextInt(n)];
            open[c[1] + d[1] / 2][c[0] + d[0] / 2] = true;
            open[c[1] + d[1]][c[0] + d[0]] = true;
            stack.push(new int[]{c[0] + d[0], c[1] + d[1]});
        }
    }

    @Override
    public void tick() {
        ticks++;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int k = input.key(), dx = 0, dy = 0;
        if (k == GLFW.GLFW_KEY_LEFT || k == GLFW.GLFW_KEY_A) dx = -1;
        else if (k == GLFW.GLFW_KEY_RIGHT || k == GLFW.GLFW_KEY_D) dx = 1;
        else if (k == GLFW.GLFW_KEY_UP || k == GLFW.GLFW_KEY_W) dy = -1;
        else if (k == GLFW.GLFW_KEY_DOWN || k == GLFW.GLFW_KEY_S) dy = 1;
        else return super.keyPressed(input);
        if (open[y + dy][x + dx]) {
            x += dx;
            y += dy;
        }
        if (x == W - 2 && y == H - 2) {
            level++;
            client.setScreen(new MazeScreen(parent));
        }
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int s = Math.max(4, Math.min((width - 20) / W, (height - 56) / H));
        int ox = width / 2 - W * s / 2;
        // с 4-го уровня темно: видно только рядом с игроком
        for (int r = 0; r < H; r++)
            for (int c = 0; c < W; c++) {
                boolean dark = level >= 4 && Math.abs(c - x) + Math.abs(r - y) > 5;
                int color = dark ? 0xFF000000 : open[r][c] ? 0xFF222233 : 0xFF7777AA;
                if (c == W - 2 && r == H - 2) color = 0xFF33CC66;
                if (c == x && r == y) color = 0xFFFFDD33;
                ctx.fill(ox + c * s, 28 + r * s, ox + (c + 1) * s, 28 + (r + 1) * s, color);
            }
        center(ctx, "Уровень " + level + "  |  " + ticks / 20 + " сек  |  к зелёной клетке", height - 16);
    }
}
