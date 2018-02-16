package com.hgames.core.effect;

import com.hgames.core.gridelement.Attributes;

import squidpony.squidmath.IRNG;

/**
 * Temporary and lasting effects are treated a bit differently in
 * {@link Attributes}: temporary effects have a {@link Effect#tickTurn(IRNG)}
 * method that is called.
 * 
 * <p>
 * The implementation doesn't do assumptions on the implementing classes, except
 * that the addition of effects is type-invariant. I.e
 * {@link Attributes#getTemporaryEffect(EffectKind)} supposes that previous
 * effect of a kind are instances of {@link Effect},
 * {@link Attributes#addLastingEffect(EffectKind)} supposes that previous effect
 * of a kind are instances of {@link LastingEffect},
 * {@link Attributes#addToProtectionEffect(int)} supposes... etc.
 * </p>
 * 
 * @author smelC
 */
public enum EffectCategory {
	/**
	 * Effect whose duration is controlled externally and that do not stack.
	 * {@link ProtectionEffect} could likely be in there, but it's not for
	 * historical reasons. Attribute of this category should be added via
	 * {@link Attributes#addContextualEffect(ContextualEffect)}.
	 */
	CONTEXTUAL,
	/**
	 * Can either be an instance of {@link ProtectionEffect} or of
	 * {@link LastingEffect}.
	 */
	LASTING,
	/**
	 * Guarantees that associated effect is an instance of {@link Effect} (can be a
	 * subtype).
	 */
	TEMPORARY,
}
