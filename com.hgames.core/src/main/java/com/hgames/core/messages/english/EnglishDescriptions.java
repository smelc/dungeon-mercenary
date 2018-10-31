package com.hgames.core.messages.english;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.BinaryAttackSolver;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.IAttackSolver.Trigger;
import com.hgames.core.attack.LightningSolver;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.attack.SwordSpecialAttackSolver;
import com.hgames.core.attack.force.ForceSolver;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.AltarSolver.WarOrChaosAltarSolver;
import com.hgames.core.item.ArmorOrShield;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.shield.Shield.ShieldKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellColorClient;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.RangedWeaponKind;
import com.hgames.core.item.weapon.Weapon.SpecialAttackKind;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.DeathEffectKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.move.MoveOption;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
@SuppressWarnings("deprecation")
public class EnglishDescriptions extends IDescriptions.Skeleton {

	final EnglishMessages messages;
	private final EnglishRunicsDescription erd;
	final EnglishRingsDescription erid;
	final EnglishSpellsDescription esd;

	public EnglishDescriptions(EnglishMessages encloser) {
		this.messages = encloser;
		this.erd = new EnglishRunicsDescription(this);
		this.erid = new EnglishRingsDescription(this);
		this.esd = new EnglishSpellsDescription(this);
	}

	/*
	 * If a method is added to this API, think about extending
	 * EnglishDescriptionsTests
	 */

	@Override
	public List<IColoredString<IColor>> describe(AltarKind ak) {
		final List<IColoredString<IColor>> result = new ArrayList<IColoredString<IColor>>(4);

		IColoredString<IColor> buf = IColoredString.Impl.create();
		buf.append("This ", null);

		switch (ak) {
		case CHAOS:
			buf.append("purple altar radiates ", null);
			buf.append("malevolent", Colors.DESCRIPTION_DAMAGE);
			buf.append(" energy. It was likely eriged by admirers of chaos.", null);
			break;
		// case PEACE:
		// buf.append("white altar radiates", null);
		// buf.append(" holy ", POSITIVE);
		// buf.append("energy. Was it built by monks at a time where this place
		// was a potent monastery ?",
		// null);
		// break;
		case WAR:
			buf.append(
					"red altar radiates energy. Your guts tell you it was built by some long forgotten barbarian tribe.",
					null);
			break;
		}

		result.add(buf);
		result.add(IColoredString.Impl.<IColor>create());
		buf = IColoredString.Impl.create();

		buf.append("Activating this altar would ", null);

		switch (ak) {
		case CHAOS:
			buf.append("allow you to ", null);
			buf.append("add +" + WarOrChaosAltarSolver.getRunicIncrease(false) + " to one kind of runic ", Colors.DESCRIPTION_POSITIVE);
			buf.append("on an item of your choice", null);
			buf.append(", but it would also ", null);
			buf.append("permanently", Colors.DESCRIPTION_NEGATIVE);
			buf.append(" bind this item to your hand or body. You would never be able to unequip it afterwards.", null);
			break;
		// case PEACE:
		// buf.append("allow you to ", null);
		// buf.append("ressurect here", POSITIVE);
		// buf.append("; if you ", null);
		// buf.append("donate an offensive item ", NEGATIVE);
		// buf.append("to the god of peace.", null);
		// break;
		case WAR:
			buf.append("allow you to ", null);
			buf.append("add +" + WarOrChaosAltarSolver.getRunicIncrease(true) + " to one kind of runic", Colors.DESCRIPTION_POSITIVE);
			buf.append(" on an offensive item of your choice", null);
			buf.append("; but it would also ", null);
			buf.append("immediately reduce", Colors.DESCRIPTION_NEGATIVE);
			buf.append(" your full life by ", null);
			buf.append("33%", Colors.DESCRIPTION_NEGATIVE);
			buf.append(".", null);
			break;
		}

		result.add(buf);

		return result;
	}

	@Override
	public <T> List<IColoredString<T>> describe(HColorCenter<T> hcc, Forge forge) {
		final ColoredStringList<T> result = ColoredStringList.create();
		final ForgeKind fk = forge.getForgeKind();
		final T fkc = hcc.getFGColor(forge);
		switch (fk) {
		case DWARF_FORGE:
			result.addText("This enormous forge is covered with ");
			result.addColoredText("dwarf", fkc);
			result.addText(
					" runics. Looking at it, you can feel how important it must have been to the dwarf colony that inhabited this dungeon in the distant past.");
			break;
		case ELF_FORGE:
			result.addText("This forge is covered with ");
			result.addColoredText("elvish", fkc);
			result.addText(
					" glyphs. Looking at the delicately crafted tools it contains, you can see how exquisite the work done here was when it was still being used by elfs of the ancient ages.");
			break;
		case HUMAN_FORGE:
			result.addText(
					"This forge looks exactly like Luke's forge, back in your village! No presomptuous decorations here, just a simple forge that will do the job.");
			break;
		}

		final T pos = hcc.get(Colors.DESCRIPTION_POSITIVE);
		final T neg = hcc.get(Colors.DESCRIPTION_NEGATIVE);

		final int meltingCharges = forge.getMeltingCharges();
		result.addEmptyLine();
		if (0 == meltingCharges) {
			result.addText("This forge cannot melt any object anymore.");
		} else {
			result.addText("This forge has ");
			result.addColoredText(String.valueOf(meltingCharges), pos);
			result.addText(" melting charge");
			if (1 < meltingCharges)
				result.addText("s");
			result.addText(
					". With each charge, you can melt a metallic object that has runics. Melting an object will ");
			result.addColoredText("extract its runics", pos);
			result.addText(" and simultaneously ");
			result.addColoredText("destroy", neg);
			result.addText(" the item. This means you'll be able to ");
			result.addColoredText("put its runics on another item", pos);
			result.addText(" afterwards.");
		}
		result.addEmptyLine();

		result.addText("First, this forge can ");
		result.addColoredText("transform", pos);
		result.addText(" any runic into a ");
		result.addColoredText("boost runic", pos);
		result.addText(".");
		result.addEmptyLine();

		result.addText("Second, because this forge is a");
		switch (fk) {
		case DWARF_FORGE:
			result.addColoredText(" dwarf", fkc);
			break;
		case ELF_FORGE:
			result.addText("n ");
			result.addColoredText("elvish", fkc);
			break;
		case HUMAN_FORGE:
			result.addColoredText(" human", fkc);
			break;
		}
		result.addText(" forge, it can transmute any of the following branded runics: ");
		final List<RunicKind> domain = new ArrayList<RunicKind>(ForgeKind.getDomain(fk));
		final int nb = domain.size();
		for (int i = 0; i < nb; i++) {
			final RunicKind rk = domain.get(i);
			result.addColoredText(messages.en_presentItemUsingType(IRunic.Util.getReadOnlyLevel1(rk)),
					hcc.get(rk.getColor()));
			if (i < nb - 2) {
				result.addText(", ");
			} else if (i < nb - 1) {
				result.addText(nb == 2 ? " and " : ", and ");
			}
		}
		result.addText(" into a runic of another kind in this list.");

		return result;
	}

