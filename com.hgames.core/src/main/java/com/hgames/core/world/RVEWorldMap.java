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

	private final RVEWorldSave save;

	public RVEWorldMap(HTitle<?> title, int width, int height, WorldSave wsave) {
		super(title, width, height, wsave);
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
		final boolean result = super.tryMove(dir, dry);
		if (result)
			System.out.println("Can go to " + getPov().translate(dir));
		return result;
	}

	protected Coord toCoord(RVEDungeonKind dungeon) {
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
