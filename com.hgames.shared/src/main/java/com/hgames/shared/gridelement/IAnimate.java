package com.hgames.shared.gridelement;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.hgames.lib.Pair;
import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.InRightPartElement;
import com.hgames.shared.Tags;
import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.SpellBook;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.floor.AnimateOrItemOrTrap;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.TemporaryEffect;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Movable;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.AI;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.monster.IGuardableProvider;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.team.Team;

import squidpony.squidmath.Coord;

/**
 * An animate element, i.e. an element that can move. Animate elements are
 * mutable: their positions, health, inventories, etc. can vary.
 * 
 * @author smelC
 * 
 * @see Inventory
 */
public interface IAnimate extends InRightPartElement, IAttacker, AnimateOrItemOrTrap, IFGColorProvider,
		IGuardableProvider, Movable {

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
	 * @return This element's health.
	 */
	public int getHealth();

	/**
	 * @return The maximum health that {@code this} can have.
	 */
	public int getFullHealth();

	/**
	 * @return Whether this element is controlled by a player.
	 */
	public boolean isPlayer();

	public boolean isAt(Coord c);

	/**
	 * @return Whether {@code this} is dead.
	 */
	public boolean isDead();

	public boolean isFlying();

	/**
	 * @return The symbol with which this element is drawn.
	 */
	public char getSymbol();

	/** The level of this element. {@code null} only when initializing. */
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
	 * @param h
	 *            The new health
	 */
	// FIXME CH Replace by calls to IAttackerSolver.Skeleton.dealDamages
	// FIXME CH Or by Game#solveKill or ISolver.Skeleton#addKill
	public void setHealth(int h);

	/**
	 * @param group
	 */
	public void setGroup(IGroup group);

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
	public static class Util {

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

		public static/* @Nullable */IColor getLightUnderFow(IAnimate ae) {
			if (ae.isPlayer())
				/* For the player, such lights are displayed above the fow */
				return null;
			else {
				final Attributes attrs = ae.getAttributes();
				final IColor paralysisLight = TemporaryEffectKind.PARALYSIS
						.toColor(attrs.getParalysisLevel());
				final IColor poisonLight = TemporaryEffectKind.POISON.toColor(attrs.getPoisoningLevel());
				return IColor.Impl.mean(paralysisLight, poisonLight);
			}
		}

		/**
		 * @param ae
		 * @return {@code true} if something changed.
		 */
		public static boolean tickTurn(IAnimate ae) {
			boolean change = false;
			change |= ae.getInventory().tickTurn();
			final Attributes attrs = ae.getAttributes();
			if (attrs != null) {
				final int damages = attrs.getPoisoningDuration();
				final boolean wounded;
				if (0 < damages) {
					ae.setHealth(ae.getHealth() - damages);
					wounded = true;
				} else
					wounded = false;
				change |= wounded;
				change |= attrs.tickTurn();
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
		public /* @Nullable */ Level<?> getLevel() {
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

			for (ISpell spell : attrs.spellBook.getSpells()) {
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
			return attrs.spellBook.hasSpell(SpellKind.DRAGON_BREATH);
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
		public final Coord toCoord() {
			return Coord.get(getX(), getY());
		}

		@Override
		public void setXY(int x, int y) {
			this.x = x;
			this.y = y;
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
		public void setGroup(IGroup group) {
			this.group = group;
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
			result.append(name);
			result.append("(");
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
			result.append(ai.toString());
			result.append(" ");
			final List<Coord> path = ai.getPath();
			if (path != null)
				result.append(" " + path.toString() + " ");
			result.append(Integer.toHexString(hashCode()));
			return result.toString();
		}

	}

	/**
	 * Specificities of monsters and players.
	 * 
	 * @author smelC
	 */
	public static final class Attributes implements Serializable {

		public final/* @Nullable */SpellBook spellBook;
		public final boolean clairvoyant;

		/** A flag that is initially {@code false} for ninjas. */
		public boolean discovered;

		/** Whether player is permanently telepathic */
		public boolean telepathic = false;

		/** Whether player is seeing a monochromoatic fashion */
		public boolean monochromatic = false;

		public/* @Nullable */EnumMap<TemporaryEffectKind, TemporaryEffect> effects;

		private static final long serialVersionUID = 8695496608895037935L;

		public Attributes(MKind mkind, /* @Nullable */SpellBook sb) {
			this(mkind, sb, false);
		}

		public Attributes(MKind mkind, /* @Nullable */SpellBook sb, boolean clairvoyant) {
			this.spellBook = sb;
			this.clairvoyant = clairvoyant;
			this.effects = null;
			this.discovered = !mkind.isNinja();
		}

		public static Attributes newEmpty(MKind mkind) {
			return new Attributes(mkind, null, false);
		}

		/**
		 * Records that a turn is being done.
		 * 
		 * @return If something changed
		 */
		private boolean tickTurn() {
			boolean change = false;
			if (spellBook != null)
				change |= spellBook.tickTurn();
			if (effects != null) {
				for (TemporaryEffect te : effects.values())
					change |= te.tickTurn();
			}
			return change;
		}

		/**
		 * @param tek
		 * @param duration
		 *            The duration to use, or something negative if
		 *            {@link TemporaryEffectKind#getDuration()} must be used.
		 */
		public void addTemporaryEffect(TemporaryEffectKind tek, int duration) {
			if (effects == null)
				effects = new EnumMap<TemporaryEffectKind, TemporaryEffect>(TemporaryEffectKind.class);
			TemporaryEffect te = effects.get(tek);
			if (te == null) {
				te = new TemporaryEffect(tek, duration);
				effects.put(tek, te);
			} else
				te.addNewEffect(duration);
		}

		public int getFuryLevel() {
			if (effects == null)
				return 0;
			else {
				final TemporaryEffect te = effects.get(TemporaryEffectKind.FURY);
				return te == null ? 0 : te.nbActive();
			}
		}

		public boolean isParalyzed() {
			return 0 < getLevel(TemporaryEffectKind.PARALYSIS);
		}

		public int getLevel(TemporaryEffectKind tek) {
			final TemporaryEffect te = effects == null ? null : effects.get(tek);
			return te == null ? 0 : te.nbActive();
		}

		public int getParalysisLevel() {
			return getLevel(TemporaryEffectKind.PARALYSIS);
		}

		public int getPoisoningLevel() {
			return getLevel(TemporaryEffectKind.POISON);
		}

		public int getPoisoningDuration() {
			if (effects == null)
				return 0;
			else {
				final TemporaryEffect te = effects.get(TemporaryEffectKind.POISON);
				if (te == null)
					return 0;
				else {
					final List<Pair<Integer, Integer>> poisonings = te.getInProgress();
					final int sz = poisonings == null ? 0 : poisonings.size();
					if (sz == 0)
						return 0;
					else {
						if (1 < sz)
							Global.errLog(Tags.GAME,
									"Seeing " + sz + " simultaneous poisonings. But poison shouldn't stack!");
						return poisonings.get(0).fst;
					}
				}
			}
		}

		public boolean hasBloodLust() {
			return 0 < getLevel(TemporaryEffectKind.BLOOD_LUST);
		}

		public boolean isTelepathic() {
			if (telepathic)
				return true;
			else
				return 0 < getLevel(TemporaryEffectKind.TELEPATHY);
		}

		public boolean isOnFire() {
			return 0 < getLevel(TemporaryEffectKind.ON_FIRE);
		}

		public boolean hasSpellReady(SpellKind sk) {
			if (spellBook == null)
				return false;
			else {
				final ISpell spell = spellBook.getSpell(sk);
				return spell != null && spell.isReady();
			}
		}

		public ISpell getSpell(SpellKind sk) {
			return spellBook == null ? null : spellBook.getSpell(sk);
		}

		public boolean hasEffect(TemporaryEffectKind tek) {
			return 0 < getLevel(tek);
		}

		public boolean justAdded(TemporaryEffectKind tek) {
			if (effects == null)
				return false;
			else {
				final TemporaryEffect te = effects.get(tek);
				final List<Pair<Integer, Integer>> inProgress = te.getInProgress();
				final int sz = inProgress.size();
				if (sz == 0)
					return false;
				else {
					for (int i = 0; i < sz; i++) {
						final Pair<Integer, Integer> p = inProgress.get(i);
						if (p.fst != p.snd)
							return false;
					}
					return true;
				}
			}
		}

		public void removeAllEffects() {
			this.effects = null;
		}

		public void removeEffect(TemporaryEffectKind tek) {
			if (effects == null)
				return;
			effects.remove(tek);
		}

		public final List<Effect> toEffects() {
			if (effects == null)
				return Collections.emptyList();
			else {
				final List<Effect> result = new ArrayList<>(4);
				for (Map.Entry<TemporaryEffectKind, TemporaryEffect> entry : effects.entrySet()) {
					final TemporaryEffectKind tek = entry.getKey();
					for (Pair<Integer, Integer> pair : entry.getValue().getInProgress())
						result.add(new Effect(tek, pair.fst, pair.snd));
				}
				return result;
			}
		}

		public int getNbSpells() {
			return spellBook == null ? 0 : spellBook.getNbSpells();
		}

		public /* @Nullable */ SpellBook getSpellBook() {
			return spellBook;
		}

		/**
		 * @author smelC
		 */
		public class Effect {

			public final TemporaryEffectKind tek;
			public final int remaining;
			public final int duration;

			public Effect(TemporaryEffectKind tek, int remaining, int duration) {
				this.tek = tek;
				this.remaining = remaining;
				assert remaining <= duration;
				this.duration = duration;
			}

			@Override
			public String toString() {
				return tek + ": " + remaining + "/" + duration;
			}

		}
	}

}
