package com.hgames.shared.attack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.LightningSolver.LightningTrigger;
import com.hgames.shared.attack.SpellBook.WizardLevel;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.Barrel;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.BarrelKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.DragonColor;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.monster.MonsterAIState;
import com.hgames.shared.monster.Monsters.MonstersFactory;
import com.hgames.shared.scheduling.BombOrBarrelEvent;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.Team;
import com.hgames.shared.technique.IAOE;
import com.hgames.shared.technique.IAOE.CoordNDouble;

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
	public static class Impl<T> extends IAttackSolver.Skeleton<T, IAnimateElement>
			implements ISpellSolver<T> {

		protected final Game<T> game;

		protected final IAnimateElement attacked;

		/** The spell to cast */
		protected final ISpell spell;

		protected final/* @Nullable */WizardLevel wizardLevel;

		protected boolean wasCast = false;

		@SuppressWarnings("unchecked")
		public Impl(Game<T> game, IAnimateElement attacker, IAnimateElement attacked, ISpell spell) {
			super(game, (Level<T>) attacker.getLevel(), attacker);
			assert attacker.getLevel() == attacked.getLevel();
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
			case DRAGON_BREATH:
				return solveDragonBreath();
			case BLOOD_LUST:
				return solveBloodLust();
			case PROTECTION:
				return solveProtection();
			case RAISE_SKELETON:
				return solveRaiseSkeleton();
			}
			throw Utils.newUnmatchedISE(spell.getSpellKind());
		}

		/**
		 * @return Whether the spell was cast.
		 */
		protected boolean solveBloodLust() {
			final IAnimateElement chosen = genericSolveDefensiveSpell(new IColor.Impl(255, 0, 0),
					TemporaryEffectKind.BLOOD_LUST);
			if (chosen == null)
				return false;

			addInfo(global.messages.wavesHisHandAndAFooBloodLustGetsDecupled(attacker, chosen), null);
			return true;
		}

		/**
		 * @return Whether the breath was done.
		 */
		protected boolean solveDragonBreath() {
			if (!attacker.getMonsterKind().isDragon()) {
				Global.errLog(Tags.GAME,
						"Seeing a dragon breath performed by a " + attacker.getMonsterKind());
				return false;
			}

			final Coord attackerc = attacker.toCoord();
			final Coord attackedc = attacked.toCoord();

			if (!level.grid.calculateLOS(true, attackerc.x, attackerc.y, attackedc.x, attackedc.y))
				/* No LOS */
				return false;

			final IAOE.BreathAOE aoe = new IAOE.BreathAOE(attackerc, attackedc);
			final Set<CoordNDouble> area = aoe.effect();

			if (!CoordNDouble.contains(area, attackedc))
				/* Attacked element isn't covered, don't breathe */
				return false;

			/* Do it */
			final IStackedGridElements[][] map = level.grid.map;

			/*
			 * Let's check if another dragon is covered. If yes, the dragon
			 * doesn't breath. Otherwise he doesn't care.
			 */
			for (CoordNDouble covered : area) {
				final IStackedGridElements sge = map[covered.c.x][covered.c.y];
				switch (sge.getKind()) {
				case WALL:
					continue;
				case STACKABLE:
					final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
					final IAnimateElement walker = stack.getWalker();
					if (walker == null)
						/* There cannot be a rider btw */
						continue;
					if (!walker.isPlayer() && walker.getMonsterKind().isDragon())
						/* Not hitting a fellow */
						return false;
					final IAnimateElement rider = stack.getRider();
					if (rider == null)
						continue;
					if (!rider.isPlayer() && rider.getMonsterKind().isDragon())
						/* Not hitting a fellow */
						return false;
					continue;
				}
				throw Utils.newUnmatchedISE(sge.getKind());
			}

			/* Do the effect */
			final DragonColor dragonColor = attacker.getMonsterKind().toDragonColor();
			for (CoordNDouble covered : area) {
				final IStackedGridElements sge = map[covered.c.x][covered.c.y];
				switch (sge.getKind()) {
				case WALL:
					continue;
				case STACKABLE:
					final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
					handleDragonBreathHit(dragonColor, stack.getWalker());
					handleDragonBreathHit(dragonColor, stack.getRider());
					continue;
				}
				throw Utils.newUnmatchedISE(sge.getKind());
			}

			/* Do the animation */
			final Queue<CoordAndDistance> candidates = new PriorityQueue<CoordAndDistance>(area.size(),
					CoordAndDistance.COMP);
			for (CoordNDouble cnd : area) {
				final Coord c = cnd.c;
				final double dist = c.distance(attackerc);
				candidates.add(new CoordAndDistance(c, dist));
			}
			final IColor color = dragonColor.toRunic().getColor();
			final Map<Integer, List<Coord>> distance2Cells = new HashMap<>(4);
			while (!candidates.isEmpty()) {
				final CoordAndDistance first = candidates.remove();
				final int d = (int) Math.floor(first.distance);
				List<Coord> list = distance2Cells.get(d);
				if (list == null) {
					list = new ArrayList<Coord>();
					distance2Cells.put(d, list);
				}
				list.add(first.c);
			}
			final IAnimation anim = new IAnimation.Breath(level, distance2Cells, color, true);
			if (coversBarrels(area)) {
				game.locked = true;
				/*
				 * Enqueue destruction of barrels covered by the breath, after
				 * the breath animation. Here's we're within a call to
				 * playUntilPlayerTurn(); hence the player's turn is going to be
				 * ticked when returning (PrePlayerTurn.doIt). That is why we
				 * don't need to do it in the Runnable.
				 */
				final Runnable destroyBarrels = new Runnable() {
					@SuppressWarnings("unchecked")
					@Override
					public void run() {
						final Scheduler scheduler = game.getScheduler();
						final Level<?> level = attacker.getLevel();
						boolean done = false;
						for (CoordNDouble covered : area) {
							final IStackedGridElements sge = map[covered.c.x][covered.c.y];
							final BarrelKind bk = getBarrelKind(sge);
							if (bk != null) {
								scheduler.execute(new BombOrBarrelEvent<T>(game, (Level<T>) level,
										new Barrel(covered.c, bk)));
								done |= true;
							}
						}
						if (done) {
							/* Required before giving control back */
							scheduler.safePlayBeforePlayerTurn();
							// Maybe not, if he got killed by the barrel:
							// assert scheduler.isPlayerTurnNext();
						}
						game.locked = false;
					}
				};
				anim.setPost(destroyBarrels);
			}
			/* else avoid locking the game */
			addAnimation(anim);
			return true;
		}

		/**
		 * @return Whether the spell was cast.
		 */
		protected boolean solveProtection() {
			final IAnimateElement chosen = genericSolveDefensiveSpell(new IColor.Impl(249, 176, 0),
					TemporaryEffectKind.PROTECTION);
			if (chosen == null)
				return false;

			addInfo(global.messages.wavesHisHandAndAShieldCoalesesAround(attacker, chosen), null);
			return true;
		}

		/**
		 * @param tek
		 *            The effect to put on the target, if non-{@code null}.
		 * @return The friend on which the spell was cast, if any.
		 */
		protected/* @Nullable */IAnimateElement genericSolveDefensiveSpell(IColor ic,
				/* @Nullable */ TemporaryEffectKind tek) {
			final IAnimateElement target = chooseTargetForDefensiveSpell(tek);
			if (target == null)
				return null;
			else {
				/* Record an animation */
				addAnimation(IAnimation.Sequence.createNineSparks(attacker.getLevel(), target.toCoord(), ic,
						global.detailRNG, 3, false));
				if (tek != null)
					target.getAttributes().addTemporaryEffect(tek, spell.getDuration(wizardLevel));
				return target;
			}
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

			final Level<?> lvl = attacker.getLevel();

			final IStackedGridElements[][] map = lvl.grid.map;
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
			final Iterator<Coord> it = new SquidIterators.CenteredSquare(width, height, attacker_c,
					spell.getCastDistance(wizardLevel));
			/* Search where to cast the spell */
			while (it.hasNext()) {
				final Coord c = it.next();
				assert lvl.grid.isInGrid(c);
				final IStackedGridElements sge = map[c.x][c.y];
				switch (sge.getKind()) {
				case STACKABLE:
					final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
					final IAnimateElement below = stack.getBelowFloor();
					if (below == null || !below.isDead())
						continue;
					if (stack.canPutWalker(false, false)) {
						/* Can place the skeleton at 'c' directly */
						candidates.add(new CorpseAndPopLocationAndDistance(c, c, c.distance(target_c)));
					} else {
						for (Direction d : Direction.values()) {
							final Coord adjacent_c = c.translate(d);
							if (lvl.grid.isInGrid(adjacent_c)
									&& map[adjacent_c.x][adjacent_c.y].canPutWalker(false, false)) {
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
			final IAnimateElement skeleton = mf.create(attacker.getTeam(), MKind.SKELETON,
					new MonsterAIState(MonsterAIState.State.WANDERING));
			/* Add the skeleton */
			final boolean added = lvl.addAnimateElementAt(skeleton, pop, Direction.OUTWARDS, false);
			if (!added) {
				Global.infoLog(Tags.GAME, "Could not place monster when casting " + SpellKind.RAISE_SKELETON);
				return false;
			}
			/* Then remove the corpse */
			final int x = poll.corpse.x;
			final int y = poll.corpse.y;
			lvl.grid.set(x, y,
					((IStackedGridElements.Stack) map[x][y]).remove(false, false, false, false, true));
			/* Enqueue the skeleton's turn */
			game.getScheduler().schedule(new MonsterTurnEvent<T>(game, skeleton));
			/* Then tell something, if incantation if visible */
			if (Boolean.TRUE.equals(level.visibleByPlayersFOV(attacker_c)))
				addInfo(global.messages.wavesHisHandAndAFooAppear(attacker, skeleton.getMonsterKind()), null);
			/* And record an animation, if raised monster visible */
			final Coord skeleton_c = skeleton.toCoord();
			if (Boolean.TRUE.equals(level.visibleByPlayersFOV(skeleton_c))) {
				final HColorCenter<T> hcc = game.getColorCenter();
				final T color = hcc.getColor(skeleton);
				if (color != null)
					addAnimation(IAnimation.Sequence.createNineSparks(lvl, skeleton_c, hcc.toIColor(color),
							global.detailRNG, 3, false));
			}
			return true;
		}

		/**
		 * @param tek
		 *            The effect to put on the target, if non-{@code null}.
		 * @return The friend that is closest to {@link #attacked} and within
		 *         cast distance.
		 */
		private/* @Nullable */IAnimateElement chooseTargetForDefensiveSpell(
				/* @Nullable */TemporaryEffectKind tek) {
			final Level<?> l = attacker.getLevel();
			if (l == null)
				/* Should not happen */
				return null;
			final IStackedGridElements[][] map = l.grid.map;
			final int width = map.length;
			final int height = width == 0 ? 0 : map[0].length;
			final Coord caster = attacker.toCoord();
			final Coord target_c = attacked.toCoord();
			final Iterator<Coord> it = new SquidIterators.CenteredSquare(width, height, caster,
					spell.getCastDistance(wizardLevel));
			final boolean needLos = spell.getSpellKind().needLOS();
			final Queue<CoordAndDistance> candidates = new PriorityQueue<CoordAndDistance>(1,
					CoordAndDistance.COMP);
			final Team mine = attacker.getTeam();
			while (it.hasNext()) {
				final Coord next = it.next();
				final IStackedGridElements sge = map[next.x][next.y];
				if (sge.isWall())
					continue;
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				final IAnimateElement walker = stack.getWalker();
				if (walker == null)
					continue;
				if (!walker.getTeam().equals(mine))
					continue;
				if (needLos && !l.grid.calculateLOS(!attacker.isPlayer(), caster.x, caster.y, target_c.x,
						target_c.y))
					continue;
				if (tek != null && 0 < walker.getAttributes().getLevel(tek))
					/* Target has this effect already. Not doing it twice. */
					continue;
				candidates.add(new CoordAndDistance(next, next.distance(target_c)));
			}
			if (candidates.isEmpty())
				return null;
			if (Global.DEBUG)
				Global.infoLog(Tags.GAME, candidates.size() + " candidate"
						+ (candidates.size() == 1 ? "" : "s") + " on which to cast " + spell.getSpellKind());
			final CoordAndDistance fst = candidates.remove();
			final IStackedGridElements sge = map[fst.c.x][fst.c.y];
			if (sge.isWall()) {
				Global.errLog(Tags.GAME,
						"Unexpected state in ISpellSolver.Impl.chooseTargetForDefensiveSpell (1)");
				return null;
			}
			final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
			final IAnimateElement walker = stack.getWalker();
			if (walker == null) {
				Global.errLog(Tags.GAME,
						"Unexpected state in ISpellSolver.Impl.chooseTargetForDefensiveSpell (2)");
				return null;
			}
			final IAnimateElement rider = stack.getRider();
			return rider == null ? walker : rider;
		}

		private void handleDragonBreathHit(DragonColor color, /* @Nullable */ IAnimateElement hit) {
			if (hit == null || hit == attacker)
				return;
			final int level = color.getRunicLevel();
			switch (color) {
			case GREEN:
				final boolean affected = ContactAttackSolver.handlePoison(level, global.detailRNG, attacked,
						/* hit proba */ 50);
				if (affected)
					addInfo(global.messages.hitByDragonBreath(attacked, color));
				return;
			case BLUE:
				@SuppressWarnings("unchecked")
				final LightningSolver<T> lsolver = new LightningSolver<T>(game,
						(Level<T>) attacked.getLevel(), attacker, level, attacked,
						LightningTrigger.DRAGON_BREATH);
				lsolver.solve();
				lsolver.pourInto(this);
				return;
			}
			throw Utils.newUnmatchedISE(color);
		}

		private boolean coversBarrels(Collection<? extends CoordNDouble> cs) {
			final Iterator<? extends CoordNDouble> it = cs.iterator();
			while (it.hasNext()) {
				final Coord c = it.next().c;
				final IStackedGridElements sge = level.grid.map[c.x][c.y];
				if (getBarrelKind(sge) != null)
					return true;
			}
			return false;
		}

		private /* @Nullable */ BarrelKind getBarrelKind(IStackedGridElements sge) {
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				return stack.getBarrelKind();
			case WALL:
				return null;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}

	}

}
