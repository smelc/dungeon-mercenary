package com.hgames.shared.messages;

import java.util.List;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Item;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface IDescriptions {

	public List<IColoredString<IColor>> describe(IAnimateElement ae, Item i);

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton implements IDescriptions {

		public static final IColor DAMAGES = new IColor.Impl(129, 3, 0);

		protected static final IColor PROTECTION = new IColor.Impl(40, 124, 26);

		protected static final IColor DURATION = new IColor.Impl(65, 84, 146);

	}

}
