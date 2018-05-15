package com.hgames.core.gridelement;

import com.hgames.core.IRace;
import com.hgames.core.InRightPartElement;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.gridelement.floor.AnimateOrItemOrTrap;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.Level;
import com.hgames.core.level.Movable;
import com.hgames.core.lighting.HLightSource;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.IGuardableProvider;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;

import squidpony.squidmath.Coord;

/**
 * An animate element, i.e. an element that can move. Animate elements are
 * mutable: their positions, health, inventories, etc. can vary.
 * 
 * @author smelC
 */
public interface IAnimate extends InRightPartElement, IAttacker, AnimateOrItemOrTrap, IFGColorProvider,
		IGuardableProvider, Movable, com.hgames.rhogue.animate.IAnimate, HLightSource {

	/**
	 * Sets {@code this}' coordinates.
	 * 
	 * @param x
	 * @param y
	 */
	public void setXY(int x, int y);

	public String getName();

	/**
	 * @return This' elements race.
	 */
	public IRace getRace();

	/**
	 * @return The delay with which to schedule this element. A small delay means a
	 *         faster player.
	 */
	public int getDelay();

	/**
	 * @return The sigh distance, sight rings being considered.
	 */
	public double getSightDistance();

	public Tile getTile();

	/** @return The maximum distance to throw something to or cast a spell to */
	public int getThrowCastDistance();

	/**
	 * @return This element's health.
	 */
	public int getHealth();

	/**
	 * @return The sum of this animate's health and the amount that its protection
	 *         aura can absorb, if any.
	 */
	public int getHealthAndProtection();

	/**
	 * @return The maximum health that {@code this} can have.
	 */
	public int getFullHealth();

	public boolean hasAttributes();

	public boolean hasCoord();

	public boolean isAt(Coord c);

	/**
	 * @param rk
	 * @param considerDynamics
	 *            Whether to consider dynamic immunities (such as
	 *            {@link Potion#POISON_IMMUNITY}). Don't do it if you the querier
	 *            doesn't have full knowledge of the target.
	 */
	public boolean isImmuneTo(RunicKind rk, boolean considerDynamics);

	/**
	 * @return The symbol with which this element is drawn.
	 */
	public char getSymbol();

	/** @return Whether {@link #getGroup()} is non null */
	public boolean hasGroup();

	public boolean hasLevel();

	/**
	 * The level of this element. {@code null} only when initializing or when
	 * changing level.
	 */
	@Override
	public /* @Nullable */ Level<?, ?> getLevel();

	/**
	 * @return The group to which {@code this} belongs. Or {@code null} if none.
	 */
	public/* @Nullable */IGroup getGroup();

	/** @return The AI state of {@code this}. */
	public AI getAI();

	public MKind getMonsterKind();

	public int getPreferredAttackDistance();

	/**
	 * @return Whether this monster is a contact fighter. This means that it'll try
	 *         to close the distance to its target and do a contact attack when
	 *         adjacent to its target (after having exhausted its adjacency spells,
	 *         if any)
	 */
	public boolean isMostlyContactFighter();

	/**
	 * @param fh
	 *            The new full health
	 */
	public void setFullHealth(int fh);

	/**
	 * Prefer using {@link #dealDamage(int, boolean)}.
	 * 
	 * @param h
	 *            The new health
	 */
	public void setHealth(int h);

	/**
	 * Prefer using
	 * {@link com.hgames.core.attack.IAttackSolver.Skeleton#doDamages(IAttacker, IAnimate, int, boolean)}
	 * . This method does not log to the info panel the effect of protection (which
	 * is intended, just note it).
	 * 
	 * @param amount
	 * @param useProtectionIfAny
	 */
	public void dealDamage(int amount, boolean useProtectionIfAny);

	/**
	 * @param group
	 */
	public void setGroup(IGroup group);

	public void setTeam(Team team);

	/**
	 * Sets this element's health to {@code 0}.
	 */
	public void kill();

	/**
	 * @return The inventory of this creature if none.
	 */
	public IInventory getInventory();

	public void setInventory(IInventory i);

	public void setLevel(Level<?, ?> level);

	/**
	 * Sets the level to {@code level}
	 * 
	 * @param level
	 * @return Whether {@code this}' level was {@code level} already.
	 */
	public boolean ensureLevel(Level<?, ?> level);

	public boolean triggersTelepathy();

	/**
	 * @return {@code this}' attributes.
	 */
	public Attributes getAttributes();

}
