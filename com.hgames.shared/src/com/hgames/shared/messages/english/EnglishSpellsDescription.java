package com.hgames.shared.messages.english;

import static com.hgames.shared.messages.IDescriptions.Skeleton.DAMAGE;
import static com.hgames.shared.messages.IDescriptions.Skeleton.PROTECTION;

import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.attack.ForceSolver;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.ProjectileSpellKind;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.messages.IDescriptions;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishSpellsDescription {

	protected final EnglishDescriptions encloser;

	EnglishSpellsDescription(EnglishDescriptions encloser) {
		this.encloser = encloser;
	}

	public List<IColoredString<IColor>> describeSpell(IAnimate ae, ISpell s) {
		final ColoredStringList<IColor> buf = ColoredStringList.create();
		final SpellKind sk = s.getSpellKind();
		switch (sk) {
		case BLOOD_LUST:
			Global.errLog(Tags.GAME,
					"Description of " + sk + " should not be requested, as it shouldn't be player-usable");
			break;
		case DRAGON_BREATH:
			describeDragonBreath(buf, s);
			break;
		case FIREBOLT:
		case DRAGON_SLAYING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case UNDEAD_SLAYING:
			describeProjectileSpell(buf, s, sk.toProjectileSpellKind());
			break;
		case FORCE:
			describeForce(buf, s);
			break;
		case HEALTH:
			describeHealth(buf, s);
			break;
		case LIGHTNING:
			break;
		case PARALYSIS:
			break;
		case POISON:
			break;
		case PROTECTION:
			break;
		case QUIETUS:
			break;
		case RAISE_SKELETON:
			break;
		case SLOWNESS:
			break;
		case TELEPORTATION:
			break;
		case VAMPIRISM:
			break;
		}
		return buf;
	}

	private static void describeDragonBreath(ColoredStringList<IColor> buf, ISpell spell) {
		assert spell.getSpellKind() == SpellKind.DRAGON_BREATH;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText(
				"dragon breath spell is a gift of venerable dragons to humanity. Dragons first taught it to elvish mages during the Great Battle against chaos legions.");
		buf.addText(" When cast, a whirling ");
		buf.addColoredText("cone of burning fire", DAMAGE);
		buf.addText(" is released, that deals ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int damage = SpellKind.getVanillaBreathDamagae(effectiveLevel);
		buf.addColoredText(String.valueOf(damage), DAMAGE);
		buf.addText(" damage");
		if (1 < damage)
			buf.addText("s");
		buf.addEmptyLine();
		final int nextDamage = SpellKind.getVanillaBreathDamagae(effectiveLevel + 1);
		describeDamageBoost(buf, spell, damage, nextDamage);
	}

	private static void describeForce(ColoredStringList<IColor> buf, ISpell s) {
		buf.addText("This ");
		addSpellLevel(buf, s);
		buf.addText(
				"spell of force is one of the most common elementary spells. Elvish mages were well known for mastering it.");
		buf.addText(" When cast (on you, an ally, or an opponent), the target's is pushed back by ");
		final int effectiveLevel = s.getEffectiveLevel();
		final int flyingDistance = ForceSolver.getForceFlyingDistance(effectiveLevel);
		buf.addColoredText(String.valueOf(flyingDistance), DAMAGE);
		buf.addText("cell");
		if (1 < flyingDistance)
			buf.addText("s");
		buf.addText(".");
		buf.addEmptyLine();
		buf.addText("Boosting this spell would increase the distance to ");
		final int nextAmount = ForceSolver.getForceFlyingDistance(effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextAmount), PROTECTION);
		buf.addText("cell");
		if (1 < nextAmount)
			buf.addText("s");
		buf.addText(".");
	}

	private static void describeHealth(ColoredStringList<IColor> buf, ISpell s) {
		buf.addText("This ");
		addSpellLevel(buf, s);
		buf.addText(
				"spell of health is one of the most common spells. It is usually learnt by monks or priests.");
		buf.addText(" When cast (on you, an ally, or an opponent), the target's health is ");
		buf.addColoredText("restored", PROTECTION);
		buf.addText(" by ");
		final int effectiveLevel = s.getEffectiveLevel();
		final int amount = SpellKind.getHealthAmount(effectiveLevel);
		buf.addColoredText(String.valueOf(amount), PROTECTION);
		buf.addText("hit point");
		if (1 < amount)
			buf.addText("s");
		buf.addText(".");
		buf.addEmptyLine();
		buf.addText("Boosting this spell would increase health restoration to ");
		final int nextAmount = SpellKind.getHealthAmount(effectiveLevel);
		buf.addColoredText(String.valueOf(nextAmount), PROTECTION);
		buf.addText("hit point");
		if (1 < amount)
			buf.addText("s");
		buf.addText(".");
	}

	private static void describeProjectileSpell(ColoredStringList<IColor> buf, ISpell spell,
			ProjectileSpellKind psk) {
		switch (psk) {
		case FIREBOLT:
			buf.addText(
					"This spell of firebolt is one of the most common spells. Yet it is a very effective elementary spell: when cast, a ");
			buf.addColoredText("ball of burning fire", IDescriptions.Skeleton.POSITIVE);
			buf.addText(" is released on the opponent.");
			break;
		case DRAGON_SLAYING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case UNDEAD_SLAYING:
			buf.addText("This spell of ");
			switch (psk.toSlayingKind()) {
			case DRAGON:
				buf.addColoredText("dragon", IDescriptions.Skeleton.POSITIVE);
				break;
			case ORC_N_GOBS_N_TROLLS:
				buf.addColoredText("orc'n gobs'n trolls", IDescriptions.Skeleton.POSITIVE);
				break;
			case UNDEAD:
				buf.addColoredText("undead", IDescriptions.Skeleton.POSITIVE);
				break;
			}
			buf.addText(
					" slaying is often learnt by adventurous wizards, that offer their services to whatever army or mercenaries are around. ");
			buf.addText(" When cast on a");
			switch (psk.toSlayingKind()) {
			case DRAGON:
				buf.addText(" dragon,");
				break;
			case ORC_N_GOBS_N_TROLLS:
				buf.addText("n orc, goblin, or troll;");
				break;
			case UNDEAD:
				buf.addText("n undead,");
				break;
			}
			buf.addText(" an iridescent ball of energy is released on the opponent.");
			break;
		}
		buf.addEmptyLine();
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell deals ");
		final boolean firebolt = psk.toSlayingKind() == null;
		final int damage = SpellKind.getFireboltOrSlayingDamage(firebolt, spell.getEffectiveLevel());
		buf.addColoredText(String.valueOf(damage), DAMAGE);
		buf.addText(" damage");
		if (1 < damage)
			buf.addText("s");
		buf.addText(".");
		buf.addEmptyLine();
		final int nextDamage = SpellKind.getFireboltOrSlayingDamage(firebolt, spell.getEffectiveLevel() + 1);
		describeDamageBoost(buf, spell, damage, nextDamage);
	}

	private static void describeDamageBoost(ColoredStringList<IColor> buf, ISpell spell, final int damage,
			final int nextDamage) {
		buf.addText("Boosting this spell would increase damage");
		if (1 < damage)
			buf.addText("s");
		buf.addText(" to ");
		buf.addColoredText(String.valueOf(nextDamage), DAMAGE);
		buf.addText(".");
	}

	private static void addSpellLevel(ColoredStringList<IColor> buf, ISpell s) {
		final int displayedLevel = s.getDisplayedLevel();
		if (0 < displayedLevel) {
			buf.addColoredText("+", DAMAGE);
			buf.addColoredText(String.valueOf(displayedLevel), DAMAGE);
			buf.addText(" ");
		}
	}

}
