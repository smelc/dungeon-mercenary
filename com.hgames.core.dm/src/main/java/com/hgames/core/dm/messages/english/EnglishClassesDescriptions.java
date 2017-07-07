package com.hgames.core.dm.messages.english;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.messages.HelpSkeleton;
import com.hgames.core.dm.messages.IClassesDescriptions;
import com.hgames.core.dm.player.Class;
import com.hgames.lib.GwtIncompatible;
import com.hgames.lib.color.IColor;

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
			return "Conjuror" + (plural ? "s" : "") + " of Cheap Tricks";
		case DRAGONIST:
			result = "Dragonist";
			break;
		case ELEMENTS_CONJUROR:
			result = "Elements Conjuror";
			break;
		case FILTH_ASSASSIN:
			result = "Filth Assassin";
			break;
		case FILTH_MAGE:
			result = "Filth Mage";
			break;
		case KNIGHT:
			result = "Knight";
			break;
		case UNDEAD_COMMANDER:
			result = "Undead Commander";
			break;
		case MAGE_WANNABE:
			result = "Mage Wannabe";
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
		case NECROMANCER:
			result = "Necromancer";
			break;
		case SLAYER:
			result = "Slayer";
			break;
		case SOUTHERN_KNIGHT:
			result = "Southern Knight";
			break;
		case TOURIST:
			result = "Tourist";
			break;
		case VAMPIRE:
			result = "Vampire";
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
					"are specialists at instantly killing their enemies, thanks to their deadly enchanted dagger, the daggers' special attacks (",
					null);
			result.append("Alt", HelpSkeleton.MODIFIER_COLOR);
			result.append(" + move), and their increased dexterity.", null);
			break;
		case BARBARIAN:
			result.append("excel at pulverizing and massacring every race and species.", null);
			break;
		case CONJUROR_OF_CHEAP_TRICKS:
			result.append(
					"try to avoid combat by all means. They excel at staying alive no matter what's thrown at them.",
					null);
			break;
		case DRAGONIST:
			result.append(
					"walk the dangerous path of taming dragons. They usually accidentally fry a girlfriend or two before being banned from society.");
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
			result.append("are well protected melee fighters. They use their sword's special attack (", null);
			result.append("Alt", HelpSkeleton.MODIFIER_COLOR);
			result.append(" + move) to kill enemies from a distance.", null);
			break;
		case MAGE_WANNABE:
			result.append(
					"started mage school, but ultimately dropped out to discover the outside world on their own.");
			result.append(
					" They only know their basics, but took a little something from the school's storage areas on the way out…");
			break;
		case UNDEAD_COMMANDER:
			result.append("excel at raising a large undead army at their service.", null);
			break;
		case OPTIMIST:
			result.append("don't worry, they are confident they'll find loot early in the dungeon.", null);
			break;
		case PALADIN:
			result.append("are very well protected melee fighters. They use their sword's special attack (",
					null);
			result.append("Alt", HelpSkeleton.MODIFIER_COLOR);
			result.append(
					" + move) to kill enemies from a distance and use their shield to paralyze enemies.",
					null);
			break;
		case PRIEST:
			result.append("master the art of healing themselves and others.", null);
			break;
		case NECROMANCER:
			result.append("are both good undead commanders and viable damage dealers.", null);
			break;
		case SLAYER:
			result.append("excel at hunting down monsters.", null);
			break;
		case SOUTHERN_KNIGHT:
			result.append("are well protected melee fighters. They use their falchion's special attack (",
					null);
			result.append("Alt", HelpSkeleton.MODIFIER_COLOR);
			result.append(" + move) to force enemies to back up.", null);
			break;
		case TOURIST:
			result.append(
					"are badly equipped for surviving in a dungeon. They just bring the most basic equipment.",
					null);
			break;
		case VAMPIRE:
			result.append(
					"are good melee fighters and like being accompanied by an army of disposable minions.");
		}
		return result;
	}

	@Override
	public String startWithTheFollowingEquipment(Class clazz) {
		return "They start with the following equipment";
	}

	@GwtIncompatible // Because of the call to System.getProperty
	public static void main(String[] args) {
		final StringBuilder builder = new StringBuilder();
		final EnglishClassesDescriptions descs = new EnglishClassesDescriptions();
		final Class[] classes = Class.values();
		final String EOL = System.getProperty("line.separator");
		builder.append("There " + (classes.length == 1 ? "is" : "are") + " " + classes.length + " classe"
				+ (classes.length == 1 ? "" : "s") + ":" + EOL);
		for (Class clazz : classes)
			appendToBuilder(descs, builder, clazz);
		System.out.println(builder.toString() + EOL);
	}

	@GwtIncompatible // Because of the call to System.getProperty
	private static void appendToBuilder(EnglishClassesDescriptions descs, StringBuilder builder,
			Class clazz) {
		builder.append(System.getProperty("line.separator"));
		builder.append("* _" + descs.name(clazz, false) + "_: ");
		builder.append(descs.describe(clazz).toString());
	}

}
