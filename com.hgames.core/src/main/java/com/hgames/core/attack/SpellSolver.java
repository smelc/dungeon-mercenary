package com.hgames.core.attack;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.MustRunnable;
import com.hgames.core.Utils;
import com.hgames.core.Utils.CoordAndDistance;
import com.hgames.core.animations.AOEs;
import com.hgames.core.animations.ApparitionAnimation;
import com.hgames.core.animations.CoordNDouble;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.animations.statuspanel.HealthPotionAnimation;
import com.hgames.core.animations.statuspanel.VampirismAnimation;
import com.hgames.core.attack.affector.DragonBreathCellAffector;
import com.hgames.core.attack.affector.FireboltOrSlayingCellAffector;
import com.hgames.core.attack.force.ForceSolver;
import com.hgames.core.attack.invocation.InvocationKind;
import com.hgames.core.attack.teleportation.BarrelTeleporter;
import com.hgames.core.attack.teleportation.DoorTeleporter;
import com.hgames.core.attack.teleportation.ItemTeleporter;
import com.hgames.core.attack.teleportation.ThingTeleporter;
import com.hgames.core.attack.teleportation.WallTeleporter;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectColorClient;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGamePool;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.BeamSpellKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellColorClient;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.pool.HPool;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.core.sound.Sounds;
import com.hgames.core.team.Team;
import com.hgames.lib.Arrays;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.collection.Union;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.collection.set.Sets;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.ILevelService;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.line.Lines;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
public class SpellSolver<I extends ILevelIdentifier, T> extends IAttackSolver.Skeleton<I, T, IAnimate>
		implements ISpellSolver<I, T> {

	/**
	 * The monster at {@link #target}, if any. When a monster casts a spell, this is
	 * always non-null. This can be {@link #getAttacker()} (self healing).
	 */
	// FIXME CH Ideally this field should disappear
	protected final /* @Nullable */ IAnimate attacked;
	/**
	 * The cell chosen by the player or the coordinate of {@link #attacked} if it
	 * was given at construction time. Never null. This can be
	 * {@link #getAttacker()} (self healing).
	 */
	protected final Coord target;

	/** The spell's beam, or null if unavailable (spell cast on itself) */
	protected final /* @Nullable */ Coord[] beam;

	/** The spell to cast */
	protected final Spell spell;

	private MonsterSpellTargetChooser targetChooser;

	protected boolean wasCast = false;

	/** The order in which attributes are teleported */
	private static final FloorAttribute[] FloorAttributeTeleportOrder;

	// But I shouldn't be serialized nevertheless
	private static final long serialVersionUID = -4253567678037546576L;

	static {
		FloorAttribute[] array = { FloorAttribute.BARREL, FloorAttribute.DECAL, FloorAttribute.DOOR, FloorAttribute.ITEM,
				FloorAttribute.ON_FIRE, FloorAttribute.PASSIVE_TRAP, FloorAttribute.TRAP };
		FloorAttributeTeleportOrder = array;
		assert FloorAttributeTeleportOrder.length == FloorAttribute.values().length;
	}

	public SpellSolver(Game<I, T> game, IAnimate caster, Coord target, Spell spell, /* @Nullable */ Coord[] beam) {
		super(game, caster);
		assert target != null;
		this.attacked = caster.getLevel().extras.getWalkerAt(target);
		this.target = target;
		this.beam = beam;
		this.spell = spell;
	}

	public SpellSolver(Game<I, T> game, IAnimate caster, IAnimate attacked, Spell spell, /* @Nullable */ Coord[] beam) {
		super(game, caster);
		assert attacked != null;
		assert caster.getLevel() == attacked.getLevel();
		this.attacked = attacked;
		if (attacked == null)
			Global.errLog(Tags.GAME,
					"This constructor of " + getClass().getSimpleName() + " doesn't expect 'attacked' to be null");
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

	@Override
	public Spell getSpell() {
		return spell;
	}

	private void dispose() {
		if (targetChooser != null)
			game.getGlobal().pool.freeTargetChooser(targetChooser);
	}

	protected boolean solve0() {
		if (target == null) {
			Global.errLog(Tags.GAME, getClass().getSimpleName() + "::solve0 Seeing a null #target. Cannot do");
			return false;
		}

		final SpellKind sk = spell.getSpellKind();
		if (sk == null) {
			assert false;
			return false;
		}

		switch (sk) {
		case BLOOD_LUST:
			return solveBloodLust();
		case CRUMBLE_WALL:
			return solveCrumbleWall();
		case DRAGON_BREATH:
			return solveDragonBreath();
		case FINGER_OF_DEATH:
			return solveFingerOfDeath();
		case INVOCATION:
			return solveInvocation();
		case LAY_EGG:
			return solveLayEgg();
		case MAGIC_DRAIN:
			return solveMagicDrain();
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
			return solveForce();
		case LIGHTNING:
			return solveLightning();
		case PARALYSIS:
			return genericSolveOffensiveBeamRunicSpell(EffectKind.PARALYSIS, RunicKind.PARALYSIS);
		case POISON:
			return solvePoison();
		case QUIETUS:
			return solveQuietus();
		case VAMPIRISM:
			return solveVampirism();
		}
		throw Utils.newUnmatchedISE(sk);
	}

	/** @return Whether the spell was cast. */
	protected boolean solveBloodLust() {
		final IAnimate chosen = genericSolveDefensiveSpell(com.hgames.lib.color.Colors.RED,
				game.isBackendAsciiOrPixels() ? null : StandaloneTileMachine.create(game.getTitle(), Tile.SKILL_BLOOD_LUST),
				EffectKind.BLOOD_LUST, true);
		if (chosen == null)
			return attacker.isPlayer();

		final IAnimate filteredAttacker = filterByPlayersVisibility(attacker);
		final IAnimate filteredChosen = filterByPlayersVisibility(chosen);
		if (filteredAttacker != null || filteredChosen != null) {
			final IMessages msgs = game.getMessages();
			if (game.isBackendAsciiOrPixels()) {
				if (msgs.isBrief()) {
					/* Because we need to highlight two locations */

					addInfo(/* @Nullable */ msgs.theFooCastsSomething(filteredAttacker));
					if (filteredChosen != null)
						addInfo(msgs.theFooIsBloodLusted(filteredChosen));
				} else
					addInfo(msgs.wavesHisHandsAndAFooBloodLustGetsDecupled(filteredAttacker, filteredChosen), null);
			} else
				/* Target gets highlighted with a Tile, only write text for caster */
				addInfo(/* @Nullable */ msgs.theFooCastsSomething(filteredAttacker));
		}
		return true;
	}

	/** @return Whether the spell was cast. */
	protected boolean solveCrumbleWall() {
		final IAnimate created;
		if (attacker.getMonsterKind() == MKind.MASTER_OF_RATS)
			created = game.getTitle().getHatchery().create(attacker.getTeam(), MKind.RAT, AIState.WANDERING);
		else {
			Global.errLog(Tags.GAME, "Unexpected caster of " + spell.getSpellKind() + ": " + attacker.getMonsterKind()
					+ ". Not doing it.");
			return false;
		}
		// chooseTargetForCrumbleWall needs the level to be set:
		created.setLevel(attacker.getLevel());

		final MonsterSpellTargetChooser tChooser = getTargetChooser();
		final Coord coord = tChooser.chooseTargetForCrumbleWall(created);
		if (coord == null)
			return false;
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		final boolean destroyed = level.destroy(game.getDetailRNG(), DestroyKind.WALL, coord.x, coord.y,
				FloorTerrain.GRAVAS);
		if (!destroyed) {
			assert false;
			return false;
		}
		final IMapCell mc = level.getMapCellAt(coord);
		if (mc == null) {
			assert false;
			/* Because the spell had an effect already */
			return true;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			/* Because the spell had an effect already */
			assert false;
			return true;
		case FLOOR:
			final boolean added = level.getAddService().addAnimateElementAt(game, false, created, coord, null,
					false) != null;
			if (added) {
				addToCasterGroup(created);
				game.getScheduler().schedule(new MonsterTurnEvent<I, T>(game, created));
				if (level.getFovService().visibleByPlayersFOV(coord)) {
					final IMessages msgs = game.getMessages();
					addInfo(msgs.theWallCrumblesToDustAndAFooAppears(created));
					game.getAnimationsPerformer()
							.enqueueAnimation(IAnimation.Tint.create(level, target, Colors.WHITE, false));
				}
			} else {
				assert false;
				Global.errLog(Tags.GAME, "Cannot place " + created + " when solving " + spell.getSpellKind());
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/** @return Whether the breath was done. */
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

		final Level<?, ?> level = attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}

		if (SpellKind.DRAGON_BREATH.needLOS()
				&& !level.grid.calculateLOS(true, attackerc.x, attackerc.y, target.x, target.y))
			/* No LOS */
			return false;

		/* If this is changed, so should code in SpellCastingSolver */
		final Set<CoordNDouble> area = AOEs.breath(attackerc, target);

		/*
		 * Dragon enemy: Do not breath at ally dragons. Dragon ally: Do not breath at an
		 * ally.
		 */
		if (attacker.getMonsterKind().isDragon()) {
			final Team dteam = attacker.getTeam();
			final boolean playerAlly = dteam.allies(Team.PLAYER, false);
			for (CoordNDouble covered : area) {
				final IAnimate walker = level.extras.getWalkerAt(covered.c.x, covered.c.y);
				if (walker == null)
					continue;
				final Team wteam = walker.getTeam();
				final boolean walkingAlly = dteam.allies(wteam, true);
				if (!walkingAlly)
					/* There's an extra enemy in the breath, sweet */
					continue;
				if (playerAlly || walker.getMonsterKind().toDragonColor() != null)
					/*
					 * An ally is in the breath, and either I'm a player ally; or it's a fellow
					 * dragon.
					 */
					return false;
			}
		}

		final /* @Nullable */ DragonColor dragonColor = mkind.toDragonColor();
		/*
		 * The affector deals with all cells. It'll delegate to the solver for IAnimate
		 * hits.
		 */
		final DragonBreathCellAffector<I, T> affector = new DragonBreathCellAffector<I, T>(this, dragonColor);

		/*
		 * We try to do the effect synchronously, so that battling dragons is smoother.
		 */
		boolean asap = true;

		/* Do the animation */
		final IColor color = dragonColor == null ? spell.toOffensiveColor() : dragonColor.getColor();
		final Map<Integer, List<Coord>> distance2Cells = new HashMap<>(4);
		boolean atLeastACellVisible = false;
		for (CoordNDouble cnd : area) {
			final Coord c = cnd.c;
			final double dist = c.distance(attackerc);
			final Integer d = Integer.valueOf((int) Math.floor(dist));
			List<Coord> list = distance2Cells.get(d);
			if (list == null) {
				list = new ArrayList<Coord>();
				distance2Cells.put(d, list);
			}
			list.add(c);
			atLeastACellVisible |= visibleByPlayersFOV(level, c);
			final IMapCell mc = level.getMapCellAt(c);
			assert mc != null;
			if (mc != null) {
				affector.affect(c, mc, true);
				asap &= !affector.requiresRealtime();
			}
		}

		Tile tile = null;
		if (dragonColor == null)
			tile = Tile.FIRE_1;
		else {
			switch (dragonColor) {
			case BLACK:
				tile = Tile.FIRE_BLACK_1;
				break;
			case BLUE:
				tile = Tile.FIRE_BLUE_1;
				break;
			case GREEN:
				tile = Tile.FIRE_GREEN_1;
				break;
			case GOLD:
				tile = Tile.FIRE_GOLD_1;
				break;
			case RED:
				tile = Tile.FIRE_1;
				break;
			}
		}

		final ILevelFovService fovService = level.getFovService();
		final IAnimation.Breath anim = new IAnimation.Breath(level, distance2Cells, color, tile, false);
		for (CoordNDouble cnd : area) {
			if (!fovService.visibleByPlayersFOV(cnd.c)) {
				if (anim.notVisibleByPlayers == null)
					anim.notVisibleByPlayers = Sets.newHashSet();
				anim.notVisibleByPlayers.add(cnd.c);
			}
		}

		if (asap || !atLeastACellVisible) {
			if (Global.DEBUG)
				Global.infoLog(Tags.GAME, "Solving dragon breath spell that is completely out of view");
			/* Avoid locking the game: do effect asap */
			for (CoordNDouble cnd : area) {
				final Coord c = cnd.c;
				final IMapCell mc = level.getMapCellAt(c);
				/* Handle 'mc' being null */
				affector.affect(c, mc, false);
			}
		} else {
			/* Defer affector and lock game */
			anim.affector = affector;
			anim.setLockInputAndIgnoreScheduling();
		}
		addAnimation(anim);
		return true;
	}

	/** @return Whether the spell was cast */
	protected boolean solveFingerOfDeath() {
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target : getTargetChooser().chooseTargetForOffensiveAdjacentSpell();
		if (targetCoord == null && !player)
			return false;
		final Level<?, ?> level = attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		final IAnimate mustDie = level.extras.getWalkerAt(targetCoord);
		if (mustDie == null || mustDie.isDead()) {
			assert false;
			return false;
		}
		if (visibleByPlayersFOV(mustDie)) {
			final IMessages msgs = game.getMessages();
			game.getMessageService().write(msgs.fingerOfDeath(filterByPlayersVisibility(attacker), mustDie));
			final IAnimation tint = IAnimation.Tint.create(level, targetCoord, Colors.BLACK, true);
			game.getAnimationsPerformer().enqueueAnimation(tint);
		}
		mustDie.kill();
		addKill(mustDie);
		return true;
	}

	/** @return Whether the spell was cast */
	protected boolean solveInvocation() {
		final boolean player = attacker.isPlayer();
		Coord targetCoord = player ? target : getTargetChooser().chooseTargetForOffensiveSpell(-1);
		if (targetCoord == null && !player)
			/* Monsters do not do useless casts */
			return false;
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		/*
		 * If the caster is a monster, choose a cell in between him and the enemy; where
		 * the invocation can take place.
		 */
		final IRNG stable = game.getStableRNG();
		final ILevelAddService<I, T> addService = level.getAddService();
		final InvocationKind invocation;
		switch (attacker.getMonsterKind()) {
		case LICH:
			switch (stable.nextInt(3)) {
			case 0: invocation = InvocationKind.GHOUL_3; break;
			case 1: invocation = InvocationKind.SKELETON_9; break;
			case 2: invocation = InvocationKind.YOUNG_VAMPIRE_1; break;
			default: assert false; return false;
			}
			break;
		case HUMAN_DRUID:
			invocation = InvocationKind.TREELING_3;
			break;
			//$CASES-OMITTED$
		default:
			Global.errLog(Tags.GAME, "Unexpected caster of " + spell.getSpellKind() + ": " + attacker.getMonsterKind());
			return false;
		}
		/* The number of monsters to invoke */
		final int nbm = invocation.size();
		final Coord casterCoord = attacker.toCoord();
		final Coord[] line = Bresenham.line2D_(casterCoord, targetCoord);
		final HPool pool = game.getPool();
		final Direction[] dirs = Directions.OUTWARDS;
		final MKind mkind = invocation.toMKind();
		final MoverKind movek = mkind.moverKind;
		Coord chosen = null;
		final DoublePriorityCell<Coord> pcell = pool.obtainDPCC();
		assert pcell.get() == null;
		try {
			stable.shuffleInPlace(dirs);
			for (Coord coord : line) {
				final int addable = addService.addGroupAt(game, coord, false, dirs, false, null, movek, nbm, null,
						true);
				assert addable <= nbm;
				if (0 < addable) {
					/* Worth considering */
					final int prio = nbm - addable;
					assert 0 <= prio;
					pcell.union(coord, prio);
				}
			}
			chosen = pcell.get();
		} finally {
			pool.freeDPCC(pcell);
		}
		if (chosen == null)
			return false;
		final ArrayList<Coord> coords = pool.obtainALC();
		final ArrayList<IAnimate> animates = pool.obtainALA();
		try {
			/* Record positions to use in 'coords' */
			final int addable = addService.addGroupAt(game, chosen, false, dirs, false, null, movek, nbm, coords, true);
			if (0 == addable) {
				assert false;
				return false;
			}
			/* Nothing can stop us now */
			/* Now create the animates, record the position in them */
			final HMonstersFactory hatchery = game.getTitle().getHatchery();
			/* The invoked monster receives the caster's team */
			final Team team = attacker.isPlayer() ? Team.PLAYER_ALLIES : attacker.getTeam();
			IColor color = null;
			for (int i = 0; i < addable; i++) {
				final IAnimate invoked = hatchery.create(team, mkind, AIState.WANDERING);
				invoked.setCoord(coords.get(i));
				if (color == null) {
					final HColorCenter<T> hcc = game.getColorCenter();
					color = hcc.toIColor(hcc.getFGColor(invoked));
				}
				animates.add(invoked);
				/* Add invoked monster to the caster's group */
				addToCasterGroup(invoked);
			}
			if (color == null) {
				assert false;
				color = SpellKind.INVOCATION.getIColor(SpellColorClient.BEAM_OR_TINT);
			}
			if (visibleByPlayersFOV(attacker))
				addInfo(game.getMessages().wavesHisHandsToCastSomething(attacker));
			final IAnimation animation = ApparitionAnimation.createAll(game, level, animates, color, null);
			game.getAnimationsPerformer().enqueueAnimation(animation);
			return true;
		} finally {
			pool.freeALC(coords);
			pool.freeALA(animates);
		}
	}

	/** @return Whether the spell was cast */
	protected boolean solveLayEgg() {
		final boolean player = attacker.isPlayer();
		if (player) {
			assert false;
			return false;
		}
		final Level<?, ?> level = attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		Coord targetCoord = target;
		final Coord casterCoord = attacker.toCoord();
		if (targetCoord == null || !SpellPreview.mayAffect(spell, attacker, level.getMapCellAt(targetCoord))) {
			final IRNG stable = game.getStableRNG();
			stable.shuffleInPlace(Directions.OUTWARDS);
			for (Direction dir : Directions.OUTWARDS) {
				final Coord neighbor = casterCoord.translate(dir);
				final IMapCell mc = level.getMapCellAt(neighbor);
				if (SpellPreview.mayAffect(spell, attacker, mc)) {
					/* A free cell next to the caster */
					targetCoord = neighbor;
					break;
				}
			}
		}
		if (targetCoord == null)
			/* No free cell around the caster */
			return false;
		final IMapCell mc = level.getMapCellAt(targetCoord);
		if (!SpellPreview.mayAffect(spell, attacker, mc)) {
			assert false;
			return false;
		}
		final Attributes attrs = attacker.getAttributes();
		final EffectKind ekind = EffectKind.LAYING_EGG;
		if (attrs.hasEffect(ekind))
			return false;

		// Check that neariest enemy is farther away than hatching time
		final int hatchTime = ekind.getDuration();
		final Union<Coord> enemies = level.getEnemiesOf(attacker.getTeam());
		final Iterator<Coord> it = enemies.iterator();
		int i = 0;
		while (it.hasNext() && i < 32) {
			i++;
			final Coord enemyc = it.next();
			if (enemyc.distance(casterCoord) <= hatchTime)
				/* Enemy is too close */
				return false;
		}

		// All good, do it
		attrs.addTemporaryEffect(ekind, /* use default */ -1);
		return true;
	}

	/** @return Whether the spell was cast */
	protected boolean solveMagicDrain() {
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target
				: getTargetChooser().chooseTargetForOffensiveSpell(SpellKind.MAGIC_DRAIN.getRadius());
		if (targetCoord == null && !player)
			/* Monsters don't do useless casting */
			return false;
		final Level<?, ?> attackerLevel = attacker.getLevel();
		if (attackerLevel == null) {
			assert false;
			return false;
		}
		final /* @Nullable */ IAnimate spellTarget = attackerLevel.extras.getWalkerAt(targetCoord);
		if (spellTarget == null && !player) {
			assert false : "Monsters shouldn't pick useless cells when casting a spell";
			return false;
		}
		int drained = 0;
		if (spellTarget != null) {
			final int spellLevel = spell.getEffectiveLevel();
			if (spellTarget.isPlayer()) {
				final List<Spell> spells = spellTarget.getInventory().getSpells();
				if (spells != null) {
					final int sz = spells.size();
					for (int i = 0; i < sz && drained < spellLevel; i++) {
						if (drain(spells.get(i)))
							drained++;
					}
				}
			} else {
				final Attributes attrs = spellTarget.getAttributes();
				if (attrs != null && attrs.hasSpellBook()) {
					final SpellBook spellBook = attrs.getSpellBook();
					final Iterator<Spell> it = spellBook.getSpells().iterator();
					while (it.hasNext() && drained < spellLevel) {
						if (drain(it.next()))
							drained++;
					}
				}
			}
		}
		final boolean result = player ? true : 0 < drained;
		if (!result)
			return false;
		final boolean targetVisible = attackerLevel.getFovService().visibleByPlayersFOV(targetCoord);
		if (targetVisible) {
			final IAnimation animation = IAnimation.Sequence.createNineCircleGradient(attackerLevel, targetCoord,
					spell.getSpellKind().getIColor(SpellColorClient.BEAM_OR_TINT), Colors.WHITE, false);
			if (spellTarget != null)
				animation.setLockInputAndIgnoreScheduling();
			addAnimation(animation);
		}
		final boolean attackerVisible = isAttackerVisible();
		if (attackerVisible || (targetVisible && spellTarget != null && 0 < drained)) {
			/*
			 * We don't want !attackerVisible && 0 == drained, coz it means visible, but
			 * nothing happens
			 */
			final IMessages msgs = game.getMessages();
			if (msgs.isBrief()) {
				/* Because we need to highlight two locations */
				if (attackerVisible)
					addInfo(msgs.theFooCastsSomething(attacker));
				if (targetVisible)
					addInfo(msgs.theFooSpellsAreDrained(spellTarget));
			} else {
				addInfo(msgs.wavesHisHandsAndCastsMagicDrainOn(attackerVisible ? attacker : null,
						targetVisible ? spellTarget : null, drained));
			}
		}
		return true;
	}

	/**  @return Whether there was some effect */
	private boolean drain(/* @Nullable */ Spell sp) {
		if (sp == null || sp.isBlank() || sp.getActualCooldown() == sp.getFormalCooldown()
				|| /* draining yourself */ sp == spell)
			return false;
		else {
			sp.drain();
			return true;
		}
	}

	protected boolean solveFireboltOrSlaying() {
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target : getTargetChooser().chooseTargetForOffensiveSpell(spell.getRadius());
		if (targetCoord == null && !player)
			/* Monsters don't do useless casting */
			return false;
		final Level<?, ?> attackerLevel = attacker.getLevel();
		if (attackerLevel == null)
			return false;

		final /* @Nullable */ IAnimate spellTarget = attackerLevel.extras.getWalkerAt(targetCoord);
		final SpellKind spellKind = spell.getSpellKind();
		final /* @Nullable */ RunicKind slayingKind = RunicKind.ofSpellKind(spellKind);
		final boolean firebolt = slayingKind == null;
		final IColor offensiveColor = firebolt ? spell.toOffensiveColor() : slayingKind.getColor();
		final IAnimation.Slide animation;
		final Coord attackerCoord = attacker.toCoord();
		final Coord[] line = Bresenham.line2D_(attackerCoord, targetCoord);
		final IMapCellAffector affector;
		{
			final char sym = Constants.SHIELD;
			final boolean createLight = true;
			final StandaloneTileMachine tiles = game.isBackendAsciiOrPixels() ? null
					: StandaloneTileMachine.create(game.getTitle(), Tile.FIREBALL_1);
			animation = new IAnimation.Slide(attackerLevel, attackerCoord, tiles, sym, offensiveColor, targetCoord,
					createLight);
			@SuppressWarnings("unchecked")
			final Level<I, T> ilevel = (Level<I, T>) attackerLevel;
			affector = new FireboltOrSlayingCellAffector<I, T, IAnimate>(game, this, attacker, ilevel,
					offensiveColor, line.length == 1 ? /* self hit */ null : line[0]);
			animation.affector = affector;
		}

		/*
		 * Try to avoid doing an animation if entirely invisible (for smoothness when
		 * distant combat is happening).
		 */
		boolean requiresLocking = true;
		boolean atLeastACellVisible = false;
		assert Arrays.contains(line, attackerCoord, false) && Arrays.contains(line, targetCoord, false);
		for (Coord coord : line) {
			atLeastACellVisible |= visibleByPlayersFOV(attackerLevel, coord);
			final IMapCell mc = attackerLevel.getMapCellAt(coord);
			if (mc == null)
				assert false;
			else {
				affector.affect(coord, mc, true);
				if (affector.requiresRealtime())
					requiresLocking &= false;
			}
		}

		if (requiresLocking)
			animation.setLockInputAndIgnoreScheduling(true);

		if (spellTarget != null)
			System.out.println("spellTarget is " + spellTarget.toCoord());

		if (!atLeastACellVisible && Global.DEBUG)
			Global.infoLog(Tags.GAME, "Solving firebolt/slaying spell that is completely out of view");

		if (!atLeastACellVisible) {
			/* Avoid locking the game: do effect asap */
			for (Coord coord : line) {
				final IMapCell mc = attackerLevel.getMapCellAt(coord);
				/* Handle 'mc' being null */
				affector.affect(coord, mc, false);
			}
		} else {
			/* Defer animation (i.e. run in realtime) and lock game */
			addAnimation(animation);
		}

		return true;
	}

	protected boolean solveHealth() {
		final IColor icolor = Potion.HEALTH.getIColor();
		// FIXME CH pass a Tile
		final IAnimate spellTarget = genericSolveDefensiveSpell(icolor, null, null, false);
		if (spellTarget == null)
			return attacker.isPlayer();
		final int currentHealth = spellTarget.getHealth();
		final int fullHealth = spellTarget.getFullHealth();
		if (fullHealth <= currentHealth) {
			assert currentHealth == fullHealth;
			assert attacker.isPlayer();
			if (attacker.isPlayer())
				addInfo(game.getMessages().theFooIsAtFullHealthAlready(spellTarget), icolor);
			return false;
		}
		/*
		 * Holds because 'genericSolveDefensiveSpell' takes care of selecting a wounded
		 * target (for monsters).
		 */
		assert currentHealth < fullHealth;
		spellTarget
				.setHealth(Math.min(currentHealth + SpellKind.getHealthAmount(spell.getEffectiveLevel()), fullHealth));
		final int healthAfter = spellTarget.getHealth();
		assert healthAfter <= fullHealth;
		final IAnimation pre = visibleByPlayersFOV(attacker) ? new IAnimation.Tint(attacker, icolor, Boolean.FALSE)
				: null;
		final IAnimation post;
		final IAnimationsPerformer animationsPerformer = game.getAnimationsPerformer();
		if (visibleByPlayersFOV(attacker))
			addInfo(game.getMessages().wavesHisHandsToCastSomething(attacker));
		if (visibleByPlayersFOV(spellTarget)) {
			addInfo(game.getMessages().theFooLooksHealthier(spellTarget, null, true), icolor);
			animationsPerformer
					.enqueueStatusPanelAnimation(new HealthPotionAnimation(spellTarget, currentHealth, healthAfter));
			post = IAnimation.Sequence.createNineCircle(spellTarget, icolor);
			if (!spellTarget.isPlayer())
				/* So that which monsters is being healthed is clear */
				post.setLockInputAndIgnoreScheduling();
		} else
			post = null;
		final /* @Nullable */ IAnimation finally_ = IAnimation.Sequence.create(pre, post);
		if (finally_ != null)
			animationsPerformer.enqueueAnimation(finally_);
		return true;
	}

	/**
	 * The player can change level during this call.
	 * 
	 * @return Whether the spell was cast
	 */
	protected boolean solveForce() {
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target : getTargetChooser().chooseTargetForOffensiveSpell(-1);
		if (targetCoord == null)
			return false;
		final Level<?, ?> level = attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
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
			 * Start by the end, because that maximizes the chances to push things
			 */
			for (int i = beam.length - 1; 0 <= i; i--) {
				final Coord c = beam[i];
				effect |= applyForceOn(c);
			}
			if (!effect && player) {
				/*
				 * Nothing is done. Let's put an animation to show that spell was cast.
				 */
				final IAnimation animation;
				final Coord attackerCoord = attacker.toCoord();
				final IColor tinter = RunicKind.FORCE.getColor();
				final boolean filterWalls = false; /* There should be no walls in the beam already */
				if (attackerCoord.isAdjacent(targetCoord))
					animation = IAnimation.Tint.create(level, targetCoord, tinter, filterWalls);
				else {
					animation = new IAnimation.Beam(level, Lines.lineFrom(attackerCoord, true, targetCoord, false),
							true, tinter, filterWalls);

				}
				if (animation != null)
					addAnimation(animation);
				/* So that the spell is considered cast */
				effect |= true;
			}
			return effect;
		}
	}

	/**
	 * The player can change level during this call.
	 */
	private boolean applyForceOn(Coord c) {
		final Level<?, ?> level = attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return false;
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
					final ForceSolver<I, T> fsolver = buildForceSolver(100, c);
					final boolean effect = fsolver.fsolve();
					fsolver.pourInto(this);
					return effect;
				case DECAL: case DOOR: case ON_FIRE: case PASSIVE_TRAP: case TRAP:
					/* Not force affected */
					continue;
				default: continue;
				}
			}
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/** The player can change level during this call. */
	private boolean applyForceOn(/* @Nullable */ IAnimate walker) {
		if (walker == null)
			return false;

		final boolean immune = walker.isImmuneTo(RunicKind.FORCE, true);
		if (immune) {
			if (visibleByPlayersFOV(walker))
				addtheFooIsAffectedOrNotByTheBeamFiredByInfo(walker, BeamSpellKind.FORCE, attacker, false);
			return false;
		}

		final ForceSolver<I, T> fsolver = buildForceSolver(100, walker.toCoord());
		fsolver.solve();
		fsolver.pourInto(this);

		wakeUp(walker);

		return true;
	}

	@SuppressWarnings("serial")
	private ForceSolver<I, T> buildForceSolver(final int probability, final Coord affected) {
		return new ForceSolver<I, T>(game, attacker, spell, affected) {
			@Override
			protected int getProbability(int __) {
				return probability;
			}
		};
	}

	/** @return Whether the spell was cast */
	protected boolean solveLightning() {
		if (target == null)
			return false;
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		final Coord attackerCoord = attacker.toCoord();
		final Coord[] line;
		if (beam == null)
			line = Lines.lineFrom(attackerCoord, false, target, true);
		else {
			if (beam[0].equals(attackerCoord)) {
				final Coord[] shorter = new Coord[beam.length - 1];
				System.arraycopy(beam, 1, shorter, 0, shorter.length);
				line = shorter;
			} else
				line = beam;
		}
		assert !Arrays.contains(line, attackerCoord, false);
		final boolean filterWalls = false; /* There should be no walls in the beam already */
		final IColor tint = RunicKind.LIGHTNING.getColor();
		if (line.length == 0) {
			/*
			 * The line is empty because this is a selfcast (i.e. beam is initially
			 * [attackerCoord], but it is filtered out above).
			 */
			final boolean player = attacker.isPlayer();
			if (!player) {
				assert false;
				return false;
			}
			final boolean effect = handleLightningBeamHit(level, attackerCoord, level.getMapCellAt(attackerCoord));
			if (effect)
				addAnimation(IAnimation.Tint.create(level, attackerCoord, tint, filterWalls));
			else
				assert false;
			return effect;
		}
		/* Need to check passability */
		if (!castLightning(line, true))
			return false;
		final boolean done = castLightning(line, false);
		if (!done) {
			assert false;
			return false;
		}
		if (line.length == 1) {
			final Coord unique = line[line.length - 1];
			if (visibleByPlayersFOV(level, unique))
				addAnimation(IAnimation.Tint.create(level, unique, tint, filterWalls));
		} else {
			addAnimation(new IAnimation.Beam(level, line, true, tint, filterWalls));
		}
		return true;
	}

	/**
	 * @param line
	 *            The casting line, caster excluded
	 * @param dry
	 * @return Whether the spell can be cast
	 */
	private boolean castLightning(Coord[] line, boolean dry) {
		if (target == null)
			return false;
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		final boolean attackerIsPlayer = attacker.isPlayer();
		final Coord attackerCoord = attacker.toCoord();
		final Team attackerTeam = attacker.getTeam();
		for (Coord coord : line) {
			if (coord.equals(attackerCoord)) {
				assert false;
				continue;
			}
			final IMapCell mc = level.getMapCellAt(coord);
			if (mc == null)
				return false;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IAnimate walker = ((IMapCell.ChasmOrFloor) mc).getWalker();
				if (walker == null)
					continue;
				if (!attackerIsPlayer && walker.getTeam().allies(attackerTeam, true))
					/* Do not hit ally */
					return false;
				if (!dry)
					handleLightningBeamHit(level, coord, mc);
				continue;
			case WALL:
				/* Target not reached yet, do not cast because beam cannot go through wall */
				return false;
			}
		}
		return true;
	}

	/**
	 * @param c
	 *            Where {@code mc} is.
	 * @param mc
	 */
	private boolean handleLightningBeamHit(Level<I, T> level, Coord c, IMapCell mc) {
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
				explodeBarrelAt(level, c, bk, true);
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
		if (animate.isImmuneTo(RunicKind.LIGHTNING, true)) {
			if (visibleByPlayersFOV(animate))
				// XXX Could filter visibility
				addtheFooIsAffectedOrNotByTheBeamFiredByInfo(animate, BeamSpellKind.LIGHTNING, attacker, false);
			return false;
		}
		final /* @Nullable */ Level<?, ?> level = animate.getLevel();
		final IDamage dmg = LightningSolver.getLightningDamage(spell.getEffectiveLevel());
		doDamages(attacker, animate, dmg.deal(game.getStableRNG()), false);
		final boolean dies = animate.isDead();
		if (level != null && level.getFovService().visibleByPlayersFOV(animate.toCoord()))
			addInfo(game.getMessages().isHitByALightning(animate, dies));
		if (dies)
			addDoNotTellKill(animate);
		return true;
	}

	/** @return Whether the spell was cast. */
	protected boolean solveProtection() {
		final EffectKind tek = EffectKind.PROTECTION;
		final IColor ic = tek.toColor(spellLevelToColorLevel(), EffectColorClient.TINT);
		final IAnimate chosen = genericSolveDefensiveSpell(ic, null, null, false);
		if (chosen == null)
			return attacker.isPlayer();
		final IMessages msgs = game.getMessages();
		final IAnimate filteredAttacker = filterByPlayersVisibility(attacker);
		final IAnimate filteredChosen = filterByPlayersVisibility(chosen);
		final boolean msg = filteredAttacker != null || filteredChosen != null;
		final boolean ascii = game.isBackendAsciiOrPixels();
		if (MonsterSpellTargetChooser.protectionWouldBeUseless(chosen)) {
			if (msg) {
				if (msgs.isBrief()) {
					/* Because we need to highlight two locations */
					if (filteredAttacker != null)
						addInfo(msgs.theFooCastsSomething(filteredAttacker));
					if (filteredChosen != null) {
						if (ascii)
							addInfo(msgs.somethingUselessHappens(filteredChosen), ic);
						else if (chosen.hasLevel()) {
							final StandaloneTileMachine machine = StandaloneTileMachine.create(game.getTitle(), Tile.SKILL_PROTECTION);
							machine.push(Tile.SKILL_X_RED, false);
							addAnimation(new IAnimation.Tint(chosen, ic, machine, Boolean.FALSE));
						}
					}
				} else
					addInfo(msgs.wavesHisHandsButProtectionFails(filteredAttacker, filteredChosen));
			}
		} else {
			chosen.getAttributes().addToProtectionEffect(SpellKind.getProtectionAmount(spell.getEffectiveLevel()));
			if (msg) {
				if (msgs.isBrief()) {
					/* Because we need to highlight two locations */
					if (filteredAttacker != null) {
						/* right-hand side: show no text if casting on itself, the tile suffices */
						if (ascii || (filteredAttacker != filteredChosen))
							addInfo(msgs.theFooCastsSomething(filteredAttacker));
					}
					if (filteredChosen != null) {
						if (ascii)
							addInfo(msgs.theFooIsProtected(filteredChosen), ic);
					}
				} else {
					if (ascii)
						/* Message concerns both caster and protected */
						addInfo(msgs.wavesHisHandsAndAProtectiveHazeCoalesesAround(filteredAttacker, filteredChosen),
								ic);
					else if (filteredAttacker != null)
						/* Target will be highlighted with Tile below */
						addInfo(msgs.theFooCastsSomething(filteredAttacker));
				}
			}
			if (filteredChosen != null && attacker.hasLevel()) {
				final IAnimation anim;
				final Coord targetCoord = chosen.toCoord();
				final Level<?, ?> level = attacker.getLevel();
				final Boolean filterWalls = Boolean.FALSE;
				anim = ascii
						? IAnimation.Sequence.createNineSparks(level, targetCoord, ic, game.getDetailRNG(),
								filterWalls.booleanValue())
						: new IAnimation.Tint(level, targetCoord, ic,
								StandaloneTileMachine.create(game.getTitle(), Tile.SKILL_PROTECTION), filterWalls);
				addAnimation(anim);
			}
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
		/* Where the skeleton appears (either 'taken' or a cell adjacent to it) */
		final Coord appears;

		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) attacker.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		final MKind raise = MKind.SKELETON;
		final IMessages msgs = game.getMessages();
		if (attacker.isPlayer()) {
			if (target == null)
				return false;
			final int maxSks = SpellKind.getMaxSkeletons(spell.getEffectiveLevel());
			if (maxSks <= getNumberOfAllies(attacker, EnumSet.of(raise))) {
				addInfo(msgs.youCannotRaiseAnAdditional(raise, maxSks));
				return false;
			}
			final IMapCell mc = level.getMapCellAt(target);
			if (mc == null)
				return false;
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
			final int width = level.getWidth();
			final int height = level.getHeight();
			final DoublePriorityCell<CorpseAndPopLocation> cell = DoublePriorityCell
					.<CorpseAndPopLocation>createEmpty();
			final Coord target_c = attacked.toCoord();
			/*
			 * Choose square around the caster, because we need to honor the casting
			 * distance. Below we'll choose the corpse that is closer to the target, in the
			 * square around the caster.
			 */
			final Iterator<Coord> it = new SquidIterators.CenteredSquare(width, height, attacker_c,
					spell.getCastDistance(attacker));
			final MoverKind movek = raise.moverKind;
			/* Search where to cast the spell */
			while (it.hasNext()) {
				final Coord c = it.next();
				assert level.grid.isInGrid(c);
				final IMapCell sge = level.getMapCellAt(c);
				assert sge != null;
				switch (sge.getMapCellKind()) {
				case FLOOR:
					final IMapCell.Floor stack = (IMapCell.Floor) sge;
					final IAnimate below = stack.getBuried();
					if (below == null || !below.isDead())
						continue;
					if (stack.canPutAnimate(false, movek, false)) {
						/* Can place the skeleton at 'c' directly */
						cell.union(new CorpseAndPopLocation(c, c), c.distance(target_c));
					} else {
						for (Direction d : Direction.values()) {
							final Coord adjacent_c = c.translate(d);
							if (level.grid.isInGrid(adjacent_c)
									&& level.getMapCellAt(adjacent_c).canPutAnimate(false, movek, false)) {
								/* Found an adjacent cell */
								/*
								 * We record the distance w.r.t adjacent_c, because that's where the skeleton
								 * will appear.
								 */
								cell.union(new CorpseAndPopLocation(c, adjacent_c), adjacent_c.distance(target_c));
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
		final HMonstersFactory hatchery = game.getTitle().getHatchery();
		/* The invoked skeleton receives the caster's team */
		final Team t = attacker.isPlayer() ? Team.PLAYER_ALLIES : attacker.getTeam();
		final IAnimate skeleton = hatchery.create(t, MKind.SKELETON, AI.AIState.WANDERING);
		/* Add the skeleton */
		final boolean added = level.getAddService().addAnimateElementAt(game, true, skeleton, appears,
				Direction.OUTWARDS, false) != null;
		if (!added) {
			Global.infoLog(Tags.GAME, "Could not place monster when casting " + SpellKind.RAISE_SKELETON);
			return false;
		}
		/* Then remove the corpse */
		((IMapCell.Floor) level.grid.map[taken.x][taken.y]).removeBuried();
		/* Enqueue the skeleton's turn */
		game.getScheduler().schedule(new MonsterTurnEvent<I, T>(game, skeleton));
		addToCasterGroup(skeleton);
		/* Then tell something, if incantation if visible */
		final IAnimate filteredAttacker = filterByPlayersVisibility(attacker);
		/* And record an animation, if raised monster visible */
		final Coord skeleton_c = skeleton.toCoord();
		final boolean skeletonVisible = level.getFovService().visibleByPlayersFOV(skeleton_c);
		if (filteredAttacker != null || skeletonVisible) {
			if (msgs.isBrief()) {
				/* Because we need to highlight two locations */
				if (filteredAttacker != null)
					addInfo(msgs.theFooCastsSomething(filteredAttacker));
				if (skeletonVisible)
					addInfo(msgs.aFooAppears(skeleton));
			} else
				addInfo(msgs.wavesHisHandsAndAFooAppear(filteredAttacker,
						skeletonVisible ? skeleton.getMonsterKind() : null), null);
		}
		if (skeletonVisible) {
			final HColorCenter<T> hcc = game.getColorCenter();
			if (game.isBackendAsciiOrPixels()) {
				final T color = hcc.getFGColor(skeleton);
				if (color != null)
					addAnimation(IAnimation.Sequence.createNineSparks(level, skeleton_c, hcc.toIColor(color),
							game.getDetailRNG(), false));
			} else
				addAnimation(new IAnimation.Tint(level, skeleton_c, StandaloneTileMachine.create(game.getTitle(), Tile.SKILL_SKULL),
						Boolean.FALSE));
		}
		return true;
	}

	protected boolean solveMonsterCastedTeleportation() {
		final AI ai = attacker.getAI();
		final AIState aiState = ai.getState();
		switch (aiState) {
		case GUARDING: case PRAYING: case SLEEPING: case WANDERING:
			/* No need to teleport */
			return false;
		case WANDERING_TO_ANOTHER_LEVEL: {
			final Coord dest = ai.getPathEnd();
			if (dest == null)
				return false;
			final Level<?, ?> level = attacker.getLevel();
			final HPool pool = game.getGlobal().getPool();
			final ArrayList<Coord> coords = pool.obtainALC();
			try {
				addTeleportDestinations(ai, level, coords);
				final int nbc = coords.size();
				for (int i = 0; i < nbc; i++) {
					final Coord coord = coords.get(i);
					final IAnimate walker = level.extras.getWalkerAt(coord);
					if (walker != null)
						/* Cannot teleport */
						continue;
					if (teleport(attacker, coord))
						return true;
				}
				return false;
			} finally {
				pool.freeALC(coords);
			}
		}
		case HUNTING:
		case HUNTING_TO_ANOTHER_LEVEL:
			final IAnimate hunted = ai.getHunted();
			if (hunted == null)
				return false;
			final Coord huntedc = hunted.toCoord();
			final Coord attackerc = attacker.toCoord();
			final int actualDistance = (int) Math.floor(huntedc.distance(attackerc));
			final boolean offensive = attacker.isMostlyContactFighter();
			if (offensive) {
				/* offensive teleportation */
				if (actualDistance <= 2)
					/* I'm quite close already */
					return false;
			} else {
				/* defensive teleportation */
				final int preferredDistance = attacker.getPreferredAttackDistance();
				if (preferredDistance < actualDistance || !isAttackerInDanger())
					/* I'm not in danger, I do not need to teleport */
					return false;
			}
			final HPool pool = game.getGlobal().getPool();

			final MoverKind movek = attacker.getMonsterKind().moverKind;

			final Level<?, ?> level = attacker.getLevel();
			if (level == null) { assert false; return false; }

			final ArrayList<Coord> circle = pool.obtainALC();
			/* Cannot be replaced with a DoublePriorityCell */
			final PriorityQueue<CoordAndDistance> queue = pool.obtainPQCAD();
			try {
				if (offensive) {
					if (aiState == AIState.HUNTING) {
						/* Cells around the opponent */
						for (Direction dir : Direction.OUTWARDS)
							circle.add(huntedc.translate(dir));
					} else {
						addTeleportDestinations(ai, level, circle);
					}
				} else {
					/* A circle around the caster */
					DungeonUtility.circle(attackerc.x, attackerc.y,
							Math.min(attacker.getThrowCastDistance(), spell.getCastDistance(attacker)), circle);
				}
				final int sz = circle.size();
				final IRNG stable = game.getStableRNG();
				for (int i = 0; i < sz; i++) {
					final Coord c = circle.get(i);
					final IMapCell mc = level.getMapCellAt(c);
					if (mc == null)
						continue;
					final double prio;
					if (offensive) {
						/* So that a random cell is picked */
						prio = stable.nextInt(Direction.OUTWARDS.length);
					} else {
						final double distance = c.distance(huntedc);
						if (distance < actualDistance)
							/* I'd like to flee, but it'd get me closer! */
							continue;
						prio = Integer.MAX_VALUE - distance;
					}
					if (!mc.canPutAnimate(true, movek, false))
						continue;
					final CoordAndDistance cnd = pool.obtainCnD();
					cnd.c = c;
					cnd.distance = prio;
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
		throw Utils.newUnmatchedISE(aiState);
	}

	private boolean addTeleportDestinations(AI ai, Level<?, ?> level, List<Coord> buf) {
		final Coord last = ai.getPathEnd();
		if (last == null)
			return false;
		if (level.getExits().contains(last)) {
			/* Cells around the stair */
			for (Direction dir : Direction.CARDINALS)
				buf.add(last.translate(dir));
			return true;
		} else {
			/* Should be a flyer going to swoop */
			assert attacker.getMonsterKind().moverKind == MoverKind.FLYER;
			buf.add(last);
			return true;
		}
	}

	private boolean solvePlayerCastedTeleportation() {
		if (target == null) {
			Global.errLog(Tags.GAME, "ISpellSolver.Impl::target should not be null when a player casts teleportation");
			return false;
		}
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) attacker.getLevel();
		if (level == null) {
			assert false;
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
				final WallTeleporter<I, T> wallTeleporter = new WallTeleporter<I, T>(game, level, this);
				final boolean done = wallTeleporter.teleport(target) != null;
				if (done) addStuffTeleportationAnimation(target);
				return done;
			}
			case FLOOR: {
				final IMapCell.Floor src = (IMapCell.Floor) mc;
				for (FloorAttribute fa : FloorAttributeTeleportOrder) {
					if (!src.hasAttribute(fa)) continue;
					ThingTeleporter.FloorTeleporter<?, T, ?> teleporter = null;
					switch (fa) {
					case BARREL: teleporter = new BarrelTeleporter<I, T>(game, level, this); break;
					case DOOR: teleporter = new DoorTeleporter<I, T>(game, level, this); break;
					case ITEM: teleporter = new ItemTeleporter<I, T>(game, level, this); break;
					case DECAL: case ON_FIRE: case TRAP: case PASSIVE_TRAP:
						/* Not teleported */
						continue;
					}
					if (teleporter == null) { assert false; continue; }
					final boolean done = teleporter.teleport(target) != null;
					if (done) { addStuffTeleportationAnimation(target); return true; }
				}
				return false;
			}
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		} else {
			final List<Coord> walkables = level.getWalkables(teleported.getMonsterKind().moverKind);
			final IRNG stableRNG = game.getStableRNG();
			for (Coord dest : stableRNG.getRandomStartIterable(walkables)) {
				if (teleport(teleported, dest))
					return true;
			}
			return false;
		}
	}

	/** Animation for teleportation something (as opposed to an animate) */
	private void addStuffTeleportationAnimation(Coord c) {
		if (!attacker.hasLevel()) { assert false; return; }
		if (!visibleByPlayersFOV(attacker.getLevel(), c)) return;

		addAnimation(new IAnimation.Tint(attacker, c,
				SpellKind.TELEPORTATION.getIColor(SpellColorClient.BEAM_OR_TINT), Boolean.FALSE));
		game.getScreen().playSound(Sounds.teleport);
	}

	protected boolean solveSlowness() {
		final SpellKind sk = SpellKind.SLOWNESS;
		final IAnimate affected = genericSolveOffensiveBeamSpell(sk.getIColor(SpellColorClient.BEAM_OR_TINT),
				EffectKind.SLOWNESS, true);
		if (affected == null)
			return attacker.isPlayer();
		if (visibleByPlayersFOV(affected))
			addInfo(game.getMessages().theFooIsSlowedDownAsAPurpleHaze(affected), sk.getIColor(SpellColorClient.TEXT));
		return true;
	}

	/** @return Whether the spell was cast. */
	protected boolean solvePoison() {
		final RunicKind rk = RunicKind.POISON;
		final IAnimate spellTarget = genericSolveOffensiveBeamSpell(rk.getColor(), EffectKind.POISONED, true);
		if (spellTarget == null)
			/* Because a player can cast a spell on a useless cell */
			return attacker.isPlayer();
		/*
		 * Consider dynamic immunities, because hey it's for the description, real stuff
		 */
		final boolean affected = !spellTarget.isImmuneTo(rk, true);
		if (visibleByPlayersFOV(spellTarget)) {
			final BeamSpellKind bsk = BeamSpellKind.POISON;
			final boolean attackerVisible = visibleByPlayersFOV(attacker);
			addtheFooIsAffectedOrNotByTheBeamFiredByInfo(spellTarget, bsk, attackerVisible ? attacker : null, affected);
			if (affected)
				wakeUp(spellTarget);
		}
		return true;
	}

	/** @return Whether the spell was cast. */
	protected boolean solveQuietus() {
		final RunicKind rk = RunicKind.QUIETUS;
		final BeamSpellKind bsk = BeamSpellKind.QUIETUS;
		final IAnimate spellTarget = genericSolveOffensiveBeamSpell(rk.getColor(), null, true);
		final boolean player = attacker.isPlayer();
		if (spellTarget == null && !attacker.isPlayer())
			return false;
		if (spellTarget == attacker)
			return false;
		final boolean affected;
		if (spellTarget == null)
			affected = false;
		else {
			affected = !spellTarget.isImmuneTo(rk, true);
			if (visibleByPlayersFOV(spellTarget))
				addtheFooIsAffectedOrNotByTheBeamFiredByInfo(spellTarget, bsk, attacker, affected);
		}
		if (affected) {
			final int taken = spellTarget.getHealth();
			spellTarget.kill();
			addKill(spellTarget);
			addDoNotTellKill(spellTarget);
			attacker.setHealth(Math.max(1, attacker.getHealth() - taken));
			if (visibleByPlayersFOV(spellTarget))
				addInfo(game.getMessages().theFooGrimacesAsHeCastsQuietus(attacker));
		}
		return affected || player;
	}

	/** @return Whether the spell was cast. */
	protected boolean solveVampirism() {
		final RunicKind rk = RunicKind.VAMPIRISM;
		final IColor color = rk.getColor();
		final IAnimate spellTarget = genericSolveOffensiveBeamSpell(color, null, false);
		if (spellTarget == null)
			return false;
		final boolean affected = !spellTarget.isImmuneTo(rk, true);
		final boolean ascii = game.isBackendAsciiOrPixels();
		if (affected) {
			final int maxSuckedOut = SpellKind.getDamage(SpellKind.VAMPIRISM, spell.getEffectiveLevel());
			int actuallySuckedOut = spellTarget.getHealth();
			if (maxSuckedOut < actuallySuckedOut)
				actuallySuckedOut = maxSuckedOut;
			assert actuallySuckedOut <= spellTarget.getHealth();
			/* false: Protection doesn't protect against vampirism */
			spellTarget.dealDamage(actuallySuckedOut, false);
			if (spellTarget.isDead())
				addKill(spellTarget);
			final int ah = attacker.getHealth();
			final int afh = attacker.getFullHealth();
			final Coord start = attacker.toCoord();
			final Coord end = spellTarget.toCoord();
			final IAnimation returnAnim;
			final Level<?, ?> level = attacker.getLevel();
			final boolean filterPlayerFOV = true;
			final boolean filterWalls = false; /* There should be no walls in the beam already */
			if (ah < afh) {
				final int gained = Math.min(afh - ah, actuallySuckedOut);
				final Coord[] line = Bresenham.line2D_(end, start);
				returnAnim = !ascii ? null : new IAnimation.Beam(level, line, filterPlayerFOV, color, filterWalls);
				final int newh = ah + gained;
				assert newh <= afh;
				attacker.setHealth(newh);
				if (isAttackerVisible())
					game.getAnimationsPerformer()
							.enqueueStatusPanelAnimation(new VampirismAnimation(attacker, ah, newh));
			} else
				returnAnim = null;
			if (ascii) {
				final IAnimation goAnim = new IAnimation.Beam(level, Lines.lineFrom(start, false, end, true),
						filterPlayerFOV, color, filterWalls);
				addAnimation(IAnimation.Sequence.create(goAnim, /* @Nullable */ returnAnim));
			} /* else all done afterwards */
			wakeUp(spellTarget);
		}
		final BeamSpellKind bsk = BeamSpellKind.VAMPIRISM;
		final boolean casterVisible = visibleByPlayersFOV(attacker);
		final IMessages msgs = game.getMessages();
		final IAnimation pixelTarget;
		if (visibleByPlayersFOV(spellTarget)) {
			if (ascii) {
				addtheFooIsAffectedOrNotByTheBeamFiredByInfo(spellTarget, bsk, casterVisible ? attacker : null,
						affected);
				pixelTarget = null;
			} else {
				final StandaloneTileMachine machine = StandaloneTileMachine.forVampirised(game.getTitle(), affected);
				pixelTarget = new IAnimation.Tint(spellTarget, color, machine);
			}
		} else if (casterVisible) {
			addInfo(msgs.wavesHisHandsToCastSomething(attacker));
			pixelTarget = null;
		} else
			pixelTarget = null;
		if (!ascii) {
			final IAnimation pixelCaster = casterVisible
					? new IAnimation.Tint(attacker, color, StandaloneTileMachine.forVampiriser(game.getTitle()), Boolean.FALSE)
					: null;
			/* create returns null if both arguments are null, intended */
			addAnimation(IAnimation.Sequence.create(pixelTarget, pixelCaster));
		}
		return true;
	}

	/**
	 * We post the following: a teleport-disappear animation than runs and make the
	 * teleported disappears at its end. This animation will also post the
	 * reappearing part: an animation (at the destination) that make the teleported
	 * reappears when it terminates.
	 */
	private boolean teleport(final IAnimate teleported, final Coord dest) {
		final IColor white = Colors.WHITE;
		final IColor textColor = SpellKind.TELEPORTATION.getIColor(SpellColorClient.TEXT);
		final IColor tintColor = SpellKind.TELEPORTATION.getIColor(SpellColorClient.BEAM_OR_TINT);
		@SuppressWarnings("unchecked")
		final Level<I, T> levelAtStart = (Level<I, T>) teleported.getLevel();
		if (levelAtStart == null) {
			assert false;
			return false;
		}
		final boolean disappearanceVisible = teleported.isPlayer()
				|| game.getExtras().visibleFromAPlayer(levelAtStart, teleported.toCoord());
		final boolean playerCasted = attacker.isPlayer();
		if (playerCasted && !teleported.isPlayer())
			game.getScheduler().stripMonster(teleported); // (Z).
		final Runnable disparition = new MustRunnable() {
			@Override
			protected void run0() {
				if (teleported.getLevel() != levelAtStart || levelAtStart.extras.getWalkerAt(dest) != null) {
					/* Something changed */
					Global.infoLog(Tags.GAME, "Cancelling teleportation of " + teleported);
					return;
				}
				final IMessages messages = game.getMessages();
				if (disappearanceVisible)
					game.getMessageService().write(messages.theFooTeleportsInABlueHaze(teleported, true, true),
							textColor);
				/*
				 * Recall that MonsterTurnEvent will take care of unscheduling me if
				 * teleportation is being casted by a monster. Else see (Z).
				 */
				levelAtStart.remove(game, teleported, false, null, false);
				game.putMapsForPlayersOnScreen();
				final boolean reappearitionVisibleFromPlayer = teleported.isPlayer()
						|| game.getExtras().visibleFromAPlayer(levelAtStart, dest);
				final MustRunnable reappearition = new MustRunnable() {
					@Override
					protected void run0() {
						if (teleported.getLevel() != levelAtStart || levelAtStart.extras.getWalkerAt(dest) != null)
							/* Something changed */
							return;
						final boolean added = levelAtStart.getAddService().addAnimateElementAt(game, false, teleported,
								dest, Direction.OUTWARDS, false) != null;
						if (added) {
							if (game.getExtras().visibleFromAPlayer(levelAtStart, dest))
								game.getMessageService().write(
										messages.theFooTeleportsInABlueHaze(
												teleported, false, disappearanceVisible), textColor);
							/* Reschedule */
							if (!teleported.isPlayer())
								game.getScheduler().schedule(new MonsterTurnEvent<I, T>(game, teleported));
							game.putMapsForPlayersOnScreen();
						} else {
							if (teleported.isPlayer()) {
								/* Really place him */
								/* first 'false': maximize chances */
								final boolean added2 = levelAtStart.getAddService().addAnimateElementAtRandomLocation(
										game, false, teleported, game.getStableRNG(), false) != null;
								if (!added2) {
									/* This is really bad */
									game.getMessageService().write(
											"You so badly miss your spell of teleportation that you die", textColor);
									teleported.kill();
								}
							} else
								Global.infoLog(Tags.GAME,
										"Cannot put " + teleported + " at its teleportation's destination (" + dest.x
												+ "," + dest.y + "). It can happen but it should be rare.");
						}
					}
				};
				if (recovery) {
					reappearition.recovery |= true;
					reappearition.run();
				} else {
					if (reappearitionVisibleFromPlayer) {
						final IAnimation reappear = IAnimation.Sequence.createNineCircleGradient(levelAtStart, dest, tintColor, white,
										false);
						reappear.setPost(reappearition);
						final boolean set = reappear.setLockInputAndIgnoreScheduling();
						assert set;
						game.getAnimationsPerformer().enqueueAnimation(reappear);
						game.getScreen().playSound(Sounds.teleport); // (SYNC-SOUND)
					} else {
						reappearition.run();
					}
				}
			}
		};
		if (disappearanceVisible) {
			final IAnimation disappear = IAnimation.Sequence.createNineCircleGradient(levelAtStart,
					teleported.toCoord(), white, tintColor, false);
			disappear.setPost(disparition);
			final boolean set = disappear.setLockInputAndIgnoreScheduling();
			assert set;
			game.getAnimationsPerformer().enqueueAnimation(disappear);
			/* Sound done synchronously, otherwise it would wait for the animation's end (weird)(SYNC-SOUND) */
			game.getScreen().playSound(Sounds.teleport);
		} else
			/*
			 * Execute synchronously. Possible as input/scheduling doesn't have to be
			 * locked.
			 */
			disparition.run();
		return true;
	}

	/** @return Whether the spell was cast. */
	protected boolean genericSolveOffensiveBeamRunicSpell(EffectKind tek, RunicKind rk) {
		final SpellKind sk = spell.getSpellKind();
		final BeamSpellKind bsk = sk.toBeamSpellKind();
		final IAnimate spellTarget = genericSolveOffensiveBeamSpell(rk.getColor(), tek, true);
		if (spellTarget == null)
			/* Because a player can cast a spell on a useless cell */
			return attacker.isPlayer();
		final boolean affected = !spellTarget.isImmuneTo(rk, true);
		if (visibleByPlayersFOV(spellTarget)) {
			// XXX Could filter attacker and target visibility
			addtheFooIsAffectedOrNotByTheBeamFiredByInfo(spellTarget, bsk, attacker, affected);
			if (affected)
				wakeUp(spellTarget);
		}
		return true;
	}

	/**
	 * @param the
	 *            color, used for tinting/beam
	 * @param tek
	 *            The effect to put on the target, if non-{@code null}.
	 * @return The enemy on which the spell was cast, if any. Note that, the spell
	 *         is being cast by a player, the spell is cast even if the enemy is
	 *         null.
	 */
	protected/* @Nullable */IAnimate genericSolveOffensiveBeamSpell(IColor color, /* @Nullable */ EffectKind tek,
			boolean addAnimation) {
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target : getTargetChooser().chooseTargetForOffensiveSpell(-1);
		if (targetCoord == null && !attacker.isPlayer())
			return null;
		assert targetCoord != null;
		/* Record an animation */
		final Coord attackerCoord = attacker.toCoord();
		final Level<?, ?> level = attacker.getLevel();
		if (addAnimation && level != null)
			addAnimation(new IAnimation.Beam(level, Lines.lineFrom(attackerCoord, false, targetCoord, true), true,
					color, true));
		final IAnimate walker = level.extras.getWalkerAt(targetCoord);
		if (walker != null && tek != null && !immuneTo(walker, tek, true))
			walker.getAttributes().addTemporaryEffect(tek, spell.getDuration());
		return walker;
	}

	private boolean immuneTo(IAnimate animate, EffectKind tek, boolean considerDynamics) {
		final RunicKind rk = tek.toRunicKind();
		return rk != null && animate.isImmuneTo(rk, considerDynamics);
	}

	/**
	 * @param machine
	 *            The machine to use instead of {@code tint} if in the pixels
	 *            backend and if not null
	 * @param tint
	 *            The color, for an animation
	 * @param tek
	 *            The effect to put on the target, if non-{@code null}.
	 * @return The friend on which the spell was cast, if any.
	 */
	protected/* @Nullable */IAnimate genericSolveDefensiveSpell(IColor tint,
			/* @Nullable */ StandaloneTileMachine machine, /* @Nullable */ EffectKind tek, boolean addAnim) {
		assert spell.getSpellKind().toBeamSpellKind() == null;
		final boolean player = attacker.isPlayer();
		final Coord targetCoord = player ? target : getTargetChooser().chooseTargetForDefensiveSpell(tek);
		if (targetCoord == null && !attacker.isPlayer())
			return null;
		final Level<?, ?> attackerLevel = attacker.getLevel();
		if (addAnim) {
			if (game.isBackendAsciiOrPixels() || machine == null)
				/* Visibility is checked automatically */
				addAnimation(IAnimation.Sequence.createNineSparks(attackerLevel, targetCoord, tint, game.getDetailRNG(),
						true));
			else if (visibleByPlayersFOV(attackerLevel, targetCoord))
				addAnimation(new IAnimation.Tint(attackerLevel, targetCoord, machine, Boolean.FALSE));
		}
		final IAnimate walker = attackerLevel.extras.getWalkerAt(targetCoord);
		if (walker != null && tek != null) {
			final Attributes attrs = walker.getAttributes();
			switch (tek.getCategory()) {
			case CONTEXTUAL:
			case LASTING:
				Global.errLog(Tags.COMBAT, "Cannot add a " + tek.getCategory() + " effect (" + tek
						+ ") via SpellSolver::genericSolveDefensiveSpell");
				break;
			case TEMPORARY:
				attrs.addTemporaryEffect(tek, spell.getDuration());
				break;
			}
		}
		return walker;
	}

	private void addToCasterGroup(IAnimate animate) {
		final IGroup cgroup = animate.getGroup();
		if (cgroup != null) {
			Global.errLog(Tags.GAME, "Not changing group of " + animate);
			/* Do not touch it */
			return;
		}
		IGroup group = attacker.getGroup();
		if (group == null) {
			/* Create a group if none */
			group = new IGroup.Impl(attacker);
			attacker.setGroup(group);
		}
		group.getMembers().add(animate);
		animate.setGroup(group);
	}

	private int spellLevelToColorLevel() {
		final int spellLevel = spell.getDisplayedLevel();
		if (spellLevel <= 3)
			return 1;
		else if (spellLevel <= 6)
			return 2;
		else
			return 3;
	}

	/**
	 * @param player
	 * @param kinds
	 * @return The number of allies of {@code player} whose kind is in
	 *         {@link kinds}.
	 */
	private int getNumberOfAllies(IAnimate player, EnumSet<MKind> kinds) {
		if (!player.isPlayer()) {
			assert false;
			return 0;
		}
		@SuppressWarnings("unchecked")
		final Level<I, T> current = (Level<I, T>) player.getLevel();
		if (current == null)
			return 0;
		final ILevelService<Level<I, T>> ls = game.getLevelService();
		final Team pteam = player.getTeam();
		int result = getNumberOfAllies(pteam, current, false, kinds);
		final IGamePool<I, T> gpool = game.getGamePool();
		final ArrayList<Level<I, T>> levels = gpool.obtainLevelList();
		try {
			/* Look through nearby levels */
			ls.getDestinations(current, levels, true);
			final int nbl = levels.size();
			for (int i = 0; i < nbl; i++) {
				final Level<?, ?> level = levels.get(i);
				if (level == null)
					assert false;
				else
					result += getNumberOfAllies(pteam, level, false, kinds);
			}
			return result;
		} finally {
			gpool.freeLevelList(levels);
		}
	}

	private MonsterSpellTargetChooser getTargetChooser() {
		if (targetChooser == null) {
			targetChooser = game.getGlobal().getPool().obtainTargetChooser();
			targetChooser.attacker = attacker;
			targetChooser.game = game;
			targetChooser.spell = spell;
			targetChooser.target = attacked;
		}
		return targetChooser;
	}

	private static int getNumberOfAllies(Team team, /* @Nullable */ Level<?, ?> level, boolean considerOwnTeamAsAlly,
			EnumSet<MKind> mkinds) {
		if (level == null || mkinds.isEmpty())
			return 0;
		else {
			final Union<Coord> union = level.getAlliesOf(team, considerOwnTeamAsAlly);
			if (union == null)
				return 0;
			int result = 0;
			for (Coord coord : union) {
				final IMapCell mc = level.getMapCellAt(coord);
				if (mc == null) {
					assert false;
					continue;
				}
				final IAnimate walker = UnsafeMapCell.getWalker(mc);
				if (walker == null) {
					assert false;
					continue;
				}
				if (mkinds.contains(walker.getMonsterKind()))
					result++;
			}
			return result;
		}
	}
}