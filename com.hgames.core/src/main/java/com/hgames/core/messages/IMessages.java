package com.hgames.core.messages;

import java.util.EnumSet;
import java.util.List;

import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.attack.force.ForceBlocker;
import com.hgames.core.attack.force.ForceBlocker.ForceBlockerKind;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.floor.BombOrBarrel;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.TextNoteType;
import com.hgames.core.gridelement.wall.TextNote.UnreadableExplanation;
import com.hgames.core.item.DistanceItem;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicActionKind;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.armor.Armor.ArmorActionKind;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.bomb.Bomb.BombActionKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.misc.Key.KeyActionKind;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingActionKind;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.shield.Shield.ShieldKind;
import com.hgames.core.item.spell.Spell.BeamSpellKind;
import com.hgames.core.item.spell.Spell.ProjectileSpellKind;
import com.hgames.core.item.spell.Spell.SpellActionKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.ILevelBuildingInstructions.LevelKind;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.level.Movable;
import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.ImpossibleSlithing;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.status.Burnable;
import com.hgames.core.status.Wetable;
import com.hgames.core.title.HTitle;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * Text displayed to the user. Each implementation gives the messages in a
 * specific language.
 * 
 * @author smelC
 * 
 * @see MessagesSkeleton
 * @see EnglishMessages
 */
public interface IMessages extends com.hgames.rhogue.messages.IMessages {

	public String aBarrel(BarrelKind bk);

	public String aBookshelf();

	/**
	 * @param open
	 * @return {@code An opened chest} or {@code A closed chest}.
	 */
	public String aChest(boolean open);

	public String achievedOn();

	public String achievementBrief(Achievement a);

	public String achievementDescription(Achievement a);

	public String achievements();

	public String achievements(AchievementDifficulty difficulty);

	public String achievementsCannotBeLoaded();

	public String addPlusThreeToRunicOf(boolean a);

	public String aDoor(boolean closed);

	public String aFooAppears(IAnimate animate);

	public String aFooArisesFromTheGround(IAnimate arising);

	public String aFooEmergesFromTheBombsSmoke(IAnimate animate);

	public String aFooFallsFromTheRoof(IAnimate animate, boolean dies, boolean swoop);

	public String aForge(ForgeKind fk);

	public String afraidOfYourSwingTheFooMustBackAway(IAnimate pushed);

	/**
	 * @param where
	 *            TODO
	 * @param item
	 *            The item being enveloped in a haze.
	 * @param runic
	 *            The runic causing the haze, from which the color should be
	 *            extracted.
	 */
	public String aHazeCoalescesAround(Coord where, Item item, IRunic.RunicKind runic);

	public String ally();

	public String anAltar(Altar.AltarKind ak);

	public String areYouSureYouWantToThrowCastOn(IAnimate doer, DistanceItem tosi, IAnimate target);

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

	public String aStatue(Statue statue);

	/**
	 * @param pickedUp
	 *            null if no item is being picked up.
	 * @param howManyVanish
	 */
	public String asYouPickupTheTheOtherItemsVanish(/* @Nullable */ Item pickedUp, int howManyVanish);

	public String asYouStepInsideTheRoomTheDoorsTurnIntoWalls(int doorsTurned);

	public String asYouStepOnTheCarpetYouFeelAMalevolentForceIsWatchingYou();

	public String aTextNote(TextNote tn);

	public String attack(boolean capitalizeFirst);

	public String AttackRanged();

	public String back(boolean capitalizeFirst);

	public String block(IAnimate blocker, IAnimate attacker);

	/**
	 * @param i
	 *            An armor or shield, equipped with a runic of force.
	 */
	public String blownAwayByArmorOrShieldForce(IAnimate pushed, IAnimate defender, Item i);

	public String blownAwayByForceBeam(IAnimate pushed, IAnimate pusher);

	public String blownAwayByWeapon(IAnimate pushed, IAnimate pusher, Weapon w);

	public String boostHeader();

	public String bumpIntoAltar(Coord where, Altar altar);

	public String bumpIntoArch(Coord where);

	public String bumpIntoStatue(Coord where, Statue statue);

	public List<IColoredString<IColor>> bumpIntoTextNote(TextNoteType tnp, /* @Nullable */ UnreadableExplanation uexpl);

	/**
	 * @param where
	 * @return Messages telling the user bumped into a wall.
	 */
	public String bumpIntoWall(Coord where);

