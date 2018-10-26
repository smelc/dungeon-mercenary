package com.hgames.core;

import java.util.Collections;
import java.util.List;

import com.hgames.core.IRace.Intelligence;
import com.hgames.core.attack.IAttackSolver.Trigger;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.BarrelAboutToBlow;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.UnreadableExplanation;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.PositionedColoredString;
import com.hgames.core.monster.AI;
import com.hgames.core.scheduling.BombOrBarrelEvent;
import com.hgames.core.status.BurntKind;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * A partial implementation of {@link ISkeletalSolver}.
 * 
 * @author smelC
 */
public abstract class SkeletalSolver<I extends ILevelIdentifier, T> implements ISkeletalSolver<I, T> {

	/* /!\ If a field is added, extend clear() */

	protected Game<I, T> game; // Not final for deserialized solvers

	/** Lazily allocated */
	protected /* @Nullable */List<IColoredString<IColor>> infos;

	/** Lazily allocated */
	protected /* @Nullable */List<PositionedColoredString<IColor>> pinfos;

	private final boolean asyncMessages;

	protected SkeletalSolver(Game<I, T> game, boolean asyncMessages) {
		this.game = game;
		this.asyncMessages = asyncMessages;
	}

	@Override
	public final void addInfo(IColoredString<IColor> info) {
		if (info == null)
			return;

		if (asyncMessages) {
			if (game.useBriefs()) {
				addPInfo(info.present());
			} else {
				ensureInfos();
				infos.add(info);
			}
		} else
			game.getMessageService().write(info);
	}

	@Override
	public final void addInfo(String info) {
		addInfo(info, null);
	}

	@Override
	public final void addInfo(String info, IColor color) {
		if (info == null)
			return;

		if (asyncMessages) {
			if (game.useBriefs()) {
				addPInfo(info);
			} else {
				ensureInfos();
				infos.add(IColoredString.Impl.create(info, color));
			}
		} else
			game.getMessageService().write(info, color);
	}

	@Override
	public final void addInfos(List<? extends IColoredString<IColor>> others) {
		if (others == null)
			return;

		if (asyncMessages) {
			final int sz = others.size();
			for (int i = 0; i < sz; i++) {
				final IColoredString<IColor> ics = others.get(i);
				addInfo(ics);
			}
		} else
			game.getMessageService().write(others);
	}

	@Override
	public final void addPInfo(Coord where, String info, IColor color) {
		if (info == null)
			return;

		if (asyncMessages) {
			ensurePInfos();
			pinfos.add(new PositionedColoredString<IColor>(where, info, color));
		} else
			game.getMessageService().write(where, info, color);
	}

	@Override
	public final void burnStuffDown(Level<?, ?> level, Coord c, BurntKind bk, boolean writeAsap) {
		switch (bk) {
		case DOOR:
			burnDoorDown(level, c, writeAsap);
			return;
		case ITEM:
			burnItemDown(level, c, writeAsap);
			return;
		case GRASS:
			final IMapCell mc = level.getMapCellAt(c);
			if (mc == null) {
				assert false;
				return;
			}

			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				/* Stuff changed since request */
				return;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final FloorTerrain terrain = floor.getLiquidOrPlant();
				if (terrain != null) {
					switch (terrain.kind) {
					case GRASS:
					case HIGH_GRASS:
						floor.removeStackTerrain(FloorTerrain.GRASSES_KINDS);
						return;
					case BENCH:
					case CHASM_NEIGHBOR:
					case DEEP_WATER:
					case GRAVAS:
					case LAVA:
					case MUD:
					case SHALLOW_WATER:
					case TOMB:
						return;
					}
					throw Exceptions.newUnmatchedISE(terrain.kind);
				}
				return;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		case TEXT_NOTE:
			burnParchmentDown(level, c, writeAsap);
			return;
		}
		throw Exceptions.newUnmatchedISE(bk);
	}

