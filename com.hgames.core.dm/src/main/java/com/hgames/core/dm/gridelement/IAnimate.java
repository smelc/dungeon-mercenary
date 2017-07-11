package com.hgames.core.dm.gridelement;

import java.util.Collection;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.IRace;
import com.hgames.core.dm.InRightPartElement;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.attack.IAttacker;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.effect.EffectKind;
import com.hgames.core.dm.effect.ProtectionEffect;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.gridelement.floor.AnimateOrItemOrTrap;
import com.hgames.core.dm.group.IGroup;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.ring.RingKind;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.Movable;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.monster.AI;
import com.hgames.core.dm.monster.IGuardable;
import com.hgames.core.dm.monster.IGuardableProvider;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.mutprimitive.MutableInt;
import com.hgames.core.dm.team.Team;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.game.IMessageService;

import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * An animate element, i.e. an element that can move. Animate elements are
 * mutable: their positions, health, inventories, etc. can vary.
 * 
 * @author smelC
 * 
 * @see Inventory
 */
public interface IAnimate extends InRightPartElement, IAttacker, AnimateOrItemOrTrap, IFGColorProvider,
		IGuardableProvider, Movable, com.hgames.rhogue.animate.IAnimate {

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
	 * @return The delay with which to schedule this element. A small delay
	 *         means a faster player.
	 */
	public int getDelay();

	/**
	 * @return The sigh distance, sight rings being considered.
	 */
	public double getSightDistance();

	public int getThrowCastDistance();

	/**
	 * @return This element's health.
	 */
	public int getHealth();

	/**
	 * @return The sum of this animate's health and the amount that its
	 *         protection aura can absorb, if any.
	 */
	public int getHealthAndProtection();

	/**
	 * @return The maximum health that {@code this} can have.
	 */
	public int getFullHealth();

	public boolean isAt(Coord c);

	public boolean isFlying();

	/**
	 * @return The symbol with which this element is drawn.
	 */
	public char getSymbol();

	public boolean hasLevel();

	/**
	 * The level of this element. {@code null} only when initializing or when
	 * changing level.
	 */
	@Override
	public /* @Nullable */ Level<?> getLevel();

	/**
	 * @return The group to which {@code this} belongs. Or {@code null} if none.
	 */
	public/* @Nullable */IGroup getGroup();

	/**
	 * @return The AI state of {@code this}.
	 */
	public AI getAI();

	public MKind getMonsterKind();

	public int getPreferredAttackDistance();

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
	 * {@link com.hgames.core.dm.attack.IAttackSolver.Skeleton#doDamages(IAttacker, IAnimate, int, boolean)}
	 * . This method does not log to the info panel the effect of protection
	 * (which is intended, just note it).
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
	public Inventory getInventory();

	public void setInventory(Inventory i);

	public void setLevel(Level<?> level);

	public boolean triggersTelepathy();

	/**
	 * @return {@code this}' attributes.
	 */
	public Attributes getAttributes();

	/**
	 * Utilities about {@link IAnimate}.
	 * 
	 * @author smelC
	 */
	// FIXME CH Move to class 'Animates'
	public static class Util {

		private static final MutableInt MANY_COLORS_CONTRIB = MutableInt.create(0);

		public static int getFuryLevel(IAnimate ae) {
			final Attributes attrs = ae.getAttributes();
			if (attrs == null || attrs.effects == null)
				return 0;
			else
				return attrs.getFuryLevel();
		}

		public static boolean isParalyzed(IAnimate ae) {
			final Attributes attrs = ae.getAttributes();
			if (attrs == null || attrs.effects == null)
				return false;
			else
				return attrs.isParalyzed();
		}

		public static boolean isOfManyColors(IAnimate ae) {
			final Attributes attrs = ae.getAttributes();
			if (attrs == null)
				return false;
			if (attrs.hasEffect(EffectKind.MANY_COLORS))
				return true;
			return false;
		}

		public static/* @Nullable */IColor getLightUnderFow(IAnimate ae) {
			if (ae.isPlayer())
				/* For the player, such lights are displayed above the fow */
				return null;
			else {
				final Attributes attrs = ae.getAttributes();
				final IColor paralysisLight = EffectKind.PARALYSIS.toColor(attrs.getParalysisLevel());
				final IColor poisonLight = EffectKind.POISON.toColor(attrs.getPoisoningLevel());
				return ImmutableIColor.mean(paralysisLight, poisonLight);
			}
		}

		/**
		 * @param ae
		 * @return {@code true} if something changed.
		 */
		public static boolean tickTurn(IMessageService ms, IMessages msgs, IAnimate ae, RNG detail) {
			boolean change = false;
			/*
			 * Despite the apparences, MANY_COLORS_CONTRIB is used only once,
			 * because first call can only do something in players (whose spells
			 * are in the inventory) and the second call can only do something
			 * in monsters (whose spells are in Attributes).
			 */
			MANY_COLORS_CONTRIB.i = 0;
			change |= ae.getInventory().tickTurn(Animates.getManyColor(ae),
					ae.isPlayer() ? MANY_COLORS_CONTRIB : null);
			final Attributes attrs = ae.getAttributes();
			if (attrs != null) {
				final int damages = attrs.getPoisoningDuration();
				final boolean wounded;
				if (0 < damages) {
					/*
					 * true: protection protects against poisoning. Why ?
					 * Because it's good for the gameplay (it'll save your life
					 * if you think about it).
					 */
					ae.dealDamage(damages, true);
					if (Global.DEBUG) {
						Global.infoLog(Tags.COMBAT, (ae.isPlayer() ? "You" : "The " + ae.getMonsterKind())
								+ " suffers " + String.valueOf(damages) + " poison damage");
					}

					wounded = true;
				} else
					wounded = false;
				change |= wounded;
				change |= attrs.tickTurn(detail, ae.isPlayer() ? null : MANY_COLORS_CONTRIB);
			}
			Animates.applyManyColorsDrain(ms, msgs, ae, MANY_COLORS_CONTRIB.i);
			assert MANY_COLORS_CONTRIB.i == 0 || change;
			MANY_COLORS_CONTRIB.i = 0;
			final int regen = ae.getMonsterKind().getRegeneration();
			if (0 < regen) {
				final int fh = ae.getFullHealth();
				final int h = ae.getHealth();
				if (h < fh)
					ae.setHealth(Math.min(fh, h + regen));
			}
			return change;
		}

		public static boolean isHidden(IAnimate ae) {
			return !ae.getAttributes().discovered;
		}

		public static boolean allLiving(Collection<? extends IAnimate> aes) {
			for (IAnimate ae : aes) {
				if (ae.isDead()) {
					Global.errLog(Tags.GAME, ae + " is unexpectedly dead");
					return false;
				}
			}
			return true;
		}

	}

	/**
	 * @author smelC
	 */
	public static final class Impl implements IAnimate {

		protected final IRace race;
		/* non-null iff a player */
		protected String name;
		/* Can be unfinalized for polymorphism */
		protected final MKind mkind;

		protected int x;
		protected int y;

		protected int health;
		protected int fullHealth;

		protected int delayModifier = 0;

		protected Team team;

		/**
		 * Used even for players. We record the (presumed) target of a player in
		 * there, so that allies of players can use it.
		 */
		protected final AI ai;
		protected final /* @Nullable */Attributes attrs;

		protected/* @Nullable */IGroup group;

		protected Inventory inventory;

		protected Level<?> level;

		private static final long serialVersionUID = -8298592408501369825L;

		/**
		 * An element, at {@code (0,0)}.
		 * 
		 * @param health
		 *            The element's starting (and maximum) health.
		 */
		public Impl(IRace race, /* @Nullable */ String name, MKind mkind, int health, Team team, AI ai,
				/* @Nullable */ Attributes attrs) {
			this.race = race;
			this.name = name;
			this.mkind = mkind;
			this.x = 0;
			this.y = 0;
			this.health = health;
			this.fullHealth = health;
			this.team = team;
			assert ai != null;
			this.ai = ai;
			this.attrs = attrs == null ? Attributes.newEmpty(mkind) : attrs;
		}

		@Override
		public IRace getRace() {
			return race;
		}

		@Override
		public final boolean hasLevel() {
			return level != null;
		}

		@Override
		public final /* @Nullable */ Level<?> getLevel() {
			return level;
		}

		@Override
		public MKind getMonsterKind() {
			return mkind;
		}

		@Override
		public int getPreferredAttackDistance() {
			if (isPlayer()) {
				Global.errLog(Tags.GAME, "getPreferredAttackDistance should not be called on a player");
				return 1;
			}

			if (attrs == null || attrs.spellBook == null)
				/* Not a spellcaster */
				return 1;

			if (attrs.hasBloodLust())
				/* Blood lusted spell casters go to contact! */
				return 1;

			int sum = 0;
			int nb = 0;

			for (Spell spell : attrs.spellBook.getSpells()) {
				sum += (spell.getCastDistance(this) / 2);
				nb++;
			}

			return nb == 0 ? 1 : Math.max(1, sum / nb);
		}

		@Override
		public boolean isMostlyContactFighter() {
			if (isPlayer()) {
				Global.errLog(Tags.GAME, "isMostlyContactFighter should not be called on a player");
				/* Whatever */
				return false;
			}

			if (attrs == null || attrs.spellBook == null)
				/* Not a spellcaster */
				return true;

			/*
			 * That was the point of this method: dragons have a spell but are
			 * nonetheless mostly contact fighters. Note that testing if the
			 * book has multiple spells doesn't work, because adult dragons have
			 * other spells than the BREATH.
			 */
			if (attrs.spellBook.hasSpell(SpellKind.DRAGON_BREATH))
				return true;

			return mkind == MKind.YOUNG_VAMPIRE;
		}

		@Override
		public int getDelay() {
			return race.getDelay() + delayModifier;
		}

		@Override
		public double getSightDistance() {
			final double base = race.getSightDistance();
			return base + (inventory == null ? 0 : (inventory.getSight() * RingKind.SIGHT_MULTIPLIER));
		}

		@Override
		public final int getThrowCastDistance() {
			return (int) Math.ceil(getSightDistance());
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
		public final Coord toCoord() {
			return Coord.get(getX(), getY());
		}

		@Override
		public void setXY(int x, int y) {
			this.x = x;
			this.y = y;
		}

		@Override
		public final boolean setCoord(Coord c) {
			setXY(c.x, c.y);
			return true;
		}

		@Override
		public boolean setX(int x) {
			this.x = x;
			return true;
		}

		@Override
		public boolean setY(int y) {
			this.y = y;
			return true;
		}

		@Override
		public void setLevel(Level<?> level) {
			this.level = level;
		}

		@Override
		public boolean isPlayer() {
			return mkind == MKind.PLAYER;
		}

		@Override
		public int getHealth() {
			return health;
		}

		@Override
		public int getHealthAndProtection() {
			final ProtectionEffect pe = attrs.getProtectionEffect();
			// Math.max is a defense
			return getHealth() + (pe == null ? 0 : Math.max(0, pe.getAbsorb()));
		}

		@Override
		public int getFullHealth() {
			return fullHealth;
		}

		@Override
		public final boolean isAt(Coord c) {
			return x == c.x && y == c.y;
		}

		@Override
		public boolean isDead() {
			return health <= 0;
		}

		@Override
		public boolean isFlying() {
			return mkind.isFlying();
		}

		@Override
		public final AITKind getAITKind() {
			return AITKind.ANIMATE;
		}

		@Override
		public char getSymbol() {
			return isDead() ? Constants.CORPSE : mkind.getSymbol();
		}

		@Override
		public Team getTeam() {
			return team;
		}

		@Override
		public/* @Nullable */IGroup getGroup() {
			return group;
		}

		@Override
		public void setFullHealth(int fh) {
			this.fullHealth = fh;
		}

		@Override
		public void setHealth(int h) {
			if (h <= fullHealth)
				this.health = h;
			else {
				Global.errLog(Tags.GAME, "Trying to set " + this + "'s health to " + h
						+ ", but its full health is " + fullHealth + ", hence clamping it.");
				this.health = fullHealth;
			}
		}

		@Override
		public void dealDamage(int amount, boolean useProtectionIfAny) {
			if (amount < 0)
				Global.errLog(Tags.COMBAT,
						"Dealing a negative amount of damages: " + amount + ". Weird, but doing it.");
			final ProtectionEffect pe = useProtectionIfAny ? attrs.getProtectionEffect() : null;
			if (pe == null)
				this.health -= amount;
			else {
				final int absorb = pe.getAbsorb();
				final int reduction = Math.min(amount, absorb);
				pe.addToAbsorb(-reduction);
				if (pe.shouldBeRemoved())
					attrs.removeEffect(EffectKind.PROTECTION);
				this.health -= (amount - reduction);
			}
		}

		@Override
		public void setGroup(IGroup group) {
			this.group = group;
		}

		@Override
		public void setTeam(Team team) {
			this.team = team;
		}

		@Override
		public final void kill() {
			this.health = 0;
		}

		@Override
		public AI getAI() {
			return ai;
		}

		@Override
		public Attributes getAttributes() {
			return attrs;
		}

		@Override
		public Inventory getInventory() {
			return inventory;
		}

		@Override
		public void setInventory(Inventory i) {
			assert i != null;
			this.inventory = i;
		}

		@Override
		public boolean triggersTelepathy() {
			return !isDead() && getMonsterKind() != MKind.PLAYER;
		}

		@Override
		public final AttackerKind getAttackerKind() {
			return AttackerKind.ANIMATE_ELEMENT;
		}

		@Override
		public final IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
			return IFGColorProvider.FGColorProviderKind.ANIMATE;
		}

		@Override
		public final Object toFGColorProvider() {
			return this;
		}

		@Override
		public/* @Nullable */IGuardable toIGuardable() {
			return isDead() ? IGuardable.GUARDABLE_CORPSE : null;
		}

		@Override
		public final RightPartKind getRightPartKind() {
			return RightPartKind.ANIMATE_ELEMENT;
		}

		@Override
		public final MovableKind getMovableKind() {
			return MovableKind.ANIMATE;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public String toString() {
			final StringBuilder result = new StringBuilder();
			result.append(getMonsterKind());
			result.append(" (");
			result.append(getSymbol());
			result.append(") at ");
			result.append(x);
			result.append(",");
			result.append(y);
			result.append(" [");
			result.append(health);
			result.append("/");
			result.append(fullHealth);
			result.append("]");
			result.append(" at depth " + (level == null ? "?" : level.depth) + " ");
			result.append("(ai:" + ai.toString() + ")");
			result.append(" ");
			if (Global.EXTRA_DEBUG) {
				final List<Coord> path = ai.getPath();
				if (path != null)
					result.append(" " + path.toString() + " ");
			}
			result.append(Integer.toHexString(hashCode()));
			return result.toString();
		}

	}

}
