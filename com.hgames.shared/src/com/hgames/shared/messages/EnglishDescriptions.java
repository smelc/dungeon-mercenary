package com.hgames.shared.messages;

import java.util.ArrayList;
import java.util.List;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.PotionSolver;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishDescriptions extends IDescriptions.Skeleton {

	@Override
	public List<IColoredString<IColor>> describe(IAnimateElement ae, Item i) {
		final List<IColoredString<IColor>> result = new ArrayList<IColoredString<IColor>>(4);
		switch (i.getItemKind()) {
		case ARMOR:
			break;
		case POTION:
			final Potion p = (Potion) i;
			switch (p.getPotionKind()) {
			case FURY: {
				IColoredString<IColor> buf = IColoredString.Impl.create();
				final int furyLevel = ae.getAttributes().getFuryLevel();
				buf.append("This potion of ", null);
				buf.append("fury", PotionKind.FURY.toIColor());
				buf.append(
						"'s recipe got lost in the mists of time. Legends say that it was known by the first barbarians that conquered this land. ",
						null);
				result.add(buf);
				/* Jump a line */
				result.add(IColoredString.Impl.<IColor> create());
				buf = IColoredString.Impl.<IColor> create();
				switch (furyLevel) {
				case 0:
					buf.append("Drinking it would ", null);
					buf.append("double the damages", DAMAGES);
					buf.append(" you deal and ", null);
					buf.append("half the damages", PROTECTION);
					buf.append(" you receive", null);
					break;
				case 1:
					buf.append("Because you had one already, drinking it would ", null);
					buf.append("triple the damages", DAMAGES);
					buf.append(" you deal and bring ", null);
					buf.append("the damages you receive ", null);
					buf.append("down to a third", PROTECTION);
					break;
				default:
					buf.append("You had ", null);
					buf.appendInt(furyLevel, new IColor.Impl(255, 0, 0));
					buf.append(" already! So drinking it would", null);
					buf.append("multiply your damages by ", DAMAGES);
					buf.appendInt(furyLevel + 1, null);
					buf.append("X", DAMAGES);
					buf.append("and ", null);
					buf.append("reduce the damages", PROTECTION);
					buf.append(" you receive by ", null);
					buf.appendInt(furyLevel + 1, null);
					buf.append("X", null);
					break;
				}
				buf.append(", during ", null);
				buf.appendInt(TemporaryEffectKind.FURY.getDuration(), DURATION);
				buf.append(" turns.", null);
				result.add(buf);
				break;
			}
			case HEALTH: {
				IColoredString<IColor> buf = IColoredString.Impl.create();
				buf.append("Potions of ", null);
				buf.append("health", PotionKind.HEALTH.toIColor());
				buf.append(
						" have saved countless lifes in history. Serious groups of mercenaries always feature (or detain..) a priest that knows how to brew them.",
						null);
				result.add(buf);
				/* Jump a line */
				result.add(IColoredString.Impl.<IColor> create());
				buf = IColoredString.Impl.<IColor> create();
				buf.append("Drinking it would ", null);
				buf.append("restore your full life", POSITIVE);
				buf.append(".", null);
				result.add(buf);
				break;
			}
			case LIFE: {
				IColoredString<IColor> buf = IColoredString.Impl.create();
				buf.append("This potion of ", null);
				buf.append("life", PotionKind.LIFE.toIColor());
				buf.append(
						" is a precious gift, whose recipe comes from the northern tribes. It is usually brewed for kings and heroes before the most dangerous battles.",
						null);
				result.add(buf);
				/* Jump a line */
				result.add(IColoredString.Impl.<IColor> create());
				buf = IColoredString.Impl.<IColor> create();
				buf.append("Drinking it would ", null);
				buf.append("permanently increase your full life", POSITIVE);
				buf.append(" from ", null);
				buf.appendInt(ae.getFullHealth(), PROTECTION);
				buf.append(" to ", null);
				buf.appendInt(PotionSolver.getLifePotionNextFullHealth(ae), PROTECTION);
				buf.append(" (" + PotionSolver.getLifePotionPercentIncrease(ae) + "% increase) and would ",
						null);
				buf.append("immediately restore your full health", POSITIVE);
				buf.append(".", null);
				result.add(buf);
				break;
			}
			}
			break;
		case RUNIC:
			break;
		case SHIELD:
			break;
		case WEAPON:
			break;
		}
		return result;
	}
}
