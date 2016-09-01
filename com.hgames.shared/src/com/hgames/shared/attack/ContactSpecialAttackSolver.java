package com.hgames.shared.attack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.attack.ContactAttackSolver.Trigger;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.messages.IDescriptions;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.move.MoveOption;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * A spinoff of {@link ContactAttackSolver}.
 * 
 * @author smelC
 */
class ContactSpecialAttackSolver<T> {

	final ContactAttackSolver<T> cac;

	ContactSpecialAttackSolver(ContactAttackSolver<T> cac) {
		this.cac = cac;
	}

	/**
	 * @param w
	 * @return Whether {@code w}'s special attack was done.
	 */
	boolean applySpecial(IWeapon w, boolean rightHand) {
		if (!specialApplies(w))
			return false;

		final Attributes attrs = cac.attacker.getAttributes();
		/*
		 * This condition avoids having it multiple times when swinging an axe
		 */
		if (!attrs.hasEffect(TemporaryEffectKind.SPECIAL_ATTACK_COOLDOWN))
			attrs.addTemporaryEffect(TemporaryEffectKind.SPECIAL_ATTACK_COOLDOWN, -1);

		/* The special capacity triggers */
		switch (w.getWeaponKind()) {
		case DAGGER: {
			final int damages = cac.attacked.getHealth();
			cac.attacked.kill();
			cac.addKill(cac.attacked);
			final HColorCenter<T> hcc = cac.game.getColorCenter();
			final T redish = hcc.getMessagesRedish();
			final Global global = cac.game.getGlobal();
			final IMessages messages = global.messages;
			cac.addInfo(messages.slitThroatOf(cac.attacker, cac.attacked), redish);
			final int vampLevel = w.getLevel(RunicKind.VAMPIRISM);
			if (0 < vampLevel)
				cac.handleVampirism(vampLevel, global.detailRNG, Trigger.WEAPON, damages, w);
			if (attrs.hasEffect(TemporaryEffectKind.DASH_COOLDOWN)) {
				attrs.removeEffects(TemporaryEffectKind.DASH_COOLDOWN);
				cac.addInfo(messages.dashCoolDownAfterSpecialDaggerAttack(),
						hcc.get(RunicKind.FORCE.getColor()));
			}
			/* Previous message will suffice */
			cac.doNotTellKill.add(cac.attacked);
			/* Record animation */
			cac.addAnimation(new IAnimation.Tint(cac.attacked.getLevel(), 1, cac.attacked.toCoord(),
					hcc.toIColor(redish), false));
			return true;
		}
		case AXE:
		case FALCHION: {
			final List<IAnimateElement> toPush = toPush(true);
			final Coord attackerCoord = cac.attacker.toCoord();
			final Coord defenderCoord = cac.attacked.toCoord();
			if (toPush != null && attackerCoord.isAdjacent(defenderCoord)) {
				final IMessages messages = cac.game.getGlobal().messages;
				final Direction pushDir = attackerCoord.toGoTo(defenderCoord);
				/*
				 * Iterate over pushed monsters backward, to push first the
				 * most-outwards monsters
				 */
				final int nbp = toPush.size();
				final LinkedList<IAnimation> animations = new LinkedList<IAnimation>();
				for (int i = nbp - 1; 0 <= i; i--) {
					final IAnimateElement pushed = toPush.get(i);
					final Coord pushedCoord = pushed.toCoord();
					final boolean done = cac.level.move(cac.game, pushed,
							pushedCoord.translate(pushDir).translate(pushDir));
					if (!done)
						/* An error message was written already */
						return i < nbp - 1;
					animations.addFirst(new IAnimation.Tint(cac.level, -1, pushedCoord,
							IDescriptions.Skeleton.PROTECTION, false));
					cac.addInfo(messages.afraidOfYourSwingTheFooMustBackAway(pushed), null);
				}
				/* Special done correctly */
				if (!animations.isEmpty())
					cac.game.addAnimation(IAnimation.Sequence.create(cac.level, animations, false));
				return true;
			} else {
				Global.log(Tags.COMBAT,
						"It seemed I could use the falchion's special, but ultimately it wasn't possible",
						true);
				return false;
			}
		}
		case SWORD: {
			/*
			 * Do not write 'You cut the foo' message, since the next message
			 * will tell it.
			 */
			cac.dealDamage(cac.global.detailRNG, w, rightHand, false);
			cac.addInfo(cac.global.messages.youRushOnTheFooAndDealADevastatingBlow(cac.attacked));
			cac.addAnimation(new IAnimation.Tint(cac.level, -1, cac.attacked.toCoord(),
					PotionKind.TELEPATHY.toIColor(), false));
			return true;
		}
		case GREAT_AXE:
		case HAMMER:
		case MONSTER_ONLY:
		case WARHAMMER:
			/* No special */
			return false;
		}
		throw Utils.newUnmatchedISE(w.getWeaponKind());
	}