	@Override
	@Deprecated
	public List<IColoredString<IColor>> describe(IAnimate animate, IAnimate observer) {
		final ColoredStringList<IColor> result = ColoredStringList.create();
		final MKind mk = animate.getMonsterKind();

		final IInventory inventory = animate.getInventory();
		final /* @Nullable */ Weapon fweapon = inventory.getFirstHand();
		final /* @Nullable */ Weapon sweapon = inventory.getSecondWieldedWeapon();
		if (fweapon != null || sweapon != null) {
			if (!result.isEmpty())
				result.addEmptyLine();
			final boolean fwd = describeMonsterWeapon(result, animate, fweapon, false);
			final boolean swd = describeMonsterWeapon(result, animate, sweapon, fwd);
			if (fwd || swd)
				result.addText(" ");

			final int hp1 = fweapon == null ? -1
					: -1; // Math.round(BinaryAttackSolver.getHitProbability(animate, fweapon, true,
							// observer));
			final int hp2 = sweapon == null ? -1
					: -1; // Math.round(BinaryAttackSolver.getHitProbability(animate, sweapon, false,
							// observer));
			final int hp = ((hp1 == -1 ? 0 : hp1) + (hp2 == -1 ? 0 : hp2))
					/ ((hp1 == -1 ? 0 : 1) + (hp2 == -1 ? 0 : 1));
			if (animate.isPlayer())
				result.addText("He");
			else {
				result.addText("This ");
				result.addText(messages.presentMonsterKind(mk));
			}
			result.addText(" has ");
			result.addColoredText(String.valueOf(hp) + "%", Colors.DESCRIPTION_NEGATIVE);
			result.addText(" chance to hit you.");
			final int strength = inventory.getSumOfWornRings(RingKind.STRENGTH);
			final float fmin = fweapon == null ? 0 : fweapon.getMinDamage(strength);
			final float fmax = fweapon == null ? 0 : fweapon.getMaxDamage(strength);
			final float smin = sweapon == null ? 0 : sweapon.getMinDamage(strength);
			final float smax = sweapon == null ? 0 : sweapon.getMaxDamage(strength);
			final int dmin = (int) Math.floor(fmin + smin);
			final int dmax = (int) Math.ceil(fmax + smax);
			result.addText(" ");
			result.addText(EnglishMessages.toSubjectPronoun(mk, true));
			result.addText(" deals ");
			final IColoredString<IColor> sub = IColoredString.Impl.create();
			describeDamage(sub, dmin, dmax);
			result.addText(sub);
			result.addText(" per hit. ");
			final int health = observer.getHealth();
			int minTurns = health / dmax;
			if ((minTurns * dmax) < health)
				minTurns++;
			result.addText(EnglishMessages.toSubjectPronoun(animate.getMonsterKind(), true));
			result.addText(" can kill you in ");
			result.addColoredText(String.valueOf(minTurns),
					minTurns <= 3 ? (minTurns <= 6 ? Colors.DESCRIPTION_DAMAGE : Colors.DESCRIPTION_POSITIVE) : Colors.DESCRIPTION_NEGATIVE);
			boolean multiTurns = fweapon != null && 1 < fweapon.nbTurnsPerHit();
			multiTurns |= sweapon != null && 1 < sweapon.nbTurnsPerHit();
			result.addText(" " + (multiTurns ? "hit" : "turn"));
			if (1 != minTurns)
				result.addText("s");
			result.addText(".");
			if (animate.getTeam().allies(observer.getTeam(), true)) {
				result.addText(" Fortunately, it is your ");
				result.addColoredText("ally", Colors.DESCRIPTION_POSITIVE);
				result.addText(".");
			}
		}

		addRunics(result, fweapon, sweapon);

		final Attributes attrs = animate.getAttributes();
		if (attrs != null && attrs.hasSpellBook()) {
			// Spells
			final SpellBook spellBook = animate.getAttributes().getSpellBook();
			assert spellBook != null; // By attrs.hasSpellBook
			final EnumSet<SpellKind> toDescribe = EnumSet.noneOf(SpellKind.class);
			for (SpellKind sk : SpellKind.values()) {
				if (!sk.shouldBeListedInMonstersDescription())
					continue;
				if (spellBook.hasSpell(sk))
					toDescribe.add(sk);
			}
			final int nbSpells = toDescribe.size();
			if (0 < nbSpells) {
				result.addEmptyLine();
				result.addText("This monster can cast ");
				final Iterator<SpellKind> it = toDescribe.iterator();
				if (1 < nbSpells)
					result.addText("the following spells: ");
				int i = 0;
				while (it.hasNext()) {
					final SpellKind spellKind = it.next();
					if (spellKind == null) {
						assert false;
						continue;
					}
					if (0 < i) {
						if (it.hasNext())
							result.addText(", ");
						else if (i == 1)
							// 2 spells
							result.addText(" and ");
						else
							result.addText(", and ");
					}
					result.addColoredText(messages.presentSpellKind(spellKind),
							spellKind.getIColor(SpellColorClient.TEXT));
					i++;
				}
				result.addText(".");
			}
			// /spells
		}

		final boolean immobile = mk.isImmobile;
		{
			/* Rare stuff, that will all be on the same line */
			boolean rareContentBefore = false;
			if (mk.isAnimatedPurelyByMagic) {
				if (!result.isEmpty())
					result.addEmptyLine();
				result.addText("This monster is ");
				result.addColoredText("animated purely by magic", MKind.ANIMATED_PURELY_BY_MAGIC_COLOR);
				result.addText(".");
				rareContentBefore |= true;
			}

			if (0 < mk.regeneration) {
				if (rareContentBefore)
					result.addText(" ");
				else if (!result.isEmpty())
					result.addEmptyLine();
				final int regen = mk.regeneration;
				assert 0 < regen;
				result.addText("This monster ");
				result.addColoredText("regenerates " + String.valueOf(regen), Colors.DESCRIPTION_POSITIVE);
				result.addText(" hit point" + (regen == 1 ? "" : "s") + " per turn.");
				rareContentBefore |= true;
			}

			if (attrs != null && attrs.getEffect(EffectKind.MASTER_OF_RATS_POISONOUS) != null) {
				if (rareContentBefore)
					result.addText(" ");
				else if (!result.isEmpty())
					result.addEmptyLine();
				final int level = BinaryAttackSolver.POISONOUS_LEVEL;
				result.addText("This monster is ");
				result.addColoredText("poisonous", RunicKind.POISON.getColor());
				result.addText(": with ");
				result.addText(String.valueOf(IRunic.Util.probability(null, RunicKind.POISON, level, Trigger.WEAPON)));
				result.addText("% probability, ");
				final IColoredString<IColor> buf = IColoredString.Impl.create();
				describePoison(buf, level, true, null);
				buf.append('.');
				result.addText(buf);
				rareContentBefore |= true;
			}

			if (Animates.layEggs(animate)) {
				if (rareContentBefore)
					result.addText(" ");
				else if (!result.isEmpty())
					result.addEmptyLine();
				result.addText("This monster can ");
				result.addColoredText("lay eggs", SpellKind.LAY_EGG.getIColor(SpellColorClient.TEXT));
				result.addText(".");
			}

			if (immobile) {
				if (rareContentBefore)
					result.addText(" ");
				else if (!result.isEmpty())
					result.addEmptyLine();
				result.addText("This monster is ");
				result.addColoredText("motionless", Colors.DESCRIPTION_POSITIVE);
				result.addText(".");
				rareContentBefore |= true;
			}

			final DeathEffectKind deathEffect = mk.toDeathEffectKind();
			if (deathEffect != null) {
				if (rareContentBefore)
					result.addText(" ");
				else if (!result.isEmpty())
					result.addEmptyLine();
				switch (deathEffect) {
				case POISON_SPLASH_5:
					result.addText("This monster splashes nearby cells with ");
					result.addText("poisonous fluid", Colors.DESCRIPTION_NEGATIVE);
					result.addText(" upon dying.");
					break;
				}
			}
			// /rare stuff
		}

		if (!immobile) {
			// AI state
			switch (animate.getAI().getState()) {
			case GUARDING:
			case WANDERING:
			case WANDERING_TO_ANOTHER_LEVEL:
				break;
			case HUNTING:
			case HUNTING_TO_ANOTHER_LEVEL:
				if (!result.isEmpty())
					result.addEmptyLine();
				result.addText("This monster is ");
				result.addColoredText("hunting", Colors.DESCRIPTION_NEGATIVE);
				result.addText(" you.");
				break;
			case PRAYING:
			case SLEEPING:
				if (!result.isEmpty())
					result.addEmptyLine();
				result.addText("This monster is ");
				result.addColoredText(animate.getAI().getState() == AIState.PRAYING
						? "praying" : "sleeping", Colors.DESCRIPTION_POSITIVE);
				result.addText(".");
				break;
			}
			// /AI state
		}

		return result;
	}

	/**
	 * @param result
	 * @param fweapon
	 *            The first weapon
	 * @param sweapon
	 *            The second weapon
	 */
	private void addRunics(ColoredStringList<IColor> result, /* @Nullable */ Weapon fweapon,
			/* @Nullable */ Weapon sweapon) {
		final EnumSet<RunicKind> runics = EnumSet.noneOf(RunicKind.class);
		if (fweapon != null)
			fweapon.addPositiveRunicsTo(runics);
		if (sweapon != null)
			sweapon.addPositiveRunicsTo(runics);
		runics.remove(RunicKind.VANILLA);
		if (runics.isEmpty())
			return;
		result.addEmptyLine();
		result.addText("This monster's hits may cause ");
		final Iterator<RunicKind> it = runics.iterator();
		int remainings = runics.size();
		while (it.hasNext()) {
			final RunicKind rk = it.next();
			assert !rk.equals(RunicKind.VANILLA);
			result.addText(messages.presentRunicKind(rk), rk.getColor());
			remainings--;
			assert 0 <= remainings;
			if (0 < remainings)
				result.addText(1 == remainings ? " and " : ", ");
		}
		result.addText(".");
	}

	/**
	 * @param result
	 * @param weapon
	 * @param sndAndFstYielded
	 *            Whether {@code weapon} is the second weapon and the first one
	 *            already yielded a description.
	 * @return Whether something was contributed.
	 */
	private boolean describeMonsterWeapon(ColoredStringList<IColor> result, IAnimate wielder, Weapon weapon,
			boolean sndAndFstYielded) {
		if (weapon == null)
			return false;
		if (wielder.isPlayer()) {
			assert false;
			return false;
		}
		final WeaponKind wk = weapon.getWeaponKind();
		if (!wk.shouldBeDescribedOnMonsters())
			return false;
		final MKind mk = wielder.getMonsterKind();
		if (sndAndFstYielded)
			result.addText(" and ");
		else
			result.addText("This " + messages.presentMonsterKind(mk) + " wields ");
		result.addText(messages.en_presentAWeaponKind(wk, false));
		final RangedWeaponKind sak = wk.toRangedWeaponKind();
		if (sak != null) {
			final int aimTime = sak.getAimTime();
			assert 0 <= aimTime;
			if (0 < aimTime) {
				result.addText(". This weapon takes ");
				result.addText(String.valueOf(aimTime), Colors.DESCRIPTION_DURATION);
				result.addText(" turn");
				if (1 < aimTime)
					result.addText("s");
				result.addText(" to aim");
			}
			final int reloadTime = sak.getReloadTime();
			assert 0 <= reloadTime;
			if (0 < reloadTime) {
				if (0 == aimTime)
					result.addText(". This weapon takes ");
				else
					result.addText(" and ");
				result.addText(String.valueOf(reloadTime), Colors.DESCRIPTION_DURATION);
				result.addText(" turn");
				if (1 < aimTime)
					result.addText("s");
				result.addText(" to reload");
			}
			if (0 < aimTime || 0 < reloadTime)
				result.addText(".");
		}
		return true;
	}

	@Override
	public List<IColoredString<IColor>> describe(Statue statue) {
		final ColoredStringList<IColor> result = ColoredStringList.create();
		final String mk = EnglishMessages.aMonsterKind(false, statue.getMKind());
		switch (statue.getDescription()) {
		case DESC1:
			result.addText("This stainless statue of " + mk
					+ " is remarkably detailed. You have a weird feeling as, at first sight, you sought the statue was staring at you.");
			break;
		case DESC2:
			result.addText("This statue of " + mk
					+ " was crafted in the long past. There's moss there and there on its pedestal, but it travelled through the ages without losing its classy style. A noteworthy creation from a long dead artist.");
			break;
		case DESC3:
			result.addText("This statue is a masterpiece! It is vividly capturing this ");
			result.addText(messages.presentMonsterKind(statue.getMKind()));
			result.addText("'s most delicate details. You wonder who put such a rarity in this place.");
			break;
		}
		return result;
	}