	/** @return The string corresponding to {@code key} right away from the I18N bundle */
	/*
	 * This method is there to avoid an infinity of method in this class, in
	 * EnglishMessages, and in BriefMessages
	 */
	public String bundle_get(String key);

	/** @return The string corresponding to {@code key} right away from the I18N bundle */
	/*
	 * This method is there to avoid an infinity of method in this class, in
	 * EnglishMessages, and in BriefMessages
	 */
	public String bundle_format(String key, Object... args);

	public String cancelCast(SpellKind sk);

	public String cancelExploreMode();

	public String cancelThrow();

	/**
	 * @param ak
	 * @return The message explaining that {@code ak} cannot be activated, not
	 *         because it is inative, but because the player's inventory or status
	 *         doesn't allow it.
	 */
	public String cannotActivateAltar(Altar.AltarKind ak);

	/**
	 * @param where
	 *            TODO
	 * @param rightHere
	 * @param ik
	 * @return A message of the form "You cannot drop {@code i.getItemKind()}", plus
	 *         "right here" if {@code right here} is {@code true}.
	 */
	public String cannotDrop(Coord where, Item i, boolean rightHere);

	/** @return A message telling that the player can't go to this location. */
	public String cannotGoGeneric();

	/**
	 * @return If {@code ik} is null: You cannot pickup an additional item. Else:
	 * 
	 *         <p>
	 *         If {@code q} is -1: "You cannot pickup blah". If {@code q} is 0 or 1:
	 *         "You cannot pickup any blah". If {@code q} is 2 or more: "You cannot
	 *         pickup an additional blah".
	 *         </p>
	 */
	public String cannotPickup(/* @Nullable */ Item i, int q);

	/** The name for the pixely font in the options screen */
	public String classy();

	/** Callback stating that last {@link #getWhere()} value should be removed */
	public void clearData();

	/**
	 * @param ae
	 * @param down
	 * @return Whether {@code ae} is going down the stairs, or up the stairs.
	 */
	public String comesFromTheStair(IAnimate ae, boolean down);

	public String Continue_();

	/**
	 * @param where
	 * @param statue
	 * @param initial
	 *            Whether it's first turn where the statue is cracking.
	 */
	public String cracksAppearOnTheStatue(Coord where, Statue statue, boolean initial);

	/**
	 * @param dealer
	 *            The element with the force runic
	 * @param blownAway
	 *            The element getting pushed away
	 * @param dies
	 *            Whether {@code blownAway} dies.
	 * @param crashedIntoDies
	 *            Whether {@code crashedInto} dies.
	 * @param trigger
	 *            The item causing {@code blownAway} to be pushed back. If it's a
	 *            weapon, {@code blownAway} is receiving a blow; if it's an armor or
	 *            shield, {@code blownAway} just dealt a blow on such an item
	 *            equipped with force, or {@code blownAway} got hit by a force
	 *            spell.
	 */
	public String crashesAgainstThe(IAnimate dealer, IAnimate blownAway, IAnimate crashedInto, boolean dies,
			boolean crashedIntoDies, ItemWithRunics trigger);

	/**
	 * @param dealer
	 *            The element with the force runic.
	 * @param blownAway
	 *            The element getting pushed away
	 * @param blocker
	 *            Against what {@code blownAway} crashes. Cannot be
	 *            {@link ForceBlockerKind#ANIMATE}.
	 * @param dies
	 *            Whether {@code blownAway} dies.
	 * @param trigger
	 *            The item causing {@code blownAway} to be pushed back. If it's a
	 *            weapon, {@code blownAway} is receiving a blow; if it's an armor or
	 *            shield, {@code blownAway} just dealt a blow on such an item
	 *            equipped with force, or {@code blownAway} got hit by a force
	 *            spell.
	 */
	public String crashesAgainstTheWhat(IAnimate dealer, IAnimate blownAway, ForceBlocker blocker, boolean dies,
			ItemWithRunics trigger);

	/**
	 * @return The text for the "Credits" button
	 */
	public String credits();

	public String crunchFoliage();

	/**
	 * @return The string put on the right of a worn item when it is being cursed.
	 */
	public String cursed();

	public String damage(boolean capitalize);

	public String dashCoolDownAfterSpecialDaggerAttack();

	/**
	 * @param attacker
	 * @param w
	 * @param attacked
	 * @param kill
	 * @return A message of the form {@code attacker slices/cuts/hits attacked} and
	 *         optionally {@code and kills him}.
	 */
	public String dealtDamageWithTo(IAnimate attacker, /* @Nullable */Weapon w, IAnimate attacked, boolean kill);

