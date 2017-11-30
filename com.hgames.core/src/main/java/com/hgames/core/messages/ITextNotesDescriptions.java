package com.hgames.core.messages;

import java.util.List;

import com.hgames.core.gridelement.wall.TextNote.TextNoteKind;
import com.hgames.core.gridelement.wall.TextNote.TextNoteType;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;

/**
 * Description of {@link TextNoteKind}.
 * 
 * @author smelC
 */
public interface ITextNotesDescriptions {

	public List<IColoredString<IColor>> describe(TextNoteType tnp);

}
