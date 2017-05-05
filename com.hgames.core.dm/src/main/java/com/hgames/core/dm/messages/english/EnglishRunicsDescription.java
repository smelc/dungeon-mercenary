package com.hgames.core.dm.messages.english;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.ContactAttackSolver;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ArmorOrShield;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.Item.ItemKind;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.dm.item.ring.Ring;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.messages.IDescriptions;
import com.hgames.lib.color.IColor;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishRunicsDescription {

	protected final EnglishDescriptions encloser;

	EnglishRunicsDescription(EnglishDescriptions encloser) {
		this.encloser = encloser;
	}

	protected List<IColoredString<IColor>> describeRunic(IAnimate ae, IRunic r) {
		final ColoredStringList<IColor> result = new ColoredStringList<>();
		final RunicKind rk = r.getRunicKind();
		result.addText("This runic of ");
		result.addColoredText(encloser.messages.presentRunicKind(rk), rk.getColor());
		result.addText(" ");
		result.addText(intro(rk));
		final Inventory inventory = ae.getInventory();
		/* Let's merge similar items: HashSet */
		final List<ItemWithRunics> eligibles = new ArrayList<ItemWithRunics>(
				new HashSet<>(inventory.getItemsEligibleToRune(rk)));
		/* Then put equipped items first */
		Collections.sort(eligibles, Item.Util.getComparator(inventory));
		final int nbe = eligibles.size();
		if (nbe == 0) {
			result.addText(noEligible(rk));
		} else {
			final boolean rVanilla = rk == RunicKind.VANILLA;
			final IColoredString<IColor> buf = IColoredString.Impl.create();
			final int additionalLevel = r.getLevel();
			final boolean singleParagraph = 1 < nbe;
			for (ItemWithRunics eligible : eligibles) {
				result.addEmptyLine();
				final int rkLevel = eligible.getLevel(rk);
				switch (eligible.getIWRKind()) {
				case ARMOR:
				case SHIELD:
				case WEAPON:
					if (rkLevel == 0 || (/* Cursed */ rVanilla && rkLevel < 0)) {
						result.addAllText(putOnItemWithoutIt(inventory, eligible, rk, singleParagraph));
					} else {
						/* 'eligible' has 'r' already. */
						if (!rVanilla) {
							result.addText("Your ");
							result.addColoredText(encloser.messages.en_presentItemUsingType(eligible),
									encloser.getNextDifferentColor());
							if (inventory.isEquipped(eligible))
								result.addColoredText(" (equipped)", getEquippedColor());
							result.addText(" is already enchanted with a runic of ");
							result.addColoredText(encloser.messages.presentRunicKind(rk), rk.getColor());
							result.addText(" which has ");
							result.addColoredText(String.valueOf(IRunic.Util.probability(rk, rkLevel)),
									IDescriptions.Skeleton.DAMAGE);
							result.addColoredText("%", IDescriptions.Skeleton.DAMAGE);
							result.addText(" chance to trigger. When it triggers, ");
						}
						buf.clear();
						if (rk == RunicKind.VANILLA) {
							describeVanillaBoostOnItemThatHasIt(inventory, buf, eligible, singleParagraph);
							buf.append('.', null);
							result.addText(buf);
						} else {
							encloser.describeFancyRunic(eligible, buf, rk, rkLevel, "boosting it");
							if (buf.toString().endsWith(")"))
								buf.setLength(buf.length() - 1);
							result.addText(buf);
							result.addText(". Boosting it would increase its triggering probability from ");
							buf.clear();
							encloser.addRunicHitProbability(buf, rk, rkLevel);
							result.addText(buf);
							result.addText(" to ");
							buf.clear();
							encloser.addRunicHitProbability(buf, rk, rkLevel + additionalLevel);
							result.addText(buf);
							result.addText(".");
						}
					}
					continue;
				case RING:
					result.addAllText(encloser.erid.describeBoost(ae, (Ring) eligible));
					continue;
				case SPELL:
					result.addAllText(encloser.esd.describeBoost(ae, (Spell) eligible, rk));
					continue;
				}
				throw Utils.newUnmatchedISE(eligible.getIWRKind());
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
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case UNDEAD_SLAYING:
			return "was first crafted by dwarf runic masters.";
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
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				result.append("on a");
				switch (rk.toSlayingKind()) {
				case DRAGON:
					result.append(" dragon");
					break;
				case ORC_N_GOBS_N_TROLLS:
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

	private void describeVanillaBoostOnItemThatHasIt(Inventory inventory, IColoredString<IColor> buf,
			ItemWithRunics iwr, boolean singleParagraph) {
		buf.append("If you put this boost runic on your ", RunicKind.VANILLA.getColor());
		buf.append(encloser.messages.en_presentItemUsingType(iwr), encloser.getNextDifferentColor());
		if (inventory.isEquipped(iwr))
			buf.append(" (equipped)", getEquippedColor());
		final String prefix = ", it";
		switch (iwr.getIWRKind()) {
		case ARMOR:
		case SHIELD:
			final ArmorOrShield aos = (ArmorOrShield) iwr;
			encloser.describeArmorOrShieldVanillaBoost(prefix, buf, aos, "will");
			final int defense = aos.getDefense();
			if (ContactAttackSolver.ARMOR_DECREASES_HIT_PROBABILITY
					|| iwr.getIWRKind() == ItemWithRunicKind.SHIELD) {
				final int next = EnglishDescriptions.nextDefense(aos);
				if (defense < next) {
					buf.append(" (", null);
					buf.append("+", IDescriptions.Skeleton.DAMAGE);
					buf.appendInt(next - defense, IDescriptions.Skeleton.DAMAGE);
					buf.append("%", IDescriptions.Skeleton.DAMAGE);
					buf.append(")", null);
				}
			}
			return;
		case WEAPON:
			encloser.describeWeaponVanillaBoost(inventory, prefix, (Weapon) iwr, "will", buf);
			return;
		case RING:
		case SPELL:
			Global.errLog(Tags.GAME,
					getClass().getSimpleName()
							+ "::describeVanillaBoostOnItemThatHasIt: I shouldn't be there (case "
							+ iwr.getIWRKind() + ")");
			assert false;
			return;
		}
		throw Utils.newUnmatchedISE(iwr.getIWRKind());
	}

	private ColoredStringList<IColor> putOnItemWithoutIt(Inventory inventory, ItemWithRunics iwr,
			RunicKind rk, boolean singleParagraph) {
		assert iwr.eligibleToReceiveRune(rk);

		final ColoredStringList<IColor> result = new ColoredStringList<IColor>();
		final boolean rkVanilla = rk == RunicKind.VANILLA;
		if (!rkVanilla) {
			result.addText("If you put this runic of ");
			result.addColoredText(encloser.messages.presentRunicKind(rk), rk.getColor());
			result.addText(" on your ");
			result.addColoredText(encloser.messages.en_presentItemUsingType(iwr),
					encloser.getNextDifferentColor());
			if (inventory.isEquipped(iwr))
				result.addColoredText(" (equipped)", getEquippedColor());
			result.addText(", it'll have ");
			result.addColoredText(String.valueOf(IRunic.Util.probability(rk, 1)),
					IDescriptions.Skeleton.POSITIVE);
			result.addColoredText("%", IDescriptions.Skeleton.POSITIVE);
			result.addText(" chance to trigger.");
			if (!singleParagraph)
				result.addEmptyLine();
			else
				result.addText(" ");
		}
		final IColoredString<IColor> buf = IColoredString.Impl.create();
		if (rk == RunicKind.VANILLA) {
			buf.append("Your ", null);
			buf.append(encloser.messages.en_presentItemUsingType(iwr), null);
			if (inventory.isEquipped(iwr))
				buf.append(" (equipped)", getEquippedColor());
			buf.append(" ", null);
			switch (iwr.getIWRKind()) {
			case ARMOR:
			case SHIELD:
				final ArmorOrShield aos = (ArmorOrShield) iwr;
				final int totalDefense = aos.getTotalDefense();
				if (0 < totalDefense) {
					encloser.describeProtection(buf, aos, false);
					buf.append(". ", null);
				}
				final String prefix = "Boosting this "
						+ (aos.getItemKind() == ItemKind.ARMOR ? "armor" : "shield");
				encloser.describeArmorOrShieldVanillaBoost(prefix, buf, aos, "would");
				buf.append(".", null);
				break;
			case WEAPON:
				buf.append("deals ", null);
				final Weapon w = (Weapon) iwr;
				final int strength = inventory.getStrength();
				final int min = w.getMinDamage(strength);
				final int max = w.getMaxDamage(strength);
				encloser.addRange(buf, min, max);
				buf.append(" damage" + (1 < max ? "s" : "s"), null);
				final int td = w.getTotalDefense();
				if (0 < td) {
					buf.append(" and  its ", null);
					encloser.describeParry(buf, w, false);
				}
				buf.append(". ", null);
				encloser.describeWeaponVanillaBoost(inventory, w, buf, false);
				buf.append(".", null);
				break;
			case RING:
			case SPELL:
				Global.errLog(Tags.GAME,
						getClass().getSimpleName()
								+ "::describeVanillaBoostOnItemThatHasIt: I shouldn't be called on a "
								+ iwr.getIWRKind());
				assert false;
				break;
			}
		} else {
			result.addText("When it triggers, ");
			encloser.describeFancyRunic(iwr, buf, rk, 1, null);
			buf.append(".", null);
		}
		result.addText(buf);
		return result;
	}

	private IColor getEquippedColor() {
		return RunicKind.UNDEAD_SLAYING.getColor();
	}
}
