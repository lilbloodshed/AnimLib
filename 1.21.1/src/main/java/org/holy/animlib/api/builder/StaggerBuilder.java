package org.holy.animlib.api.builder;

import org.holy.animlib.api.animation.AnimationHandle;
import org.holy.animlib.runtime.animator.ScreenAnimator;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class StaggerBuilder<T> {
    private final ScreenAnimator animator;
    private final List<T> items;
    private final float interval;

    public StaggerBuilder(ScreenAnimator animator, Iterable<T> items, float interval) {
        if (items == null) {
            throw new IllegalArgumentException("Stagger items cannot be null.");
        }
        this.animator = animator;
        this.items = new ArrayList<>();
        for (T item : items) {
            this.items.add(item);
        }
        this.interval = Math.max(0f, interval);
    }

    public List<AnimationHandle> start(BiConsumer<T, AnimationBuilder> configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("Stagger configuration cannot be null.");
        }

        List<AnimationHandle> handles = new ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            AnimationBuilder builder = new AnimationBuilder(animator);
            configuration.accept(items.get(index), builder);
            handles.add(builder.startHandleWithAdditionalDelay(index * interval));
        }
        return handles;
    }
    
    public List<AnimationHandle> startMulti(int valueCount, BiConsumer<T, MultiAnimationBuilder> configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("Stagger configuration cannot be null.");
        }

        List<AnimationHandle> handles = new ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            MultiAnimationBuilder builder = new MultiAnimationBuilder(animator, valueCount);
            configuration.accept(items.get(index), builder);
            handles.add(builder.startHandleWithAdditionalDelay(index * interval));
        }
        return handles;
    }
}
