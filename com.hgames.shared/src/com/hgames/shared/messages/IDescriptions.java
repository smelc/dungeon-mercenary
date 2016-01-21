package com.hgames.shared.messages;

import java.util.List;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Item;

import squidpony.panel.IColoredString;

/**
 * The descriptions of items. All implementation should extend {@link Skeleton}.
 * 
 * @author smelC
 */
public interface IDescriptions {

	public List<IColoredString<IColor>> describe(IAnimateElement ae, Item i);

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton implements IDescriptions {

		/**
		 * A redish color. It is used, among other things for all +X runics
		 * levels and foo% (percents).
		 */
		public static final IColor DAMAGES = new IColor.Impl(203, 3, 0);

		/** A redish color */
		public static final IColor NEGATIVE = DAMAGES;

		/** Some greenish color. It is used when displaying an armor amount. */
		protected static final IColor PROTECTION = new IColor.Impl(40, 198, 26);

		/** Some blueish color */
		protected static final IColor DURATION = new IColor.Impl(65, 84, 248);

		/**
		 * The color used to describe something positive. It is also used when
		 * describing the current object.
		 */
		public static final IColor POSITIVE = DURATION;

	}

}