	@Override
	protected List<IColoredString<IColor>> describeArmor(IAnimate ae, Armor a) {
		final List<IColoredString<IColor>> result = new ArrayList<IColoredString<IColor>>(4);
		final ArmorKind ak = a.getArmorKind();
		IColoredString<IColor> buf = IColoredString.Impl.create();
		buf.append("This ", null);
		final String kind = messages.en_presentArmorKind(ak);
		buf.append(kind, Colors.DESCRIPTION_POSITIVE);
		buf.append(" ", null);
		switch (ak) {
		case CHAIN_MAIL:
			buf.append("provides some protection", null);
			break;
		case LEATHER:
			buf.append("provides very basic protection", null);
			break;
		case MONSTER_ONLY:
			assert false;
			break;
		case PLATE_ARMOR:
			buf.append("provides excellent protection", null);
			break;
		case STUDDED_LEATHER:
			buf.append("provides basic protection", null);
			break;
		case HAUBERK:
			buf.append("provides good protection", null);
			break;
		}
		buf.append(". ", null);
		final int totalDefense = a.getTotalDefense();
		if (totalDefense <= 0) {
			describeNoProtectionOrParry(buf, true);
		} else {
			buf.append("It ", null);
			describeProtection(buf, a, true);
			buf.append(".", null);
		}
		final Armor next = ((Armor) a.addToRunicKindLevel(RunicKind.VANILLA, 1));
		if (IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue()) {
			buf.append(" ", null);
			describeArmorOrShieldHitProbaFromDefenseBoost(buf, totalDefense, next, a, true, false);
		} else {
			buf.append(" Boosting this armor ", null);
			buf.append("would reduce the damage you suffer when hit ", null);
			describeDamageReduction(buf, next.getMinDamageReduction(true), next.getMaxDamageReduction(true));
		}
		buf.append(".", null);
		describeDashAndEvasionMalus(buf, a, true);
		if (a.isCursed()) {
			buf.append(" ", null);
			buf.append(describeCursed());
		}
		result.add(buf);
		final List<IRunic> orderedRunics = a.getOrderedRunics(false);
		if (orderedRunics.isEmpty()) {
			final int vanillaLevel = a.getVanillaLevel();
			if (vanillaLevel == 0) {
				/* Tell runics probability */
				/* Jump line */
				result.add(IColoredString.Impl.<IColor>create());
				buf = IColoredString.Impl.<IColor>create();
				describeRunicsLikeliness(buf, ItemWithRunicKind.ARMOR, a.getArmorKind().getRunicsLikeliness());
				result.add(buf);

			}
		} else {
			/* Describe fancy runics */
			describeFancyRunicsOnArmorOrShield(result, true, a);
		}
		return result;
	}

	@Override
	protected List<IColoredString<IColor>> describeBomb(IAnimate ae, Bomb b) {
		final ColoredStringList<IColor> result = ColoredStringList.create();
		final BombKind bk = b.getBombKind();
		result.addText("This kind of bomb ");
		switch (bk) {
		case DYNAMITE: {
			result.addText(
					"was first invented by dwarfs to dig through moutains. Its explosive power makes it very dangerous. When it triggers, it seriously harms nearby creatures.");
			break;
		}
		case PARALYSIS:
		case POISON:
			String inventors = null;
			String verb = null;
			int duration = 0;
			switch (bk) {
			case DYNAMITE:
				/* We shouldn't be here */
				break;
			case PARALYSIS:
				inventors = "simultaneously invented by various alchemists";
				duration = bk.getEffectDuration();
				verb = "paralyses";
				break;
			case POISON:
				inventors = "invented by doctors about to succumb to chaos";
				duration = bk.getEffectDuration();
				verb = "poisons";
				break;
			}

			if (inventors == null || verb == null)
				throw Utils.newUnmatchedISE(bk);

			result.addText("was " + inventors + ". When it triggers, it " + verb + " nearby creatures for ");
			result.addColoredText(String.valueOf(duration), Colors.DESCRIPTION_DURATION);
			result.addText(" turn" + (duration == 1 ? "" : "s") + ".");
			switch (bk) {
			case DYNAMITE:
				/* We shouldn't be here */
				break;
			case PARALYSIS:
				break;
			case POISON:
				result.addText(
						" Each turn, the target will suffer as many damage as the poison's remaining duration; for a total of ");
				final int damage = Spell.SpellKind.getDamage(SpellKind.POISON, duration);
				result.addColoredText(String.valueOf(damage), Colors.DESCRIPTION_DAMAGE);
				result.addText(" damage.");
				break;
			}
			break;
		}

		/* Jump a line */
		result.addEmptyLine();

		result.addText("Like all bombs, this ");
		IColor color = null;
		switch (bk) {
		case DYNAMITE:
			color = Colors.DESCRIPTION_DAMAGE;
			break;
		case PARALYSIS:
		case POISON:
			color = bk.getRunicKind().getColor();
			break;
		}
		if (color == null)
			throw Utils.newUnmatchedISE(bk);
		result.addColoredText(messages.presentBombKind(bk), color);
		result.addText(" bomb takes ");
		result.addColoredText(String.valueOf(bk.getDelay()), Colors.DESCRIPTION_DURATION);
		result.addText(" turn" + (bk.getDelay() == 1 ? "" : "s") + " to trigger when ");
		result.addColoredText("activated", Colors.DESCRIPTION_POSITIVE);
		result.addText(" and explodes instantly when ");
		result.addColoredText("thrown", Colors.DESCRIPTION_POSITIVE);
		result.addText(".");
		return result;
	}

	@Override
	protected List<IColoredString<IColor>> describeMisc(IAnimate viewer, MiscItem mi) {
		final ColoredStringList<IColor> buf = ColoredStringList.create();
		switch (mi.getMiscItemKind()) {
		case KEY:
			final Key<? extends ILevelIdentifier> key = (Key<?>) mi;
			buf.addText("A key to a door on level ");
			buf.addColoredText(messages.presentLevelIdentifier(key.getLevel()), Colors.DESCRIPTION_POSITIVE);
			buf.addText(".");
			break;
		}
		return buf;
	}

