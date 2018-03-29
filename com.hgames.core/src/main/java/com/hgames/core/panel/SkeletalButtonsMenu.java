package com.hgames.core.panel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.mutprimitive.MutableBoolean;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of color
 */
public class SkeletalButtonsMenu<T> {

	/**
	 * The color to use to paint the background (outside buttons). Or {@code null}
	 * to disable background coloring.
	 */
	public /* @Nullable */ T bgColor;

	/**
	 * The border to show around each button, in number of pixels. Do not set a
	 * negative value.
	 */
	public float buttonBorder;

	/**
	 * The color to use to paint the background of the inside of buttons, or
	 * {@code null} to disable painting.
	 */
	public /* @Nullable */ T insideButtonBGColor;

	/**
	 * The color for the margin around buttons, or {@code null} to disable painting.
	 */
	public /* @Nullable */ T buttonsBorderColor;

	/**
	 * The color to use to highlight shortcuts of buttons. Or {@code null} to
	 * disable shortcuts.
	 */
	public /* @Nullable */ T shortcutCharacterColor;

	/**
	 * The color of the focused/default element, i.e. the element selected if the
	 * player presses Enter.
	 */
	public /* @Nullable */ T focusColor;

	/**
	 * The index of the button with focus now. Or anything negative to disable it.
	 */
	public int focusIndex = -1;

	/**
	 * Indexes of buttons that should not receive a shortcut, neither click events.
	 * Ignored if {@link #shortcutCharacterColor} is {@code null}.
	 */
	public /* @Nullable */ Set<Integer> doNotBind;

	/**
	 * If non-{@code null}, {@code this} will avoid characters in this set to bind
	 * keyboard presses to buttons. Note that this class already rules out
	 * characters that aren't {@link Character#isLetter(char)}, so you don't need it
	 * to fill this set with characters such as '#', '/', etc; but you need to put
	 * 'é', 'à', etc. if you want to rule out "complex" letters.
	 * 
	 * <p>
	 * Doesn't apply to {@link #predefinedShortcuts}, that uses this {@link Set} to
	 * book its slots.
	 * </p>
	 */
	private /* @Nullable */ Set<Character> unbindable;

	public float paddingWhenScrolling = 8;

	/**
	 * The number of spaces added to the left and right of text. Must be
	 * {@code >= 0}.
	 */
	public int xspacePadding = 2;

	/** Whether to use 'vim' shortcuts (h/j). */
	public boolean vimShortcuts = true;

	/**
	 * The shortcuts to select the buttons. Keys are the shortcuts (always in
	 * lowercase) while values are indexes of actors. Or {@code null} if shortcuts
	 * are disabled.
	 */
	public /* @Nullable */ Map<Character, Integer> shortcuts;

	/** The inverse of {@link #shortcuts} BUT values aren't lowercase. */
	private /* @Nullable */ Map<Integer, Character> stuctrohs;

	/**
	 * A map from indexes of buttons (as
	 * {@link #contributeShortcut(IColoredString, int)}'s second argument) to the
	 * shortcut that should be used (if in
	 * {@link #contributeShortcut(IColoredString, int)}'s first argument), or null.
	 */
	public /* @Nullable */ Map<Integer, Character> predefinedShortcuts;

	public boolean verticalMenu = true;

	protected List<IColoredString<T>> buttons;

	public final /* @Nullable */ IMarkup<T> markup;

	public SkeletalButtonsMenu(/* @Nullable */ IMarkup<T> markup) {
		this.buttons = new ArrayList<>();
		this.markup = markup;
	}

	public void addDoNotBind(int idx) {
		if (this.doNotBind == null)
			this.doNotBind = new HashSet<>();
		this.doNotBind.add(Integer.valueOf(idx));
	}

	/**
	 * @param buttonIndex
	 *            The index of the concerned button
	 * @param shortcut
	 *            The shortcut to assign to this button
	 */
	public void addPredefinedShortcut(Integer buttonIndex, Character shortcut) {
		if (predefinedShortcuts == null)
			predefinedShortcuts = new HashMap<Integer, Character>();
		final Character normalized = Character.valueOf(Character.toLowerCase(shortcut.charValue()));
		final Character inThere = predefinedShortcuts.put(buttonIndex, normalized);
		if (inThere != null && !inThere.equals(normalized)) {
			System.err.println(
					"Changing shortcut assigned to button #" + buttonIndex + ": " + inThere + "->" + normalized);
			removeUnbindable(inThere.charValue());
		}
		// So that another entry won't use it
		addUnbindable(normalized.charValue());
	}

	public void addUnbindable(char c) {
		if (this.unbindable == null)
			this.unbindable = new HashSet<>();
		this.unbindable.add(Character.valueOf(Character.toLowerCase(c)));
	}

