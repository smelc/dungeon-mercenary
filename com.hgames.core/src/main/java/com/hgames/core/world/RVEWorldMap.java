package com.hgames.core.world;

import com.hgames.core.messages.IMessages;
import com.hgames.core.persistent.RVEWorldSave;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.core.title.TitleKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class RVEWorldMap extends WorldMap {

	private final IMessages msgs;
	private final RVEWorldSave save;
	private final WorldMapUIService<RVELevelIdentifier> ui;

	public RVEWorldMap(HTitle<?> title, IMessages msgs, int width, int height, WorldSave wsave,
			WorldMapUIService<RVELevelIdentifier> ui) {
		super(title, width, height, wsave);
		this.msgs = msgs;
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
		case UNDEAD_HARD:
			return null;
		}
		throw Exceptions.newUnmatchedISE(dungeon);
	}

	protected static /* @Nullable */ RVEDungeonKind toDungeon(Coord coord) {
		for (RVEDungeonKind kind : RVEDungeonKind.values()) {
			if (coord.equals(toCoord(kind)))
				return kind;
		}
		return null;
	}
}
