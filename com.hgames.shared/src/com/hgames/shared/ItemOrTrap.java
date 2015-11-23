package com.hgames.shared;

import java.io.Serializable;

import com.hgames.shared.color.IColorProvider;

/**
 * @author Clément Hurlin
 */
public interface ItemOrTrap extends IColorProvider, Serializable {

	public boolean isItem();

	public boolean isTrap();

}