	public void addUnbindable(char[] cs) {
		if (cs == null || cs.length == 0)
			return;
		if (this.unbindable == null)
			this.unbindable = new HashSet<>();
		for (char c : cs)
			this.unbindable.add(Character.valueOf(Character.toLowerCase(c)));
	}

	public boolean removeUnbindable(char c) {
		if (this.unbindable == null)
			return false;
		return this.unbindable.remove(Character.valueOf(Character.toLowerCase(c)));
	}

	/** This method contributes shortcuts */
	public void setButtons(List<IColoredString<T>> text) {
		final int sz = text == null ? 0 : text.size();
		if (sz == 0)
			return;

		String xpadding = "";
		if (0 <= xspacePadding) {
			for (int i = 0; i < xspacePadding; i++)
				xpadding += " ";
		}

		final boolean padding = 0 < xpadding.length();

		for (int i = 0; i < sz; i++) {
			final IColoredString<T> ics = text.get(i);
			final IColoredString<T> toAdd;
			if (padding) {
				final IColoredString<T> buf = IColoredString.Impl.create();
				buf.append(xpadding, null);
				buf.append(ics);
				buf.append(xpadding, null);
				toAdd = buf;
			} else
				toAdd = ics;
			buttons.add(toAdd);
		}

		final int bound = buttons.size();

		for (int i = 0; i < bound; i++) {
			final IColoredString<T> button = buttons.get(i);
			contributeShortcut(button, i);
		}
	}

	/**
	 * @param ics
	 * @return The text obtained after applying {@link #markup}.
	 */
	public String applyMarkup(IColoredString<T> ics) {
		return markup == null ? ics.toString() : ics.presentWithMarkup(markup);
	}

	public List<IColoredString<T>> getButtons() {
		return buttons;
	}

	/**
	 * @param prev
	 *            Whether the previous index must be searched, or the next one.
	 * @return The index to use, or {@code -1} if not found.
	 */
	public int findFocusIndex(boolean prev) {
		int current = focusIndex;
		final int nbb = buttons.size();
		if (current < 0 || nbb <= current)
			/* No current index */
			return -1;
		current = incrementIndex(current, prev);
		while (current != focusIndex && 0 <= current && current < nbb) {
			if (doNotBind == null || !doNotBind.contains(Integer.valueOf(current)))
				return current;
			current = incrementIndex(current, prev);
		}
		return -1;
	}

	/**
	 * @param prev
	 *            Whether the previous index must be searched, or the next one.
	 * @param cycle
	 *            Where to record if the returned index was found by cycling over
	 *            the list of buttons.
	 * @return The index to use, or {@code -1} if not found.
	 */
	public int findFocusIndex(boolean prev, MutableBoolean cycle) {
		int current = focusIndex;
		if (current < 0)
			/* No current index */
			return -1;
		final int nbb = buttons.size();
		if (nbb <= current)
			/* No current index */
			return -1;
		current = incrementIndex(current, prev, cycle);
		while (current != focusIndex && 0 <= current && current < nbb) {
			if (doNotBind == null || !doNotBind.contains(Integer.valueOf(current)))
				return current;
			current = incrementIndex(current, prev, cycle);
		}
		return -1;
	}

	/**
	 * @param up
	 *            Whether the first index must be searched, or the last one.
	 * @return The index to use, or {@code -1} if not found.
	 */
	public int findFullMoveFocusIndex(boolean up) {
		final int nbb = buttons.size();
		if (nbb == 0)
			return -1;
		int current = up ? 0 : nbb - 1;
		final int inc = up ? 1 : -1;
		while (0 <= current && current < nbb) {
			if (doNotBind == null || !doNotBind.contains(Integer.valueOf(current)))
				return current;
			current += inc;
		}
		return -1;
	}

	/**
	 * @param ics
	 *            Text set when building {@code this}
	 * @param buttonIndex
	 *            The index of {@code ics}' corresponding button in
	 *            {@link #buttons}.
	 * @return The text to display to screen.
	 */
	public IColoredString<T> presentButton(IColoredString<T> ics, int buttonIndex, boolean considerFocus) {
		final IColoredString<T> in;
		if (considerFocus && buttonIndex == focusIndex && focusColor != null) {
			/* Set focus color */
			in = IColoredString.Impl.create(ics.toString(), focusColor);
		} else
			in = ics;

		IColoredString<T> result = in;

		if (shortcuts != null && shortcuts.values().contains(Integer.valueOf(buttonIndex))
				&& shortcutCharacterColor != null) {
			/* This button has a shortcut, let's show it with a color */
			final Character character = stuctrohs.get(Integer.valueOf(buttonIndex));
			final int index = ics.toString().indexOf(character.charValue());
			assert 0 <= index : "Character '" + character + "' not found in " + ics.toString();
			if (0 <= index) {
				/* Make a defensive copy */
				result = IColoredString.Impl.clone(result);
				result = Utils.setColorAt(result, index, shortcutCharacterColor);
			}
			/* else should not happen */
		}

		return result;
	}

