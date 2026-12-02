package org.holy.animlib.runtime.animation;

import org.holy.animlib.api.animation.AnimationHandle;
import org.holy.animlib.runtime.animator.ScreenAnimator;

/** Internal implementation exposed through the AnimationHandle interface. */
public final class AnimationHandleImpl implements AnimationHandle {
    private final ScreenAnimator animator;
    private final AnimatedValue value;

    public AnimationHandleImpl(ScreenAnimator animator, AnimatedValue value) {
        this.animator = animator;
        this.value = value;
    }

    @Override
    public void pause() {
        value.getAnimation().pause();
    }

    @Override
    public void resume() {
        value.getAnimation().resume();
    }

    @Override
    public void cancel() {
        value.getAnimation().cancel();
        animator.remove(value);
    }

    @Override
    public void reset() {
        value.reset();
        animator.add(value);
    }

    @Override
    public boolean isPaused() {
        return value.getAnimation().isPaused();
    }

    @Override
    public boolean isFinished() {
        return value.isFinished();
    }

    @Override
    public boolean isCancelled() {
        return value.getAnimation().isCancelled();
    }

    @Override
    public boolean isRunning() {
        return value.getAnimation().isRunning();
    }
}
