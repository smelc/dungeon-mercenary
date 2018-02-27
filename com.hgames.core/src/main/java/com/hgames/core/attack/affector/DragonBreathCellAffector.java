package com.hgames.core.attack.affector;

import com.hgames.core.Utils;
import com.hgames.core.attack.DragonBreathSolver;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.item.Item;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.Level;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.status.BurntKind;

import squidpony.squidmath.Coord;

/**
 * Recall that the hit of an {@link IAnimate} is delegated by this class to
 * {@link DragonBreathSolver}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class DragonBreathCellAffector<T> implements IMapCellAffector {

	/**
	 * <b>Nothing should be poured into this solver</b>. Because this affector is
	 * asynchronous, {@link #solver} was resolved already. Hence messages should be
	 * written asap, not poured into the solver.
	 * 
	 * See (SYNC).
	 */
	private final SpellSolver<T> solver;
	private /* @Nullable */ final DragonColor color;
	private Level<T> level;

	@SuppressWarnings("unchecked")
	public DragonBreathCellAffector(SpellSolver<T> solver, DragonColor color) {
		this.solver = solver;
		this.color = color;
		/* Correct, because synchronous at this point: */
		this.level = (Level<T>) solver.getAttacker().getLevel();
	}

	@Override
	public void affect(Coord c, IMapCell mc) {
		affect(c, mc, false);
	}

	/**
	 * @return true if this can be done asap, i.e. it it only affects a player or
	 *         harmless stuff
	 */
	public boolean affect(Coord c, IMapCell mc, boolean dry) {
		IAnimate walker = null;
		boolean result = true;
		switch (mc.getMapCellKind()) {
		case CHASM:
			walker = ((IMapCell.Chasm) mc).getWalker();
			break;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			walker = floor.getWalker();
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (!floor.hasAttribute(fa))
					continue;
				switch (fa) {
				case BARREL:
					final BarrelKind bk = floor.getBarrelKind();
					if (bk != null) {
						if (!dry) {
							/* 'true': (SYNC) */
							/*
							 * Not querying the Level<?> from solver.getAttacker(), in case its Level
							 * changed.
							 */
							solver.explodeBarrelAt(level, c, bk, true);
						}
						result &= false;
					}
					continue;
				case DOOR:
					if (!dry) {
						/* 'true': (SYNC) */
						solver.burnStuffDown(level, c, BurntKind.DOOR, true);
					}
					result &= false;
					continue;
				case ITEM:
					final Item item = (Item) floor.getOnFloor();
					if (item.canBurn()) {
						if (!dry) {
							/* 'true': (SYNC) */
							solver.burnStuffDown(level, c, BurntKind.ITEM, true);
						}
						result &= false;
					}
					continue;
				case ON_FIRE:
				case PASSIVE_TRAP:
				case TRAP:
					continue;
				}
				throw Utils.newUnmatchedISE(fa);
			}
			/* Remove grass if any */
			if (!dry) {
				floor.removeStackTerrain(FloorTerrain.GRASSES_KINDS);
				/*
				 * Do not touch 'result', this doesn't forbid to do the effect asap
				 */
			}
			break;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case TEXT_NOTE:
				if (!dry) {
					/* 'true': (SYNC) */
					solver.burnStuffDown(level, c, BurntKind.TEXT_NOTE, true);
				}
				result &= false;
				return result;
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case STATUE:
			case TORCH:
			case VANILLA:
				return result;
			}
		}

		if (walker == null)
			return result;

		if (!walker.isPlayer())
			result &= false;

		if (!dry) {
			/* Deal with the animate (walker) hit */
			final Game<T> game = solver.getGame();
			final DragonBreathSolver<T> sub = new DragonBreathSolver<T>(solver.getGame(), solver.getAttacker(),
					solver.getSpell(), color, walker);
			sub.solve();
			game.resolve(sub, false);
		}

		return result;
	}

}
