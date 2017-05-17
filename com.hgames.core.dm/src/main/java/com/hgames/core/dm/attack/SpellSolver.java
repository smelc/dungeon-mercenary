package com.hgames.core.dm.attack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.ItemOrTrap;
import com.hgames.core.dm.MustRunnable;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.Utils.CoordAndDistance;
import com.hgames.core.dm.animations.IAnimation;
import com.hgames.core.dm.animations.statuspanel.HealthPotionAnimation;
import com.hgames.core.dm.animations.statuspanel.VampirismAnimation;
import com.hgames.core.dm.attack.LightningSolver.LightningTrigger;
import com.hgames.core.dm.attack.force.ForceSolver;
import com.hgames.core.dm.attack.teleportation.BarrelTeleporter;
import com.hgames.core.dm.attack.teleportation.ItemTeleporter;
import com.hgames.core.dm.attack.teleportation.WallTeleporter;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.effect.EffectKind;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.game.Game.PlayerChangeLevelException;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.gridelement.Attributes;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.gridelement.IMapCellAffector;
import com.hgames.core.dm.gridelement.floor.FloorTerrain;
import com.hgames.core.dm.group.IGroup.GroupKind;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.BeamSpellKind;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.weapon.IWeaponDamage;
import com.hgames.core.dm.level.BarrelKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.monster.AI;
import com.hgames.core.dm.monster.DragonColor;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.monster.Monsters.MonstersFactory;
import com.hgames.core.dm.pool.HPool;
import com.hgames.core.dm.scheduling.MonsterTurnEvent;
import com.hgames.core.dm.scheduling.Scheduler;
import com.hgames.core.dm.team.Team;
import com.hgames.core.dm.technique.IAOE;
import com.hgames.core.dm.technique.IAOE.CoordNDouble;
import com.hgames.lib.Pair;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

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
public class SpellSolver<T> extends IAttackSolver.Skeleton<T, IAnimate> implements ISpellSolver<T> {

	/**
	 * The monster at {@link #target}, if any. When a monster casts a spell,
	 * this is always non-null.
	 */
	// FIXME CH Ideally this field should disappear
	protected final /* @Nullable */ IAnimate attacked;
	/**
	 * The cell chosen by the player or the coordinate of {@link #attacked} if
	 * it was given at construction time. Never null.
	 */
	protected final Coord target;

	/** The spell's beam, or null if unavailable (spell cast on itself) */
	protected final /* @Nullable */ Coord[] beam;

	/** The spell to cast */
	protected final Spell spell;

	private MonsterSpellTargetChooser targetChooser;

	protected boolean wasCast = false;

	public SpellSolver(Game<T> game, IAnimate attacker, Coord target, Spell spell,
			/* @Nullable */ Coord[] beam) {
		super(game, attacker.getLevel(), attacker);
		assert target != null;
		this.attacked = attacker.getLevel().extras.getWalkerAt(target);
		this.target = target;
		this.beam = beam;
		this.spell = spell;
	}

	public SpellSolver(Game<T> game, IAnimate attacker, IAnimate attacked, Spell spell,
			/* @Nullable */ Coord[] beam) {
		super(game, attacker.getLevel(), attacker);
		assert attacked != null;
		assert attacker.getLevel() == attacked.getLevel();
		this.attacked = attacked;
		if (attacked == null)
			Global.errLog(Tags.GAME, "This constructor of " + getClass().getSimpleName()
					+ " doesn't expect 'attacked' to be null");
		this.target = attacked == null ? null : attacked.toCoord();
		this.beam = beam;
		this.spell = spell;
	}

	/**
	 * {@inheritDoc}
	 * 
	 * The player can change level in this call!
	 */
	@Override
	public void solve() {
		if (!spell.isReady())
			return;

		wasCast = solve0();

		if (wasCast)
			spell.recordCast(attacker);

		dispose();
	}

	@Override
	public boolean wasCast() {
		return wasCast;
	}

	private void dispose() {
		if (targetChooser != null)
			global.pool.freeTargetChooser(targetChooser);
	}

	protected boolean solve0() {
		if (target == null) {
			Global.errLog(Tags.GAME,
					getClass().getSimpleName() + "::solve0 Seeing a null #target. Cannot do");
			return false;
		}

		final SpellKind sk = spell.getSpellKind();
		if (sk == null) {
			assert false;
			return false;
		}

		switch (sk) {
		case DRAGON_BREATH:
			return solveDragonBreath();
		case BLOOD_LUST:
			return solveBloodLust();
		case PROTECTION:
			return solveProtection();
		case RAISE_SKELETON:
			return solveRaiseSkeleton();
		case DRAGON_SLAYING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case UNDEAD_SLAYING:
		case FIREBOLT:
			return solveFireboltOrSlaying();
		case HEALTH:
			return solveHealth();
		case SLOWNESS:
			return solveSlowness();
		case TELEPORTATION:
			return attacker.isPlayer() ? solvePlayerCastedTeleportation() : solveMonsterCastedTeleportation();
		case FORCE:
			try {
				return solveForce();
			} catch (PlayerChangeLevelException e) {
				return true;
			}
		case LIGHTNING:
			return solveLightning();
		case PARALYSIS:
			return genericSolveOffensiveBeamRunicSpell(EffectKind.PARALYSIS);
		case POISON:
			return genericSolveOffensiveBeamRunicSpell(EffectKind.POISON);
		case QUIETUS:
			return solveQuietus();
		case VAMPIRISM:
			return solveVampirism();
		}
		throw Utils.newUnmatchedISE(sk);
	}

