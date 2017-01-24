package com.hgames.shared.messages;

import java.util.List;

import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface IHelp {

	public <T> List<IColoredString<IColor>> getHelp(HColorCenter<T> hcc);

}
