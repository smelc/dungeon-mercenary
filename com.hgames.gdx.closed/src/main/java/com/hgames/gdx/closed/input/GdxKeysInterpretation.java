package com.hgames.gdx.closed.input;

import com.badlogic.gdx.Input.Keys;
import com.hgames.core.input.KeysInterpretation;

public class GdxKeysInterpretation extends KeysInterpretation {

	@Override
	public boolean isFullScreen(int keycode) {
		// Must be consistent with getFullScreenString
		return keycode == Keys.F11;
	}

}