	/**
	 * @return Whether the spell was cast.
	 */
	protected boolean solveBloodLust() {
		final IAnimate chosen = genericSolveDefensiveSpell(new ImmutableIColor(255, 0, 0),
				EffectKind.BLOOD_LUST, attacker.getMonsterKind().getGroupKind(), true);
		if (chosen == null)
			return attacker.isPlayer();

		addInfo(global.messages.wavesHisHandAndAFooBloodLustGetsDecupled(attacker, chosen), null);
		return true;
	}

	/**
	 * @return Whether the breath was done.
	 */
	protected boolean solveDragonBreath() {
		final Coord attackerc = attacker.toCoord();

		final MKind mkind = attacker.getMonsterKind();

		{
			final int breathDistance = spell.getCastDistance(attacker);

			/* +1, to avoid counting caster's cell */
			if (breathDistance + 1 < Math.floor(attackerc.distance(target)))
				/* Too far */
				return false;
		}

		if (SpellKind.DRAGON_BREATH.needLOS()
				&& !level.grid.calculateLOS(true, attackerc.x, attackerc.y, target.x, target.y))
			/* No LOS */
			return false;

		/* If this is changed, so should code in SpellCastingSolver */
		final IAOE.BreathAOE aoe = new IAOE.BreathAOE(attackerc, target);
		final Set<CoordNDouble> area = aoe.effect();

		/* Do it */
		final IMapCell[][] map = level.grid.map;

		/*
		 * Let's check if another dragon is covered. If yes, the dragon doesn't
		 * breath. Otherwise he doesn't care.
		 */
		if (!attacker.isPlayer()) {
			for (CoordNDouble covered : area) {
				final IAnimate walker = level.extras.getWalkerAt(covered.c.x, covered.c.y);
				if (walker != null && walker.getMonsterKind().isDragon())
					/* Not hitting a fellow */
					return false;
			}
		}

		/* Do the effect */
		final /* @Nullable */ DragonColor dragonColor = mkind.toDragonColor();
		final int spellLevel = spell.getEffectiveLevel();
		for (CoordNDouble covered : area) {
			final IAnimate walker = level.extras.getWalkerAt(covered.c.x, covered.c.y);
			if (walker != null)
				handleDragonBreathAnimateHit(attacker, dragonColor, spellLevel, walker, false);
		}

		/* Do the animation */
		final IColor color = dragonColor == null ? spell.toOffensiveColor() : dragonColor.getColor();
		final Map<Integer, List<Coord>> distance2Cells = new HashMap<>(4);
		for (CoordNDouble cnd : area) {
			final Coord c = cnd.c;
			final double dist = c.distance(attackerc);
			final int d = (int) Math.floor(dist);
			List<Coord> list = distance2Cells.get(d);
			if (list == null) {
				list = new ArrayList<Coord>();
				distance2Cells.put(d, list);
			}
			list.add(c);
		}
		final IAnimation anim = new IAnimation.Breath(level, distance2Cells, color, true);
		if (coversBarrels(area)) {
			game.getInputService().ignoreInput();
			final Runnable destroyBarrels = new MustRunnable() {
				@Override
				public void run0() {
					final Scheduler scheduler = game.getScheduler();
					final Level<?> level = attacker.getLevel();
					boolean done = false;
					for (CoordNDouble covered : area) {
						final IMapCell sge = map[covered.c.x][covered.c.y];
						final BarrelKind bk = getBarrelKind(sge);
						if (bk != null) {
							explodeBarrelAt(level, covered.c, bk);
							done |= true;
						}
					}
					if (done) {
						/* Required before giving control back */
						scheduler.playBeforePlayerTurn();
						// Maybe not, if he got killed by the barrel:
						// assert scheduler.isPlayerTurnNext();
					}
					game.getInputService().considerInput();
				}
			};
			anim.setPost(destroyBarrels);
		}
		/* else avoid locking the game */
		addAnimation(anim);
		return true;
	}

