package org.holy.animlib.api.effects;

import org.holy.animlib.api.text.TextEffectContext;
import org.holy.animlib.api.text.TextRenderState;

/** Applies an existing effect using a different text unit. */
public final class ScopedAnimEffect implements AnimEffect {
    private final AnimEffect delegate;
    private final EffectScope scope;

    public ScopedAnimEffect(AnimEffect delegate, EffectScope scope) {
        if (delegate == null || scope == null) {
            throw new IllegalArgumentException("Effect and scope cannot be null.");
        }
        this.delegate = delegate;
        this.scope = scope;
    }

    @Override
    public void apply(TextRenderState state, TextEffectContext context) {
        delegate.apply(state, context);
    }

    @Override
    public EffectScope scope() {
        return scope;
    }
}
