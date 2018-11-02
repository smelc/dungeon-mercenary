package com.hgames.core.backend.tiles;

import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.item.Item;
import com.hgames.core.persistent.BloodSpatterLevel;

/**
 * @author smelC
 */
public interface IPixelsDrawingConfiguration {

	/** @return Whether an immobile aware affected element must be acell being drawn is solely aware visible (i.e. not visible directly too) */
	public boolean awareImmobileAffected();
	public boolean awareMobileAffected();
	public boolean awareVisible();
	public boolean classic();
	public boolean corpseVisible();
	public boolean known();
	public boolean telepathyVisible();
	public boolean visible();

	public BloodSpatterLevel getBloodSpatterLevel();

	/** @return Whether the concerned cell is under the fog of war */
	public boolean getFogOfWar();

	public boolean ignoresWalker();

	public void setBloodSpatterLevel(BloodSpatterLevel level);
	public void setFogOfWar(boolean value);

	/**
	 * @author smelC
	 */
	public class Impl extends CellDrawingConfiguration implements IPixelsDrawingConfiguration {

		public BloodSpatterLevel blevel;
		protected boolean fogOfWar = false;

		public Impl() {
			super();
		}

		public Impl(IGridConfiguration config, boolean ignoreWalker, Item phantom, boolean showCorpses,
				BloodSpatterLevel blevel) {
			super(config, ignoreWalker, phantom, showCorpses);
			this.config = config;
			this.ignoreWalker = ignoreWalker;
			this.phantom = phantom;
			this.showBurieds = showCorpses;
			this.blevel = blevel;
		}

		@Override public boolean awareImmobileAffected() { return !known && !visible && awareVisible; }
		@Override public boolean awareMobileAffected() { return !visible && awareVisible; }
		@Override public boolean awareVisible() { return awareVisible; }
		@Override public boolean classic() { return known || visible; }
		@Override public boolean corpseVisible() { return corpseVisible; }
		@Override public boolean known() { return known; }
		@Override public boolean telepathyVisible() { return telepathyVisible; }
		@Override public boolean visible() { return visible; }

		@Override public BloodSpatterLevel getBloodSpatterLevel() { return blevel; }
		@Override public boolean getFogOfWar() { return fogOfWar; }

		@Override public boolean ignoresWalker() { return this.ignoreWalker; }

		@Override public void setBloodSpatterLevel(BloodSpatterLevel level) { this.blevel = level; }
		@Override public void setFogOfWar(boolean value) { fogOfWar = value; }

	}

}
