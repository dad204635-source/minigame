package com.example.minigames;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class FourScreen extends BaseScreen {
    private static final int W = 7, H = 6;
    private static final int[] ORDER = {3, 2, 4, 1, 5, 0, 6};
    private final int[][] g = new int[H][W]; // 1 — игрок, 2 — бот
    private int winner, moves;

    FourScreen(Screen parent) {
        super("4 в ряд", parent);
    }

    @Override
    protected void init() {
        super.init();
        button(Difficulty.name(), width - 76, 6, 70, () -> {
            Difficulty.next();
            client.setScreen(new FourScreen(parent));
        });
    }

    private int drop(int col, int who) {
        for (int y = H - 1; y >= 0; y--)
            if (g[y][col] == 0) {
                g[y][col] = who;
                return y;
            }
        return -1;
    }

    // оценка всех четвёрок; 100000 означает победу
    private int score(int who) {
        int total = 0;
        int[][] dirs = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++)
                for (int[] d : dirs) {
                    int ex = x + d[0] * 3, ey = y + d[1] * 3;
                    if (ex >= W || ey < 0 || ey >= H) continue;
                    int mine = 0, other = 0;
                    for (int i = 0; i < 4; i++) {
                        int v = g[y + d[1] * i][x + d[0] * i];
                        if (v == who) mine++;
                        else if (v != 0) other++;
                    }
                    if (mine == 4) return 100000;
                    if (other == 4) return -100000;
                    if (other == 0) total += mine * mine;
                    if (mine == 0) total -= other * other;
                }
        return total;
    }

    private int search(int who, int depth, int alpha, int beta) {
        boolean moved = false;
        for (int col : ORDER) {
            int row = drop(col, who);
            if (row < 0) continue;
            moved = true;
            int v = score(who);
            if (v >= 100000) v += depth;
            else if (depth > 1) v = -search(3 - who, depth - 1, -beta, -alpha);
            g[row][col] = 0;
            if (v > alpha) alpha = v;
            if (alpha >= beta) break;
        }
        return moved ? alpha : 0;
    }

    private void botMove() {
        int depth = new int[]{1, 3, 6}[Difficulty.level];
        int bestCol = -1, best = Integer.MIN_VALUE;
        for (int col : ORDER) {
            int row = drop(col, 2);
            if (row < 0) continue;
            int v = score(2);
            if (v < 100000 && depth > 1) v = -search(1, depth - 1, -1000000, 1000000);
            g[row][col] = 0;
            if (v > best) {
                best = v;
                bestCol = col;
            }
        }
        drop(bestCol, 2);
        moves++;
        if (score(2) >= 100000) winner = 2;
    }

    private int size() {
        return Math.min(28, (height - 60) / H);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (winner != 0 || moves == W * H) {
            client.setScreen(new FourScreen(parent));
            return true;
        }
        int s = size();
        double x = click.x() - (width / 2 - W * s / 2), y = click.y() - 30;
        if (x >= 0 && y >= 0 && x < W * s && y < H * s && drop((int) x / s, 1) >= 0) {
            moves++;
            if (score(1) >= 100000) {
                winner = 1;
                Difficulty.raise();
            } else if (moves < W * H) {
                botMove();
            }
        }
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int s = size(), ox = width / 2 - W * s / 2;
        ctx.fill(ox, 30, ox + W * s, 30 + H * s, 0xFF2244AA);
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++)
                ctx.fill(ox + x * s + 3, 33 + y * s, ox + (x + 1) * s - 3, 27 + (y + 1) * s,
                        g[y][x] == 1 ? 0xFFFFDD33 : g[y][x] == 2 ? 0xFFEE3355 : 0xFF111122);
        center(ctx, winner == 1 ? "Победа! Клик — заново" : winner == 2 ? "Бот выиграл. Клик — заново"
                : moves == W * H ? "Ничья. Клик — заново" : "Твои фишки жёлтые", height - 16);
    }
}
