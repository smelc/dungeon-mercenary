package com.hgames.core.tests;

import static com.hgames.core.gridelement.IMapCell.MapCellKind.CHASM;
import static com.hgames.core.gridelement.IMapCell.MapCellKind.FLOOR;
import static com.hgames.core.gridelement.IMapCell.MapCellKind.WALL;

import java.util.EnumSet;

import com.hgames.core.IRace;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.PetrifiedAllyTextNote;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.spell.Spell.BeamSpellKind;
import com.hgames.core.item.spell.Spell.ProjectileSpellKind;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.team.Team;
import com.hgames.rhogue.rng.DefaultRNG;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class EnglishMessagesTests {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		final IRNG rng = new DefaultRNG();
		final MonstersFactory mf = MonstersFactory.get();
		final IAnimate sk = mf.create(Team.MONSTERS, MKind.SKELETON, AIState.WANDERING);
		final IAnimate rd = mf.create(Team.MONSTERS, MKind.RED_DRAGON, AIState.WANDERING);
		final IRace race = IRace.DWARF;
		final Team pteam = Team.PLAYER;
		final AI ai = new AI(AIState.WANDERING);
		final IAnimate p1 = new Animate(race, "célestin", MKind.PLAYER, 5, pteam, ai, null);
		final IAnimate p2 = new Animate(race, "whoknows", MKind.PLAYER, 5, pteam, ai, null);
		final EnglishMessages msgs = new EnglishMessages();
		System.out.println(msgs.wavesHisHandAndAProtectiveHazeCoalesesAround(sk, rd));
		System.out.println(msgs.wavesHisHandAndAProtectiveHazeCoalesesAround(sk, p1));
		System.out.println(msgs.wavesHisHandAndAProtectiveHazeCoalesesAround(p1, rd));
		System.out.println(msgs.wavesHisHandAndAProtectiveHazeCoalesesAround(null, rd));
		System.out.println(msgs.wavesHisHandAndAProtectiveHazeCoalesesAround(sk, null));
		System.out.println("---");
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(sk, rd));
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(sk, p1));
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(p1, rd));
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(null, rd));
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(sk, null));
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(sk, sk));
		System.out.println("---");
		System.out.println(msgs.wavesHisHandAndAFooAppear(sk, MKind.BLACK_DRAGON));
		System.out.println(msgs.wavesHisHandAndAFooAppear(p1, MKind.BLACK_DRAGON));
		System.out.println(msgs.wavesHisHandAndAFooAppear(p1, null));
		System.out.println(msgs.wavesHisHandAndAFooAppear(sk, null));
		System.out.println(msgs.wavesHisHandAndAFooAppear(null, MKind.BLACK_DRAGON));
		System.out.println("---");
		System.out.println(msgs.wavesHisHandButProtectionFails(sk, rd));
		System.out.println(msgs.wavesHisHandButProtectionFails(sk, p1));
		System.out.println(msgs.wavesHisHandButProtectionFails(p1, rd));
		System.out.println(msgs.wavesHisHandButProtectionFails(sk, null));
		System.out.println(msgs.wavesHisHandButProtectionFails(null, rd));
		System.out.println(msgs.wavesHisHandButProtectionFails(sk, sk));
		System.out.println("---");
		System.out.println(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(sk, BeamSpellKind.FORCE, rd, false));
		System.out.println(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(p1, BeamSpellKind.VAMPIRISM, rd, false));
		System.out.println(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(sk, BeamSpellKind.QUIETUS, null, false));
		System.out.println(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(p1, BeamSpellKind.PARALYSIS, null, false));
		System.out.println("---");
		System.out.println(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(sk, BeamSpellKind.POISON, rd, true));
		System.out.println(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(p1, BeamSpellKind.VAMPIRISM, rd, true));
		System.out.println(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(p1, BeamSpellKind.SLOWNESS, p2, true));
		System.out.println(msgs.theFooIsAffectedOrNotByTheBeamFiredBy(sk, BeamSpellKind.SLOWNESS, p1, true));
		System.out.println("---");
		System.out.println(msgs.theFooDrinksTheStoneHeartPotion(p1, true));
		System.out.println(msgs.theFooDrinksTheStoneHeartPotion(p1, false));
		System.out.println(msgs.theFooDrinksTheStoneHeartPotion(sk, true));
		System.out.println(msgs.theFooDrinksTheStoneHeartPotion(sk, false));
		System.out.println("---");
		System.out.println(msgs.theFooBecomesOfManyColors(p1, true, false));
		System.out.println(msgs.theFooBecomesOfManyColors(p1, true, true));
		System.out.println(msgs.theFooBecomesOfManyColors(p1, false, true));
		System.out.println(msgs.theFooBecomesOfManyColors(p1, false, false));
		System.out.println(msgs.theFooBecomesOfManyColors(sk, true, false));
		System.out.println(msgs.theFooBecomesOfManyColors(sk, true, true));
		System.out.println(msgs.theFooBecomesOfManyColors(sk, false, true));
		System.out.println(msgs.theFooBecomesOfManyColors(sk, false, false));
		System.out.println("---");
		System.out.println(msgs.theFooUsesJump(p1, sk));
		System.out.println(msgs.theFooUsesJump(p1, null));
		System.out.println(msgs.theFooUsesJump(sk, p1));
		System.out.println(msgs.theFooUsesJump(sk, null));
		System.out.println("---");
		System.out.println(msgs.toughnessProtectsYou(1, 1, false));
		System.out.println(msgs.toughnessProtectsYou(2, 1, false));
		System.out.println(msgs.toughnessProtectsYou(2, 2, false));
		System.out.println(msgs.toughnessProtectsYou(1, 0, true));
		System.out.println(msgs.toughnessProtectsYou(2, 0, true));
		System.out.println(msgs.toughnessProtectsYou(1, 1, true));
		System.out.println(msgs.toughnessProtectsYou(1, 2, true));
		System.out.println(msgs.toughnessProtectsYou(2, 2, true));
		System.out.println("---");
		System.out.println(msgs.comesFromTheStair(p1, true));
		System.out.println(msgs.comesFromTheStair(p2, false));
		System.out.println(msgs.comesFromTheStair(sk, true));
		System.out.println(msgs.comesFromTheStair(sk, false));
		System.out.println("---");
		System.out.println(msgs.aFooFallsFromTheRoof(p1, false, true));
		System.out.println(msgs.aFooFallsFromTheRoof(sk, false, true));
		System.out.println(msgs.aFooFallsFromTheRoof(p1, true, false));
		System.out.println(msgs.aFooFallsFromTheRoof(p1, false, false));
		System.out.println(msgs.aFooFallsFromTheRoof(sk, true, false));
		System.out.println(msgs.aFooFallsFromTheRoof(sk, false, false));
		System.out.println("---");
		System.out.println(msgs.thePotionsFlaskUselessBreaksOn(Potion.NEGATION, EnumSet.of(CHASM)));
		System.out.println(msgs.thePotionsFlaskUselessBreaksOn(Potion.LIFE, EnumSet.of(CHASM, FLOOR)));
		System.out.println(msgs.thePotionsFlaskUselessBreaksOn(Potion.STONE_HEART, EnumSet.of(CHASM, FLOOR, WALL)));
		System.out.println("---");
		final Statue statue1 = Statue.createCrackingStatue(rng, sk);
		final Statue statue2 = Statue.createCrackingStatue(rng, rd);
		System.out.println(msgs.thePotionLiquidSplahesTheWhat(Potion.NEGATION, statue1, true));
		System.out.println(msgs.thePotionLiquidSplahesTheWhat(Potion.FURY, statue1, false));
		System.out.println(msgs.thePotionLiquidSplahesTheWhat(Potion.LIFE, statue2, true));
		System.out.println(msgs.thePotionLiquidSplahesTheWhat(Potion.MANY_COLORS, statue2, false));
		System.out.println("---");
		final TextNote tn = TextNote.create(rng, new PetrifiedAllyTextNote(MKind.getRandomByDefaultAlly(rng)), null);
		System.out.println(msgs.thePotionLiquidSplahesTheWhat(Potion.TELEPATHY, tn, true));
		System.out.println(msgs.thePotionLiquidSplahesTheWhat(Potion.HEALTH, tn, false));
		System.out.println("---");
		System.out.println(msgs.cracksAppearOnTheStatue(statue1, true));
		System.out.println(msgs.cracksAppearOnTheStatue(statue1, false));
		System.out.println(msgs.cracksAppearOnTheStatue(statue2, true));
		System.out.println(msgs.cracksAppearOnTheStatue(statue2, false));
		System.out.println("---");
		System.out.println(msgs.asYouPickupTheTheOtherItemsVanish(null, 0));
		System.out.println(msgs.asYouPickupTheTheOtherItemsVanish(null, 1));
		System.out.println(msgs.asYouPickupTheTheOtherItemsVanish(null, 2));
		System.out.println("---");
		for (ProjectileSpellKind psk : ProjectileSpellKind.values()) {
			System.out.println(msgs.theFooIsUnaffectedByTheProjectile(p1, psk));
			System.out.println(msgs.theFooIsUnaffectedByTheProjectile(sk, psk));
		}
		System.out.println(msgs.theFooIsUnaffectedByTheProjectile(p1, null));
		System.out.println(msgs.theFooIsUnaffectedByTheProjectile(sk, null));
		System.out.println("---");
		System.out.println(msgs.theFooDrinksThePoisonImmunityPotion(p1, true, true));
		System.out.println(msgs.theFooDrinksThePoisonImmunityPotion(p1, false, true));
		System.out.println(msgs.theFooDrinksThePoisonImmunityPotion(p1, true, false));
		System.out.println(msgs.theFooDrinksThePoisonImmunityPotion(p1, false, false));
		System.out.println(msgs.theFooDrinksThePoisonImmunityPotion(sk, true, true));
		System.out.println(msgs.theFooDrinksThePoisonImmunityPotion(sk, false, true));
		System.out.println(msgs.theFooDrinksThePoisonImmunityPotion(sk, true, false));
		System.out.println(msgs.theFooDrinksThePoisonImmunityPotion(sk, false, false));
		System.out.println("---");
		System.out.println(msgs.fingerOfDeath(null, p1));
		System.out.println(msgs.fingerOfDeath(null, sk));
		System.out.println(msgs.fingerOfDeath(p1, p2));
		System.out.println(msgs.fingerOfDeath(p1, sk));
		System.out.println(msgs.fingerOfDeath(rd, p2));
		System.out.println("---");
		System.out.println(msgs.youSearchYourPackForAMatchingKeyButCannotFindOne(0));
		System.out.println(msgs.youSearchYourPackForAMatchingKeyButCannotFindOne(1));
		System.out.println(msgs.youSearchYourPackForAMatchingKeyButCannotFindOne(2));
		System.out.println(msgs.youSearchYourPackForAMatchingKeyButCannotFindOne(3));
		System.out.println("---");
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(p1, p2, 0));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(p1, p2, 1));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(p1, sk, 0));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(p1, sk, 1));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(sk, p1, 0));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(sk, p1, 1));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(sk, rd, 1));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(null, rd, 1));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(rd, null, 1));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(p1, null, 0));
		System.out.println(msgs.wavesHisHandAndCastsMagicDrainOn(null, p2, 1));
		System.out.println("---");
		System.out.println(msgs.theFooExplodesUponDying(p1));
		System.out.println(msgs.theFooExplodesUponDying(sk));
		System.out.println("---");
		System.out.println(msgs.theFooIsCoveredWithPoisonLiquid(p1));
		System.out.println(msgs.theFooIsCoveredWithPoisonLiquid(rd));
		System.out.println("---");
		System.out.println(msgs.theFooSpellsAreDrained(p1));
		System.out.println(msgs.theFooSpellsAreDrained(rd));
	}

}
