package com.hgames.core.ai;

import static com.hgames.core.level.LevelUtils.neighborTo;
import static com.hgames.core.level.LevelUtils.onMapCellKind;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.IRace.Intelligence;
import com.hgames.core.Utils;
import com.hgames.core.attack.ISpellSolver;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * Methods implementing hunting of monsters.
 * 
 * @author smelC
 */
public class Hunting {

	public static <I extends ILevelIdentifier, T> /* @Nullable */IAnimate chooseFreshHuntingTarget(AIForAll<I, T> mte) {
		final IAnimate chosen = chooseFreshHuntingTarget0(mte);
		if (chosen == null)
			return null;
		else {
			final IAnimate monster = mte.getAnimate();
			if (monster.getAttributes().isTelepathic())
				return chosen;
			if (mte.hasLOS(monster, chosen))
				return chosen;
			return null;
		}
	}

	public static <I extends ILevelIdentifier, T> void startHunting(AIForAll<I, T> mte, IAnimate target) {
		final AI ai = mte.getAnimate().getAI();
		ai.startHunting(target, true);
		tryHunting(mte);
	}

	/**
	 * @return Whether frustration must be increased. Something may have been done
	 *         nevertheless.
	 */
	static <I extends ILevelIdentifier, T> boolean huntTarget(AIForAll<I, T> aif, IAnimate hunted) {
		boolean incFrustration = huntTarget0(aif, hunted);
		if (!incFrustration) {
			if (hunted == null)
				assert false;
			else {
				final IAnimate hunter = aif.getAnimate();
				final Collection<?> path = hunter.getAI().getPath();
				if (path == null || !hunter.hasCoord())
					incFrustration |= true;
				else if (hunted.hasCoord()) {
					/*
					 * Checking the sight distance against the path doesn't work, because we do not
					 * compute entire paths.
					 */
					final double sightDistance = hunter.getSightDistance();
					if ((sightDistance + hunter.getRace().getIntelligence().getMemory()) < hunter.toCoord()
							.distance(hunted.toCoord()))
						incFrustration |= true;
				}
			}
		}
		return incFrustration;
	}