	@Override
	protected List<IColoredString<IColor>> describePotion(IAnimate ae, Potion p) {
		final ColoredStringList<IColor> buf = ColoredStringList.create();
		switch (p) {
		case FURY: {
			final int furyLevel = ae.getAttributes().getFuryLevel(true, true);
			buf.addText("This potion of ");
			buf.addColoredText(messages.en_presentPotion(p), p.getIColor());
			buf.addText(
					"'s recipe got lost in the mists of time. Legends say that it was known by the first barbarians that conquered this land. ");
			buf.addEmptyLine();
			switch (furyLevel) {
			case 0:
				buf.addText("Drinking it would ");
				buf.addColoredText("double the damage", Colors.DESCRIPTION_DAMAGE);
				buf.addText(" you deal and ");
				buf.addColoredText("half the damage", Colors.DESCRIPTION_PROTECTION);
				buf.addText(" you receive");
				break;
			case 1:
				buf.addText("Because you had one already");
				buf.addColoredText("triple the damage", Colors.DESCRIPTION_DAMAGE);
				buf.addText(" you deal and bring ");
				buf.addText("the damage you receive ");
				buf.addText("down to a third");
				break;
			default:
				buf.addText("You had ");
				buf.addColoredText(String.valueOf(furyLevel), new ImmutableIColor(255, 0, 0));
				buf.addText(" already! So drinking it would");
				buf.addColoredText("multiply your damage by ", Colors.DESCRIPTION_DAMAGE);
				buf.addText(String.valueOf(furyLevel + 1));
				buf.addColoredText("X", Colors.DESCRIPTION_DAMAGE);
				buf.addText("and ");
				buf.addColoredText("reduce the damage", Colors.DESCRIPTION_PROTECTION);
				buf.addText(" you receive by ");
				buf.addText(String.valueOf(furyLevel + 1));
				buf.addText("X");
				break;
			}
			buf.addText(", during ");
			buf.addColoredText(String.valueOf(EffectKind.FURY.getDuration()), Colors.DESCRIPTION_DURATION);
			buf.addText(" turns.");
			buf.addEmptyLine();
			buf.addText("Throwing it would have the same effect on creatures spilt on.");
			break;
		}
		case HEALTH: {
			buf.addText("Potions of ");
			buf.addColoredText(messages.en_presentPotion(p), p.getIColor());
			buf.addText(
					" have saved countless lifes in history. Serious groups of mercenaries always feature (or detain..) a priest that knows how to brew them.");
			buf.addEmptyLine();
			buf.addText("Drinking it would ");
			buf.addColoredText("restore your full health", Colors.DESCRIPTION_POSITIVE);
			buf.addText(".");
			buf.addEmptyLine();
			buf.addText("Throwing it would have the same effect on creatures spilt on.");
			break;
		}
		case LIFE: {
			buf.addText("This potion of ");
			final String potionText = messages.en_presentPotion(p);
			final IColor potionColor = p.getIColor();
			buf.addColoredText(potionText, potionColor);
			buf.addText(
					" is a precious gift, whose recipe comes from the northern tribes. It is usually brewed for kings and heroes before the most dangerous battles.");
			buf.addEmptyLine();
			buf.addText("Drinking it would ");
			if (ae.getAttributes().hasEffect(EffectKind.STONE_HEART)) {
				buf.addColoredText("do nothing", Colors.DESCRIPTION_NEGATIVE);
				buf.addText(", because you've drunk a ");
				buf.addColoredText(messages.en_presentPotion(Potion.STONE_HEART), Potion.STONE_HEART.getIColor());
				buf.addText(" potion before. If you hadn't drank such a potion before, drinking this ");
				buf.addColoredText(potionText, potionColor);
				buf.addText(" potion would ");
			}
			buf.addColoredText("permanently increase", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" your ");
			buf.addColoredText("full health", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" from ");
			buf.addColoredText(String.valueOf(ae.getFullHealth()), Colors.DESCRIPTION_PROTECTION);
			buf.addText(" to ");
			buf.addColoredText(String.valueOf(PotionSolver.getLifePotionNextFullHealth(ae)), Colors.DESCRIPTION_PROTECTION);
			buf.addText(" (" + PotionSolver.getLifePotionPercentIncrease(ae) + "% increase) and would ");
			buf.addColoredText("immediately restore", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" your ");
			buf.addColoredText("full health", Colors.DESCRIPTION_POSITIVE);
			buf.addText(".");
			buf.addEmptyLine();
			buf.addText("Throwing it would have the same effect on creatures spilt on.");
			break;
		}
		case MANY_COLORS: {
			buf.addText("This potion of ");
			final String potionText = messages.en_presentPotion(p);
			final IColor potionColor = p.getIColor();
			buf.addColoredText(potionText, potionColor);
			buf.addText(
					" is an artifact used by wizards in time of needs. As it stands, it is neither good nor evil; but some wizards became addicted to its power…");
			buf.addEmptyLine();
			buf.addText("Drinking it would make your spell's restoration ");
			buf.addColoredText("twice as fast as usual", Colors.DESCRIPTION_POSITIVE);
			buf.addText(". However, every time the potion's effect fires, you ");
			buf.addColoredText("lose one hit point", Colors.DESCRIPTION_NEGATIVE);
			buf.addText(
					" to a minimum of 1 (the potion won't kill you). Drinking multiple potions of this kind make the potions' effects stack.");
			buf.addEmptyLine();
			buf.addText("Throwing it would have the same effect on creatures spilt on.");
			break;
		}
		case NEGATION: {
			buf.addText("This potion of ");
			final IColor c = p.getIColor();
			buf.addColoredText(messages.en_presentPotion(p), c);
			buf.addText(
					" has first been brewed by dwarf tribes, when fighting chaos legions (daemons were particularly weakened).");
			buf.addEmptyLine();
			buf.addText("Drinking it would ");
			buf.addColoredText("remove all effects affecting you", c);
			buf.addText(" and ");
			buf.addColoredText("drain all your spells", c);
			buf.addText(".");
			buf.addEmptyLine();
			buf.addText("Throwing it would ");
			buf.addColoredText("remove the following effects", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" of creatures spilt on: ");
			addTemporaryEffectList(buf, EffectKind.getRemovedByNegationPotion(true),
					RunicKind.DRAGON_SLAYING.getColor(), false, false);
			buf.addText("; as well as ");
			buf.addText("draining all their spells", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" (if any) and ");
			buf.addText("their aura", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" (if any). Finally, all affected monsters animated purely by magic would ");
			buf.addColoredText("immediately die", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" (");
			addMKindList(buf, MKind.getAnimatedPurelyByMagic(), MKind.ANIMATED_PURELY_BY_MAGIC_COLOR, false, true);
			buf.addText(").");
			break;
		}
		case POISON_IMMUNITY: {
			buf.addText("This potion of ");
			final IColor c = p.getIColor();
			buf.addColoredText(messages.en_presentPotion(p), c);
			buf.addText(
					" was independently discovered by many tribes and races, in particular those that were often fighting evil imbued rats in the deepest dungeons.");
			buf.addEmptyLine();
			buf.addText("Drinking it would ");
			final Attributes attrs = ae.getAttributes();
			if (attrs != null && 0 < attrs.getPoisoningDuration()) {
				buf.addColoredText("clear your current poisoning", Colors.DESCRIPTION_POSITIVE);
				buf.addText(" and ");
			}
			buf.addColoredText("make you immune to poison", Colors.DESCRIPTION_POSITIVE);
			buf.addText(" for ");
			buf.addText(String.valueOf(PotionSolver.POISON_IMMUNITY_DURATION));
			buf.addText(" turn");
			if (0 < PotionSolver.POISON_IMMUNITY_DURATION)
				buf.addText("s");
			buf.addText(".");
			buf.addEmptyLine();
			buf.addText("Throwing it would have the same effect on creatures spilt on.");
			break;
		}
		case TELEPATHY: {
			buf.addText("This potion of ");
			buf.addColoredText(messages.en_presentPotion(p), p.getIColor());
			buf.addText(
					" is usually brewed by shamans and seers. Legends say that some tribes know how to make the effect of this potion permanent…");
			buf.addEmptyLine();
			buf.addText("Drinking it would make you ");
			buf.addColoredText("aware of nearby creatures and magical items", Colors.DESCRIPTION_POSITIVE);
			buf.addText(", beyond your usual field of view; during ");
			buf.addColoredText(String.valueOf(EffectKind.TELEPATHY.getDuration()), Colors.DESCRIPTION_DURATION);
			buf.addText(" turns.");
			buf.addEmptyLine();
			buf.addText(
					"Throwing it would make all creatures spilt on aware of creatures beyond their usual field of view.");
			break;
		}
		case STONE_HEART: {
			buf.addText("This ");
			final String potionText = messages.en_presentPotion(p);
			final IColor potionColor = p.getIColor();
			buf.addColoredText(potionText, potionColor);
			buf.addText(" potion ");
			buf.addText(
					" is thick and it seems that some crumbs of … salt ? are floating in it. Its ancestral recipe comes from dwarfs buried deep below mountains. Legends say that at the hopeless siege of the Vhairatz fortress, dwarfs warriors - that were desperately cornered by orcs - owe their unforeseen victory to drinking large amounts of this potion.");
			buf.addEmptyLine();
			if (ae.getAttributes().hasEffect(EffectKind.STONE_HEART)) {
				buf.addText("Drinking it would do nothing, as you drank one already.");
			} else {
				buf.addText("On one hand, drinking it would ");
				buf.addColoredText("permanently increase your full health", Colors.DESCRIPTION_POSITIVE);
				buf.addText(" from ");
				buf.addColoredText(String.valueOf(ae.getFullHealth()), Colors.DESCRIPTION_PROTECTION);
				buf.addText(" to ");
				buf.addColoredText(String.valueOf(PotionSolver.getStoneHeartPotionFullHealth(ae)), Colors.DESCRIPTION_PROTECTION);
				buf.addText(" (" + PotionSolver.getStoneHeartPotionPercentIncrease(ae) + "% increase) and would ");
				buf.addColoredText("immediately restore your full health", Colors.DESCRIPTION_POSITIVE);
				buf.addText(".");
				buf.addText("On the other hand, it would make you ");
				buf.addColoredText("immune", Colors.DESCRIPTION_NEGATIVE);
				buf.addText(" to ");
				buf.addColoredText("potions of ", Colors.DESCRIPTION_NEGATIVE);
				buf.addColoredText(messages.en_presentPotion(Potion.LIFE), Colors.DESCRIPTION_NEGATIVE);
				buf.addText(" and additional ");
				buf.addColoredText("potions of ", Colors.DESCRIPTION_NEGATIVE);
				buf.addColoredText(potionText, Colors.DESCRIPTION_NEGATIVE);
				buf.addText(".");
			}
			buf.addEmptyLine();
			buf.addText("Throwing it would have the same effect on creatures spilt on.");
			break;
		}
		}
		return buf;
	}

	@Override
	protected List<IColoredString<IColor>> describeRing(IAnimate ae, Ring r) {
		return erid.describeRing(ae, r);
	}

	@Override
	protected List<IColoredString<IColor>> describeRunic(IAnimate ae, IRunic r) {
		return erd.describeRunic(ae, r);
	}

	@Override
	protected List<IColoredString<IColor>> describeShield(IAnimate ae, Shield shield) {
		final List<IColoredString<IColor>> result = new ArrayList<IColoredString<IColor>>(4);
		final ShieldKind kind = shield.getShieldKind();
		IColoredString<IColor> buf = IColoredString.Impl.<IColor>create();
		String desc = null;
		switch (kind) {
		case HEAVY_METAL_SHIELD:
			desc = "large metal";
			break;
		case LIGHT_WOOD_SHIELD:
			desc = "small circular wood";
			break;
		case MIDDLE_WOOD_SHIELD:
			desc = "circular wood";
			break;
		}
		if (ae.getInventory().isEquipped(shield)) {
			buf.append("You firmly hold this ", null);
			buf.append(desc, Colors.DESCRIPTION_POSITIVE);
			buf.append(" shield", Colors.DESCRIPTION_POSITIVE);
			buf.append(". It ", null);
		} else {
			buf.append("This ", null);
			buf.append(desc, Colors.DESCRIPTION_POSITIVE);
			buf.append(" shield ", Colors.DESCRIPTION_POSITIVE);
		}
		final /* @Nullable */ IRunics runics = shield.getRunics();
		final int totalDefense = shield.getTotalDefense();
		final int boost = shield.getVanillaLevel();
		if (totalDefense <= 0) {
			describeNoProtectionOrParry(buf, true);
		} else {
			describeProtection(buf, shield, true);
			buf.append(". ", null);
		}
		describeArmorOrShieldVanillaBoost("Boosting it", buf, shield, "would", false);
		buf.append(".", null);
		describeDashAndEvasionMalus(buf, shield, true);
		if (shield.isCursed()) {
			buf.append(" ", null);
			buf.append(describeCursed());
		}
		result.add(buf);

		final List<IRunic> nonVanillas = runics == null ? null : runics.getOrderedRunics(false);
		if (0 == boost && (nonVanillas == null || nonVanillas.isEmpty())) {
			/* No runic. Tell runic-likeliness. */
			final int likeliness = kind.getRunicsLikeliness();
			if (0 < likeliness) {
				/* Jump a line */
				result.add(IColoredString.Impl.<IColor>create());
				buf = IColoredString.Impl.<IColor>create();
				describeRunicsLikeliness(buf, ItemWithRunicKind.SHIELD, likeliness);
				result.add(buf);
			}
		} else {
			describeFancyRunicsOnArmorOrShield(result, false, shield);
		}
		return result;
	}

