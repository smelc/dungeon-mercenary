package com.hgames.core.game;

import static squidpony.squidgrid.Direction.CARDINALS;

import java.util.EnumSet;
import java.util.List;

import com.hgames.core.SkeletalSolver;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimation.AnimationKind;
import com.hgames.core.attack.IAttackSolver.Spatter;
import com.hgames.core.attack.attacker.PoisonAttacker;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.DeathEffectKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * A spinoff of {@link Game} only used through its package methods.
 * 
 * @author smelC
 */
public final class GameSolveService<I extends ILevelIdentifier, T> extends SkeletalSolver<I, T> {

	GameSolveService(Game<I, T> game) {
		super(game, false);
	}

	public void detectTraps(IAnimate animate) {
		if (!animate.isPlayer()) return;
		final Level<?, ?> level = animate.getLevel();
		if (level == null) return;
		final Coord base = animate.toCoord();
		if (base == null) return;
		if (level.traps == null) return;
		final IRNG stable = game.getStableRNG();
		final int sz = level.traps.size();
		for (int i = 0; i < sz; i++) {
			final Coord trapc = level.traps.get(i);
			final double distance = base.distance(trapc);
			final int proba;
			if (distance <= 1)
				proba = 75;
			else if (distance <= 2)
				proba = 50;
			else if (distance <= 3)
				proba = 25;
			else if (distance <= 5)
				proba = 15;
			else if (distance <= 6)
				proba = 5;
			else
				proba = 0;
			assert 0 <= proba && proba <= 100;
			if (proba == 0)
				continue;
			final IMapCell mc = level.getMapCellAt(trapc);
			if (mc == null) { assert false; continue; }
			final Trap trap = UnsafeMapCell.getTrap(mc);
			if (trap == null) { assert false; continue; }
			if (trap.isKnown()) continue;
			final boolean discover = proba == 100 || stable.nextInt(101) <= proba;
			if (discover) {
				trap.setKnown(true);
				final Boolean filterWalls = Boolean.FALSE;
				final float duration = IAnimation.AtomicAnimation.FRAME_DURATION;
				final HTitle<I> title = game.getTitle();
				final IAnimation.Tint anim1 = new IAnimation.Tint(level, duration, trapc, Colors.WHITE, StandaloneTileMachine.create(title, Tile.POP_UP_0), filterWalls); 
				final IAnimation anim2 = anim1.copyWith(StandaloneTileMachine.create(title, Tile.POP_UP_1));
				final IAnimation anim3 = anim1.copyWith(StandaloneTileMachine.create(title, Tile.POP_UP_2));
				final List<IAnimation> animations = Lists.newArrayListWithExpectedSize(3);
				animations.add(anim1);
				animations.add(anim2);
				animations.add(anim3);
				final IAnimation animation = IAnimation.Sequence.create(animations);
				game.getAnimationsPerformer().enqueueAnimation(animation);
				if (!game.useBriefs())
					game.getMessageService().write(game.getMessages().bundle_get("you_notice_a_trap"));
			}
		}
	}

	void solveDeathEffect(IAnimate killed) {
		final MKind mkind = killed.getMonsterKind();
		final DeathEffectKind deathEffectKind = mkind.toDeathEffectKind();
		if (deathEffectKind == null)
			return;

		switch (deathEffectKind) {
		case POISON_SPLASH_5: {
			solvePoisonSplash(killed, 5);
			return;
		}
		}
		throw Exceptions.newUnmatchedISE(deathEffectKind);
	}

	void solveSpatter(Level<I, ?> level, Spatter spatter) {
		if (level == null)
			/* Cannot do */
			return;

		final int q = spatter.quantity;
		if (q == 0)
			return;
		final HTitle<I> title = game.getTitle();
		Direction d = spatter.d;
		final IRNG detail = game.getDetailRNG();
		if (d == null)
			d = detail.getRandomElement(Direction.values());
		final Coord base = spatter.where;
		for (int j = 0; j < q; j++) {
			Direction fly = null;
			switch (detail.nextInt(3)) {
			case 0:
				fly = d;
				break;
			case 1:
				fly = d.clockwise();
				break;
			case 2:
				fly = d.counterClockwise();
				break;
			}
			if (fly == null) {
				/* Should not happen */
				assert false;
				continue;
			}
			final Coord c = base.translate(fly);
			level.grid.increaseBloodSpatter(title, level.getIdentifier(), c.x, c.y);
		}
	}

	private void solvePoisonSplash(IAnimate killed, int poisonLevel) {
		final Coord center = killed.toCoord();
		final Level<?, ?> level = killed.getLevel();
		if (level == null) {
			assert false;
			return;
		}
		if (center == null || !level.grid.isInGrid(center)) {
			assert false;
			return;
		}
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();

		final IColor color = RunicKind.POISON.getColor();
		ms.write(msgs.theFooExplodesUponDying(killed), color);

		final HPool pool = game.getGlobal().getPool();
		final IRNG stable = game.getStableRNG();
		final EnumSet<Direction> splashed = pool.obtainESD();
		try {
			final int nb = stable.between(4, 10);
			for (int i = 0; i < nb; i++)
				splashed.add(stable.getRandomElement(CARDINALS));
			assert !splashed.isEmpty();
			List<IAnimation> atoms = null;
			for (Direction dir : CARDINALS) {
				if (!splashed.contains(dir))
					continue;
				final Coord neighbor = center.translate(dir);
				final IMapCell mc = level.getMapCellAt(neighbor);
				if (mc == null)
					continue;
				final boolean visible = visibleByPlayersFOV(level, neighbor);
				final IAnimate walker = UnsafeMapCell.getWalker(mc);
				if (walker != null) {
					/* Do the effect on 'walker', even if not visible */
					assert walker.getLevel() == level;
					if (visible)
						ms.write(msgs.theFooIsCoveredWithPoisonLiquid(walker), color);
					/* Apply poison */
					poison(poisonLevel, walker, /* hit proba */ 100, null, PoisonAttacker.INSTANCE, true, true);
				}
				if (visible) {
					/* Visible: add animation */
					if (atoms == null)
						atoms = Lists.newArrayList();
					final IAnimation atom = new IAnimation.Tint(level,
							IAnimation.Sequence.DEFAULT_NINE_SPARKS_ATOM_DURATION, neighbor, color, Boolean.FALSE);
					/* We could write the message with a postcondition but I don't bother */
					atoms.add(atom);
				}
			}
			final /* @Nullable */ IAnimation sequence = atoms == null ? null : IAnimation.Sequence.create(atoms);
			if (sequence != null) {
				assert sequence.getAnimationKind() != AnimationKind.NOP;
				sequence.setLockInputAndIgnoreScheduling();
				game.getAnimationsPerformer().enqueueAnimation(sequence);
			}
		} finally {
			pool.freeESD(splashed);
		}
	}

}
