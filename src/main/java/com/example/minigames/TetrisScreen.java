package com.example.minigames;

import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

class TetrisScreen extends BaseScreen {
    private static final int W = 10, H = 20;
    // клетки фигур в квадрате 4x4
    private static final int[][][] SHAPES = {
        {{0,1},{1,1},{2,1},{3,1}}, {{1,0},{2,0},{1,1},{2,1}}, {{1,0},{0,1},{1,1},{2,1}},
        {{0,0},{0,1},{1,1},{2,1}}, {{2,0},{0,1},{1,1},{2,1}}, {{1,0},{2,0},{0,1},{1,1}},
        {{0,0},{1,0},{1,1},{2,1}}};
    private static final int[] COLORS = {0xFF00DDDD, 0xFFEEEE00, 0xFFAA44DD, 0xFF3366FF,
        0xFFFF9900, 0xFF33CC33, 0xFFEE3333};

    private final Random random = new Random();
    private final int[][] board = new int[H][W];
    private int[][] piece;
    private int type, px, py, ticks, score;
    private boolean over;

    TetrisScreen(Screen parent) {
        super("Тетрис", parent);
        spawn();
    }

    private void spawn() {
        type = random.nextInt(SHAPES.length);
        piece = SHAPES[type];
        px = 3;
        py = 0;
        over = !fits(piece, px, py);
    }

    private boolean fits(int[][] p, int x, int y) {
        for (int[] c : p) {
            int cx = x + c[0], cy = y + c[1];
            if (cx < 0 || cx >= W || cy < 0 || cy >= H || board[cy][cx] != 0) return false;
        }
        return true;
    }

    private boolean move(int dx, int dy) {
        if (!fits(piece, px + dx, py + dy)) return false;
        px += dx;
        py += dy;
        return true;
    }

    private void rotate() {
        if (type == 1) return;
        int size = type == 0 ? 3 : 2;
        int[][] r = new int[4][];
        for (int i = 0; i < 4; i++) r[i] = new int[]{size - piece[i][1], piece[i][0]};
        for (int shift : new int[]{0, -1, 1, -2, 2}) {
            if (fits(r, px + shift, py)) {
                piece = r;
                px += shift;
                return;
            }
        }
    }

    private void step() {
        if (move(0, 1)) return;
        for (int[] c : piece) board[py + c[1]][px + c[0]] = COLORS[type];
        int lines = 0;
        for (int y = 0; y < H; y++) {
            boolean full = true;
            for (int v : board[y]) full &= v != 0;
            if (!full) continue;
            for (int k = y; k > 0; k--) board[k] = board[k - 1].clone();
            board[0] = new int[W];
            lines++;
        }
        score += lines * lines * 100;
        spawn();
    }

    @Override
    public void tick() {
        if (!over && ++ticks >= Math.max(2, 12 - score / 800)) {
            ticks = 0;
            step();
        }
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int k = input.key();
        if (over && k == GLFW.GLFW_KEY_R) {
            client.setScreen(new TetrisScreen(parent));
            return true;
        }
        if (!over) {
            if (k == GLFW.GLFW_KEY_LEFT || k == GLFW.GLFW_KEY_A) { move(-1, 0); return true; }
            if (k == GLFW.GLFW_KEY_RIGHT || k == GLFW.GLFW_KEY_D) { move(1, 0); return true; }
            if (k == GLFW.GLFW_KEY_UP || k == GLFW.GLFW_KEY_W) { rotate(); return true; }
            if (k == GLFW.GLFW_KEY_DOWN || k == GLFW.GLFW_KEY_S) { step(); return true; }
            if (k == GLFW.GLFW_KEY_SPACE) { while (move(0, 1)) {} step(); return true; }
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int s = Math.max(4, (height - 60) / H);
        int ox = width / 2 - W * s / 2, oy = 28;
        ctx.fill(ox - 2, oy - 2, ox + W * s + 2, oy + H * s + 2, 0xFF888888);
        ctx.fill(ox, oy, ox + W * s, oy + H * s, 0xFF111111);
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++)
                if (board[y][x] != 0) cell(ctx, ox + x * s, oy + y * s, s, board[y][x]);
        if (!over) {
            int gy = py;
            while (fits(piece, px, gy + 1)) gy++;
            for (int[] c : piece) cell(ctx, ox + (px + c[0]) * s, oy + (gy + c[1]) * s, s, 0x44FFFFFF);
        }
        if (!over)
            for (int[] c : piece) cell(ctx, ox + (px + c[0]) * s, oy + (py + c[1]) * s, s, COLORS[type]);
        center(ctx, over ? "Конец! Счёт: " + score + "  (R — заново)"
                : "Счёт: " + score + "  |  стрелки, пробел", height - 16);
    }

    private void cell(DrawContext ctx, int x, int y, int s, int color) {
        ctx.fill(x, y, x + s - 1, y + s - 1, color);
    }
}
