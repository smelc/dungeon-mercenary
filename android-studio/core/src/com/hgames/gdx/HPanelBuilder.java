package com.hgames.gdx;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;

import squidpony.IColorCenter;
import squidpony.squidgrid.gui.gdx.SquidPanelBuilder;

/**
 * @author smelC
 */
public class HPanelBuilder extends SquidPanelBuilder {

	public HPanelBuilder(IColorCenter<Color> icc, AssetManager assetManager) {
		super(6, 50, 0, icc, assetManager);
	}

	@Override
	protected String fontfile(int sz) {
		return String.format("font-%d.fnt", sz);
	}

}
