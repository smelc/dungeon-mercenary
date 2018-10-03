package com.hgames.core.attack;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.ISkeletalSolver;
import com.hgames.core.ItemOrTrap;
import com.hgames.core.SkeletalSolver;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.LightningSolver.LightningTrigger;
import com.hgames.core.attack.attacker.AttackerKind;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.ProtectionEffect;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.BarrelAboutToBlow;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.UnreadableExplanation;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.spell.Spell.BeamSpellKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.PositionedColoredString;
import com.hgames.core.monster.AI;
import com.hgames.core.scheduling.BombOrBarrelEvent;
import com.hgames.core.status.BurntKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.set.Sets;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * How to resolve an attack. Remember that you should not use
 * {@link IGame#getMessageService()} methods in implementations, but rely on
 * {@link #addInfo(IColoredString)} instead.
 * 
 * <p>
 * After calling {@link #solve()}, you should very likely call
 * {@link Game#resolve(IAttackSolver, boolean)}.
 * </p>
 * 
 * @author smelC
 */
public interface IAttackSolver extends ISkeletalSolver {

	public com.hgames.core.attack.attacker.IAttacker getAttacker();

	/**
	 * Resolves the attack.
	 */
	public void solve();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return The amount of blood spattered by this attack.
	 */
	public List<Spatter> getSpatter();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return The animations that must be done.
	 */
	public List<IAnimation> getAnimations();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return What to write on the info panel.
	 */
	public List<IColoredString<IColor>> getInfos();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return What to write on the info panel.
	 */
	public List<PositionedColoredString<IColor>> getPInfos();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return Elements killed during {@link #solve()}.
	 */
	public Set<IAnimate> getKills();

	public void addSpatter(Spatter spatter);

	/**
	 * @param a
	 *            The animation to add, or null not to do anything (convenient for
	 *            complex animation conditionals)
	 */
	public void addAnimation(/* @Nullable */ IAnimation a);

	public void addKill(IAnimate kill);

	public void addDoNotTellKill(IAnimate kill);

	/**
	 * Pours {@code this} into {@code receptacle}.
	 * 
	 * @param receptacle
	 */
	public void pourInto(IAttackSolver receptacle);

	/**
	 * @author smelC
	 * 
	 * @param <T>
	 *            The type of colors.
	 */
	// ILevelIdentifier: A fully qualified name to workaround a bug of Javac that
	// won't find the class otherwise
	public static abstract class Skeleton<I extends com.hgames.rhogue.level.ILevelIdentifier, T, U extends com.hgames.core.attack.attacker.IAttacker>
			extends SkeletalSolver<I, T> implements IAttackSolver, Serializable {

		protected final U attacker;

		/* /!\ If a field is added, extend clear() */

		/**
		 * Elements killed by the call to {@link #solve()}. Lazily allocated.
		 */
		private transient /* @Nullable */Set<IAnimate> killeds;

		/** Lazily allocated */
		private transient /* @Nullable */List<IAnimation> animations;

		/** The amount of blood spatter that this attack causes */
		private transient /* @Nullable */List<Spatter> bloodSpatter;

		private transient /* @Nullable */ Set<IAnimate> doNotTellKill = null;

		private boolean armorReducedDamage = false;

		private Boolean isAttackerVisible;

		private static final long serialVersionUID = 6999846315329686808L;

		// False<->Sil styl, True<->brogue style. Both are fully
		// implemented.
		public final static Boolean ARMOR_DECREASES_HIT_PROBABILITY = Boolean.FALSE;

		public static final int SHIELD_ARMOR_PARRY_MULTIPLIER = 4;

		protected Skeleton(Game<I, T> game, U attacker) {
			super(game, true);
			this.attacker = attacker;
		}

		/**
		 * <b>It is the callers' responsibility to wake up 'hit' if affected.</b>
		 * 
		 * @param level
		 * @param hit
		 * @param probability
		 *            Give {@code -1} to use {@code level} to compute the probability.
		 * @param trigger
		 *            The trigger or null if proba negative or 100
		 * @return Whether the effect triggered. It is up to you to display a message.
		 */
		public static boolean handlePoison(IGame<?, ?> game, int level, IAnimate hit, int probability,
				/* @Nullable */ Trigger trigger) {
			if (level <= 0)
				return false;

			if (hit.isDead() || hit.isImmuneTo(RunicKind.POISON, true))
				/* Nothing to do */
				return false;

			assert (probability < 0 || probability == 100) || trigger != null;

			final int proba = (probability < 0 || probability == 100) ? probability
					: IRunic.Util.probability(game.getTitle(), RunicKind.POISON, level, trigger);
			final int roll = proba == 100 ? 100 : game.getStableRNG().nextInt(101);
			if (roll <= proba) {
				hit.getAttributes().addTemporaryEffect(EffectKind.POISONED, level);
				return true;
			} else
				return false;
		}

		@Override
		public final U getAttacker() {
			return attacker;
		}

		@Override
		public final List<IAnimation> getAnimations() {
			return animations == null ? Collections.<IAnimation>emptyList() : animations;
		}

		@Override
		public final List<IColoredString<IColor>> getInfos() {
			return infos == null ? Collections.<IColoredString<IColor>>emptyList() : infos;
		}

		@Override
		public final List<PositionedColoredString<IColor>> getPInfos() {
			return pinfos == null ? Collections.<PositionedColoredString<IColor>>emptyList() : pinfos;
		}

		@Override
		public final Set<IAnimate> getKills() {
			return killeds == null ? Collections.<IAnimate>emptySet() : killeds;
		}

		/**
		 * This method handles the effects of {@code wounded} that diminishes the
		 * damages. Such effects are always valid. It does not handle the effects of
		 * {@code attacker} that increases the damages. The caller must do it.
		 * 
		 * @return The damage dealt.
		 */
		/*
		 * This method can be called on animates that aren't in the Level (statues blown
		 * up by dynamite bomb).
		 */
		public final int doDamages(com.hgames.core.attack.attacker.IAttacker attacker_, IAnimate wounded, int damage_,
				boolean quietus) {
			armorReducedDamage = false;
			if (wounded.isDead())
				/* Nothing to do */
				return 0;
			final int afterProtectionDamage = handleProtection(wounded, damage_, quietus);
			final int afterToughnessDamage = handleToughness(wounded, afterProtectionDamage, quietus);
			final int afterArmorDamage = handleArmor(wounded, afterToughnessDamage, quietus);
			if (afterArmorDamage < afterToughnessDamage)
				armorReducedDamage = true;
			final int damage;
			{
				final int woundedFury = Animates.getFuryLevel(wounded, true, true);
				damage = afterArmorDamage / (1 + woundedFury);
			}
			if (Global.DEBUG) {
				final String dealer = attacker_.getAttackerKind() == AttackerKind.ANIMATE_ELEMENT
						? ((IAnimate) attacker_).getMonsterKind().toString()
						: attacker_.toString();
				final StringBuilder desc = new StringBuilder();
				desc.append(dealer + " deals " + damage_ + " damage" + (damage_ == 1 ? "" : "s"));
				if (afterProtectionDamage < damage_)
					desc.append(" (protection: -" + (damage_ - afterProtectionDamage) + ")");
				if (afterToughnessDamage < afterProtectionDamage)
					desc.append(" (toughness: -" + (afterProtectionDamage - afterToughnessDamage) + ")");
				if (afterArmorDamage < afterToughnessDamage)
					desc.append(" (armor: -" + (afterToughnessDamage - afterArmorDamage) + ")");
				if (damage < afterArmorDamage)
					desc.append(" (fury: -" + (afterArmorDamage - damage) + ")");
				if (damage < damage_)
					desc.append(", finally: " + damage);
				Global.infoLog(Tags.COMBAT, desc.toString());
			}
			final int before = wounded.getHealth();
			final int after = before - damage;
			wounded.setHealth(after);
			final Coord c = wounded.toCoord();
			if (!quietus && wounded.getMonsterKind().canBleed()) {
				final Coord attackerc = attacker_.toCoord();
				contributeSpatter(c, damage, Direction.toGoTo(attackerc, c));
			}
			if (wounded.isDead())
				addKill(wounded);
			else
				wakeUp(wounded);
			return damage;
		}

		public final void wakeUp(IAnimate wounded) {
			super.wakeUp(wounded, attacker);
		}

		@Override
		public final List<IAttackSolver.Spatter> getSpatter() {
			return bloodSpatter == null ? Collections.<IAttackSolver.Spatter>emptyList()
					: Collections.unmodifiableList(bloodSpatter);
		}

		@Override
		public final void pourInto(IAttackSolver receptacle) {
			for (IAnimation animation : getAnimations())
				receptacle.addAnimation(animation);
			for (IColoredString<IColor> info : getInfos())
				receptacle.addInfo(info);
			for (Spatter sp : getSpatter())
				receptacle.addSpatter(sp);
			for (IAnimate kill : getKills())
				receptacle.addKill(kill);
			if (doNotTellKill != null) {
				for (IAnimate doNotTell : doNotTellKill)
					receptacle.addDoNotTellKill(doNotTell);
			}
		}

		@Override
		public final void addSpatter(Spatter spatter) {
			if (bloodSpatter == null)
				bloodSpatter = new ArrayList<Spatter>(1);
			bloodSpatter.add(spatter);
		}

		@Override
		public final void addAnimation(IAnimation a) {
			if (a == null)
				/* OK. It's in the spec. */
				return;
			if (animations == null)
				animations = new ArrayList<IAnimation>();
			animations.add(a);
		}

		@Override
		public final void addKill(IAnimate ae) {
			if (killeds == null)
				killeds = new HashSet<IAnimate>(1);
			killeds.add(ae);
		}

		@Override
		public final void addDoNotTellKill(IAnimate kill) {
			if (doNotTellKill == null)
				doNotTellKill = Sets.newHashSet();
			doNotTellKill.add(kill);
		}

		public final void writeOrAddInfo(String info, boolean writeOrAdd) {
			if (writeOrAdd)
				game.getMessageService().write(info);
			else
				addInfo(info, null);
		}

		public final void explodeBarrelAt(Level<I, T> barrelLevel, Coord where, BarrelKind bk, boolean writeAsap) {
			if (bk.isExplosive())
				/* May explode nearby barrels */
				/* Cannot honor 'writeAsap' */
				game.getScheduler()
						.execute(new BombOrBarrelEvent<I, T>(game, barrelLevel, new BarrelAboutToBlow(where, bk)));
			else {
				final IMapCell mc = barrelLevel.grid.getCellAt(where);
				switch (mc.getMapCellKind()) {
				case CHASM:
				case WALL:
					Global.infoLog(Tags.GAME, "Not exploding a barrel on a " + mc.getMapCellKind());
					return;
				case FLOOR:
					final Floor floor = (Floor) mc;
					if (floor.hasAttribute(FloorAttribute.BARREL)) {
						floor.removeBarrel();
						final ILevelFovService fov = barrelLevel.getFovService();
						if (fov.visibleByPlayersFOV(where))
							writeOrAddInfo(game.getMessages().theBarrelBlowsUp(where), writeAsap);
					} else
						Global.infoLog(Tags.GAME, "Expected a barrel at " + where
								+ ", but maybe it got blown up in a massive explosion ?");
					return;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		}

		/**
		 * @param writeAsap
		 *            Unused for {@link BurntKind#GRASS}
		 */
		public final void burnStuffDown(Level<?, ?> level, Coord c, BurntKind bk, boolean writeAsap) {
			switch (bk) {
			case DOOR:
				burnDoorDown(level, c, writeAsap);
				return;
			case ITEM:
				burnItemDown(level, c, writeAsap);
				return;
			case GRASS:
				final IMapCell mc = level.getMapCellAt(c);
				if (mc == null) {
					assert false;
					return;
				}

				switch (mc.getMapCellKind()) {
				case CHASM:
				case WALL:
					/* Stuff changed since request */
					return;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					final FloorTerrain terrain = floor.getLiquidOrPlant();
					if (terrain != null) {
						switch (terrain.kind) {
						case GRASS:
						case HIGH_GRASS:
							floor.removeStackTerrain(FloorTerrain.GRASSES_KINDS);
							return;
						case BENCH:
						case CHASM_NEIGHBOR:
						case DEEP_WATER:
						case GRAVAS:
						case LAVA:
						case MUD:
						case SHALLOW_WATER:
						case TOMB:
							return;
						}
						throw Exceptions.newUnmatchedISE(terrain.kind);
					}
					return;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			case TEXT_NOTE:
				burnParchmentDown(level, c, writeAsap);
				return;
			}
			throw Exceptions.newUnmatchedISE(bk);
		}

		public final boolean isAttackerVisible() {
			if (isAttackerVisible == null) {
				/* Need to compute it */
				if (attacker != null) {
					switch (attacker.getAttackerKind()) {
					case ANIMATE_ELEMENT:
						final IAnimate a = (IAnimate) attacker;
						if (a.isPlayer())
							isAttackerVisible = Boolean.TRUE;
						else {
							final Level<?, ?> l = a.getLevel();
							final ILevelFovService fov = l.getFovService();
							isAttackerVisible = Boolean
									.valueOf(l != null && fov.visibleByPlayersFOV(a.getX(), a.getY()));
						}
						break;
					case BARREL:
					case BOMB:
					case POISON:
					case POISONOUS_AREA:
						break;
					}
				}
				if (isAttackerVisible == null)
					isAttackerVisible = Boolean.FALSE;
				assert isAttackerVisible != null;
			}
			return isAttackerVisible.booleanValue();
		}

		/** @return {@code a} if visible from the players, else null. */
		public final /* @Nullable */ IAnimate filterByPlayersVisibility(IAnimate a) {
			return visibleByPlayersFOV(a) ? a : null;
		}

		protected final void addtheFooIsAffectedOrNotByTheBeamFiredByInfo(IAnimate hit, BeamSpellKind bsk,
				/* @Nullable */ IAnimate caster, boolean affected) {
			final IMessages msgs = game.getMessages();
			if (msgs.isBrief()) {
				/* Because we need to highlight two locations */
				if (caster != null)
					addInfo(msgs.theFooCastsSomething(caster));
				if (hit != null)
					addInfo(msgs.hitByBeam(hit, affected));
			} else {
				addInfo(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(hit, bsk, caster, affected));
			}
		}

		@Override
		protected final void clear() {
			super.clear();
			com.hgames.lib.collection.Collections.clear(killeds);
			com.hgames.lib.collection.Collections.clear(animations);
			com.hgames.lib.collection.Collections.clear(bloodSpatter);
			com.hgames.lib.collection.Collections.clear(doNotTellKill);
			armorReducedDamage = false;
			isAttackerVisible = null;
		}

		/**
		 * Contributes to spatter.
		 * 
		 * @param damages
		 *            The damages done.
		 */
		protected final void contributeSpatter(Coord where, int damages, /* @Nullable */Direction d) {
			addSpatter(new Spatter(where, damages < 7 ? 1 : (damages / 7), d));
		}

		/**
		 * @param probability
		 *            Give {@code -1} to use {@code level} to compute the probability.
		 *            @param trigger
		 *            Can only be null if {@code proba} is positive
		 * @return Whether {@code hit} was affected
		 */
		protected final boolean handleParalysis(/* @Nullable */ IAnimate dealer, int level, IAnimate hit, int proba,
				/* @Nullable */ Trigger trigger) {
			if (level <= 0)
				return false;
			if (hit.isDead() || hit.isImmuneTo(RunicKind.PARALYSIS, true))
				/* Nothing to do */
				return false;
			assert trigger != null || 0 <= proba;
			final int proba_ = proba < 0 ? IRunic.Util.probability(game.getTitle(), RunicKind.PARALYSIS, level, trigger) : proba;
			final int roll = proba_ == 100 ? 100 : game.getStableRNG().nextInt(101);

			if (proba_ < roll)
				/* Doesn't trigger */
				return false;

			/* Paralysis triggers! */
			/* Do the effect */
			hit.getAttributes().addTemporaryEffect(EffectKind.PARALYSIS, SpellKind.getDuration(level));

			if (visibleByPlayersFOV(hit)) {
				/* Let's describe it */
				final IMessages msgs = game.getMessages();
				if (trigger == null || dealer == null || trigger == Trigger.WEAPON)
					addInfo(msgs.theFooIsParalysed(hit), null);
				else {
					switch (trigger) {
					case ARMOR:
					case SHIELD:
						addInfo(msgs.theFooHitsTheAmorPieceOfAndGetsParalysed(hit, dealer, trigger == Trigger.ARMOR),
								null);
						break;
					case WEAPON:
						assert false;
						break;
					}
				}
			}

			return true;
		}

		/**
		 * @param probability
		 *            Give {@code -1} to use {@code level} to compute the probability.
		 * @param trigger
		 *            The trigger or null if proba is 100
		 */
		protected final void handlePoison(int poisonLevel, IAnimate hit, int proba, /* @Nullable */ Trigger trigger) {
			assert trigger != null || proba == 100;
			final boolean affected = handlePoison(game, poisonLevel, hit, proba, trigger);
			if (affected) {
				if (visibleByPlayersFOV(hit)) {
					final IMessages msgs = game.getMessages();
					addInfo(msgs.theFooLooksSick(hit), null);
				}
				wakeUp(hit);
			}
		}

		protected final boolean isAttackerInDanger() {
			switch (attacker.getAttackerKind()) {
			case BARREL:
			case BOMB:
			case POISON:
			case POISONOUS_AREA:
				return false;
			case ANIMATE_ELEMENT:
				break;
			}

			final IAnimate animate = (IAnimate) attacker;
			final int health = animate.getHealth();
			final int fullHealth = animate.getFullHealth();
			if (health <= (fullHealth / 2))
				return true;
			final AI ai = animate.getAI();
			switch (ai.getState()) {
			case GUARDING:
			case SLEEPING:
			case WANDERING:
			case WANDERING_TO_ANOTHER_LEVEL:
				return true;
			case HUNTING:
			case HUNTING_TO_ANOTHER_LEVEL:
				/* Is my target too strong for me ? */
				final IAnimate hunted = ai.getHunted();
				if (hunted == null)
					return false;
				final IInventory inventory = hunted.getInventory();
				if (inventory == null)
					return false;
				if (canDoAtLeast(inventory, inventory.getFirstWieldedWeapon(), health))
					return true;
				if (canDoAtLeast(inventory, inventory.getSecondHand(), health))
					return true;
				return false;
			}
			throw Utils.newUnmatchedISE(ai.getState());
		}

		protected final boolean lastDamagesWereReducedByArmor() {
			return armorReducedDamage;
		}

		/**
		 * @param level
		 *            The door's level
		 */
		private void burnDoorDown(Level<?, ?> level, Coord c, boolean writeAsap) {
			final boolean done = burnDoorDown0(level, c, writeAsap);
			if (!done) {
				Global.infoLog(Tags.GAME, "I though there would be a door to burn down at " + c
						+ ", but it may have changed asynchonously");
			}
		}

		private boolean burnDoorDown0(Level<?, ?> level, Coord c, boolean writeAsap) {
			if (level == null)
				return false;
			final IMapCell mc = level.getMapCellAt(c);
			if (mc == null)
				return false;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAttribute(FloorAttribute.DOOR)) {
					final IDoor door = floor.getDoor();
					assert door != null;
					floor.removeDoor();
					final ILevelFovService fov = level.getFovService();
					if (fov.visibleByPlayersFOV(c)) {
						writeOrAddInfo(game.getMessages().theWhatBurns(c, door), writeAsap);
						if (writeAsap)
							/*
							 * We're asynchronous, we need to update the screen in case this is happening
							 * after prePlayerTurn.
							 */
							game.putMapsForPlayersOnScreen();
					}
					return true;
				} else
					return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}

		private void burnItemDown(Level<?, ?> level, Coord c, boolean writeAsap) {
			final boolean done = burnItemDown0(level, c, writeAsap);
			if (!done) {
				Global.infoLog(Tags.GAME, "I though there would be a door to burn down at " + c
						+ ", but it may have changed asynchonously");
			}
		}

		private boolean burnItemDown0(Level<?, ?> level, Coord c, boolean writeAsap) {
			if (level == null)
				return false;
			final IMapCell mc = level.getMapCellAt(c);
			if (mc == null)
				return false;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAttribute(FloorAttribute.ITEM)) {
					final ItemOrTrap onFloor = floor.getOnFloor();
					if (onFloor == null || !onFloor.isItem())
						return false;
					final Item item = (Item) onFloor;
					floor.removeItem();
					final ILevelFovService fov = level.getFovService();
					if (fov.visibleByPlayersFOV(c)) {
						writeOrAddInfo(game.getMessages().theWhatBurns(c, item), writeAsap);
						if (writeAsap)
							/*
							 * We're asynchronous, we need to update the screen in case this is happening
							 * after prePlayerTurn.
							 */
							game.putMapsForPlayersOnScreen();
					}
					return true;
				} else
					return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}

		private void burnParchmentDown(Level<?, ?> parchmentLevel, Coord c, boolean writeAsap) {
			if (parchmentLevel == null) {
				assert false;
				return;
			}
			final IMapCell mc = parchmentLevel.getMapCellAt(c);
			if (mc == null) {
				assert false;
				return;
			}
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				Global.infoLog(Tags.GAME,
						"I was supposed to burn a parchment down at " + c + " in level "
								+ parchmentLevel.getIdentifier()
								+ ", but there isn't a wall here. It's likely okay if the level changed recently.");
				return;
			case WALL:
				final IMapCell.Wall wall = (IMapCell.Wall) mc;
				switch (wall.getWallKind()) {
				case TEXT_NOTE:
					final TextNote tn = (TextNote) wall;
					final boolean done = tn.setUnreadable(UnreadableExplanation.BURNT, false);
					if (done && parchmentLevel.getFovService().visibleByPlayersFOV(c))
						writeOrAddInfo(game.getMessages().theWhatBurns(c, tn), writeAsap);
					return;
				case ALTAR:
				case BOOKSHELF:
				case CHEST:
				case FORGE:
				case ITEM_ON_RACK:
				case STAIR:
				case STATUE:
				case TORCH:
				case VANILLA:
					Global.infoLog(Tags.GAME,
							"I was supposed to burn a parchment down at " + c + " in level "
									+ parchmentLevel.getIdentifier() + ", but there's this wall: " + wall.getWallKind()
									+ " here. It's likely okay if the level changed recently.");
					return;
				}
				throw Exceptions.newUnmatchedISE(wall.getWallKind());
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}

		/** @return The resulting damage */
		private int handleProtection(IAnimate wounded, int damage, boolean quietus) {
			if (damage == 0)
				return damage;
			if (quietus)
				/* Protection doesn't protect from quietus */
				return damage;
			final Attributes attrs = wounded.getAttributes();
			final ProtectionEffect pe = attrs.getProtectionEffect();
			final int canAbsorb = pe == null ? 0 : pe.getAbsorb();
			if (canAbsorb <= 0) {
				/* Cleanup */
				attrs.removeEffect(EffectKind.PROTECTION);
				/* No change */
				return damage;
			} else {
				final int absorb = Math.min(damage, canAbsorb);
				assert 0 < absorb;
				final boolean vanishes = absorb == canAbsorb;
				if (vanishes) {
					attrs.removeEffect(EffectKind.PROTECTION);
				} else {
					/* Consume some of the effect */
					pe.addToAbsorb(-absorb);
					assert 0 < pe.getAbsorb();
				}
				if (visibleByPlayersFOV(wounded) && game.isBackendAsciiOrPixels())
					game.getMessageService().write(game.getMessages().protectionProtects(wounded, absorb, vanishes));
				/* else if game is pixels, protection changes are visible in health bars */
				return damage - absorb;
			}
		}

		/** @return The resulting damage */
		private int handleToughness(IAnimate wounded, int damage, boolean quietus) {
			if (damage == 0)
				return damage;
			if (quietus)
				/* Toughness doesn't protect from quietus */
				return damage;
			final IInventory inventory = wounded.getInventory();
			if (inventory == null)
				return damage;
			final int inventoryLevel = inventory.getToughness();
			final int totemLevel = wounded.getAttributes().hasEffect(EffectKind.TOTEM_TOUGHNESS) ? 3 : 0;
			int reduction = (inventoryLevel + totemLevel) * RingKind.TOUGHNESS_MULTIPLIER;
			if (damage <= reduction)
				/* One HP always goes through */
				reduction = damage - 1;
			if (0 < reduction) {
				final int howMany = inventory.countWorn(RingKind.TOUGHNESS);
				if (wounded.isPlayer())
					game.getMessageService()
							.write(game.getMessages().toughnessProtectsYou(reduction, howMany, 0 < totemLevel));
				final int result = damage - reduction;
				assert 1 <= result;
				return result;
			} else
				return damage;
		}

		/** @return The resulting damage */
		private int handleArmor(IAnimate wounded, int damage, boolean quietus) {
			if (quietus || damage == 0)
				return damage;
			final IInventory inventory = wounded.getInventory();
			final Armor armor = inventory == null ? null : inventory.getWornArmor();
			if (armor == null)
				return damage;
			else {
				if (ARMOR_DECREASES_HIT_PROBABILITY.booleanValue())
					return damage;
				else {
					final int min = armor.getMinDamageReduction(true);
					final int max = armor.getMaxDamageReduction(true);
					assert min <= max;
					int reduction = min + game.getDetailRNG().nextInt(max - min);
					if (damage <= reduction)
						/* One HP always goes through */
						reduction = damage - 1;
					final int result = damage - reduction;
					assert 0 <= result;
					return result;
				}
			}
		}

		private boolean canDoAtLeast(IInventory wielder, /* @Nullable */ ItemWithRunics iwr, int health) {
			if (iwr == null)
				return false;
			switch (iwr.getIWRKind()) {
			case ARMOR:
			case RING:
			case SHIELD:
			case SPELL:
				return false;
			case WEAPON:
				final Weapon w = (Weapon) iwr;
				/* Can I be killed in one swing of this weapon ? */
				return w.getMinDamage(wielder.getStrength()) >= health;
			}
			throw Utils.newUnmatchedISE(iwr.getIWRKind());
		}
	}

	/**
	 * @author smelC
	 */
	public static enum Trigger {
		ARMOR, SHIELD, WEAPON;

		boolean isAttack() {
			switch (this) {
			case ARMOR:
			case SHIELD:
				return false;
			case WEAPON:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		LightningTrigger toLightningTrigger() {
			switch (this) {
			case ARMOR:
				return LightningTrigger.ARMOR;
			case SHIELD:
				return LightningTrigger.SHIELD;
			case WEAPON:
				return LightningTrigger.WEAPON;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static class Spatter {

		public final Coord where;
		/** {@code null} means the direction must be chosen randomly */
		public final Direction d;
		public final int quantity;

		public Spatter(Coord where, int quantity, /* @Nullable */Direction d) {
			this.where = where;
			this.quantity = quantity;
			this.d = d;
		}

	}
}
