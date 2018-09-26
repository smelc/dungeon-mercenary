package com.hgames.gdx.closed.messages.brief;

import java.util.EnumSet;
import java.util.List;

import com.badlogic.gdx.utils.I18NBundle;
import com.hgames.core.Colors;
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
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.Key.KeyActionKind;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.misc.MiscItemKind;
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
import com.hgames.core.item.spell.SpellColorClient;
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
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BriefMessages implements IMessages {

	protected final I18NBundle bundle;
	protected /* @Nullable */ IColor color;
	protected final ISuggestions suggestions;

	protected /* @Nullable */ Coord where;

	/**
	 * The style of the last message. By default it is set to
	 * {@link MessageStyle#BRIEF}. But if a location isn't set
	 * ({@link #getWhere()}), {@link MessageStyle#LONG} will be used (see
	 * {@link #getMessageStyle()}).
	 */
	private MessageStyle messageStyle = DEFAULT_MESSAGE_STYLE;

	private static final MessageStyle DEFAULT_MESSAGE_STYLE = MessageStyle.BRIEF;

	/**
	 * @param bundle
	 *            The {@code message.properties} bundle
	 */
	public BriefMessages(I18NBundle bundle) {
		this.bundle = bundle;
		this.suggestions = new BriefSuggestions(bundle);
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
		setWhere(animate);
		return Appears();
	}

	@Override
	public String aFooArisesFromTheGround(IAnimate arising) {
		setWhere(arising);
		return bundle.get("Arises");
	}

	@Override
	public String aFooEmergesFromTheBombsSmoke(IAnimate animate) {
		setWhere(animate);
		return Appears();
	}

	@Override
	public String aFooFallsFromTheRoof(IAnimate animate, boolean dies, boolean swoop) {
		setWhere(animate);
		return Falls();
	}

	@Override
	public String aForge(ForgeKind fk) {
		return null;
	}

	@Override
	public String afraidOfYourSwingTheFooMustBackAway(IAnimate pushed) {
		setWhere(pushed);
		return bundle.get("Backs_aways");
	}

	@Override
	public String aHazeCoalescesAround(Coord w, Item item, RunicKind runic) {
		setWhere(w);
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
		return bundle.get("are_you_sure_you_want_to_do_that");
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
	public String attack(boolean capitalizeFirst) {
		return bundle.get(capitalizeFirst ? "Attack" : "attack");
	}

	@Override
	public String AttackRanged() {
		return bundle.get("Attack_ranged");
	}

	@Override
	public String back(boolean capitalizeFirst) {
		return bundle.get(capitalizeFirst ? "Back" : "back");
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
		setWhere(w);
		return Bump();
	}

	@Override
	public String bumpIntoArch(Coord w) {
		setWhere(w);
		return Bump();
	}

	@Override
	public String bumpIntoStatue(Coord w, Statue statue) {
		setWhere(w);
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
		setWhere(w);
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
		setWhere(w);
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
	public String classy() {
		return bundle.get("classy");
	}

	@Override
	public void clearData() {
		color = null;
		where = null;
		messageStyle = DEFAULT_MESSAGE_STYLE;
	}

	@Override
	public String comesFromTheStair(IAnimate ae, boolean down) {
		setWhere(ae);
		return bundle.get("Comes");
	}

	@Override
	public String Continue_() {
		return bundle.get("Continue");
	}

	@Override
	public String cracksAppearOnTheStatue(Coord w, Statue statue, boolean initial) {
		setWhere(w);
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
	public String damage(boolean capitalize) {
		return bundle.get(capitalize ? "Damage" : "damage");
	}

	@Override
	public String dashCoolDownAfterSpecialDaggerAttack() {
		return bundle.get("dash_again");
	}

	@Override
	public String dealtDamageWithTo(IAnimate attacker, Weapon w, IAnimate attacked, boolean kill) {
		setWhere(attacked);
		return kill ? Dies() : Hit();
	}

	@Override
	public String defense() {
		return bundle.get("defense");
	}

	@Override
	public <I extends ILevelIdentifier> /* @Nullable */ String depth(HTitle<I> title, I depth, int score, boolean crash,
			boolean dies) {
		switch (title.getKind()) {
		case DM:
			return null;
		case RVE:
			final RVELevelIdentifier levelID = (RVELevelIdentifier) depth;
			final String result = bundle.get("welcome_to_rve_level_" + levelID.name());
			return result.startsWith("???") ? /* missing */ null : result;
		}
		throw Exceptions.newUnmatchedISE(title.getKind());
	}

	@Override
	public String description() {
		return bundle.get("Descriptions");
	}

	@Override
	public String Direction(boolean leftOrRight) {
		return bundle.get(leftOrRight ? "Left" : "Right");
	}

	@Override
	public String disappearsIntoTheVoid(IAnimate ae) {
		return Quietus();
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
	public String enterTheDungeonQuestion() {
		return bundle.get("enter_the_dungeon_question");
	}

	@Override
	public String escapedTheDungeon() {
		return bundle.get("escaped_the_dungeon");
	}

	@Override
	public String evasion(boolean capitalize) {
		return bundle.get(capitalize ? "Evasion" : "evasion");
	}

	@Override
	public String EvasionRanged() {
		return bundle.get("Evasion_ranged");
	}

	@Override
	public String feelHealthierAsFooDefenseBlocksABlow(IAnimate sucker, Item item, IAnimate sucked) {
		setWhere(sucker);
		return sucksLife();
	}

	@Override
	public String feelHealthierAsFooWeaponSucksUpTheBlahLife(IAnimate sucker, Weapon w, IAnimate sucked) {
		setWhere(sucker);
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
	public String Font() {
		return bundle.get("Font");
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
	public String Fullscreen() {
		return bundle.get("Fullscreen");
	}

	@Override
	public IClassesDescriptions getClassesDescriptions() {
		return null;
	}

	@Override
	public IColor getColor() {
		return color;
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
	public String getLoseText(int howItWent) {
		switch (howItWent) {
		case -1:
			return bundle.get("you_need_some_training");
		case 0:
			return bundle.get("monsters_will_remember_your_name");
		case 1:
			return bundle.get("monsters_will_fear_you");
		default:
			Global.errLog(Tags.GAME,
					"Unexpected value in " + getClass().getSimpleName() + "::getLoseText: " + howItWent);
			return null;
		}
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
	public MessageStyle getMessageStyle() {
		return where == null ? MessageStyle.LONG : messageStyle;
	}

	@Override
	public IMonstersPitch getMonstersPitch() {
		// TODO
		return null;
	}

	@Override
	public ISuggestions getSuggestions() {
		return suggestions;
	}

	@Override
	public Coord getWhere() {
		return where;
	}

	@Override
	public String getWinText() {
		return bundle.get("win_text");
	}

	@Override
	public String hand(Hands hands) {
		switch (hands) {
		case BOTH:
			return bundle.get("hand_both");
		case LEFT:
			return bundle.get("hand_left");
		case RIGHT:
			return bundle.get("hand_right");
		}
		throw Exceptions.newUnmatchedISE(hands);
	}

	@Override
	public String health() {
		return bundle.get("health");
	}

	@Override
	public String Help() {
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
	public String hitByBeam(IAnimate hit, boolean affected) {
		setWhere(hit);
		return Hit();
	}

	@Override
	public String hitByDragonBreath(IAnimate hit, IAnimate caster, DragonColor dc) {
		setWhere(hit);
		if (dc != null)
			setColor(dc.getColor());
		return bundle.get("dragon_breath_hit");
	}

	@Override
	public String inventory() {
		return bundle.get("Inventory");
	}

	@Override
	public String inventoryIsFull() {
		return bundle.get("your_inventory_is_full");
	}

	@Override
	public boolean isBrief() {
		return true;
	}

	@Override
	public String isHitByALightning(IAnimate hit, boolean dies) {
		setWhere(hit);
		return bundle.get("lightning_hit");
	}

	@Override
	public String isThatOkayWithYou() {
		return bundle.get("is_that_okay_with_you");
	}

	@Override
	public String killedBy(IAttacker killer, ILevelIdentifier level) {
		if (killer == null)
			return bundle.get("killed_by_something_unknown");

		String end = "";
		if (level != null) {
			if (level instanceof IntegerLevelIdentifier) {
				end = bundle.format("numerical_level_in", ((IntegerLevelIdentifier) level).getDepth().toString());
			}
			// (UNSAFE-LID
		}

		if (!end.isEmpty())
			// prefix by a space
			end = " " + end;

		String start = null;

		switch (killer.getAttackerKind()) {
		case ANIMATE_ELEMENT:
			final IAnimate ae = (IAnimate) killer;
			start = bundle.format("killed_by_a_monster", aMonster(ae.getMonsterKind()));
			break;
		case BARREL:
			start = bundle.get("killed_by_barrel_explosion");
			break;
		case BOMB:
			start = bundle.get("killed_by_bomb_explosion");
			break;
		case POISON:
			start = bundle.get("killed_by_poison");
			break;
		case POISONOUS_AREA:
			start = bundle.get("killed_by_poisonous_area");
			break;
		}

		if (start == null)
			throw Utils.newUnmatchedISE(killer.getAttackerKind());

		return start + end;
	}

	@Override
	public String kills(/* @Nullable */ IAnimate dealer, IAnimate killed) {
		setWhere(killed);
		return Dies();
	}

	@Override
	public String landsABlowOnAndDisappearsIntoTheVoid(IAnimate hit, boolean armorOrShield, IAnimate dealer) {
		setWhere(hit);
		return Quietus();
	}

	@Override
	public String language() {
		return bundle.get("Language");
	}

	@Override
	public String language(Language l) {
		switch (l) {
		case ENGLISH:
			return bundle.get("English");
		}
		/* Not using a 'default', to have a warning when enum is extended */
		return "English";
	}

	@Override
	public String lockedAchievement() {
		return bundle.get("you_should_discover_achievement");
	}

	@Override
	public String melee(boolean capitalize) {
		return bundle.get(capitalize ? "Melee" : "melee");
	}

	@Override
	public String melt() {
		return bundle.get("Melt");
	}

	@Override
	public String menuHelp(boolean cancel, boolean mouse, boolean mouseLeft, boolean mouseRight) {
		String result = bundle.get("tip_arrows_hj");
		result += ", " + bundle.get("enter_to_select");
		if (cancel)
			result += ", " + bundle.get("escape_to_cancel");
		if (mouseLeft || mouseRight)
			result += ", " + bundle.get("mouse_controls");
		return result;
	}

	@Override
	public String movingPastThisBenchIsSlow() {
		return bundle.get("moving_past_this_bench_is_slow");
	}

	@Override
	public String neutral() {
		return bundle.get("neutral");
	}

	@Override
	public String newGame() {
		return bundle.get("new_game");
	}

	@Override
	public String no() {
		return bundle.get("No");
	}

	@Override
	public String noEligibleItemToMeltAtForge() {
		return bundle.get("no_eligible_item_in_forge");
	}

	@Override
	public <T> IColoredString<T> noEligibleRunicToTransmuteAtForge(HColorCenter<T> hcc, Forge forge) {
		return null;
	}

	@Override
	public String ok() {
		return bundle.get("OK");
	}

	@Override
	public String ONOrOFF(boolean onOrOff) {
		return bundle.get(onOrOff ? "ON" : "OFF");
	}

	@Override
	public String Options() {
		return bundle.get("Options");
	}

	@Override
	public String parry(IAnimate parrier, IAnimate attacker, Weapon w) {
		setWhere(parrier);
		return bundle.get("Parry");
	}

	@Override
	public String pickUpOnRackOrBookshelf(boolean you, String name, Item item, boolean rackOrBookshelf) {
		return bundle.get("pick_up");
	}

	@Override
	public String pixely() {
		return bundle.get("pixely");
	}

	@Override
	public String plural(MKind monsterKind) {
		return bundle.get("monster_" + monsterKind.name() + "_plural");
	}

	@Override
	public String poisonedToDeath() {
		return bundle.get("poisoned_to_death");
	}

	@Override
	public String presentArmorActionKind(ArmorActionKind k) {
		switch (k) {
		case DROP:
			return bundle.get("Drop");
		case EQUIP:
			return bundle.get("Equip");
		case UNEQUIP:
			return bundle.get("Unequip");
		}
		throw Exceptions.newUnmatchedISE(k);
	}

	@Override
	public String presentArmorKind(ArmorKind akind) {
		switch (akind) {
		case MONSTER_ONLY:
			return "monster's armor (this text should not be visible)";
		case CHAIN_MAIL:
		case LEATHER:
		case PLATE_ARMOR:
		case HAUBERK:
		case STUDDED_LEATHER:
			return bundle.get("armor_" + akind.name());
		}
		throw Exceptions.newUnmatchedISE(akind);

	}

	@Override
	public String presentBombActionKind(BombActionKind bak) {
		switch (bak) {
		case ACTIVATE:
			return bundle.get("Activate");
		case THROW:
			return bundle.get("Throw");
		case DROP:
			return bundle.get("Drop");
		}
		throw Exceptions.newUnmatchedISE(bak);
	}

	@Override
	public String presentBombKind(BombKind k) {
		switch (k) {
		case DYNAMITE:
		case PARALYSIS:
		case POISON:
			return bundle.get("bomb_kind_" + k.name());
		}
		throw Exceptions.newUnmatchedISE(k);
	}

	@Override
	public String presentEffectKind(EffectKind k, boolean pastPerfect) {
		return bundle.get("effect_" + k.name() + (pastPerfect ? "_pastperfect" : ""));
	}

	@Override
	public String presentKeyActionKind(KeyActionKind a) {
		switch (a) {
		case DROP:
			return bundle.get("Drop");
		}
		throw Exceptions.newUnmatchedISE(a);
	}

	@Override
	public <I extends ILevelIdentifier> String presentLevelIdentifier(I levelID) {
		if (levelID instanceof IntegerLevelIdentifier) {
			final IntegerLevelIdentifier intID = (IntegerLevelIdentifier) levelID;
			return bundle.format("numerical_level", intID.getDepth().toString());
		} else {
			Global.errLog(Tags.MESSAGES, "Unhandled " + ILevelIdentifier.class.getSimpleName() + ": " + levelID);
			return levelID.toString();
		}
	}

	@Override
	public String presentMonsterKind(MKind mkind) {
		switch (mkind) {
		case DRAGON_BLACK:
		case SPIDER_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case KNIGHT_BLUE:
		case BOUNTY_HUNTRESS:
		case CERBERUS:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case SPIDER_GREEN:
		case KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case LICH:
		case MASTER_OF_RATS:
		case SPIDER_MOTHER:
		case MOUNTAIN_TROLL:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PINK_ARCHER:
		case SPIDER_PINK:
		case PLAYER:
		case POISON_WORM:
		case RAT:
		case DRAGON_RED:
		case SKELETON:
		case SPIDER_EGG:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case WHITE_GHOST:
		case SPIDER_WHITE:
		case YOUNG_VAMPIRE:
			return bundle.get("monster_" + mkind.name());
		}

		throw Exceptions.newUnmatchedISE(mkind);
	}

	@Override
	public String presentPotionActionKind(PotionActionKind pak) {
		switch (pak) {
		case DRINK:
			return bundle.get("Drink");
		case THROW:
			return bundle.get("Throw");
		case DROP:
			return bundle.get("Drop");
		}
		throw Exceptions.newUnmatchedISE(pak);
	}

	@Override
	public String presentPotionKind(Potion p) {
		switch (p) {
		case FURY:
		case HEALTH:
		case LIFE:
		case MANY_COLORS:
		case NEGATION:
		case POISON_IMMUNITY:
		case STONE_HEART:
		case TELEPATHY:
			return bundle.get("potion_kind_" + p.name());
		}
		throw Exceptions.newUnmatchedISE(p);
	}

	@Override
	public String presentRingActionKind(RingActionKind k) {
		switch (k) {
		case DROP:
			return bundle.get("Drop");
		case EQUIP:
			return bundle.get("Equip");
		case UNEQUIP:
			return bundle.get("Unequip");
		}
		throw Exceptions.newUnmatchedISE(k);
	}

	@Override
	public String presentRingKind(RingKind k) {
		switch (k) {
		case AWARENESS:
		case DEXTERITY:
		case SIGHT:
		case STRENGTH:
		case TOUGHNESS:
			return bundle.get("ring_kind_" + k.name());
		}
		throw Exceptions.newUnmatchedISE(k);
	}

	@Override
	public String presentRunicActionKind(RunicActionKind rak) {
		switch (rak) {
		case APPLY:
			return bundle.get("Apply");
		case DROP:
			return bundle.get("Drop");
		}
		throw Exceptions.newUnmatchedISE(rak);
	}

	@Override
	public String presentRunicKind(RunicKind rkind) {
		switch (rkind) {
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
			return bundle.get("runic_" + rkind.name());
		}
		throw Exceptions.newUnmatchedISE(rkind);
	}

	@Override
	public String presentRunicKindForItem(RunicKind rkind, ItemWithRunicKind iwr) {
		switch (rkind) {
		case DRAGON_SLAYING:
		case FORCE:
		case LIGHTNING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
			return presentRunicKind(rkind);
		case VANILLA:
			switch (iwr) {
			case RING:
				// XXX Is that correct ?
				return bundle.get("boost");
			case SPELL:
				assert false;
				return bundle.get("spell");
			case ARMOR:
			case SHIELD:
				return bundle.get("defense");
			case WEAPON:
				return bundle.get("attack");
			}
			throw Exceptions.newUnmatchedISE(iwr);
		}
		throw Exceptions.newUnmatchedISE(rkind);
	}

	@Override
	public String presentShieldKind(Shield.ShieldKind sk) {
		switch (sk) {
		case LIGHT_WOOD_SHIELD:
		case MIDDLE_WOOD_SHIELD:
		case HEAVY_METAL_SHIELD:
			return bundle.get("shield_" + sk.name());
		}
		throw Exceptions.newUnmatchedISE(sk);
	}

	@Override
	public String presentSimpleItemKind(Item item) {
		switch (item.getItemKind()) {
		case ARMOR:
			return bundle.get("armor");
		case BOMB:
			return bundle.get("bomb");
		case MISC:
			final MiscItem misc = (MiscItem) item;
			switch (misc.getMiscItemKind()) {
			case KEY:
				return bundle.get("key");
			}
			throw Exceptions.newUnmatchedISE(misc.getMiscItemKind());
		case POTION:
			return bundle.get("potion");
		case RING:
			return bundle.get("ring");
		case RUNIC:
			return bundle.get("runic");
		case SHIELD:
			return bundle.get("shield");
		case SPELL:
			return bundle.get("spell");
		case WEAPON:
			return bundle.get("weapon");
		}
		throw Exceptions.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public String presentSpellActionKind(SpellActionKind rak) {
		switch (rak) {
		case CAST:
			return bundle.get("Cast");
		case DROP:
			return bundle.get("Drop");
		}
		throw Exceptions.newUnmatchedISE(rak);
	}

	@Override
	public String presentSpellKind(SpellKind sk) {
		if (sk == null)
			return bundle.get("spell_BLANK");

		switch (sk) {
		case BLOOD_LUST:
		case CRUMBLE_WALL:
		case DRAGON_BREATH:
		case FINGER_OF_DEATH:
		case LAY_EGG:
		case FIREBOLT:
		case HEALTH:
		case DARK_INVOCATION:
		case MAGIC_DRAIN:
		case PROTECTION:
		case SLOWNESS:
		case TELEPORTATION:
		case RAISE_SKELETON:
			return bundle.get("spell_" + sk.name());
		case DRAGON_SLAYING:
		case FORCE:
		case LIGHTNING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
			return presentRunicKind(RunicKind.ofSpellKind(sk));
		}
		throw Exceptions.newUnmatchedISE(sk);
	}

	@Override
	public String presentWeaponKind(WeaponKind wkind) {
		switch (wkind) {
		case BATTLE_AXE:
		case BOW:
		case CANON:
		case CROSSBOW:
		case DAGGER:
		case FALCHION:
		case GREAT_AXE:
		case HAMMER:
		case LONG_BOW:
		case MONSTER_ONLY:
		case MUSKET:
		case SWORD:
		case WARHAMMER:
			return bundle.get("weapon_kind_" + wkind.name());
		}
		throw Exceptions.newUnmatchedISE(wkind);
	}

	@Override
	public String presentWeaponOrShieldActionKind(WeaponOrShieldActionKind wak, boolean weaponOrShield) {
		switch (wak) {
		case DROP:
			return bundle.get("Drop");
		case UNEQUIP:
			return bundle.get("Unequip");
		case WIELD:
			return bundle.get(weaponOrShield ? "Wield" : "Equip");
		}
		throw Utils.newUnmatchedISE(wak);
	}

	@Override
	public String protection(boolean capitalize) {
		return bundle.get(capitalize ? "Protection" : "protection");
	}

	@Override
	public String protectionProtects(IAnimate wounded, int absorbed, boolean vanishes) {
		setWhere(wounded);
		return bundle.get("Protection");
	}

	@Override
	public IColoredString<IColor> putRunicOfOn(RunicKind runic) {
		return null;
	}

	@Override
	public String quit() {
		return bundle.get("Quit");
	}

	@Override
	public String quitWithoutSaving() {
		return bundle.get("quit_without_saving");
	}

	@Override
	public String rangedAttacks() {
		return bundle.get("ranged_attacks");
	}

	@Override
	public String regenerates() {
		return bundle.get("regenerates");
	}

	@Override
	public String Resume() {
		return bundle.get("Resume");
	}

	@Override
	public String rightClickToCancel() {
		return bundle.get("right_click_to_cancel");
	}

	@Override
	public String saveAndQuit() {
		return bundle.get("save_and_quit");
	}

	@Override
	public String scrollMe() {
		return bundle.get("scroll_me");
	}

	@Override
	public String sleeping() {
		return bundle.get("sleeping");
	}

	@Override
	public String slitThroatOf(IAnimate attacker, IAnimate attacked) {
		return bundle.get("Decapitated");
	}

	@Override
	public String slowlyOpenTheChestAndFind(Item item) {
		// TODO We should show something
		return null;
	}

	@Override
	public IColoredString<IColor> someArmorKind(int level, RunicKind runic, ArmorKind akind) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		addLevel(result, level, true);
		if (0 < level)
			result.append(' ');
		result.append(presentArmorKind(akind));
		return result;
	}

	@Override
	public String someMiscItem(MiscItem mi) {
		final MiscItemKind k = mi.getMiscItemKind();
		switch (k) {
		case KEY:
			final Key<? extends ILevelIdentifier> key = (Key<?>) mi;
			return bundle.format("key_from", presentLevelIdentifier(key.getLevel()));
		}
		throw Exceptions.newUnmatchedISE(k);
	}

	@Override
	public String someoneSteppedOnGrass(boolean high, int level) {
		return null;
	}

	@Override
	public IColoredString<IColor> someRingKind(int level, RingKind k) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		addLevel(result, level, true);
		if (0 < level)
			result.append(' ');
		result.append(presentRingKind(k));
		return result;
	}

	@Override
	public String someRunic(int howMany, RunicKind kind) {
		final String base = presentRunicKind(kind);
		return howMany == 1 ? bundle.format("runic_of", base)
				: bundle.format("runic_x_of", String.valueOf(howMany), base);
	}

	@Override
	public IColoredString<IColor> someShieldKind(int level, RunicKind runic, ShieldKind sKind) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		addLevel(result, level, true);
		if (0 < level)
			result.append(' ');
		result.append(presentShieldKind(sKind));
		return result;
	}

	@Override
	public IColoredString<IColor> someSpell(SpellKind sk, int level, boolean colorSpell) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		addLevel(result, level, true);
		if (0 < level)
			result.append(' ');
		result.append(bundle.format("spell_vanilla", presentSpellKind(sk)));
		return result;
	}

	@Override
	public String somethingUselessHappens(IAnimate affected) {
		setWhere(affected);
		return Useless();
	}

	@Override
	public IColoredString<IColor> someWeaponKind(int level, RunicKind runic, WeaponKind wkind) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		addLevel(result, level, true);
		if (0 < level)
			result.append(' ');
		result.append(presentWeaponKind(wkind));
		return result;
	}

	@Override
	public String spillsOn(Coord w) {
		setWhere(w);
		return Spills();
	}

	@Override
	public String StatusPanelPosition() {
		return bundle.get("health_bars_position");
	}

	@Override
	public String theBarrelBlowsUp(Coord w) {
		setWhere(w);
		return Boom();
	}

	@Override
	public String theBombOrBarrelGoesBOOM(BombOrBarrel b) {
		setWhere(b.toCoord());
		return Boom();
	}

	@Override
	public String theBookshelfIsEmpty() {
		return bundle.get("the_bookshelf_is_empty");
	}

	@Override
	public String theChestIsEmpty() {
		return bundle.get("the_chest_is_empty");
	}

	@Override
	public String theChestIsOpenedAlready() {
		return null;
	}

	@Override
	public String theDoorTeleportsInABlueHaze(Coord w, boolean disappearance) {
		return somethingIsTeleported(w, disappearance);
	}

	@Override
	public String theDynamiteBlowsUp(Coord w, /* not used */ boolean bombOrBarrel, /* @Nullable */ DestroyKind what) {
		setWhere(w);
		return Boom();
	}

	@Override
	public String theDynamitesBlowKills(IAnimate killed) {
		return theDynamiteBlowsUp(killed.toCoord(), /* whatever */ true, null);
	}

	@Override
	public String theEggHatchesAndAFooAppears(IAnimate appears) {
		setWhere(appears);
		return Appears();
	}

	@Override
	public String theFloorIsCoveredWithLuxuousCarpets() {
		return null;
	}

	@Override
	public String theFooAuraFades(IAnimate animate) {
		return null;
	}

	@Override
	public String theFooBecomesOfManyColors(IAnimate ae, boolean hadAlready, boolean drinkOrSpill) {
		setColor(Potion.MANY_COLORS.getIColor());
		return bundle.get("many_colors_of");
	}

	@Override
	public /* @Nullable */ String theFooCastsSomething(/* @Nullable */ IAnimate caster) {
		if (caster == null)
			return null;
		else {
			setWhere(caster);
			return bundle.get("casts_spell");
		}
	}

	@Override
	public String theFooDiesOfPoisoning(IAnimate ae) {
		setWhere(ae);
		setColor(SpellKind.POISON.getIColor(SpellColorClient.TEXT));
		return bundle.get("dies_of_poisoning");
	}

	@Override
	public String theFooDrinksThePoisonImmunityPotion(IAnimate drinker, boolean drinkOrSpill, boolean poisonWearsOut) {
		setWhere(drinker);
		return bundle.get("poison_immune");
	}

	@Override
	public String theFooDrinksTheStoneHeartPotion(IAnimate ae, boolean drinkOrSpill) {
		setWhere(ae);
		return presentPotionKind(Potion.STONE_HEART);
	}

	@Override
	public String theFooExplodesUponDying(IAnimate foo) {
		setWhere(foo);
		return Dies();
	}

	@Override
	public String theFooGrimacesAsHeCastsQuietus(IAnimate attacker) {
		setWhere(attacker);
		return Grimaces();
	}

	@Override
	public String theFooGrimacesAsHeHitsTheDefenseOfBlah(IAnimate attacker, boolean shieldOrArmor, IAnimate attacked) {
		setWhere(attacker);
		return Grimaces();
	}

	@Override
	public String theFooHitsTheAmorPieceOfAndGetsParalysed(IAnimate ae, IAnimate defender, boolean armorOrShield) {
		setWhere(ae);
		return Paralysed();
	}

	@Override
	public String theFooIsAffectedOrNotByTheBeamFiredBy(IAnimate hit, BeamSpellKind bsk, IAnimate caster,
			boolean affected) {
		assert false;
		return null;
	}

	@Override
	public String theFooIsAtFullHealthAlready(IAnimate foo) {
		setWhere(foo);
		return Useless();
	}

	@Override
	public String theFooIsBloodLusted(IAnimate boosted) {
		setWhere(boosted);
		return bundle.get("bloodlust");
	}

	@Override
	public String theFooIsCoveredWithPoisonLiquid(IAnimate foo) {
		setWhere(foo);
		return Poisoned();
	}

	@Override
	public String theFooIsKilledByTheNegationPotion(IAnimate animate, boolean drinkOrSpill) {
		setWhere(animate);
		setColor(Potion.NEGATION.getIColor());
		return bundle.get("Negated");
	}

	@Override
	public String theFooIsParalysed(IAnimate ae) {
		setWhere(ae);
		return Paralysed();
	}

	@Override
	public String theFooIsProtected(IAnimate affected) {
		setWhere(affected);
		return bundle.get("Protected");
	}

	@Override
	public String theFooIsSlowedDownAsAPurpleHaze(IAnimate affected) {
		setColor(SpellKind.SLOWNESS.getIColor(SpellColorClient.TEXT));
		return bundle.get("slowed_down");
	}

	@Override
	public String theFooIsUnaffectedByTheProjectile(IAnimate hit, ProjectileSpellKind psk) {
		setWhere(hit);
		return Useless();
	}

	@Override
	public String theFooLooksHealthier(IAnimate animate, Boolean lifeOrHealth, boolean hasEffect) {
		setWhere(animate);
		final boolean life = lifeOrHealth != null && lifeOrHealth.booleanValue();
		return bundle.get((life ? "life" : "health") + "_increase");
	}

	@Override
	public String theFooLooksSick(IAnimate ae) {
		setWhere(ae);
		return Poisoned();
	}

	@Override
	public String theFooMissesItsSpecialAttack(IAnimate attacker, Weapon w) {
		setWhere(attacker);
		return bundle.get("Misses");
	}

	@Override
	public String theFooOpensTheLockedDoorWithAKey(IAnimate element) {
		setWhere(element);
		return bundle.get("open_door");
	}

	@Override
	public String theFooSeemsToHaveForgottenSomething(IAnimate animate) {
		setWhere(animate);
		return bundle.get("Puzzled");
	}

	@Override
	public String theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(IAnimate hit, ProjectileSpellKind psk,
			boolean dies) {
		setWhere(hit);
		return dies ? Dies() : Hit();
	}

	@Override
	public String theFooSpellsAreDrained(IAnimate animate) {
		setWhere(animate);
		return bundle.get("magic_drained");
	}

	@Override
	public String theFooTeleportsInABlueHaze(IAnimate animate, boolean disappearance, boolean disappearanceWasVisible) {
		return somethingIsTeleported(animate.toCoord(), disappearance);
	}

	@Override
	public String theFooUsesChessKnightMove(IAnimate mover) {
		return null;
	}

	@Override
	public String theFooUsesJump(IAnimate jumper, IAnimate jumpedAbove) {
		return null;
	}

	@Override
	public String theGhostWandersSilently() {
		return null;
	}

	@Override
	public String theNinjaUnravelsHisHidingCloak(IAnimate ninja) {
		return bundle.get("Unhides");
	}

	@Override
	public String thePotionHasNoEffect(Potion pk, IAnimate target) {
		setWhere(target);
		return Useless();
	}

	@Override
	public String thePotionLiquidSplahesTheWhat(Coord w, Potion potion, Wetable wet, boolean splashOrDrip) {
		setWhere(w);
		return splashOrDrip ? Spills() : Drips();
	}

	@Override
	public String thePotionsFlaskUselessBreaksOn(Potion pk, EnumSet<MapCellKind> spiltOn) {
		assert false;
		return null;
	}

	@Override
	public String thePotionSpillsOnTheFoo(IAnimate animate, Potion pk) {
		setWhere(animate);
		return Spills();
	}

	@Override
	public String theSpellHasNoEffect(IAnimate caster, SpellKind k) {
		setWhere(caster);
		return bundle.get("useless_casting");
	}

	@Override
	public String theThingTeleportsInABlueHaze(boolean disappearance, Movable movable) {
		return somethingIsTeleported(movable.toCoord(), disappearance);
	}

	@Override
	public String theWallCrumblesToDustAndAFooAppears(IAnimate appears) {
		setWhere(appears);
		return Appears();
	}

	@Override
	public String theWallTeleportsInABlueHaze(Coord w, boolean disappearance, /* @Nullable */ WallKind k) {
		return somethingIsTeleported(w, disappearance);
	}

	@Override
	public String theWhatBurns(Coord w, Burnable b) {
		setWhere(w);
		return bundle.get("Burns");
	}

	@Override
	public String theWhatFallsIntoTheChasm(Movable addable, boolean swoop) {
		setWhere(addable.toCoord());
		return Falls();
	}

	@Override
	public IColoredString<IColor> toSaveKeyStrokesYouMayUse(IColor shortcutColor, ShortcutSuggestionKind action,
			String[] shortcuts) {
		return null;
	}

	@Override
	public String toughnessProtectsYou(int reduction, int howManyRings, boolean totem) {
		assert 0 < reduction;
		return reduction == 0 ? null : bundle.format("tough_x", String.valueOf(reduction));
	}

	@Override
	public String transmute() {
		return bundle.get("Transmute");
	}

	@Override
	public <T> IColoredString<T> transmuteInto(HColorCenter<T> hcc, RunicKind rk) {
		return IColoredString.Impl.<T>create(bundle.format("transmute_runic_into", presentRunicKind(rk)));
	}

	@Override
	public String twoHanded(boolean upperCase) {
		return bundle.get(upperCase ? "Two_Handed" : "two_handed");
	}

	@Override
	public String unequip() {
		return bundle.get("Unequip");
	}

	@Override
	public String waitingForAchievements(int remainingTime) {
		return bundle.format("loading_achievements", String.valueOf(remainingTime));
	}

	@Override
	public String waitingForHighScores(int remainingTime) {
		return bundle.format("loading_high_scores", String.valueOf(remainingTime));
	}

	@Override
	public String wakesUp(IAnimate ae) {
		setWhere(ae);
		return bundle.get("wakes_up");
	}

	@Override
	public String wavesHisHandsAndAFooAppear(IAnimate caster, MKind appear) {
		return null;
	}

	@Override
	public String wavesHisHandsAndAFooBloodLustGetsDecupled(IAnimate caster, IAnimate target) {
		return null;
	}

	@Override
	public String wavesHisHandsAndAProtectiveHazeCoalesesAround(IAnimate caster, IAnimate target) {
		return null;
	}

	@Override
	public String wavesHisHandsAndCastsMagicDrainOn(IAnimate caster, IAnimate target, int drained) {
		return null;
	}

	@Override
	public String wavesHisHandsButProtectionFails(IAnimate caster, IAnimate target) {
		return null;
	}

	@Override
	public String wavesHisHandsToCastSomething(IAnimate caster) {
		return theFooCastsSomething(caster);
	}

	@Override
	public String welcome(LevelKind level) {
		switch (level) {
		case GENERATED:
		case UNKNOWN_HANDWRITTEN:
		case GOBLIN_BRIDGE:
			return null;
		case MASTER_OFFICE:
			return bundle.get("welcome_master_office");
		case DRAGONS_DEN:
			return bundle.get("welcome_dragons_den");
		}
		throw Utils.newUnmatchedISE(level);
	}

	@Override
	public String welcomeBackToDepth(int depth) {
		return bundle.format("welcome_back_to_depth", String.valueOf(depth));
	}

	@Override
	public String worn() {
		return bundle.get("worn");
	}

	@Override
	public String xBombsOf(int count, BombKind k) {
		return bundle.format("x_bomb_of", String.valueOf(count), presentBombKind(k).toLowerCase(),
				bundle.get(count == 1 ? "bomb" : "bombs"));
	}

	@Override
	public String xpotionsOf(int count, Potion k) {
		return bundle.format("x_potion_of", String.valueOf(count), presentPotionKind(k).toLowerCase(),
				bundle.get(count == 1 ? "potion" : "potions"));
	}

	@Override
	public String yes() { return bundle.get("Yes"); }

	@Override
	public String You() { return bundle.get("You"); }

	@Override
	public <T> IColoredString<T> youAchieved(HColorCenter<T> hcc, Achievement a) {
		return IColoredString.Impl.create(bundle.format("achieved_achievement", achievementBrief(a)));
	}

	@Override
	public String youBatterYourOnTheForgeAndExtract(ItemWithRunics iwr, int nbRunics) {
		return null;
	}

	@Override
	public String youBecomeColorblind() {
		return bundle.get("you_become_colorblind");
	}

	@Override
	public String youBecomePermanentlyTelepathic() {
		setColor(Colors.TELEPATHY);
		return bundle.get("you_become_permanently_telepathic");
	}

	@Override
	public String youBumpIntoTheBarrel(IAnimate doer, BarrelKind bk, boolean keyboard) {
		setWhere(doer);
		return bundle.get("Bump");
	}

	@Override
	public IColoredString<IColor> youCannotCastThisSpellYet(SpellKind sk, int cooldown) {
		final String text;
		if (sk == null)
			text = bundle.get("cannot_cast_blank_spell");
		else {
			// No coloring. We cannot assemble the sentence and color at the same time.
			final String spellDesc = presentSpellKind(sk);
			text = bundle.format("cannot_cast_spell_available_in", spellDesc,
					bundle.get(cooldown == 1 ? "turn" : "turns"));
		}
		return IColoredString.Impl.create(text);
	}

	@Override
	public String youCannotDashBecauseYourEquipmentIsTooHeavy() {
		return bundle.get("cannot_dash_equipment_too_heavyweight");
	}

	@Override
	public String youCannotDiveIntoTheDepthsItWouldKillYou() {
		return bundle.get("cannot_dive_depths_itd_kill_you");
	}

	@Override
	public String youCannotEquip(IAnimate doer, Item i) {
		setWhere(doer);
		return bundle.get("cannot_equip");
	}

	@Override
	public String youCannotPullOrPushTheBarrels(IAnimate doer) {
		setWhere(doer);
		return bundle.get("cannot_pull_push");
	}

	@Override
	public String youCannotRaiseAnAdditional(MKind mkind, int max) {
		return bundle.format("too_many_of", plural(mkind));
	}

	@Override
	public String youCannotSlitTheFooThroat(IAnimate animate, ImpossibleSlithing is) {
		setWhere(animate);
		switch (is) {
		case NO_THROAT:
			return bundle.get("no_throat");
		case TOO_SMALL:
			return bundle.get("too_small");
		case TOO_TALL:
			return bundle.get("too_tall");
		}
		throw Exceptions.newUnmatchedISE(is);
	}

	@Override
	public String youCannotUnequip(IAnimate doer, Item i) {
		setWhere(doer);
		return bundle.get("Cannot Unequip");
	}

	@Override
	public String youCannotUnequipNorDrop(IAnimate doer, Item i, boolean cursed) {
		setWhere(doer);
		return bundle.get("cannot_do");
	}

	@Override
	public String youCannotUseASpecialAttackYet(int cooldown) {
		return bundle.format("you_cannot_perform_special_attack_available_in_foo_turns",
				bundle.get(cooldown == 0 ? "turn" : "turns"));
	}

	@Override
	public String youDie() {
		return bundle.get("you_die");
	}

	@Override
	public String youDieByFallingIntoTheAbyss() {
		return bundle.get("you_die_by_falling_into_the_abyss");
	}

	@Override
	public String youDontHaveAnyHighScoreYet() {
		return bundle.get("you_dont_have_any_highscores_yet");
	}

	@Override
	public String youDrop(Coord w, Item i, boolean inChasm) {
		// What happens is clear, thanks to the flying animation
		// setWhere(w);
		// return bundle.format("drop_of", presentSimpleItemKind(i));
		return null;
	}

	@Override
	public String youEnterWhatSeemsToBeAnOldTreasureVault(char[] tellDescribeShortcut) {
		// XXX put the shortcuts ? See EnglishMessages
		return bundle.get("you_enter_an_old_treasure_vault");
	}

	@Override
	public String youEquip(IAnimate doer, Item item, Hands hands, boolean tellSpecial) {
		setWhere(doer);
		return bundle.format("you_equip", presentSimpleItemKind(item));
	}

	@Override
	public String youFeelNearbyCreaturesAndMagic() {
		return bundle.get("you_can_feel_minds_and_magic");
	}

	@Override
	public String youFeelThatSomethingIsMovingUnderground() {
		return null;
	}

	@Override
	public String youFeelThatTheMagnificientColorAuraAroundYouDrainSomeOfYourLife() {
		return null;
	}

	@Override
	public String youFeelThatYourWeaponAbsorbsYourVitalEnergy(WeaponKind wk) {
		return bundle.get("you_feel_that_weapon_absorbs_energy");
	}

	@Override
	public String youHearAGrindingSoundAndSeeTheWallsBehindYou(Coord w, boolean wallVisible, boolean closingUp) {
		setWhere(w);
		return bundle.get("grinding_sound");
	}

	@Override
	public String youHearTheAssassinShoutAMenace(boolean visible) {
		final StringBuilder result = new StringBuilder();
		result.append(visible ? bundle.format("shout_someone_known", presentMonsterKind(MKind.GOBLIN_ASSASSIN))
				: bundle.get("shout_someone_unknown"));
		result.append(": \"");
		result.append(bundle.get("shout_goblin_assassin_line"));
		result.append("\"");
		return result.toString();
	}

	@Override
	public String youNeedToUnequip(boolean exactlyOne, ItemWithRunics toEquip) {
		return bundle.get("you_need_to_unequip");
	}

	@Override
	public String youPickup(Coord w, Item item) {
		// What happens is clear, thanks to the flying animation
		// setWhere(w);
		// return bundle.format("pickup_of", presentSimpleItemKind(item));
		return null;
	}

	@Override
	public String youPullOrPushTheBarrels(IAnimate doer, boolean pullOrPush, int nbBarrels) {
		setWhere(doer);
		return bundle.get(pullOrPush ? "Pull" : "Push");
	}

	@Override
	public String youPut(Armor item) {
		return bundle.format("you_put_the_armor_on", presentArmorKind(item.getArmorKind()));
	}

	@Override
	public String youPutOnYourFinger(Ring r, boolean rightHand) {
		return bundle.format("you_put_the_ring_on_your_finger", someRingKind(0, r.getRingKind()));
	}

	@Override
	public String youreInWaterUntilTheKnees() {
		return null;
	}

	@Override
	public String yourFinalScoreIs(int score) {
		return bundle.format("your_final_score_is", String.valueOf(score));
	}

	@Override
	public String yourFooGlowsAsYouHitTheBlah(IAnimate dealer, Weapon w, RunicKind weakness, IAnimate hit) {
		setWhere(hit);
		setColor(weakness.getColor());
		return presentRunicKind(weakness);
	}

	@Override
	public String yourFooMergesWithYourBody(ItemWithRunics iwr) {
		setColor(Colors.MESSAGES_REDISH);
		return bundle.get("Curse");
	}

	@Override
	public String yourHealthIncreasesFooPourcent(int pourcent) {
		setColor(com.hgames.lib.color.Colors.RED);
		return bundle.get("health_increase");
	}

	@Override
	public String yourItemRusts(Item item) {
		return null;
	}

	@Override
	public IColoredString<IColor> yourSpellIsReady(SpellKind sk) {
		setColor(sk.getIColor(SpellColorClient.TEXT));
		return IColoredString.Impl.create(bundle.format("spell_ready", presentSpellKind(sk)));
	}

	@Override
	public String yourTeammateLikesThisCaress() {
		return null;
	}

	@Override
	public String youRushOnTheFooAndDealADevastatingBlow(IAnimate attacked) {
		return bundle.get("devastating_blow");
	}

	@Override
	public String youSearchYourPackForAMatchingKeyButCannotFindOne(int numberOfKeysYouHave) {
		return bundle.get("no_key");
	}

	@Override
	public String youSeeFumesComingOutTheFloor(PoisonousAreaKind pak) {
		return null;
	}

	@Override
	public String youStartSwimming(Coord w, boolean worriedAboutMetallicItems) {
		setWhere(w);
		return bundle.get("Swim");
	}

	@Override
	public String youStepOnGrass(boolean high) {
		// return bundle.get("you_step_on_grass_" + (high ? "tall" : "short"));
		return null;
	}

	@Override
	public String youStepOnRubble() {
		// return bundle.get("you_step_on_rubble");
		return null;
	}

	@Override
	public String youStrapOnYourArm(Shield s) {
		return bundle.format("you_strap_on_forearm", presentShieldKind(s.getShieldKind()));
	}

	@Override
	public IColoredString<IColor> youTransmute(RunicKind in, RunicKind out) {
		return null;
	}

	@Override
	public String youUnequip(IAnimate animate, Item i) {
		setWhere(animate);
		return bundle.get("Unequip");
	}

	@Override
	public String youWait(IAnimate animate) {
		setWhere(animate);
		assert animate.isPlayer();
		return bundle.get("Wait");
	}

	@Override
	public String youWield(Weapon item, Hands hands, boolean tellSpecial) {
		setMessageStyle(MessageStyle.LONG);

		final WeaponKind wk = item.getWeaponKind();
		final String wks = presentWeaponKind(wk);
		final StringBuilder result = new StringBuilder();
		switch (hands) {
		case BOTH:
		case LEFT:
		case RIGHT:
			result.append(bundle.format("you_wield_hand_" + hands.name(), wks));
		}
		if (tellSpecial && wk.hasSpecialAttack())
			result.append(". " + bundle.get("special_attack_handy"));
		return result.toString();
	}

	@Override
	public String youWinOrLose(boolean winOrLose) {
		return bundle.get(winOrLose ? "you_win" : "you_lose");
	}

	protected void setColor(IColor c) {
		this.color = c;
	}

	protected void setMessageStyle(MessageStyle style) {
		this.messageStyle = style;
	}

	protected void setWhere(Coord w) {
		this.where = w;
	}

	protected void setWhere(IAnimate animate) {
		if (animate != null & animate.hasCoord())
			setWhere(animate.toCoord());
	}

	private String aMonster(MKind mkind) {
		return bundle.get("monster_" + mkind.name() + "_a");
	}

	private String Appears() {
		return bundle.get("Appears");
	}

	private String Boom() {
		return bundle.get("Boom");
	}

	private String Bump() {
		return bundle.get("Bump");
	}

	private String Crashes() {
		return bundle.get("Crashes");
	}

	private String Dies() {
		setColor(Colors.MESSAGES_REDISH);
		return bundle.get("Dies");
	}

	private String Drips() {
		return bundle.get("Drips");
	}

	private String Falls() {
		return bundle.get("Falls");
	}

	private String Grimaces() {
		return bundle.get("Grimaces");
	}

	private String Hit() {
		return bundle.get("Hit");
	}

	@SuppressWarnings("unused")
	private String Hits() {
		return bundle.get("Hits");
	}

	private String Paralysed() {
		return bundle.get("Paralysed");
	}

	private String Poisoned() {
		return bundle.get("Poisoned");
	}

	private String Pushed() {
		return bundle.get("Pushed");
	}

	private String Quietus() {
		return bundle.get("Quietus");
	}

	private String somethingIsTeleported(Coord w, boolean disappearance) {
		setColor(Colors.TELEPORTATION);
		setWhere(w);
		return bundle.get(disappearance ? "Vanishes" : "Appears");
	}

	private String Spills() {
		return bundle.get("Spills");
	}

	private String sucksLife() {
		return bundle.get("sucks_life");
	}

	private String Useless() {
		return bundle.get("Useless");
	}

	private static void addLevel(IColoredString<IColor> builder, int level, boolean colorize) {
		if (level == 0)
			return;
		final IColor color = colorize ? (0 < level ? Colors.DESCRIPTION_POSITIVE : Colors.DESCRIPTION_NEGATIVE) : null;
		builder.append(level < 0 ? "-" : "+", color);
		builder.append(String.valueOf(Math.abs(level)), color);
	}

}
