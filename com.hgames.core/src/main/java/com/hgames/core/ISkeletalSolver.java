package com.hgames.core;

import java.util.List;

import com.hgames.core.attack.IAttackSolver.Trigger;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.Level;
import com.hgames.core.status.BurntKind;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface ISkeletalSolver<I extends ILevelIdentifier, T> {

	public void addInfo(String info);

	public void addInfo(String info, IColor color);

	public void addInfo(IColoredString<IColor> info);

	public void addInfos(List<? extends IColoredString<IColor>> others);

	/** Add a positioned info */
	public void addPInfo(Coord where, String info, IColor color);

	public void burnStuffDown(Level<?, ?> level, Coord c, BurntKind bk, boolean writeAsap); 

	public void explodeBarrelAt(Level<I, T> barrelLevel, Coord where, BarrelKind bk, boolean writeAsap);

	/**
	 * @param level
	 * @param hit
	 * @param probability
	 *            Give {@code -1} to use {@code level} to compute the probability.
	 * @param trigger
	 *            The trigger or null if proba negative or 100
	 * @param attacker
	 *            The cause
	 * @param Whether
	 *            to write the 'the foo looks sick message'
	 */
	public boolean poison(int level, /*@Nullable*/ IAnimate hit, int probability, /* @Nullable */ Trigger trigger, IAttacker attacker,
			boolean looksSickMessage, boolean writeAsap);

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
