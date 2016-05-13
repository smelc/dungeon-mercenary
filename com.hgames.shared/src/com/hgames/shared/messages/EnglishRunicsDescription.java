package com.hgames.shared.messages;

import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.attack.IAttackSolver;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.ItemWithRunics;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishRunicsDescription {

	protected final EnglishDescriptions encloser;

	private int nextDifferentColorIndex = 0;

	EnglishRunicsDescription(EnglishDescriptions encloser) {
		this.encloser = encloser;
	}

	protected List<IColoredString<IColor>> describeRunic(IAnimateElement ae, IRunic r) {
		final ColoredStringList<IColor> result = new ColoredStringList<>();
		final RunicKind rk = r.getRunicKind();
		result.addText("This runic of ");
		result.addColoredText(encloser.messages.presentRunicKind(rk), rk.getColor());
		result.addText(" ");
		result.addText(intro(rk));
		final Inventory inventory = ae.getInventory();
		final List<ItemWithRunics> eligibles = inventory.getEligibleToRunicsItems();
		final int nbe = eligibles.size();
		if (nbe == 0) {
			result.addText(noEligible(rk));
		} else {
			final IColoredString<IColor> buf = IColoredString.Impl.create();
			final int level = r.getLevel();
			for (ItemWithRunics eligible : eligibles) {
				result.addEmptyLine();
				if (eligible.getLevel(rk) == 0) {
					/* 'eligible' could receive 'r', but has no 'r' for now */
					result.addAllText(putOnItemWithoutIt(eligible, rk, 1 < nbe));
				} else {
					/* 'eligible' has 'r' already. */
					buf.clear();
					if (rk == RunicKind.VANILLA)
						encloser.describeRunic(eligible, buf, rk, level, "applying this runic");
					else {
						encloser.describeRunic(eligible, buf, rk, level, "applying this runic");
						result.add(buf);
						result.addText(" In addition it would increase its triggering probability from ");
						buf.clear();
						encloser.addRunicHitProbability(buf, rk, level);
						result.addText(" to ");
						buf.clear();
						encloser.addRunicHitProbability(buf, rk, level + 1);
						result.addText(".");
					}
					result.add(buf);
				}
			}
		}
		return result;
	}

	protected String intro(RunicKind rk) {
		switch (rk) {
		case FORCE:
			return "was first crafted by hill giants shamans.";
		case LIGHTNING:
		case PARALYSIS:
		case QUIETUS:
			return "was first crafted by elf mages.";
		case VAMPIRISM:
			return "was first crafted by necromancers.";
		case DRAGON_SLAYING:
		case ORC_N_GOBS_SLAYING:
		case UNDEAD_SLAYING:
			return "was first crafted by dwarfs runic masters.";
		case POISON:
			return "was first crafted by orc shamans.";
		case VANILLA:
			return "is the first runic that mages learn to craft.";
		}
		throw Utils.newUnmatchedISE(rk);
	}

	protected String noEligible(RunicKind rk) {
		if (rk == RunicKind.VANILLA) {
			return "This runic will enhance an item's power.";
		} else {
			final StringBuilder result = new StringBuilder(
					"A successful hit (respectively block) with a weapon (respectively armor piece) imbued with this runic ");
			switch (rk) {
			case FORCE:
				result.append("may push the opponent back.");
				break;
			case LIGHTNING:
				result.append("may trigger a lightning that can hit multiple adjacent enemies.");
				break;
			case DRAGON_SLAYING:
			case ORC_N_GOBS_SLAYING:
			case UNDEAD_SLAYING:
				result.append("on a");
				switch (rk.toSlayingKind()) {
				case DRAGON:
					result.append(" dragon");
					break;
				case ORC_N_GOBS:
					result.append(" orc or goblin");
					break;
				case UNDEAD:
					result.append("n undead");
					break;
				}
				result.append("may cause him extra damages.");
				break;
			case PARALYSIS:
				result.append("may paralyze the opponent.");
				break;
			case POISON:
				result.append("may poison the opponent.");
				break;
			case QUIETUS:
				result.append("may instantly kill the opponent.");
				break;
			case VAMPIRISM:
				result.append("may suck the opponent's life.");
				break;
			case VANILLA:
				throw new IllegalStateException();
			}
			return result.toString();
		}
	}

	private ColoredStringList<IColor> putOnItemWithoutIt(ItemWithRunics iwr, RunicKind rk,
			boolean singleParagraph) {
		final ColoredStringList<IColor> result = new ColoredStringList<IColor>();
		result.addText("If you put this runic of ");
		result.addColoredText(encloser.messages.presentRunicKind(rk), rk.getColor());
		result.addText(" on your ");
		result.addColoredText(encloser.messages.en_presentItemUsingType(iwr), getNextDifferentColor());
		result.addText(", it'll have ");
		result.addColoredText(String.valueOf(IRunic.Util.probability(rk, 1)),
				IDescriptions.Skeleton.POSITIVE);
		result.addColoredText("%", IDescriptions.Skeleton.POSITIVE);
		result.addText(" chance to trigger.");
		if (!singleParagraph)
			result.addEmptyLine();
		else
			result.addText(" ");
		final IColoredString<IColor> buf = IColoredString.Impl.create();
		if (rk == RunicKind.VANILLA) {
			switch (iwr.getIWRKind()) {
			case ARMOR:
			case SHIELD:
				if (IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY) {
					encloser.describeHitProbaFromDefenseBoost(buf, iwr);
				} else
					throw Utils.newImplementMeISE();
				break;
			case WEAPON:
				encloser.describeVanillaBoost((IWeapon) iwr, buf);
				break;
			}
		} else {
			result.addText("When it triggers, ");
			encloser.describeRunic(iwr, buf, rk, 1, null);
			buf.append(".", null);
		}
		result.addText(buf);
		return result;
	}

	private IColor getNextDifferentColor() {
		if (nextDifferentColorIndex == IDescriptions.Skeleton.DIFFERENT_COLORS.size() - 1)
			/* Cycle */
			nextDifferentColorIndex = 0;
		else
			nextDifferentColorIndex++;
		return IDescriptions.Skeleton.DIFFERENT_COLORS.get(nextDifferentColorIndex);
	}

}
