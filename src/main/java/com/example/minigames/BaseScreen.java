package com.example.minigames;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

abstract class BaseScreen extends Screen {
    protected final Screen parent;

    BaseScreen(String title, Screen parent) {
        super(Text.literal(title));
        this.parent = parent;
    }

    protected void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        button("Назад", 6, 6, 60, this::close);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFFFF);
    }

    protected void center(DrawContext ctx, String s, int y) {
        ctx.drawCenteredTextWithShadow(textRenderer, s, width / 2, y, 0xFFFFFF55);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
