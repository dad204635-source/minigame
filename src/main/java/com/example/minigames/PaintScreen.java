package com.example.minigames;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

class PaintScreen extends BaseScreen {
    private static final int W = 192, H = 144, MAX_LAYERS = 5;
    private static final int[] PRESETS = {0xFF000000, 0xFFFFFFFF, 0xFFEE3333, 0xFFFF9900,
        0xFFEEEE00, 0xFF33CC33, 0xFF00CCEE, 0xFF3366FF, 0xFFAA44DD, 0xFF8B5A2B};

    private static class Layer {
        final String name;
        final int[] pixels = new int[W * H]; // 0 = прозрачный
        boolean visible = true;
        Layer(String name) { this.name = name; }
    }
    private record Undo(Layer layer, int[] pixels) {}

    // всё статическое: рисунок живёт, пока игра запущена
    private static final List<Layer> layers = new ArrayList<>();
    private static final ArrayDeque<Undo> history = new ArrayDeque<>();
    private static int current, created, radius = 2;
    private static float hue = 0, sat = 0, val = 0;
    static {
        addLayer();
    }

    private enum Drag { NONE, BRUSH, LINE, SV, HUE }
    private Drag drag = Drag.NONE;
    private int startX, startY, lastX, lastY;
    private boolean eraser, lineMode;
    private String message = "";

    PaintScreen(Screen parent) {
        super("Рисование", parent);
    }

    private static void addLayer() {
        if (layers.size() >= MAX_LAYERS) return;
        layers.add(new Layer("Слой " + ++created));
        current = layers.size() - 1;
    }

    private void removeLayer() {
        if (layers.size() == 1) return;
        Layer gone = layers.remove(current);
        history.removeIf(u -> u.layer == gone);
        current = Math.min(current, layers.size() - 1);
    }

    private void moveLayer(int dir) {
        int to = current + dir;
        if (to < 0 || to >= layers.size()) return;
        java.util.Collections.swap(layers, current, to);
        current = to;
    }

    private void remember() {
        Layer l = layers.get(current);
        history.push(new Undo(l, l.pixels.clone()));
        if (history.size() > 30) history.removeLast();
    }

    private void undo() {
        Undo u = history.poll();
        if (u != null) System.arraycopy(u.pixels, 0, u.layer.pixels, 0, W * H);
    }

