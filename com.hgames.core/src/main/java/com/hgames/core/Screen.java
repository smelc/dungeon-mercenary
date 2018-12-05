package com.hgames.core;

import com.hgames.core.color.HColorCenter;
import com.hgames.core.input.IKeysInterpretation;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.Language;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.sound.SoundKind;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IMarkup;
import squidpony.squidmath.IRNG;

/**
 * Stuff that screens provide, that are visible from the core plugin
 * 
 * @author smelC
 *
 * @param <I>
 * @param <T>
 */
public interface Screen<I extends ILevelIdentifier, T> {

	public IMessages buildMessages(Language language);

	public HColorCenter<T> getColorCenter();

	public IKeysInterpretation getKeys();

	public IMessages getMessages();

	public IMarkup<T> getMarkup();

	public IPlatformHandler getPlatformHandler();

	public HTitle<I> getTitle();

	/** @return The ID of the sound or -1 if volume is 0 or -2 if not found */
	public long playSound(String identifier);

	public long playSoundKind(IRNG detail, SoundKind skind);
}
