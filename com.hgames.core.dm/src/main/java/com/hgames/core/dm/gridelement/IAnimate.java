package com.hgames.core.dm.gridelement;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.IRace;
import com.hgames.core.dm.InRightPartElement;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.IAttacker;
import com.hgames.core.dm.attack.ISpell;
import com.hgames.core.dm.attack.ISpell.SpellKind;
import com.hgames.core.dm.attack.SpellBook;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.effect.EffectCategory;
import com.hgames.core.dm.effect.ProtectionEffect;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.gridelement.floor.AnimateOrItemOrTrap;
import com.hgames.core.dm.group.IGroup;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.TemporaryEffect;
import com.hgames.core.dm.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.Movable;
import com.hgames.core.dm.monster.AI;
import com.hgames.core.dm.monster.IGuardable;
import com.hgames.core.dm.monster.IGuardableProvider;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.team.Team;
import com.hgames.lib.Pair;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.effect.IEffect;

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
	 * @return This element's health.
	 */
	public int getHealth();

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

	/** The level of this element. {@code null} only when initializing. */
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
				return ImmutableIColor.mean(paralysisLight, poisonLight);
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
	// FIXME Extract to own class
	public static final class Attributes implements Serializable {

		public final/* @Nullable */SpellBook spellBook;
		public final boolean clairvoyant;

		/** A flag that is initially {@code false} for ninjas. */
		public boolean discovered;

		/** Whether player is permanently telepathic */
		public boolean telepathic = false;

		/** Whether player is seeing a monochromoatic fashion */
		public boolean monochromatic = false;

		public/* @Nullable */EnumMap<TemporaryEffectKind, IEffect<TemporaryEffectKind>> effects;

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
			if (effects != null && !effects.isEmpty()) {
				final Iterator<TemporaryEffectKind> it = effects.keySet().iterator();
				while (it.hasNext()) {
					final TemporaryEffectKind k = it.next();
					final IEffect<TemporaryEffectKind> e = effects.get(k);
					final EffectCategory c = k.getCategory();
					switch (c) {
					case LASTING:
						if (e.shouldBeRemoved()) {
							it.remove();
							change |= true;
						}
						continue;
					case TEMPORARY:
						final TemporaryEffect te = (TemporaryEffect) e;
						change |= te.tickTurn();
						continue;
					}
					throw Utils.newUnmatchedISE(c);
				}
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
			switch (tek.getCategory()) {
			case LASTING:
				Global.errLog(Tags.GAME, "Cannot add a lasting effect with addTemporaryEffect");
				return;
			case TEMPORARY:
				break;
			}
			if (effects == null)
				effects = new EnumMap<TemporaryEffectKind, IEffect<TemporaryEffectKind>>(
						TemporaryEffectKind.class);
			TemporaryEffect te = (TemporaryEffect) effects.get(tek);
			if (te == null) {
				te = new TemporaryEffect(tek, duration);
				effects.put(tek, te);
			} else
				te.addNewEffect(duration);
		}

		/**
		 * @param absorb
		 *            A possibly negative value
		 */
		public void addToProtectionEffect(int absorb) {
			final TemporaryEffectKind key = TemporaryEffectKind.PROTECTION;
			IEffect<?> inThere = effects.get(key);
			if (inThere != null) {
				if (!(inThere instanceof ProtectionEffect)) {
					Global.errLog(Tags.GAME,
							"Seeing an instance of " + inThere.getClass().getSimpleName() + " associated to "
									+ key + ", whereas " + ProtectionEffect.class.getSimpleName()
									+ " is expected. Recovering.");
					/* Recover */
					inThere = null;
				}
				if (inThere != null) {
					assert inThere instanceof ProtectionEffect;
					final ProtectionEffect protEffect = (ProtectionEffect) inThere;
					protEffect.addToAbsorb(absorb);
					if (protEffect.shouldBeRemoved()) {
						/* Clean it up */
						assert effects != null;
						effects.remove(key);
					}
					return;
				}
				/* else fallback below: intended */
			}

			if (absorb < 0) {
				Global.errLog(Tags.GAME, "Receiving a request to diminish protection effect (by " + absorb
						+ ", but there's no such effect");
				return;
			}
			final ProtectionEffect fresh = new ProtectionEffect(absorb);
			effects.put(key, fresh);
		}

		public int getFuryLevel() {
			final TemporaryEffect te = getTemporaryEffect(TemporaryEffectKind.FURY);
			return te == null ? 0 : te.nbActive();
		}

		public boolean isParalyzed() {
			return 0 < getLevel(TemporaryEffectKind.PARALYSIS);
		}

		public int getLevel(TemporaryEffectKind tek) {
			if (effects == null)
				return 0;
			else {
				final IEffect<TemporaryEffectKind> e = effects.get(tek);
				if (e == null)
					return 0;
				else {
					switch (e.getKind().getCategory()) {
					case LASTING:
						return e.shouldBeRemoved() ? 0 : 1;
					case TEMPORARY:
						final TemporaryEffect te = (TemporaryEffect) e;
						return te == null ? 0 : te.nbActive();
					}
					throw Utils.newUnmatchedISE(e.getKind().getCategory());
				}
			}
		}

		public int getParalysisLevel() {
			return getLevel(TemporaryEffectKind.PARALYSIS);
		}

		public int getPoisoningLevel() {
			return getLevel(TemporaryEffectKind.POISON);
		}

		public int getPoisoningDuration() {
			final TemporaryEffect te = getTemporaryEffect(TemporaryEffectKind.POISON);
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
			final TemporaryEffect te = getTemporaryEffect(tek);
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
				List<Effect> result = null;
				for (IEffect<TemporaryEffectKind> value : effects.values()) {
					final TemporaryEffectKind k = value.getKind();
					switch (k.getCategory()) {
					case LASTING:
						continue;
					case TEMPORARY:
						final TemporaryEffect e = (TemporaryEffect) value;
						if (result == null)
							result = new ArrayList<Effect>();
						for (Pair<Integer, Integer> pair : e.getInProgress())
							result.add(new Effect(k, pair.fst, pair.snd));
						continue;
					}
					throw Utils.newUnmatchedISE(k.getCategory());
				}
				return result == null ? Collections.<Effect> emptyList() : result;
			}
		}

		public int getNbSpells() {
			return spellBook == null ? 0 : spellBook.getNbSpells();
		}

		public /* @Nullable */ SpellBook getSpellBook() {
			return spellBook;
		}

		private /* @Nullable */ TemporaryEffect getTemporaryEffect(TemporaryEffectKind tek) {
			switch (tek.getCategory()) {
			case LASTING:
				Global.errLog(Tags.GAME,
						"Instances of " + TemporaryEffect.class
								+ " should not be retrieved via getTemporaryEffect("
								+ TemporaryEffectKind.class.getSimpleName() + ")");
				return null;
			case TEMPORARY:
				if (effects == null)
					return null;
				else {
					final IEffect<TemporaryEffectKind> e = effects.get(tek);
					if (e == null)
						return null;
					else {
						if (e instanceof TemporaryEffect) {
							return (TemporaryEffect) e;
						} else {
							Global.errLog(Tags.GAME,
									"Seeing an instance of " + e.getClass().getSimpleName() + " attached to "
											+ tek + ", whereas an instance of "
											+ TemporaryEffect.class.getSimpleName() + " is expected");
							return null;
						}
					}
				}
			}
			throw Utils.newUnmatchedISE(tek.getCategory());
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
