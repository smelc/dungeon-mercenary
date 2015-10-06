package com.hgames.shared.messages;

import com.hgames.shared.Utils;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeapon.Kind;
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
		final int nbRunics = item.nbRunics();
		final String runics;
		if (nbRunics == 0)
			runics = "";
		else
			runics = String.format(" (%d runic%s)", nbRunics, nbRunics == 1 ? "" : "s");
		return String.format("%s pick up the %s%s on the rack", you ? "You" : name, getSimpleNoun(item),
				runics);
	}

	@Override
	public String inventoryIsFull() {
		return "Your inventory is full";
	}

	@Override
	public String some(Kind wkind) {
		final String end = present(wkind);
		if (end.isEmpty())
			return end;
		if (isVowel(end.charAt(0)))
			return "An " + end;
		else
			return "A " + end;
	}

	@Override
	public String some(int enchantLevel, Kind wkind) {
		return String.format("A %c%d %s", enchantLevel < 0 ? '-' : '+', Math.abs(enchantLevel),
				present(wkind));
	}

	@Override
	public String present(IWeapon.Kind wkind) {
		switch (wkind) {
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
		throw Utils.newUnmatchedISE(wkind);
	}

	@Override
	public String present(IRunic.Kind rkind) {
		switch (rkind) {
		case DRAGON_SLAYING:
			return "dragon slaying";
		case FORCE:
			return "force";
		case LIGHTNING:
			return "lighting";
		case ORC_N_GOBS_SLAYING:
			return "orc 'n gobs slaying";
		case PARALYSIS:
			return "paralysis";
		case POISON:
			return "poison";
		case QUIETUS:
			return "quietus";
		case TROLL_SLAYING:
			return "troll slaying";
		case UNDEAD_SLAYING:
			return "undead slaying";
		case VAMPIRISM:
			return "vampirism";
		case VANILLA:
			/* Should not be displayed */
			return "strength";
		}
		throw Utils.newUnmatchedISE(rkind);
	}

	@Override
	public String of(IRunic.Kind kind) {
		return "of " + present(kind);
	}

	private boolean isVowel(char c) {
		return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'y';
	}

	private String getSimpleNoun(Item item) {
		switch (item.getItemKind()) {
		case WEAPON:
			return present(((IWeapon) item).getWeaponKind());
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

}
