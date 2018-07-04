package com.hgames.core.attack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.IAttackSolver.Trigger;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.ImpossibleSlithing;
import com.hgames.core.monster.MKind;
import com.hgames.core.move.MoveOption;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * A spinoff of {@link ContactAttackSolver}.
 * 
 * @author smelC
 */
class ContactSpecialAttackSolver<I extends ILevelIdentifier, T> {

	final BinaryAttackSolver<I, T> cac;

	ContactSpecialAttackSolver(BinaryAttackSolver<I, T> cac) {
		this.cac = cac;
	}

	/**
	 * @param w
	 * @return Whether {@code w}'s special attack was done.
	 */
	boolean applySpecial(Weapon w) {
		if (!specialApplies(w, false))
			return false;

		final Attributes attrs = cac.attacker.getAttributes();
		/*
		 * This condition avoids having it multiple times when swinging an axe
		 */
		if (!attrs.hasEffect(EffectKind.SPECIAL_ATTACK_COOLDOWN))
			attrs.addTemporaryEffect(EffectKind.SPECIAL_ATTACK_COOLDOWN, -1);

		final WeaponKind wk = w.getWeaponKind();
		assert wk.hasSpecialAttack(); // by specialApplies

		final Game<I, T> game = cac.getGame();

		/* The special capacity triggers */
		switch (wk.toSpecialAttackKind()) {
		case DAGGER: {
			final int damages = cac.attacked.getHealth();
			cac.attacked.kill();
			cac.addKill(cac.attacked);
			final IColor redish = Colors.MESSAGES_REDISH;
			final IMessages messages = game.getMessages();
			if (cac.isAnyVisible())
				cac.addInfo(messages.slitThroatOf(cac.attacker, cac.attacked), redish);
			final int vampLevel = w.getLevel(RunicKind.VAMPIRISM);
			if (0 < vampLevel)
				cac.handleVampirism(vampLevel, Trigger.WEAPON, damages, w);
			if (attrs.hasEffect(EffectKind.DASH_COOLDOWN)) {
				attrs.removeEffect(EffectKind.DASH_COOLDOWN);
				if (cac.attacker.isPlayer())
					cac.addInfo(messages.dashCoolDownAfterSpecialDaggerAttack(), RunicKind.FORCE.getColor());
			}
			/* Previous message will suffice */
			cac.addDoNotTellKill(cac.attacked);
			if (cac.isAttackedVisible())
				/* Record animation */
				cac.addAnimation(new IAnimation.Tint(cac.attacked, redish, Boolean.FALSE));
			return true;
		}
		case AXE:
		case FALCHION: {
			final List<IAnimate> toPush = toPush(true);
			final Coord attackerCoord = cac.attacker.toCoord();
			final Coord defenderCoord = cac.attacked.toCoord();
			if (toPush != null && attackerCoord.isAdjacent(defenderCoord)) {
				final IMessages messages = game.getMessages();
				final Direction pushDir = attackerCoord.toGoTo(defenderCoord);
				/*
				 * Iterate over pushed monsters backward, to push first the most-outwards
				 * monsters
				 */
				final int nbp = toPush.size();
				@SuppressWarnings("unchecked")
				final Level<I, T> level = (Level<I, T>) cac.attacker.getLevel();
				if (level == null) {
					assert false;
					return false;
				}
				final LinkedList<IAnimation> animations = new LinkedList<IAnimation>();
				for (int i = nbp - 1; 0 <= i; i--) {
					final IAnimate pushed = toPush.get(i);
					final Coord pushedCoord = pushed.toCoord();
					final boolean done = level.move(game, pushed, pushedCoord.translate(pushDir).translate(pushDir));
					if (!done)
						/* An error message was written already */
						return i < nbp - 1;
					animations.addFirst(
							new IAnimation.Tint(level, pushedCoord, IDescriptions.Skeleton.PROTECTION, Boolean.FALSE));
					cac.addInfo(messages.afraidOfYourSwingTheFooMustBackAway(pushed), null);
				}
				/* Special done correctly */
				if (!animations.isEmpty()) {
					// We want a sequential animation, since the monsters
					// push each other.
					game.getAnimationsPerformer().enqueueAnimation(IAnimation.Sequence.create(animations));
				}
				return true;
			} else {
				Global.log(Tags.COMBAT,
						"It seemed I could use the axe/falchion's special, but ultimately it wasn't possible", true);
				return false;
			}
		}
		case SWORD: {
			/*
			 * Do not write 'You cut the foo' message, since the next message will tell it.
			 */
			cac.dealDamage(w, false);
			if (cac.isAnyVisible()) {
				cac.addInfo(game.getMessages().youRushOnTheFooAndDealADevastatingBlow(cac.attacked));
				cac.addAnimation(new IAnimation.Tint(cac.attacked, Potion.TELEPATHY.getIColor(), Boolean.FALSE));
			}
			return true;
		}
		}
		throw Utils.newUnmatchedISE(wk.toSpecialAttackKind());
	}