	/* Must be coherent with 'ContactAttackSolver::hasSpecial' */
	boolean specialApplies(/* @Nullable */IWeapon w) {
		if (w == null)
			return false;
		else {
			final Attributes attrs = cac.attacker.getAttributes();
			/*
			 * The right-hand side allows the effect of an axe to work in
			 * recursive solvers
			 */
			if (attrs.hasEffect(TemporaryEffectKind.SPECIAL_ATTACK_COOLDOWN)
					&& !attrs.justAdded(TemporaryEffectKind.SPECIAL_ATTACK_COOLDOWN))
				return false;

			switch (w.getWeaponKind()) {
			case AXE:
			case FALCHION:
				/* Can the opponent be pushed back ? */
				return toPush(false) != null;
			case DAGGER:
				return cac.attacked.getMonsterKind().hasThroat();
			case SWORD:
				/*
				 * So that the sword special can never trigger from
				 * "ContactAttackSolver", but only from the
				 * SwordSpecialAttackSolver. That's this way because the sword
				 * special attack is handled outside the normal
				 * "ContactAttackSolver". Without that, it is possible to do the
				 * sword special attack when adjacent to a monster.
				 */
				return cac instanceof SwordSpecialAttackSolver ? true : false;
			case GREAT_AXE:
			case HAMMER:
			case MONSTER_ONLY:
			case WARHAMMER:
				return false;
			}
			throw Utils.newUnmatchedISE(w.getWeaponKind());
		}
	}

	/**
	 * @param fill
	 * @return {@code null} if {@code attacked} cannot be pushed by
	 *         {@code attacker} , otherwise the monsters to push, <b>in the
	 *         reverse order in which to push them</b>, if {@code fill} is
	 *         {@code true} (otherwise an empty list if returned).
	 */
	private /* @Nullable */ List<IAnimateElement> toPush(boolean fill) {
		IAnimateElement toPush = cac.attacked;
		/*
		 * It can be pushed back if there are two empty cells behind him, or if
		 * the monster behind him can be pushed back too. We require two cells,
		 * so that the monster can be pushed back away two cells. Otherwise,
		 * because it is the monster's turn right away, he closes the distance
		 * again; making stupid players think the special attack did nothing.
		 */
		final Coord attackerCoord = cac.attacker.toCoord();
		final Coord defenderCoord = cac.attacked.toCoord();
		if (!attackerCoord.isAdjacent(defenderCoord))
			/* It should not happen, but being safe */
			return null;
		final int width = cac.level.grid.map.length;
		final int height = width == 0 ? 0 : cac.level.grid.map[0].length;
		final Direction pushdir = attackerCoord.toGoTo(defenderCoord);
		/* Compute the first cell behind the line of monsters */
		Coord firstFree = null;
		final List<IAnimateElement> result = fill ? new ArrayList<IAnimateElement>()
				: Collections.<IAnimateElement> emptyList();
		search: while (toPush != null) {
			final Coord destination = toPush.toCoord().translate(pushdir);
			if (destination.x < 0 || destination.y < 0 || width <= destination.x || height <= destination.y)
				return null;
			final IStackedGridElements sge = cac.level.grid.map[destination.x][destination.y];
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				final IAnimateElement walker = stack.getWalker();
				final IAnimateElement rider = stack.getRider();
				if (walker == null && rider == null) {
					if (fill)
						result.add(toPush);
					firstFree = destination;
					break search;
				} else {
					if (fill)
						result.add(toPush);
					toPush = walker == null ? rider : walker;
					continue search;
				}
			case WALL:
				/* A wall blocks the push */
				return null;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}

		assert firstFree != null;
		final Coord last = firstFree.translate(pushdir);
		if (last.x < 0 || last.y < 0 || width <= last.x || height <= last.y)
			/* Out of bounds */
			return null;
		final IStackedGridElements sge = cac.level.grid.map[last.x][last.y];
		switch (sge.getKind()) {
		case STACKABLE:
			final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
			if (stack.getWalker() != null || stack.getRider() != null)
				return null;
			else
				return result;
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedISE(sge.getKind());
	}

	/**
	 * @param right
	 *            Whether this is for the right hand.
	 */
	static boolean specialRequested(MoveOption moption, IAnimateElement attacker, boolean right) {
		if (moption == null)
			return false;

		if (right) {
			/*
			 * Right-hand weapon. Special is requested if right-Alt is pushed or
			 * left-Alt but left-hand has no special.
			 */
			if (moption.rspecial)
				return true;
			else
				return moption.lspecial
						&& !ContactAttackSolver.hasSpecial(attacker.getInventory().getSecondHand());
		} else {
			/*
			 * Left-hand weapon. Special is requested if left-Alt is pushed or
			 * right-Alt but right-hand has no special.
			 */
			if (moption.lspecial)
				return true;
			else
				return moption.rspecial
						&& !ContactAttackSolver.hasSpecial(attacker.getInventory().getFirstHand());
		}
	}
}
