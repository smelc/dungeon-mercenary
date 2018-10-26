package com.hgames.core.ai;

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
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class Wandering {

	/** This method can be called whatever the current state of {@code mte} */
	public static <I extends ILevelIdentifier, T> void startWander(AIForAll<I, T> mte) {
		/* Take target from group, if any */
		Coord target = getWanderingTargetFromGroup(mte);
		if (target == null)
			target = chooseWanderingTarget(mte);
		if (target == null)
			return;
		startWanderTo(mte, target);
	}

	static void startWanderTo(AIForAll<?, ?> mte, /* @Nullable */Coord target) {
		if (target == null)
			return;
		final IAnimate monster = mte.getAnimate();
		final Level<?, ?> level = monster.getLevel();
		if (level == null)
			return;
		final Queue<Coord> path = level.getMapService().getAStarSearch(monster).path(monster.toCoord(), target);
		// assert pathAvoidWalls(level, path.toArray());
		if (path == null || path.isEmpty()) {
			/* Beuh, stuck */
			return;
		}
		final AI mas = monster.getAI();
		mas.setWandering(path);

		tryWander(mte, true);
	}

	/** @return true if frustration peaked and nothing was done about it */
	static <I extends ILevelIdentifier, T> boolean tryWander(AIForAll<I, T> aif,
			boolean wanderAnywhereIfTooMuchFrustrated) {
		final AI ai = aif.getAnimate().getAI();
		final AIState state = ai.getState();
		assert state == AIState.WANDERING || state == AIState.WANDERING_TO_ANOTHER_LEVEL;
		if (castSpell(aif))
			return false;
		final IAnimate animate = aif.getAnimate();
		final Level<?, ?> level = animate.getLevel();
		final boolean increaseFrustation;
		if (level == null)
			increaseFrustation = true;
		else {
			final /* @Nullable */ IAnimate followed = ai.getFollowed();
			@SuppressWarnings("unchecked")
			final Level<I, ?> followedLevel = followed == null ? null : (Level<I, ?>) followed.getLevel();
			if (state == AIState.WANDERING_TO_ANOTHER_LEVEL && aif.trySwoop(followedLevel))
				increaseFrustation = false;
			else
				increaseFrustation = aif.followPath(level, ai, false);
		}
		if (increaseFrustation) {
			ai.incFrustation(false);
			final boolean tooMuchFrustrated = aif.tooMuchFrustrated();
			if (tooMuchFrustrated) {
				if (wanderAnywhereIfTooMuchFrustrated) {
					resetGroupWandering(aif);
					/* Because solution was resolved */
					return false;
				} else
					return true;
			} else
				return false;
		} else {
			ai.resetFrustration(false);
			return false;
		}
	}

	protected static /* @Nullable */Coord chooseWanderingTarget(AIForAll<?, ?> mte) {
		final IAnimate monster = mte.getAnimate();
		final Level<?, ?> current = monster.getLevel();
		if (current == null)
			/* Weird */
			return null;
		final Coord gtarget = getWanderingTargetFromGroup(mte);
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
			possibleCells = current.getWalkables(monster.getMonsterKind().moverKind);
		} else {
			/* Honor the zone */
			possibleCells = zone.getAll(false);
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
	private static void resetGroupWandering(AIForAll<?, ?> aif) {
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
	private static <I extends ILevelIdentifier, T> boolean castSpell(AIForAll<I, T> ai) {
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
					final Game<I, T> game = ai.getGame();
					final SpellSolver<I, T> solver = new SpellSolver<I, T>(game, animate, animate.toCoord(), spell,
							null);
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
			case DARK_INVOCATION:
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

	private static /* @Nullable */ Coord getWanderingTargetFromGroup(AIForAll<?, ?> ai) {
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
			case HUNTING_TO_ANOTHER_LEVEL:
			case PRAYING:
			case SLEEPING:
				continue;
			case GUARDING:
			case WANDERING:
			case WANDERING_TO_ANOTHER_LEVEL:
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
