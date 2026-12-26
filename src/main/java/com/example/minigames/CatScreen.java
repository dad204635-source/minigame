package com.example.minigames;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class CatScreen extends BaseScreen {
    private static final int N = 11, FAR = 999;
    private final boolean[] wall = new boolean[N * N];
    private final Random random = new Random();
    private int cat = N * N / 2, from = N * N / 2, state; // state: 1 — победа, 2 — кот сбежал
    private long jumpStart;

    CatScreen(Screen parent) {
        super("Поймай кота", parent);
        int count = new int[]{15, 11, 7}[Difficulty.level];
        for (int n = 0; n < count; ) {
            int i = random.nextInt(N * N);
            if (i != cat && !wall[i]) {
                wall[i] = true;
                n++;
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        button(Difficulty.name(), width - 76, 6, 70, () -> {
            Difficulty.next();
            client.setScreen(new CatScreen(parent));
        });
    }

    // соседи на шестиугольном поле: нечётные ряды сдвинуты вправо
    private List<Integer> near(int i) {
        int x = i % N, y = i / N, shift = y % 2;
        int[][] all = {{x - 1, y}, {x + 1, y}, {x - 1 + shift, y - 1}, {x + shift, y - 1},
                {x - 1 + shift, y + 1}, {x + shift, y + 1}};
        List<Integer> out = new ArrayList<>();
        for (int[] c : all)
            if (c[0] >= 0 && c[1] >= 0 && c[0] < N && c[1] < N) out.add(c[1] * N + c[0]);
        return out;
    }

    private static boolean edge(int i) {
        return i % N == 0 || i % N == N - 1 || i / N == 0 || i / N == N - 1;
    }

    // расстояние от каждой клетки до ближайшего свободного края
    private int[] distances() {
        int[] d = new int[N * N];
        Arrays.fill(d, FAR);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < N * N; i++)
            if (edge(i) && !wall[i]) {
                d[i] = 0;
                queue.add(i);
            }
        while (!queue.isEmpty()) {
            int i = queue.poll();
            for (int j : near(i))
                if (!wall[j] && d[j] == FAR) {
                    d[j] = d[i] + 1;
                    queue.add(j);
                }
        }
        return d;
    }

    private void catMove() {
        List<Integer> free = near(cat);
        free.removeIf(i -> wall[i]);
        if (free.isEmpty()) {
            state = 1;
            Difficulty.raise();
            return;
        }
        int[] d = distances();
        List<Integer> best = new ArrayList<>();
        int min = FAR + 1;
        for (int i : free) {
            if (d[i] < min) {
                min = d[i];
                best.clear();
            }
            if (d[i] == min) best.add(i);
        }
        // на лёгких уровнях кот иногда прыгает наугад
        boolean silly = random.nextInt(100) < new int[]{40, 15, 0}[Difficulty.level];
        List<Integer> choice = silly ? free : best;
        from = cat;
        cat = choice.get(random.nextInt(choice.size()));
        jumpStart = System.currentTimeMillis();
        if (edge(cat)) state = 2;
    }

    private int size() {
        return Math.max(8, Math.min(18, (height - 60) / N));
    }

    private int cellX(int i) {
        int s = size();
        return width / 2 - (N * s + s / 2) / 2 + i % N * s + i / N % 2 * s / 2;
    }

    private int cellY(int i) {
        return 32 + i / N * size();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (state != 0) {
            client.setScreen(new CatScreen(parent));
            return true;
        }
        int s = size();
        for (int i = 0; i < N * N; i++) {
            double x = click.x() - cellX(i), y = click.y() - cellY(i);
            if (x >= 0 && y >= 0 && x < s && y < s && !wall[i] && i != cat) {
                wall[i] = true;
                catMove();
                break;
            }
        }
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int s = size();
        for (int i = 0; i < N * N; i++) {
            int x = cellX(i), y = cellY(i);
            ctx.fill(x + 1, y + 1, x + s - 1, y + s - 1, wall[i] ? 0xFF8B3A3A : edge(i) ? 0xFF4C8C5A : 0xFF3A6648);
        }
        // прыжок по дуге
        float t = Math.min(1f, (System.currentTimeMillis() - jumpStart) / 220f);
        int x = (int) (cellX(from) + (cellX(cat) - cellX(from)) * t);
        int y = (int) (cellY(from) + (cellY(cat) - cellY(from)) * t - Math.sin(t * Math.PI) * s);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(s / 16f, s / 16f);
        int fur = 0xFFFF9933;
        ctx.fill(2, 1, 5, 5, fur);      // уши
        ctx.fill(11, 1, 14, 5, fur);
        ctx.fill(2, 4, 14, 14, fur);    // голова
        ctx.fill(4, 7, 6, 9, 0xFF000000);
        ctx.fill(10, 7, 12, 9, 0xFF000000);
        ctx.fill(7, 10, 9, 12, 0xFFFF6688);
        ctx.getMatrices().popMatrix();
        center(ctx, state == 1 ? "Кот пойман! Клик — заново" : state == 2 ? "Кот сбежал! Клик — заново"
                : "Закрывай клетки, чтобы кот не дошёл до края", height - 16);
    }
}
