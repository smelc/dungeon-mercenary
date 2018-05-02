package com.hgames.core.title;

/**
 * The implementation of {@link Title} for Dungeon Mercenary.
 * 
 * @author smelC
 */
public class DMTitle implements Title {

	@Override
	public TitleKind getKind() {
		return TitleKind.DM;
	}

	@Override
	public String getName() {
		return "Dungeon Mercenary";
	}

	@Override
	public String getAcronym() {
		return "dm";
	}

}
