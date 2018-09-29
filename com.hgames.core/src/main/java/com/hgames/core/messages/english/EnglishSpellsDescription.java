package com.hgames.core.messages.english;
import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.attack.LightningSolver;
import com.hgames.core.attack.force.ForceSolver;
import com.hgames.core.effect.EffectColorClient;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.npc.Gods;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.ProjectileSpellKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellColorClient;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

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

	List<IColoredString<IColor>> describeSpell(@SuppressWarnings("unused") IAnimate ae, Spell spell) {
		final boolean thisOrYour = true; /* this */
		final SpellKind sk = spell.getSpellKind();
		if (sk == null)
			return describeBlank(spell);
		final RunicKind booster = RunicKind.VANILLA;
		final ColoredStringList<IColor> buf = ColoredStringList.create();
		switch (sk) {
		case BLOOD_LUST:
		case CRUMBLE_WALL:
		case FINGER_OF_DEATH:
		case DARK_INVOCATION:
		case LAY_EGG:
			Global.errLog(Tags.GAME,
					"Description of " + sk + " should not be requested, as it shouldn't be player-usable");
			break;
		case DRAGON_BREATH:
			describeDragonBreath(buf, booster, spell, thisOrYour);
			break;
		case FIREBOLT:
		case DRAGON_SLAYING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case UNDEAD_SLAYING:
			describeProjectileSpell(buf, booster, spell, sk.toProjectileSpellKind(), thisOrYour);
			break;
		case FORCE:
			describeForce(buf, spell);
			break;
		case HEALTH:
			describeHealth(buf, spell);
			break;
		case LIGHTNING:
			describeLightning(buf, spell);
			break;
		case MAGIC_DRAIN:
			describeMagicDrain(buf, spell);
			break;
		case PARALYSIS:
			describeParalysis(buf, booster, spell, thisOrYour);
			break;
		case POISON:
			describePoison(buf, spell);
			break;
		case PROTECTION:
			describeProtection(buf, spell);
			break;
		case QUIETUS:
			describeQuietus(buf, booster, spell, thisOrYour);
			break;
		case RAISE_SKELETON:
			describeRaiseSkeleton(buf, booster, spell, thisOrYour);
			break;
		case SLOWNESS:
			describeSlowness(buf, booster, spell, thisOrYour);
			break;
		case TELEPORTATION:
			describeTeleportation(buf, booster, spell, thisOrYour);
			break;
		case VAMPIRISM:
			describeVampirism(buf, booster, spell, thisOrYour);
			break;
		}
		return buf;
	}

	ColoredStringList<IColor> describeBoost(@SuppressWarnings("unused") IAnimate ae, Spell spell, RunicKind rk) {
		final ColoredStringList<IColor> buf = ColoredStringList.create();
		if (spell.isBlank()) {
			buf.addText("Putting this ");
			buf.addColoredText(encloser.messages.presentRunicKind(rk), rk.getColor());
			buf.addText(" runic on your ");
			addSpellLevel(buf, spell);
			buf.addText("blank spell would ");
			if (rk == RunicKind.VANILLA) {
				buf.addText("make it a ");
				addSpellLevel(buf, spell.boost());
				buf.addText(
						"blank spell, which would still be unusable; but which would be more powerful once turned into a non-blank spell.");
			} else {
				buf.addText("turn it into a");
				final boolean added = addSpellLevel(buf, spell);
				final SpellKind sk = rk.toSpellKind();
				assert sk != null;
				final String spellDesc = encloser.messages.presentSpellKind(sk);
				if (!added && EnglishMessages.startsWithVowel(spellDesc))
					buf.addText("n");
				buf.addText(" ");
				buf.addColoredText(spellDesc, sk.getIColor(SpellColorClient.TEXT));
				buf.addText(" spell.");
			}
		} else {
			final boolean thisOrYour = false; /* Your */
			final SpellKind sk = spell.getSpellKind();
			assert sk != null;
			final int effectiveLevel = spell.getEffectiveLevel();
			switch (sk) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case FINGER_OF_DEATH:
			case DARK_INVOCATION:
			case LAY_EGG:
				Global.errLog(Tags.GAME,
						"Description of boost of " + sk + " should not be requested, as it shouldn't be player-usable");
				break;
			case DRAGON_BREATH:
			case FIREBOLT:
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING: {
				assert sk.damageVaries();
				final int damage = SpellKind.getDamage(sk, effectiveLevel);
				final int nextDamage = SpellKind.getDamage(sk, effectiveLevel + 1);
				describeDamageAndDamageBoostShort(buf, rk, spell, damage, nextDamage, thisOrYour);
				break;
			}
			case LIGHTNING: {
				assert sk.damageVaries();
				final IDamage damage = LightningSolver.getLightningDamage(effectiveLevel);
				final IDamage nextDamage = LightningSolver.getLightningDamage(effectiveLevel + 1);
				describeRangeDamageBoost(buf, rk, spell, damage, nextDamage, thisOrYour);
				break;
			}
			case MAGIC_DRAIN: {
				assert sk.damageVaries();
				addBoostPrelude(buf, rk, spell, thisOrYour);
				buf.addColoredText("increase the number of drained spells", Colors.DESCRIPTION_POSITIVE);
				buf.addText(" from ");
				final int level = spell.getEffectiveLevel();
				buf.addText(String.valueOf(level), Colors.DESCRIPTION_POSITIVE);
				buf.addText(" to ");
				buf.addText(String.valueOf(level + 1), Colors.DESCRIPTION_POSITIVE);
				buf.addText(".");
				break;
			}
			case FORCE: {
				addBoostPrelude(buf, rk, spell, thisOrYour);
				buf.addColoredText("increase the distance", Colors.DESCRIPTION_POSITIVE);
				buf.addText(" by which an opponent is pushed back from ");
				final int distance = ForceSolver.getForceFlyingDistance(null, effectiveLevel);
				buf.addColoredText(String.valueOf(distance), Colors.DESCRIPTION_POSITIVE);
				buf.addText(" cell");
				if (1 < distance)
					buf.addText("s");
				final int nextDistance = ForceSolver.getForceFlyingDistance(null, effectiveLevel + 1);
				buf.addText(" to ");
				buf.addColoredText(String.valueOf(nextDistance), Colors.DESCRIPTION_POSITIVE);
				buf.addText(" cell");
				if (1 < nextDistance)
					buf.addText("s");
				buf.addText(".");
				break;
			}
			case HEALTH:
			case VAMPIRISM: {
				addBoostPrelude(buf, rk, spell, thisOrYour);
				final boolean health = sk == SpellKind.HEALTH;
				final String what = health ? "health restoration" : "hit points transfer";
				buf.addColoredText("increase " + what, Colors.DESCRIPTION_POSITIVE);
				buf.addText(" from ");
				final int amount = health ? SpellKind.getHealthAmount(effectiveLevel)
						: SpellKind.getDamage(sk, effectiveLevel);
				buf.addColoredText(String.valueOf(amount), Colors.DESCRIPTION_POSITIVE);
				buf.addText(" hit point");
				if (1 < amount)
					buf.addText("s");
				final int nextAmount = health ? SpellKind.getHealthAmount(effectiveLevel + 1)
						: SpellKind.getDamage(sk, effectiveLevel + 1);
				buf.addText(" to ");
				buf.addColoredText(String.valueOf(nextAmount), Colors.DESCRIPTION_POSITIVE);
				buf.addText(" hit point");
				if (1 < nextAmount)
					buf.addText("s");
				buf.addText(".");
				break;
			}
			case POISON:
				describePoisonBoost(buf, spell);
				break;
			case PROTECTION: {
				addBoostPrelude(buf, rk, spell, thisOrYour);
				buf.addText("increase the damage absorption from ");
				final int amount = SpellKind.getProtectionAmount(effectiveLevel);
				buf.addColoredText(String.valueOf(amount), Colors.DESCRIPTION_DURATION);
				buf.addText(" hit point");
				if (1 < amount)
					buf.addText("s");
				buf.addText(" to ");
				final int nextAmount = SpellKind.getProtectionAmount(effectiveLevel + 1);
				buf.addColoredText(String.valueOf(nextAmount), Colors.DESCRIPTION_DURATION);
				buf.addText(" hit point");
				if (1 < nextAmount)
					buf.addText("s");
				buf.addText(".");
				break;
			}
			case PARALYSIS:
			case SLOWNESS:
				describeDurationAndDurationBoost(buf, rk, spell, thisOrYour);
				break;
			case QUIETUS:
			case RAISE_SKELETON:
			case TELEPORTATION:
				describeCooldownAndCooldownBoost(buf, rk, spell, thisOrYour);
				break;
			}
		}
		return buf;
	}

	private ColoredStringList<IColor> describeBlank(Spell spell) {
		final ColoredStringList<IColor> buf = ColoredStringList.create();
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell is blank: it isn't ");
		buf.addColoredText("engraved with any word of power yet", Colors.DESCRIPTION_NEGATIVE);
		buf.addText(", which makes it unusable. Apply a ");
		buf.addColoredText("branded runic", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" to turn it into ");
		buf.addColoredText("an effective spell", Colors.DESCRIPTION_POSITIVE);
		buf.addText(".");
		return buf;
	}

	private void describeDragonBreath(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			boolean thisOrYour) {
		assert spell.getSpellKind() == SpellKind.DRAGON_BREATH;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText(
				"dragon breath spell is a gift of venerable dragons to humanity. Dragons first taught it to elvish mages during the High Pass battle against chaos legions.");
		buf.addText(" When cast, a whirling ");
		buf.addColoredText("cone of burning fire", Colors.DESCRIPTION_DAMAGE);
		buf.addText(" is released, that deals ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int damage = SpellKind.getDamage(SpellKind.DRAGON_BREATH, effectiveLevel);
		buf.addColoredText(String.valueOf(damage), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" damage");
		buf.addText(".");
		buf.addEmptyLine();
		final int nextDamage = SpellKind.getDamage(SpellKind.DRAGON_BREATH, effectiveLevel + 1);
		describeDamageBoost(buf, booster, spell, nextDamage, thisOrYour);
	}

	private static void describeForce(ColoredStringList<IColor> buf, Spell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.FORCE;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("force", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" is one of the most common elementary spells. Elvish mages were well known for mastering it.");
		buf.addText(" When cast, the target is pushed back by ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int flyingDistance = ForceSolver.getForceFlyingDistance(null, effectiveLevel);
		buf.addColoredText(String.valueOf(flyingDistance), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" cell");
		if (1 < flyingDistance)
			buf.addText("s");
		buf.addText(".");
		buf.addEmptyLine();
		assert spell.getSpellKind().damageVaries();
		buf.addText("Boosting this spell would increase the distance to ");
		final int nextAmount = ForceSolver.getForceFlyingDistance(null, effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextAmount), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" cell");
		if (1 < nextAmount)
			buf.addText("s");
		buf.addText(".");
	}

	private static void describeHealth(ColoredStringList<IColor> buf, Spell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.HEALTH;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("health", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" is one of the most common spells. It is usually learnt by monks or priests.");
		buf.addText(" When cast (on you, an ally, or an opponent), the target's health is ");
		buf.addColoredText("restored", Colors.DESCRIPTION_PROTECTION);
		buf.addText(" by ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int amount = SpellKind.getHealthAmount(effectiveLevel);
		buf.addColoredText(String.valueOf(amount), Colors.DESCRIPTION_PROTECTION);
		buf.addText(" hit point");
		if (1 < amount)
			buf.addText("s");
		buf.addText(".");
		buf.addEmptyLine();
		assert sk.damageVaries();
		buf.addText("Boosting this spell would increase health restoration to ");
		final int nextAmount = SpellKind.getHealthAmount(effectiveLevel);
		buf.addColoredText(String.valueOf(nextAmount), Colors.DESCRIPTION_PROTECTION);
		buf.addText(" hit point");
		if (1 < nextAmount)
			buf.addText("s");
		buf.addText(".");
	}

	private static void describeLightning(ColoredStringList<IColor> buf, Spell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.LIGHTNING;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText(" spell of ");
		buf.addColoredText("lightning", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" is an elementary spell. When cast, a ");
		buf.addColoredText("streak of lightning", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" is fired at the opponent, without being stopped by obstacles.");
		buf.addEmptyLine();
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText(" spell deals ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final IDamage damage = LightningSolver.getLightningDamage(effectiveLevel);
		/* Ring not taken into account: intended */
		describeDamageRange(buf, damage.getMin(), damage.getMax());
		buf.addText(".");
		buf.addEmptyLine();
		assert spell.getSpellKind().damageVaries();
		buf.addText("Boosting this spell would make this spell deal from ");
		final IDamage nextDamage = LightningSolver.getLightningDamage(effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextDamage.getMin()), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" to ");
		buf.addColoredText(String.valueOf(nextDamage.getMax()), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" damage");
		buf.addText(".");
	}

	private static void describeMagicDrain(ColoredStringList<IColor> buf, Spell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.MAGIC_DRAIN;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText(" spell of ");
		buf.addColoredText("magic drain", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" was independently discovered by orcs shamans and by worshipers of the " + Gods.RUTHBAGA.present()
				+ " goddess.");
		buf.addEmptyLine();
		buf.addText("When cast on a spellcaster, this spell ");
		buf.addText("drains ", Colors.DESCRIPTION_POSITIVE);
		final int level = spell.getEffectiveLevel();
		buf.addText(String.valueOf(level), Colors.DESCRIPTION_POSITIVE);
		buf.addText(" of the spellcaster's spells", Colors.DESCRIPTION_POSITIVE);
		buf.addText(", hereby forcing him to wait for the cooldown to wear down again.");
		buf.addEmptyLine();
		assert spell.getSpellKind().damageVaries();
		buf.addText("Boosting this spell would make it drain ");
		buf.addColoredText(String.valueOf(level + 1), Colors.DESCRIPTION_POSITIVE);
		buf.addText(" spells at once.");
	}

	private void describeParalysis(ColoredStringList<IColor> buf, RunicKind booster, Spell spell, boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.PARALYSIS;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("paralysis", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" is a powerful spell. Elvish mages were well known for mastering it.");
		buf.addText(" When cast, the target is paralyzed during ");
		final int effectiveLevel = spell.getEffectiveLevel();
		buf.addColoredText(String.valueOf(effectiveLevel), Colors.DESCRIPTION_DURATION);
		buf.addText(" turn");
		if (1 < effectiveLevel)
			buf.addText("s");
		buf.addText(" (during those turns, enemies are ");
		buf.addColoredText("automatically hit", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" and ");
		buf.addColoredText("suffer thrice damage).", Colors.DESCRIPTION_POSITIVE);
		buf.addEmptyLine();
		describeDurationBoost(buf, booster, spell, thisOrYour);
	}

	private void describeProjectileSpell(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			ProjectileSpellKind psk, boolean thisOrYour) {
		switch (psk) {
		case FIREBOLT:
			buf.addText(
					"This spell of firebolt is one of the most common spells. Yet it is a very effective elementary spell: when cast, a ");
			buf.addColoredText("ball of burning fire", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" is released on the opponent.");
			break;
		case DRAGON_SLAYING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case UNDEAD_SLAYING:
			buf.addText("This spell of ");
			switch (psk.toSlayingKind()) {
			case DRAGON:
				buf.addColoredText("dragon", Colors.DESCRIPTION_POSITIVE);
				break;
			case ORC_N_GOBS_N_TROLLS:
				buf.addColoredText("orc'n gobs'n trolls", Colors.DESCRIPTION_POSITIVE);
				break;
			case UNDEAD:
				buf.addColoredText("undead", Colors.DESCRIPTION_POSITIVE);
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
		final int effectiveLevel = spell.getEffectiveLevel();
		final SpellKind sk = spell.getSpellKind();
		assert sk != null;
		final int damage = SpellKind.getDamage(sk, effectiveLevel);
		final int nextDamage = SpellKind.getDamage(sk, effectiveLevel + 1);
		describeDamageAndDamageBoost(buf, booster, spell, damage, nextDamage, thisOrYour);
	}

	private static void describePoison(ColoredStringList<IColor> buf, Spell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.POISON;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("poison", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" is a particularly nasty spell that was created by chaos-imbued humanoid rats.");
		buf.addText(" When cast, the target gets poisoned during ");
		final int effectiveLevel = spell.getEffectiveLevel();
		buf.addColoredText(String.valueOf(effectiveLevel), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" turn");
		if (1 < effectiveLevel)
			buf.addText("s");
		buf.addText(
				". Each turn, the target will suffer as many damage as the poison's remaining duration; for a total of ");
		final int damage = Spell.SpellKind.getDamage(sk, effectiveLevel);
		buf.addColoredText(String.valueOf(damage), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" damage");
		buf.addEmptyLine();
		assert sk.durationVaries();
		describePoisonBoost(buf, spell);
	}

	private static void describePoisonBoost(ColoredStringList<IColor> buf, Spell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.POISON;
		buf.addText("Boosting this ");
		buf.addColoredText("poison", sk.getIColor(SpellColorClient.TEXT));
		final int effectiveLevel = spell.getEffectiveLevel();
		buf.addText(" spell would increase the poisoning's duration to ");
		buf.addColoredText(String.valueOf(effectiveLevel + 1), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" turns, and it would increase the total damage to ");
		final int nextDamage = Spell.SpellKind.getDamage(sk, effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextDamage), Colors.DESCRIPTION_DAMAGE);
		buf.addText(".");
	}

	private void describeProtection(ColoredStringList<IColor> buf, Spell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.PROTECTION;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		final IColor ic = sk.getIColor(SpellColorClient.TEXT);
		buf.addColoredText("protection", ic);
		buf.addText(" was first mastered by elvish mages and was later on learnt by human priests.");
		buf.addText(" When cast, the target gets ");
		buf.addColoredText("surrounded by a shielding haze", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" that will ");
		buf.addColoredText("absorb", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int amount = SpellKind.getProtectionAmount(effectiveLevel);
		buf.addColoredText(String.valueOf(amount), Colors.DESCRIPTION_PROTECTION);
		buf.addText(" damage.");
		buf.addEmptyLine();
		buf.addText("Boosting this spell would increase damage absorption to ");
		final int nextAmount = SpellKind.getProtectionAmount(effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextAmount), Colors.DESCRIPTION_PROTECTION);
		buf.addText(" damage.");
	}

	private void describeQuietus(ColoredStringList<IColor> buf, RunicKind booster, Spell spell, boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("quietus", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(
				" is so old that its origins are lost. Dark elves claim they invented it, but chaos admirers claim their god is the sole master of this spell; so who knows…");
		buf.addText(" When cast, the target is ");
		buf.addColoredText("instantly killed", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" and you ");
		buf.addText("suffer as many damage", Colors.DESCRIPTION_NEGATIVE);
		buf.addText(" as the target (leaving you at a minimum of one hit point).");
		buf.addEmptyLine();
		describeCooldownAndCooldownBoost(buf, booster, spell, thisOrYour);
	}

	private void describeRaiseSkeleton(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.RAISE_SKELETON;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("skeleton raising", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" is one of the first accomplishment in the never ending quest of power of necromancers.");
		buf.addText(" When cast on a cell on which a corpse is buried (visible in the preview), ");
		buf.addColoredText("an ally skeleton", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" will raise and be under your command!");
		buf.addEmptyLine();
		describeCooldownAndCooldownBoost(buf, booster, spell, thisOrYour);
		buf.addText(" In addition, it would increase the number of skeletons you can simultaneously control from ");
		final int effectiveLevel = spell.getEffectiveLevel();
		buf.addText(String.valueOf(SpellKind.getMaxSkeletons(effectiveLevel)), Colors.DESCRIPTION_POSITIVE);
		buf.addText(" to ");
		buf.addText(String.valueOf(SpellKind.getMaxSkeletons(effectiveLevel + 1)), Colors.DESCRIPTION_POSITIVE);
		buf.addText(".");
	}

	private void describeSlowness(ColoredStringList<IColor> buf, RunicKind booster, Spell spell, boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.SLOWNESS;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("slowness", EffectKind.SLOWNESS.toColor(1, EffectColorClient.DESCRIPTION_TEXT));
		buf.addText(" is one the first spell practiced by wizard apprentices.");
		buf.addText(" When cast, the target's speed gets ");
		buf.addColoredText("reduced by 50%", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" during ");
		final int duration = spell.getDuration();
		buf.addColoredText(String.valueOf(duration), Colors.DESCRIPTION_DURATION);
		buf.addText(" turn");
		if (1 < duration)
			buf.addText("s");
		buf.addEmptyLine();
		describeDurationBoost(buf, booster, spell, thisOrYour);
	}

	private void describeTeleportation(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.TELEPORTATION;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		final IColor c = sk.getIColor(SpellColorClient.TEXT);
		buf.addColoredText("teleportation", c);
		buf.addText(" is a versatile spell, that allows to ");
		buf.addColoredText("teleport", c);
		buf.addText(" the caster, an ally, an opponent, or a thing.");
		buf.addText(" The affected element is teleported away to a random location in the current level.");
		buf.addEmptyLine();
		describeCooldownAndCooldownBoost(buf, booster, spell, thisOrYour);
	}

	private void describeVampirism(ColoredStringList<IColor> buf, RunicKind booster, Spell spell, boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.VAMPIRISM;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("vampirism", sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" is one the many spells of a necromancer's arsenal.");
		buf.addText(" When cast, at most ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int damage = Spell.SpellKind.getDamage(sk, effectiveLevel);
		buf.addColoredText(String.valueOf(damage), Colors.DESCRIPTION_POSITIVE);
		buf.addText(" hit point");
		if (1 < damage)
			buf.addText("s");
		buf.addText(" is transferred from the target to you.");
		buf.addEmptyLine();
		addBoostPrelude(buf, booster, spell, thisOrYour);
		buf.addText("increase the maximum amount of transferred hit points to ");
		final int nextDamage = Spell.SpellKind.getDamage(sk, effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextDamage), Colors.DESCRIPTION_POSITIVE);
		buf.addText(".");
	}

	private void describeDurationBoost(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk.durationVaries();
		addBoostPrelude(buf, booster, spell, thisOrYour);
		buf.addText("increase its duration to ");
		final int nextDuration = spell.boost().getDuration();
		buf.addColoredText(String.valueOf(nextDuration), Colors.DESCRIPTION_DURATION);
		buf.addText(" turn");
		if (1 < nextDuration)
			buf.addText("s");
		buf.addText(".");
	}

	private void describeDurationAndDurationBoost(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk != null && sk.durationVaries();
		addBoostPrelude(buf, booster, spell, thisOrYour);
		buf.addText("increase its duration from ");
		final int duration = spell.getDuration();
		buf.addColoredText(String.valueOf(duration), Colors.DESCRIPTION_DURATION);
		buf.addText(" turn");
		if (1 < duration)
			buf.addText("s");
		buf.addText(" to ");
		final int nextDuration = spell.boost().getDuration();
		buf.addColoredText(String.valueOf(nextDuration), Colors.DESCRIPTION_DURATION);
		buf.addText(" turn");
		if (1 < nextDuration)
			buf.addText("s");
		buf.addText(".");
	}

	private void describeCooldownAndCooldownBoost(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk != null && sk.cooldownVaries();
		addBoostPrelude(buf, booster, spell, thisOrYour);
		buf.addColoredText("decrease its cooldown time", Colors.DESCRIPTION_POSITIVE);
		final int cooldown = spell.getFormalCooldown();
		buf.addText(" from ");
		buf.addColoredText(String.valueOf(cooldown), Colors.DESCRIPTION_DURATION);
		buf.addText(" turn");
		if (1 < cooldown)
			buf.addText("s");
		buf.addText(" to ");
		final int nextCooldown = spell.boost().getFormalCooldown();
		buf.addColoredText(String.valueOf(nextCooldown), Colors.DESCRIPTION_DURATION);
		buf.addText(" turn");
		if (1 < cooldown)
			buf.addText("s");
		buf.addText(".");
	}

	private void describeDamageAndDamageBoost(ColoredStringList<IColor> buf, RunicKind booster, Spell spell, int damage,
			int nextDamage, boolean thisOrYour) {
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell deals ");
		buf.addColoredText(String.valueOf(damage), Colors.DESCRIPTION_DAMAGE);
		buf.addText(" damage");
		buf.addText(".");
		buf.addEmptyLine();
		describeDamageBoost(buf, booster, spell, nextDamage, thisOrYour);
	}

	private void describeDamageAndDamageBoostShort(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			int damage, int nextDamage, boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk != null && sk.damageVaries();
		addBoostPrelude(buf, booster, spell, thisOrYour);
		if (damage == nextDamage)
			buf.addColoredText("do nothing", Colors.DESCRIPTION_NEGATIVE);
		else {
			buf.addColoredText("increase its damage", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" from ");
			buf.addColoredText(String.valueOf(damage), Colors.DESCRIPTION_DAMAGE);
			buf.addText(" to ");
			buf.addColoredText(String.valueOf(nextDamage), Colors.DESCRIPTION_DAMAGE);
			buf.addText(".");
		}
	}

	private void describeDamageBoost(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			final int nextDamage, boolean thisOrYour) {
		assert !spell.isBlank() && spell.getSpellKind().damageVaries();
		addBoostPrelude(buf, booster, spell, thisOrYour);
		buf.addColoredText("increase the damage", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" it deals to ");
		buf.addColoredText(String.valueOf(nextDamage), Colors.DESCRIPTION_DAMAGE);
		buf.addText(".");
	}

	private void describeRangeDamageBoost(ColoredStringList<IColor> buf, RunicKind booster, Spell spell,
			IDamage damage, IDamage nextDamage, boolean thisOrYour) {
		final SpellKind sk = spell.getSpellKind();
		assert sk != null && sk.damageVaries();
		addBoostPrelude(buf, booster, spell, thisOrYour);
		buf.addColoredText("increase its damage", Colors.DESCRIPTION_POSITIVE);
		buf.addText(" from ");
		describeDamageRange2(buf, damage.getMin(), damage.getMax());
		buf.addText(" to ");
		describeDamageRange2(buf, nextDamage.getMin(), nextDamage.getMax());
		buf.addText(".");
	}

	private void addBoostPrelude(ColoredStringList<IColor> buf, RunicKind booster, Spell spell, boolean thisOrYour) {
		final /* @Nullable */ SpellKind sk = spell.getSpellKind();
		buf.addText("Boosting ");
		buf.addText(thisOrYour ? "this" : "your");
		buf.addText(" ");
		addSpellLevel(buf, spell);
		buf.addColoredText(encloser.messages.presentSpellKind(sk),
				sk == null ? null : sk.getIColor(SpellColorClient.TEXT));
		buf.addText(" spell");
		if (sk != null && booster != RunicKind.VANILLA && booster != RunicKind.ofSpellKind(sk)) {
			buf.addText(" with a ");
			buf.addColoredText(encloser.messages.presentRunicKind(booster), booster.getColor());
			buf.addText(" runic");
		}
		buf.addText(" would ");
	}

	private static void describeDamageRange(ColoredStringList<IColor> buf, int min, int max) {
		if (min == max) {
			buf.addColoredText(String.valueOf(min), Colors.DESCRIPTION_DAMAGE);
		} else {
			buf.addText("from ");
			buf.addColoredText(String.valueOf(min), Colors.DESCRIPTION_DAMAGE);
			buf.addText(" to ");
			buf.addColoredText(String.valueOf(max), Colors.DESCRIPTION_DAMAGE);
		}
		buf.addText(" damage");
	}

	private static void describeDamageRange2(ColoredStringList<IColor> buf, int min, int max) {
		if (min == max) {
			buf.addColoredText(String.valueOf(min), Colors.DESCRIPTION_DAMAGE);
		} else {
			buf.addColoredText(String.valueOf(min), Colors.DESCRIPTION_DAMAGE);
			buf.addText("-");
			buf.addColoredText(String.valueOf(max), Colors.DESCRIPTION_DAMAGE);
		}
	}

	private static boolean addSpellLevel(ColoredStringList<IColor> buf, Spell s) {
		return addSpellLevel(buf, s.getDisplayedLevel());
	}

	/** @return Whether something was added */
	private static boolean addSpellLevel(ColoredStringList<IColor> buf, int displayedLevel) {
		if (0 < displayedLevel) {
			/* Color consistent with EnglishRingsDescription::addRingLevel */
			buf.addColoredText("+", Colors.DESCRIPTION_DAMAGE);
			buf.addColoredText(String.valueOf(displayedLevel), Colors.DESCRIPTION_DAMAGE);
			buf.addText(" ");
			return true;
		} else
			return false;
	}

}
