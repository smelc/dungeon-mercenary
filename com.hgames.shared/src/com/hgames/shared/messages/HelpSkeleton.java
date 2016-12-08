package com.hgames.shared.messages;

import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.IRunic.RunicKind;

import squidpony.ColoredStringList;

/**
 * @author smelC
 */
public abstract class HelpSkeleton implements IHelp {

	protected static final IColor ITEMS_COLOR = IColor.Impl.RED;
	protected static final IColor MODIFIER_COLOR = RunicKind.QUIETUS.getColor();
	protected static final IColor KEY_COLOR = RunicKind.PARALYSIS.getColor();

	/**
	 * @author smelC
	 * @param <T>
	 * @param <K>
	 */
	protected static abstract class GenericPresenter<T, K, O extends IFGColorProvider> {

		private final HColorCenter<T> hcc;
		private final K[] kinds;

		public GenericPresenter(HColorCenter<T> hcc, K[] kinds) {
			this.hcc = hcc;
			this.kinds = kinds;
		}

		public void doIt(ColoredStringList<IColor> acc) {
			for (int i = 0; i < kinds.length; i++) {
				final O o = ofKind(kinds[i]);
				acc.addColoredText(String.valueOf(toDraw(o)), hcc.toIColor(hcc.getFGColor(o)));
				if (i < kinds.length - 1)
					acc.addText(i < kinds.length - 2 ? ", " : " and ");
			}
		}

		protected abstract char toDraw(O o);

		protected abstract O ofKind(K kind);

	}

	/**
	 * @author smelC
	 * @param <T>
	 * @param <K>
	 */
	protected static abstract class ConstantSymPresenter<T, K, O extends IFGColorProvider>
			extends GenericPresenter<T, K, O> {

		private final char char_;

		public ConstantSymPresenter(HColorCenter<T> hcc, K[] kinds, char char_) {
			super(hcc, kinds);
			this.char_ = char_;
		}

		@Override
		protected char toDraw(O o) {
			return char_;
		}

	}

	/**
	 * @author smelC
	 * @param <T>
	 *            The type of colors
	 * @param <K>
	 *            The kind
	 */
	protected static abstract class ItemsPresenter<T, K extends Enum<?>>
			extends GenericPresenter<T, K, Item> {

		public ItemsPresenter(HColorCenter<T> hcc, K[] kinds) {
			super(hcc, kinds);
		}

		@Override
		protected char toDraw(Item item) {
			return item.toDraw();
		}

	}
}