	/**
	 * @return Whether frustration must be increased. Something may have been done
	 *         nevertheless.
	 */
	private static <I extends ILevelIdentifier, T> boolean huntTarget0(AIForAll<I, T> aif, IAnimate hunted) {
		if (aif.isInvalidHuntingTarget(hunted)) {
			assert false;
			return true;
		}

		if (aif.tryDrinkPotion())
			return false;

		final IAnimate monster = aif.getAnimate();
		final Level<?, ?> level = monster.getLevel();
		if (level == null) {
			Global.errLog(Tags.AI,
					"Unexpecteds state in " + Hunting.class.getSimpleName() + "::huntingTarget: monster has no Level");
			return false;
		}

		final Coord mpos = monster.toCoord();
		if (hunted == null) {
			/* Should not happen */
			Global.errLog(Tags.AI, "Unexpected but harmless state in " + Hunting.class.getSimpleName() + ".tryHunting");
			return true;
		}

		final AI ai = monster.getAI();

		{
			/* Handle that target might have left the level */
			@SuppressWarnings("unchecked")
			final Level<I, ?> hlevel = (Level<I, ?>) hunted.getLevel();
			if (hlevel == null) {
				Global.errLog(Tags.AI,
						"Unexpecteds state in " + Hunting.class.getSimpleName() + "::tryHunting0: target has no Level");
				return false;
			}
			if (level != hlevel) {
				final AIState aistate = ai.getState();
				switch (aistate) {
				case GUARDING:
				case PRAYING: case SLEEPING:
				case WANDERING:
				case WANDERING_TO_ANOTHER_LEVEL:
					assert false;
					return true;
				case HUNTING:
					/* Need to compute a path */
					final /* @Nullable */ List<Coord> pathToGoToLevel = aif.pathToGoToLevel(hlevel);
					if (pathToGoToLevel == null)
						return true;
					/*
					 * empty path is okay (flying monster over chasm already); only null denotes a
					 * failure.
					 */
					ai.setPath(pathToGoToLevel);
					ai.ensureStateIs(AIState.HUNTING_TO_ANOTHER_LEVEL);
					//$FALL-THROUGH$
				case HUNTING_TO_ANOTHER_LEVEL:
					final MKind mkind = monster.getMonsterKind();
					final MoverKind moverk = mkind.moverKind;
					switch (moverk) {
					case WATERBORN:
						assert false : "Waterborn monsters shouldn't try to leave a level";
						return true;
					case FLYER:
						if (aif.trySwoop(hlevel))
							/* Swooped! */
							return false;
						//$FALL-THROUGH$
					case WALKER:
						final LinkedList<Coord> path = ai.getPath();
						if (path == null || path.isEmpty())
							return true;
						return aif.goToOrHit(path.getFirst(), true);
					}
					throw Exceptions.newUnmatchedISE(moverk);
				}
			}
			/* /handler that target might have left the level */
		}

		{
			if (monster.getMonsterKind().moverKind != MoverKind.FLYER
					&& onMapCellKind(hunted, IMapCell.MapCellKind.CHASM)) {
				final LinkedList<Coord> path = ai.getPath();
				if (path != null && !path.isEmpty()
						&& !neighborTo(monster, Direction.OUTWARDS, IMapCell.MapCellKind.CHASM, null))
					/* I'm not on the chasm's edge; let's finish my path */
					return aif.goToOrHit(path.get(0), true);
				else {
					/*
					 * Damn, my target is trying to flee from me by going over a chasm
					 */
					final List<Coord> road = handleFlyingHuntedTargetWhileImNot(aif, hunted);
					if (road != null && !road.isEmpty()) {
						ai.setPath(road);
						return aif.goToOrHit(road.get(0), true);
					} else
						return true;
				}
			}
		}

		final HPool pool = aif.game.getGlobal().pool;
		final int preferredDistance = monster.getPreferredAttackDistance();

		final List<Coord> path;

		final Coord target = hunted.toCoord();
		final boolean adjacentToTarget = mpos.isAdjacent(target);
		if (adjacentToTarget) {
			/*
			 * Do I have an offensive spell that works only on adjacent cells? It doesn't
			 * matter whether I'm a contact fighter or not (death mage).
			 */
			if (castAdjacencySpell(aif, hunted))
				return false;

			if (preferredDistance <= 1 || monster.isMostlyContactFighter()) {
				/* Let's hit or do the last move if blocked by a diagonal obstacle */
				return aif.goToOrHit(target, false);
			} else {
				/* a ranged attacker/spellcaster close to its target */

				/* try to flee by teleporting */
				if (castTeleportation(aif, hunted))
					return false;

				/* try to flee by foot */
				final List<Coord> tentative = AIForAll.findFleePath(pool, monster, target);
				if (tentative == null || tentative.isEmpty()) {
					/* Try to recover */
					final Direction dir = aif.findFleeDirection(hunted);
					final Coord dest = mpos.translate(dir);
					if (dir == Direction.NONE) {
						/* Failure: hit rather than doing nothing */
						return aif.goToOrHit(target, false);
					} else {
						/* Successful recovery */
						assert AIForAll.canBeOn(monster, dest, true, true);
						path = new LinkedList<Coord>();
						path.add(dest);
					}
				} else if (tentative.get(0).isAdjacent(target)) {
					/*
					 * The flee path leaves me adjacent to the target after the first step. Let's
					 * hit the target instead of following it.
					 */
					return aif.goToOrHit(target, false);
				} else
					path = tentative;
			}
		} else {
			/* not adjacent to the target */
			if (aif.attackAtDistance(hunted))
				/* Performed/prepared a range attack/spell */
				return false;

			final double distance = mpos.distance(target);
			final boolean mostlyContactFighter = monster.isMostlyContactFighter();
			final int actualDistance = (int) Math.ceil(distance);
			final boolean atOrBelowPreferredDistance = actualDistance <= preferredDistance;

			if (!mostlyContactFighter && atOrBelowPreferredDistance) {
				/* Too close, could not attack, and not a contact fighter. Let's flee. */

				if (castTeleportation(aif, hunted))
					return false;

				path = AIForAll.findFleePath(pool, monster, target);
			} else {
				/*
				 * Too far or at distance but could not attack, or a contact fighter, let's find
				 * an attack path. We do not use a previous result, since the target can move.
				 */
				// final Coord hc = hunted.toCoord();
				// if (LevelUtils.hasLOS(level, monster, hc))
				/* Allowed to compute a new path */
				/*
				 * The conditional above makes the monster forget their target too easily when
				 * they do not see it.
				 */
				path = aif.findAttackPath(level, hunted.toCoord(), mostlyContactFighter ? 1 : preferredDistance, null);
				// else
				// /* Reuse my current path */
				// path = mas.getPath();
			}
		}

		if (path == null || path.isEmpty()) {
			/* Frustration must be increased */
			if (adjacentToTarget) {
				/* Try to do something anyway */
				assert 1 < preferredDistance || !monster.isMostlyContactFighter() : "Monster should have hit before";
				aif.goToOrHit(target, false);
			}

			return true;
		}

		/* Give path's ownership to 'mas' */
		ai.setPath(path);
		return aif.goToOrHit(path.get(0), true);
	}

