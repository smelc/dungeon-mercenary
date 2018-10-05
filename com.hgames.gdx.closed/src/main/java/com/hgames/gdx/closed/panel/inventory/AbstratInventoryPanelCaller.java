package com.hgames.gdx.closed.panel.inventory;

import com.badlogic.gdx.graphics.g2d.BitmapFont;

abstract class AbstratInventoryPanelCaller implements IInventoryPanelCaller {

	@Override
	public final BitmapFont getSubscriptFont() {
		final int cellPixelsWidth = getCellPixelsWidth();
		final BitmapFont font = getScreen().getAssetManager().getSerifFont(cellPixelsWidth / 2, false);
		return font;
	}

	@Override
	public final boolean isBackendAsciiOrPixels() {
		return getScreen().getIPlatformDependent().isBackendAsciiOrPixels();
	}

}
