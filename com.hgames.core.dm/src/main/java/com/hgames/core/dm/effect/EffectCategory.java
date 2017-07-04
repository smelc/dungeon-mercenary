package com.hgames.core.dm.effect;

/**
 * @author smelC
 */
public enum EffectCategory {
	/**
	 * Can either be an instance of {@link ProtectionEffect} or of
	 * {@link LastingEffect}.
	 */
	LASTING,
	/**
	 * Guarantees that associated effect is an instance of {@link Effect}.
	 */
	TEMPORARY,
}
