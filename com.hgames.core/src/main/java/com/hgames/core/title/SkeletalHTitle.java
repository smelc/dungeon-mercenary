package com.hgames.core.title;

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

}