	public String defense();

	/**
	 * @param depth
	 * @param crash
	 *            Whether this is a jump from the previous level.
	 * @param dies
	 *            Whether you die in the process.
	 * @return The message shown when arriving at {@code depth} or null if none.
	 */
	public <I extends ILevelIdentifier> /* @Nullable */ String depth(HTitle<I> title, I depth, int score, boolean crash,
			boolean dies);

	public String description();

	public String Direction(boolean leftOrRight);

	public String disappearsIntoTheVoid(IAnimate ae);

	public String diveIntoTheDepthsQuestion();

	public String emptyInventory();

	public String enterTheDungeonQuestion();

	public String escapedTheDungeon();

	public String evasion(boolean capitalize);

	public String EvasionRanged();

	/**
	 * @param item
	 *            A defensive item
	 */
	public String feelHealthierAsFooDefenseBlocksABlow(IAnimate sucker, Item item, IAnimate sucked);

	public String feelHealthierAsFooWeaponSucksUpTheBlahLife(IAnimate sucker, Weapon w, IAnimate sucked);

	/**
	 * @param caster
	 *            The caster if visible, otherwise null.
	 * @param dier
	 */
	public String fingerOfDeath(/* @Nullable */ IAnimate caster, IAnimate dier);

	/**
	 * @return The sentence shown when the player does its first kill.
	 */
	public String firstKill();

	public String fledTheDungeon();

	public String Font();

	/**
	 * @param ae
	 *            The element being unaffected
	 * @param rk
	 *            An offensive item.
	 * @param dealer
	 *            The element dealing the blow on {@code ae}
	 * @return {@code ae} is unaffected by {@code rk} (that is on {@code item}).
	 */
	public String fooIsUnaffectedByBlah(IAnimate ae, RunicKind rk, Item item, IAnimate dealer);

	/**
	 * @return The text displayed when a potion of fury affects {@code animate}.
	 */
	public String forgettingAllHisWoundsTheFooEntersARagingFury(IAnimate animate, boolean drinkOrSpill);

	public String Fullscreen();

	public IClassesDescriptions getClassesDescriptions();

	/** @return The color of the last message */
	public /* @Nullable */ IColor getColor();

	// FIXME CH Check caller for Nullable
	public /* @Nullable */ IDescriptions getDescriptions();

	// FIXME CH Check caller for Nullable
	public /* @Nullable */ IHelp getHelp();

	/**
	 * @param howItWent
	 *            {@code -1} if the player did not get far, {@code 0} if he went to
	 *            the middle depths, {@code 1} if he went really far.
	 * @return The text displayed before the kill list after loosing.
	 */
	public String getLoseText(int howItWent);

	public String getMenuName(ToggableMenu tm, boolean firstWord);

	/** @return The style of the last message */
	public MessageStyle getMessageStyle();

	public IMonstersPitch getMonstersPitch();

	public ISuggestions getSuggestions();

	/** @return Where to display the last message */
	public /* @Nullable */ Coord getWhere();

	/** @return The text displayed before the kill list after a win. */
	public String getWinText();

	/**
	 * @return The string put on the right of an item (a weapon or shield) when it
	 *         is held by a hand.
	 */
	public String hand(Hands hands);

	public String health();

	/** @return The text for the "Help" button. */
	public String Help();

	public String heresYourKillList(boolean plural);

	public String highScores();

	public String highScoresCannotBeLoaded();

	public String hitByBeam(IAnimate hit, boolean affected);

	public String hitByDragonBreath(IAnimate hit, IAnimate caster, DragonColor color);

	public String inventory();

	public String inventoryIsFull();

	public boolean isBrief();

	public String isHitByALightning(IAnimate hit, boolean dies);

	public String isThatOkayWithYou();

	/**
	 * @param killer
	 *            null if unknown
	 * @param level
	 *            the level where kill, or null if unknown
	 */
	public String killedBy(/* @Nullable */ IAttacker killer, ILevelIdentifier level);

	public String kills(IAnimate dealer, IAnimate killed);

	/**
	 * @param hit
	 *            The element dealing the blow.
	 * @param armorOrShield
	 *            Whether {@code hit} is hitting {@code dealer}'s armor or shield.
	 * @param dealer
	 *            The defender with an armor or shield of quietus.
	 */
	public String landsABlowOnAndDisappearsIntoTheVoid(IAnimate hit, boolean armorOrShield, IAnimate dealer);

	public String language();

	public String language(Language l);

	public String lockedAchievement();