	private void describeDashAndEvasionMalus(IColoredString<IColor> buf, ArmorOrShield aos, boolean addLeadingSpace) {
		final int dashMalusValue = MoveOption.dashMalus(aos);
		final boolean dashMalus = 0 < dashMalusValue;
		boolean some = false;
		if (aos.getIWRKind() == ItemWithRunicKind.ARMOR
				&& !IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue()) {
			final Armor a = (Armor) aos;
			final int evasionMalus = a.getArmorKind().getEvasionMalus();
			if (0 < evasionMalus) {
				buf.append((addLeadingSpace ? " " : "") + "This " + messages.en_presentItemKind(aos)
						+ " is so heavy that it ", null);
				buf.append("increases your chance to be hit by ", Colors.DESCRIPTION_NEGATIVE);
				buf.appendInt(evasionMalus, Colors.DESCRIPTION_NEGATIVE);
				buf.append('%', Colors.DESCRIPTION_NEGATIVE);
				some = true;
			}
		}
		if (dashMalus) {
			if (some)
				buf.append(" and it");
			else
				buf.append((addLeadingSpace ? " " : "") + "This " + messages.en_presentItemKind(aos)
						+ " is so heavy that it", null);
			buf.append(" reduces your dash distance", Colors.DESCRIPTION_NEGATIVE);
			buf.append(" by " + dashMalusValue + ".", null);
		} else if (some)
			buf.append(".");
	}

	@Override
	protected List<IColoredString<IColor>> describeSpell(IAnimate ae, Spell s) {
		return esd.describeSpell(ae, s);
	}

	@Override
	protected List<IColoredString<IColor>> describeWeapon(IAnimate ae, Weapon w) {
		final List<IColoredString<IColor>> result = new ArrayList<IColoredString<IColor>>(4);
		IColoredString<IColor> buf = IColoredString.Impl.create();
		buf.append("This ", null);
		final WeaponKind wk = w.getWeaponKind();
		buf.append(messages.presentWeaponKind(wk), Colors.DESCRIPTION_POSITIVE);
		switch (wk) {
		case BATTLE_AXE:
			buf.append(" is perfect to deal with groups of monsters. When you swing it, ", null);
			buf.append("you hit all adjacent enemies", Colors.DESCRIPTION_POSITIVE);
			buf.append(" at once!", null);
			break;
		case GREAT_AXE:
			buf.append(
					" is one of the most deadly weapons! It is perfect to deal with groups of monsters. When you swing it, ",
					null);
			buf.append("you hit all adjacent enemies", Colors.DESCRIPTION_POSITIVE);
			buf.append(" at once!", null);
			break;
		case DAGGER:
			buf.append(" is a thin sharp knife.", null);
			break;
		case FALCHION:
			buf.append(" is a curved sword, that is usually wielded by warriors of southern tribes.", null);
			break;
		case SPEAR:
			throw Utils.newImplementMeISE();
		case BOW:
		case LONG_BOW:
		case CANON:
		case CROSSBOW:
		case MONSTER_ONLY:
		case MUSKET:
			Global.errLog(Tags.DESCS, "Unexpectedly seeing a " + wk + " weapon in describe(IAnimateElement, Item)");
			break;
		case SWORD:
			buf.append(
					" is the first weapon you learnt to wield. It is a versatile weapon that fits both defensive and offensive mercenaries.",
					null);
			break;
		case BATTLE_HAMMER:
			buf.append(
					" feels well-balanced in your hand. A well-placed smash is very effective against a single opponent.",
					null);
			break;
		case WARHAMMER:
			buf.append(
					" is one of the most deadly weapons! Only the best warriors usually wield it. A well-placed smash can crush the most fearsome opponent:",
					null);
			break;
		}
		final int vanillaLevel = w.getVanillaLevel();
		{
			final int bonus = w.getVanillaLevel();
			buf.append(" It deals ", null);
			final IInventory inventory = ae.getInventory();
			final int strength = inventory.getSumOfWornRings(RingKind.STRENGTH);
			final int min = w.getMinDamage(strength);
			describeDamage(buf, min, w.getMaxDamage(strength));
			if (0 != vanillaLevel || 0 < strength) {
				buf.append(" (", null);
				if (0 != vanillaLevel) {
					if (0 < vanillaLevel) {
						buf.append("boost contributes ", null);
						buf.append('+', Colors.DESCRIPTION_DAMAGE);
					} else {
						buf.append("malus contributes ", null);
						/* '-' get printed by 'appendInt' */
					}
					buf.appendInt(bonus, Colors.DESCRIPTION_DAMAGE);
				}
				if (0 < strength) {
					if (0 != vanillaLevel)
						buf.append(" and ");
					final int nb = inventory.countWorn(RingKind.STRENGTH);
					buf.append("ring" + (nb == 1 ? "" : "s") + " of strength contribute" + (nb == 1 ? "s" : "") + " ");
					buf.append('+', Colors.DESCRIPTION_DAMAGE);
					buf.appendInt(strength, Colors.DESCRIPTION_DAMAGE);
				}
				buf.append(")", null);
			}
			buf.append(".", null);
			final int totalDefense = w.getTotalDefense();
			final int parry = w.getParry();
			if (totalDefense <= 0) {
				if (0 < parry) {
					assert w.getVanillaLevel() < 0;
					describeNoProtectionOrParry(buf, false);
				}
			} else {
				buf.append(" Because it is perfectly fitted for parrying blows, its ", null);
				describeParry(buf, w, true);
				buf.append(".", null);
			}
			buf.append(" ", null);
			final SpecialAttackKind sak = wk.toSpecialAttackKind();
			if (sak != null) {
				if (w.getWeaponKind() == WeaponKind.SWORD) {
					buf.append(
							"When you perform its special attack, it always succeeds. To perform it, there must be one empty cell between you and your opponent.",
							null);
					buf.append(" When you do, ", null);
				} else {
					buf.append("When you perform its special attack, it has ", null);
					final int total = BinaryAttackSolver.getSpecialLikeliness(inventory, w);
					buf.append(total + "%", Colors.DESCRIPTION_POSITIVE);
					buf.append(" chance to succeed", null);
					final int boostContribution = BinaryAttackSolver.getSpecialLikelinessBoostContribution(sak);
					if (0 < boostContribution) {
						buf.append(" (boost contributes ", null);
						buf.append(boostContribution + "%", Colors.DESCRIPTION_POSITIVE);
						buf.append(")", null);
					}
					final int dexterityContribution = BinaryAttackSolver
							.getSpecialLikelinessDexterityContribution(inventory);
					if (0 < dexterityContribution) {
						final int dexCount = inventory.countWorn(RingKind.DEXTERITY);
						buf.append(" (dexterity ring" + (dexCount == 1 ? "" : "s"), null);
						buf.append(" contribute" + (dexCount == 1 ? "s" : "") + " ", null);
						buf.append(dexterityContribution + "%", Colors.DESCRIPTION_POSITIVE);
						buf.append(")", null);
					}
					buf.append(".", null);
					buf.append(" When the special attack succeeds, ", null);
				}
				switch (sak) {
				case DAGGER:
					buf.append("you slit the opponent's throat", Colors.DESCRIPTION_POSITIVE);
					buf.append(", which is instantly killed", null);
					buf.append("!", null);
					break;
				case FALCHION:
				case AXE:
					buf.append("you swing your ", null);
					if (w.getWeaponKind() == WeaponKind.FALCHION)
						buf.append("falchion so fiercely that the opponent", null);
					else
						buf.append("axe so fiercely that opponents", null);
					buf.append(" must back away", Colors.DESCRIPTION_PROTECTION);
					buf.append("!", null);
					break;
				case SWORD:
					buf.append("you ", null);
					buf.append("rush on the opponent", Colors.DESCRIPTION_POSITIVE);
					final int extra = SwordSpecialAttackSolver.getExtraSwordDamage(w);
					if (extra == 0) {
						buf.append(", but deal ", null);
						buf.append("no extra damage", Colors.DESCRIPTION_NEGATIVE);
						buf.append(", because this sword is too damaged.", null);
					} else {
						buf.append(" and deal ", null);
						buf.append("a devastating blow", Colors.DESCRIPTION_POSITIVE);
						buf.append(" (", null);
						buf.append("+" + extra, Colors.DESCRIPTION_DAMAGE);
						buf.append(" damage", null);
						buf.append(")", null);
						buf.append("!", null);
					}
					break;
				}
				buf.append(" ", null);
			}
			describeWeaponVanillaBoost(inventory, w, buf, true);
			buf.append(".", null);
		}
		if (w.isCursed()) {
			buf.append(" ", null);
			buf.append(describeCursed());
		}
		result.add(buf);

		final List<IRunic> orderedRunics = w.getOrderedRunics(false);
		if (vanillaLevel == 0 && (orderedRunics == null || orderedRunics.isEmpty())) {
			/* No runics at all. Tell runics chance. */
			final int likeliness = wk.getRunicsLikeliness();
			if (0 < likeliness) {
				/* Jump a line */
				result.add(IColoredString.Impl.<IColor>create());
				buf = IColoredString.Impl.<IColor>create();
				describeRunicsLikeliness(buf, ItemWithRunicKind.WEAPON, likeliness);
				result.add(buf);
			}
		} else {
			final int nbnv = orderedRunics.size();
			final String prefix;
			if (1 < nbnv) {
				/* Jump a line */
				result.add(IColoredString.Impl.<IColor>create());
				buf = IColoredString.Impl.<IColor>create();
				buf.append("This " + messages.presentWeaponKind(wk) + " has ", null);
				buf.appendInt(orderedRunics.size(), Colors.DESCRIPTION_POSITIVE);
				buf.append(" different runics.", null);
				result.add(buf);
				prefix = "The ";
			} else
				prefix = "Its ";

			for (IRunic runic : orderedRunics) {
				final RunicKind rk = runic.getRunicKind();
				final int level = runic.getLevel();
				/* Jump line */
				result.add(IColoredString.Impl.<IColor>create());
				buf = IColoredString.Impl.<IColor>create();
				buf.append(prefix, null);
				describeRunicsProbability(buf, level, rk);

				buf.append(". When it triggers, ", null);
				describeFancyRunic(w, buf, runic.getRunicKind(), level, "boosting it");
				buf.append(".", null);
				result.add(buf);
			}
		}
		return result;
	}

