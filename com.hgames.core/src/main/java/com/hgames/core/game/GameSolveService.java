package com.hgames.core.game;

import static squidpony.squidgrid.Direction.CARDINALS;

import java.util.EnumSet;
import java.util.List;

import com.hgames.core.SkeletalSolver;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimation.AnimationKind;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.IAttackSolver.Spatter;
import com.hgames.core.attack.attacker.PoisonAttacker;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.DeathEffectKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * A spinoff of {@link Game}.
 * 
 * @author smelC
 */
class GameSolveService<I extends ILevelIdentifier, T> extends SkeletalSolver {

	private final Game<I, T> game;

	GameSolveService(Game<I, T> game) {
		this.game = game;
	}

	@Override
	public void addInfo(String info) {
		game.getMessageService().write(info);
	}

	@Override
	public void addInfo(String info, IColor color) {
		game.getMessageService().write(info, color);
	}

	@Override
	public void addInfo(IColoredString<IColor> info) {
		game.getMessageService().write(info);
	}

	@Override
	public void addInfos(List<? extends IColoredString<IColor>> others) {
		game.getMessageService().write(others);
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

	@Override
	protected IMessages getMessages() {
		return game.getMessages();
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
					final boolean affected = IAttackSolver.Skeleton.handlePoison(poisonLevel, stable, walker,
							/* hit proba */ 100);
					/* Wake it up, being affected or not doesn't matter */
					wakeUp(walker, PoisonAttacker.INSTANCE);
					if (affected)
						ms.write(msgs.theFooLooksSick(walker));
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
