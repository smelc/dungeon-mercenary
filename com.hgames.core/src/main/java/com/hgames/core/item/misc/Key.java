package com.hgames.core.item.misc;

import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.ui.CommonMenuAction;

/**
 * A key.
 * 
 * @author smelC
 */
public final class Key extends Item.SkeletonRunicsLess implements MiscItem {

	/** The depth of the level where the key applies */
	protected final int level;

	private static final long serialVersionUID = -5049963684074079229L;

	/**
	 * @param level
	 */
	public Key(int level) {
		this.level = level;
	}

	@Override
	public MiscItemKind getMiscItemKind() {
		return MiscItemKind.KEY;
	}

	/** @return To which level the key applies */
	public int getLevel() {
		return level;
	}

	@Override
	public char toDraw() {
		return '±';
	}

	@Override
	public final ItemKind getItemKind() {
		return ItemKind.MISC;
	}

	@Override
	public final boolean equipable() {
		return false;
	}

	@Override
	public boolean isMetallic() {
		return true;
	}

	@Override
	public boolean canRust() {
		/* Whatever */
		return false;
	}

	@Override
	public boolean shouldAutoPick() {
		return true;
	}

	@Override
	public MiscItem deepClone() {
		assert false;
		return new Key(level);
	}

	@Override
	public String toString() {
		return "Key for level " + level;
	}

	/**
	 * @author smelC
	 */
	public static enum KeyActionKind implements ItemAction {
		/* There's no action besides 'describe', which is handled in another manner */
		;

		@Override
		public boolean forbiddenWhenDead() {
			return true;
		}

		@Override
		public boolean forbiddenWhenParalysed() {
			return true;
		}

		@Override
		public CommonMenuAction getCommonMenuAction() {
			return null;
		}

	}
}
