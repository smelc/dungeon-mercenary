package com.hgames.shared.messages;

import java.util.ArrayList;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.attack.ContactAttackSolver;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeaponDamage;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.ItemKind;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.PotionSolver;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.Shield.ShieldKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishDescriptions extends IDescriptions.Skeleton {

	private final EnglishMessages encloser;

	public EnglishDescriptions(EnglishMessages encloser) {
		this.encloser = encloser;
	}

	@Override
	public List<IColoredString<IColor>> describe(IAnimateElement ae, Item i) {
		final List<IColoredString<IColor>> result = new ArrayList<IColoredString<IColor>>(4);
		switch (i.getItemKind()) {
		case ARMOR:
			break;
		case POTION: {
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
				buf.append("restore your full health", POSITIVE);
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
				buf.append("permanently increase your full health", POSITIVE);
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
		}
		case RUNIC:
			break;
		case SHIELD: {
			final Shield shield = (Shield) i;
			final ShieldKind kind = shield.getShieldKind();
			IColoredString<IColor> buf = IColoredString.Impl.<IColor> create();
			buf.append("You firmly hold this ", null);
			switch (kind) {
			case HEAVY_SHIELD:
				buf.append("large metal", POSITIVE);
				break;
			case LIGHT_SHIELD:
				buf.append("small circular wood", POSITIVE);
				break;
			case MIDDLE_SHIELD:
				buf.append("circular wood", POSITIVE);
				break;
			}
			buf.append(" shield", POSITIVE);
			final /* @Nullable */ IRunics runics = shield.getRunics();
			buf.append(". It offers a protection ratio of ", null);
			final int boost = runics == null ? 0 : runics.getVanillaRunic().getLevel();
			buf.appendInt(shield.getShieldKind().getDefense() + boost, PROTECTION);
			if (0 < boost) {
				buf.append(" (including ", null);
				buf.append('+', DAMAGES);
				buf.appendInt(boost, DAMAGES);
				buf.append(" from its defense boost)", null);
			}
			buf.append(".", null);
			result.add(buf);
			final List<IRunic> nonVanillas = runics == null ? null : runics.getOrderedRunics(false);
			if (0 == boost && (nonVanillas == null || nonVanillas.isEmpty())) {
				/* No runic. Tell runic-likeliness. */
				final int likeliness = kind.getRunicsLikeliness();
				if (0 < likeliness) {
					/* Jump a line */
					result.add(IColoredString.Impl.<IColor> create());
					buf = IColoredString.Impl.<IColor> create();
					buf.append("Such shields have a ", null);
					buf.appendInt(likeliness, POSITIVE);
					buf.append('%', POSITIVE);
					buf.append(" chance to ", null);
					buf.append("have at least one runic.", POSITIVE);
					result.add(buf);
				}
			} else {
				/* Some runics, describe them */
				final int nbnv = nonVanillas.size();
				final String prefix;
				if (1 < nbnv) {
					buf = IColoredString.Impl.<IColor> create();
					/* Jump a line */
					result.add(IColoredString.Impl.<IColor> create());
					buf.append("This shield has ", null);
					buf.appendInt(nbnv, POSITIVE);
					buf.append(" different runics. Every runic can trigger when you ", null);
					buf.append("parry a blow", POSITIVE);
					buf.append(" with this shield.", null);
					result.add(buf);
					prefix = "The ";
				} else {
					prefix = "Its ";
				}
				for (IRunic nonVanilla : nonVanillas) {
					final int level = nonVanilla.getLevel();
					if (level == 0)
						/* Should not happen */
						continue;
					/* Jump a line */
					result.add(IColoredString.Impl.<IColor> create());
					buf = IColoredString.Impl.<IColor> create(prefix, null);
					final RunicKind rk = nonVanilla.getRunicKind();
					buf.append(encloser.presentRunicKind(rk), rk.getColor());
					buf.append(" runic has a ", null);
					buf.appendInt(IRunic.Util.probability(rk, level), DAMAGES);
					buf.append('%', DAMAGES);
					buf.append(" chance to trigger (boosting it would increase that to ", null);
					buf.appendInt(IRunic.Util.probability(rk, level + 1), DAMAGES);
					buf.append('%', DAMAGES);
					buf.append(")", null);
					if (nbnv == 1) {
						buf.append(" when you ", null);
						buf.append("parry a blow", POSITIVE);
						buf.append(" with this shield.", null);
					} else
						buf.append(".", null);

					buf.append(" When it triggers, ", null);

					switch (rk) {
					case FORCE: {
						buf.append("the attacker is ", null);
						describeForce(buf, level);
						break;
					}
					case LIGHTNING:
						buf.append("the attacker is hit by a lightning that deals ", null);
						describeLightning(buf, level);
						break;
					case PARALYSIS: {
						buf.append("the attacker gets ", null);
						describeParalysis(buf, level);
						break;
					}
					case POISON:
						buf.append("the attacker gets ", null);
						describePoison(buf, level);
						break;
					case QUIETUS: {
						buf.append("the attacker is ", null);
						describeQuietus(buf);
						break;
					}
					case DRAGON_SLAYING:
					case TROLL_SLAYING:
					case UNDEAD_SLAYING:
					case ORC_N_GOBS_SLAYING:
						describeSlaying(buf, nonVanilla, shield);
						break;
					case VAMPIRISM:
						describeDefensiveVampirism(buf, level);
						break;
					case VANILLA:
						Global.log(Tags.DESCS, "Unexpectedly seeing the vanilla runic");
						break;
					}
					buf.append(".", null);
					result.add(buf);
				}
			}
			break;
		}
		case WEAPON:
			break;
		}
		return result;
	}

	/**
	 * @param buf
	 * @param nonVanilla
	 * @param item
	 *            The item considered.
	 */
	private void describeSlaying(IColoredString<IColor> buf, IRunic nonVanilla, Item item) {
		final int level = nonVanilla.getLevel();
		buf.append("if the ", null);
		final boolean attackOrDefense = item.getItemKind() == ItemKind.WEAPON;
		buf.append(attackOrDefense ? "attacked monster" : "attacker", null);
		buf.append(" is a", null);
		final RunicKind rk = nonVanilla.getRunicKind();
		final IColor color = rk.getColor();
		switch (rk) {
		case FORCE:
		case LIGHTNING:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case VAMPIRISM:
		case VANILLA:
			Global.log(Tags.DESCS, "Unexpected runic in 'describeSlaying': " + rk);
			break;
		case DRAGON_SLAYING:
			buf.append(" dragon", color);
			break;
		case ORC_N_GOBS_SLAYING:
			buf.append("n ", null);
			buf.append("orc or goblin", color);
			break;
		case TROLL_SLAYING:
			buf.append("troll", color);
			break;
		case UNDEAD_SLAYING:
			buf.append("n ", null);
			buf.append("undead", color);
			break;
		}
		if (attackOrDefense) {
			final IWeapon w = (IWeapon) item;
			buf.append(", this weapon gets a ", color);
			buf.append("+", DAMAGES);
			buf.appendInt(Math.round(ContactAttackSolver.getSlayingDamageIncrease(w, level)), DAMAGES);
			buf.append(" damages bonus (boosting it would increase the bonus to ", null);
			buf.append("+", DAMAGES);
			buf.appendInt(Math.round(ContactAttackSolver.getSlayingDamageIncrease(w, level + 1)), DAMAGES);
			buf.append(")", null);
		} else {
			buf.append(", he suffers ", null);
			buf.appendInt(Math.round(level * ContactAttackSolver.SLAYING_DEFENSE_MULTIPLIER * 100), DAMAGES);
			buf.append("%", DAMAGES);
			buf.append(" of the damages he deals (boosting it would increase that to ", null);
			buf.appendInt(Math.round((level + 1) * ContactAttackSolver.SLAYING_DEFENSE_MULTIPLIER * 100), DAMAGES);
			buf.append("%", DAMAGES);
			buf.append(")", null);
		}
	}

	private void describeDefensiveVampirism(IColoredString<IColor> buf, final int level) {
		buf.append("at most ", null);
		buf.appendInt(ContactAttackSolver.getSuckedDamages(level, -1), DAMAGES);
		buf.append(" are transferred from the attacker to you", null);
		buf.append(" (boosting it would increase that to ", null);
		buf.appendInt(ContactAttackSolver.getSuckedDamages(level + 1, -1), DAMAGES);
		buf.append(")", null);
	}

	private void describeLightning(IColoredString<IColor> buf, final int level) {
		describeDamage(buf, ContactAttackSolver.getLightningDamages(level));
		if (1 < level) {
			buf.append(" and propagates to at most ", null);
			buf.appendInt(level, DAMAGES);
			buf.append(" adjacent enemies", null);
		}
		buf.append(" (boosting it would increase the damages to ", null);
		addRange(buf, ContactAttackSolver.getLightningDamages(level + 1));
		buf.append(" and would make propagation hit at most ", null);
		buf.appendInt(level + 1, DAMAGES);
		buf.append(" enemies)", null);
	}

	private void describePoison(IColoredString<IColor> buf, final int level) {
		final IColor c = RunicKind.POISON.getColor();
		buf.append("poisoned", c);
		buf.append(" during ", null);
		buf.appendInt(level, DAMAGES);
		buf.append(" turn", null);
		if (1 < level)
			buf.append('s', null);
		buf.append(". Each ", null);
		buf.append("poisoning", c);
		buf.append(" deals 1 damage per turn", null);
		buf.append(" (boosting it would increase the duration to ", null);
		buf.appendInt(level + 1, DAMAGES);
		buf.append(" turns)", null);
	}

	private void describeForce(IColoredString<IColor> buf, final int level) {
		buf.append("pushed back away", POSITIVE);
		buf.append(" to at most ", null);
		final int distance = ContactAttackSolver.getForceFlyingDistance(level);
		buf.appendInt(distance, DAMAGES);
		buf.append(" cell", null);
		if (1 < distance)
			buf.append('s', null);
		buf.append(" (boosting it would increase the distance to ", null);
		buf.appendInt(ContactAttackSolver.getForceFlyingDistance(level + 1), DAMAGES);
		buf.append(" cells)", null);
	}

	private void describeQuietus(IColoredString<IColor> buf) {
		buf.append("instantly killed", RunicKind.QUIETUS.getColor());
	}

	private void describeParalysis(IColoredString<IColor> buf, final int level) {
		buf.append("paralyzed", POSITIVE);
		buf.append(" during ", null);
		final int duration = IRunic.Util.getParalysisDuration(level);
		buf.appendInt(duration, DAMAGES);
		buf.append(" turn", null);
		if (1 < duration)
			buf.append('s', null);
		buf.append(" (boosting it would increase the duration to ", null);
		buf.appendInt(IRunic.Util.getParalysisDuration(level + 1), DAMAGES);
		buf.append(" turns)", null);
	}

	private void describeDamage(IColoredString<IColor> buf, IWeaponDamage iwd) {
		final int min = iwd.getMin();
		final int max = iwd.getMax();
		if (min == max) {
			buf.append("exactly ", null);
			buf.appendInt(min, DAMAGES);
			buf.append(" damage", null);
			if (1 < min)
				buf.append('s', null);
		} else {
			if (max < min)
				Global.log(Tags.COMBAT,
						"Unexpected state: max damage is below min damage on " + iwd.toString());
			buf.append("from ", null);
			buf.appendInt(min, DAMAGES);
			buf.append(" to ", null);
			buf.appendInt(max, DAMAGES);
			buf.append(" damage", null);
			if (1 < max)
				buf.append('s', null);
		}
	}

	private void addRange(IColoredString<IColor> buf, IWeaponDamage iwd) {
		final int min = iwd.getMin();
		final int max = iwd.getMax();
		if (max < min)
			Global.log(Tags.COMBAT, "Unexpected state: max damage is below min damage on " + iwd.toString());
		addRange(buf, min, max);
	}

	private void addRange(IColoredString<IColor> buf, int min, int max) {
		if (min == max) {
			buf.appendInt(min, DAMAGES);
		} else {
			buf.appendInt(min, DAMAGES);
			buf.append("-", null);
			buf.appendInt(max, DAMAGES);
		}
	}
}
