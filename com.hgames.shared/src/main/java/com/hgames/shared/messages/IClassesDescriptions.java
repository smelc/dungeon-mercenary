package com.hgames.shared.messages;

import com.hgames.shared.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface IClassesDescriptions {

	public IColoredString<IColor> describe(com.hgames.shared.player.Class clazz);

}
