package com.hgames.core.dm.messages;

import java.util.List;

import com.hgames.core.dm.IKeysInterpretation;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface IHelp {

	public <T> List<IColoredString<IColor>> getHelp(IKeysInterpretation kinterp, HColorCenter<T> hcc);

}
