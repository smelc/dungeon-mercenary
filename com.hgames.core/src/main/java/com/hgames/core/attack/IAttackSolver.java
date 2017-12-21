package com.hgames.core.attack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.IRace.Intelligence;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.IAttacker.AttackerKind;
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
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.UnreadableExplanation;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI;
import com.hgames.core.scheduling.BombOrBarrelEvent;
import com.hgames.core.status.BurntKind;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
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
public interface IAttackSolver {

	public IAttacker getAttacker();

	/**
	 * The level where {@code this} is happening when it was created.
	 * 
	 * <p>
	 * Deprecated, because it is better to always retrieve the Level<?> from
	 * {@link IAnimate}.
	 * </p>
	 */
	@Deprecated
	public /* @Nullable */ Level<?> getLevel();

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
	 * @return Elements killed during {@link #solve()}.
	 */
	public Set<IAnimate> getKills();

	public void addSpatter(Spatter spatter);

	public void addAnimation(IAnimation a);

	public void addInfo(String info);

	public void addInfo(String info, IColor color);

	public void addInfo(IColoredString<IColor> info);

	public void addInfos(List<? extends IColoredString<IColor>> others);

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
	public static abstract class Skeleton<T, U extends IAttacker> implements IAttackSolver {

		protected final Game<T> game;
		protected final Global global;

		protected final U attacker;

		/**
		 * Elements killed by the call to {@link #solve()}. Lazily allocated.
		 */
		private/* @Nullable */Set<IAnimate> killeds;

		/** Lazily allocated */
		private/* @Nullable */List<IAnimation> animations;

		/** Lazily allocated */
		private/* @Nullable */List<IColoredString<IColor>> infos;

		/** The amount of blood spatter that this attack causes */
		private/* @Nullable */List<Spatter> bloodSpatter;

		protected final Set<IAnimate> doNotTellKill = new HashSet<IAnimate>();

		// False<->Sil styl, True<->brogue style. Both are fully
		// implemented.
		public final static Boolean ARMOR_DECREASES_HIT_PROBABILITY = Boolean.FALSE;

		public static final int SHIELD_ARMOR_PARRY_MULTIPLIER = 4;

		protected Skeleton(Game<T> game, U attacker) {
			this.game = game;
			this.global = game.getGlobal();
			this.attacker = attacker;
		}

		@Override
		public U getAttacker() {
			return attacker;
		}

		public Game<T> getGame() {
			return game;
		}

		@Deprecated
		@Override
		public final /* @Nullable */ Level<?> getLevel() {
			if (attacker == null)
				return null;
			switch (attacker.getAttackerKind()) {
			case ANIMATE_ELEMENT:
				final IAnimate animate = (IAnimate) attacker;
				return animate.getLevel();
			case BARREL:
			case BOMB:
			case POISON:
				return null;
			}
			throw Utils.newUnmatchedISE(attacker.getAttackerKind());
		}

		@Override
		public List<IAnimation> getAnimations() {
			if (animations == null)
				return Collections.emptyList();
			else
				return animations;
		}

		@Override
		public List<IColoredString<IColor>> getInfos() {
			if (infos == null)
				return Collections.emptyList();
			else
				return infos;
		}

		@Override
		public Set<IAnimate> getKills() {
			if (killeds == null)
				return Collections.emptySet();
			else
				return killeds;
		}

		private boolean armorReducedDamage = false;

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
		public int doDamages(IAttacker attacker_, IAnimate wounded, int damage_, boolean quietus) {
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
			if (!quietus && wounded.getMonsterKind().canBleed())
				contributeSpatter(c, damage, Direction.toGoTo(attacker_.toCoord(), c));
			if (wounded.isDead())
				addKill(wounded);
			else
				wakeUp(wounded);
			return damage;
		}

		protected boolean lastDamagesWereReducedByArmor() {
			return armorReducedDamage;
		}

		public void wakeUp(IAnimate wounded) {
			if (wounded.isPlayer())
				return;
			final AI woundedAI = wounded.getAI();
			final boolean sleeping = woundedAI.getState() == AI.AIState.SLEEPING;
			if (sleeping && visibleByPlayersFOV(wounded))
				addInfo(game.getMessages().wakesUp(wounded));
			/*
			 * Hitting a guarding monster can make him non-guarding (if non SMART). In any
			 * case, it'll hunt the attacker (see below).
			 */

			switch (attacker.getAttackerKind()) {
			case ANIMATE_ELEMENT:
				final IAnimate attackerAE = (IAnimate) attacker;
				/*
				 * We need this conditional, because sometimes monsters of the same team hit
				 * each other (bounce of Force runic).
				 */
				if (!attackerAE.getTeam().equals(wounded.getTeam()) && attackerAE.getTeam() != Team.NEUTRAL)
					woundedAI.startHunting(attackerAE,
							/* change state? */
							sleeping || wounded.getRace().getIntelligence() != Intelligence.SMART);
				if (attackerAE.isPlayer() && wounded.getTeam() != Team.NEUTRAL) {
					/* So that allies of players can use this information */
					final AI ai = attackerAE.getAI();
					ai.startHunting(wounded, true);
				}
				return;
			case BOMB:
			case BARREL:
			case POISON:
				/*
				 * Cannot make 'wounded' attack the bomb/barrel/poison.. but wake it up
				 * nonetheless
				 */
				if (sleeping)
					woundedAI.setWandering(null);
				return;
			}
			throw Utils.newUnmatchedISE(attacker.getAttackerKind());
		}

		@Override
		public List<IAttackSolver.Spatter> getSpatter() {
			if (bloodSpatter == null)
				return Collections.emptyList();
			else
				return Collections.unmodifiableList(bloodSpatter);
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
			if (animations == null)
				animations = new ArrayList<IAnimation>();
			animations.add(a);
		}

		@Override
		public final void addInfo(IColoredString<IColor> info) {
			if (infos == null)
				infos = new ArrayList<IColoredString<IColor>>();
			if (info == null)
				Global.errLog(Tags.INFOS, "Trying to add a null info to an instance of " + getClass().getSimpleName());
			else
				infos.add(info);
		}

		@Override
		public final void addKill(IAnimate ae) {
			if (killeds == null)
				killeds = new HashSet<IAnimate>(1);
			killeds.add(ae);
		}

		@Override
		public final void addDoNotTellKill(IAnimate kill) {
			doNotTellKill.add(kill);
		}

		@Override
		public final void addInfo(String info, IColor c) {
			if (infos == null)
				infos = new ArrayList<IColoredString<IColor>>();
			infos.add(IColoredString.Impl.create(info, c));
		}

		@Override
		public final void addInfo(String info) {
			addInfo(info, null);
		}

		public final void writeOrAddInfo(String info, boolean writeOrAdd) {
			if (writeOrAdd)
				game.getMessageService().write(info);
			else
				addInfo(info, null);
		}

		@Override
		public final void addInfos(List<? extends IColoredString<IColor>> others) {
			if (infos == null)
				infos = new ArrayList<IColoredString<IColor>>(others.size());
			infos.addAll(others);
		}

		public void explodeBarrelAt(Level<T> barrelLevel, Coord where, BarrelKind bk, boolean writeAsap) {
			if (bk.isExplosive())
				/* May explode nearby barrels */
				/* Cannot honor 'writeAsap' */
				game.getScheduler()
						.execute(new BombOrBarrelEvent<T>(game, barrelLevel, new BarrelAboutToBlow(where, bk)));
			else {
				final IMapCell mc = barrelLevel.grid.getCellAt(where);
				switch (mc.getMapCellKind()) {
				case CHASM:
				case WALL:
					Global.infoLog(Tags.GAME, "Not exploding a barrel on a " + mc.getMapCellKind());
					return;
				case FLOOR:
					final Floor floor = (Floor) mc;
					if (floor.hasBarrel()) {
						floor.removeBarrel();
						final ILevelFovService fov = barrelLevel.getFovService();
						if (Boolean.TRUE.equals(fov.visibleByPlayersFOV(where)))
							writeOrAddInfo(game.getMessages().theBarrelBlowsUp(), writeAsap);
					} else
						Global.infoLog(Tags.GAME, "I thought I would find a barrel at " + where.x + "," + where.y
								+ ", but maybe it got blown up in a massive explosion ?");
					return;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		}

		public void burnStuffDown(Level<?> doorLevel, Coord c, BurntKind bk, boolean writeAsap) {
			switch (bk) {
			case DOOR:
				burnDoorDown(doorLevel, c, writeAsap);
				return;
			case TEXT_NOTE:
				burnParchmentDown(doorLevel, c, writeAsap);
				return;
			}
			throw Exceptions.newUnmatchedISE(bk);
		}

		private Boolean isAttackerVisible;

		public final boolean isAttackerVisible() {
			if (isAttackerVisible == null) {
				/* Need to compute it */
				if (attacker != null) {
					switch (attacker.getAttackerKind()) {
					case ANIMATE_ELEMENT:
						final IAnimate a = (IAnimate) attacker;
						if (a.isPlayer())
							isAttackerVisible = true;
						else {
							final Level<?> l = a.getLevel();
							final ILevelFovService fov = l.getFovService();
							isAttackerVisible = l != null
									&& Boolean.TRUE.equals(fov.visibleByPlayersFOV(a.getX(), a.getY()));
						}
						break;
					case BARREL:
					case BOMB:
					case POISON:
						break;
					}
				}
				if (isAttackerVisible == null)
					isAttackerVisible = false;
				assert isAttackerVisible != null;
			}
			return isAttackerVisible;
		}

		public boolean visibleByPlayersFOV(IAnimate a) {
			if (a.isPlayer())
				return true;
			final Coord c = a.toCoord();
			final Level<?> l = a.getLevel();
			if (l == null) {
				// assert false;
				return false;
			}
			final ILevelFovService fov = l.getFovService();
			return c != null && l != null && Boolean.TRUE.equals(fov.visibleByPlayersFOV(c));
		}

		/** @return {@code a} if visible from the players, else null. */
		public /* @Nullable */ IAnimate filterByPlayersVisibility(IAnimate a) {
			return visibleByPlayersFOV(a) ? a : null;
		}

		private void burnDoorDown(Level<?> doorLevel, Coord c, boolean writeAsap) {
			final boolean done = burnDoorDown0(doorLevel, c, writeAsap);
			if (!done) {
				Global.infoLog(Tags.GAME, "I though there would be a door to burn down at " + c
						+ ", but it may have changed asynchonously");
			}
		}

		private boolean burnDoorDown0(Level<?> doorLevel, Coord c, boolean writeAsap) {
			if (doorLevel == null)
				return false;
			final IMapCell mc = doorLevel.getMapCellAt(c);
			if (mc == null)
				return false;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasDoor()) {
					floor.removeDoor();
					final ILevelFovService fov = doorLevel.getFovService();
					if (Boolean.TRUE.equals(fov.visibleByPlayersFOV(c)))
						writeOrAddInfo(game.getMessages().theWhatBurns(BurntKind.DOOR), writeAsap);
					return true;
				} else
					return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}

		private void burnParchmentDown(Level<?> parchmentLevel, Coord c, boolean writeAsap) {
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
						"I was supposed to burn a parchment down at " + c + " in level " + parchmentLevel.depth
								+ ", but there isn't a wall here. It's likely okay if the level changed recently.");
				return;
			case WALL:
				final IMapCell.Wall wall = (IMapCell.Wall) mc;
				switch (wall.getWallKind()) {
				case TEXT_NOTE:
					final TextNote tn = (TextNote) wall;
					final boolean done = tn.setUnreadable(UnreadableExplanation.BURNT, false);
					if (done && Boolean.TRUE.equals(parchmentLevel.getFovService().visibleByPlayersFOV(c))) {
						writeOrAddInfo(game.getMessages().theWhatBurns(BurntKind.TEXT_NOTE), writeAsap);
					}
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
							"I was supposed to burn a parchment down at " + c + " in level " + parchmentLevel.depth
									+ ", but there's this wall: " + wall.getWallKind()
									+ " here. It's likely okay if the level changed recently.");
					return;
				}
				throw Exceptions.newUnmatchedISE(wall.getWallKind());
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}

		/**
		 * Contributes to spatter.
		 * 
		 * @param damages
		 *            The damages done.
		 */
		protected void contributeSpatter(Coord where, int damages, /* @Nullable */Direction d) {
			addSpatter(new Spatter(where, damages < 7 ? 1 : (damages / 7), d));
		}

		protected boolean isAttackerInDanger() {
			switch (attacker.getAttackerKind()) {
			case BARREL:
			case BOMB:
			case POISON:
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
				return true;
			case HUNTING:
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
				if (visibleByPlayersFOV(wounded))
					game.getMessageService().write(game.getMessages().protectionProtects(wounded, absorb, vanishes));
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
				if (ARMOR_DECREASES_HIT_PROBABILITY)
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
