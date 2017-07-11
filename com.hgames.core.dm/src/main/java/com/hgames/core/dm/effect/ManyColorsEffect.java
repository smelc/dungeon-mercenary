package com.hgames.core.dm.effect;

import com.hgames.core.dm.Colors;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class ManyColorsEffect extends Effect {

	/** A valid index in {@link Colors#MANY_COLORS}. */
	private int currentColor;

	private static final long serialVersionUID = 4080985455087594905L;

	public ManyColorsEffect(int duration) {
		super(EffectKind.MANY_COLORS, duration);
	}

	public int getCurrentColor() {
		return currentColor;
	}

	@Override
	public boolean tickTurn(RNG detail) {
		super.tickTurn(detail);
		currentColor = detail.nextInt(Colors.MANY_COLORS.length);
		return true;
	}

}