	protected boolean solveFireboltOrSlaying() {
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target
				: getTargetChooser().chooseTargetForOffensiveSpell(spell.getRadius());
		if (targetCoord == null && !player)
			return false;
		final /* @Nullable */ IAnimate target = level.extras.getWalkerAt(targetCoord);
		final /* @Nullable */ RunicKind slayingKind = RunicKind.ofSpellKind(spell.getSpellKind());
		final boolean firebolt = slayingKind == null;
		final IColor offensiveColor = firebolt ? spell.toOffensiveColor() : slayingKind.getColor();
		final IAnimation.Slide a;
		{
			final Coord start = attacker.toCoord();
			final char sym = Constants.SHIELD;
			final boolean createLight = true;
			final float duration = -1f;
			if (target == null)
				a = new IAnimation.FixedDestSlide(level, start, sym, offensiveColor, targetCoord, createLight,
						duration);
			else {
				a = new IAnimation.Slide(level, start, sym, offensiveColor, createLight, duration) {
					@Override
					public Coord getEnd() {
						if (target.isDead())
							return targetCoord;
						else
							return target.toCoord();
					}
				};
			}
		}

		a.affector = new IMapCellAffector() {
			@Override
			public void affect(IMapCell mc) {
				switch (mc.getMapCellKind()) {
				case CHASM:
				case WALL:
					return;
				case FLOOR:
					final Floor floor = (Floor) mc;
					final FloorTerrain lop = floor.getLiquidOrPlant();
					if (lop != null) {
						switch (lop.kind) {
						case GRASS:
						case HIGH_GRASS:
							/* Remove it */
							floor.setStackTerrain(null);
							break;
						case BENCH:
						case CHASM_NEIGHBOR:
						case DEEP_WATER:
						case GRAVAS:
						case LAVA:
						case MUD:
						case SHALLOW_WATER:
						case TOMB:
							break;
						}
					}
					if (floor.hasBarrel())
						explodeBarrelAt(level, targetCoord, floor.getBarrelKind());
					return;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		};
		if (target != null) {
			a.setPost(new MustRunnable() {
				@Override
				protected void run0() {
					handleFireboltOrSlayingOrVanillaBreathAnimateHit(slayingKind == null, offensiveColor,
							target, true);
				}
			});
		}
		addAnimation(a);
		return true;
	}

	protected boolean solveHealth() {
		final IColor icolor = PotionKind.HEALTH.getIColor();
		final IAnimate target = genericSolveDefensiveSpell(icolor, null,
				attacker.getMonsterKind().getGroupKind(), true);
		if (target == null)
			return attacker.isPlayer();
		final int currentHealth = target.getHealth();
		final int fullHealth = target.getFullHealth();
		/*
		 * Holds because 'genericSolveDefensiveSpell' takes care of selecting a
		 * wounded target.
		 */
		assert currentHealth < fullHealth;
		target.setHealth(
				Math.min(currentHealth + SpellKind.getHealthAmount(spell.getEffectiveLevel()), fullHealth));
		assert target.getHealth() <= fullHealth;
		addInfo(global.messages.theFooLooksHealthier(target, false, true), icolor);
		game.getAnimationsPerformer()
				.enqueueStatusPanelAnimation(new HealthPotionAnimation(target, currentHealth, fullHealth));
		return true;
	}

	/**
	 * @return Whether the spell was cast
	 * @throws PlayerChangeLevelException
	 */
	protected boolean solveForce() throws PlayerChangeLevelException {
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target : getTargetChooser().chooseTargetForOffensiveSpell(-1);
		if (targetCoord == null)
			return false;
		final IAnimate walker = level.extras.getWalkerAt(targetCoord);
		if (walker == null && !player) {
			assert false;
			return false;
		}
		if (beam == null)
			return applyForceOn(walker);
		else {
			boolean effect = false;
			/*
			 * Start by the end, because that maximizes the chances to push
			 * things
			 */
			for (int i = beam.length - 1; 0 <= i; i--) {
				final Coord c = beam[i];
				effect |= applyForceOn(c);
				/*
				 * If the PlayerChangeLevelException happens, we don't need to
				 * push more things anyway.
				 */
			}
			if (!effect && player) {
				/*
				 * Nothing is done. Let's put an animation to show that spell
				 * was cast.
				 */
				addTintOrBeamAnimation(attacker.toCoord(), RunicKind.FORCE.getColor(), targetCoord);
				/* So that the spell is considered cast */
				effect |= true;
			}
			return effect;
		}
	}

	private boolean applyForceOn(Coord c) throws PlayerChangeLevelException {
		if (!level.grid.isInGrid(c))
			return false;
		final IMapCell mc = level.grid.getCellAt(c);
		switch (mc.getMapCellKind()) {
		case WALL:
			return false;
		case CHASM: {
			final IAnimate walker = ((IMapCell.Chasm) mc).getWalker();
			return applyForceOn(walker);
		}
		case FLOOR:
			final Floor floor = (Floor) mc;
			if (floor.hasWalker()) {
				applyForceOn(floor.getWalker());
				return true;
			}
			/* (FA-ORDER) we rely on Barrel being before Item */
			for (FloorAttribute fa : FloorAttribute.values()) {
				switch (fa) {
				case BARREL:
				case ITEM:
					final ForceSolver<T> fsolver = buildForceSolver(100, c);
					final boolean effect = fsolver.solveOnNonPlayer();
					fsolver.pourInto(this);
					return effect;
				case DOOR:
				case ON_FIRE:
				case TRAP:
					continue;
				}
				throw Utils.newUnmatchedISE(fa);
			}
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private boolean applyForceOn(/* @Nullable */ IAnimate walker) throws PlayerChangeLevelException {
		if (walker == null)
			return false;

		final boolean immune = walker.getRace().isImmuneTo(RunicKind.FORCE);
		if (immune) {
			if (attacker.isPlayer())
				addInfo(game.getGlobal().messages.theFooIsUnaffectedByTheBeamFiredBy(walker,
						BeamSpellKind.FORCE, attacker));
			return false;
		}

		final ForceSolver<T> fsolver = buildForceSolver(100, walker.toCoord());
		fsolver.fsolve();
		fsolver.pourInto(this);

		wakeUp(walker);

		return true;
	}

	@SuppressWarnings("unchecked")
	private ForceSolver<T> buildForceSolver(final int probability, final Coord affected) {
		return new ForceSolver<T>(game, (Level<T>) attacker.getLevel(), attacker, spell, affected) {
			@Override
			protected int getProbability(int forceLevel) {
				return probability;
			}
		};
	}

	/** @return Whether the spell was cast */
	protected boolean solveLightning() {
		boolean result = false;
		boolean doTarget = true;
		if (beam != null) {
			assert attacked == null || attacked.toCoord().equals(target);
			for (Coord c : beam) {
				result |= handleLightningBeamHit(c, level.getMapCellAt(c.x, c.y));
				if (doTarget && c.equals(target))
					doTarget = false;
			}
		}

		if (doTarget && target != null)
			result |= handleLightningBeamHit(target, level.getMapCellAt(target.x, target.y));

		/* Because a player can cast a useless spell */
		final boolean cast = attacker.isPlayer() ? true : result;
		if (cast && target != null) {
			final Coord start = attacker.toCoord();
			addTintOrBeamAnimation(start, RunicKind.LIGHTNING.getColor(), target);
		}

		return cast;
	}

	/**
	 * @param c
	 *            Where {@code mc} is.
	 * @param mc
	 */
	private boolean handleLightningBeamHit(Coord c, IMapCell mc) {
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case WALL:
			return false;
		case CHASM:
			final IMapCell.Chasm chasm = ((IMapCell.Chasm) mc);
			return handleLightningBeamHit(chasm.getWalker());
		case FLOOR:
			final IMapCell.Floor floor = ((IMapCell.Floor) mc);
			/* Do the walker */
			boolean effect = handleLightningBeamHit(floor.getWalker());
			final BarrelKind bk = floor.getBarrelKind();
			/* Do the barrel if any */
			if (bk != null && bk.isExplosive()) {
				explodeBarrelAt(level, c, bk);
				effect |= true;
			}
			return effect;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private boolean handleLightningBeamHit(/* @Nullable */ IAnimate animate) {
		if (animate == null)
			return false;
		if (animate.isDead())
			/* Nothing to do */
			return false;
		if (animate.getRace().isImmuneTo(RunicKind.LIGHTNING)) {
			if (attacker.isPlayer())
				addInfo(global.messages.theFooIsUnaffectedByTheBeamFiredBy(animate, BeamSpellKind.LIGHTNING,
						attacker));
			return false;
		}
		final IWeaponDamage dmg = LightningSolver.getLightningDamages(spell.getEffectiveLevel());
		doDamages(attacker, animate, dmg.deal(global.detailRNG), false);
		final boolean dies = animate.isDead();
		if (Boolean.TRUE.equals(level.visibleByPlayersFOV(animate.toCoord())))
			addInfo(global.messages.isHitByALightning(animate, dies));
		if (dies)
			addDoNotTellKill(animate);
		return true;
	}

	/** @return Whether the spell was cast. */
	protected boolean solveProtection() {
		final EffectKind tek = EffectKind.PROTECTION;
		final IColor ic = tek.toColor(spellLevelToColorLevel());
		final IAnimate chosen = genericSolveDefensiveSpell(ic, null, attacker.getMonsterKind().getGroupKind(),
				false);
		if (chosen == null)
			return attacker.isPlayer();
		if (MonsterSpellTargetChooser.protectionWouldBeUseless(chosen))
			addInfo(global.messages.wavesHisHandButProtectionFails(attacker, chosen));
		else {
			chosen.getAttributes()
					.addToProtectionEffect(SpellKind.getProtectionAmount(spell.getEffectiveLevel()));
			addInfo(global.messages.wavesHisHandAndAProtectiveHazeCoalesesAround(attacker, chosen), ic);
			addNineSparksAnimation(level, chosen.toCoord(), ic);
		}
		return true;
	}

	/**
	 * @return Whether the spell was cast.
	 */
	protected boolean solveRaiseSkeleton() {
		@SuppressWarnings("serial")
		class CorpseAndPopLocation extends Pair<Coord, Coord> {

			/**
			 * @param corpse
			 *            Where is the corpse being "consumed"
			 * @param pop
			 *            Where the skeleton should appear.
			 */
			CorpseAndPopLocation(Coord corpse, Coord pop) {
				super(corpse, pop);
			}
		}

		final Coord attacker_c = attacker.toCoord();
		/* From where the skeleton is taken */
		final Coord taken;
		/*
		 * Where the skeleton appears (either 'taken' or a cell adjacent to it)
		 */
		final Coord appears;

		if (attacker.isPlayer()) {
			if (target == null || !level.grid.isInGrid(target))
				return false;
			final IMapCell mc = level.grid.getCellAt(target);
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.getWalker() != null || floor.getBuried() == null)
					/* Cannot raise a skeleton here */
					return false;
				break;
			}
			taken = target;
			appears = target;
		} else {
			/* Let's choose for the monster */
			final IMapCell[][] map = level.grid.map;
			final int width = level.grid.getWidth();
			final int height = level.grid.getHeight();
			final DoublePriorityCell<CorpseAndPopLocation> cell = DoublePriorityCell
					.<CorpseAndPopLocation> createEmpty();
			final Coord target_c = attacked.toCoord();
			/*
			 * Choose square around the caster, because we need to honor the
			 * casting distance. Below we'll choose the corpse that is closer to
			 * the target, in the square around the caster.
			 */
			final Iterator<Coord> it = new SquidIterators.CenteredSquare(width, height, attacker_c,
					spell.getCastDistance(attacker));
			/* Search where to cast the spell */
			while (it.hasNext()) {
				final Coord c = it.next();
				assert level.grid.isInGrid(c);
				final IMapCell sge = map[c.x][c.y];
				switch (sge.getMapCellKind()) {
				case FLOOR:
					final IMapCell.Floor stack = (IMapCell.Floor) sge;
					final IAnimate below = stack.getBuried();
					if (below == null || !below.isDead())
						continue;
					if (stack.canPutAnimate(false, false, false, false)) {
						/* Can place the skeleton at 'c' directly */
						cell.union(new CorpseAndPopLocation(c, c), c.distance(target_c));
					} else {
						for (Direction d : Direction.values()) {
							final Coord adjacent_c = c.translate(d);
							if (level.grid.isInGrid(adjacent_c) && map[adjacent_c.x][adjacent_c.y]
									.canPutAnimate(false, false, false, false)) {
								/* Found an adjacent cell */
								/*
								 * We record the distance w.r.t adjacent_c,
								 * because that's where the skeleton will
								 * appear.
								 */
								cell.union(new CorpseAndPopLocation(c, adjacent_c),
										adjacent_c.distance(target_c));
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
			final CorpseAndPopLocation poll = cell.get();
			if (poll == null)
				return false;
			taken = poll.fst;
			appears = poll.snd;
		}

		if (taken == null || appears == null)
			return false;

		/* First make the skeleton appear */
		final MonstersFactory mf = new MonstersFactory();
		/* The invoked skeleton receives the caster's team */
		final Team t = attacker.isPlayer() ? Team.PLAYER_ALLIES : attacker.getTeam();
		final IAnimate skeleton = mf.create(t, MKind.SKELETON, new AI(AI.AIState.WANDERING));
		/* Add the skeleton */
		final boolean added = level.addAnimateElementAt(true, skeleton, appears, Direction.OUTWARDS, false);
		if (!added) {
			Global.infoLog(Tags.GAME, "Could not place monster when casting " + SpellKind.RAISE_SKELETON);
			return false;
		}
		/* Then remove the corpse */
		((IMapCell.Floor) level.grid.map[taken.x][taken.y]).remove(false, false, true);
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
				addAnimation(IAnimation.Sequence.createNineSparks(level, skeleton_c, hcc.toIColor(color),
						global.detailRNG, 3, false));
		}
		return true;
	}

	protected boolean solveMonsterCastedTeleportation() {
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
			final HPool pool = global.pool;

			final boolean waterborn = attacker.getMonsterKind().isWaterborn();
			final boolean flying = attacker.isFlying();

			final ArrayList<Coord> circle = pool.obtainALC();
			/* Cannot be replaced with a DoublePriorityCell */
			final PriorityQueue<CoordAndDistance> queue = pool.obtainPQCAD();
			try {
				DungeonUtility.circle(attackerc.x, attackerc.y,
						Math.min(attacker.getThrowCastDistance(), spell.getCastDistance(attacker)), circle);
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
					if (!mc.canPutAnimate(true, waterborn, flying, false))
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
					if (teleport(attacker, dest))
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

	private boolean solvePlayerCastedTeleportation() {
		if (target == null) {
			Global.errLog(Tags.GAME,
					"ISpellSolver.Impl::target should not be null when a player casts teleportation");
			return false;
		}
		/* Teleport the thing/animate at #target */
		final IAnimate teleported = level.extras.getWalkerAt(target);
		if (teleported == null) {
			/* Teleport an item, a barrel, or a wall */
			final IMapCell mc = level.grid.getCellAt(target);
			if (mc == null)
				return false;
			switch (mc.getMapCellKind()) {
			case CHASM:
				return false;
			case WALL: {
				final WallTeleporter wallTeleporter = new WallTeleporter(game, level, this);
				final boolean done = wallTeleporter.teleport(target) != null;
				if (done)
					addTeleportationAnimation(target);
				return done;
			}
			case FLOOR: {
				final IMapCell.Floor src = (IMapCell.Floor) mc;
				final BarrelKind bk = src.getBarrelKind();
				if (bk != null) {
					final BarrelTeleporter barrelTeleporter = new BarrelTeleporter(game, level, this);
					final boolean done = barrelTeleporter.teleport(target) != null;
					if (done)
						addTeleportationAnimation(target);
					return done;
				}
				final ItemOrTrap onFloor = src.getOnFloor();
				if (onFloor != null && onFloor.isItem()) {
					final ItemTeleporter itemTeleporter = new ItemTeleporter(game, level, this);
					final boolean done = itemTeleporter.teleport(target) != null;
					if (done)
						addTeleportationAnimation(target);
					return done;
				}
				return false;
			}
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		} else {
			final List<Coord> walkables = level.getWalkables(teleported.getMonsterKind().isWaterborn());
			for (Coord dest : global.detailRNG.getRandomStartIterable(walkables)) {
				if (teleport(teleported, dest))
					return true;
			}
			return false;
		}
	}

	private void addTeleportationAnimation(Coord c) {
		addAnimation(new IAnimation.Tint(level, -1, c, SpellKind.TELEPORTATION.getIColor(), false));
	}

	protected boolean solveSlowness() {
		final IColor c = SpellKind.SLOWNESS.getIColor();
		final IColor opaquec = ImmutableIColor.setAlpha(c, 255);
		final IAnimate affected = genericSolveOffensiveBeamSpell(c, EffectKind.SLOWNESS, true);
		if (affected == null)
			return false;
		final Level<?> level = affected.getLevel();
		final boolean visible = affected.isPlayer()
				|| (level != null && Boolean.TRUE.equals(level.visibleByPlayersFOV(affected.toCoord())));
		if (visible)
			addInfo(global.messages.theFooIsSlowedDownAsAPurpleHaze(affected), opaquec);
		return true;
	}

	/** @return Whether the spell was cast. */
	protected boolean solveQuietus() {
		final RunicKind rk = RunicKind.QUIETUS;
		final BeamSpellKind bsk = BeamSpellKind.QUIETUS;
		final IAnimate target = genericSolveOffensiveBeamSpell(rk.getColor(), null, true);
		final boolean player = attacker.isPlayer();
		if (target == null && !attacker.isPlayer())
			return false;
		if (target == attacker)
			return false;
		final boolean affected;
		if (target == null)
			affected = false;
		else {
			affected = !target.getRace().isImmuneTo(rk);
			addInfo(global.messages.theFooIsAffectedOrNotByTheBeamFiredBy(target, bsk, attacker, affected));
		}
		if (affected) {
			target.kill();
			addKill(target);
			addDoNotTellKill(target);
		}
		return affected || player;
	}

	/** @return Whether the spell was cast. */
	protected boolean solveVampirism() {
		final RunicKind rk = RunicKind.VAMPIRISM;
		final IColor color = rk.getColor();
		final IAnimate target = genericSolveOffensiveBeamSpell(color, null, false);
		if (target == null)
			return false;
		final boolean affected = !target.getRace().isImmuneTo(rk);
		if (affected) {
			final int maxSuckedOut = SpellKind.getDamages(SpellKind.VAMPIRISM, spell.getEffectiveLevel());
			int actuallySuckedOut = target.getHealth();
			if (maxSuckedOut < actuallySuckedOut)
				actuallySuckedOut = maxSuckedOut;
			assert actuallySuckedOut <= target.getHealth();
			/* false: Protection doesn't protect against vampirism */
			target.dealDamage(actuallySuckedOut, false);
			if (target.isDead())
				addKill(target);
			final int ah = attacker.getHealth();
			final int afh = attacker.getFullHealth();
			final Coord start = attacker.toCoord();
			final Coord end = target.toCoord();
			final IAnimation returnAnim;
			if (ah < afh) {
				final int gained = Math.min(afh - ah, actuallySuckedOut);
				returnAnim = buildTintOrBeamAnimation(end, color, start);
				final int newh = ah + gained;
				assert newh <= afh;
				attacker.setHealth(newh);
				game.getAnimationsPerformer()
						.enqueueStatusPanelAnimation(new VampirismAnimation(attacker, ah, newh));
			} else
				returnAnim = null;
			final IAnimation goAnim = buildTintOrBeamAnimation(start, color, end);
			addAnimation(returnAnim == null ? goAnim
					: IAnimation.Sequence.create(attacker.getLevel(), goAnim, returnAnim));
			wakeUp(target);
		}
		final BeamSpellKind bsk = BeamSpellKind.VAMPIRISM;
		addInfo(global.messages.theFooIsAffectedOrNotByTheBeamFiredBy(target, bsk, attacker, affected));
		return true;
	}

	/**
	 * We post the following: a teleport-disappear animation than runs and make
	 * the teleported disappears at its end. This animation will also post the
	 * reappearing part: an animation (at the destination) that make the
	 * teleported reappears when it terminates.
	 */
	private boolean teleport(final IAnimate teleported, final Coord dest) {
		final IColor white = Colors.WHITE;
		final IColor icolor = SpellKind.TELEPORTATION.getIColor();
		final boolean disappearanceVisible = game.extras.visibleFromAPlayer(level, teleported.toCoord());
		final boolean playerCasted = attacker.isPlayer();
		if (playerCasted && !teleported.isPlayer())
			game.getScheduler().stripMonster(teleported); // (Z).
		if (disappearanceVisible)
			game.getInputService().ignoreInput(); // (A)
		final Runnable disparition = new MustRunnable() {
			@Override
			protected void run0() {
				if (teleported.getLevel() != level || level.extras.getWalkerAt(dest) != null) {
					/* Something changed */
					Global.infoLog(Tags.GAME, "Cancelling teleportation of " + teleported);
					if (disappearanceVisible)
						game.getInputService().considerInput(); // Matches (A)
					return;
				}
				final IMessages messages = global.messages;
				if (disappearanceVisible)
					game.getMessageService()
							.write(messages.theFooTeleportsInABlueHaze(teleported, true, true), icolor);
				/*
				 * Recall that MonsterTurnEvent will take care of unscheduling
				 * me if teleportation is being casted by a monster. Else see
				 * (Z).
				 */
				level.remove(game, teleported, false, null, false);
				game.putMapsForPlayers(false);
				final boolean reappearitionVisibleFromPlayer = game.extras.visibleFromAPlayer(level, dest);
				if (reappearitionVisibleFromPlayer)
					game.getInputService().ignoreInput(); // (B)
				final MustRunnable reappearition = new MustRunnable() {
					@Override
					protected void run0() {
						try {
							run1();
						} finally {
							if (reappearitionVisibleFromPlayer)
								game.getInputService().considerInput(); // Matches
																		// (B)
						}
					}

					protected void run1() {
						if (teleported.getLevel() != level || level.extras.getWalkerAt(dest) != null)
							/* Something changed */
							return;
						final boolean added = level.addAnimateElementAt(true, teleported, dest,
								Direction.OUTWARDS, false);
						if (added) {
							if (game.extras.visibleFromAPlayer(level, dest))
								game.getMessageService().write(messages.theFooTeleportsInABlueHaze(teleported,
										false, disappearanceVisible), icolor);
							/* Reschedule */
							if (!teleported.isPlayer())
								game.getScheduler().schedule(new MonsterTurnEvent<T>(game, teleported));
							game.putMapsForPlayers(false);
						} else {
							if (teleported.isPlayer()) {
								/* Really place him */
								/* first 'false': maximize chances */
								final boolean added2 = level.addAnimateElementAtRandomLocation(false,
										teleported, global.detailRNG, false);
								if (!added2) {
									/* This is really bad */
									game.getMessageService().write(
											"You so badly miss your spell of teleportation that you die",
											icolor);
									teleported.kill();
								}
							} else
								Global.infoLog(Tags.GAME,
										"Cannot put " + teleported + " at its teleportation's destination ("
												+ dest.x + "," + dest.y
												+ "). It can happen but it should be rare.");
						}
					}
				};
				if (recovery) {
					reappearition.recovery |= true;
					reappearition.run();
				} else {
					if (reappearitionVisibleFromPlayer) {
						final IAnimation reappear = reappearitionVisibleFromPlayer
								? IAnimation.Sequence.createNineCircleGradient(level,
										IAnimation.Sequence.DEFAULT_NINE_CIRCLE_DURATION, dest, icolor, white,
										false)
								: new IAnimation.Nop(level, 0f);
						reappear.setPost(reappearition);
						game.getAnimationsPerformer().enqueueAnimation(reappear);
					} else {
						if (disappearanceVisible)
							game.getInputService().considerInput(); // Matches
																	// (A)
						reappearition.run();
					}
				}
			}
		};
		if (disappearanceVisible) {
			final IAnimation disappear = IAnimation.Sequence.createNineCircleGradient(level,
					IAnimation.Sequence.DEFAULT_NINE_CIRCLE_DURATION, teleported.toCoord(), white, icolor,
					false);
			disappear.setPost(disparition);
			game.getAnimationsPerformer().enqueueAnimation(disappear);
		} else
			/* Execute synchronously. Possible as input isn't locked. */
			disparition.run();
		return true;
	}

	/** @return Whether the spell was cast. */
	protected boolean genericSolveOffensiveBeamRunicSpell(EffectKind tek) {
		final SpellKind sk = spell.getSpellKind();
		final RunicKind rk = RunicKind.ofSpellKind(sk);
		final BeamSpellKind bsk = sk.toBeamSpellKind();
		final IAnimate target = genericSolveOffensiveBeamSpell(rk.getColor(), tek, true);
		if (target == null)
			/* Because a player can cast a spell on a useless cell */
			return attacker.isPlayer();
		final boolean affected = !target.getRace().isImmuneTo(rk);
		addInfo(global.messages.theFooIsAffectedOrNotByTheBeamFiredBy(target, bsk, attacker, affected));
		return true;
	}

	/**
	 * @param tek
	 *            The effect to put on the target, if non-{@code null}.
	 * @return The enemy on which the spell was cast, if any.
	 */
	protected/* @Nullable */IAnimate genericSolveDefensiveBeamSpell(BeamSpellKind bek, IColor ic,
			/* @Nullable */ EffectKind tek, /* @Nullable */ GroupKind gk) {
		final boolean player = attacker.isPlayer();
		final Coord tcoord = player ? target : getTargetChooser().chooseTargetForDefensiveSpell(tek, gk);
		final IAnimate walker = attacker.getLevel().extras.getWalkerAt(tcoord);
		if (walker == null && !player)
			/* Monster do not useless casts */
			return null;
		/* Record an animation */
		final Coord acoord = attacker.toCoord();
		addTintOrBeamAnimation(acoord, ic, tcoord);
		if (walker != null && tek != null)
			walker.getAttributes().addTemporaryEffect(tek, spell.getDuration());
		return walker;
	}

	/**
	 * @param tek
	 *            The effect to put on the target, if non-{@code null}.
	 * @return The enemy on which the spell was cast, if any. Note that, the
	 *         spell is being cast by a player, the spell is cast even if the
	 *         enemy is null.
	 */
	protected/* @Nullable */IAnimate genericSolveOffensiveBeamSpell(IColor color,
			/* @Nullable */ EffectKind tek, boolean addAnimation) {
		final boolean player = attacker.isPlayer();
		final Coord tcoord = player ? target : getTargetChooser().chooseTargetForOffensiveSpell(-1);
		if (tcoord == null && !attacker.isPlayer())
			return null;
		assert tcoord != null;
		/* Record an animation */
		final Coord acoord = attacker.toCoord();
		addTintOrBeamAnimation(acoord, color, tcoord);
		final IAnimate walker = attacker.getLevel().extras.getWalkerAt(tcoord);
		if (walker != null && tek != null && !immuneTo(walker, tek))
			walker.getAttributes().addTemporaryEffect(tek, spell.getDuration());
		return walker;
	}

	private boolean immuneTo(IAnimate animate, EffectKind tek) {
		final RunicKind rk = tek.toRunicKind();
		if (rk == null)
			return false;
		return animate.getRace().isImmuneTo(rk);
	}

	/**
	 * @param tek
	 *            The effect to put on the target, if non-{@code null}.
	 * @return The friend on which the spell was cast, if any.
	 */
	protected/* @Nullable */IAnimate genericSolveDefensiveSpell(IColor color, /* @Nullable */ EffectKind tek,
			/* @Nullable */ GroupKind gk, boolean addAnim) {
		assert spell.getSpellKind().toBeamSpellKind() == null;
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target : getTargetChooser().chooseTargetForDefensiveSpell(tek, gk);
		if (targetCoord == null && !attacker.isPlayer())
			return null;
		final Level<?> level = attacker.getLevel();
		if (addAnim)
			/* Record an animation */
			addNineSparksAnimation(level, targetCoord, color);
		final IAnimate walker = level.extras.getWalkerAt(targetCoord);
		if (walker != null && tek != null) {
			final Attributes attrs = walker.getAttributes();
			switch (tek.getCategory()) {
			case LASTING:
				Global.errLog(Tags.COMBAT,
						"Cannot add a lasting effect (" + tek + ") via genericSolveDefensiveSpell");
				break;
			case TEMPORARY:
				attrs.addTemporaryEffect(tek, spell.getDuration());
				break;
			}
		}
		return walker;
	}

	/**
	 * @param color
	 *            Nullable when cast not by a dragon
	 */
	/*
	 * No need for a method handling the hit of a Coord, it is done in
	 * solveDragonBreath
	 */
	private void handleDragonBreathAnimateHit(IAnimate caster, /* @Nullable */ DragonColor color, int level,
			/* @Nullable */ IAnimate hit, boolean async) {
		if (hit == null || hit == attacker)
			return;
		if (color == null) {
			handleFireboltOrSlayingOrVanillaBreathAnimateHit(null, Colors.WHITE, hit, async);
		} else {
			switch (color) {
			case GREEN:
				final boolean affected = ContactAttackSolver.handlePoison(level, global.detailRNG, attacked,
						/* hit proba */ 100);
				if (affected)
					addInfo(global.messages.hitByDragonBreath(attacked, caster, color));
				return;
			case BLUE:
				final IAttackSolver lsolver = new LightningSolver<T>(game, attacked.getLevel(), attacker,
						level, attacked, LightningTrigger.DRAGON_BREATH);
				lsolver.solve();
				lsolver.pourInto(this);
				return;
			case BLACK:
			case GOLD:
			case RED:
				handleFireboltOrSlayingOrVanillaBreathAnimateHit(null,
						color == null ? Colors.WHITE : color.getColor(), hit, async);
				return;
			}
			throw Utils.newUnmatchedISE(color);
		}
	}

	private void handleFireboltOrSlayingOrVanillaBreathAnimateHit(Boolean fireboltOrSlayingOrBreath,
			IColor textColor, /* @Nullable */ IAnimate hit, boolean async) {
		if (hit == null)
			/* Nothing to do */
			return;
		if (hit.isDead())
			/* Got killed asynchronously!? */
			return;
		final Level<?> l = hit.getLevel();
		final IAttackSolver.Skeleton<T, IAnimate> affected = async
				? new NopAttackSolver<T, IAnimate>(game, level, attacker) : this;
		if (hit.isPlayer() || (l != null && Boolean.TRUE.equals(l.visibleByPlayersFOV(hit.toCoord())))) {
			affected.addInfo(global.messages.theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(hit,
					fireboltOrSlayingOrBreath), textColor);
		}
		final int effectiveLevel = spell.getEffectiveLevel();
		final int damages = SpellKind.getDamages(
				fireboltOrSlayingOrBreath == null ? SpellKind.DRAGON_BREATH
						: (fireboltOrSlayingOrBreath ? SpellKind.FIREBOLT : SpellKind.DRAGON_SLAYING),
				effectiveLevel);
		affected.doDamages(attacker, hit, damages, false);
		if (async) {
			affected.pourInto(this);
			game.resolve(affected, true);
		} else
			assert affected == this;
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

	private void addNineSparksAnimation(Level<?> level, Coord coord, IColor color) {
		if (level != null)
			addAnimation(
					IAnimation.Sequence.createNineSparks(level, coord, color, global.detailRNG, 3, false));
	}

	private void addTintOrBeamAnimation(Coord start, IColor color, Coord end) {
		addAnimation(buildTintOrBeamAnimation(start, color, end));
	}

	private IAnimation buildTintOrBeamAnimation(Coord start, IColor color, Coord end) {
		final IAnimation animation;
		if (start.equals(end))
			animation = new IAnimation.Tint(level, -1, end, color, false);
		else {
			/* To avoid including the caster in the beam */
			final Coord shiftedStart = start.translate(Direction.toGoTo(start, end));
			animation = new IAnimation.Beam(level, -1, shiftedStart, end, true, color, true);
		}
		return animation;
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

	private int spellLevelToColorLevel() {
		final int level = spell.getDisplayedLevel();
		if (level <= 3)
			return 1;
		else if (level <= 6)
			return 2;
		else
			return 3;
	}

	private MonsterSpellTargetChooser getTargetChooser() {
		if (targetChooser == null) {
			targetChooser = global.pool.obtainTargetChooser();
			targetChooser.attacker = attacker;
			targetChooser.game = game;
			targetChooser.spell = spell;
			targetChooser.target = attacked;
		}
		return targetChooser;
	}
}