package com.hgames.core;

import java.util.List;

import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface ISkeletalSolver {

	public void addInfo(String info);

	public void addInfo(String info, IColor color);

	public void addInfo(IColoredString<IColor> info);

	public void addInfos(List<? extends IColoredString<IColor>> others);

	/** Add a positioned info */
	public void addPInfo(Coord where, String info, IColor color);

	public boolean visibleByPlayersFOV(IAnimate a);

	public boolean visibleByPlayersFOV(Level<?, ?> level, Coord c);

	/**
	 * @param animate
	 *            The animate to wake up
	 * @param cause
	 *            The cause of the waking up
	 */
	public void wakeUp(IAnimate animate, IAttacker cause);

}
