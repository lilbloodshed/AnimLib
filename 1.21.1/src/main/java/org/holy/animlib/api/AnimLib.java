package org.holy.animlib.api;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.holy.animlib.api.builder.AnimationBuilder;
import org.holy.animlib.api.builder.MultiAnimationBuilder;
import org.holy.animlib.api.builder.SequenceBuilder;
import org.holy.animlib.api.builder.StaggerBuilder;
import org.holy.animlib.api.effects.AnimEffect;
import org.holy.animlib.api.effects.EffectScope;
import org.holy.animlib.api.text.TextEffectContext;
import org.holy.animlib.api.text.TextRenderState;
import org.holy.animlib.core.Time;
import org.holy.animlib.core.registry.AnimatorRegistry;
import org.holy.animlib.runtime.animator.ScreenAnimator;

import java.util.ArrayList;
import java.util.List;

/**
 * Small facade for screen-bound animations.
 * Keep calls to this class in the screen that owns the animation
 * That makes cleanup predictable when Minecraft closes or rebuilds the screen
 */
public final class AnimLib {
    private static final long TEXT_EFFECT_START_NANOS = System.nanoTime();

    private AnimLib() {
    }

    public static AnimationBuilder animate(Screen screen) {
        return new AnimationBuilder(AnimatorRegistry.get(screen));
    }

    /**
     * Creates one synchronized animation for {@code valueCount} float values.
     * The existing animate(Screen) overload remains available for one value
     * @param screen
     * @param valueCount
     */
    public static MultiAnimationBuilder animate(Screen screen, int valueCount) {
        return new MultiAnimationBuilder(AnimatorRegistry.get(screen), valueCount);
    }

    /**
     * Builds animations that start one after another
     * @param screen
     */
    public static SequenceBuilder sequence(Screen screen) {
        return new SequenceBuilder(AnimatorRegistry.get(screen));
    }

    /**
     * Builds animations with an increasing delay between consecutive items
     * @param screen
     * @param items
     * @param interval
     */
    public static <T> StaggerBuilder<T> stagger(Screen screen, Iterable<T> items, float interval) {
        return new StaggerBuilder<>(AnimatorRegistry.get(screen), items, interval);
    }

    public static ScreenAnimator animator(Screen screen) {
        return AnimatorRegistry.get(screen);
    }

    /**
     * Tick animations for this screen. Call once from render before drawing animated text or textures
     * @param screen
     */
    public static void update(Screen screen) {
        Time.update();
        AnimatorRegistry.get(screen).tick(Time.getDelta());
    }

    /**
     * Drop screen-bound animation state. Usually called from Screen#removed()
     * @param screen
     */
    public static void clear(Screen screen) {
        AnimatorRegistry.remove(screen);
    }

    public static void drawText(GuiGraphics graphics, Font font, Component text, int x, int y, int color, boolean shadow, AnimEffect... effects) {
        drawTextBlock(graphics, font, text, x, y, color, shadow, 0, effects);
    }

    public static void drawText(GuiGraphics graphics, Font font, String text, int x, int y, int color, boolean shadow, AnimEffect... effects) {
        drawTextBlock(graphics, font, Component.literal(text), x, y, color, shadow, 0, effects);
    }

    public static void drawTextBlock(GuiGraphics graphics, Font font, Component text, int x, int y, int color, boolean shadow, int lineSpacing, AnimEffect... effects) {
        drawStyledText(graphics, font, text.getVisualOrderText(), text.getString(), x, y, color, shadow, lineSpacing, effects);
    }

    public static void drawTextBlock(GuiGraphics graphics, Font font, String text, int x, int y, int color, boolean shadow, int lineSpacing, AnimEffect... effects) {
        drawTextBlock(graphics, font, Component.literal(text), x, y, color, shadow, lineSpacing, effects);
    }

    public static void drawCenteredText(GuiGraphics graphics, Font font, Component text, int centerX, int y, int color, boolean shadow, AnimEffect... effects) {
        drawText(graphics, font, text, centerX - font.width(text) / 2, y, color, shadow, effects);
    }

    public static void drawCenteredText(GuiGraphics graphics, Font font, String text, int centerX, int y, int color, boolean shadow, AnimEffect... effects) {
        drawText(graphics, font, text, centerX - font.width(text) / 2, y, color, shadow, effects);
    }

    private static void drawStyledText(GuiGraphics graphics, Font font, FormattedCharSequence text, String plainText, int x, int y, int color,
                                       boolean shadow, int lineSpacing, AnimEffect... effects) {
        TextLayout layout = createLayout(text, font);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0f);

        float time = effectTime();

        for (TextGlyph glyph : layout.glyphs) {
            TextRenderState state = new TextRenderState(glyph.x, glyph.lineIndex * (font.lineHeight + lineSpacing), color);

            if (effects != null) {
                for (AnimEffect effect : effects) {
                    if (effect != null) {
                        effect.apply(state, layout.contextFor(plainText, glyph, effect.scope(), time));
                    }
                }
            }

            drawGlyph(graphics, font, glyph, state, shadow);
        }

