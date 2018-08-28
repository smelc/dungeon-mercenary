package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.messages.Language;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * The screen to choose the language.
 * 
 * @author smelC
 */
@Deprecated
public class LanguageScreen<I extends ILevelIdentifier> extends AbstractMenuScreen<I> {

	public LanguageScreen(AbstractScreen.ScreenInput<I, Color> si) {
		super(si);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText() {
		/* Order is consistent with index in 'selectedButton' */
		final Language[] languages = Language.values();
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(languages.length);
		for (Language l : languages)
			result.add(IColoredString.Impl.<Color>create(msgs.language(l), null));
		return result;
	}

	@Override
	protected void selectedButton(int idx) {
		/* Index is consistent with order in 'buildButtonsText' */
		final Language l = Language.values()[idx];
		setMessages(l);
		final IPlatformDependent<I> ipd = getIPlatformDependent();
		HProperties prefs = ipd.getProperties();
		assert prefs != null;
		prefs.setProperty(HPropertiesKeys.PREFERRED_LANGUAGE, PlatformDependent.languageForStorage(l));
		ipd.writePreferences(prefs);
		/* Will go back to startup screen */
		LanguageScreen.this.dispose();
	}

	@Override
	protected void cancel() {
		/* Will go back to startup screen */
		LanguageScreen.this.dispose();
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		return new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new LanguageScreen<I>(toScreenInput());
	}

	@Override
	protected void interceptShortcutsHelper(List<IColoredString<Color>> buttons, MenuShortcutsHelper helper) {
		final HProperties prefs = getIPlatformDependent().getProperties();
		final Language now = PlatformDependent.getPreferredLanguage(prefs);
		final int nbb = buttons.size();

		int i = 0;
		for (Language l : Language.values()) {
			if (l == now) {
				helper.setFocusedIndex(nbb, i);
				break;
			}
			i++;
		}
	}

	@Override
	protected boolean showCancelInTip() {
		return true;
	}

	public static boolean shouldShowOptionScreen() {
		return 1 < Language.values().length;
	}
}