    @Override
    protected void init() {
        super.init();
        addDrawableChild(new SliderWidget(6, 156, 88, 20, Text.empty(), (radius) / 15.0) {
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Text.literal("Кисть: " + (radius * 2 + 1)));
            }
            @Override protected void applyValue() {
                radius = (int) Math.round(value * 15);
            }
        });
        button("Ластик", 6, 179, 43, () -> { eraser = !eraser; });
        button("Линия", 51, 179, 43, () -> { lineMode = !lineMode; });
        button("Отмена", 6, 202, 43, this::undo);
        button("Стереть", 51, 202, 43, () -> {
            remember();
            Arrays.fill(layers.get(current).pixels, 0);
        });
        int x = width - 94;
        button("+ слой", x, 134, 43, PaintScreen::addLayer);
        button("- слой", x + 45, 134, 43, this::removeLayer);
        button("Выше", x, 157, 43, () -> moveLayer(1));
        button("Ниже", x + 45, 157, 43, () -> moveLayer(-1));
        button("Сохранить", x, 180, 88, this::save);
    }

    private static int hsv(float h, float s, float v) {
        return 0xFF000000 | java.awt.Color.HSBtoRGB(h, s, v);
    }

    private float scale() {
        return Math.max(0.5f, Math.min((width - 208) / (float) W, (height - 40) / (float) H));
    }

    private float left() {
        return width / 2f - W * scale() / 2;
    }

    private int canvasX(double mx) { return (int) Math.floor((mx - left()) / scale()); }
    private int canvasY(double my) { return (int) Math.floor((my - 28) / scale()); }

    private void dot(int cx, int cy) {
        int[] p = layers.get(current).pixels;
        int color = eraser ? 0 : hsv(hue, sat, val);
        for (int y = -radius; y <= radius; y++)
            for (int x = -radius; x <= radius; x++) {
                int px = cx + x, py = cy + y;
                if (x * x + y * y <= radius * radius + radius && px >= 0 && py >= 0 && px < W && py < H)
                    p[py * W + px] = color;
            }
    }

    private void line(int x0, int y0, int x1, int y1) {
        int steps = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)));
        for (int i = 0; i <= steps; i++)
            dot(x0 + Math.round((x1 - x0) * i / (float) steps), y0 + Math.round((y1 - y0) * i / (float) steps));
    }

    private void pick(double mx, double my) {
        if (drag == Drag.SV) {
            sat = (float) Math.max(0, Math.min(1, (mx - 6) / 87));
            val = 1 - (float) Math.max(0, Math.min(1, (my - 30) / 59));
        } else {
            hue = (float) Math.max(0, Math.min(0.999, (mx - 6) / 88));
        }
        eraser = false;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        drag = Drag.NONE;
        if (mx >= 6 && mx < 94 && my >= 30 && my < 90) {
            drag = Drag.SV;
            pick(mx, my);
            return true;
        }
        if (mx >= 6 && mx < 94 && my >= 94 && my < 104) {
            drag = Drag.HUE;
            pick(mx, my);
            return true;
        }
        if (mx >= 6 && mx < 96 && my >= 122 && my < 152) {
            int i = (int) (my - 122) / 15 * 5 + (int) (mx - 6) / 18;
            if (i < PRESETS.length) {
                float[] c = java.awt.Color.RGBtoHSB((PRESETS[i] >> 16) & 255, (PRESETS[i] >> 8) & 255, PRESETS[i] & 255, null);
                hue = c[0];
                sat = c[1];
                val = c[2];
                eraser = false;
            }
            return true;
        }
        int lx = width - 94;
        if (mx >= lx && mx < lx + 88 && my >= 30 && my < 30 + layers.size() * 20) {
            // верхняя строка списка — верхний слой
            int i = layers.size() - 1 - (int) (my - 30) / 20;
            if (mx < lx + 18) layers.get(i).visible = !layers.get(i).visible;
            else current = i;
            return true;
        }
        int x = canvasX(mx), y = canvasY(my);
        if (x >= 0 && y >= 0 && x < W && y < H) {
            if (!layers.get(current).visible) {
                message = "Слой скрыт";
                return true;
            }
            message = "";
            remember();
            startX = lastX = x;
            startY = lastY = y;
            drag = lineMode ? Drag.LINE : Drag.BRUSH;
            if (!lineMode) dot(x, y);
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        double mx = click.x(), my = click.y();
        if (drag == Drag.SV || drag == Drag.HUE) {
            pick(mx, my);
        } else if (drag == Drag.BRUSH) {
            int x = canvasX(mx), y = canvasY(my);
            line(lastX, lastY, x, y);
            lastX = x;
            lastY = y;
        } else if (drag != Drag.LINE) {
            return super.mouseDragged(click, offsetX, offsetY);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (drag == Drag.LINE) line(startX, startY, canvasX(click.x()), canvasY(click.y()));
        drag = Drag.NONE;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_Z) {
            undo();
            return true;
        }
        return super.keyPressed(input);
    }

    private int[] merged() {
        int[] out = new int[W * H];
        Arrays.fill(out, 0xFFFFFFFF);
        for (Layer l : layers)
            if (l.visible)
                for (int i = 0; i < out.length; i++)
                    if (l.pixels[i] != 0) out[i] = l.pixels[i];
        return out;
    }

    private void save() {
        try (NativeImage image = new NativeImage(W, H, false)) {
            int[] out = merged();
            for (int i = 0; i < out.length; i++) image.setColorArgb(i % W, i / W, out[i]);
            Path dir = FabricLoader.getInstance().getGameDir().resolve("paintings");
            Files.createDirectories(dir);
            image.writeTo(dir.resolve("art-" + System.currentTimeMillis() + ".png"));
            message = "Сохранено в paintings";
        } catch (IOException e) {
            message = "Не удалось сохранить";
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        // холст
        int[] out = merged();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(left(), 28);
        ctx.getMatrices().scale(scale(), scale());
        for (int y = 0; y < H; y++) {
            int start = 0;
            for (int x = 1; x <= W; x++)
                if (x == W || out[y * W + x] != out[y * W + start]) {
                    ctx.fill(start, y, x, y + 1, out[y * W + start]);
                    start = x;
                }
        }
        int cx = canvasX(mx), cy = canvasY(my);
        if (cx >= 0 && cy >= 0 && cx < W && cy < H) {
            // контур кисти
            for (int a = 0; a < 360; a += 10) {
                int px = cx + (int) Math.round(Math.cos(Math.toRadians(a)) * (radius + 1));
                int py = cy + (int) Math.round(Math.sin(Math.toRadians(a)) * (radius + 1));
                if (px >= 0 && py >= 0 && px < W && py < H) ctx.fill(px, py, px + 1, py + 1, 0xAA777777);
            }
        }
        if (drag == Drag.LINE) {
            int steps = Math.max(1, Math.max(Math.abs(cx - startX), Math.abs(cy - startY)));
            for (int i = 0; i <= steps; i++) {
                int px = startX + (cx - startX) * i / steps, py = startY + (cy - startY) * i / steps;
                if (px >= 0 && py >= 0 && px < W && py < H) ctx.fill(px, py, px + 1, py + 1, 0xFF888888);
            }
        }
        ctx.getMatrices().popMatrix();
        // палитра: квадрат насыщенности/яркости и полоса оттенка
        for (int x = 0; x < 44; x++)
            for (int y = 0; y < 30; y++)
                ctx.fill(6 + x * 2, 30 + y * 2, 8 + x * 2, 32 + y * 2, hsv(hue, x / 43f, 1 - y / 29f));
        for (int x = 0; x < 88; x++) ctx.fill(6 + x, 94, 7 + x, 104, hsv(x / 88f, 1, 1));
        int mxs = 6 + (int) (sat * 87), mys = 30 + (int) ((1 - val) * 59);
        ctx.fill(mxs - 2, mys - 2, mxs + 3, mys + 3, val > 0.5f ? 0xFF000000 : 0xFFFFFFFF);
        ctx.fill(mxs - 1, mys - 1, mxs + 2, mys + 2, hsv(hue, sat, val));
        ctx.fill(5 + (int) (hue * 88), 92, 8 + (int) (hue * 88), 106, 0xFFFFFFFF);
        ctx.fill(6, 108, 26, 119, hsv(hue, sat, val));
        String tool = eraser ? "ластик" : String.format("#%06X", hsv(hue, sat, val) & 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, tool + (lineMode ? " /" : ""), 30, 110, 0xFFFFFFFF);
        for (int i = 0; i < PRESETS.length; i++) {
            int x = 6 + i % 5 * 18, y = 122 + i / 5 * 15;
            ctx.fill(x, y, x + 16, y + 13, PRESETS[i]);
        }
        // слои
        int lx = width - 94;
        for (int row = 0; row < layers.size(); row++) {
            int i = layers.size() - 1 - row, y = 30 + row * 20;
            Layer l = layers.get(i);
            ctx.fill(lx, y, lx + 88, y + 18, i == current ? 0xFF3A66AA : 0xFF333333);
            ctx.fill(lx + 5, y + 5, lx + 13, y + 13, l.visible ? 0xFF55FF55 : 0xFF777777);
            ctx.drawTextWithShadow(textRenderer, l.name, lx + 20, y + 5, 0xFFFFFFFF);
        }
        ctx.drawTextWithShadow(textRenderer, message, 72, 12, 0xFF55FF55);
    }
}
