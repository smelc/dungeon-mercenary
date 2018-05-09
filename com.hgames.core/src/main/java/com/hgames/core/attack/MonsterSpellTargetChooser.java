package com.hgames.core.attack;

import java.util.Iterator;
import java.util.Set;

import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.Utils;
import com.hgames.core.ai.AIForAll;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.ProtectionEffect;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.group.IGroup;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.lib.collection.Union;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

/**
 * Target chooser. Should likely only be called by monsters.
 * 
 * @author smelC
 */
public final class MonsterSpellTargetChooser {

	/**
	 * /!\ If a field is added, complete {@code SpellSolver#getTargetChooser()}.
	 */

	protected Game<?, ?> game;
	protected IAnimate attacker;
	/**
	 * The animate being chased by {@link #attacker}, if the latter is a monster;
	 * otherwise the animate chosen by the player (can be an allied, name 'target'
	 * is misleading).
	 */
	protected IAnimate target;
	protected Spell spell;

	public MonsterSpellTargetChooser() {
		/* Nothing to do */
	}

	public void clear() {
		attacker = null;
		target = null;
		spell = null;
	}

	/**
	 * @param tek
	 *            The effect to put on the target, if non-{@code null}.
	 * @return The friend that is closest to {@link #target} and within cast
	 *         distance.
	 */
	/* @Nullable */Coord chooseTargetForDefensiveSpell(/* @Nullable */EffectKind tek) {
		if (!checkAttackerIsntPlayer())
			/* A player, fallback */
			return target == null ? null : target.toCoord();
		if (spell.isBlank())
			/* Defense */
			return null;

		final Level<?, ?> level = attacker.getLevel();
		if (level == null)
			/* Should not happen */
			return null;
		/* The group to which the target must belong, or null */
		GroupKind gk = attacker.getMonsterKind().getGroupKind();
		if (gk != null) {
			final IGroup group = attacker.getGroup();
			final Set<IAnimate> members = group == null ? null : group.getMembers();
			if (members == null || members.isEmpty())
				/* attacker's group is useless, do not use it */
				gk = null;
			else {
				if (!isUsefulGroup(attacker, members))
					gk = null;
			}
		}

		final IMapCell[][] map = level.grid.map;
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final Coord caster = attacker.toCoord();
		final Coord target_c = target.toCoord();
		final Iterator<Coord> it = new SquidIterators.CenteredSquare(width, height, caster,
				spell.getCastDistance(attacker));
		final SpellKind sk = spell.getSpellKind();
		final boolean needLOS = sk.needLOS();
		assert sk.toBeamSpellKind() == null || needLOS;
		final Team casterTeam = attacker.getTeam();
		final HPool pool = game.getPool();
		final DoublePriorityCell<Coord> dpcell = pool.obtainDPCC();
		try {
			assert dpcell.get() == null;
			while (it.hasNext()) {
				final Coord next = it.next();
				final IMapCell mc = map[next.x][next.y];
				switch (mc.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) mc;
					final IAnimate walker = stack.getWalker();
					if (walker == null)
						continue;
					if (!walker.getTeam().allies(casterTeam, true))
						continue;
					if (gk != null) {
						final GroupKind gk_ = walker.getMonsterKind().getGroupKind();
						if (!gk.equals(gk_))
							continue;
					}
					if (forbiddenBeam(level, casterTeam, caster, next, needLOS))
						continue;
					if (tek != null && 0 < walker.getAttributes().getLevel(tek))
						/* Target has this effect already. Not doing it twice. */
						continue;
					switch (spell.getSpellKind()) {
					case CRUMBLE_WALL:
					case DRAGON_BREATH:
					case FINGER_OF_DEATH:
					case FIREBOLT:
					case LAY_EGG:
					case RAISE_SKELETON:
					case SLOWNESS:
					case TELEPORTATION:
					case DRAGON_SLAYING:
					case FORCE:
					case DARK_INVOCATION:
					case LIGHTNING:
					case MAGIC_DRAIN:
					case ORC_N_GOBS_N_TROLLS_SLAYING:
					case PARALYSIS:
					case POISON:
					case QUIETUS:
					case UNDEAD_SLAYING:
					case VAMPIRISM:
						Global.errLog(Tags.COMBAT, "Unexpected defensive spell: " + spell.getSpellKind());
						continue;
					case HEALTH:
						if (walker.getFullHealth() == walker.getHealth())
							/* Useless */
							continue;
						break;
					case PROTECTION:
						if (protectionWouldBeUseless(walker))
							continue;
						break;
					case BLOOD_LUST:
						/* No filter */
						break;
					}
					dpcell.union(next, next.distance(target_c));
					continue;
				case WALL:
					continue;
				}
				throw Utils.newUnmatchedISE(mc.getMapCellKind());
			}
			return dpcell.get();
		} finally {
			pool.freeDPCC(dpcell);
		}
	}

	/**
	 * @param animate
	 * @param members
	 *            {@code animate}'s group members
	 * @return Whether {@code members} is useful from {@code animate}'s POV.
	 */
	private boolean isUsefulGroup(IAnimate animate, Set<IAnimate> members) {
		for (IAnimate member : members) {
			if (member == null || member.isDead() || member.equals(animate))
				/* member is useless to 'animate' */
				continue;
			/* member is useful */
			return true;
		}
		return false;
	}

	/**
	 * @param radius
	 *            The radius of {@code spell} or anything negative if irrelevant.
	 * @return The coordinate of the target, or null if none.
	 */
	Coord chooseTargetForOffensiveSpell(int radius) {
		final RunicKind rk = RunicKind.ofSpellKind(spell.getSpellKind());
		if (!checkAttackerIsntPlayer())
			/* A player, fallback */
			return target == null ? null : target.toCoord();
		if (spell.isBlank())
			/* Defense */
			return null;

		final Team atteam = attacker.getTeam();

		final Level<?, ?> level = attacker.getLevel();
		if (level == null)
			/* Cannot do */
			return null;

		if (target != null && 0 <= priorityAsTargetForOffensiveSpell(target)
				&& !ruledOutByRadiusOrImmunityOrSomethingElse(rk, radius, target))
			return target.toCoord();

		/* Try to find another target */

		final Union<Coord> enemies = level.getEnemiesOf(atteam);
		/* This Iterator can be big */
		final Iterator<Coord> it = enemies.iterator();
		final HPool pool = game.getPool();
		final PriorityCell<Coord> pcell = pool.obtainPCC();
		try {
			assert pcell.get() == null;
			while (it.hasNext()) {
				final Coord next = it.next();
				final IAnimate a = level.extras.getWalkerAt(next);
				assert next.equals(a.toCoord());
				/* Checks LOS and beamibility if required */
				final int locprio = priorityAsTargetForOffensiveSpell(a);
				if (0 <= locprio && !ruledOutByRadiusOrImmunityOrSomethingElse(rk, radius, a))
					pcell.union(next, locprio);
			}
			return pcell.get();
		} finally {
			pool.freePCC(pcell);
		}
	}

	/**
	 * @return The coordinate of the target, or null if none.
	 */
	/* @Nullable */ Coord chooseTargetForOffensiveAdjacentSpell() {
		final Coord result = chooseTargetForOffensiveAdjacentSpell0();
		if (result == null)
			return null;
		final Coord acoord = attacker.toCoord();
		if (acoord == null) {
			assert false;
			return null;
		}
		if (acoord.equals(result) || acoord.isAdjacent(result))
			return result;
		Global.errLog(Tags.GAME, "Target for adjacency spell (" + result + ") should be adjacent to caster (" + acoord
				+ "). Discarding it.");
		return null;
	}

	private Coord chooseTargetForOffensiveAdjacentSpell0() {
		final RunicKind rk = RunicKind.ofSpellKind(spell.getSpellKind());
		if (!checkAttackerIsntPlayer())
			/* A player, fallback */
			return target == null ? null : target.toCoord();
		if (spell.isBlank())
			/* Defense */
			return null;

		final Team casterTeam = attacker.getTeam();

		final Level<?, ?> level = attacker.getLevel();
		if (level == null)
			/* Cannot do */
			return null;

		if (target != null && 0 <= priorityAsTargetForOffensiveSpell(target)
				&& !ruledOutByRadiusOrImmunityOrSomethingElse(rk, 1, target))
			return target.toCoord();

		/* Try to find another target */
		game.getStableRNG().shuffleInPlace(Directions.OUTWARDS);

		final Coord caster = attacker.toCoord();
		if (caster == null)
			return null;

		for (Direction dir : Directions.OUTWARDS) {
			final Coord next = caster.translate(dir);
			final /* @Nullable */ IAnimate a = level.extras.getWalkerAt(next);
			if (a == null || a.isDead() || !a.getTeam().adversaries(casterTeam))
				continue;
			return a.toCoord();
		}
		return null;
	}

	/**
	 * @param toAdd
	 *            The monster that's going to be added in place of the wall.
	 * @return The coordinate of the target, or null if none.
	 */
	Coord chooseTargetForCrumbleWall(IAnimate toAdd) {
		if (!checkAttackerIsntPlayer())
			/* A player, fallback */
			return target == null ? null : target.toCoord();
		if (spell.isBlank())
			/* Defense */
			return null;

		final Team atteam = attacker.getTeam();

		final Level<?, ?> level = attacker.getLevel();
		if (level == null)
			/* Cannot do */
			return null;

		final Union<Coord> enemies = level.getEnemiesOf(atteam);
		/* This Iterator can be big */
		final Iterator<Coord> it = enemies.iterator();
		final HPool pool = game.getPool();
		final DoublePriorityCell<Coord> dpcell = pool.obtainDPCC();
		assert dpcell.get() == null;
		try {
			boolean first = true;
			final int radius = 2;
			final double sight = attacker.getSightDistance();
			while (first || it.hasNext()) {
				/* 'next' is the coordinate of an enemy */
				final Coord enemy;
				if (first) {
					first = false;
					if (target == null)
						continue;
					enemy = target.toCoord();
				} else {
					enemy = it.next();
					assert enemy != null;
				}
				if (enemy == null)
					continue;
				if (tooFarAway(sight, enemy))
					/* Quick dispatch */
					continue;
				for (int xvar = -radius; xvar <= radius; xvar++) {
					nextPosition: for (int yvar = -radius; yvar <= radius; yvar++) {
						final Coord wall = enemy.translate(xvar, yvar);
						final IMapCell mc = level.getMapCellAt(wall);
						if (mc == null || level.grid.isOnEdge(wall))
							continue;
						if (!adequateForCrumbling(level, mc, wall, toAdd))
							continue;
						/* wall to crumble must be close to enemy */
						dpcell.union(wall, wall.distance(enemy));
					}
				}
			}
			return dpcell.get();
		} finally {
			pool.freeDPCC(dpcell);
		}
	}

	/**
	 * @param level
	 *            Where {@code mc} is.
	 * @param c
	 *            Where {@code mc} is.
	 * @param toAdd
	 *            The animate to put at {@code c} after destroying it.
	 */
	private boolean adequateForCrumbling(Level<?, ?> level, IMapCell mc, Coord c, IAnimate toAdd) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			if (!wall.isVanilla())
				return false;
			/* Find a cell cardinally adjacent to the wall, that is walkable */
			for (Direction dir : Direction.CARDINALS) {
				final Coord nextToWall = c.translate(dir);
				if (AIForAll.canBeOn(toAdd, nextToWall.x, nextToWall.y, true, false))
					return true;
			}
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private boolean ruledOutByRadiusOrImmunityOrSomethingElse(RunicKind rk, int radius, IAnimate animate) {
		if (0 <= radius) {
			/* Something to check */
			final Level<?, ?> level = animate.getLevel();
			if (level != null) {
				/* Can check */
				final Team team = attacker.getTeam();
				if (level.extras.hasWalkableMemberOfIn(game.getGlobal().pool, team, target.toCoord(), false, radius))
					/* Do not hit ally */
					return true;
			}
		}
		/*
		 * Not considering dynamics, because a monster shouldn't consider them when
		 * choosing a target (otherwise a monster would never cast poison on a poison
		 * immune player!).
		 */
		if (rk != null && animate.isImmuneTo(rk, false))
			return true;

		switch (spell.getSpellKind()) {
		case MAGIC_DRAIN:
			if (Animates.getNbBrandedSpells(animate, false) <= 0)
				return true;
			break;
		case BLOOD_LUST:
		case CRUMBLE_WALL:
		case DRAGON_BREATH:
		case DRAGON_SLAYING:
		case FINGER_OF_DEATH:
		case FIREBOLT:
		case FORCE:
		case HEALTH:
		case DARK_INVOCATION:
		case LAY_EGG:
		case LIGHTNING:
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
			/* Nothing special or irrelevant */
			break;
		}

		return false;
	}

	/**
	 * This method checks the LOS to {@code attacked}, as well as doing some
	 * priority computing.
	 * 
	 * @param attacked
	 *            The candidate target
	 */
	private int priorityAsTargetForOffensiveSpell(IAnimate attacked) {
		final SpellKind sk = spell.getSpellKind();
		if (sk == null) {
			assert false;
			return -1;
		}
		final Coord ac = attacker.toCoord();
		final Coord cc = attacked.toCoord();
		final double distance = ac.distance(cc);
		if (attacker.getSightDistance() < distance)
			return -1;
		if (spell.getCastDistance(attacker) < (int) Math.ceil(distance))
			/* Too far */
			return -1;
		final Level<?, ?> level = attacker.getLevel();
		assert attacked.getLevel() == level;
		if (forbiddenBeam(level, attacker.getTeam(), ac, cc, sk.needLOS()))
			return -1;
		int base = (int) Math.floor(distance);

		switch (spell.getSpellKind()) {
		case MAGIC_DRAIN:
			/*
			 * We do this computation even if this leaks info from the player to the casting
			 * monster; because we want the caster to target spellcasters, otherwise the
			 * spell is useless (as opposed to say, firebolt, which is always useful to cast
			 * on an opponent).
			 */
			base -= Animates.getNbBrandedSpells(attacked, false);
			if (base < 0)
				base = 0;
			break;
		case BLOOD_LUST:
		case HEALTH:
		case PROTECTION:
			Global.errLog(Tags.GAME, "Unexpected offensive spell: " + spell.getSpellKind());
			break;
		case CRUMBLE_WALL:
		case DRAGON_BREATH:
		case DRAGON_SLAYING:
		case FINGER_OF_DEATH:
		case FIREBOLT:
		case FORCE:
		case DARK_INVOCATION:
		case LAY_EGG:
		case LIGHTNING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case RAISE_SKELETON:
		case SLOWNESS:
		case TELEPORTATION:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
			/* Nothing special */
			break;
		}

		return base;
	}

	/** @return true if {@link #attacker} is a monster */
	private boolean checkAttackerIsntPlayer() {
		if (attacker.isPlayer()) {
			Global.errLog(Tags.GAME, "Using " + getClass().getSimpleName() + " for a player: " + attacker);
			return false;
		} else
			return true;
	}

	/** Use me for quick dispatch */
	private boolean tooFarAway(double sight, Coord target_) {
		return sight < attacker.toCoord().distance(target_);
	}

	static boolean protectionWouldBeUseless(IAnimate animate) {
		final Attributes attrs = animate.getAttributes();
		final ProtectionEffect pe = attrs.getProtectionEffect();
		return pe != null && ((animate.getFullHealth() / 2) < pe.getAbsorb());
	}

	private static boolean forbiddenBeam(Level<?, ?> level, Team casterTeam, Coord caster, Coord target,
			boolean needLOS) {
		if (level == null)
			return true;
		final Coord[] line = Bresenham.line2D_(caster, target);
		assert line[0].equals(caster);
		assert line[line.length - 1].equals(target);
		/* Ignore caster and target_c */
		for (int i = 1; i < line.length - 1; i++) {
			final IMapCell mci = level.getMapCellAt(line[i]);
			if (mci == null || PathChoosingMode.isBeamBlocker(casterTeam, mci, false, needLOS))
				return true;
		}
		return false;
	}

}