        pose.popPose();
    }

    public static void blit(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, AnimEffect... effects) {
        blit(graphics, texture, x, y, 0, 0, width, height, width, height, effects);
    }

    public static void blit(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, AnimEffect... effects) {
        if (effects == null || effects.length == 0) {
            graphics.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
            return;
        }

        TextRenderState state = new TextRenderState(0f, 0f, 0xFFFFFF);
        TextEffectContext context = new TextEffectContext("texture", 0, 1, effectTime());

        for (AnimEffect effect : effects) {
            if (effect != null) {
                effect.apply(state, context);
            }
        }

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + state.getX() + width / 2f, y + state.getY() + height / 2f, 0f);
        pose.mulPose(Axis.ZP.rotationDegrees(state.getRotationDegrees()));
        pose.scale(state.getScale(), state.getScale(), 1f);
        pose.translate(-width / 2f, -height / 2f, 0f);

        int tint = state.getColor();
        graphics.setColor(((tint >> 16) & 0xFF) / 255f, ((tint >> 8) & 0xFF) / 255f, (tint & 0xFF) / 255f, state.getAlpha());
        graphics.blit(texture, 0, 0, u, v, width, height, textureWidth, textureHeight);
        graphics.setColor(1f, 1f, 1f, 1f);

        pose.popPose();
    }

    private static void drawGlyph(GuiGraphics graphics, Font font, TextGlyph glyph, TextRenderState state, boolean shadow) {
        // Font#drawInBatch treats a color with alpha 0 as an opaque RGB color.
        // Do not submit fully hidden glyphs at all; this is required by reveal
        // effects such as typewriter and dissolve.
        if (state.getAlpha() <= 0f) {
            return;
        }

        PoseStack pose = graphics.pose();
        float glyphWidth = font.width(glyph.component);

        pose.pushPose();
        pose.translate(state.getX() + glyphWidth / 2f, state.getY() + font.lineHeight / 2f, 0f);
        pose.mulPose(Axis.ZP.rotationDegrees(state.getRotationDegrees()));
        pose.scale(state.getScale(), state.getScale(), 1f);
        pose.translate(-glyphWidth / 2f, -font.lineHeight / 2f, 0f);
        Component component = glyph.component;
        if (state.isColorModified()) {
            component = Component.literal(glyph.text).withStyle(glyph.style.withColor(state.getColor() & 0x00FFFFFF));
        }
        graphics.drawString(font, component, 0, 0, colorWithAlpha(state), shadow);
        pose.popPose();
    }

    private static int colorWithAlpha(TextRenderState state) {
        int alpha = Math.round(Math.max(0f, Math.min(1f, state.getAlpha())) * 255f);
        // Minecraft treats alpha values 1-3 as an omitted alpha channel and
        // upgrades them to opaque. Keep any visible glyph above that threshold.
        if (alpha > 0 && alpha < 4) {
            alpha = 4;
        }
        return (alpha << 24) | (state.getColor() & 0x00FFFFFF);
    }

    private static float effectTime() {
        return (System.nanoTime() - TEXT_EFFECT_START_NANOS) / 1_000_000_000f;
    }

    private static TextLayout createLayout(FormattedCharSequence text, Font font) {
        List<RawGlyph> rawGlyphs = new ArrayList<>();
        text.accept((index, style, codePoint) -> {
            rawGlyphs.add(new RawGlyph(new String(Character.toChars(codePoint)), style, codePoint));
            return true;
        });

        List<TextGlyph> glyphs = new ArrayList<>();
        List<Integer> lineCodePoints = new ArrayList<>();
        lineCodePoints.add(0);
        int lineIndex = 0;
        int glyphIndex = 0;
        int wordIndex = -1;
        int wordCodePoint = 0;
        boolean insideWord = false;
        float cursorX = 0f;
        int firstCodePoint = 0;

        for (RawGlyph raw : rawGlyphs) {
            if (raw.codePoint == '\r') {
                continue;
            }
            if (raw.codePoint == '\n') {
                lineIndex++;
                lineCodePoints.add(0);
                cursorX = 0f;
                insideWord = false;
                continue;
            }

            if (firstCodePoint == 0) {
                firstCodePoint = raw.codePoint;
            }
            if (lineCodePoints.get(lineIndex) == 0) {
                lineCodePoints.set(lineIndex, raw.codePoint);
            }
            if (Character.isWhitespace(raw.codePoint)) {
                insideWord = false;
            } else if (!insideWord) {
                wordIndex++;
                wordCodePoint = raw.codePoint;
                insideWord = true;
            }

            int glyphWordIndex = Math.max(0, wordIndex);
            int glyphWordCodePoint = wordIndex < 0 ? raw.codePoint : wordCodePoint;
            Component component = Component.literal(raw.text).withStyle(raw.style);
            TextGlyph glyph = new TextGlyph(raw.text, raw.style, component, raw.codePoint, glyphIndex++, lineIndex,
                    glyphWordIndex, glyphWordCodePoint, cursorX);
            glyphs.add(glyph);
            cursorX += font.width(component);
        }

        return new TextLayout(glyphs, Math.max(1, wordIndex + 1), lineCodePoints, firstCodePoint);
    }

    private record RawGlyph(String text, Style style, int codePoint) {
    }

    private record TextGlyph(String text, Style style, Component component, int codePoint, int glyphIndex,
                             int lineIndex, int wordIndex, int wordCodePoint, float x) {
    }

    private record TextLayout(List<TextGlyph> glyphs, int wordCount, List<Integer> lineCodePoints, int firstCodePoint) {
        private TextEffectContext contextFor(String text, TextGlyph glyph, EffectScope scope, float time) {
            return switch (scope) {
                case WORD -> new TextEffectContext(text, glyph.wordCodePoint, glyph.wordIndex, wordCount, time);
                case LINE -> new TextEffectContext(text, lineCodePoints.get(glyph.lineIndex), glyph.lineIndex, lineCodePoints.size(), time);
                case BLOCK -> new TextEffectContext(text, firstCodePoint, 0, 1, time);
                case GLYPH -> new TextEffectContext(text, glyph.codePoint, glyph.glyphIndex, glyphs.size(), time);
            };
        }
    }
}
