package com.hgames.core.title;

import com.hgames.core.Global;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.title.SkeletalTitle;

/**
 * @author smelC
 */
public abstract class SkeletalHTitle<I extends ILevelIdentifier> extends SkeletalTitle<I> implements HTitle<I> {

	@Override
	public final boolean showsInfoPanel() {
		return !useBriefMessages();
	}

	@Override
	public final boolean stackItemsInInventoryBar() {
		return false;
	}

	@Override
	public final boolean useClasses() {
		// Because classes descriptions is unavailable in BriefMessages
		return !useBriefMessages();
	}

	@Override
	public boolean showItemCharacter() {
		return !Global.PIXELS;
	}

	@Override
	public final boolean showsInventoryBar() {
		return !showsPermanentInventoryPanel();
	}

	@Override
	public final boolean showsPermanentInventoryPanel() {
		return !Global.PIXELS;
	}

	@Override
	public final boolean useBriefMessages() {
		return Global.PIXELS;
	}

	@Override
	public final boolean useRust() {
		return !Global.PIXELS;
	}

	@Override
	public final boolean useVerticalStatusPanel() {
		return Global.PIXELS;
	}

}
