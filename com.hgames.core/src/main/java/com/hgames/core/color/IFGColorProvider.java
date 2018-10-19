package com.hgames.core.color;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Bookshelf;
import com.hgames.core.gridelement.wall.Chest;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.item.Item;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;

import squidpony.IColorCenter;

/**
 * How to determine the color of an object. Objects that implements this
 * interface guarantee that {@link IColorCenter} will handle them.
 * 
 * @author smelC
 */
public interface IFGColorProvider {

	/**
	 * This method is useful for big hierarchies of classes, when a subtype
	 * shouldn't be interpreted the same as its parent class color-wise. That's the
	 * case for example of {@link Bomb} that doesn't want to b interpreted as an
	 * {@link Item}. A subset of such required implementations is marked (FGCP).
	 * 
	 * @return The kind of {@code this} when interpreted as a color provider. It is
	 *         NOT always related to the type returned by
	 *         {@link #toFGColorProvider()} (it is related to when
	 *         {@link #toFGColorProvider()} returns {@code this}).
	 */
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind();

	/**
	 * @return The view of {@code this} that can be cast according to
	 *         {@link #getFGColorProviderKind()}. Can be {@code this} but can be
	 *         another object too.
	 */
	public Object toFGColorProvider();

	/**
	 * @author smelC
	 */
	public static enum FGColorProviderKind {
		/** The kind identifying {@link Altar}. */
		ALTAR,
		/** The kind identifying {@link IAnimate}. */
		ANIMATE,
		/** The kind identifying {@link BarrelKind}. */
		BARREL,
		/** The kind identifying {@link IBloodSpatterColorProvider}. */
		BLOOD_SPATTER,
		/** The kind identifying {@link Bomb}. */
		BOMB,
		/** The kind identifying {@link Bookshelf}. */
		BOOKSHELF,
		/** The kind identifying {@link BurntColorProvider}. */
		BURNT,
		/** The kind identifying {@link ChasmColorProvider} */
		CHASM,
		/** The kind identifying {@link Chest}. */
		CHEST,
		/** The kind identifying {@link IDoor}. */
		DOOR,
		/** The kind identifying {@link ForgeKind}. */
		FORGE,
		/** The kind identifying {@link FloorTerrain}. */
		LIQUID_OR_PLANT,
		/** The kind identifying {@code FireColorProvider}. */
		FIRE,
		/**
		 * A kind that doesn't identify a single class, but tells that colors must be
		 * the one of {@code Item}s.
		 */
		ITEM,
		/** The kind identifying {@link PoisonousAreaKind}. */
		POISONOUS,
		/** The kind identifying {@link com.hgames.core.item.potion.Potion}. */
		POTION,
		/** The kind identifying {@code Ring}. */
		RING,
		/** The kind identifying {@code IRunic}. */
		RUNIC,
		/** The kind identifying {@code ISpell}. */
		SPELL,
		/** The kind identifying {@link com.hgames.core.gridelement.wall.TextNode}. */
		TEXT_NOTE,
		/** The kind identifying {@code Torch}. */
		TORCH,
		/** The kind identifying {@link Trap} */
		TRAP,
		/**
		 * The kind identifying {@code Vanilla} AND OTHER CLASSES (to which
		 * {@link VanillaWall#getForegroundColor()} must be defaulted to 0.
		 */
		VANILLA_WALL,
		/** The kind identifying {@link WetColorProvider}. */
		WET,
	}
}
