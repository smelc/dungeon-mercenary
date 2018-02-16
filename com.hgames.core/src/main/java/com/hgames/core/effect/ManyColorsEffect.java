package com.hgames.core.effect;

import com.hgames.core.Colors;

import squidpony.squidmath.IRNG;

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
	public boolean tickTurn(IRNG detail) {
		super.tickTurn(detail);
		currentColor = detail.nextInt(Colors.MANY_COLORS.length);
		return true;
	}

}
