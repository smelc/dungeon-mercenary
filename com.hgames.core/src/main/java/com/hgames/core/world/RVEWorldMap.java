package com.hgames.core.world;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.messages.IMessages;
import com.hgames.core.persistent.RVEWorldSave;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.core.title.TitleKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.set.Sets;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class RVEWorldMap extends WorldMap<RVELevelIdentifier> {

	/** An acceleration structure */
	private final Map<Coord, RVEDungeonKind> coord2Dungeon;
	private final IMessages msgs;
	private final RVEWorldSave save;

	private RVEWorldMap(HTitle<RVELevelIdentifier> title, IMessages msgs, int width, int height, WorldSave wsave,
			RVEWorldSave rvesave, Set<Coord> allowedPath, WorldMapUIService<RVELevelIdentifier> ui,
			Map<Coord, RVEDungeonKind> coord2Dungeon) {
		super(title, width, height, wsave, allowedPath, ui);
		assert title.getKind() == TitleKind.RVE;
		this.msgs = msgs;
		this.coord2Dungeon = coord2Dungeon;
		this.save = rvesave;
	}

	@Override
	public WorldTile getAdditionalFG(int x, int y) {
		final RVEDungeonKind dkind = coord2Dungeon.get(Coord.get(x, y));
		return dkind == null ? null : toTile(dkind, save.isVanquished(dkind));
	}

	@Override
	public boolean tryMove(Direction dir, boolean dry) {
		final boolean result = super.tryMove(dir, /* always dry test first */ true);
		if (result) {
			/* dry: because if !dry the move has been done already (superclass) */
			final Coord dest = bottomUpTranslate(getPov(), dir);
			final RVEDungeonKind dungeon = coord2Dungeon.get(dest);
			if (dungeon != null && !save.isVanquished(dungeon)) {
				if (Global.DEMO && (dungeon == RVEDungeonKind.UNDEAD_EASY || dungeon == RVEDungeonKind.GOBLINS)) {
					/* End of the demo */
					final IColoredString<IColor> text = IColoredString.Impl.create();
					text.append("You've reached the demo's end!\n\nCheck out ");
					// new ImmutableIColor(26, 13, 171)); Coloring breaks wrapping :-(
					text.append("https://hgames.itch.io/rogue-vs-evil", null);
					text.append(" for updates.");
					final Runnable atOK = new Runnable() {
						@Override
						public void run() {
							/* Self close */
							ui.closeAnyPanel();
						}};
					ui.openOKPanel(text, atOK);
				} else {
					/* Open confirmation dialog */
					final IColoredString<? extends IColor> text = IColoredString.Impl
							.<IColor>create(msgs.enterTheDungeonQuestion());
					ui.openYesNoPanel(text, atYes(dungeon.toStartingLevel()), atNo());
				}
			} else {
				if (!dry)
					/* Caller requested !dry, honoring it */
					super.tryMove(dir, false);
			}
		} /* else no point trying not dry */
		return result;
	}

	@Override
	protected Coord getPathStart() {
		return staticGetPathStart();
	}

	private Runnable atNo() {
		return new Runnable() {
			@Override
			public void run() {
				ui.closeAnyPanel();
			}
		};
	}

	private Runnable atYes(final RVELevelIdentifier levelID) {
		return new Runnable() {
			@Override
			public void run() {
				ui.enterDungeon(levelID);
			}
		};
	}

	public static RVEWorldMap create(HTitle<RVELevelIdentifier> title, IMessages msgs, int width, int height,
			WorldSave wsave, WorldMapUIService<RVELevelIdentifier> ui) {
		final Map<Coord, RVEDungeonKind> coord2Dungeon = new HashMap<Coord, RVEDungeonKind>();
		for (RVEDungeonKind dk : RVEDungeonKind.values()) {
			final Coord coord = toCoord(dk);
			if (coord != null)
				coord2Dungeon.put(coord, dk);
		}
		final RVEWorldSave rvesave;
		assert title.getKind() == TitleKind.RVE;
		if (wsave.gameSpecific == null) {
			rvesave = new RVEWorldSave();
			wsave.gameSpecific = rvesave;
		} else
			rvesave = (RVEWorldSave) wsave.gameSpecific;
		return new RVEWorldMap(title, msgs, width, height, wsave, rvesave, buildAllowedPath(coord2Dungeon, rvesave), ui,
				coord2Dungeon);
	}

	/**
	 * @param dungeon
	 * @return the coordinate of {@code dungeon} or null if not yet placed (should
	 *         not happen in production)
	 */
	protected static /* @Nullable */ Coord toCoord(RVEDungeonKind dungeon) {
		switch (dungeon) {
		case EVIL:
			return Coord.get(12, 16);
		case GOBLINS:
			return Coord.get(11, 7);
		case KOBOLDS:
			return Coord.get(10, 5);
		case OGRES_N_TROLLS:
			return Coord.get(10, 14);
		case ORCS:
			return Coord.get(11, 10);
		case RATS:
			return Coord.get(9, 3);
		case UNDEAD_EASY:
			return Coord.get(7, 8);
		case UNDEAD_HARD:
			return Coord.get(7, 14);
		}
		throw Exceptions.newUnmatchedISE(dungeon);
	}

	private static Set<Coord> buildAllowedPath(Map<Coord, RVEDungeonKind> coord2Dungeon, RVEWorldSave rvesave) {
		final Set<Coord> result = Sets.newHashSet();
		Coord now = staticGetPathStart();
		result.add(now);
		/* World map is bottom up (contrary to SquidLib) */
		now = translateAndAdd(now, Direction.UP, result);
		now = translateAndAdd(now, Direction.UP, result);
		now = translateAndAdd(now, Direction.UP, result);
		/* At a crossroad. First castle: rats */
		assert coord2Dungeon.get(now).equals(RVEDungeonKind.RATS);
		if (!rvesave.isVanquished(RVEDungeonKind.RATS))
			return result;
		/* Left path */
		now = translateAndAdd(now, Direction.LEFT, result);
		/* Right path */
		now = translateAndAdd(toCoord(RVEDungeonKind.RATS), Direction.RIGHT, result);
		now = translateAndAdd(now, Direction.UP, result);
		now = translateAndAdd(now, Direction.UP, result);
		assert coord2Dungeon.get(now).equals(RVEDungeonKind.KOBOLDS);
		if (rvesave.isVanquished(RVEDungeonKind.KOBOLDS)) {
			// To the left
			now = translateAndAdd(now, Direction.LEFT, result);
			now = translateAndAdd(now, Direction.UP, result);
			now = translateAndAdd(now, Direction.UP, result);
			/* At the crossroad between church and goblins castle */
			final Coord crossroad = now;
			/* To the left of the crossroad */
			now = translateAndAdd(now, Direction.LEFT, result);
			now = translateAndAdd(now, Direction.LEFT, result);
			now = translateAndAdd(now, Direction.UP, result);
			result.add(now);
			assert coord2Dungeon.get(now).equals(RVEDungeonKind.UNDEAD_EASY);
			/* To the right of the crossroad */
			now = translateAndAdd(crossroad, Direction.RIGHT, result);
			now = translateAndAdd(now, Direction.RIGHT, result);
			assert coord2Dungeon.get(now).equals(RVEDungeonKind.GOBLINS);
			// To the right
			now = toCoord(RVEDungeonKind.KOBOLDS);
			now = translateAndAdd(now, Direction.RIGHT, result);
			now = translateAndAdd(now, Direction.UP, result);
			now = translateAndAdd(now, Direction.UP, result);
		}
		if (rvesave.isVanquished(RVEDungeonKind.GOBLINS)) {
			/* Upwards to the orcs */
			now = toCoord(RVEDungeonKind.GOBLINS);
			now = translateAndAdd(now, Direction.UP, result);
			now = translateAndAdd(now, Direction.UP, result);
			now = translateAndAdd(now, Direction.UP, result);
			assert coord2Dungeon.get(now).equals(RVEDungeonKind.ORCS);
		}
		if (rvesave.isVanquished(RVEDungeonKind.ORCS)) {
			/* Upwards to the ogres'n'trolls */
			now = toCoord(RVEDungeonKind.ORCS);
			now = translateAndAdd(now, Direction.UP, result);
			now = translateAndAdd(now, Direction.UP, result);
			now = translateAndAdd(now, Direction.LEFT, result);
			now = translateAndAdd(now, Direction.UP, result);
			now = translateAndAdd(now, Direction.UP, result);
			assert coord2Dungeon.get(now).equals(RVEDungeonKind.OGRES_N_TROLLS);
		}
		if (rvesave.isVanquished(RVEDungeonKind.OGRES_N_TROLLS)) {
			/* Left to the undeads hard */
			now = toCoord(RVEDungeonKind.OGRES_N_TROLLS);
			now = translateAndAdd(now, Direction.LEFT, result);
			now = translateAndAdd(now, Direction.LEFT, result);
			now = translateAndAdd(now, Direction.LEFT, result);
			assert coord2Dungeon.get(now).equals(RVEDungeonKind.UNDEAD_HARD);
			/* Right to the evil's castle */
			now = toCoord(RVEDungeonKind.OGRES_N_TROLLS);
			now = translateAndAdd(now, Direction.RIGHT, result);
			now = translateAndAdd(now, Direction.RIGHT, result);
			now = translateAndAdd(now, Direction.UP, result);
			now = translateAndAdd(now, Direction.UP, result);
			assert coord2Dungeon.get(now).equals(RVEDungeonKind.EVIL);
		}
		return result;
	}

	private static Coord staticGetPathStart() {
		return Coord.get(9, 0);
	}

	private static Coord translateAndAdd(Coord c, Direction dir, Set<Coord> acc) {
		final Coord result = bottomUpTranslate(c, dir);
		acc.add(result);
		return result;
	}

	private static /* @Nullable */ WorldTile toTile(RVEDungeonKind dungeon, boolean vanquished) {
		switch (dungeon) {
		case EVIL:
			return vanquished ? WorldTile.DUNGEON_EVIL_VANQUISHED : WorldTile.DUNGEON_EVIL;
		case GOBLINS:
			return vanquished ? WorldTile.DUNGEON_GOBLINS_VANQUISHED : WorldTile.DUNGEON_GOBLINS;
		case KOBOLDS:
			return vanquished ? WorldTile.DUNGEON_KOBOLDS_VANQUISHED : WorldTile.DUNGEON_KOBOLDS;
		case OGRES_N_TROLLS:
			return vanquished ? WorldTile.DUNGEON_OGRES_N_TROLLS_VANQUISHED : WorldTile.DUNGEON_OGRES_N_TROLLS;
		case ORCS:
			return vanquished ? WorldTile.DUNGEON_ORCS_VANQUISHED : WorldTile.DUNGEON_ORCS;
		case RATS:
			return vanquished ? WorldTile.DUNGEON_RATS_VANQUISHED : WorldTile.DUNGEON_RATS;
		case UNDEAD_EASY:
			return vanquished ? WorldTile.DUNGEON_UNDEAD_EASY_VANQUISHED : WorldTile.DUNGEON_UNDEAD_EASY;
		case UNDEAD_HARD:
			return vanquished ? WorldTile.DUNGEON_UNDEAD_HARD_VANQUISHED : WorldTile.DUNGEON_UNDEAD_HARD;
		}
		throw Exceptions.newUnmatchedISE(dungeon);
	}
}
