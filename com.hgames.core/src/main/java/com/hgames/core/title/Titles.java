package com.hgames.core.title;

import com.hgames.rhogue.level.IntegerLevelIdentifier;

/**
 * @author smelC
 */
public class Titles {

	private static final HTitle<IntegerLevelIdentifier> DM = new DMTitle();

	public static /* @Nullable */ HTitle<?> getTitle(String acronym) {
		if (acronym.equals(DM.getAcronym()))
			return DM;
		throw new IllegalStateException("Title with acronym '" + acronym + "' cannot be found");
	}

}
