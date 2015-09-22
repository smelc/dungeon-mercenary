package com.hgames.shared.messages;

/**
 * @author Clément Hurlin
 */
public class EnglishMessages implements IMessages {

	protected static final String[] bumpedIntoWall = { "The stone is cold", "This wall looks thick" };

	public EnglishMessages() {
		/* Nothing to do */
	}

	@Override
	public String getGoblin() {
		return "goblin";
	}

	@Override
	public String getGoblinLeader() {
		return "goblin leader";
	}

	@Override
	public String getGiantRat() {
		return "giant rat";
	}

	@Override
	public String getRat() {
		return "rat";
	}

	@Override
	public String getKobold() {
		return "kobold";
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
