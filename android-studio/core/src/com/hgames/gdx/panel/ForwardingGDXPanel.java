package com.hgames.gdx.panel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXColor;
import com.hgames.shared.color.IColorCenter;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;

/**
 * @author Clément Hurlin
 */
public class ForwardingGDXPanel implements ISquidPanel<GDXColor> {

    protected final SquidPanel backer;
    protected final IColorCenter<GDXColor> colorCenter;
    
    public ForwardingGDXPanel(SquidPanel backer, IColorCenter<GDXColor> colorCenter) {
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
    public void put(int x, int y, GDXColor color) {
        backer.put(x, y, color);
    }

    @Override
    public void put(int x, int y, String s, GDXColor color) {
        backer.put(x, y, s, color);
    }

    @Override
    public void put(int xOffset, int yOffset, IColoredString<? extends GDXColor> cs) {
        backer.put(xOffset, yOffset, cs);
    }

    @Override
    public void put(int x, int y, char c, GDXColor color) {
        backer.put(x, y, c, color);
    }

    @Override
    public void put(char[][] foregrounds, GDXColor[][] colors) {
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
	public int cellWidth() {
		return backer.cellWidth();
	}

	@Override
	public int cellHeight() {
		return backer.cellHeight();
	}

	@Override
    public GDXColor getDefaultForegroundColor() {
        final Color c = backer.getDefaultForegroundColor();
        return c instanceof GDXColor ? (GDXColor) c : gdxColorOf(c);
    }

    @Override
    public void setDefaultForeground(GDXColor color) {
        backer.setDefaultForeground(color);
    }

    @Override
    public ISquidPanel<?> getBacker() {
        return backer.getBacker();
    }

    protected GDXColor gdxColorOf(Color c) {
        return new GDXColor(c);
    }
}
