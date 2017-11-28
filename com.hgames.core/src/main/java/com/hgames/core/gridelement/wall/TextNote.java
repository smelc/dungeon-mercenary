package com.hgames.core.gridelement.wall;

import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.IQuest.QuestKind;
import com.hgames.core.monster.IGuardable;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.generation.map.DungeonSymbol;

/**
 * @author smelC
 */
public final class TextNote extends IMapCell.Wall {

	private final TextNoteAppearance appearance;
	private final TextNoteKind tnk;
	private /* @Nullable */ UnreadableExplanation uexpl;

	private static final long serialVersionUID = 1278833474596343017L;

	public TextNote(TextNoteAppearance appearance, TextNoteKind tnk, UnreadableExplanation uexpl) {
		this.appearance = appearance;
		this.tnk = tnk;
		this.uexpl = uexpl;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return this;
	}

	@Override
	public /* @Nullable */ IGuardable getGuardable() {
		return null;
	}

	@Override
	public void increaseBloodSpatter() {
		if (uexpl == null)
			uexpl = UnreadableExplanation.COVERED_WITH_BLOOD;
	}

	@Override
	public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.TEXT_NOTE;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.TEXT_NOTE;
	}

	@Override
	public WallKind getWallKind() {
		return WallKind.TEXT_NOTE;
	}

	@Override
	public char getSymbol() {
		switch (appearance) {
		case APPEARANCE1:
			return Constants.NOTE1;
		case APPEARANCE2:
			return Constants.NOTE2;
		}
		throw Exceptions.newUnmatchedISE(appearance);
	}

	public TextNoteKind getTextNodeKind() {
		return tnk;
	}

	public /* @Nullable */ UnreadableExplanation getUnreadable() {
		return uexpl;
	}

	public boolean isReadable() {
		return uexpl == null;
	}

	public void setUnreadable(UnreadableExplanation uexpl) {
		this.uexpl = uexpl;
	}

	/** @author smelC */
	public static enum TextNoteAppearance {
		APPEARANCE1, APPEARANCE2,
	}

	/** @author smelC */
	public static enum TextNoteKind {
		/** Kind for {@link QuestKind#PETRIFIED_ALLY} */
		PETRIFIED_UNICORN_ALLY,
		/** Another kind for {@link QuestKind#PETRIFIED_ALLY} */
		PETRIFIED_FAIRY_ALLY,
	}

	/**
	 * Why a {@link TextNote} cannot be read.
	 * 
	 * @author smelC
	 */
	public static enum UnreadableExplanation {
		BURNT, /* FIXME CH Show me with a color */ COVERED_WITH_BLOOD, WET
	}
}
