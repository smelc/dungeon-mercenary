package com.hgames.core.gridelement.wall;

import com.hgames.core.Global;
import com.hgames.core.InRightPartElement;
import com.hgames.core.Positioned;
import com.hgames.core.Utils;
import com.hgames.core.animations.ApparitionAnimation;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.monster.MKind;
import com.hgames.core.status.WetKind;
import com.hgames.core.status.Wetable;
import com.hgames.core.title.HTitle;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * The implementation of {@link Positioned} isn't totally necessary, but it's
 * good practice to maintain {@code animate}'s {@link Coord} so that spawners of
 * the animate don't have to do it.
 * 
 * @author smelC
 */
public final class Statue extends IMapCell.Wall implements Positioned, Wetable {

	/**
	 * The element that spawns when the statue cracks, or null if cracked already.
	 */
	private IAnimate animate;

	/**
	 * Whether this statue can crack when a player/ally steps close to it. All
	 * statues can crack nevertheless (negation potion).
	 */
	private final boolean canCrackEasily;

	private final StatueDescription desc;

	private static final long serialVersionUID = -6495322573598539784L;

	private Statue(IRNG stable, IAnimate cracker, boolean canCraskEasily) {
		this.desc = stable.getRandomElement(StatueDescription.values());
		assert cracker.getAI().getState() == AIState.WANDERING;
		if (cracker.isPlayer()) {
			assert false;
			Global.errLog(Tags.GENERATION,
					"Trying to create the statue of a player, this is forbidden. Pray for the best...");
		}
		this.animate = cracker;
		this.canCrackEasily = canCraskEasily;
	}

	public boolean canCrackEasily() {
		return canCrackEasily;
	}

	@Override
	public boolean ensureCoord(int x, int y) {
		return animate.ensureCoord(x, y);
	}

	/** @return The underlying animate. */
	public IAnimate getAnimate() {
		return animate;
	}

	/**
	 * @return The description of this statue. Also used for display in RVE.
	 */
	public StatueDescription getDescription() {
		return desc;
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return this;
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		// Makes the statue look white
		return FGColorProviderKind.VANILLA_WALL;
	}

	@Override
	public /* @Nullable */ IGuardable getGuardable() {
		return null;
	}

	public MKind getMKind() {
		return animate.getMonsterKind();
	}

	@Override
	public RightPartKind getRightPartKind() {
		return InRightPartElement.RightPartKind.STATUE;
	}

	@Override
	public char getSymbol() {
		return getMKind().getSymbol(); // Constants.STATUE;
	}

	@Override
	public IMapCell.Wall.WallKind getWallKind() {
		return IMapCell.Wall.WallKind.STATUE;
	}

	@Override
	public WetKind getWetKind() {
		return WetKind.STATUE;
	}

	@Override
	public int getX() {
		return animate.getX();
	}

	@Override
	public int getY() {
		return animate.getY();
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		final HTitle<?> title = stack.getTitle();
		final boolean classic = cdc.classic();
		switch (title.getKind()) {
		case DM:
			if (classic) stack.push(Tile.VANILLA_WALL, false);
			stack.push(Tile.STATUE_0, true);
			return;
		case RVE:
			if (classic) stack.push(Tile.FLOOR, false);
			final boolean awareAffected = cdc.awareImmobileAffected();
			if (desc == null) {
				assert false;
				stack.push(Tile.STATUE_0, awareAffected);
			} else {
				switch (desc) {
				case DESC1: stack.push(Tile.STATUE_0, awareAffected); break;
				case DESC2: stack.push(Tile.STATUE_1, awareAffected); break;
				case DESC3: stack.push(Tile.STATUE_2, awareAffected); break;
				}
			}
			return;
		}
		throw Utils.newUnmatchedTitle(title);
	}

	@Override
	public boolean setCoord(Coord c) {
		return animate.setCoord(c);
	}

	@Override
	public boolean setX(int x) {
		return animate.setX(x);
	}

	@Override
	public boolean setY(int y) {
		return animate.setY(y);
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return animate == null ? null : TelepathyTrigger.WALKER;
	}

	@Override
	public Coord toCoord() {
		return animate.toCoord();
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		// Always return the symbol, even if cdc.ignoreWalker holds
		// because a statue he's not moving. We're not leaking anything showing
		// the symbol under the fow.
		return getSymbol();
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

	@Override
	public String toString() {
		return animate.getMonsterKind() + " statue at " + animate.toCoord();
	}

	/**
	 * Makes the animate of a statue spawn. <b>The statue should be removed by the
	 * caller.</b>
	 * 
	 * @param game
	 * @param level
	 *            The level where the statue should be.
	 * @param statue
	 * @param where
	 *            Where the statue should be.
	 * @param apparitionMsg
	 *            The message to use, or {@code null} to use
	 *            {@link ApparitionAnimation}'s default.
	 */
	public static <I extends ILevelIdentifier, T> void crackStatue(Game<I, T> game, Level<I, T> level, Statue statue,
			Coord where,
			/* @Nullable */ String apparitionMsg) {
		final IAnimate animate = statue.getAnimate();
		if (animate == null || animate.isDead()) {
			assert animate != null : "Animate in statue shouldn't be null";
			/* Nothing to do */
			return;
		}
		{
			final boolean good = animate.ensureCoord(where.x, where.y);
			assert good : "Position of animate in statue was incorrect (expected: " + where + ")";
		}
		{
			final boolean good = animate.ensureLevel(level);
			assert good : "Level of animate in statue was incorrect (expected: " + level + ")";
		}
		final IAnimation apparition = ApparitionAnimation.create(game, level, animate, Colors.WHITE, apparitionMsg);
		game.getAnimationsPerformer().enqueueAnimation(apparition);
	}

	/**
	 * Please set this statue's coordinate asap. Builder for a statue that is
	 * associated to a {@link IEventHandler} that makes this statue crack when
	 * walking nearby.
	 * 
	 * @param stable
	 * @param animate
	 * @return A fresh statue.
	 */
	public static Statue createCrackingStatue(IRNG stable, IAnimate animate) {
		return new Statue(stable, animate, true);
	}

	/**
	 * Please set this statue's coordinate asap.
	 * 
	 * @param stable
	 * @param animate
	 * @return A fresh statue.
	 */
	public static Statue createStableStatue(IRNG stable, IAnimate animate) {
		return new Statue(stable, animate, false);
	}

	/**
	 * @param crackEasily
	 *            If true, this means that this statue that is associated to a
	 *            {@link IEventHandler} that makes this statue crack when walking
	 *            nearby.
	 */
	public static Statue createStatue(IRNG stable, IAnimate animate, boolean crackEasily) {
		return new Statue(stable, animate, crackEasily);
	}

	/**
	 * The various descriptions of statues.
	 * 
	 * @author smelC
	 */
	public static enum StatueDescription {
		DESC1, DESC2, DESC3;
	}
}
