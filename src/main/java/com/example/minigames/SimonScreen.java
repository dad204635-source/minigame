package com.example.minigames;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class SimonScreen extends BaseScreen {
    private static final int[] DARK = {0xFF661111, 0xFF116611, 0xFF112266, 0xFF666611};
    private static final int[] LIGHT = {0xFFFF5555, 0xFF55FF55, 0xFF5588FF, 0xFFFFFF55};
    private static int best;
    private final List<Integer> sequence = new ArrayList<>();
    private final Random random = new Random();
    private int time, input, lit = -1, flash;
    private boolean showing, over;

    SimonScreen(Screen parent) {
        super("Саймон", parent);
        next();
    }

    private void next() {
        sequence.add(random.nextInt(4));
        showing = true;
        time = -15;
        input = 0;
    }

    @Override
    public void tick() {
        if (flash > 0) flash--;
        if (!showing) return;
        int step = Math.max(6, 16 - sequence.size()); // с каждым раундом быстрее
        if (++time < 0) return;
        if (time / step >= sequence.size()) {
            showing = false;
        } else if (time % step == 0) {
            lit = sequence.get(time / step);
            flash = step - 3;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (over) {
            client.setScreen(new SimonScreen(parent));
            return true;
        }
        double x = click.x() - (width / 2 - 70), y = click.y() - 34;
        if (showing || x < 0 || y < 0 || x >= 140 || y >= 140) return true;
        lit = (int) y / 70 * 2 + (int) x / 70;
        flash = 5;
        if (lit != sequence.get(input)) {
            over = true;
        } else if (++input == sequence.size()) {
            best = Math.max(best, sequence.size());
            next();
        }
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        for (int i = 0; i < 4; i++) {
            int x = width / 2 - 70 + i % 2 * 70, y = 34 + i / 2 * 70;
            ctx.fill(x + 2, y + 2, x + 68, y + 68, flash > 0 && lit == i ? LIGHT[i] : DARK[i]);
        }
        center(ctx, over ? "Ошибка! Рекорд: " + best + " (клик — заново)"
                : (showing ? "Запоминай" : "Повтори") + ", раунд " + sequence.size(), height - 16);
    }
}
