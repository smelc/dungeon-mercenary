package com.hgames.shared.move;

/**
 * @author smelC
 */
public class MoveOption {

	public boolean dash;
	public boolean special;

	private MoveOption(boolean dash, boolean special) {
		this.dash = dash;
		this.special = special;
	}

	public static /* @Nullable */ MoveOption of(boolean dash, boolean special) {
		return dash || special ? new MoveOption(dash, special) : null;
	}
}