	/**
	 * @param ics
	 *            Text set when building {@code this}
	 * @param buttonIndex
	 *            The index of {@code ics}' corresponding button in
	 *            {@link #buttons}.
	 * @return The text to display to screen.
	 */
	public String presentButtonWithMarkup(IColoredString<T> ics, int buttonIndex, boolean considerFocus) {
		return applyMarkup(presentButton(ics, buttonIndex, considerFocus));
	}

	protected boolean canBeShortcut(char c, boolean checkUnbindable) {
		final char lc = Character.toLowerCase(c);
		if (checkUnbindable && unbindable != null && unbindable.contains(Character.valueOf(lc)))
			return false;
		if (vimShortcuts && (verticalMenu && (c == 'k' || c == 'j') || (!verticalMenu && (c == 'h' || c == 'l'))))
			return false;
		return Character.isLetter(lc); // || Character.isDigit(lc);
	}

	/**
	 * @param text
	 * @param buttonIndex
	 *            The index of the button for which the text is being built.
	 */
	protected void contributeShortcut(IColoredString<T> text, int buttonIndex) {
		assert 0 <= buttonIndex && buttonIndex < buttons.size();
		if (shortcutCharacterColor == null || (doNotBind != null && doNotBind.contains(Integer.valueOf(buttonIndex))))
			/*
			 * Shortcuts are disabled or no shortcut should be put on this button
			 */
			return;

		if (shortcuts == null) {
			shortcuts = new HashMap<>();
			assert stuctrohs == null;
			stuctrohs = new HashMap<>();
		}
		if (stuctrohs != null && stuctrohs.containsKey(Integer.valueOf(buttonIndex)))
			/* Done already */
			return;

		final Set<Character> boundAlready = shortcuts.keySet();

		if (predefinedShortcuts != null && predefinedShortcuts.containsKey(Integer.valueOf(buttonIndex))) {
			final char root = predefinedShortcuts.get(Integer.valueOf(buttonIndex)).charValue();
			final char low = Character.toLowerCase(root);
			final char up = Character.toUpperCase(root);
			final String string = text.toString();
			final int lowIndex = string.indexOf(low);
			final boolean goodLow = canBeShortcut(low, false) && 0 <= lowIndex;
			final int upIndex = string.indexOf(up);
			final boolean goodUp = canBeShortcut(up, false) && 0 <= upIndex;
			if (goodLow || goodUp) {
				/* Can do */
				final char appearing = goodLow && goodUp ? (lowIndex < upIndex ? low : up) : goodLow ? low : up;
				// This map requires the lowercase character
				shortcuts.put(Character.valueOf(low), Integer.valueOf(buttonIndex));
				// This map requires the character that actually appears
				stuctrohs.put(Integer.valueOf(buttonIndex), Character.valueOf(appearing));
				Global.infoLog(Tags.INPUT,
						"Binding predefined shortcut: " + appearing + " to button at index " + buttonIndex);
				return;
			}
		}

		for (IColoredString.Bucket<T> bucket : text) {
			final String s = bucket.getText();
			final int len = s.length();
			for (int i = 0; i < len; i++) {
				final char root = s.charAt(i);
				final char char_ = Character.toLowerCase(root);
				if (boundAlready.contains(Character.valueOf(char_)))
					continue;
				if (!canBeShortcut(char_, true))
					continue;
				/* Can do */
				shortcuts.put(Character.valueOf(char_), Integer.valueOf(buttonIndex));
				stuctrohs.put(Integer.valueOf(buttonIndex), Character.valueOf(root));
				return;
			}
		}

		/* Could not be bound */
	}

	/*
	 * This method handles that arrow keys (hence the button with focus) can loop
	 * through buttons.
	 */
	private int incrementIndex(int i, boolean prev) {
		if (prev)
			return i == 0 ? buttons.size() - 1 : i - 1;
		else
			return i == buttons.size() - 1 ? 0 : i + 1;
	}

	/**
	 * @param cycle
	 *            Where to record if the returned index was found by cycling over
	 *            the list of buttons.
	 */
	/*
	 * This method handles that arrow keys (hence the button with focus) can loop
	 * through buttons.
	 */
	private int incrementIndex(int i, boolean prev, MutableBoolean cycle) {
		if (prev) {
			if (i == 0) {
				cycle.b |= true;
				return buttons.size() - 1;
			} else
				return i - 1;
		} else {
			if (i == buttons.size() - 1) {
				cycle.b |= true;
				return 0;
			} else
				return i + 1;
		}
	}
}
