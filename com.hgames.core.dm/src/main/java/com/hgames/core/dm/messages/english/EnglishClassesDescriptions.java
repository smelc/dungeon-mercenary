package com.hgames.core.dm.messages.english;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.IColor;
import com.hgames.core.dm.messages.HelpSkeleton;
import com.hgames.core.dm.messages.IClassesDescriptions;
import com.hgames.core.dm.player.Class;

import squidpony.panel.IColoredString;

public class EnglishClassesDescriptions implements IClassesDescriptions {

	EnglishClassesDescriptions() {

	}

	@Override
	public String introductionTitle() {
		return "Choose your class below";
	}

	@Override
	public String introductionText() {
		final StringBuilder result = new StringBuilder();
		result.append(
				"In Dungeon Mercenary, choosing a class gives you specific starting equipment. Use that to test a particular combination of items! Or if you prefer to let fate decide for you, select class 'Optimist'…");
		return result.toString();
	}

	@Override
	public String name(Class clazz, boolean plural) {
		String result = null;
		switch (clazz) {
		case ASSASSIN:
			result = "Assassin";
			break;
		case BARBARIAN:
			result = "Barbarian";
			break;
		case CONJUROR_OF_CHEAP_TRICKS:
			return "Conjuror" + (plural ? "s" : "") + " of cheap tricks";
		case ELEMENTS_CONJUROR:
			result = "Elements conjuror";
			break;
		case FILTH_ASSASSIN:
			result = "Filth assasin";
			break;
		case FILTH_MAGE:
			result = "Filth mage";
			break;
		case KNIGHT:
			result = "Knight";
			break;
		case OCCASIONAL_NECROMANCER:
			result = "Occasional necromancer";
			break;
		case OPTIMIST:
			result = "Optimist";
			break;
		case PALADIN:
			result = "Paladin";
			break;
		case PRIEST:
			result = "Priest";
			break;
		case PURIST_NECROMANCER:
			result = "Purist necromancer";
			break;
		case SLAYER:
			result = "Slayer";
			break;
		case SOUTHERN_KNIGHT:
			result = "Southern knight";
			break;
		case TOURIST:
			result = "Tourist";
			break;
		}
		if (result == null)
			throw Utils.newUnmatchedISE(clazz);
		return plural ? (result + "s") : result;
	}

	@Override
	public IColoredString<IColor> describe(Class clazz) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		result.append(name(clazz, true), null);
		result.append(" ", null);
		switch (clazz) {
		case ASSASSIN:
			result.append(
					"are specialists at instantly killing their enemies, thanks to their deadly enchanted daggers, and the daggers' special attacks (",
					null);
			result.append("Alt", HelpSkeleton.MODIFIER_COLOR);
			result.append(" + move).", null);
			break;
		case BARBARIAN:
			result.append("excel at pulverizing and massacring every race and species.", null);
			break;
		case CONJUROR_OF_CHEAP_TRICKS:
			result.append(
					"try to avoid combat by all means. They excel at staying alive no matter what's thrown at them.",
					null);
			break;
		case ELEMENTS_CONJUROR:
			result.append(
					"are versed in two elements: fire and lighting. Their strategy is straightforward: burn everything down.",
					null);
			break;
		case FILTH_ASSASSIN:
			result.append(
					"are specialists at making their enemies suffer a slow but irreversible death. If they stay alive long enough to master their technique, they become immensily powerful.",
					null);
			break;
		case FILTH_MAGE:
			result.append(
					"are specialists at making their enemies suffer a slow but irreversible death, without even taking the risk of melee combat! Legendary filth mages caused plagues in the past.",
					null);
			break;
		case KNIGHT:
			break;
		case OCCASIONAL_NECROMANCER:
			break;
		case OPTIMIST:
			result.append("don't worry, they are confident they'll find loot early in the dungeon.", null);
			break;
		case PALADIN:
			break;
		case PRIEST:
			break;
		case PURIST_NECROMANCER:
			break;
		case SLAYER:
			break;
		case SOUTHERN_KNIGHT:
			break;
		case TOURIST:
			result.append(
					"are badly equipped for surviving in a dungeon. They just bring the most basic equipment.",
					null);
			break;
		}
		return result;
	}

	@Override
	public String startWithTheFollowingEquipment(Class clazz) {
		return "They start with the following equipment";
	}

}
