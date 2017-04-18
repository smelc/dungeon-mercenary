package com.hgames.core.dm;

import squidpony.squidgrid.Direction;

/**
 * How to interpret key. This class is partial, it is completed in UI-dependent
 * projects.
 * 
 * @author smelC
 */
public class KeysInterpretation implements IKeysInterpretation {

	public KeysInterpretation() {
		/* Nothing to do */
	}

	@Override
	public char getShortcut(Action s) {
		switch (s) {
		case GO_IN_DESCRIPTION_MODE:
			return getExplore();
		case TOGGLE_CAST_PANEL:
			return 'c';
		case TOGGLE_DROP_PANEL:
			return 'd';
		case TOGGLE_INVENTORY_PANEL:
			return 'i';
		case TOGGLE_QUAFF_PANEL:
			return 'q';
		case TOGGLE_THROW_PANEL:
			return 't';
		case TOGGLE_OMNISCIENCE:
			return 'o';
		case WAIT:
			return 'z';
		}
		throw Utils.newUnmatchedISE(s);
	}

	@Override
	public /* @Nullable */ Action getAction(char c) {
		for (Action action : Action.values()) {
			if (getShortcut(action) == c)
				return action;
		}
		return null;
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
		default:
			return null;
		}
	}

	@Override
	public/* @Nullable */Boolean isOffset(char c) {
		if (c == '-')
			return false;
		else if (c == '+')
			return true;
		else
			return null;
	}

	@Override
	public boolean isExplore(char c) {
		return c == getExplore();
	}

	@Override
	public boolean isCommand(char c) {
		return c == getCommand();
	}

	@Override
	public char getCommand() {
		return ':'; // vim style
	}

	protected char getExplore() {
		return 'x';
	}
}
