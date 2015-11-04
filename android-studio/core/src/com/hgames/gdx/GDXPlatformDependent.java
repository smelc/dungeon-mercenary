package com.hgames.gdx;

import com.badlogic.gdx.Gdx;
import com.hgames.shared.IPlatformDependent;

/**
 * @author Clément Hurlin
 */
public class GDXPlatformDependent implements IPlatformDependent {

	@Override
	public void quit() {
		Gdx.app.exit();
	}

}
