package com.hgames.core.messages.english;

import java.util.List;

import com.hgames.core.gridelement.wall.TextNote.EntombedNPCTextNote;
import com.hgames.core.gridelement.wall.TextNote.PetrifiedAllyTextNote;
import com.hgames.core.gridelement.wall.TextNote.TextNoteType;
import com.hgames.core.messages.ITextNotesDescriptions;
import com.hgames.core.monster.MKind;
import com.hgames.lib.color.IColor;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class EnglishTextNotesDescriptions implements ITextNotesDescriptions {

	EnglishTextNotesDescriptions() {
	}

	@Override
	public List<IColoredString<IColor>> describe(TextNoteType tnp) {
		final ColoredStringList<IColor> result = ColoredStringList.<IColor>create();
		result.addText("The parchment reads as follows:");
		result.addEmptyLine();
		switch (tnp.getTNKind()) {
		case ENTOMBED_NPC:
			final EntombedNPCTextNote entn = (EntombedNPCTextNote) tnp;
			result.addText("Here lies ");
			switch (entn.getNPCKind()) {
			case DRUMRIL:
				result.addText(
						"Drumril the Dwarf, son of Krazum. He brought many monsters to the grave but ultimately met its maker while battling in this room.");
				break;
			case KOROF:
				result.addText(
						"Korof, the last chief of the Northern tribes. Last of its group, he fought until its dying breath; but this battle was beyond his prowess, no matter what a great warrior he was.");
				break;
			}
			result.addText(" This mausoleum holds the last weapon he wielded. May he rest in peace.");
			break;
		case PACKED_SKELETONS_ROOM:
			assert false;
			result.addText("Unexpected " + TextNoteType.class.getSimpleName() +
					" in " + getClass().getSimpleName() + ":" + tnp);
			break;
		case PETRIFIED_ALLY:
			final PetrifiedAllyTextNote patn = (PetrifiedAllyTextNote) tnp;
			final MKind mkind = patn.getMKind();
			result.addText("I battled this petrifying mage to death, after he initially sneaked up on my ");
			result.addText(EnglishMessages.staticPresentMonsterKind(mkind));
			result.addText(
					". After a raging battle, he ran out of spells and I finally finished him off; but I cannot find my ");
			result.addText(EnglishMessages.staticPresentMonsterKind(mkind));
			result.addText(" anymore…");
			break;
		}
		return result;
	}

}
