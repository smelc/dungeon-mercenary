package com.hgames.core.backend.tiles;

/**
 * @author smelC
 */
public class TileCell {

	private /* @Nullable */ Tile bg;
	private /* @Nullable */ Tile fg;

	public void clear() {
		this.bg = null;
		this.fg = null;
	}

	public Tile getBG() {
		return bg;
	}

	public Tile getFG() {
		return fg;
	}

	public void setBG(Tile tile) {
		this.bg = tile;
	}

	public void setFG(Tile tile) {
		this.fg = tile;
	}

}