	public String melee(boolean capitalize);

	public String melt();

	public String menuHelp(boolean cancel, boolean mouse, boolean mouseLeft, boolean mouseRight);

	public String movingPastThisBenchIsSlow();

	public String neutral();

	/**
	 * @return The text for the "New Game" button
	 */
	public String newGame();

	public String no();

	public String noEligibleItemToMeltAtForge();

	public <T> IColoredString<T> noEligibleRunicToTransmuteAtForge(HColorCenter<T> hcc, Forge forge);

	public String ok();

	public String ONOrOFF(boolean onOrOff);

	/** @return The text for the "Options" button */
	public String Options();

	/**
	 * @param parrier
	 * @param attacker
	 * @param w
	 * @return The message telling that {@code parrier} parried {@code attacker} 's
	 *         blow using its weapon {@code w}.
	 */
	public String parry(IAnimate parrier, IAnimate attacker, /* @Nullable */Weapon w);

	/**
	 * @param you
	 *            Whether to say {@code You pick up blah...} or
	 *            {@code name pick up blah..}.
	 * @param name
	 *            The name of the player picking up. To use only if {@code you} is
	 *            {@code false}.
	 * @param item
	 * @param rackOrBookshelf
	 * @return The message telling that {@code you/name} picks up {@code item} on a
	 *         rack/bookshelf.
	 */
	public String pickUpOnRackOrBookshelf(boolean you, String name, Item item, boolean rackOrBookshelf);

	/** The name for the pixely font in the options screen */
	public String pixely();

	/**
	 * @param monsterKind
	 * @return The plural of {@code monsterKind}.
	 */
	public String plural(MKind monsterKind);

	public String poisonedToDeath();

	public String presentArmorActionKind(ArmorActionKind k);

	/** @return Banded Mail, Plate Armor, etc. */
	public String presentArmorKind(ArmorKind akind);

	public String presentBombActionKind(BombActionKind bak);

	public String presentBombKind(BombKind k);

	public String presentEffectKind(EffectKind k, boolean pastPerfect);

	public String presentKeyActionKind(KeyActionKind a);

	public <I extends ILevelIdentifier> String presentLevelIdentifier(I levelID);

	/**
	 * @param mkind
	 * @return The name of a monster, as a noun phrase. Examples include: "goblin",
	 *         "kobold", and "goblin necromancer".
	 */
	public String presentMonsterKind(MKind mkind);

	public String presentPotionActionKind(PotionActionKind pak);

	public String presentPotionKind(Potion p);

	public String presentRingActionKind(RingActionKind k);

	/**
	 * @param k
	 * @return The ring's kind, without the "ring" suffix
	 */
	public String presentRingKind(RingKind k);

	public String presentRunicActionKind(RunicActionKind rak);

	/**
	 * @param rkind
	 * @return The noun phrase representing {@code rkind}.
	 */
	public String presentRunicKind(RunicKind rkind);

	public String presentRunicKindForItem(IRunic.RunicKind rkind, ItemWithRunicKind iwr);

	public String presentShieldKind(ShieldKind sk);

	public String presentSimpleItemKind(Item item);

	public String presentSpellActionKind(SpellActionKind rak);

	public String presentSpellKind(SpellKind sk);

	public String presentWeaponKind(WeaponKind wkind);

	public String presentWeaponOrShieldActionKind(WeaponOrShieldActionKind wak, boolean weaponOrShield);

	/**
	 * @param wounded
	 *            The animate whose protection haze is being hit.
	 * @param absorbed
	 *            The amount of damage absorbed
	 * @param vanishes
	 *            Whether {@code absorbed} brings protection to 0.
	 */
	public String protectionProtects(IAnimate wounded, int absorbed, boolean vanishes);

	public IColoredString<IColor> putRunicOfOn(IRunic.RunicKind runic);

	/** @return The text for the "Quit" button */
	public String quit();

	/**
	 * @return The text for the "Quit Without Saving " button
	 */
	public String quitWithoutSaving();

	public String rangedAttacks();

	public String regenerates();

	/** @return The text for the "Resume" button. */
	public String Resume();

	public String rightClickToCancel();

	/**
	 * @return The text for the "Save and Quit" button
	 */
	public String saveAndQuit();

	public String scrollMe();

	public String sleeping();

	public String slitThroatOf(IAnimate attacker, IAnimate attacked);

	/**
	 * @param item
	 *            The item found, or {@code null} if none.
	 */
	public String slowlyOpenTheChestAndFind(/* @Nullable */Item item);

