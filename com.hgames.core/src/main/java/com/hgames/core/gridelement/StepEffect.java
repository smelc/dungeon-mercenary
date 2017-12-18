package com.hgames.core.gridelement;

import java.io.Serializable;
import java.util.Collection;
import java.util.Iterator;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.Effects;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.FloorTerrain.Kind;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.IQuest;
import com.hgames.core.level.Level;
import com.hgames.core.lighting.FOV;
import com.hgames.core.lighting.FOVCell;
import com.hgames.core.lighting.HLightSource;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.TotemKind;
import com.hgames.core.scheduling.RaiseEngravedMonsterEvent;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.DungeonSymbol;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * What happens when someone steps on a cell.
 * 
 * @author smelC
 */
public final class StepEffect<T> implements Serializable, IEventHandler<T> {

	protected final Level<T> level;

	protected boolean onWaterBefore;
	protected boolean onShallowWaterBefore;
	protected boolean onRedCarpetBefore;

	private static final long serialVersionUID = 2004741343557672601L;

	public StepEffect(Level<T> level) {
		this.level = level;
	}

	@Override
	public void fiddle(Game<T> game, Level<T> __, Coord src, Fiddled fiddled, Coord dest) {
		/* Nothing to do */
	}

	@Override
	public void preMove(IGame<T> game, IAnimate ae, Coord cdest) {
		final boolean player = ae.isPlayer();
		requestPossibleColorLightsUpdate(game, ae);
		if (!player)
			return;

		final IMapCell[][] map = level.grid.map;

		{
			final Coord cnow = ae.toCoord();
			assert player;
			final IMapCell.ChasmOrFloor now = (IMapCell.ChasmOrFloor) map[cnow.x][cnow.y];
			final FloorTerrain nlop = now.getLiquidOrPlant();
			onShallowWaterBefore = nlop != null && nlop.kind == Kind.SHALLOW_WATER;
			onWaterBefore = nlop != null && nlop.kind == Kind.DEEP_WATER;
			onRedCarpetBefore = level.isRedCarpet(cnow.x, cnow.y);
		}

		final IMapCell sge = map[cdest.x][cdest.y];

		switch (sge.getMapCellKind()) {
		case WALL:
			/* Holds, because an element cannot be on a wall */
			assert false;
			return;
		case CHASM:
		case FLOOR:
			break;
		}
		final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
		final FloorTerrain lop = stack.getLiquidOrPlant();

		if (lop == null)
			return;

		switch (lop.kind) {
		case BENCH: {
			final IMessages msgs = game.getGlobal().messages;
			game.getMessageService().write(msgs.movingPastThisBenchIsSlow());
			return;
		}
		case GRASS:
		case HIGH_GRASS: {
			if (1 < ae.getLevel().depth)
				/* Not a noob: don't spam */
				return;

			final IMessages msgs = game.getGlobal().messages;
			final int i = lop.i;

			final int grassLevel;
			final boolean high = lop.kind == Kind.GRASS;
			if (high) {
				/* 'i' goes from 0 to 4 */
				if (0 <= i && i < 4)
					grassLevel = i;
				else if (i == 4)
					grassLevel = i - 1;
				else
					grassLevel = -1;
			} else {
				if (i == 0)
					grassLevel = 0;
				else if (1 <= i && i <= 3)
					grassLevel = 1;
				else if (4 <= i && i <= 6)
					grassLevel = 2;
				else if (7 <= i && i <= 9)
					grassLevel = 3;
				else
					grassLevel = -1;
			}
			if (0 == grassLevel)
				game.getMessageService().write(msgs.youStepOnGrass(high));
			else if (0 < grassLevel)
				game.getMessageService().write(msgs.someoneSteppedOnGrass(high, grassLevel - 1));
			return;
		}
		case GRAVAS: {
			final IMessages msgs = game.getGlobal().messages;
			game.getMessageService().write(msgs.youStepOnRubble());
			return;
		}
		case CHASM_NEIGHBOR:
		case LAVA:
		case MUD:
		case TOMB:
		case SHALLOW_WATER:
		case DEEP_WATER:
			return;
		}
		throw Utils.newUnmatchedISE(lop.kind);
	}

