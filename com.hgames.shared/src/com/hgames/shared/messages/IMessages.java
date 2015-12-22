package com.hgames.shared.messages;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.Shield.ShieldKind;
import com.hgames.shared.monster.MKind;

import squidpony.panel.IColoredString;

/**
 * Text displayed to the user. Each implementation gives the messages in a
 * specific language.
 * 
 * @author Clément Hurlin
 * 
 * @see EnglishMessages
 */
public interface IMessages {

	/**
	 * @return The text for the "New Game" button
	 */
	public String newGame();

	/**
	 * @return The text for the "Continue" button
	 */
	public String continue_();

	/**
	 * @return The text for the "Credits" button
	 */
	public String credits();

	/**
	 * @return The text for the "Quit" button
	 */
	public String quit();

	/**
	 * @return The text for the "Resume" button.
	 */
	public String resume();

	public String health();

	public String boostHeader();

	public String attack();

	public String defense();

	/**
	 * @return The string put on the right of an item (a weapon or shield) when
	 *         it is held by a hand.
	 */
	public String rightHand();

	/**
	 * @return The string put on the right of an item (a weapon or shield) when
	 *         it is held by a hand.
	 */
	public String leftHand();

	/**
	 * @return The string put on the right of an armor when it is being worn.
	 */
	public String worn();

	/**
	 * @return The text for the "Save and Quit" button
	 */
	public String saveAndQuit();

	/**
	 * @return The text for the "Quit Without Saving " button
	 */
	public String quitWithoutSaving();

	/**
	 * @param howItWent
	 *            {@code -1} if the player did not get far, {@code 0} if he went
	 *            to the middle depths, {@code 1} if he went really far.
	 * @return The text displayed before the kill list after loosing.
	 */
	public String getLooseText(int howItWent);

	/**
	 * @return The text displayed before the kill list after a win.
	 */
	public String getWinText();

	/**
	 * @param monsterKind
	 * @return The plural of {@code monsterKind}.
	 */
	public String plural(MKind monsterKind);

	/**
	 * @return A message telling that the player can't go to this location.
	 */
	public String cannotGoGeneric();

	/**
	 * @return Messages telling the user bumped into a wall.
	 */
	public String[] bumpIntoWall();

	public String bumpIntoArch();

	public String youLooseYourWayAlongTheStairs();

	public String depth(int depth);

	/**
	 * @param ae
	 * @param down
	 * @return Whether {@code ae} is going down the stairs, or up the stairs.
	 */
	public String comesFromTheStair(IAnimateElement ae, boolean down);

	/**
	 * @param arch
	 *            Whether it's the starting arch or the dungeon's exit.
	 * @return "The starting arch" or "The dungeon's exit"
	 */
	public String aSpecialStair(boolean arch);

	/**
	 * @param down
	 *            Whether the stair goes down or up.
	 * @return "A downward stair" or "An upward stair"
	 */
	public String aStair(boolean down);

	public String aDoor();

	/**
	 * @param you
	 *            Whether to say {@code You pick up blah...} or
	 *            {@code name pick up blah..}.
	 * @param name
	 *            The name of the player picking up. To use only if {@code you}
	 *            is {@code false}.
	 * @param item
	 * @return The message telling that {@code you/name} picks up {@code item}
	 *         on a rack.
	 */
	public String pickUpOnRack(boolean you, String name, Item item);

	public String theChestIsEmpty();

	public String theChestIsOpenedAlready();

	/**
	 * @param item
	 *            The item found, or {@code null} if none.
	 */
	public String slowlyOpenTheChestAndFind(@Nullable Item item);

	/**
	 * @param open
	 * @return {@code An opened chest} or {@code A closed chest}.
	 */
	public String aChest(boolean open);

	public IColoredString<IColor> putRunicOfOn(IRunic.RunicKind runic);

	public String unequip();