	/**
	 * @param level
	 *            A level (can be 0).
	 * @param runic
	 *            To what {@code level} corresponds
	 * @param akind
	 * @return A string of the form "+x chain mail" (if runic is boost), "+x foo
	 *         chain mail" (if runic is not boost) or "chain mail" if {@code level}
	 *         is {@code 0}.
	 */
	public IColoredString<IColor> someArmorKind(int level, RunicKind runic, Armor.ArmorKind akind);

	/**
	 * @param k
	 * @return A string of the form "A foo"
	 */
	public String someMiscItem(MiscItem mi);

	/**
	 * @param high
	 *            Whether this is high grass
	 * @param level
	 *            A level in-between {@code 0} (inclusive) and {@code 2}
	 *            (inclusive). The greater the level the more the grass has been
	 *            stepped on.
	 * @return A message telling that the grass has been stepped on.
	 */
	public String someoneSteppedOnGrass(boolean high, int level);

	/**
	 * @param level
	 *            A boost level (can be 0).
	 * @param k
	 * @return A string of the form "A +x wisdom ring" or "A wisdom ring" if
	 *         {@code level} is {@code 0}.
	 */
	public IColoredString<IColor> someRingKind(int level, RingKind k);

	/**
	 * @param kind
	 * @return A string of the form "howMany foo runic(s)" where "foo" corresponds
	 *         to {@code kind}.
	 */
	public String someRunic(int howMany, IRunic.RunicKind kind);

	/**
	 * @param level
	 *            A boost level (can be 0).
	 * @param sKind
	 * @return A string of the form "+x buckler" or "+x foo buckler" or "buckler" if
	 *         {@code level} is {@code 0}.
	 */
	public IColoredString<IColor> someShieldKind(int level, RunicKind runic, ShieldKind sKind);

	/**
	 * @param sk
	 *            A spell kind, or null for a blank spell.
	 * @param level
	 *            The spell's level
	 * @param colorSpell
	 * @return A string of the form "A +x protection spell" or "A protection spell"
	 *         if {@code level} is {@code 0}.
	 */
	public IColoredString<IColor> someSpell(/* @Nullabl */ SpellKind sk, int level, boolean colorSpell);

	public String somethingUselessHappens(IAnimate affected);

	/**
	 * @param level
	 *            A boost level (can be 0).
	 * @param wkind
	 * @return A string of the form "+x axe" if runic is boost, or "axe" if
	 *         {@code level} is {@code 0} or "+x foo axe" if runic is not boost
	 */
	public IColoredString<IColor> someWeaponKind(int level, RunicKind runic, Weapon.WeaponKind wkind);

	public String spillsOn(Coord w);

	public String StatusPanelPosition();

	public String theBarrelBlowsUp(Coord w);

	public String theBombOrBarrelGoesBOOM(BombOrBarrel b);

	public String theBookshelfIsEmpty();

	public String theChestIsEmpty();

	public String theChestIsOpenedAlready();

	public String theDoorTeleportsInABlueHaze(Coord w, boolean disappearance);

	public String theDynamiteBlowsUp(Coord w, boolean bombOrBarrel, DestroyKind what);

	public String theDynamitesBlowKills(IAnimate killed);

	public String theEggHatchesAndAFooAppears(IAnimate appears);

	public String theFloorIsCoveredWithLuxuousCarpets();

	public String theFooAuraFades(IAnimate animate);

	public String theFooBecomesOfManyColors(IAnimate ae, boolean hadAlready, boolean drinkOrSpill);

	public /* @Nullable */ String theFooCastsSomething(/* @Nullable */ IAnimate caster);

	public String theFooDiesOfPoisoning(IAnimate ae);

	/**
	 * @param drinker
	 * @param drinkOrSpill
	 *            Whether the potion is drank or spilt
	 * @param poisonWearsOut
	 *            Whether some poison effect is removed when drinking the potion.
	 */
	public String theFooDrinksThePoisonImmunityPotion(IAnimate drinker, boolean drinkOrSpill, boolean poisonWearsOut);

	public String theFooDrinksTheStoneHeartPotion(IAnimate ae, boolean drinkOrSpill);

	public String theFooExplodesUponDying(IAnimate foo);

	public String theFooGrimacesAsHeCastsQuietus(IAnimate attacker);

	/**
	 * @param attacker
	 * @param attacked
	 * @return The message displayed when {@code attacker} (that has a runic
	 *         weakness) hits {@code attacked}'s shield/armor, that is equipped with
	 *         this runic.
	 */
	public String theFooGrimacesAsHeHitsTheDefenseOfBlah(IAnimate attacker, boolean shieldOrArmor, IAnimate attacked);

