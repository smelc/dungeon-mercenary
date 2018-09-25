package com.hgames.core;

import com.badlogic.gdx.Input.Keys;
import com.hgames.lib.Arrays;

import squidpony.squidgrid.Direction;

/**
 * How to interpret key. This class is partial, it is completed in UI-dependent
 * projects.
 * 
 * @author smelC
 */
public class KeysInterpretation implements IKeysInterpretation {

	private static final char[] SHORTCUTS_EXPLORE = { 'x' };
	private static final char[] SHORTCUTS_CAST = { 'c' };
	private static final char[] SHORTCUTS_DROP = { 'd' };
	private static final char[] SHORTCUTS_INVENTORY = { 'i' };
	private static final char[] SHORTCUTS_QUAFF = { 'q' };
	private static final char[] SHORTCUTS_THROW = { 't' };
	private static final char[] SHORTCUTS_OMINISCIENCE = { 'o' };
	private static final char[] SHORTCUTS_WAIT = { 'z', '.' };

	public KeysInterpretation() {
		/* Nothing to do */
	}

	@Override
	public char[] getShortcuts(Action s) {
		switch (s) {
		case GO_IN_DESCRIPTION_MODE:
			return SHORTCUTS_EXPLORE;
		case TOGGLE_CAST_PANEL:
			return SHORTCUTS_CAST;
		case TOGGLE_DROP_PANEL:
			return SHORTCUTS_DROP;
		case TOGGLE_INVENTORY_PANEL:
			return SHORTCUTS_INVENTORY;
		case TOGGLE_QUAFF_PANEL:
			return SHORTCUTS_QUAFF;
		case TOGGLE_THROW_PANEL:
			return SHORTCUTS_THROW;
		case TOGGLE_OMNISCIENCE:
			return SHORTCUTS_OMINISCIENCE;
		case WAIT:
			return SHORTCUTS_WAIT;
		}
		throw Utils.newUnmatchedISE(s);
	}

	@Override
	public /* @Nullable */ Action getAction(char c) {
		for (Action action : Action.values()) {
			if (Arrays.contains(getShortcuts(action), c))
				return action;
		}
		return null;
	}

	@Override
	public String getFullScreenString() {
		// Must be consistent with isFullScreen
		return "F11";
	}

	@Override
	public boolean isEscape(char c) {
		return c == '';
	}

	@Override
	public boolean isBackSpace(char c) {
		return c == '';
	}

	@Override
	public boolean isHelp(char c) {
		return c == '?';
	}

	@Override
	public boolean isFullScreen(int keycode) {
		// Must be consistent with getFullScreenString
		return keycode == Keys.F11;
	}

	@Override
	public Direction getDirection(char c) {
		switch (c) {
		case 'j':
		case 'J':
			return Direction.DOWN;
		case 'k':
		case 'K':
			return Direction.UP;
		case 'h':
		case 'H':
			return Direction.LEFT;
		case 'l':
		case 'L':
			return Direction.RIGHT;
		case 'b':
		case 'B':
			return Direction.DOWN_LEFT;
		case 'n':
		case 'N':
			return Direction.DOWN_RIGHT;
		case 'u':
		case 'U':
			return Direction.UP_RIGHT;
		case 'y':
		case 'Y':
			return Direction.UP_LEFT;
		case 'z':
		case 'Z':
			return Direction.NONE;
		default:
			return null;
		}
	}

	@Override
	public/* @Nullable */Boolean isOffset(char c) {
		if (c == '-')
			return Boolean.FALSE;
		else if (c == '+')
			return Boolean.TRUE;
		else
			return null;
	}

	@Override
	public boolean isExplore(char c) {
		return getAction(c) == Action.GO_IN_DESCRIPTION_MODE;
	}

	@Override
	public boolean isCommand(char c) {
		return c == getCommand();
	}

	@Override
	public char getCommand() {
		return ':'; // vim style
	}
}
