package com.hgames.core.messages;

import java.util.List;

import com.hgames.core.color.HColorCenter;
import com.hgames.core.input.IKeysInterpretation;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface IHelp {

	public <T> List<IColoredString<IColor>> getHelp(IKeysInterpretation kinterp, HColorCenter<T> hcc);

}
