package com.hgames.core.world;

import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface WorldMapUIService {

	public void openYesNoPanel(IColoredString<? extends IColor> text, Runnable atYes, Runnable atNo);

}
