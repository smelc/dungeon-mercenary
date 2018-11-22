package com.hgames.core.world;

import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface WorldMapUIService<I extends ILevelIdentifier> {

	public void closeAnyPanel();

	public void enterDungeon(I levelID);

	/** Callback done when cell (x, y) is set to known */
	public void knownCellsExtension(int x, int y);

	public void openOKPanel(IColoredString<? extends IColor> text, Runnable atOK);

	public void openYesNoPanel(IColoredString<? extends IColor> text, Runnable atYes, Runnable atNo);

}
