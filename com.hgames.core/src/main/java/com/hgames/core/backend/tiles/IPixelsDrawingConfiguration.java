package com.hgames.core.backend.tiles;

import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.item.Item;

/**
 * @author smelC
 */
public interface IPixelsDrawingConfiguration {

	/** @return Whether the concerned cell is under the fog of war */
	public boolean getFogOfWar();

	public boolean ignoresWalker();

	public void setFogOfWar(boolean value);

	/**
	 * @author smelC
	 */
	public class Impl extends CellDrawingConfiguration implements IPixelsDrawingConfiguration {

		protected boolean fogOfWar = false;

		public Impl() {
			super();
		}

		public Impl(IGridConfiguration config, boolean ignoreWalker, Item phantom, boolean showCorpses) {
			super(config, ignoreWalker, phantom, showCorpses);
			this.config = config;
			this.ignoreWalker = ignoreWalker;
			this.phantom = phantom;
			this.showBurieds = showCorpses;
		}

		@Override
		public boolean getFogOfWar() {
			return fogOfWar;
		}

		@Override
		public boolean ignoresWalker() {
			return this.ignoreWalker;
		}

		@Override
		public void setFogOfWar(boolean value) {
			fogOfWar = value;
		}

	}

}
