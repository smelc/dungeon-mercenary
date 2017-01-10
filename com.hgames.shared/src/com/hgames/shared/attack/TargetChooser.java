package com.hgames.shared.attack;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Set;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.group.IGroup.GroupKind;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.team.Team;

import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * Target chooser (most code is for monsters).
 * 
 * @author smelC
 */
public class TargetChooser {

	/**
	 * /!\ If a field is added, complete {@link SpellSolver#getChooseTarget}.
	 */

	protected Game<?> game;
	protected IAnimate attacker;
	/**
	 * The animate being chased by {@link #attacker}, if the latter is a
	 * monster; otherwise the animate chosen by the player (can be an allied,
	 * name 'attacked' is misleading).
	 */
	protected IAnimate target;
	protected ISpell spell;

	public TargetChooser() {

	}

	public void init(Game<?> game, IAnimate attacker, IAnimate attacked, ISpell spell) {
		this.game = game;
		this.attacker = attacker;
		this.target = attacked;
		this.spell = spell;
	}

	public void clear() {
		attacker = null;
		target = null;
		spell = null;
	}

	/**
	 * @param tek
	 *            The effect to put on the target, if non-{@code null}.
	 * @param gk
	 *            The group kind which the result should belong to, or null if
	 *            irrelevant.
	 * @return The friend that is closest to {@link #target} and within cast
	 *         distance.
	 */
	/* @Nullable */IAnimate chooseTargetForDefensiveSpell(/* @Nullable */TemporaryEffectKind tek,
			/* @Nullable */ GroupKind gk) {
		if (attacker.isPlayer() && target != null)
			/* Because the player chose */
			return target;
		final Level<?> l = attacker.getLevel();
		if (l == null)
			/* Should not happen */
			return null;
		final IMapCell[][] map = l.grid.map;
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final Coord caster = attacker.toCoord();
		final Coord target_c = target.toCoord();
		final Iterator<Coord> it = new SquidIterators.CenteredSquare(width, height, caster,
				spell.getCastDistance(attacker));
		final boolean needLos = spell.getSpellKind().needLOS();
		final HPool pool = game.getGlobal().pool;
		final PriorityQueue<CoordAndDistance> candidates = pool.obtainPQCAD();
		try {
			final Team mine = attacker.getTeam();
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
					if (!walker.getTeam().equals(mine))
						continue;
					if (gk != null) {
						final GroupKind gk_ = walker.getMonsterKind().getGroupKind();
						if (!gk.equals(gk_))
							continue;
					}
					if (needLos && !l.grid.calculateLOS(!attacker.isPlayer(), caster.x, caster.y, target_c.x,
							target_c.y))
						continue;
					if (tek != null && 0 < walker.getAttributes().getLevel(tek))
						/*
						 * Target has this effect already. Not doing it twice.
						 */
						continue;
					switch (spell.getSpellKind()) {
					case DRAGON_BREATH:
					case FIREBOLT:
					case RAISE_SKELETON:
					case SLOWNESS:
					case TELEPORTATION:
					case DRAGON_SLAYING:
					case FORCE:
					case LIGHTNING:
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
					case BLOOD_LUST:
					case PROTECTION:
						/* No filter */
						break;
					}
					candidates.add(new CoordAndDistance(next, next.distance(target_c)));
					continue;
				case WALL:
					continue;
				}
				throw Utils.newUnmatchedISE(mc.getMapCellKind());
			}
			if (candidates.isEmpty())
				return null;
			if (Global.DEBUG)
				Global.infoLog(Tags.GAME, candidates.size() + " candidate"
						+ (candidates.size() == 1 ? "" : "s") + " on which to cast " + spell.getSpellKind());
			final CoordAndDistance fst = candidates.remove();
			final IMapCell mc = map[fst.c.x][fst.c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) mc;
				final IAnimate walker = stack.getWalker();
				if (walker == null)
					Global.errLog(Tags.GAME,
							"Unexpected state in ISpellSolver.Impl.chooseTargetForDefensiveSpell (2)");
				return walker;
			case WALL:
				Global.errLog(Tags.GAME,
						"Unexpected state in ISpellSolver.Impl.chooseTargetForDefensiveSpell (1)");
				return null;
			}
			throw Utils.newUnmatchedISE(mc.getMapCellKind());
		} finally {
			pool.freePQCAD(candidates);
		}
	}

	/**
	 * @param rk
	 *            The runic corresponding to the spell if any.
	 * @param radius
	 *            The radius of {@code spell} or anything negative if
	 *            irrelevant.
	 */
	/* @Nullable */ IAnimate chooseTargetForOffensiveSpell(/* @Nullable */ RunicKind rk, int radius,
			boolean unstoppableBeam) {
		final HPool pool = game.getGlobal().pool;
		final Team atteam = attacker.getTeam();

		final Level<?> level = attacker.getLevel();
		if (level == null)
			/* Cannot do */
			return null;

		if (target != null) {
			if (attacker.isPlayer())
				/* Target specified by player, take it */
				return target;
			if (!ruledOutByRadiusOrImmunity(rk, radius, target))
				return target;
		}

		/* Try to find another target */

		final Set<Coord> enemies = level.getEnemiesOf(pool, atteam);
		final Iterator<Coord> it = enemies.iterator();
		final PriorityQueue<CoordAndDistance> candidates = pool.obtainPQCAD();
		try {
			while (it.hasNext()) {
				final Coord next = it.next();
				final IAnimate a = level.extras.getWalkerAt(next);
				final int locprio = priorityAsTargetForOffensiveSpell(a);
				if (locprio < 0)
					/* Ruled out */
					continue;
				if (ruledOutByRadiusOrImmunity(rk, radius, a))
					continue;
				final CoordAndDistance cnd = pool.obtainCnD();
				cnd.c = next;
				cnd.distance = locprio;
				candidates.add(cnd);
			}
			if (candidates.isEmpty())
				return null;
			else {
				final CoordAndDistance fst = candidates.poll();
				/* Free the CoordAndDistance instances */
				while (!candidates.isEmpty())
					pool.freeCnD(candidates.poll());
				return level.extras.getWalkerAt(fst.c);
			}
		} finally {
			pool.freePQCAD(candidates);
		}
	}

	private boolean ruledOutByRadiusOrImmunity(RunicKind rk, int radius, IAnimate animate) {
		if (0 <= radius) {
			/* Something to check */
			final Level<?> level = animate.getLevel();
			if (level != null) {
				/* Can check */
				final Team team = attacker.getTeam();
				if (level.extras.hasWalkableMemberOfIn(game.getGlobal().pool, team, target.toCoord(), false,
						radius))
					/* Do not hit ally */
					return true;
			}
		}
		if (rk != null && animate.getRace().isImmuneTo(rk))
			return true;

		return false;
	}

	/**
	 * This method checks that there's a free beam path to {@code candidate} if
	 * the spell needs LOS.
	 */
	private int priorityAsTargetForOffensiveSpell(IAnimate candidate) {
		final SpellKind kind = spell.getSpellKind();
		final Coord ac = attacker.toCoord();
		final Coord cc = candidate.toCoord();
		if (spell.getCastDistance(attacker) < (int) Math.ceil(ac.distance(cc)))
			/* Too far */
			return -1;
		final Level<?> level = attacker.getLevel();
		assert level == candidate.getLevel();
		if (kind.needLOS()) {
			final boolean hasLOS = level.grid.calculateLOS(!attacker.isPlayer(), ac.x, ac.y, cc.x, cc.y);
			if (!hasLOS) {
				/* Unacceptable */
				return -1;
			}
			final LinkedList<Coord> lastLOS = level.grid.getLastLOS();
			if (lastLOS == null) {
				Global.errLog(Tags.GAME, "It seemed I had an LOS, but given path is null");
				return -1;
			}
			final Iterator<Coord> it = lastLOS.iterator();
			if (!it.hasNext()) {
				Global.errLog(Tags.GAME, "It seemed I had an LOS, but given path is empty");
				return -1;
			}
			final Coord first = it.next();
			assert ac.equals(first);
			/* Check if beam isn't blocked */
			while (it.hasNext()) {
				final Coord next = it.next();
				if (!it.hasNext()) {
					if (!cc.equals(next)) {
						Global.errLog(Tags.GAME,
								"It seemed I had an LOS, but given path doesn't end at target");
						return -1;
					} else
						/* We're done checking */
						break;
				}
				if (!DungeonUtility.inLevel(level.grid.map, next)) {
					Global.errLog(Tags.GAME, "valid LOS returns an OOB coord");
					return -1;
				}
				final IMapCell mc = level.grid.map[next.x][next.y];
				switch (mc.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
					if (cof.getWalker() != null)
						return -1;
					if (blocksBeam(level, mc))
						return -1;
					continue;
				case WALL:
					Global.errLog(Tags.GAME, "valid LOS path includes a wall");
					return -1;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		}
		return (int) Math.floor(ac.distance(cc));
	}

	private boolean blocksBeam(Level<?> level, IMapCell mc) {
		return 0.5 < Grid.computeLightResistance(level.grid.config, mc, 0);
	}

}
