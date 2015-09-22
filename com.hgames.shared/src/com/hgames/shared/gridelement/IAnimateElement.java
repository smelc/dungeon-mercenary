package com.hgames.shared.gridelement;

import java.awt.Color;
import java.util.Collection;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.IRace;
import com.hgames.shared.Inventory;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.monster.MonsterAIState;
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
	 * @return The group to which {@code this} belongs. Or {@code null} if none.
	 */
	public @Nullable IGroup getGroup();

	/**
	 * @return The AI state of this monster.
	 * @throws IllegalStateException
	 *             If {@link #isPlayer()} holds.
	 */
	public MonsterAIState getAIState();

	/**
	 * @param group
	 */
	public void setGroup(IGroup group);

	/**
	 * @return The inventory of this creature or {@code null} if none.
	 */
	public @Nullable Inventory getInventory();

	public void setInventory(Inventory i);

	public @Nullable IWeapon getWielded();

	/**
	 * @return {@code this}' attributes.
	 */
	public Attributes getAttributes();

	/**
	 * Utilities about {@link IAnimateElement}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Util {

		/**
		 * Make {@code elements} a group.
		 * 
		 * @param elements
		 */
		public static void group(Collection<? extends IAnimateElement> elements) {
			final IGroup group = new IGroup.Impl(elements);
			for (IAnimateElement element : elements)
				element.setGroup(group);
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl extends IGridElement.Skeleton implements IAnimateElement {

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

		protected final @Nullable MonsterAIState mas;
		protected final @Nullable Attributes attrs;

		protected @Nullable IGroup group;

		protected @Nullable Inventory inventory;

		/**
		 * @param mas
		 *            Can be {@code null} iff {@code isPlayer} is {@code false}.
		 */
		public Impl(IRace race, String name, char sym, int x, int y, int health, Color fgColor,
				boolean isPlayer, ITeam team, @Nullable MonsterAIState mas, @Nullable Attributes attrs) {
			assert isPlayer == (mas == null) : "Only monsters should have a MonsterAIState";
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
			this.mas = mas;
			this.attrs = attrs == null ? Attributes.NONE : attrs;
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
		public @Nullable IGroup getGroup() {
			return group;
		}

		@Override
		public void setGroup(IGroup group) {
			this.group = group;
		}

		@Override
		public MonsterAIState getAIState() {
			if (isPlayer())
				throw new IllegalStateException();
			return mas;
		}

		@Override
		public Attributes getAttributes() {
			return attrs;
		}

		@Override
		public @Nullable Inventory getInventory() {
			return inventory;
		}

		@Override
		public void setInventory(Inventory i) {
			this.inventory = i;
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
			return String.format("%s (%c) at (%d,%d) with %d health", name, sym, x, y, health,
					(team.isMonsterTeam() ? "" : " " + team.toString()));
		}

	}

	/**
	 * Boolean specificities of monsters.
	 * 
	 * @author Clément Hurlin
	 */
	public static final class Attributes {

		public final boolean clairvoyant;

		public static final Attributes NONE = new Attributes(false);

		public Attributes(boolean clairvoyant) {
			this.clairvoyant = clairvoyant;
		}

	}
}
