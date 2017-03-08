package com.hgames.core.dm.messages.english;

import static com.hgames.core.dm.messages.IDescriptions.Skeleton.DAMAGE;
import java.util.List;

import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ring.Ring;
import com.hgames.core.dm.item.ring.RingKind;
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
		result.addColoredText(encloser.messages.en_presentRingKind(rk), rk.getColor());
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
		case VISION:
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
		result.addColoredText(encloser.messages.en_presentRingKind(rk), rk.getColor());
		result.addText(" ring ");
		return result;
	}

	ColoredStringList<IColor> describeBoost(IAnimate ae, Ring ring) {
		// FIXME CH
		return null;
	}

	private static void addRingLevel(ColoredStringList<IColor> buf, Ring r) {
		final int level = r.getVanillaLevel();
		if (0 < level) {
			buf.addColoredText("+", DAMAGE);
			buf.addColoredText(String.valueOf(level), DAMAGE);
			buf.addText(" ");
		}
	}
}
