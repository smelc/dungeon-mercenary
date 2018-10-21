package com.hgames.core.level.specialroom.wizardlibrary;

import com.hgames.core.level.IEventHandler.NopEventHandler;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
final class WizardLibraryRoomEventHandler<I extends ILevelIdentifier, T> extends NopEventHandler<I, T> {

	private static final long serialVersionUID = -6407397690214314540L;

	WizardLibraryRoomEventHandler() {
	}

	@Override
	public boolean shouldBeRemoved() {
		// TODO Auto-generated method stub
		return false;
	}

}
