package com.hgames.core.gridelement;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.effect.Effect;
import com.hgames.core.effect.EffectColorClient;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.HatchingEggEffect;
import com.hgames.core.effect.ManyColorsEffect;
import com.hgames.core.game.Game;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.effect.IEffect;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * Static methods about {@link IAnimate}.
 * 
 * @author smelC
 */
public class Animates {

	private static final MutableInt MANY_COLORS_CONTRIB = MutableInt.create(0);

	public static boolean allIn(/* @Nullable */ List<IAnimate> animates, Zone z) {
		if (animates == null)
			return true;
		final int sz = animates.size();
		for (int i = 0; i < sz; i++) {
			final IAnimate animate = animates.get(i);
			if (animate == null)
				continue;
			if (!z.contains(animate.toCoord()))
				return false;
		}
		return true;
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

	/** @return Whether a member of {@code animates} is at {@code c} */
	public static boolean anyIsAt(/* @Nullable */ List<IAnimate> animates, Coord c) {
		if (animates == null)
			return false;
		final int sz = animates.size();
		for (int i = 0; i < sz; i++) {
			final IAnimate animate = animates.get(i);
			if (animate == null)
				continue;
			if (animate.getX() == c.x && animate.getY() == c.y)
				return true;
		}
		return false;
	}


	/**
	 * @param ms
	 * @param animate
	 * @param manyColorsContribution
	 */
	public static void applyManyColorsDrain(IMessageService ms, IMessages msgs, IAnimate animate,
			int manyColorsContribution) {
		if (manyColorsContribution <= 0)
			return;
		final int health = animate.getHealth();
		if (health <= 1)
			/* Cannot drain */
			return;
		final int lifeDrained = Math.min(health - 1, manyColorsContribution);
		final int resultingHealth = health - lifeDrained;
		animate.setHealth(resultingHealth);
		if (animate.isPlayer())
			ms.write(msgs.youFeelThatTheMagnificientColorAuraAroundYouDrainSomeOfYourLife());
	}

	public static boolean canMove(IAnimate animate) {
		if (isParalyzed(animate))
			return false;
		if (animate.getMonsterKind().isImmobile)
			return false;
		if (isLayingEgg(animate))
			return false;
		if (isReloading(animate))
			return false;
		return true;
	}

	public static short critical(/*@Nullable*/ IAnimate animate, /*@Nullable*/ Weapon w,
			/*@Nullable*/ List<Pair<Short, String>> buf, /*@Nullable*/ IMessages msgs) {
		assert buf == null == (msgs == null);
		short base = 20;
		if (buf != null)
			buf.add(Pair.of(Short.valueOf(base), msgs.bundle_get("stat_base")));
		if (w == null || animate == null) return base;
		final IInventory inventory = animate.getInventory();
		final int mod = inventory == null ? 0 : inventory.getSumOfWornRings(RingKind.DEXTERITY);
		if (0 < mod && buf != null) {
			final List<Ring> worn = inventory.getWornRings(RingKind.DEXTERITY);
			final int nbw = worn.size();
			assert 0 < nbw;
			for (int i = 0; i < nbw; i++) {
				final Ring ring = worn.get(i);
				String text = msgs.bundle_get("ring_" + RingKind.DEXTERITY.name());
				if (1 < nbw)
					text += " #" + String.valueOf(i + 1);
				buf.add(Pair.of(Short.valueOf((short) ring.getVanillaLevel()), text));
			}
		}
		return (short) (base - mod);
	}

	/**
	 * @param animate
	 * @return Whether {@code animate} drank a {@link Potion STONE_HEART} potion.
	 */
	public static boolean drankStoneHeart(IAnimate animate) {
		final Attributes attrs = animate.getAttributes();
		return attrs != null && attrs.hasEffect(EffectKind.STONE_HEART);
	}

	/**
	 * @param animates
	 * @param possibles
	 * @return The first member of {@code animates} whose {@lini Mkind} is in {@code possibles}
	 */
	public static IAnimate find(List<IAnimate> animates, EnumSet<MKind> possibles) {
		if (animates == null) return null;
		final int sz = animates.size();
		for (int i = 0; i < sz; i++) {
			final IAnimate animate = animates.get(i);
			if (animate == null) continue;
			if (possibles.contains(animate.getMonsterKind())) return animate;
		}
		return null;
	}

	public static/* @Nullable */IColor getLightUnderFow(IAnimate ae) {
		if (ae.isPlayer())
			/* For the player, such lights are displayed above the fow */
			return null;
		else {
			final Attributes attrs = ae.getAttributes();
			final IColor paralysisLight = EffectKind.PARALYSIS.toColor(attrs.getLevel(EffectKind.PARALYSIS),
					EffectColorClient.MAP_OVERLAY);
			final IColor poisonLight = EffectKind.POISONED.toColor(attrs.getLevel(EffectKind.POISONED),
					EffectColorClient.MAP_OVERLAY);
			return ImmutableIColor.mean(paralysisLight, poisonLight);
		}
	}

	/**
	 * @param onlyReady
	 *            Whether to count only ready spells.
	 * @param ae
	 * @return The number of non-blank spells of {@code ae}.
	 */
	public static int getNbBrandedSpells(IAnimate ae, boolean onlyReady) {
		if (ae.isPlayer()) {
			final IInventory inventory = ae.getInventory();
			if (inventory == null)
				return 0;
			final List<Spell> spells = inventory.getSpells();
			if (spells == null)
				return 0;
			int result = 0;
			final int sz = spells.size();
			for (int i = 0; i < sz; i++) {
				final Spell spell = spells.get(i);
				if (spell != null && !spell.isBlank() && (!onlyReady || spell.isReady()))
					result++;
			}
			return result;
		} else {
			final Attributes attrs = ae.getAttributes();
			if (attrs == null)
				return 0;
			final SpellBook spellBook = attrs.getSpellBook();
			if (spellBook == null || spellBook.isEmpty())
				return 0;
			int result = 0;
			for (Spell spell : spellBook.getSpells()) {
				if (spell != null && !spell.isBlank() && (!onlyReady || spell.isReady()))
					result++;
			}
			return result;
		}
	}

	/**
	 * @param animate
	 * @return The index of the color of {@code animate} if it has
	 *         {@link EffectKind#MANY_COLORS} (valid in {@link Colors#MANY_COLORS}).
	 *         Otherwise something negative.
	 */
	public static int getManyColor(IAnimate animate) {
		final Attributes attrs = animate.getAttributes();
		if (attrs == null)
			return -1;
		final IEffect effect = attrs.getTemporaryEffect(EffectKind.MANY_COLORS);
		if (effect == null || effect.shouldBeRemoved())
			return -1;
		if (!(effect instanceof ManyColorsEffect)) {
			assert false;
			Utils.logUnexpectedType(Tags.GAME, effect, ManyColorsEffect.class);
			return -1;
		}
		return ((ManyColorsEffect) effect).getCurrentColor();
	}

	public static int getFuryLevel(IAnimate ae, boolean base, boolean totem) {
		final Attributes attrs = ae.getAttributes();
		return attrs == null ? 0 : attrs.getFuryLevel(base, totem);
	}

	public static int getRegeneration(IAnimate ae) {
		int result = 0;
		result += ae.getMonsterKind().regeneration;
		final Attributes attrs = ae.getAttributes();
		if (attrs != null && attrs.hasEffect(EffectKind.TOTEM_REGENERATION))
			result += MKind.MOUNTAIN_TROLL.regeneration;
		return result;
	}

	public static boolean wieldsShield(IAnimate ae) {
		final IInventory inventory = ae.getInventory();
		if (inventory == null) return false;
		return inventory.getSecondHand() instanceof Shield;
	}

	public static boolean isHasted(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		return attrs != null && attrs.hasEffect(EffectKind.TOTEM_HASTE);
	}

	public static boolean isHidden(IAnimate ae) {
		return !ae.getAttributes().discovered;
	}

	public static boolean isImmuneToSomething(IAnimate ae, boolean considerDynamics) {
		for (RunicKind rkind : RunicKind.values()) {
			if (ae.isImmuneTo(rkind, considerDynamics))
				return true;
		}
		return false;
	}

	public static boolean isLayingEgg(IAnimate animate) {
		final Effect effect = animate.getAttributes().getTemporaryEffect(EffectKind.LAYING_EGG);
		return effect != null && 0 < effect.nbActive();
	}

	public static boolean isNegated(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		return attrs != null && attrs.hasEffect(EffectKind.NEGATED);
	}

	public static boolean isOfManyColors(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		if (attrs == null)
			return false;
		if (attrs.hasEffect(EffectKind.MANY_COLORS))
			return true;
		return false;
	}

	public static boolean isParalyzed(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		return attrs != null && attrs.hasEffect(EffectKind.PARALYSIS);
	}

	public static boolean isPraying(IAnimate ae) {
		final AI ai = ae.getAI();
		return ai != null && ai.getState() == AIState.PRAYING;
	}

	public static boolean isPoisonedToDeath(IAnimate animate) {
		final Attributes attrs = animate.getAttributes();
		if (attrs == null)
			return false;
		final int duration = attrs.getPoisoningDuration();
		if (duration == 0)
			return false;
		return animate.getHealth() <= SpellKind.getPoisonCumulativeDamage(duration);
	}

	public static boolean isReloading(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		return attrs != null && attrs.hasEffect(EffectKind.RELOADING);
	}

	public static boolean isSlowedDown(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		if (attrs == null) return false;
		if (attrs.hasEffect(EffectKind.TOTEM_SLOWNESS)) return true;
		final int level = attrs.getLevel(EffectKind.SLOWNESS);
		if (1 < level)
			Global.errLog(Tags.GAME,
					EffectKind.SLOWNESS + " should not stack, but I'm seeing it " + level + " on " + ae + ".");
		return 1 <= level;
	}

	public static boolean layEggs(IAnimate animate) {
		if (animate == null) return false;
		final Attributes attrs = animate.getAttributes();
		if (attrs == null) return false;
		return attrs.hasSpellBook() && attrs.getSpellBook().hasSpell(SpellKind.LAY_EGG);
	}

	public static void setSleeping(IAnimate animate) {
		if (animate.isPlayer()) {
			Global.errLog(Tags.GAME, "A player should not be set sleeping. Not doing it.");
			return;
		}
		animate.getAI().setSleeping();
	}

	/**
	 * Beware, this call may remove {@code ae} from its level
	 * ({@link HatchingEggEffect}).
	 * 
	 * @param ae
	 * @return {@code true} if something changed.
	 */
	public static boolean tickTurn(Game<?, ?> game, IAnimate ae) {
		assert ae.hasLevel();
		boolean change = false;
		/*
		 * Despite the apparences, MANY_COLORS_CONTRIB is used only once, because first
		 * call can only do something in players (whose spells are in the inventory) and
		 * the second call can only do something in monsters (whose spells are in
		 * Attributes).
		 */
		Animates.MANY_COLORS_CONTRIB.i = 0;
		change |= ae.getInventory().tickTurn(Animates.getManyColor(ae),
				ae.isPlayer() ? Animates.MANY_COLORS_CONTRIB : null);
		final Attributes attrs = ae.getAttributes();
		if (attrs != null) {
			final int damages = attrs.getPoisoningDuration();
			final boolean wounded;
			if (0 < damages) {
				/*
				 * true: protection protects against poisoning. Why ? Because it's good for the
				 * gameplay (it'll save your life if you think about it).
				 */
				ae.dealDamage(damages, true);
				if (Global.DEBUG) {
					Global.infoLog(Tags.COMBAT, (ae.isPlayer() ? "You" : "The " + ae.getMonsterKind()) + " suffers "
							+ String.valueOf(damages) + " poison damage");
				}

				wounded = true;
			} else
				wounded = false;
			change |= wounded;
			assert ae.hasLevel();
			// FIXME CH Always pass Animates.MANY_COLORS_CONTRIB
			change |= attrs.tickTurn(game, ae, ae.isPlayer() ? null : Animates.MANY_COLORS_CONTRIB);
			assert change || ae.hasLevel();
		}
		if (!ae.hasLevel()) {
			/* Element got removed */
			assert change;
			return change;
		}
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		Animates.applyManyColorsDrain(ms, msgs, ae, Animates.MANY_COLORS_CONTRIB.i);
		assert Animates.MANY_COLORS_CONTRIB.i == 0 || change;
		Animates.MANY_COLORS_CONTRIB.i = 0;
		final int regen = Animates.getRegeneration(ae);
		if (0 < regen) {
			final int fh = ae.getFullHealth();
			final int h = ae.getHealth();
			if (h < fh)
				ae.setHealth(Math.min(fh, h + regen));
		}
		return change;
	}

	public static boolean wieldsLance(IAnimate animate) {
		if (animate == null) return false;
		final IInventory inventory = animate.getInventory();
		if (inventory == null) return false;
		final Weapon w1 = inventory.getFirstWieldedWeapon();
		if (w1 != null && w1.getWeaponKind() == WeaponKind.SPEAR) return true;
		final Weapon w2 = inventory.getSecondWieldedWeapon();
		return w2 != null && w2.getWeaponKind() == WeaponKind.SPEAR;
	}

}
