package com.hgames.shared;

import com.hgames.shared.color.IColorProvider;

/**
 * @author Clément Hurlin
 */
public interface ItemOrTrap extends IColorProvider {

	public boolean isItem();

	public boolean isTrap();

}
