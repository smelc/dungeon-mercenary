package com.hgames.shared.messages.english;

import static com.hgames.shared.messages.IDescriptions.Skeleton.DAMAGE;
import static com.hgames.shared.messages.IDescriptions.Skeleton.DURATION;
import static com.hgames.shared.messages.IDescriptions.Skeleton.NEGATIVE;
import static com.hgames.shared.messages.IDescriptions.Skeleton.POSITIVE;
import static com.hgames.shared.messages.IDescriptions.Skeleton.PROTECTION;

import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.ProjectileSpellKind;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.force.ForceSolver;
import com.hgames.shared.attack.LightningSolver;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeaponDamage;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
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

	List<IColoredString<IColor>> describeSpell(IAnimate ae, ISpell spell) {
		final ColoredStringList<IColor> buf = ColoredStringList.create();
		final SpellKind sk = spell.getSpellKind();
		switch (sk) {
		case BLOOD_LUST:
			Global.errLog(Tags.GAME,
					"Description of " + sk + " should not be requested, as it shouldn't be player-usable");
			break;
		case DRAGON_BREATH:
			describeDragonBreath(buf, spell);
			break;
		case FIREBOLT:
		case DRAGON_SLAYING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case UNDEAD_SLAYING:
			describeProjectileSpell(buf, spell, sk.toProjectileSpellKind());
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
		case PARALYSIS:
			describeParalysis(buf, spell);
			break;
		case POISON:
			describePoison(buf, spell);
			break;
		case PROTECTION:
			describeProtection(buf, spell);
			break;
		case QUIETUS:
			describeQuietus(buf, spell);
			break;
		case RAISE_SKELETON:
			describeRaiseSkeleton(buf, spell);
			break;
		case SLOWNESS:
			describeSlowness(buf, spell);
			break;
		case TELEPORTATION:
			describeTeleportation(buf, spell);
			break;
		case VAMPIRISM:
			describeVampirism(buf, spell);
			break;
		}
		return buf;
	}

	ColoredStringList<IColor> describeBoost(IAnimate ae, ISpell spell, RunicKind rk) {
		final ColoredStringList<IColor> buf = ColoredStringList.create();
		if (spell.isBlank()) {
			buf.addText("Putting this ");
			buf.addColoredText(encloser.messages.presentRunicKind(rk), rk.getColor());
			buf.addText(" rune on this ");
			addSpellLevel(buf, spell);
			buf.addText("blank spell would");
			if (rk == RunicKind.VANILLA) {
				buf.addText("turn it into a ");
				addSpellLevel(buf, spell.boost());
				buf.addText(
						"blank spell, which would still be unusable; but which would be more powerful once turned into a non-blank spell.");
			} else {
				buf.addText("turn this spell into a ");
				addSpellLevel(buf, spell);
				final SpellKind sk = spell.getSpellKind();
				buf.addColoredText(encloser.messages.en_presentSpellKind(sk), sk.getIColor());
				buf.addText(" spell.");
			}
		} else {
			assert rk == RunicKind.VANILLA;

			final SpellKind sk = spell.getSpellKind();
			final int effectiveLevel = spell.getEffectiveLevel();
			switch (sk) {
			case BLOOD_LUST:
				Global.errLog(Tags.GAME, "Description of boost of " + sk
						+ " should not be requested, as it shouldn't be player-usable");
				break;
			case DRAGON_BREATH: {
				final int damage = SpellKind.getVanillaBreathDamagae(effectiveLevel);
				final int nextDamage = SpellKind.getVanillaBreathDamagae(effectiveLevel + 1);
				describeDamageAndDamageBoostShort(buf, spell, damage, nextDamage);
				break;
			}
			case FIREBOLT:
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING: {
				assert sk.damageVaries();
				final ProjectileSpellKind psk = spell.getSpellKind().toProjectileSpellKind();
				assert psk != null;
				final boolean firebolt = psk == ProjectileSpellKind.FIREBOLT;
				final int damage = SpellKind.getFireboltOrSlayingDamage(firebolt, effectiveLevel);
				final int nextDamage = SpellKind.getFireboltOrSlayingDamage(firebolt, effectiveLevel + 1);
				describeDamageAndDamageBoostShort(buf, spell, damage, nextDamage);
				break;
			}
			case LIGHTNING: {
				assert sk.damageVaries();
				final IWeaponDamage damage = LightningSolver.getLightningDamages(effectiveLevel);
				final IWeaponDamage nextDamage = LightningSolver.getLightningDamages(effectiveLevel + 1);
				describeRangeDamageBoost(buf, spell, damage, nextDamage);
				break;
			}
			case FORCE: {
				addBoostPrelude(buf, spell);
				buf.addColoredText("increase the distance", POSITIVE);
				buf.addText("by which an opponent is pushed back from ");
				final int distance = ForceSolver.getForceFlyingDistance(effectiveLevel);
				buf.addColoredText(String.valueOf(distance), POSITIVE);
				buf.addText(" cell");
				if (1 < distance)
					buf.addText("s");
				final int nextDistance = ForceSolver.getForceFlyingDistance(effectiveLevel + 1);
				buf.addText(" to ");
				buf.addColoredText(String.valueOf(nextDistance), POSITIVE);
				buf.addText(" cell");
				if (1 < nextDistance)
					buf.addText("s");
				buf.addText(".");
				break;
			}
			case HEALTH:
			case VAMPIRISM: {
				addBoostPrelude(buf, spell);
				final boolean health = sk == SpellKind.HEALTH;
				final String what = health ? "health restoration" : "hit points transfer";
				buf.addColoredText("increase " + what, POSITIVE);
				buf.addText(" from");
				final int amount = health ? SpellKind.getHealthAmount(effectiveLevel)
						: SpellKind.getVampirismAmount(effectiveLevel);
				buf.addColoredText(String.valueOf(amount), POSITIVE);
				buf.addText(" hit point");
				if (1 < amount)
					buf.addText("s");
				final int nextAmount = health ? SpellKind.getHealthAmount(effectiveLevel + 1)
						: SpellKind.getVampirismAmount(effectiveLevel + 1);
				buf.addText(" to ");
				buf.addColoredText(String.valueOf(nextAmount), POSITIVE);
				buf.addText(" hit point");
				if (1 < nextAmount)
					buf.addText("s");
				buf.addText(".");
				break;
			}
			case POISON:
				describePoisonBoost(buf, spell);
				break;
			case PARALYSIS:
			case PROTECTION:
			case SLOWNESS:
				describeDurationAndDurationBoost(buf, spell);
				break;
			case QUIETUS:
			case RAISE_SKELETON:
			case TELEPORTATION:
				describeCooldownAndCooldownBoost(buf, spell);
				break;
			}
		}
		return buf;
	}

	private void describeDragonBreath(ColoredStringList<IColor> buf, ISpell spell) {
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

	private static void describeForce(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.FORCE;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("force", sk.getIColor());
		buf.addText(
				" is one of the most common elementary spells. Elvish mages were well known for mastering it.");
		buf.addText(" When cast, the target is pushed back by ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int flyingDistance = ForceSolver.getForceFlyingDistance(effectiveLevel);
		buf.addColoredText(String.valueOf(flyingDistance), DAMAGE);
		buf.addText(" cell");
		if (1 < flyingDistance)
			buf.addText("s");
		buf.addText(".");
		buf.addEmptyLine();
		assert spell.getSpellKind().damageVaries();
		buf.addText("Boosting this spell would increase the distance to ");
		final int nextAmount = ForceSolver.getForceFlyingDistance(effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextAmount), DAMAGE);
		buf.addText(" cell");
		if (1 < nextAmount)
			buf.addText("s");
		buf.addText(".");
	}

	private static void describeHealth(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.HEALTH;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("health", sk.getIColor());
		buf.addText(" is one of the most common spells. It is usually learnt by monks or priests.");
		buf.addText(" When cast (on you, an ally, or an opponent), the target's health is ");
		buf.addColoredText("restored", PROTECTION);
		buf.addText(" by ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int amount = SpellKind.getHealthAmount(effectiveLevel);
		buf.addColoredText(String.valueOf(amount), PROTECTION);
		buf.addText(" hit point");
		if (1 < amount)
			buf.addText("s");
		buf.addText(".");
		buf.addEmptyLine();
		assert sk.damageVaries();
		buf.addText("Boosting this spell would increase health restoration to ");
		final int nextAmount = SpellKind.getHealthAmount(effectiveLevel);
		buf.addColoredText(String.valueOf(nextAmount), PROTECTION);
		buf.addText(" hit point");
		if (1 < amount)
			buf.addText("s");
		buf.addText(".");
	}

	private static void describeLightning(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.LIGHTNING;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText(" spell of ");
		buf.addColoredText("lightning", sk.getIColor());
		buf.addText("is an elementary spell. When cast, a ");
		buf.addColoredText("streak of lightning", POSITIVE);
		buf.addText(" is fired at the opponent, without being stopped by obstacles.");
		buf.addEmptyLine();
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText(" spell deals ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final IWeaponDamage damage = LightningSolver.getLightningDamages(effectiveLevel);
		describeDamageRange(buf, damage.getMin(), damage.getMax());
		buf.addText(".");
		buf.addEmptyLine();
		assert spell.getSpellKind().damageVaries();
		buf.addText("Boosting this spell would make this spell deal from ");
		final IWeaponDamage nextDamage = LightningSolver.getLightningDamages(effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextDamage.getMin()), DAMAGE);
		buf.addText(" to ");
		buf.addColoredText(String.valueOf(nextDamage.getMax()), DAMAGE);
		buf.addText(" damage");
		if (1 < nextDamage.getMax())
			buf.addText("s");
		buf.addText(".");
	}

	private void describeParalysis(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.PARALYSIS;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("paralysis", sk.getIColor());
		buf.addText(" is a powerful spell. Elvish mages were well known for mastering it.");
		buf.addText(" When cast, the target is paralyzed during ");
		final int effectiveLevel = spell.getEffectiveLevel();
		buf.addColoredText(String.valueOf(effectiveLevel), DURATION);
		buf.addText(" turn");
		if (1 < effectiveLevel)
			buf.addText("s");
		buf.addText(" (during those turns, enemies are ");
		buf.addColoredText("automatically hit", POSITIVE);
		buf.addText(" and ");
		buf.addColoredText("suffer thrice damages).", POSITIVE);
		buf.addEmptyLine();
		describeDurationBoost(buf, spell);
	}

	private void describeProjectileSpell(ColoredStringList<IColor> buf, ISpell spell,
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
		final boolean firebolt = psk.toSlayingKind() == null;
		final int effectiveLevel = spell.getEffectiveLevel();
		final int damage = SpellKind.getFireboltOrSlayingDamage(firebolt, effectiveLevel);
		final int nextDamage = SpellKind.getFireboltOrSlayingDamage(firebolt, effectiveLevel + 1);
		describeDamageAndDamageBoost(buf, spell, damage, nextDamage);
	}

	private static void describePoison(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("poison", sk.getIColor());
		buf.addText(" is a particularly nasty spell that was created by chaos-imbued humanoid rats.");
		buf.addText(" When cast, the target gets poisoned during ");
		final int effectiveLevel = spell.getEffectiveLevel();
		buf.addColoredText(String.valueOf(effectiveLevel), DAMAGE);
		buf.addText(" turn");
		if (1 < effectiveLevel)
			buf.addText("s");
		buf.addText(
				". Each turn, the target will suffer as many damages as the poison's remaining duration; for a total of ");
		final int damage = ISpell.SpellKind.getPoisonCumulativeDamage(effectiveLevel);
		buf.addColoredText(String.valueOf(damage), DAMAGE);
		buf.addText(" damage");
		if (1 < damage)
			buf.addText("s");
		buf.addEmptyLine();
		assert sk.durationVaries();
		describePoisonBoost(buf, spell);
	}

	private static void describePoisonBoost(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.POISON;
		buf.addText("Boosting this ");
		buf.addColoredText("poison", sk.getIColor());
		final int effectiveLevel = spell.getEffectiveLevel();
		buf.addText(" spell would increase the poisoning's duration to ");
		buf.addColoredText(String.valueOf(effectiveLevel + 1), DAMAGE);
		buf.addText(" turns, and it would increase the total damage to ");
		final int nextDamage = ISpell.SpellKind.getPoisonCumulativeDamage(effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextDamage), DAMAGE);
		buf.addText(".");
	}

	private void describeProtection(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.PROTECTION;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("protection", sk.getIColor());
		buf.addText(" was first mastered by elvish mages and was later on learnt by human wizards.");
		buf.addText(" When cast, the target gets ");
		buf.addColoredText("protected", POSITIVE);
		buf.addText(" during ");
		final int duration = spell.getDuration();
		buf.addColoredText(String.valueOf(duration), DURATION);
		buf.addText(" turn");
		if (1 < duration)
			buf.addText("s");
		buf.addText(". When protected once, damages suffered are ");
		buf.addColoredText("reduced by 50%", POSITIVE);
		buf.addText("; when protected twice, damages suffered are ");
		buf.addColoredText("reduced by 33%", POSITIVE);
		buf.addText("; etc.");
		buf.addEmptyLine();
		describeDurationBoost(buf, spell);
	}

	private void describeQuietus(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("quietus", sk.getIColor());
		buf.addText(
				" is so old that its origins are lost. Dark elves claim they invented it, but chaos admirers claim their god is the sole master of this spell; so who knows…");
		buf.addText(" When cast, the target is ");
		buf.addColoredText("instantly killed", POSITIVE);
		buf.addText(".");
		buf.addEmptyLine();
		describeCooldownAndCooldownBoost(buf, spell);
	}

	private void describeRaiseSkeleton(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.RAISE_SKELETON;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("skeleton raising", sk.getIColor());
		buf.addText(
				" is one of the first accomplishment in the never ending quest of power of necromancers.");
		buf.addText(" When cast on a cell on which a corpse is buried (visible in the preview), ");
		buf.addColoredText("an ally skeleton", POSITIVE);
		buf.addText(" will raise and be under your command!");
		buf.addEmptyLine();
		describeCooldownAndCooldownBoost(buf, spell);
	}

	private void describeSlowness(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.SLOWNESS;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("slowness", TemporaryEffectKind.SLOWNESS.toColor(1));
		buf.addText(" is one the first spell practiced by wizard apprentices.");
		buf.addText(" When cast, the target's speed gets ");
		buf.addColoredText("reduced by 50%", POSITIVE);
		buf.addText(" during ");
		final int duration = spell.getDuration();
		buf.addColoredText(String.valueOf(duration), DURATION);
		buf.addText(" turn");
		if (1 < duration)
			buf.addText("s");
		buf.addEmptyLine();
		describeDurationBoost(buf, spell);
	}

	private void describeTeleportation(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.TELEPORTATION;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("teleportation", sk.getIColor());
		buf.addText(" is a versatile spell, that allows to ");
		buf.addColoredText("teleport", IColor.Impl.BLUE);
		buf.addText(" the caster, an ally, an opponent, or a thing.");
		buf.addText(" The affected element is teleported away to a random location in the current level.");
		buf.addEmptyLine();
		describeCooldownAndCooldownBoost(buf, spell);
	}

	private void describeVampirism(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk == SpellKind.VAMPIRISM;
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell of ");
		buf.addColoredText("vampirism", sk.getIColor());
		buf.addText(" is one the many spells of a necromancer's arsenal.");
		buf.addText(" When cast, at most ");
		final int effectiveLevel = spell.getEffectiveLevel();
		final int damage = ISpell.SpellKind.getVampirismAmount(effectiveLevel);
		buf.addColoredText(String.valueOf(damage), POSITIVE);
		buf.addText(" hit point");
		if (1 < damage)
			buf.addText("s");
		buf.addText(" is transferred from the target to you.");
		buf.addEmptyLine();
		addBoostPrelude(buf, spell);
		buf.addText("increase the maximum amount of transferred hit points to ");
		final int nextDamage = ISpell.SpellKind.getVampirismAmount(effectiveLevel + 1);
		buf.addColoredText(String.valueOf(nextDamage), POSITIVE);
		buf.addText(".");
	}

	private void describeDurationBoost(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk.durationVaries();
		addBoostPrelude(buf, spell);
		buf.addText("increase its duration to ");
		final int nextDuration = spell.boost().getDuration();
		buf.addColoredText(String.valueOf(nextDuration), DURATION);
		buf.addText(" turn");
		if (1 < nextDuration)
			buf.addText("s");
		buf.addText(".");
	}

	private void describeDurationAndDurationBoost(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk.durationVaries();
		addBoostPrelude(buf, spell);
		buf.addText("increase its duration from ");
		final int duration = spell.boost().getDuration();
		buf.addColoredText(String.valueOf(duration), DURATION);
		buf.addText(" turn");
		if (1 < duration)
			buf.addText("s");
		buf.addText(" to ");
		final int nextDuration = spell.boost().getDuration();
		buf.addColoredText(String.valueOf(nextDuration), DURATION);
		buf.addText(" turn");
		if (1 < nextDuration)
			buf.addText("s");
		buf.addText(".");
	}

	private void describeCooldownAndCooldownBoost(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		assert sk.cooldownVaries();
		addBoostPrelude(buf, spell);
		buf.addColoredText("decrease its cooldown time", POSITIVE);
		final int cooldown = spell.getFormalCooldown();
		buf.addText(" from ");
		buf.addColoredText(String.valueOf(cooldown), DURATION);
		buf.addText(" turn");
		if (1 < cooldown)
			buf.addText("s");
		buf.addText(" to ");
		final int nextCooldown = spell.boost().getFormalCooldown();
		buf.addColoredText(String.valueOf(nextCooldown), DURATION);
		buf.addText(" turn");
		if (1 < cooldown)
			buf.addText("s");
		buf.addText(".");
	}

	private void describeDamageAndDamageBoost(ColoredStringList<IColor> buf, ISpell spell, int damage,
			int nextDamage) {
		buf.addText("This ");
		addSpellLevel(buf, spell);
		buf.addText("spell deals ");
		buf.addColoredText(String.valueOf(damage), DAMAGE);
		buf.addText(" damage");
		if (1 < damage)
			buf.addText("s");
		buf.addText(".");
		buf.addEmptyLine();
		describeDamageBoost(buf, spell, damage, nextDamage);
	}

	private void describeDamageAndDamageBoostShort(ColoredStringList<IColor> buf, ISpell spell, int damage,
			int nextDamage) {
		final SpellKind sk = spell.getSpellKind();
		assert sk.damageVaries();
		addBoostPrelude(buf, spell);
		if (damage == nextDamage)
			buf.addColoredText("do nothing", NEGATIVE);
		else {
			buf.addColoredText("increase damage", POSITIVE);
			if (1 < damage)
				buf.addColoredText("s", POSITIVE);
			buf.addText(" from ");
			buf.addColoredText(String.valueOf(damage), POSITIVE);
			buf.addText(" to ");
			buf.addColoredText(String.valueOf(nextDamage), POSITIVE);
			buf.addText(".");
		}
	}

	private void describeDamageBoost(ColoredStringList<IColor> buf, ISpell spell, final int damage,
			final int nextDamage) {
		assert spell.getSpellKind().damageVaries();
		addBoostPrelude(buf, spell);
		buf.addColoredText("increase damage", POSITIVE);
		if (1 < damage)
			buf.addColoredText("s", POSITIVE);
		buf.addText(" to ");
		buf.addColoredText(String.valueOf(nextDamage), DAMAGE);
		buf.addText(".");
	}

	private void describeRangeDamageBoost(ColoredStringList<IColor> buf, ISpell spell, IWeaponDamage damage,
			IWeaponDamage nextDamage) {
		final SpellKind sk = spell.getSpellKind();
		assert sk.damageVaries();
		addBoostPrelude(buf, spell);
		buf.addColoredText("increase damage", POSITIVE);
		if (1 < damage.getMax())
			buf.addColoredText("s", POSITIVE);
		buf.addText(" from ");
		describeDamageRange2(buf, damage.getMax(), damage.getMax());
		buf.addText(" to ");
		describeDamageRange2(buf, nextDamage.getMax(), nextDamage.getMax());
		buf.addText(".");
	}

	private void addBoostPrelude(ColoredStringList<IColor> buf, ISpell spell) {
		final SpellKind sk = spell.getSpellKind();
		buf.addText("Boosting this ");
		addSpellLevel(buf, spell);
		buf.addColoredText(encloser.messages.en_presentSpellKind(sk), sk.getIColor());
		buf.addText(" spell would ");
	}

	private static void describeDamageRange(ColoredStringList<IColor> buf, int min, int max) {
		if (min == max) {
			buf.addColoredText(String.valueOf(min), DAMAGE);
		} else {
			buf.addText("from ");
			buf.addColoredText(String.valueOf(min), DAMAGE);
			buf.addText(" to ");
			buf.addColoredText(String.valueOf(max), DAMAGE);
		}
		buf.addText(" damage");
		if (1 < max)
			buf.addText("s");
	}

	private static void describeDamageRange2(ColoredStringList<IColor> buf, int min, int max) {
		if (min == max) {
			buf.addColoredText(String.valueOf(min), DAMAGE);
		} else {
			buf.addColoredText(String.valueOf(min), DAMAGE);
			buf.addText("-");
			buf.addColoredText(String.valueOf(max), DAMAGE);
		}
	}

	private static void addSpellLevel(ColoredStringList<IColor> buf, ISpell s) {
		addSpellLevel(buf, s.getDisplayedLevel());
	}

	private static void addSpellLevel(ColoredStringList<IColor> buf, int displayedLevel) {
		if (0 < displayedLevel) {
			buf.addColoredText("+", DAMAGE);
			buf.addColoredText(String.valueOf(displayedLevel), DAMAGE);
			buf.addText(" ");
		}
	}

}
