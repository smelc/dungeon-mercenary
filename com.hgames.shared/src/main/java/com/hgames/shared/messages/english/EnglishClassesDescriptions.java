package com.hgames.shared.messages.english;

import com.hgames.shared.color.IColor;
import com.hgames.shared.messages.IClassesDescriptions;
import com.hgames.shared.player.Class;

import squidpony.panel.IColoredString;

public class EnglishClassesDescriptions implements IClassesDescriptions {

	EnglishClassesDescriptions() {

	}

	@Override
	public IColoredString<IColor> describe(Class clazz) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		result.append(clazz.name(), null);
		return result;
	}

}
