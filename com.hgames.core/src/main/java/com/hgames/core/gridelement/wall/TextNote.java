package com.hgames.core.gridelement.wall;

import java.io.Serializable;

import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.BurntColorProvider;
import com.hgames.core.color.IBloodSpatterColorProvider;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.color.WetColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.npc.NPCKind;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.monster.MKind;
import com.hgames.core.status.Burnable;
import com.hgames.core.status.BurntKind;
import com.hgames.core.status.WetKind;
import com.hgames.core.status.Wetable;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class TextNote extends IMapCell.Wall implements Burnable, Wetable {

	private final TextNoteAppearance appearance;

	private short bloodSpatter;
	private final TextNoteType tnp;
	private /* @Nullable */ UnreadableExplanation uexpl;

	private static final long serialVersionUID = 1278833474596343017L;

	private TextNote(TextNoteAppearance appearance, TextNoteType tnp, UnreadableExplanation uexpl) {
		this.appearance = appearance;
		this.tnp = tnp;
		this.uexpl = uexpl;
	}

	@Override
	public BurntKind getBurntKind() {
		return BurntKind.TEXT_NOTE;
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return toFGColorProvider();
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		if (uexpl == null)
			return FGColorProviderKind.TEXT_NOTE;
		else {
			switch (uexpl) {
			case BURNT:
				return FGColorProviderKind.BURNT;
			case COVERED_WITH_BLOOD:
				assert 0 < bloodSpatter;
				return FGColorProviderKind.BLOOD_SPATTER;
			case WET:
				return FGColorProviderKind.WET;
			}
			throw Exceptions.newUnmatchedISE(uexpl);
		}
	}

	@Override
	public /* @Nullable */ IGuardable getGuardable() {
		return null;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.TEXT_NOTE;
	}

	@Override
	public char getSymbol() {
		switch (appearance) {
		case APPEARANCE1:
			return Constants.NOTE1;
		case APPEARANCE2:
			return Constants.NOTE1;
		// Doesn't work :-(
		// return Constants.NOTE2;
		}
		throw Exceptions.newUnmatchedISE(appearance);
	}

	public TextNoteType getTextNodeType() {
		return tnp;
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		if (cdc.classic()) stack.push(getWallTile(), false);
		stack.push(Tile.TEXT_NOTE_0, cdc.awareImmobileAffected());
	}

	public /* @Nullable */ UnreadableExplanation getUnreadable() {
		return uexpl;
	}

	@Override
	public WallKind getWallKind() {
		return WallKind.TEXT_NOTE;
	}

	@Override
	public WetKind getWetKind() {
		return WetKind.TEXT_NOTE;
	}

	@Override
	public void increaseBloodSpatter() {
		if (uexpl == null)
			uexpl = UnreadableExplanation.COVERED_WITH_BLOOD;
		bloodSpatter = increaseBloodSpatter0(bloodSpatter);
	}

	public boolean isReadable() {
		return uexpl == null;
	}

	/**
	 * @param uexpl
	 *            The explanation to set.
	 * @param dry
	 * @return Whether something changed.
	 */
	public boolean setUnreadable(UnreadableExplanation uexpl, boolean dry) {
		assert uexpl != null;
		if (this.uexpl == null) {
			if (!dry)
				this.uexpl = uexpl;
			return true;
		} else
			return false;
	}

	@Override
	public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		if (uexpl == null)
			return this;
		else {
			switch (uexpl) {
			case BURNT:
				return BurntColorProvider.INSTANCE;
			case COVERED_WITH_BLOOD:
				assert 0 < bloodSpatter;
				final IBloodSpatterColorProvider bscp = IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
				bscp.setSource(FGColorProviderKind.TEXT_NOTE, this);
				return bscp;
			case WET:
				return WetColorProvider.INSTANCE;
			}
			throw Exceptions.newUnmatchedISE(uexpl);
		}
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

	@Override
	public String toString() {
		return tnp + "[" + appearance + "]" + (uexpl == null ? "" : "(" + uexpl + ")");
	}

	public static TextNote create(IRNG stable, TextNoteType tnp, UnreadableExplanation uexpl) {
		return new TextNote(stable.getRandomElement(TextNoteAppearance.values()), tnp, uexpl);
	}

	/**
	 * @author smelC
	 */
	public static final class EntombedNPCTextNote implements TextNoteType, Serializable {

		/** The kind of the petrified NPC */
		private final NPCKind npck;

		private static final long serialVersionUID = -5970043189157285930L;

		public EntombedNPCTextNote(NPCKind npck) {
			this.npck = npck;
		}

		public NPCKind getNPCKind() {
			return npck;
		}

		@Override
		public TextNoteKind getTNKind() {
			return TextNoteKind.ENTOMBED_NPC;
		}

	}

	/**
	 * @author smelC
	 */
	public static final class PetrifiedAllyTextNote implements TextNoteType, Serializable {

		/** The kind of the petrified ally */
		private final MKind mkind;

		private static final long serialVersionUID = 6948871290634952349L;

		public PetrifiedAllyTextNote(MKind mkind) {
			this.mkind = mkind;
		}

		/** @return The kind of petrified ally */
		public MKind getMKind() {
			return mkind;
		}

		@Override
		public final TextNoteKind getTNKind() {
			return TextNoteKind.PETRIFIED_ALLY;
		}

		@Override
		public String toString() {
			return getClass().getSimpleName() + "[" + mkind + "]";
		}

	}

	/** @author smelC */
	public static enum TextNoteAppearance {
		APPEARANCE1, APPEARANCE2,
	}

	/** @author smelC */
	public static enum TextNoteKind implements TextNoteType {
		/** Kind identifying {@link EntombedNPCTextNote} */
		ENTOMBED_NPC,
		/** Kind identifying no class */
		PACKED_SKELETONS_ROOM,
		/** Kind identifying {@link PetrifiedAllyTextNote} */
		PETRIFIED_ALLY,;

		@Override
		public TextNoteKind getTNKind() {
			/* Should only be used for instances identifying no class */
			return this;
		}
	}

	/**
	 * @author smelC
	 */
	public static interface TextNoteType {

		public TextNoteKind getTNKind();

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
