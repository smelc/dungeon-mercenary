package com.hgames.shared.messages;

import com.hgames.shared.color.IColor;
import com.hgames.shared.player.Class;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface IClassesDescriptions {

	public String name(Class clazz, boolean plural);

	public IColoredString<IColor> describe(Class clazz);

	public String startWithTheFollowingEquipment(Class clazz);
}
