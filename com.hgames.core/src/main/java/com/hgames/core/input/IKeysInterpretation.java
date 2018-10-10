package com.hgames.core.input;

import squidpony.squidgrid.Direction;

/**
 * Implementors should program against this interface instead of concrete,
 * UI-dependent classes. Implementors should use {@link KeysInterpretation} to
 * build their implementations.
 * 
 * @author smelC
 */
public interface IKeysInterpretation {

	public char[] getShortcuts(Action s);

	public /* @Nullable */ Action getAction(char c);

	public String getFullScreenString();

	public boolean isFullScreen(int keycode);

	public boolean isBackSpace(char c);

	public boolean isEscape(char c);

	public boolean isHelp(char c);

	/**
	 * @param c
	 * @return {@code true} if this is a request to increase the font's size,
	 *         {@code false} if it is a request to decrease the font's size, and
	 *         {@code null} otherwise.
	 */
	public Boolean isOffset(char c);

	/**
	 * @param c
	 *            A key typed.
	 * @return The direction corresponding to {@code c}, if any.
	 */
	public Direction getDirection(char c);

	public boolean isExplore(char c);

	public boolean isCommand(char c);

	public char getCommand();

	/**
	 * @author smelC
	 */
	public static enum Action {
		WAIT, TOGGLE_OMNISCIENCE, TOGGLE_CAST_PANEL, TOGGLE_DROP_PANEL, TOGGLE_INVENTORY_PANEL, TOGGLE_QUAFF_PANEL, TOGGLE_THROW_PANEL, GO_IN_DESCRIPTION_MODE;
	}
}
