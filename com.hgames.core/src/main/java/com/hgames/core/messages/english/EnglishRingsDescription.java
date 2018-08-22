package com.hgames.core.messages.english;

import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.lib.color.IColor;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
class EnglishRingsDescription {

	private final EnglishDescriptions encloser;

	EnglishRingsDescription(EnglishDescriptions descs) {
		this.encloser = descs;
	}

	List<IColoredString<IColor>> describeRing(IAnimate ae, Ring r) {
		final ColoredStringList<IColor> result = ColoredStringList.create();
		result.addText("Rings of ");
		final RingKind rk = r.getRingKind();
		result.addColoredText(encloser.messages.presentRingKind(rk), rk.getColor());
		result.addText(" were ");
		switch (rk) {
		case AWARENESS:
			result.addText(
					"independently discovered by various races. Awareness rings proved very useful to dwarfs in underground battles and are still very popular nowadays.");
			break;
		case DEXTERITY:
			result.addText(
					"first forged by elf mages. They later shared it with humans during the wars against chaos legions.");
			break;
		case STRENGTH:
			result.addText(
					"first forged by hill giants shamans. Legends say it was brought to human knowledge by northern tribes.");
			break;
		case TOUGHNESS:
			result.addText(
					"first forged by dwarf rune masters. Legends say they first shared it with humans when fighting together at the Great Mountain battle.");
			break;
		case SIGHT:
			result.addText(
					"first forged by elf mages living across the sea. They later shared it with forest elves in the new world.");
			break;
		// case WISDOM:
		// result.addText(
		// "first forged by a reunion of the various guilds of elf mages.
		// Later, the recipe was stolen by spies of chaos legions and was
		// spread both to the new and the old world.");
		// break;
		}
		result.addEmptyLine();
		result.addText("This ");
		addRingLevel(result, r);
		result.addColoredText(encloser.messages.presentRingKind(rk), rk.getColor());
		result.addText(" ring ");
		switch (rk) {
		case AWARENESS: {
			result.addText("makes you ");
			result.addColoredText("aware", Colors.DESCRIPTION_POSITIVE);
			result.addText(" of nearby creatures ");
			final int level = RingKind.getAwarenessIncrease(r);
			result.addColoredText(String.valueOf(level), Colors.DESCRIPTION_POSITIVE);
			result.addColoredText(" cell" + (level == 1 ? "" : "s"), Colors.DESCRIPTION_POSITIVE);
			result.addText(" away.");
			break;
		}
		case DEXTERITY: {
			result.addText("increases your chances of success when performing a ");
			result.addColoredText("special attack", Colors.DESCRIPTION_POSITIVE);
			result.addText(" by ");
			final int dex = r.getSpecialAttackSuccessBonus();
			addPercentage(result, dex, Colors.DESCRIPTION_POSITIVE);
			result.addText(".");
			break;
		}
		case SIGHT: {
			result.addText("increases your sight distance ");
			final int vis = r.getVisionDistanceBonus();
			addNbCells(result, vis);
			result.addText(" (this distance is also your throwing distance and your casting distance).");
			break;
		}
		case STRENGTH: {
			result.addText("adds");
			result.addText(" ");
			final int strength = r.getStrengthDamageBonus();
			result.addColoredText(String.valueOf(strength), Colors.DESCRIPTION_POSITIVE);
			result.addText(" ");
			result.addColoredText("damage", Colors.DESCRIPTION_POSITIVE);
			result.addText(" to every ");
			result.addColoredText("melee attack", Colors.DESCRIPTION_POSITIVE);
			result.addText(".");
			break;
		}
		case TOUGHNESS: {
			result.addText("reduces");
			result.addText(" ");
			result.addColoredText("every damage", Colors.DESCRIPTION_POSITIVE);
			result.addText(" you suffer by ");
			final int reduc = r.getToughnessDamageReduction();
			result.addColoredText(String.valueOf(reduc), Colors.DESCRIPTION_POSITIVE);
			result.addText(" hit point");
			if (1 < reduc)
				result.addText("s");
			result.addText(".");
			break;
		}
		}
		result.addText(" ");
		result.addAllText(describeBoost(ae, r, false, false));
		return result;
	}

	ColoredStringList<IColor> describeBoost(IAnimate ae, Ring ring) {
		return describeBoost(ae, ring, true, true);
	}

