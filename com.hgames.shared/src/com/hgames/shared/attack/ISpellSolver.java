package com.hgames.shared.attack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.MustRunnable;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.LightningSolver.LightningTrigger;
import com.hgames.shared.attack.SpellBook.WizardLevel;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.BarrelAboutToBlow;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IAnimate.Attributes;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.group.IGroup.GroupKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.BarrelKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.monster.AI;
import com.hgames.shared.monster.DragonColor;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.monster.Monsters.MonstersFactory;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.scheduling.BombOrBarrelEvent;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.Team;
import com.hgames.shared.technique.IAOE;
import com.hgames.shared.technique.IAOE.CoordNDouble;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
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
	public static class Impl<T> extends IAttackSolver.Skeleton<T, IAnimate> implements ISpellSolver<T> {

		protected final Game<T> game;

		protected final IAnimate attacked;

		/** The spell to cast */
		protected final ISpell spell;

		protected final/* @Nullable */WizardLevel wizardLevel;

		protected boolean wasCast = false;

		@SuppressWarnings("unchecked")
		public Impl(Game<T> game, IAnimate attacker, IAnimate attacked, ISpell spell) {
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
			if (wizardLevel == null || !spell.isReady())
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
			final SpellKind sk = spell.getSpellKind();
			switch (sk) {
			case DRAGON_BREATH:
				return solveDragonBreath();
			case BLOOD_LUST:
				return solveBloodLust();
			case PROTECTION:
				return solveProtection();
			case RAISE_SKELETON:
				return solveRaiseSkeleton();
			case FIREBOLT: {
				final IAnimate target = chooseTargetForOffensiveSpell(spell.getRadius(wizardLevel));
				if (target == null)
					return false;
				final IColor offensiveColor = wizardLevel.toOffensiveColor();
				final IAnimation a = new IAnimation.Slide(level, attacker.toCoord(), Constants.SHIELD,
						offensiveColor, target.toCoord(), true, -1);
				a.setPost(new MustRunnable() {
					@Override
					protected void run0() {
						if (attacked.isPlayer())
							game.writeInInfoPanel(
									game.getGlobal().messages.yourSkinBurnsAsYourHitByAFirebolt(),
									game.getColorCenter().get(offensiveColor));
						attacked.setHealth(attacked.getHealth()
								- (SpellKind.getFireboltDamage() + wizardLevel.getDamageModifier()));
						if (attacked.isDead()) {
							final Level<?> l = attacked.getLevel();
							if (l != null)
								l.remove(attacked, true, null, false);
						}
					}
				});
				addAnimation(a);
				return true;
			}
			case HEALTH: {
				final IColor icolor = PotionKind.HEALTH.toIColor();
				final IAnimate target = genericSolveDefensiveBeamSpell(SpellKind.HEALTH, icolor, null,
						attacker.getMonsterKind().getGroupKind());
				if (target == null)
					return false;
				/*
				 * 'true': because 'genericSolveDefensiveBeamSpell' takes care
				 * of selecting a wounded target.
				 */
				addInfo(game.getGlobal().messages.theFooLooksHealthier(target, false, true),
						game.getColorCenter().get(icolor));
				return true;
			}
			case SLOWNESS:
				final TemporaryEffectKind tek = TemporaryEffectKind.SLOWNESS;
				final IColor c = tek.toColor(wizardLevelToColorIndex());
				final IColor opaquec = IColor.Impl.setAlpha(c, 255);
				final IAnimate affected = genericSolveOffensiveBeamSpell(c, TemporaryEffectKind.SLOWNESS);
				if (affected == null)
					return false;
				if (affected.isPlayer())
					addInfo(game.getGlobal().messages.youFeelThatYourEntiredBodyBecomeSlowerAsAPurpleHaze(),
							game.getColorCenter().get(opaquec));
				return true;
			case TELEPORTATION:
				return solveTeleportation();
			}
			throw Utils.newUnmatchedISE(sk);
		}

		/**
		 * @return Whether the spell was cast.
		 */
		protected boolean solveBloodLust() {
			final IAnimate chosen = genericSolveDefensiveSpell(new IColor.Impl(255, 0, 0),
					TemporaryEffectKind.BLOOD_LUST, attacker.getMonsterKind().getGroupKind());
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

			final MKind mkind = attacker.getMonsterKind();
			final boolean baby = MKind.isBabyDragon(mkind);

			{
				final int breathDistance = SpellKind.DRAGON_BREATH.getCastDistance()
						+ (baby ? 0 : SpellKind.CAST_DISTANCE_ADULT_DRAGON_MODIFIER);

				if (breathDistance < Math.round(attackerc.distance(attackedc)))
					/* Too far */
					return false;
			}

			if (SpellKind.DRAGON_BREATH.needLOS()
					&& !level.grid.calculateLOS(true, attackerc.x, attackerc.y, attackedc.x, attackedc.y))
				/* No LOS */
				return false;

			final IAOE.BreathAOE aoe = new IAOE.BreathAOE(attackerc, attackedc);
			final Set<CoordNDouble> area = aoe.effect();

			if (!CoordNDouble.contains(area, attackedc))
				/* Attacked element isn't covered, don't breathe */
				return false;

			/* Do it */
			final IMapCell[][] map = level.grid.map;

			/*
			 * Let's check if another dragon is covered. If yes, the dragon
			 * doesn't breath. Otherwise he doesn't care.
			 */
			for (CoordNDouble covered : area) {
				final IAnimate walker = level.extras.getWalkerAt(covered.c.x, covered.c.y);
				if (walker != null && walker.getMonsterKind().isDragon())
					/* Not hitting a fellow */
					return false;
			}

			/* Do the effect */
			final DragonColor dragonColor = mkind.toDragonColor();
			for (CoordNDouble covered : area) {
				final IAnimate walker = level.extras.getWalkerAt(covered.c.x, covered.c.y);
				if (walker != null)
					handleDragonBreathHit(dragonColor, baby, walker);
			}

			/* Do the animation */
			final IColor color = dragonColor.getColor();
			final Map<Integer, List<Coord>> distance2Cells = new HashMap<>(4);
			final HPool pool = game.getGlobal().pool;
			final PriorityQueue<CoordAndDistance> candidates = pool.obtainPQCAD();
			try {
				for (CoordNDouble cnd : area) {
					final Coord c = cnd.c;
					final double dist = c.distance(attackerc);
					final CoordAndDistance cnd2 = pool.obtainCnD();
					cnd2.c = c;
					cnd2.distance = dist;
					candidates.add(cnd2);
				}
				while (!candidates.isEmpty()) {
					final CoordAndDistance first = candidates.remove();
					final int d = (int) Math.floor(first.distance);
					List<Coord> list = distance2Cells.get(d);
					if (list == null) {
						list = new ArrayList<Coord>();
						distance2Cells.put(d, list);
					}
					list.add(first.c);
					pool.freeCnD(first);
				}
			} finally {
				assert candidates.isEmpty();
				pool.freePQCAD(candidates);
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
							final IMapCell sge = map[covered.c.x][covered.c.y];
							final BarrelKind bk = getBarrelKind(sge);
							if (bk != null) {
								scheduler.execute(new BombOrBarrelEvent<T>(game, (Level<T>) level,
										new BarrelAboutToBlow(covered.c, bk)));
								done |= true;
							}
						}
						if (done) {
							/* Required before giving control back */
							scheduler.playBeforePlayerTurn();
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
			final IAnimate chosen = genericSolveDefensiveSpell(new IColor.Impl(249, 176, 0),
					TemporaryEffectKind.PROTECTION, attacker.getMonsterKind().getGroupKind());
			if (chosen == null)
				return false;

			addInfo(global.messages.wavesHisHandAndAProtectiveHazeCoalesesAround(attacker, chosen), game
					.getColorCenter().get(TemporaryEffectKind.PROTECTION.toColor(wizardLevelToColorIndex())));
			return true;
		}

		/**
		 * @param tek
		 *            The effect to put on the target, if non-{@code null}.
		 * @return The enemy on which the spell was cast, if any.
		 */
		protected/* @Nullable */IAnimate genericSolveDefensiveBeamSpell(SpellKind sk, IColor ic,
				/* @Nullable */ TemporaryEffectKind tek, /* @Nullable */ GroupKind gk) {
			final IAnimate target = chooseTargetForDefensiveSpell(tek, gk);
			if (target == null)
				return null;
			else {
				/* Record an animation */
				final Coord acoord = attacker.toCoord();
				final Coord tcoord = target.toCoord();
				if (!acoord.isAdjacent(tcoord))
					addAnimation(new IAnimation.Beam(level, 1, acoord, tcoord, true, ic, true));
				if (tek != null)
					target.getAttributes().addTemporaryEffect(tek, spell.getDuration(wizardLevel));
				return target;
			}
		}

		/**
		 * @param tek
		 *            The effect to put on the target, if non-{@code null}.
		 * @return The enemy on which the spell was cast, if any.
		 */
		protected/* @Nullable */IAnimate genericSolveOffensiveBeamSpell(IColor ic,
				/* @Nullable */ TemporaryEffectKind tek) {
			final IAnimate target = chooseTargetForOffensiveSpell(-1);
			if (target == null)
				return null;
			else {
				/* Record an animation */
				final Coord acoord = attacker.toCoord();
				final Coord tcoord = target.toCoord();
				if (!acoord.isAdjacent(tcoord))
					addAnimation(new IAnimation.Beam(level, 1, acoord, tcoord, true, ic, true));
				if (tek != null)
					target.getAttributes().addTemporaryEffect(tek, spell.getDuration(wizardLevel));
				return target;
			}
		}

		/**
		 * @param tek
		 *            The effect to put on the target, if non-{@code null}.
		 * @return The friend on which the spell was cast, if any.
		 */
		protected/* @Nullable */IAnimate genericSolveDefensiveSpell(IColor ic,
				/* @Nullable */ TemporaryEffectKind tek, /* @Nullable */ GroupKind gk) {
			final IAnimate target = chooseTargetForDefensiveSpell(tek, gk);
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

			final IMapCell[][] map = lvl.grid.map;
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
				final IMapCell sge = map[c.x][c.y];
				switch (sge.getMapCellKind()) {
				case FLOOR:
					final IMapCell.Floor stack = (IMapCell.Floor) sge;
					final IAnimate below = stack.getBelowFloor();
					if (below == null || !below.isDead())
						continue;
					if (stack.canPutAnimate(false, false, false)) {
						/* Can place the skeleton at 'c' directly */
						candidates.add(new CorpseAndPopLocationAndDistance(c, c, c.distance(target_c)));
					} else {
						for (Direction d : Direction.values()) {
							final Coord adjacent_c = c.translate(d);
							if (lvl.grid.isInGrid(adjacent_c)
									&& map[adjacent_c.x][adjacent_c.y].canPutAnimate(false, false, false)) {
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
				case CHASM:
				case WALL:
					continue;
				}
				Utils.newUnmatchedISE(sge.getMapCellKind());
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
			final IAnimate skeleton = mf.create(attacker.getTeam(), MKind.SKELETON,
					new AI(AI.AIState.WANDERING));
			/* Add the skeleton */
			final boolean added = lvl.addAnimateElementAt(skeleton, pop, Direction.OUTWARDS, false);
			if (!added) {
				Global.infoLog(Tags.GAME, "Could not place monster when casting " + SpellKind.RAISE_SKELETON);
				return false;
			}
			/* Then remove the corpse */
			final int x = poll.corpse.x;
			final int y = poll.corpse.y;
			((IMapCell.Floor) map[x][y]).remove(false, false, true);
			/* Enqueue the skeleton's turn */
			game.getScheduler().schedule(new MonsterTurnEvent<T>(game, skeleton));
			/* Then tell something, if incantation if visible */
			if (Boolean.TRUE.equals(level.visibleByPlayersFOV(attacker_c)))
				addInfo(global.messages.wavesHisHandAndAFooAppear(attacker, skeleton.getMonsterKind()), null);
			/* And record an animation, if raised monster visible */
			final Coord skeleton_c = skeleton.toCoord();
			if (Boolean.TRUE.equals(level.visibleByPlayersFOV(skeleton_c))) {
				final HColorCenter<T> hcc = game.getColorCenter();
				final T color = hcc.getFGColor(skeleton);
				if (color != null)
					addAnimation(IAnimation.Sequence.createNineSparks(lvl, skeleton_c, hcc.toIColor(color),
							global.detailRNG, 3, false));
			}
			return true;
		}

		protected boolean solveTeleportation() {
			if (attacker.isPlayer())
				return false;
			final AI ai = attacker.getAI();
			switch (ai.getState()) {
			case GUARDING:
			case SLEEPING:
			case WANDERING:
				return false;
			case HUNTING:
				final IAnimate hunted = ai.getHunted();
				if (hunted == null)
					return false;
				final Coord huntedc = hunted.toCoord();
				final Coord attackerc = attacker.toCoord();
				final int actualDistance = (int) Math.floor(huntedc.distance(attackerc));
				final int preferredDistance = attacker.getPreferredAttackDistance();
				if (preferredDistance < actualDistance || !isAttackerInDanger())
					/* I'm not in danger, I do not need to teleport */
					return false;
				final Global glo = game.getGlobal();
				final HPool pool = glo.pool;

				final boolean waterborn = attacker.getMonsterKind().isWaterborn();
				final boolean flying = attacker.isFlying();

				final ArrayList<Coord> circle = pool.obtainALC();
				final PriorityQueue<CoordAndDistance> queue = pool.obtainPQCAD();
				try {
					DungeonUtility.circle(attackerc.x, attackerc.y,
							Math.min((int) Math.floor(attacker.getRace().getSightDistance()),
									spell.getCastDistance(wizardLevel)),
							circle);
					if (circle == null)
						/* Cannot do */
						return false;
					final int sz = circle.size();
					for (int i = 0; i < sz; i++) {
						final Coord c = circle.get(i);
						if (!DungeonUtility.inLevel(level.grid.map, c.x, c.y))
							continue;
						final double distance = Integer.MAX_VALUE - c.distance(huntedc);
						if (distance < actualDistance)
							/* It'd get me closer! */
							continue;
						final IMapCell mc = level.grid.map[c.x][c.y];
						if (!mc.canPutAnimate(waterborn, flying, false))
							continue;
						final CoordAndDistance cnd = pool.obtainCnD();
						cnd.c = c;
						/* Because we search the farthest cell */
						cnd.distance = distance;
						queue.add(cnd);
					}
					while (!queue.isEmpty()) {
						final CoordAndDistance cnd = queue.remove();
						final IAnimate walker = level.extras.getWalkerAt(cnd.c);
						if (walker != null)
							/* Cannot teleport */
							continue;
						final Coord dest = cnd.c;
						pool.freeCnD(cnd);
						if (teleportTo(dest))
							return true;
					}
					return false;
				} finally {
					pool.freeALC(circle);
					while (!queue.isEmpty())
						pool.freeCnD(queue.remove());
					pool.freePQCAD(queue);
				}

			}
			throw Utils.newUnmatchedISE(ai.getState());
		}

		/**
		 * We post the following: a teleport-disappear animation than runs and
		 * make the attacker disappears at its end. This animation will also
		 * post the reappearing part: an animation (at the destination) that
		 * make the attacker reappars when it terminates.
		 */
		private boolean teleportTo(final Coord dest) {
			final IColor white = IColor.Impl.WHITE;
			final IColor icolor = IColor.Impl.BLUE;
			final T color = game.getColorCenter().get(icolor);
			final IAnimation disappear = IAnimation.Sequence.createNineCircleGradient(level,
					IAnimation.Sequence.DEFAULT_NINE_CIRCLE_DURATION, attacker.toCoord(), white, icolor,
					false);
			game.locked |= true; // (A)
			disappear.setPost(new MustRunnable() {
				@Override
				protected void run0() {
					if (attacker.getLevel() != level || level.extras.getWalkerAt(dest) != null) {
						/* Something changed */
						Global.infoLog(Tags.GAME, "Cancelling teleportation of " + attacker);
						game.locked = false; // Matches (A)
						return;
					}
					final IMessages messages = game.getGlobal().messages;
					final boolean disappearanceVisible = game.extras.visibleFromAPlayer(level,
							attacker.toCoord());
					if (disappearanceVisible)
						game.writeInInfoPanel(messages.theFooTeleportsInABlueHaze(attacker, true, true),
								color);
					/*
					 * Recall that MonsterTurnEvent will take care of
					 * unscheduling me
					 */
					level.remove(attacker, false, null, false);
					game.putMapsForPlayers(false);
					final boolean reappearitionVisibleFromPlayer = game.extras.visibleFromAPlayer(level,
							dest);
					final MustRunnable reappearition = new MustRunnable() {
						@Override
						protected void run0() {
							try {
								run1();
							} finally {
								if (reappearitionVisibleFromPlayer)
									game.locked = false; // Matches (A)
							}
						}

						protected void run1() {
							if (attacker.getLevel() != level || level.extras.getWalkerAt(dest) != null)
								/* Something changed */
								return;
							final boolean added = level.addAnimateElementAt(attacker, dest,
									Direction.OUTWARDS, false);
							if (added) {
								if (game.extras.visibleFromAPlayer(level, dest))
									game.writeInInfoPanel(messages.theFooTeleportsInABlueHaze(attacker, false,
											disappearanceVisible), color);
								/* Reschedule */
								game.getScheduler().schedule(new MonsterTurnEvent<T>(game, attacker));
								game.putMapsForPlayers(false);
							} else {
								Global.infoLog(Tags.GAME,
										"Cannot put " + attacker + " at its teleportation's destination ("
												+ dest.x + "," + dest.y
												+ "). It can happen but it should be rare.");
							}
						}
					};
					if (recovery) {
						reappearition.recovery |= true;
						reappearition.run();
					} else {
						if (!reappearitionVisibleFromPlayer)
							game.locked = false; // Matches (A)
						final IAnimation reappear = reappearitionVisibleFromPlayer
								? IAnimation.Sequence.createNineCircleGradient(level,
										IAnimation.Sequence.DEFAULT_NINE_CIRCLE_DURATION, dest, icolor, white,
										false)
								: new IAnimation.Nop(level, 0f);
						reappear.setPost(reappearition);
						game.getAnimationsPerformer().enqueueAnimation(reappear);
					}
				}
			});
			game.getAnimationsPerformer().enqueueAnimation(disappear);
			return true;
		}

		/**
		 * @param tek
		 *            The effect to put on the target, if non-{@code null}.
		 * @param gk
		 *            The group kind which the result should belong to, or null
		 *            if irrelevant.
		 * @return The friend that is closest to {@link #attacked} and within
		 *         cast distance.
		 */
		private/* @Nullable */IAnimate chooseTargetForDefensiveSpell(/* @Nullable */TemporaryEffectKind tek,
				/* @Nullable */ GroupKind gk) {
			final Level<?> l = attacker.getLevel();
			if (l == null)
				/* Should not happen */
				return null;
			final IMapCell[][] map = l.grid.map;
			final int width = map.length;
			final int height = width == 0 ? 0 : map[0].length;
			final Coord caster = attacker.toCoord();
			final Coord target_c = attacked.toCoord();
			final Iterator<Coord> it = new SquidIterators.CenteredSquare(width, height, caster,
					spell.getCastDistance(wizardLevel));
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
						if (needLos && !l.grid.calculateLOS(!attacker.isPlayer(), caster.x, caster.y,
								target_c.x, target_c.y))
							continue;
						if (tek != null && 0 < walker.getAttributes().getLevel(tek))
							/*
							 * Target has this effect already. Not doing it
							 * twice.
							 */
							continue;
						switch (spell.getSpellKind()) {
						case DRAGON_BREATH:
						case FIREBOLT:
						case RAISE_SKELETON:
						case SLOWNESS:
						case TELEPORTATION:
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
					Global.infoLog(Tags.GAME,
							candidates.size() + " candidate" + (candidates.size() == 1 ? "" : "s")
									+ " on which to cast " + spell.getSpellKind());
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
		 * @param radius
		 *            The radius of {@code spell} or anything negative if
		 *            irrelevant.
		 */
		private IAnimate chooseTargetForOffensiveSpell(int radius) {
			final Team atteam = attacker.getTeam();
			final Set<Coord> enemies = level.getEnemiesOf(atteam);
			final Iterator<Coord> it = enemies.iterator();
			final HPool pool = game.getGlobal().pool;
			final PriorityQueue<CoordAndDistance> candidates = pool.obtainPQCAD();
			try {
				while (it.hasNext()) {
					final Coord next = it.next();
					final IAnimate a = level.extras.getWalkerAt(next);
					final int locprio = priorityAsTargetForOffensiveSpell(a);
					if (locprio < 0)
						/* Ruled out */
						continue;
					if (0 <= radius) {
						/*
						 * Check for the presence of a monster of my team within
						 * the radius. If yes, skip this target.
						 */
						if (level.extras.hasWalkableMemberOfIn(pool, atteam, next, false, radius))
							continue;
					}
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

		private int priorityAsTargetForOffensiveSpell(IAnimate candidate) {
			final SpellKind kind = spell.getSpellKind();
			final Coord ac = attacker.toCoord();
			final Coord cc = candidate.toCoord();
			if (spell.getCastDistance(wizardLevel) < (int) Math.ceil(ac.distance(cc)))
				/* Too far */
				return -1;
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
						if (blocksBeam(mc))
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

		private void handleDragonBreathHit(DragonColor color, boolean baby, /* @Nullable */ IAnimate hit) {
			if (hit == null || hit == attacker)
				return;
			final int level = color.getRunicLevel(baby);
			switch (color) {
			case GREEN:
				final boolean affected = ContactAttackSolver.handlePoison(level, global.detailRNG, attacked,
						/* hit proba */ 50);
				if (affected)
					addInfo(global.messages.hitByDragonBreath(attacked, baby, color));
				return;
			case BLUE:
				@SuppressWarnings("unchecked")
				final LightningSolver<T> lsolver = new LightningSolver<T>(game,
						(Level<T>) attacked.getLevel(), attacker, level, attacked,
						LightningTrigger.DRAGON_BREATH);
				lsolver.solve();
				lsolver.pourInto(this);
				return;
			case BLACK:
			case GOLD:
			case RED:
				return;
			}
			throw Utils.newUnmatchedISE(color);
		}

		private boolean coversBarrels(Collection<? extends CoordNDouble> cs) {
			final Iterator<? extends CoordNDouble> it = cs.iterator();
			while (it.hasNext()) {
				final Coord c = it.next().c;
				final IMapCell sge = level.grid.map[c.x][c.y];
				if (getBarrelKind(sge) != null)
					return true;
			}
			return false;
		}

		private boolean blocksBeam(IMapCell mc) {
			return 0.5 < Grid.computeLightResistance(level.grid.config, mc, 0);
		}

		private /* @Nullable */ BarrelKind getBarrelKind(IMapCell sge) {
			switch (sge.getMapCellKind()) {
			case FLOOR:
				final IMapCell.Floor stack = (IMapCell.Floor) sge;
				return stack.getBarrelKind();
			case CHASM:
			case WALL:
				return null;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}

		private int wizardLevelToColorIndex() {
			switch (wizardLevel) {
			case MASTER:
				return 3;
			case NORMAL:
				return 2;
			case NOOB:
				return 1;
			}
			throw Utils.newUnmatchedISE(wizardLevel);
		}
	}

}
