package com.hgames.core.attack.affector;

import com.hgames.core.Utils;
import com.hgames.core.attack.DragonBreathSolver;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.item.Item;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.Level;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.status.BurntKind;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * Recall that the hit of an {@link IAnimate} is delegated by this class to
 * {@link DragonBreathSolver}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class DragonBreathCellAffector<I extends ILevelIdentifier, T> extends SkeletalMapCellAffector {

	private final SpellSolver<I, T> solver;
	private /* @Nullable */ final DragonColor color;
	private Level<I, T> level;

	@SuppressWarnings("unchecked")
	public DragonBreathCellAffector(SpellSolver<I, T> solver, DragonColor color) {
		this.solver = solver;
		this.color = color;
		/* Correct, because synchronous at this point: */
		this.level = (Level<I, T>) solver.getAttacker().getLevel();
	}

	@Override
	protected void affect0(Coord c, IMapCell mc, boolean dry) {
		IAnimate walker = null;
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
							/*
							 * Not querying the Level<?> from solver.getAttacker(), in case its Level
							 * changed.
							 */
							solver.explodeBarrelAt(level, c, bk, writeAsap);
						}
						requiresRealtime |= true;
					}
					continue;
				case DOOR:
					if (!dry) {
						/* 'true': (SYNC) */
						solver.burnStuffDown(level, c, BurntKind.DOOR, writeAsap);
					}
					requiresRealtime |= true;
					continue;
				case ITEM:
					final Item item = floor.getItem();
					if (item != null && item.canBurn()) {
						if (!dry) {
							/* 'true': (SYNC) */
							solver.burnStuffDown(level, c, BurntKind.ITEM, writeAsap);
						}
						requiresRealtime |= true;
					}
					continue;
				case DECAL: case ON_FIRE: case PASSIVE_TRAP: case TRAP:
					/* Unaffected */
					continue;
				}
				throw Utils.newUnmatchedISE(fa);
			}
			/* Remove grass if any */
			if (!dry) {
				solver.burnStuffDown(level, c, BurntKind.GRASS, /* doesn't matter */ false);
				/* Grass burning doesn't force synchronization */
			}
			break;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case TEXT_NOTE:
				if (!dry)
					solver.burnStuffDown(level, c, BurntKind.TEXT_NOTE, writeAsap);
				requiresRealtime |= true;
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
				return;
			}
		}

		if (walker == null)
			return;

		if (!walker.isPlayer())
			requiresRealtime |= true;

		if (!dry) {
			/* Deal with the animate (walker) hit */
			final Game<I, T> game = solver.getGame();
			final DragonBreathSolver<I, T> sub = new DragonBreathSolver<I, T>(solver.getGame(), solver.getAttacker(),
					solver.getSpell(), color, walker);
			sub.solve();
			game.resolve(sub, false);
		}
	}

}
