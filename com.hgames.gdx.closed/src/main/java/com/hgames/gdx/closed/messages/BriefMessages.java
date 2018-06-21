package com.hgames.gdx.closed.messages;

import java.util.EnumSet;
import java.util.List;

import com.badlogic.gdx.utils.I18NBundle;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.attack.force.ForceBlocker;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.floor.BombOrBarrel;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.TextNoteType;
import com.hgames.core.gridelement.wall.TextNote.UnreadableExplanation;
import com.hgames.core.item.DistanceItem;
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
import com.hgames.core.messages.IClassesDescriptions;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IHelp;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.IMonstersPitch;
import com.hgames.core.messages.ISuggestions;
import com.hgames.core.messages.Language;
import com.hgames.core.monster.ImpossibleSlithing;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.status.Burnable;
import com.hgames.core.status.Wetable;
import com.hgames.core.title.HTitle;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class BriefMessages implements IMessages {

	protected final I18NBundle bundle;
	protected /* @Nullable */ Coord where;

	public BriefMessages(I18NBundle bundle) {
		this.bundle = bundle;
	}

	@Override
	public final String aBarrel(BarrelKind bk) {
		return null;
	}

	@Override
	public final String aBookshelf() {
		return null;
	}

	@Override
	public final String aChest(boolean open) {
		return null;
	}

	@Override
	public String achievedOn() {
		return bundle.get("achieved_on");
	}

	@Override
	public String achievementBrief(Achievement a) {
		switch (a) {
		case BARFLY:
		case CHUCK_NORRIS:
		case DRAGON_SLAYER:
		case DWARF_DOOR_KNOCK:
		case FRODO:
		case GIMLI:
		case GKING_SLAYER:
		case GQUEEN_SLAYER:
		case ITS_A_TRAP:
		case PEASANT:
		case PERMANENTLY_TELEPATHIC:
		case PURIFIER:
		case ROOKIE:
			return bundle.get("achievement_" + a.name());
		case REACH_DEPTH_2:
		case REACH_DEPTH_3:
		case REACH_DEPTH_4:
		case REACH_DEPTH_5:
		case REACH_DEPTH_6:
		case REACH_DEPTH_7:
		case REACH_DEPTH_8:
		case REACH_DEPTH_9:
		case REACH_DEPTH_10:
		case REACH_DEPTH_11:
		case REACH_DEPTH_12:
		case REACH_DEPTH_13:
		case REACH_DEPTH_14:
			return bundle.get("mercenary_" + a.getDifficulty().name()) + a.depth();
		}
		throw Utils.newUnmatchedISE(a);
	}

	@Override
	public String achievementDescription(Achievement a) {
		switch (a) {
		case BARFLY:
		case CHUCK_NORRIS:
		case DRAGON_SLAYER:
		case DWARF_DOOR_KNOCK:
		case FRODO:
		case GIMLI:
		case GKING_SLAYER:
		case GQUEEN_SLAYER:
		case ITS_A_TRAP:
		case PEASANT:
		case PERMANENTLY_TELEPATHIC:
		case PURIFIER:
		case ROOKIE:
			return bundle.get("achievement_desc_" + a.name());
		case REACH_DEPTH_2:
		case REACH_DEPTH_3:
		case REACH_DEPTH_4:
		case REACH_DEPTH_5:
		case REACH_DEPTH_6:
		case REACH_DEPTH_7:
		case REACH_DEPTH_8:
		case REACH_DEPTH_9:
		case REACH_DEPTH_10:
		case REACH_DEPTH_11:
		case REACH_DEPTH_12:
		case REACH_DEPTH_13:
		case REACH_DEPTH_14:
			return bundle.get("achievement_desc_REACH_DEPTH" + a.depth());
		}
		throw Utils.newUnmatchedISE(a);
	}

	@Override
	public String achievements() {
		return bundle.get("Achievements");
	}

	@Override
	public String achievements(AchievementDifficulty difficulty) {
		return bundle.get("achievement_difficulty_" + difficulty.name());
	}

	@Override
	public String achievementsCannotBeLoaded() {
		return bundle.get("achievements_cannot_be_loaded");
	}

	@Override
	public String activate() {
		return bundle.get("Activate");
	}

	@Override
	public String addPlusThreeToRunicOf(boolean a) {
		return null;
	}

	@Override
	public String aDoor(boolean closed) {
		return null;
	}

	@Override
	public String aFooAppears(IAnimate animate) {
		setsWhere(animate);
		return appears();
	}

	@Override
	public String aFooArisesFromTheGround(IAnimate arising) {
		setsWhere(arising);
		return bundle.get("Arises");
	}

	@Override
	public String aFooEmergesFromTheBombsSmoke(IAnimate animate) {
		setsWhere(animate);
		return appears();
	}

	@Override
	public String aFooFallsFromTheRoof(IAnimate animate, boolean dies, boolean swoop) {
		setsWhere(animate);
		return falls();
	}

	@Override
	public String aForge(ForgeKind fk) {
		return null;
	}

	@Override
	public String afraidOfYourSwingTheFooMustBackAway(IAnimate pushed) {
		setsWhere(pushed);
		return bundle.get("Backs_aways");
	}

	@Override
	public String aHazeCoalescesAround(Coord w, Item item, RunicKind runic) {
		setsWhere(w);
		switch (runic) {
		case DRAGON_SLAYING:
		case FORCE:
		case LIGHTNING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
		case VANILLA:
			return bundle.get("boost_" + runic.name());
		}
		throw Exceptions.newUnmatchedISE(runic);
	}

	@Override
	public String ally() {
		return bundle.get("ally");
	}

	@Override
	public String anAltar(AltarKind ak) {
		return null;
	}

	@Override
	public String areYouSureYouWantToThrowCastOn(IAnimate doer, DistanceItem tosi, IAnimate target) {
		return bundle.get("are_you_sure_you_want_to_throw_cast_on");
	}

	@Override
	public String aSpecialStair(boolean arch) {
		return null;
	}

	@Override
	public String aStair(boolean down) {
		return null;
	}

	@Override
	public String aStatue(Statue statue) {
		return null;
	}

	@Override
	public String asYouPickupTheTheOtherItemsVanish(Item pickedUp, int howManyVanish) {
		return null;
	}

	@Override
	public String asYouStepInsideTheRoomTheDoorsTurnIntoWalls(int doorsTurned) {
		return null;
	}

	@Override
	public String asYouStepOnTheCarpetYouFeelAMalevolentForceIsWatchingYou() {
		return null;
	}

	@Override
	public String aTextNote(TextNote tn) {
		return null;
	}

	@Override
	public String attack() {
		return bundle.get("attack");
	}

	@Override
	public String block(IAnimate blocker, IAnimate attacker) {
		return bundle.get("Blocks");
	}

	@Override
	public String blownAwayByArmorOrShieldForce(IAnimate pushed, IAnimate defender, Item i) {
		return Pushed();
	}

	@Override
	public String blownAwayByForceBeam(IAnimate pushed, IAnimate pusher) {
		return Pushed();
	}

	@Override
	public String blownAwayByWeapon(IAnimate pushed, IAnimate pusher, Weapon w) {
		return Pushed();
	}

	@Override
	public String boostHeader() {
		return bundle.get("Boost_colon");
	}

	@Override
	public String bumpIntoAltar(Coord w, Altar altar) {
		setsWhere(w);
		return Bump();
	}

	@Override
	public String bumpIntoArch(Coord w) {
		setsWhere(w);
		return Bump();
	}

	@Override
	public String bumpIntoStatue(Coord w, Statue statue) {
		setsWhere(w);
		return Bump();
	}

	@Override
	public List<IColoredString<IColor>> bumpIntoTextNote(TextNoteType tnp, UnreadableExplanation uexpl) {
		if (uexpl == null)
			/* Readable */
			return null;
		else {
			switch (uexpl) {
			case BURNT:
			case COVERED_WITH_BLOOD:
			case WET:
				final ColoredStringList<IColor> result = ColoredStringList.<IColor>create();
				result.addText(bundle.get("text_note_unredable_" + uexpl.name()));
				return result;
			}
			throw Exceptions.newUnmatchedISE(uexpl);
		}
	}

	@Override
	public String bumpIntoWall(Coord w) {
		setsWhere(w);
		return Bump();
	}

	@Override
	public String cancel() {
		return bundle.get("Cancel");
	}

	@Override
	public String cancelCast(SpellKind sk) {
		return bundle.get("cancel_spell_casting");
	}

	@Override
	public String cancelExploreMode() {
		return bundle.get("cancel_explore_mode");
	}

	@Override
	public String cancelThrow() {
		return bundle.get("cancel_explore_mode");
	}

	@Override
	public String cannotActivateAltar(AltarKind ak) {
		return bundle.get("cannot_activate_" + ak.name() + "_altar");
	}

	@Override
	public String cannotDrop(Coord w, Item i, boolean rightHere) {
		setsWhere(w);
		return bundle.get("cannot_drop");
	}

	@Override
	public String cannotGoGeneric() {
		return bundle.get("cannot_go_generic");
	}

	@Override
	public String cannotPickup(Item i, int q) {
		return bundle.get("cannot_pickup");
	}

	@Override
	public void clearWhere() {
		where = null;
	}

	@Override
	public String comesFromTheStair(IAnimate ae, boolean down) {
		setsWhere(ae);
		return bundle.get("Comes");
	}

	@Override
	public String continue_() {
		return bundle.get("Continue");
	}

	@Override
	public String cracksAppearOnTheStatue(Coord w, Statue statue, boolean initial) {
		setsWhere(w);
		return bundle.get("Cracks");
	}

	@Override
	public String crashesAgainstThe(IAnimate dealer, IAnimate blownAway, IAnimate crashedInto, boolean dies,
			boolean crashedIntoDies, ItemWithRunics trigger) {
		return Crashes();
	}

	@Override
	public String crashesAgainstTheWhat(IAnimate dealer, IAnimate blownAway, ForceBlocker blocker, boolean dies,
			ItemWithRunics trigger) {
		return Crashes();
	}

	@Override
	public String credits() {
		return bundle.get("Credits");
	}

	@Override
	public String crunchFoliage() {
		return bundle.get("crunch_foliage");
	}

	@Override
	public String cursed() {
		return bundle.get("cursed");
	}

	@Override
	public String dashCoolDownAfterSpecialDaggerAttack() {
		return bundle.get("dash_again");
	}

	@Override
	public String dealtDamageWithTo(IAnimate attacker, Weapon w, IAnimate attacked, boolean kill) {
		return Hits();
	}

	@Override
	public String defense() {
		return bundle.get("defense");
	}

	@Override
	public <I extends ILevelIdentifier> String depth(HTitle<I> title, I depth, int score, boolean crash, boolean dies) {
		return null;
	}

	@Override
	public String description() {
		return bundle.get("Descriptions");
	}

	@Override
	public String disappearsIntoTheVoid(IAnimate ae) {
		return bundle.get("Disappears");
	}

	@Override
	public String diveIntoTheDepthsQuestion() {
		return bundle.get("dive_into_the_depths_question");
	}

	@Override
	public String emptyInventory() {
		return bundle.get("empty_inventory");
	}

	@Override
	public String escapedTheDungeon() {
		return bundle.get("escaped_the_dungeon");
	}

	@Override
	public String feelHealthierAsFooDefenseBlocksABlow(IAnimate sucker, Item item, IAnimate sucked) {
		setsWhere(sucker);
		return sucksLife();
	}

	@Override
	public String feelHealthierAsFooWeaponSucksUpTheBlahLife(IAnimate sucker, Weapon w, IAnimate sucked) {
		setsWhere(sucker);
		return sucksLife();
	}

	@Override
	public String fingerOfDeath(IAnimate caster, IAnimate dier) {
		return bundle.get("finger_of_death");
	}

	@Override
	public String firstKill() {
		return bundle.get("first_kill");
	}

	@Override
	public String fledTheDungeon() {
		return bundle.get("fled_the_dungeon");
	}

	@Override
	public String fooIsUnaffectedByBlah(IAnimate ae, RunicKind rk, Item item, IAnimate dealer) {
		return bundle.get("Unaffected");
	}

	@Override
	public String forgettingAllHisWoundsTheFooEntersARagingFury(IAnimate animate, boolean drinkOrSpill) {
		return bundle.get("Infuriated");
	}

	@Override
	public IClassesDescriptions getClassesDescriptions() {
		// TODO
		return null;
	}

	@Override
	public IDescriptions getDescriptions() {
		// TODO
		return null;
	}

	@Override
	public IHelp getHelp() {
		// TODO
		return null;
	}

	@Override
	public IColoredString<IColor> getLooseText(int howItWent, int score) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		switch (howItWent) {
		case -2:
			break;
		case -1:
			result.append(bundle.get("you_need_some_training"));
			break;
		case 0:
			result.append(bundle.get("monsters_will_remember_your_name"));
			break;
		case 1:
			result.append(bundle.get("monsters_will_fear_you"));
			break;
		default:
			Global.errLog(Tags.GAME,
					"Unexpected value in " + getClass().getSimpleName() + "::getLooseText: " + howItWent);
			break;
		}
		if (!result.isEmpty())
			result.append(" ");
		result.append(bundle.format("your_final_score_is",
				IColoredString.Impl.create(String.valueOf(score), IDescriptions.Skeleton.POSITIVE)));
		return result;
	}

	@Override
	public String getMenuName(ToggableMenu tm, boolean firstWord) {
		switch (tm) {
		case CAST:
			return bundle.get(firstWord ? "Cast" : "cast");
		case DROP:
			return bundle.get(firstWord ? "Drop" : "drop");
		case INVENTORY:
			return bundle.get(firstWord ? "Inventory" : "inventory");
		case QUAFF:
			return bundle.get(firstWord ? "Quaff" : "quaff");
		case THROW:
			return bundle.get(firstWord ? "Throw" : "throw");
		}
		throw Exceptions.newUnmatchedISE(tm);
	}

	@Override
	public IMonstersPitch getMonstersPitch() {
		// TODO
		return null;
	}

	@Override
	public ISuggestions getSuggestions() {
		// TODO
		return null;
	}

	@Override
	public Coord getWhere() {
		return where;
	}

	@Override
	public IColoredString<IColor> getWinText(int score) {
		final IColoredString<IColor> result = IColoredString.Impl.<IColor>create();
		result.append(bundle.get("return_to_your_village"), null);
		result.append(bundle.format("your_final_score_is",
				IColoredString.Impl.create(String.valueOf(score), IDescriptions.Skeleton.POSITIVE)));
		return result;
	}

	@Override
	public String hand(Hands hands) {
		switch (hands) {
		case BOTH:
			return bundle.get("in_both_hands");
		case LEFT:
			return bundle.get("left_hand");
		case RIGHT:
			return bundle.get("right_hand");
		}
		throw Exceptions.newUnmatchedISE(hands);
	}

	@Override
	public String health() {
		return bundle.get("health");
	}

	@Override
	public String help() {
		return bundle.get("Help");
	}

	@Override
	public String heresYourKillList(boolean plural) {
		return bundle.get("your_kill_list");
	}

	@Override
	public String highScores() {
		return bundle.get("high_scores");
	}

	@Override
	public String highScoresCannotBeLoaded() {
		return bundle.get("high_scores_cannot_be_loaded");
	}

	@Override
	public String hitByDragonBreath(IAnimate hit, IAnimate caster, DragonColor color) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String inventory() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String inventoryIsFull() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String isHitByALightning(IAnimate hit, boolean dies) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String isThatOkayWithYou() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String killedBy(IAttacker killer, ILevelIdentifier level) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String kills(IAnimate dealer, MKind killed) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String landsABlowOnAndDisappearsIntoTheVoid(IAnimate hit, boolean armorOrShield, IAnimate dealer) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String language() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String language(Language l) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String lockedAchievement() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String melt() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String menuHelp(boolean cancel, boolean mouse, boolean mouseLeft, boolean mouseRight) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String movingPastThisBenchIsSlow() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String neutral() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String newGame() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String no() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String noEligibleItemToMeltAtForge() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T> IColoredString<T> noEligibleRunicToTransmuteAtForge(HColorCenter<T> hcc, Forge forge) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String ok() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String options() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String parry(IAnimate parrier, IAnimate attacker, Weapon w) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String pickUpOnRackOrBookshelf(boolean you, String name, Item item, boolean rackOrBookshelf) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String plural(MKind monsterKind) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String poisonedToDeath() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentArmorActionKind(ArmorActionKind k) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentBombActionKind(BombActionKind bak) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentEffectKind(EffectKind k, boolean pastPerfect) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentKeyItemActionKind(KeyActionKind a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <I extends ILevelIdentifier> String presentLevelIdentifier(I levelID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentMonsterKind(MKind mkind) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentPotionActionKind(PotionActionKind pak) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentRingActionKind(RingActionKind k) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentRunicActionKind(RunicActionKind rak) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentRunicKind(RunicKind rkind) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentRunicKindForItem(RunicKind rkind, ItemWithRunicKind iwr) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentSpellActionKind(SpellActionKind rak) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentSpellKind(SpellKind sk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String presentWeaponOrShieldActionKind(WeaponOrShieldActionKind wak, boolean weaponOrShield) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String protectionProtects(IAnimate wounded, int absorbed, boolean vanishes) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IColoredString<IColor> putRunicOfOn(RunicKind runic) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String quit() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String quitWithoutSaving() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String regenerates() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String resume() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String saveAndQuit() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String sleeping() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String slitThroatOf(IAnimate attacker, IAnimate attacked) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String slowlyOpenTheChestAndFind(Item item) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String someArmorKind(int level, ArmorKind akind) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String someBombKind(BombKind bk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String someMiscItem(MiscItem mi) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String someoneSteppedOnGrass(boolean high, int level) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String someRingKind(int level, RingKind k) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String someRunic(int howMany, RunicKind kind) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String someShieldKind(int level, ShieldKind sKind) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IColoredString<IColor> someSpellKind(SpellKind sk, int level, boolean colorSpell) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String someWeaponKind(int level, WeaponKind wkind) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theBarrelBlowsUp() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theBombOrBarrelGoesBOOM(BombOrBarrel b) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theBookshelfIsEmpty() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theChestIsEmpty() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theChestIsOpenedAlready() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theDoorTeleportsInABlueHaze(boolean disappearance) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theDynamiteBlowsUp(boolean bombOrBarrel, DestroyKind what) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theDynamitesBlowKills(IAnimate killed) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theEggHatchesAndAFooAppears(IAnimate appears) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFloorIsCoveredWithLuxuousCarpets() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooAuraFades(IAnimate animate) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooBecomesOfManyColors(IAnimate ae, boolean hadAlready, boolean drinkOrSpill) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooDiesOfPoisoning(IAnimate ae) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooDrinksThePoisonImmunityPotion(IAnimate drinker, boolean drinkOrSpill, boolean poisonWearsOut) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooDrinksTheStoneHeartPotion(IAnimate ae, boolean drinkOrSpill) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooExplodesUponDying(IAnimate foo) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooGrimacesAsHeCastsQuietus(IAnimate attacker) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooGrimacesAsHeHitsTheDefenseOfBlah(IAnimate attacker, boolean shieldOrArmor, IAnimate attacked) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooHitsTheAmorPieceOfAndGetsParalysed(IAnimate ae, IAnimate defender, boolean armorOrShield) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooIsAffectedOrNotByTheBeamFiredBy(IAnimate hit, BeamSpellKind bsk, IAnimate caster,
			boolean affected) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooIsAtFullHealthAlready(IAnimate foo) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooIsCoveredWithPoisonLiquid(IAnimate foo) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooIsKilledByTheNegationPotion(IAnimate animate, boolean drinkOrSpill) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooIsParalysed(IAnimate ae) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooIsSlowedDownAsAPurpleHaze(IAnimate affected) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooIsUnaffectedByTheProjectile(IAnimate hit, ProjectileSpellKind psk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooLooksHealthier(IAnimate animate, Boolean lifeOrHealth, boolean hasEffect) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooLooksSick(IAnimate ae) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooMissesItsSpecialAttack(IAnimate attacker, Weapon w) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooOpensTheLockedDoorWithAKey(IAnimate element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooSeemsToHaveForgottenSomething(IAnimate animate) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(IAnimate hit, ProjectileSpellKind psk,
			boolean dies) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooSpellsAreDrained(IAnimate animate) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooTeleportsInABlueHaze(IAnimate animate, boolean disappearance, boolean disappearanceWasVisible) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooUsesChessKnightMove(IAnimate mover) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theFooUsesJump(IAnimate jumper, IAnimate jumpedAbove) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theGhostWandersSilently() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theNinjaUnravelsHisHidingCloak(IAnimate ninja) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String thePotionHasNoEffect(Potion pk, IAnimate target) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String thePotionLiquidSplahesTheWhat(Potion potion, Wetable wet, boolean splashOrDrip) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String thePotionsFlaskUselessBreaksOn(Potion pk, EnumSet<MapCellKind> spiltOn) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String thePotionSpillsOnTheFoo(IAnimate animate, Potion pk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theSpellHasNoEffect(IAnimate caster, SpellKind k) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theThingTeleportsInABlueHaze(boolean disappearance, Movable movable) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theWallCrumblesToDustAndAFooAppears(IAnimate appears) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theWallTeleportsInABlueHaze(boolean disappearance, WallKind k) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theWhatBurns(Burnable b) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String theWhatFallsIntoTheChasm(Movable addable, boolean swoop) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IColoredString<IColor> toSaveKeyStrokesYouMayUse(IColor shortcutColor, ShortcutSuggestionKind action,
			String[] shortcuts) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String toughnessProtectsYou(int reduction, int howManyRings, boolean totem) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String transmute() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T> IColoredString<T> transmuteInto(HColorCenter<T> hcc, RunicKind rk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String twoHanded() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String unequip() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String waitingForAchievements(int remainingTime) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String waitingForHighScores(int remainingTime) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String wakesUp(IAnimate ae) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String wavesHisHands(IAnimate caster) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String wavesHisHandsAndAFooAppear(IAnimate caster, MKind appear) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String wavesHisHandsAndAFooBloodLustGetsDecupled(IAnimate caster, IAnimate target) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String wavesHisHandsAndAProtectiveHazeCoalesesAround(IAnimate caster, IAnimate target) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String wavesHisHandsAndCastsMagicDrainOn(IAnimate caster, IAnimate target, int drained) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String wavesHisHandsButProtectionFails(IAnimate caster, IAnimate target) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String welcome(LevelKind level) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String welcomeBackToDepth(int depth) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String worn() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String xBombsOf(int count, BombKind k) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String xpotionsOf(int count, Potion k) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String yes() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T> IColoredString<T> youAchieved(HColorCenter<T> hcc, Achievement a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youBatterYourOnTheForgeAndExtract(ItemWithRunics iwr, int nbRunics) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youBecomeColorblind() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youBecomePermanentlyTelepathic() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youBumpIntoTheBarrel(BarrelKind bk, boolean keyboard) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IColoredString<IColor> youCannotCastThisSpellYet(SpellKind sk, int cooldown) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotDashBecauseYourEquipmentIsTooHeavy() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotDiveIntoTheDepthsItWouldKillYou() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotEquip(Item i) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotPullOrPushTheBarrels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotRaiseAnAdditional(MKind mkind, int max) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotSlitTheFooThroat(IAnimate animate, ImpossibleSlithing is) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotUnequip(Item i) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotUnequipNorDrop(Item i, boolean cursed) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotUseASpecialAttackYet(int cooldown) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youCannotWield(Weapon item) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youDie() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youDieByFallingIntoTheAbyss() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youDontHaveAnyHighScoreYet() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youDrop(Item i, boolean inChasm) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youEnterWhatSeemsToBeAnOldTreasureVault(char[] tellDescribeShortcut) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youEquip(Item item, Hands hands) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youFeelNearbyCreaturesAndMagic() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youFeelThatSomethingIsMovingUnderground() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youFeelThatTheMagnificientColorAuraAroundYouDrainSomeOfYourLife() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youFeelThatYourWeaponAbsorbsYourVitalEnergy(WeaponKind wk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youHearAGrindingSoundAndSeeTheWallsBehindYou(boolean wallVisible, boolean closingUp) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youHearTheAssassinShoutAMenace(boolean visible) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youNeedToUnequip(boolean exactlyOne, ItemWithRunics toEquip) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youPickup(Item item) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youPullOrPushTheBarrels(boolean pullOrPush, int nbBarrels) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youPut(Armor item) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youPutOnYourFinger(Ring r, boolean rightHand) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youreInWaterUntilTheKnees() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String yourFooGlowsAsYouHitTheBlah(IAnimate dealer, Weapon w, RunicKind weakness, IAnimate hit) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String yourFooMergesWithYourBody(ItemWithRunics iwr) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String yourHealthIncreasesFooPourcent(int pourcent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String yourItemRusts(Item item) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IColoredString<IColor> yourSpellIsReady(SpellKind sk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String yourTeammateLikesThisCaress() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youRushOnTheFooAndDealADevastatingBlow(IAnimate attacked) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youSearchYourPackForAMatchingKeyButCannotFindOne(int numberOfKeysYouHave) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youSeeFumesComingOutTheFloor(PoisonousAreaKind pak) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youStartSwimming(boolean worriedAboutMetallicItems) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youStepOnGrass(boolean high) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youStepOnRubble() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youStrapOnYourArm(Shield s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IColoredString<IColor> youTransmute(RunicKind in, RunicKind out) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youUnequip(Item i) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youWait() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String youWield(Weapon item, Hands hands) {
		// TODO Auto-generated method stub
		return null;
	}

	protected void setsWhere(Coord w) {
		this.where = w;
	}

	protected void setsWhere(IAnimate animate) {
		if (animate != null & animate.hasCoord())
			setsWhere(animate.toCoord());
	}

	private String appears() {
		return bundle.get("appears");
	}

	private String Bump() {
		return bundle.get("Bump");
	}

	private String Crashes() {
		return bundle.get("Crashes");
	}

	private String falls() {
		return bundle.get("Falls");
	}

	private String Hits() {
		return bundle.get("Hits");
	}

	private String Pushed() {
		return bundle.get("Pushed");
	}

	private String sucksLife() {
		return bundle.get("sucks_life");
	}

}
