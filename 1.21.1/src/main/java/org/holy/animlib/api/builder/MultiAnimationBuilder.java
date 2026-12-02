package org.holy.animlib.api.builder;

import org.holy.animlib.api.animation.AnimationHandle;
import org.holy.animlib.api.animation.ValuesConsumer;
import org.holy.animlib.runtime.animation.AnimMode;
import org.holy.animlib.runtime.animation.AnimatedValue;
import org.holy.animlib.runtime.animation.AnimationHandleImpl;
import org.holy.animlib.runtime.animation.MultiAnimatedValue;
import org.holy.animlib.runtime.animation.animation.Easing;
import org.holy.animlib.runtime.animator.ScreenAnimator;

import java.util.function.Function;

/** Builds one timeline that interpolates a caller-selected number of values together */
public class MultiAnimationBuilder {
    private final ScreenAnimator animator;
    private final int valueCount;
    private float[] from;
    private float[] to;
    private float duration = 1f;
    private float delay;
    private int repeatCount = 1;
    private AnimMode mode = AnimMode.ONCE;
    private Function<Float, Float> easing = Easing::linear;
    private ValuesConsumer setter;

    public MultiAnimationBuilder(ScreenAnimator animator, int valueCount) {
        if (valueCount < 1) {
            throw new IllegalArgumentException("MultiAnimationBuilder: valueCount must be at least 1");
        }
        this.animator = animator;
        this.valueCount = valueCount;
    }

    public MultiAnimationBuilder from(float... values) {
        from = copyValues("from", values);
        return this;
    }

    public MultiAnimationBuilder to(float... values) {
        to = copyValues("to", values);
        return this;
    }

    public MultiAnimationBuilder duration(float seconds) {
        duration = Math.max(0f, seconds);
        return this;
    }

    public MultiAnimationBuilder delay(float seconds) {
        delay = Math.max(0f, seconds);
        return this;
    }

    public MultiAnimationBuilder loop() { mode = AnimMode.LOOP; return this; }

    public MultiAnimationBuilder pingPong() { mode = AnimMode.PING_PONG; return this; }

    public MultiAnimationBuilder repeat(int count) { repeatCount = count; return this; }

    public MultiAnimationBuilder easeInOut() { return easing(Easing::easeInOut); }

    public MultiAnimationBuilder easeIn() { return easing(Easing::easeIn); }

    public MultiAnimationBuilder easeOut() { return easing(Easing::easeOut); }

    public MultiAnimationBuilder sineIn() { return easing(Easing::sineIn); }

    public MultiAnimationBuilder sineOut() { return easing(Easing::sineOut); }

    public MultiAnimationBuilder sineInOut() { return easing(Easing::sineInOut); }

    public MultiAnimationBuilder quadIn() { return easing(Easing::quadIn); }

    public MultiAnimationBuilder quadOut() { return easing(Easing::quadOut); }

    public MultiAnimationBuilder quadInOut() { return easing(Easing::quadInOut); }

    public MultiAnimationBuilder cubicIn() { return easing(Easing::cubicIn); }

    public MultiAnimationBuilder cubicOut() { return easing(Easing::cubicOut); }

    public MultiAnimationBuilder cubicInOut() { return easing(Easing::cubicInOut); }

    public MultiAnimationBuilder backIn() { return easing(Easing::backIn); }

    public MultiAnimationBuilder backOut() { return easing(Easing::backOut); }

    public MultiAnimationBuilder elasticOut() { return easing(Easing::elasticOut); }

    public MultiAnimationBuilder bounceIn() { return easing(Easing::bounceIn); }

    public MultiAnimationBuilder bounceOut() { return easing(Easing::bounceOut); }

    public MultiAnimationBuilder easing(Function<Float, Float> easing) {
        this.easing = easing == null ? Easing::linear : easing;
        return this;
    }

    public MultiAnimationBuilder bind(ValuesConsumer setter) {
        this.setter = setter;
        return this;
    }

    /** Starts the animation. mirrors the existing void AnimationBuilder#start() API */
    public void start() {
        createValue();
    }

    /** Starts the animation and returns a handle for controlling it later */
    public AnimationHandle startHandle() {
        return new AnimationHandleImpl(animator, createValue());
    }

    AnimationHandle startHandleWithAdditionalDelay(float additionalDelay) {
        AnimatedValue value = createValue();
        value.getAnimation().setDelay(delay + Math.max(0f, additionalDelay));
        return new AnimationHandleImpl(animator, value);
    }

    private AnimatedValue createValue() {
        if (from == null || to == null) {
            throw new IllegalStateException("MultiAnimationBuilder.from(...) and to(...) must be called before start()");
        }
        if (setter == null) {
            throw new IllegalStateException("MultiAnimationBuilder.bind(...) must be called before start()");
        }

        AnimatedValue value = new MultiAnimatedValue(from, to, duration, mode, easing, setter);
        value.getAnimation().setRepeatCount(repeatCount);
        value.getAnimation().setDelay(delay);
        animator.add(value);
        
        return value;
    }

    private float[] copyValues(String name, float[] values) {
        if (values == null || values.length != valueCount) {
            throw new IllegalArgumentException(name + " requires exactly " + valueCount + " values.");
        }
        return values.clone();
    }
}
