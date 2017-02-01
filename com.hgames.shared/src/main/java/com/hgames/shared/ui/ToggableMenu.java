package com.hgames.shared.ui;

import com.hgames.shared.IKeysInterpretation;
import com.hgames.shared.Utils;

/**
 * @author smelC
 */
public enum ToggableMenu {
	CAST, DROP, INVENTORY, THROW;

	public IKeysInterpretation.Action toAction() {
		switch (this) {
		case CAST:
			return IKeysInterpretation.Action.TOGGLE_CAST_PANEL;
		case DROP:
			return IKeysInterpretation.Action.TOGGLE_DROP_PANEL;
		case INVENTORY:
			return IKeysInterpretation.Action.TOGGLE_INVENTORY_PANEL;
		case THROW:
			return IKeysInterpretation.Action.TOGGLE_THROW_PANEL;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
