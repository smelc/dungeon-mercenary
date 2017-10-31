package com.hgames.gdx.closed.assets;

import com.hgames.core.persistent.ITextMapsInAssetsLoader;

/**
 * @author smelC
 */
public class TextMapsInAssetsLoader implements ITextMapsInAssetsLoader {

	protected final HAssetManager assetManager;

	public TextMapsInAssetsLoader(HAssetManager assetManager) {
		this.assetManager = assetManager;
	}

	@Override
	public String getTextMapFromAssets(String filename) {
		return assetManager.getTextMapFromAssets(filename);
	}

}
