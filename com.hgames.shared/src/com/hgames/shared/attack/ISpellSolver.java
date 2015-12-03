package com.hgames.shared.attack;

import java.util.Iterator;
import java.util.PriorityQueue;
import java.util.Queue;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Global;
import com.hgames.shared.IAnimation;
import com.hgames.shared.IGame;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.SpellBook.WizardLevel;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.MonsterAIState;
import com.hgames.shared.monster.Monsters.MonstersFactory;
import com.hgames.shared.scheduling.MonsterTurnEvent;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
public interface ISpellSolver<T> extends IAttackSolver<T> {

	/**
	 * This method should only be called after {@link #solve()}.
	 * 
	 * @return Whether the spell was cast.
	 */
	public boolean wasCast();

	/**
	 * @author smelC
	 * 
	 * @param <T>
	 *            The type of colors.
	 */
	public static class Impl<T> extends IAttackSolver.Skeleton<T> implements ISpellSolver<T> {

		protected final IGame<T> game;

		protected final IAnimateElement attacked;

		/** The spell to cast */
		protected final ISpell spell;

		protected final @Nullable WizardLevel wizardLevel;

		protected boolean wasCast = false;

		public Impl(IGame<T> game, IAnimateElement attacker, IAnimateElement attacked, ISpell spell) {
			super(game.getGlobal(), attacker);
			this.game = game;
			this.attacked = attacked;
			this.spell = spell;

			final Attributes attrs = attacker.getAttributes();
			this.wizardLevel = attrs == null ? null
					: (attrs.spellBook == null ? null : attrs.spellBook.getLevel());
		}

		@Override
		public void solve() {
			if (wizardLevel == null || !spell.ready())
				return;

			wasCast = solve0();

			if (wasCast)
				spell.recordCast(wizardLevel);
		}

		@Override
		public boolean wasCast() {
			return wasCast;
		}

		protected boolean solve0() {
			switch (spell.getSpellKind()) {
			case RAISE_SKELETON:
				return solveRaiseSkeleton();
			}
			throw Utils.newUnmatchedISE(spell.getSpellKind());
		}

		/**
		 * @return Whether the spell was cast.
		 */
		protected boolean solveRaiseSkeleton() {
			class CorpseAndPopLocationAndDistance extends CoordAndDistance {

				/** Where the corpse is */
				final Coord corpse;

				/**
				 * @param pop
				 *            Where the skeleton should appear.
				 */
				public CorpseAndPopLocationAndDistance(Coord corpse, Coord pop, double distance) {
					super(pop, distance);
					this.corpse = corpse;
				}
			}

			final Level<?> l = game.getCurrentLevel();
			if (l == null)
				/* Should not happen */
				return false;
			final IStackedGridElements[][] map = l.grid.getMap();
			final int width = map.length;
			final int height = width == 0 ? 0 : map[0].length;
			final Queue<CorpseAndPopLocationAndDistance> candidates = new PriorityQueue<CorpseAndPopLocationAndDistance>(
					1, CoordAndDistance.COMP);
			final Coord attacker_c = attacker.toCoord();
			final Coord target_c = attacked.toCoord();
			/*
			 * Choose square around the caster, because we need to honor the
			 * casting distance. Below we'll choose the corpse that is closer to
			 * the target, in the square around the caster.
			 */
			final Iterator<Coord> it = new SquidIterators.Square(width, height, attacker_c,
					spell.getCastDistance(wizardLevel));
			/* Search where to cast the spell */
			while (it.hasNext()) {
				final Coord c = it.next();
				assert l.grid.isInGrid(c);
				final IStackedGridElements sge = map[c.x][c.y];
				switch (sge.getKind()) {
				case STACKABLE:
					final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
					final IAnimateElement below = stack.getBelowFloor();
					if (below == null || !below.isDead())
						continue;
					if (stack.canPutWalker()) {
						/* Can place the skeleton at 'c' directly */
						candidates.add(new CorpseAndPopLocationAndDistance(c, c, c.distance(target_c)));
					} else {
						for (Direction d : Direction.values()) {
							final Coord adjacent_c = c.translate(d);
							if (l.grid.isInGrid(adjacent_c)
									&& map[adjacent_c.x][adjacent_c.y].canPutWalker()) {
								/* Found an adjacent cell */
								/*
								 * We record the distance w.r.t adjacent_c,
								 * because that's where the skeleton will
								 * appear.
								 */
								candidates.add(new CorpseAndPopLocationAndDistance(c, adjacent_c,
										adjacent_c.distance(target_c)));
								break;
							}
						}
					}
					continue;
				case WALL:
					continue;
				}
				Utils.newUnmatchedISE(sge.getKind());
			}
			if (candidates.isEmpty())
				/* Cannot cast */
				return false;

			/* We're ready, let's do it! */

			final CorpseAndPopLocationAndDistance poll = candidates.poll();
			/* Where the skeleton appears */
			final Coord pop = poll.c;

			/* First make the skeleton appear */
			final MonstersFactory mf = new MonstersFactory(global);
			/* The invoked skeleton receives the caster's team */
			final IAnimateElement skeleton = mf.newSkeleton(attacker.getTeam(),
					new MonsterAIState(MonsterAIState.State.WANDERING));
			/* Add the skeleton */
			final Boolean added = l.addAnimateElementAt(skeleton, pop);
			if (added == null || !added) {
				Global.log(Tags.GAME, "Could not place monster when casting " + SpellKind.RAISE_SKELETON);
				return false;
			}
			/* Then remove the corpse */
			final int x = poll.corpse.x;
			final int y = poll.corpse.y;
			l.grid.set(x, y,
					((IStackedGridElements.Stackable) map[x][y]).remove(false, false, false, false, true));
			/* Enqueue the skeleton's turn */
			game.getScheduler().schedule(new MonsterTurnEvent<T>(game, skeleton));
			/* Then, tell something */
			addInfo(global.messages.wavesHisHandAndAFooAppear(attacker, skeleton.getMonsterKind()), null);
			/* And record an animation */
			addAnimation(IAnimation.Sequence.createNineSparks(0.15f, skeleton.toCoord(),
					/* white */new IColor.Impl(255, 255, 255), global.detailRNG, 3));
			return true;
		}
	}

}