	void describeProtection(IColoredString<IColor> buf, final ArmorOrShield aos, boolean describeBoostContribution) {
		final int totalDefense = aos.getTotalDefense();
		final int boost = aos.getVanillaLevel();
		final ArmorOrShield vanillaLess = (ArmorOrShield) aos.addToRunicKindLevel(RunicKind.VANILLA, -boost);
		final boolean shield = aos.getItemKind() == ItemKind.SHIELD;
		if (IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue() || shield) {
			final int hm = getHitProbaReduction(totalDefense);
			if (0 < hm) {
				buf.append(" reduces ");
				if (shield)
					buf.append("contact ");
				buf.append("hit probability by ");
				buf.appendInt(hm, Colors.DESCRIPTION_PROTECTION);
				buf.append('%', Colors.DESCRIPTION_PROTECTION);
				if (describeBoostContribution && 0 < boost) {
					final int prevHm = getHitProbaReduction(vanillaLess.getTotalDefense());
					final int diff = hm - prevHm;
					assert 0 < diff;
					if (0 < diff) {
						buf.append(" (boost contributes ");
						buf.appendInt(diff, Colors.DESCRIPTION_PROTECTION);
						buf.append('%', Colors.DESCRIPTION_PROTECTION);
						buf.append(")");
					}
				}
			}
			if (shield) {
				buf.append(" and ranged hit probability by ");
				final Shield shield_ = (Shield) aos;
				buf.appendInt(shield_.getTotalRangedDefensePercent(), Colors.DESCRIPTION_PROTECTION);
				buf.append('%', Colors.DESCRIPTION_PROTECTION);
				if (describeBoostContribution && 0 < boost) {
					final int diff = shield_.getTotalRangedDefensePercent()
							- ((Shield) vanillaLess).getTotalRangedDefensePercent();
					assert 0 < diff;
					if (0 < diff) {
						buf.append(" (boost contributes ");
						buf.appendInt(diff, Colors.DESCRIPTION_PROTECTION);
						buf.append('%', Colors.DESCRIPTION_PROTECTION);
						buf.append(")");
					}
				}
			}
		} else {
			buf.append(" reduces the damage you suffer when hit ", null);
			final Armor a = (Armor) aos;
			final int min = a.getMinDamageReduction(true);
			final int max = a.getMaxDamageReduction(true);
			if (min == max) {
				buf.append("by ");
				buf.appendInt(min, Colors.DESCRIPTION_PROTECTION);
				buf.append(" hit point" + (min == 1 ? "" : "s"));
			} else {
				buf.append("by ");
				buf.appendInt(min, Colors.DESCRIPTION_PROTECTION);
				buf.append(" to ");
				buf.appendInt(max, Colors.DESCRIPTION_PROTECTION);
				buf.append(" hit point" + (max == 1 ? "" : "s"));
			}
			final int boostContrib = a.getVanillaBoostDamagaReductionContrib();
			if (describeBoostContribution && 0 < boostContrib) {
				buf.append(" (boost contributes ", null);
				buf.appendInt(boostContrib, Colors.DESCRIPTION_PROTECTION);
				buf.append(" hit point" + (boostContrib == 1 ? "" : "s"), Colors.DESCRIPTION_PROTECTION);
				buf.append(")", null);
			}
		}
	}

	void describeParry(IColoredString<IColor> buf, Weapon w, boolean describeBoost) {
		final int vanillaLevel = w.getVanillaLevel();
		final int td = w.getTotalDefense();
		final int parry = w.getParry();
		buf.append('+', Colors.DESCRIPTION_PROTECTION);
		buf.appendInt(parry + vanillaLevel, Colors.DESCRIPTION_PROTECTION);
		buf.append(" parry bonus", null);
		if (describeBoost && 0 < vanillaLevel) {
			buf.append(" (boost contributes ", null);
			buf.append('+', Colors.DESCRIPTION_PROTECTION);
			buf.appendInt(vanillaLevel, Colors.DESCRIPTION_PROTECTION);
			buf.append(")", null);
		}
		buf.append(" reduces contact hit probability by ", null);
		buf.appendInt(getHitProbaReduction(td), Colors.DESCRIPTION_PROTECTION);
		buf.append('%', Colors.DESCRIPTION_PROTECTION);
	}

	void describeWeaponVanillaBoost(IInventory inventory, Weapon w, IColoredString<IColor> buf, boolean thisOrIt) {
		describeWeaponVanillaBoost(inventory,
				"Boosting " + (thisOrIt ? ("this " + messages.presentWeaponKind(w.getWeaponKind())) : "it"), w,
				"would", buf);
	}

	void describeWeaponVanillaBoost(IInventory inventory, String prefix, Weapon w, String verb,
			IColoredString<IColor> buf) {
		final int totalDefense = w.getTotalDefense();
		final int strength = inventory.getSumOfWornRings(RingKind.STRENGTH);
		final int nextMin;
		{
			final Weapon clone = w.deepClone().addToRunicKindLevel(RunicKind.VANILLA, 1);
			nextMin = clone.getMinDamage(strength);
		}
		final int min = w.getMinDamage(strength);
		final WeaponKind wk = w.getWeaponKind();
		final int vanillaLevel = w.getVanillaLevel();
		final SpecialAttackKind sak = wk.toSpecialAttackKind();
		final boolean special = sak != null
				&& (0 < sak.getSpecialIncreasePerVanillaLevel() || (0 <= vanillaLevel && wk == WeaponKind.SWORD));
		buf.append(prefix + " " + verb + " provide ", null);
		if (min < nextMin) {
			buf.append('+', Colors.DESCRIPTION_DAMAGE);
			buf.appendInt(1, Colors.DESCRIPTION_DAMAGE);
			buf.append(" damage", null);
			final int parry = w.getParry();
			/* rhs: handle negative enchantments */
			if (0 < parry && 0 < totalDefense + 1) {
				if (special)
					buf.append(", ", null);
				else
					buf.append(" and ", null);
				buf.append("reduce hit probability by ", null);
				buf.appendInt(getHitProbaReduction(totalDefense + 1), Colors.DESCRIPTION_PROTECTION);
				buf.append('%', Colors.DESCRIPTION_PROTECTION);
				if (special)
					buf.append(",", null);
			}
			if (special)
				buf.append(" and ", null);
		} else {
			buf.append("no extra damage", Colors.DESCRIPTION_NEGATIVE);
			buf.append(" because it is too damaged", null);
			if (special)
				buf.append(", but ", null);
		}
		if (special) {
			if (wk != WeaponKind.SWORD) {
				buf.append("it " + verb + " increase the special attack's probability by ", null);
				buf.append(sak.getSpecialIncreasePerVanillaLevel() + "%", Colors.DESCRIPTION_POSITIVE);
			} else {
				assert 0 <= vanillaLevel /* else too damaged, display nothing */;
				buf.append("it " + verb + " add ", null);
				buf.append("+" + SwordSpecialAttackSolver.SWORD_SPECIAL_DAMAGE_PER_LEVEL, Colors.DESCRIPTION_DAMAGE);
				buf.append(" to the special attack's damage", null);
			}
		}
	}

	private void describeNoProtectionOrParry(IColoredString<IColor> buf, boolean armorShieldOrWeapon) {
		if (armorShieldOrWeapon) {
			buf.append("It is so damaged that it provides ", null);
			buf.append("no protection", Colors.DESCRIPTION_NEGATIVE);
		} else {
			buf.append("It is so damaged that you ", null);
			buf.append("can't parry anymore", Colors.DESCRIPTION_NEGATIVE);
			buf.append(" with it", null);
		}
		buf.append("!", null);
	}

	private void describeFancyRunicsOnArmorOrShield(final List<IColoredString<IColor>> result, boolean armorOrShield,
			ItemWithRunics item) {
		final List<IRunic> nonVanillas = item.getOrderedRunics(false);
		IColoredString<IColor> buf;
		/* Some runics, describe them */
		final int nbnv = nonVanillas.size();
		final String prefix;
		final String kind = armorOrShield ? "armor" : "shield";
		if (1 < nbnv) {
			buf = IColoredString.Impl.<IColor>create();
			/* Jump a line */
			result.add(IColoredString.Impl.<IColor>create());
			buf.append("This " + kind + " has ", null);
			buf.appendInt(nbnv, Colors.DESCRIPTION_POSITIVE);
			buf.append(" different runics. Every runic can trigger when ", null);
			if (armorOrShield) {
				if (IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue()) {
					buf.append("your armor");
					buf.append(" blocks a hit", Colors.DESCRIPTION_DAMAGE);
				} else {
					buf.append("you're ");
					buf.append("hit", Colors.DESCRIPTION_DAMAGE);
				}
				buf.append(".");
			} else {
				buf.append("you block a blow", Colors.DESCRIPTION_POSITIVE);
				buf.append(" with this shield.", null);
			}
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
			result.add(IColoredString.Impl.<IColor>create());
			buf = IColoredString.Impl.<IColor>create(prefix, null);
			final RunicKind rk = nonVanilla.getRunicKind();
			describeRunicsProbability(buf, level, rk);
			if (nbnv == 1) {
				if (armorOrShield) {
					if (IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue()) {
						buf.append(" when your armor ", null);
						buf.append("is hit", Colors.DESCRIPTION_DAMAGE);
					} else {
						buf.append(" when you're ");
						buf.append("hit", Colors.DESCRIPTION_DAMAGE);
					}
					buf.append(".", null);
				} else {
					buf.append(" when you ", null);
					buf.append("block a blow", Colors.DESCRIPTION_POSITIVE);
					buf.append(" with this shield.", null);
				}
			} else
				buf.append(".", null);

			buf.append(" When it triggers, ", null);
			describeFancyRunic(item, buf, nonVanilla.getRunicKind(), level, "boosting it");
			buf.append(".", null);
			result.add(buf);
		}
	}

