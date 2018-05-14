package com.hgames.core.title;

import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * A title whose list of levels is a sequence. This interface avoids useless
 * casts by avoiding to use concrete titles.
 * 
 * @author smelC
 *
 * @param <I>
 */
public interface LinearTitle<I extends ILevelIdentifier> {

	public I getNext(I levelID);

	public /* @Nullable */ I getPrevious(I levelID);

}
