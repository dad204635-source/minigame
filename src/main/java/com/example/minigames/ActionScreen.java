package com.example.minigames;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

// Основа для плавных игр: поле 200x150, обновление по времени кадра
abstract class ActionScreen extends BaseScreen {
    protected static final int FW = 200, FH = 150;
    protected int score;
    protected boolean started, over;
    protected float mouseFieldX = FW / 2f, mouseFieldY = FH / 2f;
    private long last;

    ActionScreen(String title, Screen parent) {
        super(title, parent);
    }

    protected abstract void update(float dt);
    protected abstract void draw(DrawContext ctx);
    protected abstract ActionScreen fresh();
    protected abstract String help();
    protected void action() {}

    protected void rect(DrawContext ctx, float x, float y, int w, int h, int color) {
        ctx.fill((int) x, (int) y, (int) x + w, (int) y + h, color);
    }

    private void press() {
        if (over) client.setScreen(fresh());
        else {
            started = true;
            action();
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        press();
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_SPACE) {
            press();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        float s = Math.min((width - 20) / (float) FW, (height - 56) / (float) FH);
        float ox = width / 2f - FW * s / 2, oy = 28;
        mouseFieldX = (mx - ox) / s;
        mouseFieldY = (my - oy) / s;
        long now = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        if (started && !over) update(dt);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(ox, oy);
        ctx.getMatrices().scale(s, s);
        ctx.fill(0, 0, FW, FH, 0xFF10131F);
        draw(ctx);
        ctx.getMatrices().popMatrix();
        String text = over ? "Конец! Счёт: " + score + " (клик — заново)"
                : started ? "Счёт: " + score : help();
        center(ctx, text, height - 16);
    }
}
