package org.holy.animlib.api.animation;

@FunctionalInterface
public interface ValuesConsumer {
    void accept(float[] values);
}
