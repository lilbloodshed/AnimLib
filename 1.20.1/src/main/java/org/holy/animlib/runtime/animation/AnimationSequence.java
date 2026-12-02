package org.holy.animlib.runtime.animation;

import org.holy.animlib.api.animation.AnimationHandle;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Starts each step only after the preceding animation has completed or been cancelled. */
public final class AnimationSequence {
    private final List<Supplier<AnimationHandle>> steps;
    private int nextStep;
    private AnimationHandle current;
    private boolean finished;

    public AnimationSequence(List<Supplier<AnimationHandle>> steps) {
        this.steps = new ArrayList<>(steps);
    }

    public void tick() {
        if (finished) {
            return;
        }

        if (current != null && (current.isFinished() || current.isCancelled())) {
            current = null;
        }

        if (current == null) {
            if (nextStep >= steps.size()) {
                finished = true;
                return;
            }
            current = steps.get(nextStep++).get();
        }
    }

    public boolean isFinished() {
        return finished;
    }
}
