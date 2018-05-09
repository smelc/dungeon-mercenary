package com.hgames.core.attack.affector;

import com.hgames.core.ItemOrTrap;
import com.hgames.core.Utils;
import com.hgames.core.attack.FireboltOrSlayingOrBreathAnimateHitSpellSolver;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.ProjectileSpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.status.BurntKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * Note that this affector delegates hits to {@link IAnimate animates} to
 * {@link FireboltOrSlayingOrBreathAnimateHitSpellSolver}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 * @see FireboltOrSlayingAnimateHitSpellSolver<
 */
public class FireboltOrSlayingCellAffector<I extends ILevelIdentifier, T> extends SkeletalMapCellAffector {

	private final Game<I, T> game;
	private final SpellSolver<I, T> solver;
	private final Level<I, T> level;
	private final IColor offensiveColor;
	private final /* @Nullable */ Coord exception;

	@SuppressWarnings("unchecked")
	public FireboltOrSlayingCellAffector(Game<I, T> game, SpellSolver<I, T> solver, IColor offensiveColor,
			Coord exception) {
		this.game = game;
		this.solver = solver;
		/* Correct, because synchronous at this point: */
		this.level = (Level<I, T>) solver.getAttacker().getLevel();
		this.offensiveColor = offensiveColor;
		this.exception = exception;
	}

	@Override
	protected void affect0(Coord coord, IMapCell mc, boolean dry) {
		if (exception != null && exception.equals(coord))
			return;
		switch (mc.getMapCellKind()) {
		case CHASM:
			affectWalker(((IMapCell.Chasm) mc).getWalker(), dry);
			return;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case TEXT_NOTE:
				if (!dry)
					solver.burnStuffDown(level, coord, BurntKind.TEXT_NOTE, writeAsap);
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
			throw Exceptions.newUnmatchedISE(wall.getWallKind());
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			affectWalker(floor.getWalker(), dry);
			/* Remove grass if any */
			if (!dry)
				/* Grass burning doesn't force synchronization */
				floor.removeStackTerrain(FloorTerrain.GRASSES_KINDS);
			if (floor.hasAttribute(FloorAttribute.BARREL)) {
				if (!dry)
					solver.explodeBarrelAt(level, coord, floor.getBarrelKind(), writeAsap);
				requiresRealtime |= true;
			}
			if (floor.hasAttribute(FloorAttribute.DOOR)) {
				if (!dry)
					solver.burnStuffDown(level, coord, BurntKind.DOOR, writeAsap);
				requiresRealtime |= true;
			}
			if (floor.hasAttribute(FloorAttribute.ITEM)) {
				final ItemOrTrap onFloor = floor.getOnFloor();
				if (onFloor != null && onFloor.isItem()) {
					final Item item = (Item) onFloor;
					if (item.canBurn()) {
						if (!dry)
							solver.burnStuffDown(level, coord, BurntKind.ITEM, writeAsap);
						requiresRealtime |= true;
					}
				} else
					assert false;
			}
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void affectWalker(IAnimate walker, boolean dry) {
		if (walker == null)
			return;
		requiresRealtime |= true;
		if (!dry) {
			final Spell spell = solver.getSpell();
			final ProjectileSpellKind projectile = spell.getSpellKind().toProjectileSpellKind();
			assert projectile != null;
			final IAnimate attacker = solver.getAttacker();
			final IAttackSolver sub = new FireboltOrSlayingOrBreathAnimateHitSpellSolver<I, T>(game, attacker, spell,
					walker, offensiveColor, projectile);
			sub.solve();
			game.resolve(sub, true);
		}
	}
}