	/**
	 * @param ae
	 * @param defender
	 * @return The string telling that {@code ae} gets paralyzed because he lands a
	 *         blow on {@code defender}'s shield, that has a runic of paralysis.
	 */
	public String theFooHitsTheAmorPieceOfAndGetsParalysed(IAnimate ae, IAnimate defender, boolean armorOrShield);

	/**
	 * Do not call me directly, use {@link IAttackSolver.Skeleton}'s gateway.
	 * 
	 * @param hit
	 * @param bsk
	 * @param caster
	 *            null if not visible.
	 * @param affected
	 */
	public String theFooIsAffectedOrNotByTheBeamFiredBy(IAnimate hit, BeamSpellKind bsk,
			/* @Nullable */ IAnimate caster, boolean affected);

	public String theFooIsAtFullHealthAlready(IAnimate foo);

	public String theFooIsBloodLusted(IAnimate boosted);

	public String theFooIsCoveredWithPoisonLiquid(IAnimate foo);

	public String theFooIsKilledByTheNegationPotion(IAnimate animate, boolean drinkOrSpill);

	/**
	 * @param ae
	 * @return A string telling that {@code ae} is paralyzed
	 */
	public String theFooIsParalysed(IAnimate ae);

	public String theFooIsProtected(IAnimate affected);

	public String theFooIsSlowedDownAsAPurpleHaze(IAnimate affected);

	/**
	 * @param psk
	 *            The projectile kind or null for {@link SpellKind#DRAGON_BREATH}.
	 * @param dies
	 *            Whether {@code hit} dies in the process.
	 */
	public String theFooIsUnaffectedByTheProjectile(IAnimate hit, ProjectileSpellKind psk);

	/**
	 * @param lifeOrHealth
	 *            True when a life potion is being drank, false for a health potion;
	 *            null for a health spell
	 */
	public String theFooLooksHealthier(IAnimate animate, Boolean lifeOrHealth, boolean hasEffect);

	public String theFooLooksSick(IAnimate ae);

	public String theFooMissesItsSpecialAttack(IAnimate attacker, Weapon w);

	public String theFooOpensTheLockedDoorWithAKey(IAnimate element);

	public String theFooSeemsToHaveForgottenSomething(IAnimate animate);

	/**
	 * @param psk
	 *            The projectile kind or null for {@link SpellKind#DRAGON_BREATH}.
	 * @param dies
	 *            Whether {@code hit} dies in the process.
	 */
	public String theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(IAnimate hit, ProjectileSpellKind psk,
			boolean dies);

	public String theFooSpellsAreDrained(IAnimate animate);

	/**
	 * @param disappearance
	 *            Whether this is the message for {@code animate} disappearing from
	 *            its teleportation source, or for {@code animate} appearing at its
	 *            teleporation destination.
	 * @param disappearanceWasVisible
	 *            Makes only sense if {@code disappearance} is false. It indicates
	 *            if the disappearance was visible.
	 */
	public String theFooTeleportsInABlueHaze(IAnimate animate, boolean disappearance, boolean disappearanceWasVisible);

	public String theFooUsesChessKnightMove(IAnimate mover);

	public String theFooUsesJump(IAnimate jumper, /* @Nullable */ IAnimate jumpedAbove);

	public String theGhostWandersSilently();

	public String theNinjaUnravelsHisHidingCloak(IAnimate ninja);

	public String thePotionHasNoEffect(Potion pk, IAnimate target);

	/**
	 * @param potion
	 *            The potion being thrown
	 * @param wet
	 *            The thing being covered with {@code potion}'s liquid
	 * @param splashOrDrip
	 *            Whether it's the initial splash or if the liquid continues
	 *            dripping.
	 */
	public String thePotionLiquidSplahesTheWhat(Coord w, Potion potion, Wetable wet, boolean splashOrDrip);

	public String thePotionsFlaskUselessBreaksOn(Potion pk, EnumSet<IMapCell.MapCellKind> spiltOn);

	public String thePotionSpillsOnTheFoo(IAnimate animate, Potion pk);

	public String theSpellHasNoEffect(IAnimate caster, SpellKind k);

