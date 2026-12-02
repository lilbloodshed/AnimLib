package org.holy.animlib.runtime.animation;

public class Animation {
    private final float duration;
    private float time;
    private boolean forward = true;
    private final AnimMode mode;
    private boolean finished = false;
    private boolean paused = false;
    private boolean cancelled = false;
    private float delay;
    private float delayRemaining;
    private int repeatCount = 1;
    private int currentRepeat = 0;

    public Animation(float duration, AnimMode mode) {
        this.duration = Math.max(0f, duration);
        this.mode = mode;
    }

    public void update(float delta) {
        if (finished || paused || cancelled) return;

        if (delayRemaining > 0f) {
            delayRemaining -= delta;
            if (delayRemaining > 0f) {
                return;
            }
            delta = -delayRemaining;
            delayRemaining = 0f;
        }

        if (forward) {
            time += delta;
        } else {
            time -= delta;
        }
        if (time >= duration || time <= 0) {
            switch (mode) {
                case ONCE -> {
                    currentRepeat++;

                    if (currentRepeat >= repeatCount) {
                        time = duration;
                        finished = true;
                    } else {
                        time = 0;
                    }
                }
                case LOOP -> {
                    time = 0;
                }
                case PING_PONG -> {
                    if (!forward) {
                        currentRepeat++;

                        if (currentRepeat >= repeatCount) {
                            finished = true;
                            time = 0;
                            return;
                        }
                    }

                    forward = !forward;
                    time = Math.max(0, Math.min(time, duration));
                }
            }
        }
    }

    public float getProgress() {
        if (duration == 0) {
            return 1f;
        }
        return Math.max(0f, Math.min(1f, time / duration));
    }

    public boolean isFinished() {
        return finished;
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        if (!finished && !cancelled) {
            paused = false;
        }
    }

    public boolean isPaused() {
        return paused;
    }

    public void cancel() {
        cancelled = true;
        paused = false;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public boolean isRunning() {
        return !finished && !paused && !cancelled;
    }

    public void setRepeatCount(int count) {
        this.repeatCount = Math.max(1, count);
    }

    public void setDelay(float seconds) {
        delay = Math.max(0f, seconds);
        delayRemaining = delay;
    }

    public float getDelay() {
        return delay;
    }

    public float getDuration() {
        return duration;
    }

    public void reset() {
        time = 0f;
        finished = false;
        paused = false;
        cancelled = false;
        delayRemaining = delay;
        forward = true;
        currentRepeat = 0;
    }
}
