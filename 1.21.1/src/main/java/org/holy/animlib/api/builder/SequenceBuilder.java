package org.holy.animlib.api.builder;

import org.holy.animlib.api.animation.AnimationHandle;
import org.holy.animlib.runtime.animation.AnimationSequence;
import org.holy.animlib.runtime.animator.ScreenAnimator;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class SequenceBuilder {
    private final ScreenAnimator animator;
    private final List<Supplier<AnimationHandle>> steps = new ArrayList<>();

    public SequenceBuilder(ScreenAnimator animator) {
        this.animator = animator;
    }

    public SequenceBuilder then(Consumer<AnimationBuilder> configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("Sequence step cannot be null.");
        }
        steps.add(() -> {
            AnimationBuilder builder = new AnimationBuilder(animator);
            configuration.accept(builder);
            return builder.startHandle();
        });
        return this;
    }

    public SequenceBuilder then(int valueCount, Consumer<MultiAnimationBuilder> configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("Sequence step cannot be null.");
        }
        steps.add(() -> {
            MultiAnimationBuilder builder = new MultiAnimationBuilder(animator, valueCount);
            configuration.accept(builder);
            return builder.startHandle();
        });
        return this;
    }

    public void start() {
        animator.addSequence(new AnimationSequence(steps));
    }
}
