package com.hgames.gdx.closed.input;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.hgames.core.mutprimitive.MutableBoolean;

/**
 * @author smelC
 */
public class MenuShortcutsHelper {

	/** The number of buttons */
	protected final int nbb;

	protected final boolean verticalMenu;

	/** A map from bound character to the bound button */
	private /* @Nullable */ Map<Character, Integer> charToButtonIndex;

	private /* @Nullable */ Set<Integer> doNotBind;

	/** The index of the focused button or -1 if none */
	private int focusIndex;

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
	 * @param nbb
	 *            The number of buttons
	 * @param verticalMenu
	 *            Whether this is a vertical menu
	 */
	public MenuShortcutsHelper(int nbb, boolean verticalMenu) {
		this.nbb = nbb;
		this.verticalMenu = verticalMenu;
		this.focusIndex = -1; /* No button focused by default */
	}

	public void addDoNotBind(int idx) {
		if (this.doNotBind == null)
			this.doNotBind = new HashSet<>();
		this.doNotBind.add(Integer.valueOf(idx));
	}

	/**
	 * @param prev
	 *            Whether the previous index must be searched, or the next one.
	 * @return The index to use, or {@code -1} if not found.
	 */
	public int findFocusIndex(boolean prev) {
		int current = focusIndex;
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
		return charToButtonIndex == null ? null : charToButtonIndex.get(selectedChar);
	}

	public int getFocusedIdx() {
		return focusIndex;
	}

	public int getNumberOfButtons() {
		return nbb;
	}

	public void setFocusedIndex(int idx) {
		if (0 <= idx && idx < nbb)
			this.focusIndex = idx;
		else
			assert false;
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
	private int incrementIndex(int i, boolean prev) {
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
	private int incrementIndex(int i, boolean prev, MutableBoolean cycle) {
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
