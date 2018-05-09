package com.hgames.core.title;

import com.hgames.rhogue.level.IntegerLevelIdentifier;

/**
 * @author smelC
 */
public class Titles {

	private static final Title<IntegerLevelIdentifier> DM = new DMTitle();

	public static /* @Nullable */ Title<?> getTitle(String acronym) {
		if (acronym.equals(DM.getAcronym()))
			return DM;
		throw new IllegalStateException("Title with acronym '" + acronym + "' cannot be found");
	}

}
