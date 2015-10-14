package com.hgames.shared;

import squidpony.panel.IColoredString;

/**
 * Interfaces for objects that can be transformed into an {@link IColoredString}
 * .
 * 
 * @author Clément Hurlin
 */
public interface IColoredStringProvider<T> {

	public IColoredString<T> toColoredString();

}
