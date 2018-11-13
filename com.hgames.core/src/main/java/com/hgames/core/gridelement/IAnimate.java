package com.hgames.core.gridelement;

import com.hgames.core.IRace;
import com.hgames.core.InRightPartElement;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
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
public interface IAnimate extends InRightPartElement, IAttacker, IFGColorProvider,
		IGuardableProvider, Movable, com.hgames.rhogue.animate.IAnimate, HLightSource {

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
	 * Sets the level to {@code level}
	 * 
	 * @param level
	 * @return Whether {@code this}' level was {@code level} already.
	 */
	public boolean ensureLevel(Level<?, ?> level);

	/** @return The AI state of {@code this}. */
	public AI getAI();

	/** @return The monster's attack value */
	public short getAttack();

	/**
	 * @return {@code this}' attributes.
	 */
	public Attributes getAttributes();

	/**
	 * @return The delay with which to schedule this element. A small delay means a
	 *         faster player.
	 */
	public int getDelay();

	/** @return What the animate drops when dying */
	public /*@Nullable*/ Item getDrop();

	/** @return The monster's evasion value */
	public short getEvasion();

	/**
	 * @return The maximum health that {@code this} can have.
	 */
	public int getFullHealth();

	/**
	 * @return The group to which {@code this} belongs. Or {@code null} if none.
	 */
	public/* @Nullable */IGroup getGroup();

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
	 * @return The inventory of this creature if none.
	 */
	public IInventory getInventory();

	/**
	 * The level of this element. {@code null} only when initializing or when
	 * changing level.
	 */
	@Override
	public /* @Nullable */ Level<?, ?> getLevel();

	public MKind getMonsterKind();

	public int getPreferredAttackDistance();

	/**
	 * @return This' elements race.
	 */
	public IRace getRace();

	/**
	 * @return The sigh distance, sight rings being considered.
	 */
	public double getSightDistance();

	/**
	 * @return The symbol with which this element is drawn.
	 */
	public char getSymbol();

	/** @return The maximum distance to throw something to or cast a spell to */
	public int getThrowCastDistance();

	public boolean hasAttributes();

	public boolean hasCoord();

	/** @return Whether {@link #getGroup()} is non null */
	public boolean hasGroup();

	public boolean hasLevel();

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
	 * @return Whether this monster is a contact fighter. This means that it'll try
	 *         to close the distance to its target and do a contact attack when
	 *         adjacent to its target (after having exhausted its adjacency spells,
	 *         if any)
	 */
	public boolean isMostlyContactFighter();

	/**
	 * Sets this element's health to {@code 0}.
	 */
	public void kill();

	public void setAttack(short val);
	public void setDrop(Item item);
	public void setEvasion(short val);

	/**
	 * @param fh
	 *            The new full health
	 */
	public void setFullHealth(int fh);

	/**
	 * @param group
	 */
	public void setGroup(IGroup group);

	/**
	 * Prefer using {@link #dealDamage(int, boolean)}.
	 * 
	 * @param h
	 *            The new health
	 */
	public void setHealth(int h);

	public void setInventory(IInventory i);

	public void setLevel(Level<?, ?> level);

	public void setTeam(Team team);

	/**
	 * Sets {@code this}' coordinates.
	 * 
	 * @param x
	 * @param y
	 */
	public void setXY(int x, int y);

	public boolean triggersTelepathy();

}