	/**
	 * @param item
	 *            The item being enveloped in a haze.
	 * @param runic
	 *            The runic causing the haze, from which the color should be
	 *            extracted.
	 */
	public String aHazeCoalescesAround(Item item, IRunic.RunicKind runic);

	public String yourTeammateLikesThisCaress();

	public String youPickup(Item item);

	public String youDrop(Item i);

	public String youUnequip(Item i);

	public String youCannotEquip(Item i);

	public String youCannotUnequip(Item i);

	public String youCannotUnequipNorDrop(Item i);

	public String youWield(IWeapon item, boolean rightHand);

	public String youPut(IArmor item);

	public String youStrapOnYourArm(Shield s, boolean rightHand);

	public String youEquip(Item item, boolean rightHand);

	public String youCannotWield(IWeapon item);

	public String youKill(MKind monsterKind);

	public String youDie();

	/**
	 * @return The sentence shown when the player does its first kill.
	 */
	public String firstKill();

	public String dealtDamageWithTo(IAnimateElement attacker, @Nullable IWeapon w, IAnimateElement attacked);

	public String disappearsIntoTheVoid(IAnimateElement ae);

	/**
	 * @param hit
	 *            The element dealing the blow.
	 * @param armorOrShield
	 *            Whether {@code hit} is hitting {@code dealer}'s armor or
	 *            shield.
	 * @param dealer
	 *            The defender with an armor or shield of quietus.
	 */
	public String landsABlowOnAndDisappearsIntoTheVoid(IAnimateElement hit, boolean armorOrShield,
			IAnimateElement dealer);

	public String blownAwayByWeapon(IAnimateElement pushed, IWeapon w);

	/**
	 * @param i
	 *            An armor or shield, equipped with a runic of force.
	 */
	public String blownAwayByArmorOrShieldForce(IAnimateElement pushed, IAnimateElement defender, Item i);

	public String isHitByALightning(IAnimateElement hit, boolean dies);

	/**
	 * @param dealer
	 * @param w
	 * @param weakness
	 * @param hit
	 * @return The message displayed when the weapon {@code w} (wielded by
	 *         {@code dealer}), equipped with a slaying runic, hit a monster
	 *         affected by the runic.
	 */
	public String yourFooGlowsAsYouHitTheBlah(IAnimateElement dealer, IWeapon w, RunicKind weakness,
			IAnimateElement hit);

	/**
	 * @param attacker
	 * @param attacked
	 * @return The message displayed when {@code attacker} (that has a runic
	 *         weakness) hits {@code attacked}'s shield, that is equipped with
	 *         this runic.
	 */
	public String theFooGrimacesAsHeHitsTheShieldOfBlah(IAnimateElement attacker, IAnimateElement attacked);

	/**
	 * @param ae
	 * @return A string telling that {@code ae} is paralyzed
	 */
	public String theFooIsParalysed(IAnimateElement ae);

	/**
	 * @param ae
	 * @param defender
	 * @return The string telling that {@code ae} gets paralyzed because he
	 *         lands a blow on {@code defender}'s shield, that has a runic of
	 *         paralysis.
	 */
	public String theFooHitsTheShieldOfAndGetsParalysed(IAnimateElement ae, IAnimateElement defender);

	public String theFooLooksSick(IAnimateElement ae);

	public String theFooDiesOfPoisoning(IAnimateElement ae);

	/**
	 * @param dies
	 *            Whether {@code blownAway} dies.
	 */
	public String crashesAgainstTheWall(IAnimateElement blownAway, boolean dies);

	/**
	 * @param dies
	 *            Whether {@code blownAway} dies.
	 * @param crashedIntoDies
	 *            Whether {@code crashedInto} dies.
	 */
	public String crashesAgainstThe(IAnimateElement blownAway, IAnimateElement crashedInto, boolean dies,
			boolean crashedIntoDies);

	/**
	 * @param parrier
	 * @param attacker
	 * @param w
	 * @return The message telling that {@code parrier} parried {@code attacker}
	 *         's blow using its weapon {@code w}.
	 */
	public String parry(IAnimateElement parrier, IAnimateElement attacker, @Nullable IWeapon w);

