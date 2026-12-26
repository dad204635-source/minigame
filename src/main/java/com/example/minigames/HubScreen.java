package com.example.minigames;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class HubScreen extends BaseScreen {
    private static final int[] COLORS = {0xFF00DDDD, 0xFFEEEE00, 0xFFAA44DD, 0xFF33CC33, 0xFFEE3333};

    HubScreen(Screen parent) {
        super("★ Мини-игры ★", parent);
    }

    @Override
    protected void init() {
        super.init();
        int x = width / 2 - 155, y = Math.max(32, height / 2 - 75);
        button("▦ Тетрис", x + 0, y + 0, 100, () -> client.setScreen(new TetrisScreen(this)));
        button("~ Змейка", x + 105, y + 0, 100, () -> client.setScreen(new SnakeScreen(this)));
        button("# 2048", x + 210, y + 0, 100, () -> client.setScreen(new Game2048Screen(this)));
        button("✹ Сапёр", x + 0, y + 26, 100, () -> client.setScreen(new MinesScreen(this)));
        button("➤ Флаппи", x + 105, y + 26, 100, () -> client.setScreen(new FlappyScreen(this)));
        button("▬ Арканоид", x + 210, y + 26, 100, () -> client.setScreen(new ArkanoidScreen(this)));
        button("● Пинг-понг", x + 0, y + 52, 100, () -> client.setScreen(new PongScreen(this)));
        button("▲ Динозаврик", x + 105, y + 52, 100, () -> client.setScreen(new DinoScreen(this)));
        button("✦ Космос", x + 210, y + 52, 100, () -> client.setScreen(new SpaceScreen(this)));
        button("✕ Крестики", x + 0, y + 78, 100, () -> client.setScreen(new TicTacScreen(this)));
        button("♥ Найди пару", x + 105, y + 78, 100, () -> client.setScreen(new MemoryScreen(this)));
        button("◉ 4 в ряд", x + 210, y + 78, 100, () -> client.setScreen(new FourScreen(this)));
        button("♫ Саймон", x + 0, y + 104, 100, () -> client.setScreen(new SimonScreen(this)));
        button("✎ Рисование", x + 105, y + 104, 100, () -> client.setScreen(new PaintScreen(this)));
        button("▣ Пятнашки", x + 210, y + 104, 100, () -> client.setScreen(new FifteenScreen(this)));
        button("☻ Крот", x + 0, y + 130, 100, () -> client.setScreen(new MoleScreen(this)));
        button("▤ Лабиринт", x + 105, y + 130, 100, () -> client.setScreen(new MazeScreen(this)));
        button("☺ Поймай кота", x + 210, y + 130, 100, () -> client.setScreen(new CatScreen(this)));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long t = System.currentTimeMillis();
        // разноцветные кубики падают на фоне
        for (int i = 0; i < 30; i++) {
            int x = (i * 97 + 13) % Math.max(1, width);
            int y = (int) ((t / (20 + i % 5 * 6) + i * 53) % (height + 10)) - 10;
            ctx.fill(x, y, x + 6, y + 6, COLORS[i % COLORS.length] & 0x66FFFFFF);
        }
        super.render(ctx, mx, my, delta);
    }
}
