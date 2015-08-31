package com.hgames.shared.messages;

/**
 * @author Clément Hurlin
 */
public class EnglishMessages implements IMessages {

	protected static final String[] bumpedIntoWall = { "Ouch this wall is thick",
			"Let's not try breaking stone with my forehead" };

	public EnglishMessages() {

	}

	@Override
	public String cannotGoGeneric() {
		return "You cannot go to this location";
	}

	@Override
	public String[] bumpIntoWall() {
		return bumpedIntoWall;
	}

}