	@Override
	public final void explodeBarrelAt(Level<I, T> barrelLevel, Coord where, BarrelKind bk, boolean writeAsap) {
		if (bk.isExplosive())
			/* May explode nearby barrels */
			/* Cannot honor 'writeAsap' */
			game.getScheduler()
					.execute(new BombOrBarrelEvent<I, T>(game, barrelLevel, new BarrelAboutToBlow(where, bk)));
		else {
			final IMapCell mc = barrelLevel.grid.getCellAt(where);
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				Global.infoLog(Tags.GAME, "Not exploding a barrel on a " + mc.getMapCellKind());
				return;
			case FLOOR:
				final Floor floor = (Floor) mc;
				if (floor.hasAttribute(FloorAttribute.BARREL)) {
					floor.removeBarrel();
					final ILevelFovService fov = barrelLevel.getFovService();
					if (fov.visibleByPlayersFOV(where))
						writeOrAddInfo(game.getMessages().theBarrelBlowsUp(where), writeAsap);
				} else
					Global.infoLog(Tags.GAME, "Expected a barrel at " + where
							+ ", but maybe it got blown up in a massive explosion ?");
				return;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	/** @return {@code a} if visible from the players, else null. */
	public final /* @Nullable */ IAnimate filterByPlayersVisibility(IAnimate a) {
		return visibleByPlayersFOV(a) ? a : null;
	}

	public Game<I, T> getGame() {
		return game;
	}

	@Deprecated
	public List<IColoredString<IColor>> getInfos() {
		if (infos == null) return Collections.emptyList();
		else return infos;
	}

	@Deprecated
	public List<PositionedColoredString<IColor>> getPInfos() {
		if (pinfos == null) return Collections.emptyList();
		else return pinfos;
	}

	@Override
	public final boolean poison(int level, /*@Nullable*/ IAnimate hit, int probability, /* @Nullable */ Trigger trigger, IAttacker attacker,
			boolean writeLooksSickMessage, boolean writeAsap) {
		if (level <= 0 || hit == null)
			return false;

		if (hit.isDead() || hit.isImmuneTo(RunicKind.POISON, true))
			/* Nothing to do */
			return false;

		assert (probability < 0 || probability == 100) || trigger != null;

		final int proba = (probability < 0 || probability == 100) ? probability
				: IRunic.Util.probability(game.getTitle(), RunicKind.POISON, level, trigger);
		final int roll = proba == 100 ? 100 : game.getStableRNG().nextInt(101);
		if (roll <= proba) {
			hit.getAttributes().addTemporaryEffect(EffectKind.POISONED, level);
			wakeUp(hit, attacker);
			if (writeLooksSickMessage)
				writeOrAddInfo(game.getMessages().theFooLooksSick(hit), writeAsap);
			return true;
		} else
			return false;
	}

	@Override
	public final boolean visibleByPlayersFOV(IAnimate a) {
		if (a.isPlayer())
			return true;
		final Coord c = a.toCoord();
		if (c == null)
			return false;
		final Level<?, ?> l = a.getLevel();
		if (l == null)
			return false;
		final ILevelFovService fov = l.getFovService();
		return fov.visibleByPlayersFOV(c);
	}

	@Override
	public final boolean visibleByPlayersFOV(Level<?, ?> level, Coord c) {
		if (c == null)
			return false;
		if (level == null)
			return false;
		final ILevelFovService fov = level.getFovService();
		return fov.visibleByPlayersFOV(c);
	}

	@Override
	public void wakeUp(IAnimate animate, IAttacker cause) {
		if (animate.isPlayer()) return;
		final AI woundedAI = animate.getAI();
		final boolean praying = woundedAI.getState() == AI.AIState.PRAYING;
		if (praying) return; /* Praying monsters never got disturbed */
		final boolean sleeping = woundedAI.getState() == AI.AIState.SLEEPING;
		if (sleeping && visibleByPlayersFOV(animate))
			addInfo(game.getMessages().wakesUp(animate));
		/*
		 * Hitting a guarding monster can make him non-guarding (if non SMART). In any
		 * case, it'll hunt the attacker (see below).
		 */
	
		switch (cause.getAttackerKind()) {
		case ANIMATE_ELEMENT:
			final IAnimate attackerAE = (IAnimate) cause;
			/*
			 * We need this conditional, because sometimes monsters of the same team hit
			 * each other (bounce of Force runic).
			 */
			if (!attackerAE.getTeam().equals(animate.getTeam()) && attackerAE.getTeam() != Team.NEUTRAL)
				woundedAI.startHunting(attackerAE,
						/* change state? */
						sleeping || animate.getRace().getIntelligence() != Intelligence.SMART);
			if (attackerAE.isPlayer() && animate.getTeam() != Team.NEUTRAL) {
				/* So that allies of players can use this information */
				final AI ai = attackerAE.getAI();
				ai.startHunting(animate, true);
			}
			return;
		case BOMB:
		case BARREL:
		case POISON:
		case POISONOUS_AREA:
		case TRAP:
			/*
			 * Cannot make 'wounded' attack the bomb/barrel/poison.. but wake it up
			 * nonetheless
			 */
			if (sleeping)
				woundedAI.setWandering(null);
			return;
		}
		throw Exceptions.newUnmatchedISE(cause.getAttackerKind());
	}

	public final void writeOrAddInfo(String info, boolean writeOrAdd) {
		if (writeOrAdd)
			game.getMessageService().write(info);
		else
			addInfo(info, null);
	}

	/** Resets internal state, so that this solver can be reused later on. */
	protected void clear() {
		com.hgames.lib.collection.Collections.clear(infos);
		com.hgames.lib.collection.Collections.clear(pinfos);
	}

	/**
	 * @param level
	 *            The door's level
	 */
	private void burnDoorDown(Level<?, ?> level, Coord c, boolean writeAsap) {
		final boolean done = burnDoorDown0(level, c, writeAsap);
		if (!done) {
			Global.infoLog(Tags.GAME, "I though there would be a door to burn down at " + c
					+ ", but it may have changed asynchonously");
		}
	}

	private boolean burnDoorDown0(Level<?, ?> level, Coord c, boolean writeAsap) {
		if (level == null)
			return false;
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAttribute(FloorAttribute.DOOR)) {
				final IDoor door = floor.getDoor();
				assert door != null;
				floor.removeDoor();
				final ILevelFovService fov = level.getFovService();
				if (fov.visibleByPlayersFOV(c)) {
					writeOrAddInfo(game.getMessages().theWhatBurns(c, door), writeAsap);
					if (writeAsap)
						/*
						 * We're asynchronous, we need to update the screen in case this is happening
						 * after prePlayerTurn.
						 */
						game.putMapsForPlayersOnScreen();
				}
				return true;
			} else
				return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void burnItemDown(Level<?, ?> level, Coord c, boolean writeAsap) {
		final boolean done = burnItemDown0(level, c, writeAsap);
		if (!done) {
			Global.infoLog(Tags.GAME, "I though there would be a door to burn down at " + c
					+ ", but it may have changed asynchonously");
		}
	}

	private boolean burnItemDown0(Level<?, ?> level, Coord c, boolean writeAsap) {
		if (level == null)
			return false;
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAttribute(FloorAttribute.ITEM)) {
				final Item item = floor.getItem();
				floor.removeItem();
				final ILevelFovService fov = level.getFovService();
				if (fov.visibleByPlayersFOV(c)) {
					writeOrAddInfo(game.getMessages().theWhatBurns(c, item), writeAsap);
					if (writeAsap)
						/*
						 * We're asynchronous, we need to update the screen in case this is happening
						 * after prePlayerTurn.
						 */
						game.putMapsForPlayersOnScreen();
				}
				return true;
			} else if (floor.hasAttribute(FloorAttribute.TRAP))
				throw Utils.newImplementMeISE("trap");
			else
				return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void burnParchmentDown(Level<?, ?> parchmentLevel, Coord c, boolean writeAsap) {
		if (parchmentLevel == null) {
			assert false;
			return;
		}
		final IMapCell mc = parchmentLevel.getMapCellAt(c);
		if (mc == null) {
			assert false;
			return;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			Global.infoLog(Tags.GAME,
					"I was supposed to burn a parchment down at " + c + " in level "
							+ parchmentLevel.getIdentifier()
							+ ", but there isn't a wall here. It's likely okay if the level changed recently.");
			return;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case TEXT_NOTE:
				final TextNote tn = (TextNote) wall;
				final boolean done = tn.setUnreadable(UnreadableExplanation.BURNT, false);
				if (done && parchmentLevel.getFovService().visibleByPlayersFOV(c))
					writeOrAddInfo(game.getMessages().theWhatBurns(c, tn), writeAsap);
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
				Global.infoLog(Tags.GAME,
						"I was supposed to burn a parchment down at " + c + " in level "
								+ parchmentLevel.getIdentifier() + ", but there's this wall: " + wall.getWallKind()
								+ " here. It's likely okay if the level changed recently.");
				return;
			}
			throw Exceptions.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void addPInfo(String info) {
		if (info == null)
			return;

		ensurePInfos();
		final IMessages msgs = game.getMessages();
		pinfos.add(new PositionedColoredString<IColor>(msgs.getWhere(), info, msgs.getColor()));
		msgs.clearData();
	}

	private void ensureInfos() {
		if (infos == null)
			infos = Lists.newArrayList();
	}

	private void ensurePInfos() {
		if (pinfos == null)
			pinfos = Lists.newArrayList();
	}

}