	static boolean isValidTarget(IAnimate attacker, IAnimate target) {
		if (target == null || target.isDead() || !target.getTeam().adversaries(attacker.getTeam()))
			return false;
		final MKind mk = attacker.getMonsterKind();
		final MoverKind movek = mk.moverKind;
		switch (movek) {
		case WALKER: case WATERBORN:
			if (onMapCellKind(target, IMapCell.MapCellKind.CHASM))
				/* Do not start hunting a flying target, as I don't fly */
				return false;
			//$FALL-THROUGH$
		case FLYER: return true;
		}
		throw Exceptions.newUnmatchedISE(movek);
	}

	static <T> void tryHunting(AIForAll<?, T> aif) {
		final AI ai = aif.getAnimate().getAI();
		assert ai.getState() == AIState.HUNTING;
		boolean increaseFrustration = huntTarget(aif, ai.getHunted());
		if (!increaseFrustration) {
			/* Is there another reason to increase the frustration ? */

			final IAnimate hunted = ai.getHunted();
			if (hunted != null) {
				final IAnimate monster = aif.getAnimate();
				final Level<?, ?> mine = monster.getLevel();
				final Level<?, ?> other = hunted.getLevel();
				if (mine == other && !mine.grid.calculateLOS(monster, hunted))
					increaseFrustration = true;
				/*
				 * else if mine!=other, monster can be en route to the stair. Don't interfere
				 * with that.
				 */
			} else
				assert false;
		}

		if (increaseFrustration) {
			ai.incFrustation(true);
			if (aif.tooMuchFrustrated())
				ai.setWandering(null);
		} else
			ai.resetFrustration(true);
	}

	/**
	 * @param mte
	 * @param target
	 * @return
	 */
	private static <I extends ILevelIdentifier, T> boolean castAdjacencySpell(AIForAll<I, T> mte,
			/* @Nullable */ IAnimate target) {
		if (target == null)
			return false;
		final Coord tcoord = target.toCoord();
		if (tcoord == null)
			return false;
		final IAnimate caster = mte.getAnimate();
		if (!caster.toCoord().isAdjacent(tcoord)) {
			assert false;
			return false;
		}
		final boolean player = caster.isPlayer();
		assert !player;
		final SpellBook spells = caster.getAttributes().getSpellBook();
		if (spells == null)
			return false;
		for (SpellKind sk : SpellKind.values()) {
			if (1 < sk.getCastDistance(player))
				/* Not an adjacency spell */
				continue;
			final Spell spell = spells.getSpell(sk);
			if (spell == null)
				continue;
			if (spell.isBlank()) {
				assert false;
				continue;
			}
			final ISpellSolver<I, T> iss = new SpellSolver<I, T>(mte.game, caster, target, spell, null);
			iss.solve();
			if (iss.wasCast()) {
				mte.game.resolve(iss, true);
				return true;
			}
		}
		return false;
	}

	private static <I extends ILevelIdentifier, T> boolean castTeleportation(AIForAll<I, T> mte, IAnimate hunted) {
		if (hunted == null)
			return false;
		final IAnimate monster = mte.getAnimate();
		/* Try teleporting away if possible */
		final Spell teleportation = monster.getAttributes().getSpell(SpellKind.TELEPORTATION);
		final boolean canTeleportAway = teleportation != null && teleportation.isReady();
		if (canTeleportAway) {
			final ISpellSolver<I, T> iss = new SpellSolver<I, T>(mte.game, monster, hunted, teleportation, null);
			iss.solve();
			if (iss.wasCast()) {
				mte.castTeleportation();
				mte.game.resolve(iss, true);
				return true;
			} else
				return false;
		} else
			return false;
	}

