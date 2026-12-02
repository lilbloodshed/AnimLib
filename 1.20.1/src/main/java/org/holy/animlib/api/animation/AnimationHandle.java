package org.holy.animlib.api.animation;

public interface AnimationHandle {
    void pause();

    void resume();

    void cancel();

    void reset();

    boolean isPaused();

    boolean isFinished();

    boolean isCancelled();

    boolean isRunning();
}
