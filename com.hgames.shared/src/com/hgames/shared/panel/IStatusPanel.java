package com.hgames.shared.panel;

import java.util.List;

import com.hgames.shared.gridelement.IAnimateElement;

/**
 * @author Clément Hurlin
 */
public interface IStatusPanel {

	public void putPlayerPart();

	/**
	 * Monsters visible by players.
	 * 
	 * @param monsters
	 */
	public void putMonsters(List<IAnimateElement> monsters);

	/**
	 * Erases the monsters-part of the panel.
	 */
	public void clearMonsters();

}
