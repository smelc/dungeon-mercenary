package com.hgames.core.world;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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
	private final WorldMapUIService<RVELevelIdentifier> ui;

	private RVEWorldMap(HTitle<RVELevelIdentifier> title, IMessages msgs, int width, int height, WorldSave wsave,
			RVEWorldSave rvesave, Set<Coord> allowedPath, WorldMapUIService<RVELevelIdentifier> ui,
			Map<Coord, RVEDungeonKind> coord2Dungeon) {
		super(title, width, height, wsave, allowedPath);
		assert title.getKind() == TitleKind.RVE;
		this.msgs = msgs;
		this.ui = ui;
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
				/* Open confirmation dialog */
				final IColoredString<? extends IColor> text = IColoredString.Impl
						.<IColor>create(msgs.enterTheDungeonQuestion());
				ui.openYesNoPanel(text, atYes(dungeon.toStartingLevel()), atNo());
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
		case GNOLLS:
		case GOBLINS:
			return null;
		case KOBOLDS:
			return Coord.get(12, 4);
		case OGRES:
		case ORCS:
		case TROLLS:
			return null;
		case UNDEAD_EASY:
			return Coord.get(9, 8);
		case UNDEAD_HARD:
			return null;
		}
		throw Exceptions.newUnmatchedISE(dungeon);
	}

	private static Set<Coord> buildAllowedPath(Map<Coord, RVEDungeonKind> coord2Dungeon, RVEWorldSave rvesave) {
		final Set<Coord> result = Sets.newHashSet();
		Coord now = staticGetPathStart();
		result.add(now);
		/* World map is bottom up (contrary to SquidLib) */
		now = bottomUpTranslate(now, Direction.UP);
		result.add(now);
		now = bottomUpTranslate(now, Direction.UP);
		result.add(now);
		now = bottomUpTranslate(now, Direction.UP);
		result.add(now);
		/* At a crossroad */
		/* Left path */
		result.add(now.translate(Direction.LEFT));
		/* Right path */
		now = now.translate(Direction.RIGHT);
		result.add(now);
		now = bottomUpTranslate(now, Direction.UP);
		result.add(now); // The first castle: kobolds
		assert coord2Dungeon.get(now).equals(RVEDungeonKind.KOBOLDS);
		if (rvesave.isVanquished(RVEDungeonKind.KOBOLDS)) {
			now = bottomUpTranslate(now, Direction.UP);
			result.add(now);
			now = now.translate(Direction.LEFT);
			result.add(now);
			now = bottomUpTranslate(now, Direction.UP);
			result.add(now);
			now = bottomUpTranslate(now, Direction.UP);
			result.add(now);
			now = now.translate(Direction.LEFT);
			result.add(now);
			now = now.translate(Direction.LEFT);
			result.add(now); // UNDEAD_EASY castle
			now = bottomUpTranslate(now, Direction.UP);
			result.add(now);
			assert coord2Dungeon.get(now).equals(RVEDungeonKind.UNDEAD_EASY);
		}
		return result;
	}

	private static Coord staticGetPathStart() {
		return Coord.get(11, 0);
	}

	private static /* @Nullable */ WorldTile toTile(RVEDungeonKind dungeon, boolean vanquished) {
		switch (dungeon) {
		case EVIL:
		case GNOLLS:
		case GOBLINS:
			return null;
		case KOBOLDS:
			return vanquished ? WorldTile.DUNGEON_KOBOLDS_VANQUISHED : WorldTile.DUNGEON_KOBOLDS;
		case OGRES:
		case ORCS:
		case TROLLS:
			return null;
		case UNDEAD_EASY:
			return vanquished ? WorldTile.DUNGEON_UNDEAD_EASY_VANQUISHED : WorldTile.DUNGEON_UNDEAD_EASY;
		case UNDEAD_HARD:
			return null;
		}
		throw Exceptions.newUnmatchedISE(dungeon);
	}
}
