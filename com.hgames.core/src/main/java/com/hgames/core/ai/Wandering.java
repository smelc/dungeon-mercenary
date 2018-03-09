package com.hgames.core.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.Objects;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class Wandering {

	public static <T> void startWander(AIForAll<T> mte, Level<?> level) {
		/* Take target from group, if any */
		Coord target = getWanderingTarget(mte);
		if (target == null)
			target = chooseWanderingTarget(mte);
		if (target == null)
			return;
		startWander(mte, level, target);
	}

	static void startWander(AIForAll<?> mte, Level<?> level, /* @Nullable */Coord target) {
		if (target == null)
			return;
		final IAnimate monster = mte.getAnimate();
		final Queue<Coord> path = mte.getAStarSearch(level).path(monster.getX(), monster.getY(), target.x, target.y);
		if (Global.DEBUG && path != null) {
			switch (monster.getMonsterKind().toMoverKind()) {
			case FLYER:
			case WATERBORN:
				break;
			case WALKER:
				mte.checkPathIsOnFloorsOnly(true, new ArrayList<Coord>(path));
				break;
			}
		}
		// assert pathAvoidWalls(level, path.toArray());
		if (path == null || path.isEmpty()) {
			/* Beuh, stuck */
			return;
		}
		final AI mas = monster.getAI();
		mas.setWandering(path);

		tryWander(mte, level, true);
	}

	/** @return true if frustration peaked and nothing was done about it */
	static <T> boolean tryWander(AIForAll<T> ai, Level<?> level, boolean wanderAnywhereIfTooMuchFrustrated) {
		final AI mas = ai.getAnimate().getAI();
		assert mas.getState() == AIState.WANDERING;
		if (castSpell(ai))
			return false;
		final boolean increaseFrustation = ai.followPath(level, mas, false);
		if (increaseFrustation) {
			mas.incFrustation(false);
			final boolean tooMuchFrustrated = ai.tooMuchFrustrated();
			if (tooMuchFrustrated) {
				if (wanderAnywhereIfTooMuchFrustrated) {
					resetGroupWandering(ai);
					/* Because solution was resolved */
					return false;
				} else
					return true;
			} else
				return false;
		} else {
			mas.resetFrustration(false);
			return false;
		}
	}

	protected static /* @Nullable */Coord chooseWanderingTarget(AIForAll<?> mte) {
		final IAnimate monster = mte.getAnimate();
		final Level<?> current = monster.getLevel();
		if (current == null)
			/* Weird */
			return null;
		final Coord gtarget = getWanderingTarget(mte);
		if (gtarget != null)
			/* Take target from group */
			return gtarget;

		final AI ai = monster.getAI();
		final Zone zone = ai.getZone();
		final Team team = monster.getTeam();
		int frustration = 0;
		final Global global = mte.getGame().getGlobal();
		final List<Coord> possibleCells;
		if (zone == null) {
			possibleCells = current.getWalkables(monster.getMonsterKind().toMoverKind());
		} else {
			/* Honor the zone */
			possibleCells = zone.getAll();
		}

		while (frustration < 32) {
			final Coord candidate = global.detailRNG.getRandomElement(possibleCells);
			if (!current.extras.hasWalkerOfTeamAt(team, candidate.x, candidate.y))
				return candidate;
			frustration++;
		}

		/* Not found */
		return null;
	}

	/**
	 * This method's purpose is to avoid that a monster stay stuck because its
	 * target cannot be reached and needs to be removed from its group (if any),
	 * because otherwise it would get repicked from the groups' other members.
	 * 
	 * @param aif
	 */
	private static void resetGroupWandering(AIForAll<?> aif) {
		final IAnimate animate = aif.getAnimate();
		final AI ai = animate.getAI();
		assert ai.getState() == AIState.WANDERING;
		final Coord end = ai.getPathEnd();
		if (end == null) {
			assert false;
			return;
		}
		ai.setWandering(null);
		final IGroup group = animate.getGroup();
		if (group == null)
			return;
		for (IAnimate member : group.getMembers()) {
			final AI mai = member.getAI();
			if (mai == null || mai.getState() != AIState.WANDERING)
				/* This member was doing something else, do not disturb it */
				continue;
			if (Objects.equals(end, mai.getPathEnd(), true))
				/* Member was wandering to the same coordinate, invalidate it too. */
				mai.setWandering(null);
		}
	}

	/**
	 * Yes spells can be cast when wandering.
	 * 
	 * @return Whether a spell was cast.
	 */
	private static <T> boolean castSpell(AIForAll<T> ai) {
		final IAnimate animate = ai.getAnimate();
		final Attributes attrs = animate.getAttributes();
		if (attrs == null)
			return false;
		final SpellBook spellBook = attrs.getSpellBook();
		if (spellBook == null)
			return false;
		for (SpellKind sk : SpellKind.values()) {
			final Spell spell = spellBook.getSpell(sk);
			if (spell == null)
				continue;
			switch (sk) {
			case HEALTH:
				if (spell.isReady()) {
					final Game<T> game = ai.getGame();
					final SpellSolver<T> solver = new SpellSolver<T>(game, animate, animate.toCoord(), spell, null);
					solver.solve();
					game.resolve(solver, true);
					if (solver.wasCast())
						return true;
				}
				continue;
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case FORCE:
			case LAY_EGG:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				continue;
			}
			throw Exceptions.newUnmatchedISE(sk);
		}
		return false;
	}

	private static <T> /* @Nullable */ Coord getWanderingTarget(AIForAll<T> ai) {
		final IAnimate querier = ai.getAnimate();
		final /* @Nullable */ IGroup group = querier.getGroup();
		if (group == null)
			return null;
		final Set<IAnimate> members = group.getMembers();
		if (members == null) {
			assert false;
			Global.errLog(Tags.GAME, "Group has a null set of members");
			return null;
		}
		for (IAnimate member : members) {
			if (member == null) {
				assert false;
				Global.errLog(Tags.GAME, "Group has a null member");
				continue;
			}
			if (member.isDead() || member.equals(querier))
				continue;
			final AI memberAI = member.getAI();
			final AI.AIState ais = memberAI.getState();
			assert ais != null;
			if (ais == null)
				continue;
			switch (ais) {
			case HUNTING:
			case SLEEPING:
				continue;
			case GUARDING:
			case WANDERING:
				final Coord end = memberAI.getPathEnd();
				/* 'rhs': avoid getting stuck in packs */
				if (end != null && !oneOfThemIsAt(members, end))
					return end;
				if (ais == AIState.GUARDING) {
					final Coord guarded = memberAI.getGuarded();
					if (guarded != null)
						return guarded;
				}
				continue;
			}
			throw Utils.newUnmatchedISE(ais);
		}
		return null;
	}

	private static boolean oneOfThemIsAt(Iterable<? extends IAnimate> aes, Coord c) {
		for (IAnimate ae : aes) {
			if (ae.toCoord().equals(c))
				return true;
		}
		return false;
	}

}
