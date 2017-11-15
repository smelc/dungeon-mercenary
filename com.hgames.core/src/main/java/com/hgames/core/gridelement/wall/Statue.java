package com.hgames.core.gridelement.wall;

import com.hgames.core.InRightPartElement;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.monster.MKind;
import com.hgames.rhogue.generation.map.DungeonSymbol;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
// FIXME CH Check EnglishDescriptions when adding the craking state
public class Statue extends IMapCell.Wall {

	/**
	 * The statue's monster kind if not cracking statue, otherwise take it from
	 * {@link #cracker}.
	 */
	private final MKind mk;
	/**
	 * The element that spawns when the statue crasks, or null if not a cracking
	 * statue; or null if cracked already.
	 */
	private IAnimate cracker;

	private final StatueDescription desc;

	private static final long serialVersionUID = -6495322573598539784L;

	private Statue(RNG stable, /* @Nullable */ MKind mk, /* @Nullable */ IAnimate cracker) {
		this.desc = stable.getRandomElement(StatueDescription.values());
		assert !(mk == null && cracker == null);
		this.mk = mk;
		this.cracker = cracker;
	}

	public static Statue createNonCrackingStatue(RNG stable, MKind mk) {
		return new Statue(stable, mk, null);
	}

	public static Statue createCrackingStatue(RNG stable, IAnimate cracker) {
		return new Statue(stable, null, cracker);
	}

	public MKind getMKind() {
		return mk == null ? cracker.getMonsterKind() : mk;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		// Always return the symbol, even if cdc.ignoreWalker holds
		// because a statue he's not moving. We're not leaking anything showing
		// the symbol under the fow.
		return getSymbol();
	}

	@Override
	public /* @Nullable */ IGuardable getGuardable() {
		return null;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return cracker == null ? null : TelepathyTrigger.WALKER;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.VANILLA_WALL;
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return this;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return InRightPartElement.RightPartKind.STATUE;
	}

	@Override
	public IMapCell.Wall.WallKind getWallKind() {
		return IMapCell.Wall.WallKind.STATUE;
	}

	@Override
	public char getSymbol() {
		return Constants.STATUE;
	}

	/**
	 * @return The description of this statue.
	 */
	public StatueDescription getDescription() {
		return desc;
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