	@Override
	public void postPlacement(Game<T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		/* Recall that this isn't called when initially placing a monster in a level */

		requestPossibleColorLightsUpdate(game, ae);
		clearTotemConsequences(ae);
		updateTotemConsequences(cdest, ae);

		// FIXME CH Introduce methods

		final IMapCell[][] map = level.grid.map;
		final IMapCell sge = map[cdest.x][cdest.y];
		final boolean player = ae.isPlayer();
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor f = (IMapCell.Floor) sge;
			final FloorTerrain lop = f.getLiquidOrPlant();
			if (lop != null) {
				if (lop.kind == FloorTerrain.Kind.GRASS || lop.kind == FloorTerrain.Kind.HIGH_GRASS) {
					/* Handle walking on grass */
					if (player)
						game.getAchievementsCenter().recordAchievement(Achievement.PEASANT);
					final FloorTerrain[] all = lop.kind == FloorTerrain.Kind.GRASS ? FloorTerrain.GRASSES
							: FloorTerrain.HIGH_GRASSES;
					if (lop.i < all.length - 1)
						/* Increase */
						f.setStackTerrain(all[lop.i + 1]);
					else if (lop.i == all.length - 1 && lop.kind == FloorTerrain.Kind.HIGH_GRASS) {
						/* Turn high grass into grass */
						f.setStackTerrain(FloorTerrain.GRASSES[FloorTerrain.GRASSES.length - 1]);
						if (player) {
							game.getMessageService().write(game.getGlobal().messages.crunchFoliage());
							level.updateRawMap(cdest.x, cdest.y, DungeonSymbol.HIGH_GRASS);
						}
					}
				}
			}
			break;
		case CHASM:
			break;
		case WALL:
			/* Because cannot step on a wall */
			assert false;
			return;
		}
		final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;

		if (player) {
			final Coord aec = ae.toCoord();

			/* See if you can't wake up nearby monsters */
			final int width = map.length;
			final int height = width == 0 ? 0 : map[0].length;
			final Iterator<Coord> nearby = new SquidIterators.CenteredSquare(width, height, aec, 2);
			while (nearby.hasNext()) {
				final Coord next = nearby.next();
				assert DungeonUtility.inLevel(map, next);
				final IMapCell nearbySge = map[next.x][next.y];
				switch (nearbySge.getMapCellKind()) {
				case WALL:
					continue;
				case CHASM:
				case FLOOR:
					final IMapCell.ChasmOrFloor nearbyCell = (IMapCell.ChasmOrFloor) nearbySge;
					handlePossibleWaking(game, ae, nearbyCell.getWalker());
					continue;
				}
			}

			/* See if you can't wake up monsters engraved in cemetery */
			/*
			 * Monsters that can wake up are monsters close to you, if you're close to a
			 * tomb.
			 */
			if (adjacentToTomb(aec)) {
				for (Direction d : Direction.values()) {
					final Coord c = aec.translate(d);
					wakeUpMonsterEngravedInCemetery(game, level, c, false);
				}
			}
		}

		final FloorTerrain lop = stack.getLiquidOrPlant();

