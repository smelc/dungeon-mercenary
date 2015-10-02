package com.hgames.awt;

import java.awt.Color;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.SquidPanel;

import com.hgames.awt.color.AWTColor;
import com.hgames.shared.color.IColorCenter;

/**
 * A {@link ISquidPanel} that forwards to an awt {@link SquidPanel}.
 * 
 * <p>
 * This class bridges the gap between {@link Color} and {@link AWTColor}.
 * </p>
 * 
 * @author Clément Hurlin
 */
public class ForwardingAWTPanel implements ISquidPanel<AWTColor> {

	protected final SquidPanel backer;
	protected final IColorCenter<AWTColor> colorCenter;

	/**
	 * A fresh instance.
	 * 
	 * @param backer
	 *            The panel delegated to.
	 * @param colorCenter
	 */
	public ForwardingAWTPanel(SquidPanel backer, IColorCenter<AWTColor> colorCenter) {
		this.backer = backer;
		this.colorCenter = colorCenter;
	}

	@Override
	public void clear(int x, int y) {
		backer.clear(x, y);
	}

	@Override
	public void put(int x, int y, char c) {
		backer.put(x, y, c);
	}

	@Override
	public void put(int x, int y, AWTColor color) {
		backer.put(x, y, color);
	}

	@Override
	public void put(int x, int y, String s, AWTColor color) {
		backer.put(x, y, s, color);
	}

	@Override
	public void put(int xOffset, int yOffset, IColoredString<? extends AWTColor> cs) {
		backer.put(xOffset, yOffset, cs);
	}

	@Override
	public void put(int x, int y, char c, AWTColor color) {
		backer.put(x, y, c, color);
	}

	@Override
	public void put(char[][] foregrounds, AWTColor[][] colors) {
		backer.put(foregrounds, colors);
	}

	@Override
	public void refresh() {
		backer.refresh();
	}

	@Override
	public int gridWidth() {
		return backer.gridWidth();
	}

	@Override
	public int gridHeight() {
		return backer.gridHeight();
	}

	@Override
	public AWTColor getDefaultForegroundColor() {
		final Color c = backer.getDefaultForegroundColor();
		return c instanceof AWTColor ? (AWTColor) c : awtColorOf(c);
	}

	@Override
	public void setDefaultForeground(AWTColor color) {
		backer.setDefaultForeground(color);
	}

	@Override
	public ISquidPanel<?> getBacker() {
		return backer.getBacker();
	}

	protected AWTColor awtColorOf(Color c) {
		return colorCenter.get(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
	}
}
