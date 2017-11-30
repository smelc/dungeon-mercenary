package com.hgames.core.messages.english;

import java.util.List;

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