	ColoredStringList<IColor> describeBoost(@SuppressWarnings("unused") IAnimate ae, Ring ring,
			boolean verbose, boolean yourOrIt) {
		final ColoredStringList<IColor> result = ColoredStringList.create();
		result.addText("Boosting ");
		result.addText(yourOrIt ? "your" : "it");
		result.addText(" ");
		final RingKind k = ring.getRingKind();
		if (verbose && yourOrIt) {
			addRingLevel(result, ring);
			result.addColoredText(encloser.messages.presentRingKind(k), k.getColor());
			result.addText(" ring ");
		}
		result.addText("would ");
		switch (k) {
		case AWARENESS:
			result.addColoredText("increase the distance", Colors.DESCRIPTION_POSITIVE);
			result.addText(" by which you're aware of nearby creatures ");
			if (verbose) {
				result.addText("from ");
				addNbCells(result, ring.getAwarenessDistanceBonus());
				result.addText(" to ");
				addNbCells(result, ring.enchant(1).getAwarenessDistanceBonus());
			} else {
				result.addText("by ");
				final int increase = RingKind.AWARENESS_MULTIPLIER;
				result.addColoredText(String.valueOf(increase), Colors.DESCRIPTION_POSITIVE);
				result.addColoredText(" cell", Colors.DESCRIPTION_POSITIVE);
				if (increase != 1)
					result.addColoredText("s", Colors.DESCRIPTION_POSITIVE);
				result.addText(" (hereby for a total of ");
				addNbCells(result, ring.enchant(1).getAwarenessDistanceBonus());
				result.addText(")");
			}
			result.addText(".");
			break;
		case DEXTERITY: {
			result.addText("increase your chances ");
			if (verbose) {
				result.addText("of success when performing a ");
				result.addColoredText("special attack", Colors.DESCRIPTION_POSITIVE);
				result.addText(" from ");
				addPercentage(result, ring.getSpecialAttackSuccessBonus(), Colors.DESCRIPTION_POSITIVE);
				result.addText(" ");
			}
			result.addText("to ");
			addPercentage(result, ring.enchant(1).getSpecialAttackSuccessBonus(), Colors.DESCRIPTION_POSITIVE);
			result.addText(".");
			break;
		}
		case SIGHT: {
			result.addText("increase your sight distance by ");
			addNbCells(result, ring.enchant(1).getVisionDistanceBonus());
			if (verbose) {
				result.addText(" (it is increased by ");
				addNbCells(result, ring.getVisionDistanceBonus());
				result.addText(" now)");
			}
			result.addText(".");
			break;
		}
		case STRENGTH: {
			result.addText("add ");
			result.addColoredText(String.valueOf(ring.enchant(1).getStrengthDamageBonus()), Colors.DESCRIPTION_POSITIVE);
			result.addText(" ");
			result.addColoredText("damage", Colors.DESCRIPTION_POSITIVE);
			result.addText(" to every ");
			result.addColoredText("melee attack", Colors.DESCRIPTION_POSITIVE);
			if (verbose) {
				result.addText(" (it adds ");
				result.addColoredText(String.valueOf(ring.getStrengthDamageBonus()), Colors.DESCRIPTION_POSITIVE);
				result.addColoredText(" damage", Colors.DESCRIPTION_DAMAGE);
				result.addText(" now)");
			}
			result.addText(".");
			break;
		}
		case TOUGHNESS: {
			result.addText("reduce");
			result.addText(" ");
			result.addColoredText("every damage", Colors.DESCRIPTION_POSITIVE);
			result.addText(" you suffer by ");
			final int nextReduc = ring.enchant(1).getToughnessDamageReduction();
			result.addColoredText(String.valueOf(nextReduc), Colors.DESCRIPTION_POSITIVE);
			result.addText(" hit point");
			if (1 < nextReduc)
				result.addText("s");
			if (verbose) {
				result.addText(" (reduction is ");
				final int reduc = ring.getToughnessDamageReduction();
				result.addColoredText(String.valueOf(reduc), Colors.DESCRIPTION_POSITIVE);
				result.addText(" hit point");
				if (1 < reduc)
					result.addText("s");
				result.addText(" now)");
			}
			result.addText(".");
			break;
		}
		}
		return result;
	}

	private static void addRingLevel(ColoredStringList<IColor> buf, Ring r) {
		final int level = r.getVanillaLevel();
		if (0 < level) {
			/* Color consistent with EnglishSpellsDescription::addSpellLevel */
			buf.addColoredText("+", Colors.DESCRIPTION_DAMAGE);
			buf.addColoredText(String.valueOf(level), Colors.DESCRIPTION_DAMAGE);
			buf.addText(" ");
		}
	}

	private static void addNbCells(ColoredStringList<IColor> buf, int i) {
		if (0 < i) {
			buf.addColoredText(String.valueOf(i), Colors.DESCRIPTION_POSITIVE);
			buf.addText(" ");
			buf.addColoredText("cell", Colors.DESCRIPTION_POSITIVE);
			if (i != 1)
				buf.addColoredText("s", Colors.DESCRIPTION_POSITIVE);
		}
	}

	private static void addPercentage(ColoredStringList<IColor> buf, int percent, IColor color) {
		buf.addColoredText(String.valueOf(percent), color);
		buf.addColoredText("%", color);
	}
}
