package com.hgames.core.item.misc;

import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * A key.
 * 
 * @author smelC
 */
public final class Key<I extends ILevelIdentifier> extends Item.SkeletonRunicsLess implements MiscItem {

	/** The depth of the level where the key applies */
	protected final I level;

	private static final long serialVersionUID = -5049963684074079229L;

	/**
	 * @param level
	 */
	public Key(I level) {
		this.level = level;
	}

	@Override
	public MiscItemKind getMiscItemKind() {
		return MiscItemKind.KEY;
	}

	/** @return To which level the key applies */
	public I getLevel() {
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
	public boolean canBurn() {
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
		return new Key<I>(level);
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
		DROP;

		@Override
		public boolean forbiddenWhenDead() {
			switch (this) {
			case DROP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenParalysed() {
			switch (this) {
			case DROP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public CommonMenuAction getCommonMenuAction() {
			switch (this) {
			case DROP:
				return CommonMenuAction.DROP;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}
}
