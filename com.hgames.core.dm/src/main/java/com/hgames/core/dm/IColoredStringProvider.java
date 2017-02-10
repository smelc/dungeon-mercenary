package com.hgames.core.dm;

import squidpony.panel.IColoredString;

/**
 * Interfaces for objects that can be transformed into an {@link IColoredString}
 * .
 * 
 * @author smelC
 */
public interface IColoredStringProvider<T> {

	public IColoredString<T> toColoredString();

}
