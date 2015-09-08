package com.hgames.shared.gridelement;

import java.awt.Color;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.IRace;
import com.hgames.shared.Inventory;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.team.ITeam;

/**
 * An animate element, i.e. an element that can move. Animate elements are
 * mutable: their positions, health, etc. can vary. But elements within them are
 * mostly immutable (inventory).
 * 
 * @author Clément Hurlin
 * 
 * @see Inventory
 */
public interface IAnimateElement extends IGridElement {

	/**
	 * @return This element's team.
	 */
	public ITeam getTeam();

	/**
	 * @return This' elements race.
	 */
	public IRace getRace();

	/**
	 * @return The delay with which to schedule this element. A small delay
	 *         means a faster player.
	 */
	public int getDelay();

	/**
	 * @return The group to which {@code this} belongs. This set is mutable and
	 *         shared among the group's members. Or {@code null} if none.
	 */
	public @Nullable Set<IAnimateElement> getGroup();

	/**
	 * @param group
	 */
	public void setGroup(Set<IAnimateElement> group);

	/**
	 * @return The inventory of this creature or {@code null} if none.
	 */
	public @Nullable Inventory getInventory();

	public @Nullable IWeapon getWielded();

	/**
	 * Make {@code elements} a group.
	 * 
	 * @param elements
	 */
	public static void group(Collection<? extends IAnimateElement> elements) {
		final Set<IAnimateElement> group = new HashSet<>(elements.size());
		group.addAll(elements);
		for (IAnimateElement element : elements)
			element.setGroup(group);
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IAnimateElement {

		protected final IRace race;
		protected String name;
		protected char sym;

		protected int x;
		protected int y;

		protected int health;

		protected int delayModifier = 0;

		protected Color fgColor;

		protected ITeam team;

		protected final boolean isPlayer;

		protected @Nullable Set<IAnimateElement> group;

		protected @Nullable Inventory inventory;

		public Impl(IRace race, String name, char sym, int x, int y, int health, Color fgColor,
				boolean isPlayer, ITeam team) {
			this.race = race;
			this.name = name;
			if (x < 0)
				throw new IllegalStateException(String.format(
						"Creating an element with a negative coordinate (x:%d)", x));
			this.x = x;
			if (y < 0)
				throw new IllegalStateException(String.format(
						"Creating an element with a negative coordinate (y:%d)", y));
			this.y = y;
			this.health = health;
			this.sym = sym;
			this.fgColor = fgColor;
			this.team = team;
			this.isPlayer = isPlayer;
		}

		@Override
		public IRace getRace() {
			return race;
		}

		@Override
		public int getDelay() {
			return race.getDelay() + delayModifier;
		}

		@Override
		public int getX() {
			return x;
		}

		@Override
		public int getY() {
			return y;
		}

		@Override
		public void setXY(int x, int y) {
			this.x = x;
			this.y = y;
		}

		@Override
		public boolean isPlayer() {
			return isPlayer;
		}

		@Override
		public final boolean isWall() {
			return false;
		}

		@Override
		public boolean canMove() {
			return true;
		}

		@Override
		public boolean hasHealth() {
			return true;
		}

		@Override
		public int getHealth() {
			return health;
		}

		@Override
		public char getSymbol() {
			return sym;
		}

		@Override
		public Color getForegroundColor() {
			return fgColor;
		}

		@Override
		public ITeam getTeam() {
			return team;
		}

		@Override
		public @Nullable Set<IAnimateElement> getGroup() {
			return group;
		}

		@Override
		public void setGroup(Set<IAnimateElement> group) {
			this.group = group;
		}

		@Override
		public @Nullable Inventory getInventory() {
			return inventory;
		}

		@Override
		public @Nullable IWeapon getWielded() {
			final Inventory inventory = getInventory();
			return inventory == null ? null : inventory.getWielded();
		}

		@Override
		public Kind getKind() {
			return Kind.ANIMATE;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public String toString() {
			return String.format("%s (%c) at (%d,%d) with %d health (%s)", name, sym, x, y, health, team);
		}

	}

}
