package com.hgames.core.dm.messages;

import com.hgames.core.dm.player.Class;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface IClassesDescriptions {

	public String introductionTitle();

	public String introductionText();

	public String name(Class clazz, boolean plural);

	public IColoredString<IColor> describe(Class clazz);

	public String startWithTheFollowingEquipment(Class clazz);
}