	/* Must be coherent with 'hasSpecial' */
	boolean specialApplies(/* @Nullable */Weapon w, boolean log) {
		if (w == null)
			return false;
		else {
			final Attributes attrs = cac.attacker.getAttributes();
			/*
			 * The right-hand side allows the effect of an axe to work in recursive solvers
			 */
			if (attrs.hasEffect(EffectKind.SPECIAL_ATTACK_COOLDOWN)
					&& !attrs.justAdded(EffectKind.SPECIAL_ATTACK_COOLDOWN))
				return false;

			final WeaponKind wk = w.getWeaponKind();
			if (!wk.hasSpecialAttack())
				return false;

			switch (wk.toSpecialAttackKind()) {
			case AXE:
			case FALCHION:
				/* Can the opponent be pushed back ? */
				return toPush(false) != null;
			case DAGGER:
				final MKind mk = cac.attacked.getMonsterKind();
				final ImpossibleSlithing is = mk.getSlithingImpossibility();
				if (is == null)
					return true;
				else {
					final Game<I, T> game = cac.getGame();
					if (cac.attacker.isPlayer() && log)
						game.getMessageService().write(game.getMessages().youCannotSlitTheFooThroat(cac.attacked, is));
					return false;
				}
			case SWORD:
				/*
				 * So that the sword special can never trigger from "ContactAttackSolver", but
				 * only from the SwordSpecialAttackSolver. That's this way because the sword
				 * special attack is handled outside the normal "ContactAttackSolver". Without
				 * that, it is possible to do the sword special attack when adjacent to a
				 * monster.
				 */
				return cac instanceof SwordSpecialAttackSolver ? true : false;
			}
			throw Utils.newUnmatchedISE(wk.toSpecialAttackKind());
		}
	}

	/**
	 * @param fill
	 * @return {@code null} if {@code attacked} cannot be pushed by {@code attacker}
	 *         , otherwise the monsters to push, <b>in the reverse order in which to
	 *         push them</b>, if {@code fill} is {@code true} (otherwise an empty
	 *         list if returned).
	 */
	private /* @Nullable */ List<IAnimate> toPush(boolean fill) {
		IAnimate toPush = cac.attacked;
		/*
		 * It can be pushed back if there are two empty cells behind him, or if the
		 * monster behind him can be pushed back too. We require two cells, so that the
		 * monster can be pushed back away two cells. Otherwise, because it is the
		 * monster's turn right away, he closes the distance again; making stupid
		 * players think the special attack did nothing.
		 */
		final Coord attackerCoord = cac.attacker.toCoord();
		final Coord defenderCoord = cac.attacked.toCoord();
		if (!attackerCoord.isAdjacent(defenderCoord))
			/* It should not happen, but being safe */
			return null;
		final Level<?, ?> level = cac.attacker.getLevel();
		if (level == null) {
			assert false;
			return null;
		}
		final int width = level.getWidth();
		final int height = level.getHeight();
		final Direction pushdir = attackerCoord.toGoTo(defenderCoord);
		/* Compute the first cell behind the line of monsters */
		Coord firstFree = null;
		final List<IAnimate> result = fill ? new ArrayList<IAnimate>() : Collections.<IAnimate>emptyList();
		search: while (toPush != null) {
			final Coord destination = toPush.toCoord().translate(pushdir);
			final IMapCell sge = level.getMapCellAt(destination);
			if (sge == null)
				/* Out of bound */
				return null;
			switch (sge.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
				final IAnimate walker = stack.getWalker();
				if (walker == null) {
					if (fill)
						result.add(toPush);
					firstFree = destination;
					break search;
				} else {
					if (fill)
						result.add(toPush);
					toPush = walker;
					continue search;
				}
			case WALL:
				/* A wall blocks the push */
				return null;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}

		assert firstFree != null;
		final Coord last = firstFree.translate(pushdir);
		if (last.x < 0 || last.y < 0 || width <= last.x || height <= last.y)
			/* Out of bounds */
			return null;
		final IMapCell sge = level.getMapCellAt(last);
		assert sge != null;
		switch (sge.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
			if (stack.getWalker() != null)
				return null;
			else
				return result;
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	/**
	 * @param right
	 *            Whether this is for the right hand.
	 */
	static boolean specialRequested(/* @Nullable */ MoveOption moption, IAnimate attacker, boolean right) {
		if (moption == null)
			return false;

		if (right) {
			/*
			 * Right-hand weapon. Special is requested if right-Alt is pushed or left-Alt
			 * but left-hand has no special.
			 */
			if (moption.rspecial)
				return true;
			else
				return moption.lspecial && !hasSpecial(attacker.getInventory().getSecondHand());
		} else {
			/*
			 * Left-hand weapon. Special is requested if left-Alt is pushed or right-Alt but
			 * right-hand has no special.
			 */
			if (moption.lspecial)
				return true;
			else
				return moption.rspecial && !hasSpecial(attacker.getInventory().getFirstHand());
		}
	}

	/* Must be coherent with 'specialApplies' */
	private static boolean hasSpecial(ItemWithRunics iwr) {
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
			return w.getWeaponKind().hasSpecialAttack();
		}
		throw Exceptions.newUnmatchedISE(iwr.getIWRKind());
	}

}