		if (lop == null) {
			if (player && !onRedCarpetBefore && level.isRedCarpet(cdest.x, cdest.y))
				game.getMessageService().write(game.getGlobal().messages.theFloorIsCoveredWithLuxuousCarpets());
		} else {
			switch (lop.kind) {
			case BENCH:
			case CHASM_NEIGHBOR:
			case GRASS:
			case HIGH_GRASS:
			case GRAVAS:
			case LAVA:
			case MUD:
			case TOMB:
				/*
				 * Waking up engraved monsters when walking close to a tomb is done above
				 */
				break;
			case SHALLOW_WATER:
				if (player && !onShallowWaterBefore)
					/*
					 * Not on shallow water before and on shallow water now
					 */
					game.getMessageService().write(game.getGlobal().messages.youreInWaterUntilTheKnees());
				break;
			case DEEP_WATER:
				if (player) {
					boolean hasMetallic = false;
					final RNG stable = game.getStableRNG();
					boolean rust = false;
					final IMessages msgs = game.getGlobal().messages;
					final IInventory inventory = ae.getInventory();
					for (Item item : inventory.getAll(false)) {
						if (!item.canRust())
							continue;
						assert item.isMetallic();
						/* 1/15 chance to get rusty */
						final IRunics runics = item.getRunics();
						if (runics != null && 0 < runics.getLevel(RunicKind.VANILLA) && stable.nextInt(15) == 0) {
							/*
							 * Correct cast, because the item has a vanilla runic.
							 */
							final ItemWithRunics iwr = (ItemWithRunics) item;
							final ItemWithRunics novel = iwr.addToRunicKindLevel(RunicKind.VANILLA, -1);
							inventory.replace(iwr, novel);
							rust |= true;
							if (player) {
								game.getMessageService().write(msgs.yourItemRusts(item), Colors.MESSAGES_REDISH);
							}
						}
					}

					if (!onWaterBefore) {
						/* Not on water before and on water now */
						/*
						 * If 'rust' is set, an item rusted already; no need to tell the warning
						 */
						game.getMessageService().write(msgs.youStartSwimming(hasMetallic && !rust));
					}
				}
				break;
			}
		}
	}

	@Override
	public void pickup(Game<T> game, Level<T> pickupLevel, IAnimate animate, Item pickedUp, Coord where) {
		/* Nothing done */
	}

	@Override
	public void removeAnimate(Game<T> game, IAnimate ae, boolean kill) {
		/*
		 * If you're tempted to do something here, look at Game::solveKill too.
		 */
		requestPossibleColorLightsUpdate(game, ae);
		clearTotemConsequences(ae);
	}

	@Override
	public boolean shouldBeRemoved() {
		return false;
	}

	private void handlePossibleWaking(IGame<?> game, IAnimate player, /* @Nullable */ IAnimate monster) {
		assert player.isPlayer();

		if (monster == null)
			/* Nothing to do */
			return;

		if (monster.isPlayer())
			/* Weird */
			return;

		Boolean wakesUp = null;

		final Coord pc = player.toCoord();

		final AI ais = monster.getAI();
		switch (ais.getState()) {
		case GUARDING:
		case HUNTING:
		case WANDERING:
			wakesUp = false;
			break;
		case SLEEPING:
			final Coord mc = monster.toCoord();
			final RNG stable = game.getStableRNG();
			if (pc.isAdjacent(mc))
				/* 50% chance */
				wakesUp = stable.nextBoolean();
			else
				/* 33 chance */
				wakesUp = stable.nextInt(3) == 0;
			break;
		}

		if (wakesUp == null)
			throw Utils.newUnmatchedISE(ais.getState());

		if (!wakesUp)
			/* Nothing to do */
			return;

		if (monster.getTeam() == Team.NEUTRAL)
			ais.setWandering(null);
		else
			ais.startHunting(player, true);
		game.getMessageService().write(game.getGlobal().messages.wakesUp(monster));
	}

	private boolean adjacentToTomb(Coord c) {
		for (Direction d : Direction.values()) {
			final Coord c_ = c.translate(d);
			if (!DungeonUtility.inLevel(level.grid.map, c_))
				continue;
			final IMapCell sge = level.grid.map[c_.x][c_.y];
			switch (sge.getMapCellKind()) {
			case FLOOR:
				final IMapCell.Floor stack = (IMapCell.Floor) sge;
				final FloorTerrain st = stack.getLiquidOrPlant();
				if (st != null && st.kind == Kind.TOMB)
					return true;
				continue;
			case CHASM:
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}
		return false;
	}

	private void requestPossibleColorLightsUpdate(IGame<?> game, IAnimate ae) {
		if (ae != null && ae.getLightColor() != null) {
			level.extras.colorLightingUpToDate &= false;
			/* Update color lighting */
			level.getFovService().updateLights(game.getGlobal().getPool());

			/* Update consequences of color lighting */
			clearAndUpdateTotemConsequences(game.getPlayerService().getPlayers(true));
			clearAndUpdateTotemConsequences(level.getMonsters());
		}
	}

	private void clearAndUpdateTotemConsequences(Collection<? extends IAnimate> aes) {
		if (aes.isEmpty())
			/* Avoid allocating the iterator */
			return;
		for (IAnimate ae : aes) {
			clearTotemConsequences(ae);
			updateTotemConsequences(ae.toCoord(), ae);
		}
	}

	private void clearTotemConsequences(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		if (attrs == null)
			/* Nothing to do */
			return;
		for (EffectKind kind : EffectKind.TOTEM_EFFECTS)
			attrs.removeEffect(kind);
	}

	/**
	 * Updates the effect of totems on {@code dest}, where {@code walker} goes.
	 * 
	 * @param dest
	 *            The cell where {@code walker} is going.
	 * @param walker
	 */
	private void updateTotemConsequences(Coord dest, IAnimate walker) {
		assert walker != null : "Useless call to updateTotemConsequences";

		final FOV<?> colorFOV = level.grid.getColorFOV();
		if (colorFOV == null) {
			assert false;
			return;
		}
		final FOVCell[][] fov = colorFOV.getFOV();
		if (fov == null)
			return;
		if (fov.length <= dest.x) {
			assert false;
			return;
		}
		final FOVCell[] ys = fov[dest.x];
		if (ys == null)
			return;
		if (ys.length <= dest.y) {
			assert false;
			return;
		}
		final FOVCell cell = ys[dest.y];
		if (cell == null)
			return;

		/* Source lighting up the cell where {@code walker} is going. */
		final HLightSource hsource = cell.getSource();
		if (hsource == null)
			return;

		switch (hsource.getLightSourceKind()) {
		case ANIMATE:
			final IAnimate source = (IAnimate) hsource;
			final MKind smk = source.getMonsterKind();
			switch (smk) {
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
				final TotemKind tk = smk.toTotemKind();
				final boolean positive = tk.isPositive();
				if (positive && source.getTeam().adversaries(walker.getTeam()))
					/* To be affected by a positive totem, you need to be in its team */
					return;
				if (!positive && source.getTeam().allies(walker.getTeam(), true))
					/* To be affected by a negative totem, you need to be its enemy */
					return;
				if (walker.getMonsterKind().toTotemKind() == smk.toTotemKind())
					/* A totem is unaffected by its own effect */
					return;
				switch (smk.toTotemKind()) {
				case FURY:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_FURY_EFFECT);
					return;
				case REGENERATION:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_REGENERATION_EFFECT);
					return;
				case SLOWNESS:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_SLOWNESS_EFFECT);
					return;
				case HASTE:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_HASTE_EFFECT);
					return;
				case TOUGHNESS:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_TOUGHNESS_EFFECT);
					return;
				}
				throw Exceptions.newUnmatchedISE(smk.toTotemKind());
			case BLACK_DRAGON:
			case BLACK_SPIDER:
			case BLUE_BABY_DRAGON:
			case BLUE_DRAGON:
			case CHAOS_DANCER:
			case CHAOS_DOG:
			case CHAOS_FAIRY:
			case DEATH_MAGE:
			case FAIRY:
			case GOBLIN:
			case GOBLIN_ARCHER:
			case GOBLIN_ASSASSIN:
			case GOBLIN_KING:
			case GOBLIN_LEADER:
			case GOBLIN_NECROMANCER:
			case GOBLIN_NINJA:
			case GOBLIN_QUEEN:
			case GOLD_DRAGON:
			case GREEN_BABY_DRAGON:
			case GREEN_DRAGON:
			case KNIGHT:
			case KOBOLD:
			case KOBOLD_WIZARD:
			case MOUNTAIN_TROLL:
			case MUD_GOLEM:
			case OGRE:
			case OGRE_SHAMAN:
			case ORC:
			case ORC_SHAMAN:
			case ORC_WITCH:
			case PINK_SPIDER:
			case PLAYER:
			case RAT:
			case RED_DRAGON:
			case SKELETON:
			case MOTHER_OF_SPIDERS:
			case SPIDER_EGG:
			case TROLL:
			case UNICORN:
			case URUK_HAI:
			case WHITE_GHOST:
			case WHITE_SPIDER:
			case YOUNG_VAMPIRE:
			case WOLF:
			case POISON_WORM:
				assert false : "Source of light on a totem-affecte cell isn't a totem: " + smk;
				return;
			}
			throw Exceptions.newUnmatchedISE(smk);
		}
		throw Exceptions.newUnmatchedISE(hsource.getLightSourceKind());
	}

	/**
	 * @param game
	 * @param level
	 * @param c
	 * @param dryRun
	 * @return Whether it was done, or if it can be done if {@code dryRun} is
	 *         {@code true}
	 */
	public static <T> boolean wakeUpMonsterEngravedInCemetery(Game<T> game, Level<T> level, Coord c, boolean dryRun) {
		final IMapCell sge = level.grid.map[c.x][c.y];
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) level.grid.map[c.x][c.y];
			final IAnimate below = stack.getBuried();
			if (below == null || below.isDead())
				return false;
			if (!IQuest.QuestUtil.canBeWokenUpInCemetery(below.getMonsterKind()))
				return false;
			if (!dryRun) {
				if (Global.EXTRA_DEBUG)
					Global.infoLog(Tags.GAME, "Enqueueing raise engraved monster event at " + c.x + "," + c.y);
				game.getScheduler().schedule(new RaiseEngravedMonsterEvent<T>(game, level, c));
			}
			return true;
		case CHASM:
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}
}
