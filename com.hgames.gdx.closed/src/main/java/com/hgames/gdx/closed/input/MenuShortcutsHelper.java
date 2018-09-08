package com.hgames.gdx.closed.input;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.mutprimitive.MutableBoolean;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class MenuShortcutsHelper {

	public /* @Nullable */ Color focusedFontColor;

	// Having null is not equivalent to having white
	// when resetting colors of button becoming not focused in TextMenu
	public /* @Nullable */ Color fontColor;
	/**
	 * A map from indexes of buttons (as
	 * {@link #contributeShortcut(IColoredString, int)}'s second argument) to the
	 * shortcut that should be used (if in
	 * {@link #contributeShortcut(IColoredString, int)}'s first argument), or null.
	 */
	public /* @Nullable */ Map<Integer, Character> predefinedShortcuts;
	/**
	 * The color to use to highlight shortcuts of buttons. Or {@code null} to
	 * disable shortcuts.
	 */
	public /* @Nullable */ Color shortcutCharacterColor;

	protected final boolean verticalMenu;

	private /* @Nullable */ Set<Integer> doNotBind;

	/** The index of the focused button or -1 if none */
	private int focusIndex = -1;

	/** A map from bound character to the bound button */
	private /* @Nullable */ Map<Character, Integer> shortcuts;

	/** The inverse of {@link #shortcuts} BUT values aren't lowercase. */
	private /* @Nullable */ Map<Integer, Character> stuctrohs;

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

	public static final boolean VIM_SHORTCUTS = true;

	/**
	 * Helper for a vertical menu.
	 * 
	 * @param nbb
	 *            The number of buttons
	 */
	public MenuShortcutsHelper(HColorCenter<Color> hcc) {
		this(hcc, true);
	}

	/**
	 * @param nbb
	 *            The number of buttons
	 * @param vertical
	 */
	public MenuShortcutsHelper(HColorCenter<Color> hcc, boolean vertical) {
		this.shortcutCharacterColor = hcc.getShortcutColor();
		this.focusedFontColor = hcc.getFocusColor();
		this.fontColor = hcc.getWhite();
		this.verticalMenu = vertical;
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

	public void addUnbindables(char... c) {
		if (c == null || c.length == 0)
			return;
		if (this.unbindable == null)
			this.unbindable = new HashSet<>();
		for (char foo : c)
			this.unbindable.add(Character.valueOf(foo));
	}

	public void addUnbindables(Iterable<Character> cs) {
		if (this.unbindable == null)
			this.unbindable = new HashSet<>();
		for (Character c : cs)
			this.unbindable.add(c);
	}

	/**
	 * @param text
	 * @param buttonIndex
	 *            The index of the button for which the text is being built.
	 */
	public void contributeShortcut(int nbb, IColoredString<Color> text, int buttonIndex) {
		assert 0 <= buttonIndex && buttonIndex < nbb;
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

		for (IColoredString.Bucket<Color> bucket : text) {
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

	public void contributeShortcuts(int nbb, List<? extends IColoredString<Color>> buttons) {
		final int sz = buttons.size();
		assert sz == nbb;
		for (int i = 0; i < sz; i++) {
			final IColoredString<Color> ics = buttons.get(i);
			contributeShortcut(nbb, ics, i);
		}
	}

	/**
	 * @param prev
	 *            Whether the previous index must be searched, or the next one.
	 * @return The index to use, or {@code -1} if not found.
	 */
	public int findFocusIndex(int nbb, boolean prev) {
		int current = focusIndex;
		if (current < 0 || nbb <= current)
			/* No current index */
			return -1;
		current = incrementIndex(nbb, current, prev);
		while (current != focusIndex && 0 <= current && current < nbb) {
			if (doNotBind == null || !doNotBind.contains(Integer.valueOf(current)))
				return current;
			current = incrementIndex(nbb, current, prev);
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
	public int findFocusIndex(int nbb, boolean prev, MutableBoolean cycle) {
		int current = focusIndex;
		if (current < 0)
			/* No current index */
			return -1;
		if (nbb <= current)
			/* No current index */
			return -1;
		current = incrementIndex(nbb, current, prev, cycle);
		while (current != focusIndex && 0 <= current && current < nbb) {
			if (doNotBind == null || !doNotBind.contains(Integer.valueOf(current)))
				return current;
			current = incrementIndex(nbb, current, prev, cycle);
		}
		return -1;
	}

	/**
	 * @param up
	 *            Whether the first index must be searched, or the last one.
	 * @return The index to use, or {@code -1} if not found.
	 */
	public int findFullMoveFocusIndex(int nbb, boolean up) {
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

	public /* @Nullable */ Integer getButtonIdx(Character selectedChar) {
		return shortcuts == null ? null : shortcuts.get(selectedChar);
	}

	public int getFocusedIdx() {
		return focusIndex;
	}

	/** @return {@link #stuctrohs} */
	public /* @Nullable */ Map<Integer, Character> getStuctrohs() {
		return stuctrohs;
	}

	public boolean isVertical() {
		return verticalMenu;
	}

	/**
	 * @param ics
	 *            Text set when building {@code this}
	 * @param buttonIndex
	 *            The index of {@code ics}' corresponding button in
	 *            {@link #buttons}.
	 * @return The text to display to screen.
	 */
	public IColoredString<Color> presentButton(IColoredString<Color> ics, int buttonIndex) {
		IColoredString<Color> result = ics;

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

	public boolean removeUnbindable(char c) {
		if (this.unbindable == null)
			return false;
		return this.unbindable.remove(Character.valueOf(Character.toLowerCase(c)));
	}

	/**
	 * @param nbb
	 *            The number of buttons if known
	 * @param idx
	 */
	public MenuShortcutsHelper setFocusedIndex(int nbb, int idx) {
		if ((nbb == -1) || (0 <= idx && idx < nbb))
			this.focusIndex = idx;
		else
			assert false;
		return this;
	}

	protected boolean canBeShortcut(char c, boolean checkUnbindable) {
		final char lc = Character.toLowerCase(c);
		if (checkUnbindable && unbindable != null && unbindable.contains(Character.valueOf(lc)))
			return false;
		if (VIM_SHORTCUTS && (verticalMenu && (c == 'k' || c == 'j') || (!verticalMenu && (c == 'h' || c == 'l'))))
			return false;
		return Character.isLetter(lc); // || Character.isDigit(lc);
	}

	/*
	 * This method handles that arrow keys (hence the button with focus) can loop
	 * through buttons.
	 */
	private int incrementIndex(int nbb, int i, boolean prev) {
		if (prev)
			return i == 0 ? nbb - 1 : i - 1;
		else
			return i == nbb - 1 ? 0 : i + 1;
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
	private int incrementIndex(int nbb, int i, boolean prev, MutableBoolean cycle) {
		if (prev) {
			if (i == 0) {
				cycle.b |= true;
				return nbb - 1;
			} else
				return i - 1;
		} else {
			if (i == nbb - 1) {
				cycle.b |= true;
				return 0;
			} else
				return i + 1;
		}
	}

}
