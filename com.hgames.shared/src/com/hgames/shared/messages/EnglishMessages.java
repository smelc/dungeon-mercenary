package com.hgames.shared.messages;

import com.hgames.shared.Utils;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item;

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
	public String getBigRat() {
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

	@Override
	public String pickUpOnRack(boolean you, String name, Item item) {
		return String.format("%s pick up the %s on the rack", you ? "You" : name, getSimpleNoun(item));
	}

	private String getSimpleNoun(Item item) {
		switch (item.getItemKind()) {
		case WEAPON:
			final IWeapon w = (IWeapon) item;
			switch (w.getWeaponKind()) {
			case AXE:
				return "axe";
			case FALCHION:
				return "falchion";
			case GREAT_AXE:
				return "great axe";
			case HAMMER:
				return "hammer";
			case LONG_SWORD:
				return "long sword";
			case MONSTER_ONLY:
				return "weird monster weapon";
			case SWORD:
				return "sword";
			}
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

}