	void describeFancyRunic(ItemWithRunics item, IColoredString<IColor> buf, RunicKind nonVanilla, int level,
			String boostIntro) {
		final boolean attack = item.getIWRKind().isAttack(nonVanilla);
		switch (nonVanilla) {
		case FORCE: {
			describeForce(buf, level, attack, boostIntro);
			break;
		}
		case LIGHTNING:
			describeLightning(buf, level, attack, boostIntro);
			break;
		case PARALYSIS: {
			describeParalysis(buf, level, attack, boostIntro);
			break;
		}
		case POISON:
			describePoison(buf, level, attack, boostIntro);
			break;
		case QUIETUS: {
			describeQuietus(buf, attack);
			break;
		}
		case DRAGON_SLAYING:
		case UNDEAD_SLAYING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
			describeSlaying(buf, nonVanilla, item, level, boostIntro);
			break;
		case VAMPIRISM:
			describeVampirism(buf, level, attack);
			break;
		case VANILLA:
			Global.errLog(Tags.DESCS,
					"Unexpectedly seeing the vanilla runic in " + getClass().getSimpleName() + "::describeRunic");
			break;
		}
	}

	private void describeRunicsProbability(IColoredString<IColor> buf, final int level, final RunicKind rk) {
		buf.append(messages.presentRunicKind(rk), rk.getColor());
		buf.append(" runic has ", null);
		addRunicHitProbability(buf, rk, level);
		buf.append(" chance to trigger (boosting it would increase it to ", null);
		addRunicHitProbability(buf, rk, level + 1);
		buf.append(")", null);
	}

	private void describeRunicsLikeliness(IColoredString<IColor> buf, ItemWithRunicKind item, int likeliness) {
		switch (item) {
		case ARMOR:
			buf.append("Armors", null);
			break;
		case RING:
			buf.append("Rings", null);
			break;
		case SHIELD:
			buf.append("Shields", null);
			break;
		case WEAPON:
			buf.append("Weapons", null);
			break;
		case SPELL:
			buf.append("Spell books", null);
			break;
		}
		buf.append(" of this kind have a ", null);
		buf.appendInt(likeliness, Colors.DESCRIPTION_POSITIVE);
		buf.append('%', Colors.DESCRIPTION_POSITIVE);
		buf.append(" chance to ", null);
		buf.append("have a runic", Colors.DESCRIPTION_POSITIVE);
		buf.append(".", null);
	}

	/**
	 * @param buf
	 * @param nonVanilla
	 * @param item
	 *            The item considered.
	 */
	private void describeSlaying(IColoredString<IColor> buf, RunicKind nonVanilla, ItemWithRunics item, int level,
			String boostIntro) {
		buf.append("if the ", null);
		final boolean attackOrDefense = item.getIWRKind().isAttack(nonVanilla);
		buf.append(attackOrDefense ? "adversary" : "attacker", null);
		buf.append(" is a", null);
		final IColor color = nonVanilla.getColor();
		if (nonVanilla.isSlaying()) {
			switch (nonVanilla.toSlayingKind()) {
			case DRAGON:
				buf.append(" dragon", color);
				break;
			case ORC_N_GOBS_N_TROLLS:
				buf.append("n ", null);
				buf.append("orc or goblin or troll", color);
				break;
			case UNDEAD:
				buf.append("n ", null);
				buf.append("undead", color);
				break;
			}
		} else
			Global.errLog(Tags.DESCS, "Unexpected runic in EnglishDescriptions::describeSlaying: " + nonVanilla);
		if (attackOrDefense) {
			buf.append(", this weapon gets a ", null);
			buf.append("+", Colors.DESCRIPTION_DAMAGE);
			buf.appendInt(Math.round(BinaryAttackSolver.getSlayingAttackOrDamageIncrease(level)), Colors.DESCRIPTION_DAMAGE);
			buf.append(" damage bonus", null);
			if (boostIntro != null) {
				buf.append(" (", null);
				buf.append(boostIntro, null);
				buf.append(" would increase the bonus to ", null);
				buf.append("+", Colors.DESCRIPTION_DAMAGE);
				buf.appendInt(Math.round(BinaryAttackSolver.getSlayingAttackOrDamageIncrease(level + 1)), Colors.DESCRIPTION_DAMAGE);
				buf.append(")", null);
			}
		} else {
			buf.append(", he suffers ", null);
			buf.appendInt(Math.round(level * BinaryAttackSolver.SLAYING_DEFENSE_MULTIPLIER * 100), Colors.DESCRIPTION_DAMAGE);
			buf.append("%", Colors.DESCRIPTION_DAMAGE);
			buf.append(" of the damage he deals", null);
			if (boostIntro != null) {
				buf.append(" (", null);
				buf.append(boostIntro, null);
				buf.append(" would increase it to ", null);
				buf.appendInt(Math.round((level + 1) * BinaryAttackSolver.SLAYING_DEFENSE_MULTIPLIER * 100), Colors.DESCRIPTION_DAMAGE);
				buf.append("%", Colors.DESCRIPTION_DAMAGE);
				buf.append(")", null);
			}
		}
	}

	private void describeVampirism(IColoredString<IColor> buf, final int level, boolean attack) {
		buf.append("at most ", null);
		final int sucked = BinaryAttackSolver.getSuckedDamages(level, -1);
		buf.appendInt(sucked, Colors.DESCRIPTION_DAMAGE);
		buf.append(" hit point" + (sucked == 1 ? " is" : "s are") + " ", null);
		buf.append(" transferred from the " + (attack ? "adversary" : "attacker") + " to you", Colors.DESCRIPTION_POSITIVE);
		buf.append(" (boosting it would increase it to ", null);
		buf.appendInt(BinaryAttackSolver.getSuckedDamages(level + 1, -1), Colors.DESCRIPTION_DAMAGE);
		buf.append(")", null);
	}

	private void describeLightning(IColoredString<IColor> buf, final int level, boolean attack, String boostIntro) {
		buf.append("the " + (attack ? "adversary" : "attacker") + " is ", null);
		buf.append("hit by a lightning", Colors.DESCRIPTION_POSITIVE);
		buf.append(" that deals ", null);
		IDamage iwd = LightningSolver.getLightningDamage(level);
		describeDamage(buf, iwd.getMin(), iwd.getMax());
		if (1 < level) {
			buf.append(" and propagates to at most ", null);
			buf.appendInt(level, Colors.DESCRIPTION_DAMAGE);
			buf.append(" adjacent enemies", null);
		}
		if (boostIntro != null) {
			buf.append(" (", null);
			buf.append(boostIntro, null);
			buf.append(" would increase the damage to ", null);
			addRingLessRange(buf, LightningSolver.getLightningDamage(level + 1));
			buf.append(" and would make propagation hit at most ", null);
			buf.appendInt(level + 1, Colors.DESCRIPTION_DAMAGE);
			buf.append(" enemies)", null);
		}
	}

	private void describePoison(IColoredString<IColor> buf, final int level, boolean attack,
			/* @Nullable */ String boostIntro) {
		buf.append("the " + (attack ? "adversary" : "attacker") + " gets ", null);
		final IColor c = RunicKind.POISON.getColor();
		buf.append("poisoned", c);
		buf.append(" during ");
		buf.appendInt(level, Colors.DESCRIPTION_DAMAGE);
		buf.append(" turn");
		if (1 < level)
			buf.append('s');
		buf.append(". When ");
		buf.append("poisoned", c);
		buf.append(
				", the adversay suffers every turn as many damage as the remaining duration of the poison, i.e. it'll suffer a total of ");
		final int damage = Spell.SpellKind.getDamage(SpellKind.POISON, level);
		buf.appendInt(damage, Colors.DESCRIPTION_DAMAGE);
		buf.append(" damage", null);

		if (boostIntro != null) {
			buf.append(" (", null);
			buf.append(boostIntro, null);
			buf.append(" would increase the duration to ", null);
			buf.appendInt(level + 1, Colors.DESCRIPTION_DAMAGE);
			buf.append(" turns and damage to ", null);
			final int nextDamage = Spell.SpellKind.getDamage(SpellKind.POISON, level + 1);
			buf.appendInt(nextDamage, Colors.DESCRIPTION_DAMAGE);
			buf.append(")", null);
		}
	}

	private void describeForce(IColoredString<IColor> buf, final int level, boolean attack, String boostIntro) {
		buf.append("the " + (attack ? "adversary" : "attacker") + " is ", null);
		buf.append("pushed back ", Colors.DESCRIPTION_POSITIVE);
		buf.append(" to at most ", null);
		final int distance = ForceSolver.getForceFlyingDistance(null, level);
		buf.appendInt(distance, Colors.DESCRIPTION_DAMAGE);
		buf.append(" cell", null);
		if (1 < distance)
			buf.append('s', null);
		if (boostIntro != null) {
			buf.append(" (", null);
			buf.append(boostIntro, null);
			buf.append(" would increase the distance to ", null);
			buf.appendInt(ForceSolver.getForceFlyingDistance(null, level + 1), Colors.DESCRIPTION_DAMAGE);
			buf.append(" cells)", null);
		}
	}

	private void describeQuietus(IColoredString<IColor> buf, boolean attack) {
		buf.append("the " + (attack ? "adversary" : "attacker") + " is ", null);
		buf.append("instantly killed", RunicKind.QUIETUS.getColor());
	}

	private void describeParalysis(IColoredString<IColor> buf, final int level, boolean attack, String boostIntro) {
		buf.append("the " + (attack ? "adversary" : "attacker") + " gets ", null);
		buf.append("paralyzed", Colors.DESCRIPTION_POSITIVE);
		buf.append(" during ", null);
		final int duration = SpellKind.getDuration(level);
		buf.appendInt(duration, Colors.DESCRIPTION_DAMAGE);
		buf.append(" turn", null);
		if (1 < duration)
			buf.append('s', null);
		buf.append(" (during those turns, enemies are ", null);
		buf.append("automatically hit", Colors.DESCRIPTION_POSITIVE);
		buf.append(" and ", null);
		buf.append("suffer thrice damage)", Colors.DESCRIPTION_POSITIVE);
		if (boostIntro != null) {
			buf.append("(", null);
			buf.append(boostIntro, null);
			buf.append(" would increase the duration to ", null);
			buf.appendInt(SpellKind.getDuration(level + 1), Colors.DESCRIPTION_DAMAGE);
			buf.append(" turns)", null);
		}
	}