	public String wakesUp(IAnimateElement ae);

	public String wavesHisHandAndAFooAppear(IAnimateElement caster, MKind appear);

	/**
	 * @param caster
	 * @param target
	 * @return A message telling "the {@code caster} waves his hands and
	 *         {@code target}'s energy is decupled".
	 */
	public String wavesHisHandAndAFooBloodLustGetsDecupled(IAnimateElement caster, IAnimateElement target);

	/**
	 * @param caster
	 * @param target
	 * @return A message telling "the {@code caster} waves his hands and a
	 *         shield coalesces around {@code target}".
	 */
	public String wavesHisHandAndAShieldCoalesesAround(IAnimateElement caster, IAnimateElement target);

	public String inventoryIsFull();

	/**
	 * @return If {@code q} is -1: "You cannot pickup blah". If {@code q} is 0
	 *         or 1: "You cannot pickup any blah". If {@code q} is 2 or more:
	 *         "You cannot pickup an additional blah".
	 */
	public String cannotPickup(Item.ItemKind ik, int q);

	public String cannotDrop(Item.ItemKind ik);

	public String emptyInventory();

	public String xpotionsOf(int quantity, PotionKind pKind);

	public String yourWoundsInstantlyHeal();

	public String yourLifeIncreasesByFooPourcent(int pourcent);

	/**
	 * @return The text displayed when a potion of fury is drunk.
	 */
	public String forgettingAllYourWoundsYouEnterARagingFury();

	public String cellSize(int cellSize);

	/**
	 * @param level
	 *            A boost level (can be 0).
	 * @param wkind
	 * @return A string of the form "A +x axe" or "An axe" if {@code level} is
	 *         {@code 0}.
	 */
	public String someWeaponKind(int level, IWeapon.WeaponKind wkind);

	/**
	 * @param level
	 *            A boost level (can be 0).
	 * @param akind
	 * @return A string of the form "A +x chain mail" or "A chain mail" if
	 *         {@code level} is {@code 0}.
	 */
	public String someArmorKind(int level, IArmor.ArmorKind akind);

	/**
	 * @param level
	 *            A boost level (can be 0).
	 * @param sKind
	 * @return A string of the form "A +x buckler" or "A buckler" if
	 *         {@code level} is {@code 0}.
	 */
	public String someShieldKind(int level, ShieldKind sKind);

	/**
	 * @param kind
	 * @return A string of the form "A foo runic" where "foo" corresponds to
	 *         {@code kind}.
	 */
	public String someRunic(IRunic.RunicKind kind);

	public String presentItemUsingType(Item ik);

	public String presentWeaponKind(IWeapon.WeaponKind wkind);

	public String presentMonsterKind(MKind mkind);

	public String presentRunicKind(IRunic.RunicKind rkind);

	public String presentShieldKind(ShieldKind sk);

	public String presentArmorKind(IArmor.ArmorKind rkind);

	public String presentPotionActionKind(PotionActionKind pak);

	public String presentWeaponOrShieldActionKind(WeaponOrShieldActionKind pak);

	public String presentArmorActionKind(ArmorActionKind aak);

	public String presentPotionKind(PotionKind pKind);

	/**
	 * A skeletal implementation.
	 * 
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton implements IMessages {

		@Override
		public final String presentItemUsingType(Item ik) {
			switch (ik.getItemKind()) {
			case RUNIC:
				return presentRunicKind(((IRunic) ik).getRunicKind());
			case ARMOR:
				return presentArmorKind(((IArmor) ik).getArmorKind());
			case POTION:
				return presentPotionKind(((Potion) ik).getPotionKind());
			case WEAPON:
				return presentWeaponKind(((IWeapon) ik).getWeaponKind());
			case SHIELD:
				return presentShieldKind(((Shield) ik).getShieldKind());
			}
			throw Utils.newUnmatchedISE(ik.getItemKind());
		}
	}
}
