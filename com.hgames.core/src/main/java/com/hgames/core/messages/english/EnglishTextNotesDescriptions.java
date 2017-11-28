package com.hgames.core.messages.english;

import java.util.List;

import com.hgames.core.gridelement.wall.TextNote.TextNoteKind;
import com.hgames.core.messages.ITextNotesDescriptions;
import com.hgames.lib.color.IColor;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishTextNotesDescriptions implements ITextNotesDescriptions {

	EnglishTextNotesDescriptions() {

	}

	@Override
	public List<IColoredString<IColor>> describe(TextNoteKind tnk) {
		final ColoredStringList<IColor> result = ColoredStringList.<IColor>create();
		switch (tnk) {
		case PETRIFIED_FAIRY_ALLY:
		case PETRIFIED_UNICORN_ALLY:
			result.addText("I battled this petrifying mage to death. He initially sneaked up on my ");
			result.addText(". I've got him, but I cannot find my ");
			result.addText(" anymore.");
			break;

		}
		return result;
	}

}