	/**
	 * Method called when an item or a barrel is teleported away by the player.
	 * 
	 * @param disappearance
	 *            Whether this is the message for {@code item/bk} disappearing from
	 *            its teleportation source, or for {@code item/bk} appearing at its
	 *            teleporation destination.
	 * @param movable
	 *            A <b>non-animate</b> instance of {@link Movable}.
	 */
	public String theThingTeleportsInABlueHaze(boolean disappearance, Movable movable);

	public String theWallCrumblesToDustAndAFooAppears(IAnimate appears);

	/**
	 * Method called when a wall is teleported away by the player.
	 * 
	 * @param disappearance
	 *            Whether this is the message for {@code k} disappearing from its
	 *            teleportation source, or for {@code k} appearing at its
	 *            teleporation destination.
	 */
	public String theWallTeleportsInABlueHaze(Coord w, boolean disappearance, WallKind k);

	public String theWhatBurns(Coord w, Burnable b);

	public String theWhatFallsIntoTheChasm(Movable addable, boolean swoop);

	public IColoredString<IColor> toSaveKeyStrokesYouMayUse(IColor shortcutColor, ShortcutSuggestionKind action,
			String[] shortcuts);

	public String toughnessProtectsYou(int reduction, int howManyRings, boolean totem);

	public String transmute();

	public <T> IColoredString<T> transmuteInto(HColorCenter<T> hcc, RunicKind rk);

	public String twoHanded(boolean upperCase);

	public String unequip();

	public String waitingForAchievements(int remainingTime);

	public String waitingForHighScores(int remainingTime);

	public String wakesUp(IAnimate ae);

	/**
	 * @param caster
	 *            The caster, if visible.
	 * @param appear
	 *            The appearing monster, if visible.
	 */
	public String wavesHisHandsAndAFooAppear(/* @Nullable */ IAnimate caster, /* @Nullable */ MKind appear);

	/**
	 * @param caster
	 *            The caster if visible.
	 * @param target
	 *            The target if visible.
	 * @return A message telling "the {@code caster} waves his hands and
	 *         {@code target}'s energy is decupled".
	 */
	public String wavesHisHandsAndAFooBloodLustGetsDecupled(/* @Nullable */ IAnimate caster,
			/* @Nullable */ IAnimate target);

	/**
	 * @param caster
	 * @param target
	 * @return A message telling "the {@code caster} waves his hands and a shield
	 *         coalesces around {@code target}".
	 */
	public String wavesHisHandsAndAProtectiveHazeCoalesesAround(/* @Nullable */ IAnimate caster,
			/* @Nullable */ IAnimate target);

	/**
	 * Either {@code caster} or {@code target} is guaranteed to be non null.
	 * 
	 * @param caster
	 *            The caster, if visible
	 * @param target
	 *            The target, if visible
	 * @param drained
	 *            The number of spells drained. May be 0 (iff caster != null).
	 */
	public String wavesHisHandsAndCastsMagicDrainOn(/* @Nullable */ IAnimate caster, /* @Nullable */ IAnimate target,
			int drained);

	/**
	 * @param caster
	 *            Visible if non null.
	 * @param target
	 *            Visible if non null.
	 */
	public String wavesHisHandsButProtectionFails(/* @Nullable */ IAnimate caster, /* @Nullable */ IAnimate target);

	public String wavesHisHandsToCastSomething(IAnimate caster);

	/**
	 * The message shown after {@link #depth(int, int, boolean, boolean)} for
	 * {@link LevelKind}s different from {@link LevelKind#GENERATED} and
	 * {@link LevelKind#UNKNOWN_HANDWRITTEN}.
	 */
	public /* @Nullable */ String welcome(LevelKind level);

	public String welcomeBackToDepth(int depth);

	/** @return The string put on the right of an armor when it is being worn. */
	public String worn();

	public String xBombsOf(int count, BombKind k);

	public String xpotionsOf(int count, Potion k);

	public <T> IColoredString<T> youAchieved(HColorCenter<T> hcc, Achievement a);

	public String youBatterYourOnTheForgeAndExtract(ItemWithRunics iwr, int nbRunics);

	public String youBecomeColorblind();

	public String youBecomePermanentlyTelepathic();

	/**
	 * @param bk
	 * @param keyboard
	 * @return Whether there's a keyboard available.
	 */
	public String youBumpIntoTheBarrel(IAnimate doer, BarrelKind bk, boolean keyboard);

	public IColoredString<IColor> youCannotCastThisSpellYet(/* @Nullable */ SpellKind sk, int cooldown);

	public String youCannotDashBecauseYourEquipmentIsTooHeavy();

	public String youCannotDiveIntoTheDepthsItWouldKillYou();

