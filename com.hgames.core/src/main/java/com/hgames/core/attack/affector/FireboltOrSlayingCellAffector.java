package com.hgames.core.attack.affector;

import com.hgames.core.ISkeletalSolver;
import com.hgames.core.Utils;
import com.hgames.core.attack.FireboltOrSlayingOrBreathAnimateHitSpellSolver;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.ISpellSolver;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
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
public class FireboltOrSlayingCellAffector<I extends ILevelIdentifier, T, U extends IAttacker> extends SkeletalMapCellAffector {

	private final Game<I, T> game;
	private final ISkeletalSolver<I, T> solver;
	private final U attacker;
	private final Level<I, T> level;
	private final IColor offensiveColor;
	private final Spell spell;
	private final /* @Nullable */ Coord exception;

	public FireboltOrSlayingCellAffector(Game<I, T> game, ISpellSolver<I, T> solver, U attacker, Level<I, T> level,
			IColor offensiveColor, /* @Nullable */ Coord exception) {
		this.game = game;
		this.solver = solver;
		this.attacker = attacker;
		this.level = level;
		this.offensiveColor = offensiveColor;
		this.spell = solver.getSpell();
		this.exception = exception;
	}

	public FireboltOrSlayingCellAffector(Game<I, T> game, ISkeletalSolver<I, T> solver, U attacker, Level<I, T> level, Spell spell) {
		this.game = game;
		this.solver = solver;
		this.attacker = attacker;
		this.level = level;
		this.offensiveColor = null;
		this.spell = spell;
		this.exception = null;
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
				solver.burnStuffDown(level, coord, BurntKind.GRASS, /* doesn't matter */ false);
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
			final Item item = floor.getItem();
			if (item != null && item.canBurn()) {
				if (!dry)
					solver.burnStuffDown(level, coord, BurntKind.ITEM, writeAsap);
				requiresRealtime |= true;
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
			final ProjectileSpellKind projectile = spell.getSpellKind().toProjectileSpellKind();
			assert projectile != null;
			final IAttackSolver<I, T> sub = new FireboltOrSlayingOrBreathAnimateHitSpellSolver<I, T, U>(game, attacker,
					spell, walker, offensiveColor, projectile);
			sub.solve();
			game.resolve(sub, true);
		}
	}
}