	private static <T> /* @Nullable */IAnimate chooseFreshHuntingTarget0(AIForAll<?, T> mte) {
		final IAnimate monster = mte.getAnimate();
		if (monster.getTeam() != Team.MONSTERS) {
			Global.errLog(Tags.AI, "This AI code should only apply to monsters. Found: " + monster.getTeam());
			return null;
		}
		final Coord start = monster.toCoord();
		final IAnimate gtarget = getHuntingTargetFromGroup(monster.getGroup());
		if (gtarget != null)
			/* Take target from group */
			return gtarget;
		final Intelligence intel = monster.getRace().getIntelligence();
		final Game<?, ?> game = mte.getGame();
		final List<IAnimate> players = game.getPlayerService().getPlayers(true);
		switch (intel) {
		case DUMB: {
			final IAnimate some = game.getGlobal().detailRNG.getRandomElement(players);
			return isValidTarget(monster, some) ? some : null;
		}
		case NORMAL:
		case SMART: {
			final HPool pool = game.getGlobal().getPool();
			final DoublePriorityCell<IAnimate> dpcell = pool.obtainDPCA();
			try {
				final int nbp = players.size();
				for (int i = 0; i < nbp; i++) {
					final IAnimate player = players.get(i);
					if (isValidTarget(monster, player))
						dpcell.union(player, start.distance(player.toCoord()));
				}
				return dpcell.get();
			} finally {
				pool.freeDPCA(dpcell);
			}
		}
		}
		throw Utils.newUnmatchedISE(intel);
	}

	private static /* @Nullable */ IAnimate getHuntingTargetFromGroup(/* @Nullable */ IGroup g) {
		if (g == null)
			return null;
		final Set<IAnimate> members = g.getMembers();
		for (IAnimate member : members) {
			if (member.isDead())
				continue;
			final AI mas = member.getAI();
			final AI.AIState mass = mas.getState();
			assert mass != null;
			if (mass == null)
				continue;
			switch (mass) {
			case GUARDING: case SLEEPING: case PRAYING: case WANDERING: case WANDERING_TO_ANOTHER_LEVEL:
				continue;
			case HUNTING:
			case HUNTING_TO_ANOTHER_LEVEL:
				final IAnimate hunted = mas.getHunted();
				if (hunted != null)
					return hunted;
				continue;
			}
		}
		return null;
	}

	/**
	 * @param mte
	 * @param hunted
	 * @return The path or null if it cannot be obtained.
	 */
	private static <I extends ILevelIdentifier, T> /* @Nullable */ List<Coord> handleFlyingHuntedTargetWhileImNot(
			AIForAll<I, T> mte,
			IAnimate hunted) {
		/*
		 * Let's try to find a walkable cell, that is the closest to the target; and go
		 * there
		 */
		final Coord target = hunted.toCoord();
		final Global global = mte.game.getGlobal();
		final HPool pool = global.pool;
		final ArrayList<Coord> disc = pool.obtainALC();
		final DoublePriorityCell<Coord> pcell = pool.obtainDPCC();
		try {
			final IAnimate monster = mte.getAnimate();
			DungeonUtility.circle(monster.getX(), monster.getY(), 4, disc);
			final int bound = disc.size();
			for (int i = 0; i < bound; i++) {
				final Coord inDisc = disc.get(i);
				if (!AIForAll.canBeOn(monster, inDisc.x, inDisc.y, true, mte.isHuntingTargetOnAnotherLevel()))
					continue;
				pcell.union(inDisc, inDisc.distance(target));
			}
			final Coord whereToGo = pcell.get();
			if (whereToGo == null)
				return null;
			else if (whereToGo.equals(monster.toCoord()))
				/* Ideal position already */
				return Collections.emptyList();
			else
				return mte.findPathLarge(monster.getLevel(), whereToGo, -1, null);
		} finally {
			pool.freeALC(disc);
			pool.freeDPCC(pcell);
		}
	}

}