	public String youCannotEquip(IAnimate doer, Item i);

	public String youCannotPullOrPushTheBarrels(IAnimate doer);

	public String youCannotRaiseAnAdditional(MKind mkind, int max);

	public String youCannotSlitTheFooThroat(IAnimate animate, ImpossibleSlithing is);

	/**
	 * @param i
	 * @return A message telling that {@code i} cannot be unequipped.
	 */
	public String youCannotUnequip(IAnimate doer, Item i);

	/**
	 * @param i
	 * @param cursed
	 *            Whether {@code i} cannot be unequipped/dropped because it is
	 *            cursed.
	 */
	public String youCannotUnequipNorDrop(IAnimate doer, Item i, boolean cursed);

	public String youCannotUseASpecialAttackYet(int cooldown);

	public String youDie();

	public String youDieByFallingIntoTheAbyss();

	public String youDontHaveAnyHighScoreYet();

	public String youDrop(Coord w, Item i, boolean inChasm);

	public String youEnterWhatSeemsToBeAnOldTreasureVault(/* @Nullable */ char[] tellDescribeShortcut);

	public String youEquip(IAnimate doer, Item item, Hands hands, boolean tellSpecial);

	/**
	 * @return The text displayed when a potion of telepathy is drunk.
	 */
	public String youFeelNearbyCreaturesAndMagic();

	public String youFeelThatSomethingIsMovingUnderground();

	public String youFeelThatTheMagnificientColorAuraAroundYouDrainSomeOfYourLife();

	public String youFeelThatYourWeaponAbsorbsYourVitalEnergy(WeaponKind wk);

	public String youHearAGrindingSoundAndSeeTheWallsBehindYou(Coord w, boolean wallVisible, boolean closingUp);

	public String youHearTheAssassinShoutAMenace(boolean visible);

	/**
	 * @param exactlyOne
	 *            Whether exactly one item must be unequipped to wield
	 *            {@code toEquip}
	 * @param toEquip
	 *            The item to equip is unequipping is done, or null
	 */
	public String youNeedToUnequip(boolean exactlyOne, ItemWithRunics toEquip);

	public String youPickup(Coord w, Item item);

	public String youPullOrPushTheBarrels(IAnimate doer, boolean pullOrPush, int nbBarrels);

	public String youPut(Armor item);

	public String youPutOnYourFinger(Ring r, boolean rightHand);

	public String youreInWaterUntilTheKnees();

	public String yourFinalScoreIs(int score);

	/**
	 * @param dealer
	 * @param w
	 * @param weakness
	 * @param hit
	 * @return The message displayed when the weapon {@code w} (wielded by
	 *         {@code dealer}), equipped with a slaying runic, hit a monster
	 *         affected by the runic.
	 */
	public String yourFooGlowsAsYouHitTheBlah(IAnimate dealer, Weapon w, RunicKind weakness, IAnimate hit);

	public String yourFooMergesWithYourBody(ItemWithRunics iwr);

	public String yourHealthIncreasesFooPourcent(int pourcent);

	public String yourItemRusts(Item item);

	public IColoredString<IColor> yourSpellIsReady(SpellKind sk);

	public String yourTeammateLikesThisCaress();

	public String youRushOnTheFooAndDealADevastatingBlow(IAnimate attacked);

	public String youSearchYourPackForAMatchingKeyButCannotFindOne(int numberOfKeysYouHave);

	public String youSeeFumesComingOutTheFloor(PoisonousAreaKind pak);

	public String youStartSwimming(Coord where, boolean worriedAboutMetallicItems);

	/**
	 * @param high
	 *            Whether this is high grass
	 */
	public String youStepOnGrass(boolean high);

	public String youStepOnRubble();

	public String youStrapOnYourArm(Shield s);

	public IColoredString<IColor> youTransmute(RunicKind in, RunicKind out);

	public String youUnequip(IAnimate animate, Item i);

	public String youWait(IAnimate animate);

	public String youWield(Weapon item, Hands hands, boolean tellSpecial);

	public String youWinOrLose(boolean winOrLose);

	/**
	 * Enum that makes sense for many languages.
	 * 
	 * @author smelC
	 */
	static enum Gender {
		FEMALE, MALE, NEUTRAL
	}

	/**
	 * @author smelC
	 */
	static enum Hands {
		// Don't change names, they are used in i18n
		BOTH, LEFT, RIGHT;
	}

	/**
	 * @author smelC
	 */
	public enum MessageStyle {
		BRIEF, LONG
	}

}
