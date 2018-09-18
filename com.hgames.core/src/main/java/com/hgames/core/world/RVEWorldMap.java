package com.hgames.core.world;

import com.hgames.core.Utils;
import com.hgames.core.persistent.RVEWorldSave;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.TitleKind;
import com.hgames.lib.Exceptions;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class RVEWorldMap extends WorldMap {

	private final WorldMapUIService ui;
	private final RVEWorldSave save;

	public RVEWorldMap(HTitle<?> title, int width, int height, WorldSave wsave, WorldMapUIService ui) {
		super(title, width, height, wsave);
		this.ui = ui;
		assert title.getKind() == TitleKind.RVE;
		if (wsave.gameSpecific == null) {
			this.save = new RVEWorldSave();
			wsave.gameSpecific = this.save;
		} else
			this.save = (RVEWorldSave) wsave.gameSpecific;
		assert this.save != null;
	}

	@Override
	public boolean tryMove(Direction dir, boolean dry) {
		final boolean result = super.tryMove(dir, /* always dry test first */ true);
		if (result) {
			/* dry: because if !dry the move has been done already (superclass) */
			final Coord dest = translate(getPov(), dir);
			final RVEDungeonKind dungeon = toDungeon(dest);
			if (dungeon != null && !save.isVanquished(dungeon)) {
				/* Open confirmation dialog */
			} else {
				if (!dry)
					/* Caller requested !dry, honoring it */
					super.tryMove(dir, false);
			}
		} /* else no point trying not dry */
		return result;
	}

	protected static /* @Nullable */ RVEDungeonKind toDungeon(Coord coord) {
		for (RVEDungeonKind kind : RVEDungeonKind.values()) {
			if (coord.equals(toCoord(kind)))
				return kind;
		}
		return null;
	}

	protected static Coord toCoord(RVEDungeonKind dungeon) {
		switch (dungeon) {
		case EVIL:
		case GNOLLS:
		case GOBLINS:
			throw Utils.newImplementMeISE();
		case KOBOLDS:
			return Coord.get(12, 3);
		case OGRES:
		case ORCS:
		case TROLLS:
		case UNDEAD_HARD:
			throw Utils.newImplementMeISE();
		}
		throw Exceptions.newUnmatchedISE(dungeon);
	}
}
