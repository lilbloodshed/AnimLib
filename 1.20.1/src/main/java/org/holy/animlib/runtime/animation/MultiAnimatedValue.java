package org.holy.animlib.runtime.animation;

import org.holy.animlib.api.animation.ValuesConsumer;

import java.util.function.Function;

/** One progress timeline that interpolates any number of float values together. */
public final class MultiAnimatedValue extends AnimatedValue {
    private final float[] from;
    private final float[] to;
    private final float[] values;
    private final ValuesConsumer setter;

    public MultiAnimatedValue(float[] from, float[] to, float duration, AnimMode mode,
                              Function<Float, Float> easing, ValuesConsumer setter) {
        super(0f, 1f, duration, mode, easing);
        this.from = from.clone();
        this.to = to.clone();
        this.values = new float[from.length];
        this.setter = setter;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        float progress = get();
        for (int i = 0; i < values.length; i++) {
            values[i] = from[i] + (to[i] - from[i]) * progress;
        }
        setter.accept(values);
    }
}