	private void describeDamage(IColoredString<IColor> buf, int min, int max) {
		if (min == max) {
			buf.append("exactly ", null);
			buf.appendInt(min, Colors.DESCRIPTION_DAMAGE);
			buf.append(" damage", null);
			/* No 's', damage is invariant */
		} else {
			if (max < min)
				Global.errLog(Tags.COMBAT, "Unexpected state: max damage is below min damage");
			buf.append("from ", null);
			buf.appendInt(min, Colors.DESCRIPTION_DAMAGE);
			buf.append(" to ", null);
			buf.appendInt(max, Colors.DESCRIPTION_DAMAGE);
			buf.append(" damage", null);
			/* No 's', damage is invariant */
		}
	}

	void describeArmorOrShieldVanillaBoost(String prefix, IColoredString<IColor> buf, ArmorOrShield aos, String verb,
			boolean showBoostDiff) {
		if (IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue()
				|| aos.getItemKind() == ItemKind.SHIELD)
			describeArmorOrShieldHitProbaFromDefenseBoost(prefix, buf, aos.getTotalDefense(),
					(ArmorOrShield) aos.addToRunicKindLevel(RunicKind.VANILLA, 1), verb, aos, showBoostDiff);
		else {
			assert aos.getItemKind() == ItemKind.ARMOR
					&& !IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue();
			buf.append(prefix + " " + verb + " reduce ", null);
			buf.append("the damage you suffer when hit ", null);
			final Armor next = (Armor) ((Armor) aos).addToRunicKindLevel(RunicKind.VANILLA, 1);
			describeDamageReduction(buf, next.getMinDamageReduction(true), next.getMaxDamageReduction(true));
		}
	}

	void describeArmorOrShieldHitProbaFromDefenseBoost(IColoredString<IColor> buf, int totalDefense, ArmorOrShield next,
			ArmorOrShield aos, boolean thisOrIt, boolean showBoostDiff) {
		final String prefix = "Boosting "
				+ (thisOrIt ? ("this " + (aos.getItemKind() == ItemKind.ARMOR ? "armor" : "shield")) : "it");
		describeArmorOrShieldHitProbaFromDefenseBoost(prefix, buf, totalDefense, next, "would", aos, showBoostDiff);
	}

	private void describeArmorOrShieldHitProbaFromDefenseBoost(String prefix, IColoredString<IColor> buf,
			int totalDefense, ArmorOrShield next, String verb, ArmorOrShield aos, boolean showBoostDiff) {
		final boolean shield = aos.getItemKind() == ItemKind.SHIELD;
		final int nextTotalDefense = next.getTotalDefense();
		if (totalDefense < nextTotalDefense) {
			buf.append(prefix + " " + verb + " reduce ", null);
			if (shield)
				buf.append("contact ");
			buf.append("hit probability by ", null);
			final int hp = getHitProbaReduction(nextTotalDefense);
			buf.appendInt(hp, Colors.DESCRIPTION_PROTECTION);
			buf.append('%', Colors.DESCRIPTION_PROTECTION);
			final int diff1 = hp - getHitProbaReduction(aos.getTotalDefense());
			if (showBoostDiff && 0 < diff1) {
				buf.append(" (");
				buf.append('+', Colors.DESCRIPTION_PROTECTION);
				buf.appendInt(diff1, Colors.DESCRIPTION_PROTECTION);
				buf.append('%', Colors.DESCRIPTION_PROTECTION);
				buf.append(")");
			}
			if (shield) {
				buf.append(" and ranged hit probability by ", null);
				final Shield shield_ = (Shield) aos;
				final Shield next_ = (Shield) next;
				final int rp = next_.getTotalRangedDefensePercent();
				buf.appendInt(rp, Colors.DESCRIPTION_PROTECTION);
				buf.append('%', Colors.DESCRIPTION_PROTECTION);
				final int diff2 = rp - shield_.getTotalRangedDefensePercent();
				if (showBoostDiff && 0 < diff2) {
					buf.append(" (");
					buf.append('+', Colors.DESCRIPTION_PROTECTION);
					buf.appendInt(diff1, Colors.DESCRIPTION_PROTECTION);
					buf.append('%', Colors.DESCRIPTION_PROTECTION);
					buf.append(")");
				}
			}
		} else {
			buf.append(prefix + " " + verb + " not change ", Colors.DESCRIPTION_NEGATIVE);
			buf.append("hit probability", null);
			buf.append(", because it is too much ", null);
			buf.append("damaged", Colors.DESCRIPTION_NEGATIVE);
		}
	}

	private IColoredString<IColor> describeCursed() {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		result.append("Because it is ", null);
		result.append("cursed", Colors.DESCRIPTION_NEGATIVE);
		result.append(", you ", null);
		result.append("can't take it off", Colors.DESCRIPTION_NEGATIVE);
		result.append(".", null);
		return result;
	}

	private static void describeDamageReduction(IColoredString<IColor> buf, int min, int max) {
		if (min == max) {
			buf.append("by ");
			buf.appendInt(min, Colors.DESCRIPTION_PROTECTION);
			buf.append(" hit point" + (min == 1 ? "" : "s"));
		} else {
			buf.append("from ");
			buf.appendInt(min, Colors.DESCRIPTION_PROTECTION);
			buf.append(" to ");
			buf.appendInt(max, Colors.DESCRIPTION_PROTECTION);
			buf.append(" hit point" + (max == 1 ? "" : "s"));
		}
	}

	@Deprecated
	void addRunicHitProbability(IColoredString<IColor> buf, RunicKind rk, int level) {
		buf.appendInt(IRunic.Util.probability(null, rk, level, null), Colors.DESCRIPTION_DAMAGE);
		buf.append('%', Colors.DESCRIPTION_DAMAGE);
	}

	private void addRingLessRange(IColoredString<IColor> buf, IDamage iwd) {
		final int min = iwd.getMin();
		final int max = iwd.getMax();
		if (max < min)
			Global.errLog(Tags.COMBAT, "Unexpected state: max damage is below min damage on " + iwd.toString());
		addRange(buf, min, max);
	}

	void addRange(IColoredString<IColor> buf, int min, int max) {
		if (min == max) {
			buf.appendInt(min, Colors.DESCRIPTION_DAMAGE);
		} else {
			buf.appendInt(min, Colors.DESCRIPTION_DAMAGE);
			buf.append("-", null);
			buf.appendInt(max, Colors.DESCRIPTION_DAMAGE);
		}
	}

	@Deprecated
	private int getHitProbaReduction(@SuppressWarnings("unused") int totalDefense) {
		float hm = 0; // BinaryAttackSolver
		// .getHitModifier(totalDefense *
		// IAttackSolver.Skeleton.SHIELD_ARMOR_PARRY_MULTIPLIER);
		if (0 != hm) {
			hm = hm * 100;
			return Math.abs(Math.round(hm));
		} else
			return 0;
	}

	/**
	 * @param color
	 *            Overrides {@code useRandomColors} if non-null
	 */
	void addTemporaryEffectList(ColoredStringList<IColor> buf, List<EffectKind> mkinds, /* @Nullable */ IColor color,
			boolean useRandomColors, boolean pastPerfect) {
		final int sz = mkinds.size();
		switch (sz) {
		case 0:
			return;
		case 1:
		case 2:
			addTemporaryEffectKind(buf, mkinds.get(0), color, useRandomColors, pastPerfect);
			if (sz == 1)
				return;
			else {
				buf.addText(" and ");
				addTemporaryEffectKind(buf, mkinds.get(1), color, useRandomColors, pastPerfect);
				return;
			}
		default:
			for (int i = 0; i < sz; i++) {
				addTemporaryEffectKind(buf, mkinds.get(i), color, useRandomColors, pastPerfect);
				if (i < sz - 2)
					buf.addText(", ");
				else if (i == sz - 2)
					buf.addText(", and ");
			}
			return;
		}
	}

	/**
	 * @param color
	 *            Overrides {@code useRandomColors} if non-null
	 */
	void addTemporaryEffectKind(ColoredStringList<IColor> buf, EffectKind tek, /* @Nullable */ IColor color,
			boolean useRandomColor, boolean pastPerfect) {
		buf.addColoredText(messages.presentEffectKind(tek, pastPerfect),
				color != null ? color : (useRandomColor ? getNextDifferentColor() : null));
	}

	/**
	 * @param color
	 *            Overrides {@code useRandomColors} if non-null
	 */
	void addMKindList(ColoredStringList<IColor> buf, List<MKind> mkinds, /* @Nullable */ IColor color,
			boolean useRandomColors, boolean plural) {
		final int sz = mkinds.size();
		switch (sz) {
		case 0:
			return;
		case 1:
		case 2:
			addMKind(buf, mkinds.get(0), color, useRandomColors, plural);
			if (sz == 1)
				return;
			else {
				buf.addText(" and ");
				addMKind(buf, mkinds.get(1), color, useRandomColors, plural);
				return;
			}
		default:
			for (int i = 0; i < sz; i++) {
				addMKind(buf, mkinds.get(i), color, useRandomColors, plural);
				if (i < sz - 2)
					buf.addText(", ");
				else if (i == sz - 2)
					buf.addText(", and ");
			}
			return;
		}
	}

	/**
	 * @param color
	 *            Overrides {@code useRandomColors} if non-null
	 */
	void addMKind(ColoredStringList<IColor> buf, MKind mkind, /* @Nullable */ IColor color, boolean useRandomColor,
			boolean plural) {
		buf.addColoredText(plural ? messages.plural(mkind) : messages.presentMonsterKind(mkind),
				color != null ? color : (useRandomColor ? getNextDifferentColor() : null));
	}

}
