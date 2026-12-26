package com.example.minigames;

import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

class PongScreen extends ActionScreen {
    private final Random random = new Random();
    private float x = 98, y = 73, vx = -90, vy = 40, me = 60, bot = 60;
    private int botScore;
    private boolean raised;

    PongScreen(Screen parent) {
        super("Пинг-понг", parent);
    }

    @Override protected ActionScreen fresh() { return new PongScreen(parent); }
    @Override protected String help() { return "Мышь вверх/вниз, до 7 очков. Клик — старт"; }

    @Override
    protected void update(float dt) {
        me = Math.max(0, Math.min(FH - 30, mouseFieldY - 15));
        bot += Math.max(-botSpeed() * dt, Math.min(botSpeed() * dt, y - 13 - bot));
        bot = Math.max(0, Math.min(FH - 30, bot));
        x += vx * dt;
        y += vy * dt;
        if (y < 0) vy = Math.abs(vy);
        if (y > FH - 4) vy = -Math.abs(vy);
        if (vx < 0 && x <= 10 && x >= 4 && y + 4 >= me && y <= me + 30) bounce(me);
        if (vx > 0 && x >= 186 && x <= 192 && y + 4 >= bot && y <= bot + 30) bounce(bot);
        if (x < -4) { botScore++; serve(90); }
        if (x > FW) { score++; serve(-90); }
        if (score == 7 || botScore == 7) over = true;
        if (score == 7 && !raised) {
            raised = true;
            Difficulty.raise();
        }
    }

    private float botSpeed() {
        // бот ускоряется вместе с твоим счётом
        return 55 + Difficulty.level * 30 + score * 4;
    }

    @Override
    protected void init() {
        super.init();
        button(Difficulty.name(), width - 76, 6, 70, () -> {
            Difficulty.next();
            client.setScreen(new PongScreen(parent));
        });
    }

    private void bounce(float paddle) {
        vx = -vx * 1.06f;
        vy = (y + 2 - paddle - 15) * 7;
    }

    private void serve(float speed) {
        x = 98;
        y = 73;
        vx = speed;
        vy = random.nextInt(101) - 50;
    }

    @Override
    protected void draw(DrawContext ctx) {
        for (int i = 2; i < FH; i += 10) ctx.fill(99, i, 101, i + 5, 0xFF444A66);
        rect(ctx, 6, me, 4, 30, 0xFF66EEFF);
        rect(ctx, 190, bot, 4, 30, 0xFFFF6688);
        rect(ctx, x, y, 4, 4, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, score + "   " + botScore, 100, 5, 0xFFFFFFFF);
    }
}
