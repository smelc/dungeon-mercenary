package com.hgames.core.messages.english;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.attack.force.ForceBlocker;
import com.hgames.core.attack.force.ForceBlocker.ForceBlockerKind;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.color.MudColors;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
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
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicActionKind;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.armor.Armor.ArmorActionKind;
import com.hgames.core.item.bomb.Bomb;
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
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.BeamSpellKind;
import com.hgames.core.item.spell.Spell.ProjectileSpellKind;
import com.hgames.core.item.spell.Spell.SpellActionKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellColorClient;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.BarrelNCoord;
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
import com.hgames.core.messages.ITextNotesDescriptions;
import com.hgames.core.messages.Language;
import com.hgames.core.messages.MessagesSkeleton;
import com.hgames.core.monster.ImpossibleSlithing;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.monster.mkinds.TotemKind;
import com.hgames.core.status.Burnable;
import com.hgames.core.status.Wetable;
import com.hgames.core.title.HTitle;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * The first and only ? :-( implementation of {@link IMessages}.
 * 
 * @author smelC
 */
public final class EnglishMessages extends MessagesSkeleton {

	private final IClassesDescriptions classesDescs;

	private final IDescriptions descs;
	private final IHelp help;
	private final IMonstersPitch mPitchs;
	private final ISuggestions suggestions;
	private final ITextNotesDescriptions tnDescs;
	private static final String[] bumpedIntoWall = { "The stone is cold.", "This wall looks thick." };

	public EnglishMessages() {
		this.descs = new EnglishDescriptions(this);
		this.suggestions = new EnglishSuggestions(this);
		this.help = new EnglishHelp(this);
		this.classesDescs = new EnglishClassesDescriptions();
		this.mPitchs = new EnglishMonstersPitch();
		this.tnDescs = new EnglishTextNotesDescriptions();
	}

	@Override
	public String aBarrel(BarrelKind bk) {
		switch (bk) {
		case DYNAMITE:
		case PARALYSIS:
		case POISON:
			final String desc = en_presentBarrelKind(bk);
			String result = "A";
			if (needN(desc))
				result += "n";
			result += " ";
			result += desc;
			result += " barrel";
			return result;
		case VANILLA:
			return "A barrel";
		}
		throw Utils.newUnmatchedISE(bk);
	}

	@Override
	public String aBookshelf() {
		return "A bookshelf";
	}

	@Override
	public String aChest(boolean open) {
		return open ? "An opened chest" : "A closed chest";
	}

	@Override
	public String achievedOn() {
		return "Achieved on";
	}

	@Override
	public String achievementBrief(Achievement a) {
		switch (a) {
		case BARFLY:
			return "Barfly";
		case CHUCK_NORRIS:
			return "Chuck Norris";
		case DRAGON_SLAYER:
			return "Dragon Slayer";
		case DWARF_DOOR_KNOCK:
			return "Dwarf Door Knock";
		case FRODO:
			return "Frodo";
		case GIMLI:
			return "Gimli";
		case GKING_SLAYER:
			return "Goblin King Slayer";
		case GQUEEN_SLAYER:
			return "Goblin Queen Slayer";
		case ITS_A_TRAP:
			return "It's a Trap!";
		case PEASANT:
			return "Peasant";
		case PERMANENTLY_TELEPATHIC:
			return "Permanently Telepathic";
		case PURIFIER:
			return "Purifier";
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
			return difficulty(a.getDifficulty()) + " Mercenary " + a.depth();
		case ROOKIE:
			return "Rookie";
		}
		throw Utils.newUnmatchedISE(a);
	}

	@Override
	public String achievementDescription(Achievement a) {
		switch (a) {
		case BARFLY:
			return "Drink a potion";
		case CHUCK_NORRIS:
			return "Kill a monster with your fists";
		case DRAGON_SLAYER:
			return "Kill an adult dragon";
		case DWARF_DOOR_KNOCK:
			return "Blow up a door with a dynamite bomb";
		case FRODO:
			return "Kill a spider";
		case GKING_SLAYER:
			return "Kill a goblin king";
		case GQUEEN_SLAYER:
			return "Kill a goblin queen";
		case GIMLI:
			return "Kill an " + presentMonsterKind(MKind.URUK_HAI);
		case ITS_A_TRAP:
			return "Kill a monster with a barrel's explosion";
		case PEASANT:
			return "Walk on grass";
		case PERMANENTLY_TELEPATHIC:
			return "Become permanently telepathic";
		case PURIFIER:
			return "Kill a lich";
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
			return "Reach the dungeon's depth " + a.depth();
		case ROOKIE:
			return "Kill a monster";
		}
		throw Utils.newUnmatchedISE(a);
	}

	@Override
	public String achievements() {
		return "Achievements";
	}

	@Override
	public String achievements(AchievementDifficulty difficulty) {
		return difficulty(difficulty) + " Achievements";
	}

	@Override
	public String achievementsCannotBeLoaded() {
		return "Achievements cannot be loaded :-(";
	}

	@Override
	public String activate() {
		return "Activate";
	}

	@Override
	public String addPlusThreeToRunicOf(boolean a) {
		return "Add +3 to " + (a ? "a " : "") + "runic of";
	}

	@Override
	public String aDoor(boolean closed) {
		return "A " + (closed ? "closed " : "") + "door";
	}

	@Override
	public String aFooAppears(IAnimate animate) {
		final StringBuilder result = new StringBuilder();
		final String mkind = presentMonsterKind(animate.getMonsterKind());
		result.append("A");
		if (needN(mkind))
			result.append("n");
		result.append(" " + mkind + " appears!");
		return result.toString();
	}

	@Override
	public String aFooArisesFromTheGround(IAnimate arising) {
		final StringBuilder result = new StringBuilder();
		final String mkind = presentMonsterKind(arising.getMonsterKind());
		result.append("A");
		if (needN(mkind))
			result.append("n");
		result.append(" " + mkind + " arises from the ground!");
		return result.toString();
	}

	@Override
	public String aFooEmergesFromTheBombsSmoke(IAnimate animate) {
		final StringBuilder result = new StringBuilder();
		result.append(aMonsterKind(true, animate.getMonsterKind()));
		result.append(" emerges from the bomb's smoke.");
		return result.toString();
	}

	@Override
	public String aFooFallsFromTheRoof(IAnimate animate, boolean dies, boolean swoop) {
		assert !(dies && swoop); // coz if you swoop you don't take damage
		final StringBuilder result = new StringBuilder();
		result.append(aFoo(true, animate));
		if (swoop) {
			result.append(" swoops from above");
		} else {
			result.append(" falls from the roof");
			result.append(dies ? "," : " and");
			result.append(" crashes on the ground");
			if (dies)
				result.append(", hereby ending in a bloody pulp");
		}
		result.append("!");
		return result.toString();
	}

	@Override
	public String aForge(ForgeKind fk) {
		switch (fk) {
		case DWARF_FORGE:
			return "A dwarven forge";
		case ELF_FORGE:
			return "An elven forge";
		case HUMAN_FORGE:
			return "A human forge";
		}
		throw Utils.newUnmatchedISE(fk);
	}

	@Override
	public String afraidOfYourSwingTheFooMustBackAway(IAnimate pushed) {
		final StringBuilder result = new StringBuilder();
		result.append("To avoid your fierce attack, ");
		if (pushed.isPlayer())
			result.append(pushed.getName());
		else {
			result.append("the ");
			result.append(presentMonsterKind(pushed.getMonsterKind()));
		}
		result.append(" must back away!");
		return result.toString();
	}

	@Override
	public String aHazeCoalescesAround(Item item, RunicKind runic) {
		return "A " + colorOf(runic, true) + " haze coalesces around your " + getSimpleNounPhrase(item) + ".";
	}

	@Override
	public String ally() {
		return "ally";
	}

	@Override
	public String anAltar(Altar.AltarKind ak) {
		String middle = null;
		switch (ak) {
		case CHAOS:
			middle = "chaos";
			break;
		// case PEACE:
		// middle = "peace";
		// break;
		case WAR:
			middle = "war";
			break;
		}
		if (middle == null)
			throw Utils.newUnmatchedISE(ak);
		return "A " + middle + " altar";
	}

	@Override
	public String areYouSureYouWantToThrowCastOn(IAnimate doer, DistanceItem tosi, IAnimate target) {
		final StringBuilder result = new StringBuilder();
		result.append("Are you sure you want to ");
		switch (tosi.getDistanceItemKind()) {
		case BOMB:
			final Bomb bomb = (Bomb) tosi;
			result.append("throw this " + en_presentBombKind(bomb.getBombKind()) + " bomb");
			break;
		case POTION:
			final Potion potion = (Potion) tosi;
			result.append("throw this " + en_presentPotion(potion) + " potion");
			break;
		case SPELL:
			final Spell spell = (Spell) tosi;
			result.append("cast " + en_presentSpellKind(spell.getSpellKind()));
			break;
		}
		result.append(" on ");
		if (doer == target)
			result.append("yourself");
		else if (target.isPlayer())
			result.append("the other player");
		else if (doer.getTeam().allies(target.getTeam(), true))
			result.append("your " + presentMonsterKind(target.getMonsterKind()) + " ally");
		else
			result.append("this " + presentMonsterKind(target.getMonsterKind()) + " enemy");
		result.append("?");
		return result.toString();
	}

	@Override
	public String aSpecialStair(boolean arch) {
		return "The dungeon's " + (arch ? "entrance" : "exit");
	}

	@Override
	public String aStair(boolean down) {
		return down ? "Downward stairs" : "Upward stairs";
	}

	@Override
	public String aStatue(Statue statue) {
		final MKind mk = statue.getMKind();
		final StringBuilder result = new StringBuilder();
		result.append("A statue of ");
		result.append(aMonsterKind(false, mk));
		return result.toString();
	}

	@Override
	public String asYouPickupTheTheOtherItemsVanish(/* @Nullable */ Item pickedUp, int howManyVanish) {
		final StringBuilder result = new StringBuilder();
		if (pickedUp == null) {
			result.append(String.valueOf(howManyVanish));
			result.append(" item");
			result.append(howManyVanish == 1 ? "" : "s");
			result.append(" ");
			result.append(1 == howManyVanish ? "vanishes" : "vanish");
			result.append("!");
		} else {
			result.append("As you pick up the ");
			result.append(getSimpleNounPhrase(pickedUp));
			result.append(", the other item");
			if (1 < howManyVanish)
				result.append("s");
			result.append(" ");
			result.append(1 == howManyVanish ? "vanishes" : "vanish");
			result.append(".");
		}
		return result.toString();
	}

	@Override
	public String asYouStepInsideTheRoomTheDoorsTurnIntoWalls(int doorsTurned) {
		assert 0 < doorsTurned;
		final StringBuilder result = new StringBuilder();
		result.append("As you walk into the room, the door");
		if (1 < doorsTurned)
			result.append("s");
		result.append(" transform" + (doorsTurned == 1 ? "s" : "") + " into ");
		result.append(doorsTurned == 1 ? "a wall" : "walls");
		result.append("!");
		return result.toString();
	}

	@Override
	public String asYouStepOnTheCarpetYouFeelAMalevolentForceIsWatchingYou() {
		return "As you step on the carpet, you feel that a malevolent force is watching you…";
	}

	@Override
	public String aTextNote(TextNote tn) {
		return "A parchment";
	}

	@Override
	public String attack() {
		return "attack";
	}

	@Override
	public String block(IAnimate blocker, IAnimate attacker) {
		final StringBuilder result = new StringBuilder();
		if (blocker.isPlayer())
			result.append("You block");
		else
			result.append("The " + presentMonsterKind(blocker.getMonsterKind()) + " blocks");
		result.append(" ");
		if (attacker.isPlayer()) {
			if (blocker.isPlayer())
				result.append("the other player's");
			else
				result.append("your");
		} else
			result.append("the " + presentMonsterKind(attacker.getMonsterKind()) + "'s");
		result.append(" blow ");
		if (blocker.isPlayer())
			result.append("with your shield");
		else {
			result.append("with ");
			result.append(toPossessive(getGender(blocker.getMonsterKind())));
			result.append(" shield");
		}

		result.append(".");
		return result.toString();
	}

	@Override
	public String blownAwayByArmorOrShieldForce(IAnimate pushed, IAnimate defender, Item i) {
		final StringBuilder result = new StringBuilder();
		final boolean s;
		if (pushed.isPlayer()) {
			result.append("You ");
			s = false;
		} else {
			result.append("The ");
			result.append(presentMonsterKind(pushed.getMonsterKind()));
			result.append(' ');
			s = true;
		}
		result.append("land");
		if (s)
			result.append('s');
		result.append(" a blow on ");
		if (defender.isPlayer())
			result.append("your ");
		else {
			result.append("the ");
			result.append(presentMonsterKind(defender.getMonsterKind()));
			result.append("'s ");
		}
		if (i.getItemKind() == ItemKind.ARMOR)
			result.append("armor");
		else {
			assert i.getItemKind() == ItemKind.SHIELD;
			result.append("shield");
		}
		result.append(" and ");
		if (pushed.isPlayer())
			result.append("are");
		else
			result.append("is");
		result.append(" pushed back away!");
		return result.toString();
	}

	@Override
	public String blownAwayByForceBeam(IAnimate pushed, IAnimate pusher) {
		final StringBuilder result = new StringBuilder();
		if (pushed.isPlayer())
			result.append("You are blown away");
		else {
			result.append("The " + presentMonsterKind(pushed.getMonsterKind()));
			result.append(" is blown away");
		}
		result.append(" by ");
		if (pusher.isPlayer()) {
			if (pushed.isPlayer())
				result.append(pushed == pusher ? "your" : "the other player's");
			else
				result.append("your");
		} else
			result.append("the " + presentMonsterKind(pusher.getMonsterKind()) + "'s");
		result.append(" force beam");
		result.append(".");
		return result.toString();
	}

	@Override
	public String blownAwayByWeapon(IAnimate pushed, IAnimate pusher, Weapon w) {
		final StringBuilder result = new StringBuilder();
		if (pushed.isPlayer()) {
			result.append("You are blown away by ");
			if (pusher.isPlayer()) {
				result.append(pusher.getName());
				result.append("'s hit");
			} else {
				result.append("the ");
				result.append(presentMonsterKind(pusher.getMonsterKind()));
				result.append("'s hit");
			}
		} else {
			result.append("The " + presentMonsterKind(pushed.getMonsterKind()) + " is blown away by ");
			if (pusher.isPlayer())
				result.append("your " + en_presentWeaponKind(w.getWeaponKind()) + "'s hit");
			else {
				result.append("the " + presentMonsterKind(pusher.getMonsterKind()) + "'s hit");
			}
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String boostHeader() {
		return "Boost:";
	}

	@Override
	public String bumpIntoAltar(Altar a) {
		if (a.isActive())
			return "You feel a magical aura as you touch the altar.";
		else
			return "The altar looks inert.";
	}

	@Override
	public String bumpIntoArch() {
		return "You have a bad feeling as you realize that the dungeon's door is firmly shut…";
	}

	@Override
	public String bumpIntoStatue(Statue statue) {
		if (statue.canCrackEasily())
			return "The statue is weirdly warm under the palm of your hand.";
		else
			return "You feel the statue's intricate details under the palm of your hand. It is cold.";
	}

	@Override
	public List<IColoredString<IColor>> bumpIntoTextNote(TextNoteType tnp, UnreadableExplanation uexpl) {
		if (uexpl == null) {
			/* Readable */
			return tnDescs.describe(tnp);
		} else {
			/* Unreadable */
			final ColoredStringList<IColor> result = ColoredStringList.<IColor>create();
			switch (uexpl) {
			case BURNT:
				result.addText(
						"This piece of parchment is so badly burnt that you can't read it. Only a few letters are visible.");
				break;
			case WET:
				result.addText("So much liquid dripped on this piece of parchment that it is unreadable.");
				break;
			case COVERED_WITH_BLOOD:
				result.addText("This parchment is covered in blood and gore. You cannot decipher a single line.");
				break;
			}
			return result;
		}
	}

	@Override
	public String[] bumpIntoWall() {
		return bumpedIntoWall;
	}

	@Override
	public String cancel() {
		return "Cancel";
	}

	@Override
	public String cancelCast(SpellKind sk) {
		return "Cancel casting of " + presentSpellKind(sk) + " spell";
	}

	@Override
	public String cancelExploreMode() {
		return "Cancel explore mode";
	}

	@Override
	public String cancelThrow() {
		return "Cancel Throw";
	}

	@Override
	public String cannotActivateAltar(AltarKind ak) {
		switch (ak) {
		case WAR:
			return "You need at least one offensive item to activate an altar of war.";
		case CHAOS:
			return "You need at least one equipped uncursed item to activate an altar of chaos.";
		}
		throw Utils.newUnmatchedISE(ak);
	}

	@Override
	public String cannotDrop(Item i, boolean rightHere) {
		return "You cannot drop the " + en_presentItemKind(i) + (rightHere ? " right here" : "") + ".";
	}

	@Override
	public String cannotGoGeneric() {
		return "You cannot go to this location.";
	}

	@Override
	public String cannotPickup(/* @Nullable */ Item i, int q) {
		final ItemKind ik = i == null ? null : i.getItemKind();
		if (ik == null)
			return "You cannot pickup an additional item.";
		final StringBuilder result = new StringBuilder();
		final String end = en_presentItemKind(i);
		if (q == -1) {
			result.append("You cannot pickup a");
			if (needN(end))
				result.append('n');
		} else if (q == 0 || q == 1)
			result.append("You cannot pickup any");
		else
			result.append("You cannot pickup an additional");
		result.append(' ');
		result.append(end);
		result.append(".");
		return result.toString();
	}

	@Override
	public String comesFromTheStair(IAnimate ae, boolean down) {
		if (ae.isPlayer()) {
			return ae.getName() + " comes " + (down ? "down" : "up") + " the stairs.";
		} else {
			final String prefix = aMonsterKind(true, ae.getMonsterKind());
			return prefix + " comes " + (down ? "down" : "up") + " the stairs.";
		}
	}

	@Override
	public String continue_() {
		return "Continue";
	}

	@Override
	public String cracksAppearOnTheStatue(Statue statue, boolean initial) {
		final StringBuilder result = new StringBuilder();
		if (initial) {
			result.append("A tiny fissure appears on the ");
			result.append(presentMonsterKind(statue.getMKind()));
			result.append("'s statue.");
		} else {
			result.append("Fissures on the ");
			result.append(presentMonsterKind(statue.getMKind()));
			result.append("'s statue keep expanding.");
		}
		return result.toString();
	}

	@Override
	public String crashesAgainstThe(IAnimate dealer, IAnimate blownAway, IAnimate crashedInto, boolean dies,
			boolean crashedIntoDies, ItemWithRunics trigger) {
		final StringBuilder result = new StringBuilder();
		switch (trigger.getIWRKind()) {
		case RING: {
			Global.errLog(Tags.GAME, "Unexpected force trigger: " + trigger);
			return "";
		}
		case WEAPON: {
			result.append("Blown away by ");
			if (dealer.isPlayer()) {
				result.append("your hit");
			} else {
				result.append("the ");
				result.append(presentMonsterKind(dealer.getMonsterKind()));
				result.append("'s hit");
			}
			result.append(", ");
			if (blownAway.isPlayer()) {
				result.append("you crash against the ");
				if (crashedInto.isPlayer())
					result.append("other player");
				else {
					result.append(presentMonsterKind(crashedInto.getMonsterKind()));
					if (crashedIntoDies) {
						if (dies)
							result.append(" and you both die");
						else
							result.append(" and kill him");
					} else {
						if (dies)
							result.append(" and die");
					}
				}
			} else {
				result.append("the ");
				result.append(presentMonsterKind(dealer.getMonsterKind()));
				result.append(" crashes against");
				if (crashedInto.isPlayer())
					result.append("you");
				else {
					result.append("the ");
					result.append(presentMonsterKind(crashedInto.getMonsterKind()));
					if (crashedIntoDies) {
						if (dies)
							result.append(" and they die");
						else
							result.append(" and kills him");
					} else {
						if (dies)
							result.append(" and dies");
					}
				}
			}
			result.append("!");
			return result.toString();
		}
		case ARMOR:
		case SHIELD: {
			final String kind = trigger.getIWRKind() == ItemWithRunicKind.ARMOR ? "armor" : "shield";
			if (blownAway.isPlayer()) {
				result.append("You deal a blow on ");
				if (dealer.isPlayer())
					result.append("his " + kind + " ");
				else {
					result.append("the " + presentMonsterKind(dealer.getMonsterKind()) + "'s " + kind + " ");
				}
				result.append(" and are suddenly pushed back, hereby crashing into ");
			} else {
				result.append("The " + presentMonsterKind(blownAway.getMonsterKind()) + " deals a blow on ");
				if (dealer.isPlayer())
					result.append("your " + kind);
				else
					result.append("the " + presentMonsterKind(dealer.getMonsterKind()) + "'s " + kind);
				result.append(" and is suddenly pushed back, hereby crashing into ");
			}
			if (crashedInto.isPlayer())
				result.append("the other player");
			else
				result.append("the " + presentMonsterKind(crashedInto.getMonsterKind()));
			result.append(".");
			// break intended
			break;
		}
		case SPELL: {
			if (blownAway.isPlayer())
				result.append("As you're hit by ");
			else
				result.append("As the " + presentMonsterKind(blownAway.getMonsterKind()) + " is hit by ");
			if (dealer.isPlayer()) {
				if (blownAway.isPlayer())
					result.append("the other player's force beam");
				else
					result.append("your beam");
			} else {
				result.append("the " + presentMonsterKind(dealer.getMonsterKind()) + "'s force beam");
			}
			result.append(", ");
			if (blownAway.isPlayer())
				result.append("you're suddenly pushed back");
			else
				result.append(toSubjectPronoun(blownAway.getMonsterKind(), false) + " is suddenly pushed back");
			result.append(", hereby crashing into ");
			if (crashedInto.isPlayer())
				result.append(blownAway.isPlayer() ? "the other player" : "you");
			else
				result.append("the " + presentMonsterKind(crashedInto.getMonsterKind()));
			result.append(".");
			return result.toString();
		}
		}

		if (dies) {
			result.append(" The impact kills ");
			result.append(blownAway.isPlayer() ? "you" : ("the " + presentMonsterKind(blownAway.getMonsterKind())));
			if (crashedIntoDies) {
				result.append(" and ");
				result.append(crashedInto.isPlayer() ? (blownAway.isPlayer() ? "the other player" : "you")
						: ("the " + presentMonsterKind(crashedInto.getMonsterKind())));
			}
			result.append("!");
		}

		return result.toString();
	}

	@Override
	public String crashesAgainstTheWhat(IAnimate dealer, IAnimate blownAway, ForceBlocker blocker, boolean dies,
			ItemWithRunics trigger) {
		switch (trigger.getIWRKind()) {
		case RING: {
			Global.errLog(Tags.GAME, "Unexpected force trigger: " + trigger);
			return "";
		}
		case WEAPON: {
			if (blocker != null) {
				final StringBuilder result = new StringBuilder();
				result.append("Blown away by ");
				if (dealer.isPlayer()) {
					result.append("your hit");
				} else {
					result.append("the ");
					result.append(presentMonsterKind(dealer.getMonsterKind()));
					result.append("'s hit");
				}
				result.append(", ");
				if (blownAway.isPlayer()) {
					result.append("you crash against the ");
				} else {
					result.append("the ");
					result.append(presentMonsterKind(blownAway.getMonsterKind()));
					result.append(" crashes against the ");
				}
				addForceBlocker(result, blocker);
				if (dies) {
					result.append(" and die");
					if (!blownAway.isPlayer())
						result.append("s");
				}
				result.append("!");
				return result.toString();
			} else {
				if (dealer.isPlayer()) {
					return "The " + presentMonsterKind(blownAway.getMonsterKind()) + " is blown away by your hit.";
				} else
					return "You're blown away by the " + presentMonsterKind(blownAway.getMonsterKind()) + "'s blow.";
			}
		}
		case ARMOR:
		case SHIELD: {
			final StringBuilder result = new StringBuilder();
			final String kind = trigger.getIWRKind() == ItemWithRunicKind.ARMOR ? "armor" : "shield";
			if (blownAway.isPlayer()) {
				result.append("You deal a blow on ");
				if (dealer.isPlayer())
					result.append("his " + kind + " ");
				else {
					result.append("the " + presentMonsterKind(dealer.getMonsterKind()) + "'s " + kind + " ");
				}
				result.append(" and suddenly back off");
			} else {
				result.append("The " + presentMonsterKind(blownAway.getMonsterKind()) + " deals a blow on ");
				if (dealer.isPlayer())
					result.append("your " + kind);
				else
					result.append("the " + presentMonsterKind(dealer.getMonsterKind()) + "'s " + kind);
				result.append(" and suddenly back off");
			}
			if (blocker != null) {
				if (dies)
					result.append(", hereby ending as a bloody pulp against the ");
				else
					result.append(", hereby crashing into the ");
				addForceBlocker(result, blocker);
				result.append("!");
			} else
				result.append(".");
			return result.toString();
		}
		case SPELL: {
			final StringBuilder result = new StringBuilder();
			if (blownAway.isPlayer())
				result.append("As you're hit by ");
			else
				result.append("As the " + presentMonsterKind(blownAway.getMonsterKind()) + " is hit by ");
			if (dealer.isPlayer()) {
				if (blownAway.isPlayer())
					result.append("the other player's force beam");
				else
					result.append("your beam");
			} else {
				result.append(" the " + presentMonsterKind(dealer.getMonsterKind()) + "'s force beam");
			}
			result.append(", ");
			if (blownAway.isPlayer())
				result.append("you're suddenly pushed back");
			else
				result.append(toSubjectPronoun(blownAway.getMonsterKind(), false) + " is suddenly pushed back");
			if (blocker != null) {
				if (dies)
					result.append("; hereby ending as a bloody pulp against the ");
				else
					result.append("; hereby crashing into the ");
				addForceBlocker(result, blocker);
				result.append("!");
			} else
				result.append(".");
			return result.toString();
		}
		}
		throw Utils.newUnmatchedISE(trigger.getIWRKind());
	}

	@Override
	public String credits() {
		return "Credits";
	}

	@Override
	public String crunchFoliage() {
		return "Repeated walking on this foliage reduces it to a pulp of grass.";
	}

	@Override
	public String cursed() {
		return "cursed";
	}

	@Override
	public String dashCoolDownAfterSpecialDaggerAttack() {
		return "The assassin's guild would be proud of you... You can dash right away again!";
	}

	@Override
	public String dealtDamageWithTo(IAnimate attacker, /* @Nullable */Weapon w, IAnimate attacked, boolean kill) {
		final StringBuilder result = new StringBuilder();
		if (attacker.isPlayer()) {
			result.append("You ");
			if (w == null)
				/* No weapon: fists */
				result.append("punch");
			else {
				switch (w.getWeaponKind()) {
				case BOW:
				case LONG_BOW:
				case CROSSBOW:
				case MUSKET:
					result.append("hit");
					break;
				case AXE:
				case GREAT_AXE:
					result.append("slice");
					break;
				case DAGGER:
				case FALCHION:
				case SWORD:
					result.append("cut");
					break;
				case CANON:
				case HAMMER:
				case WARHAMMER:
					result.append("smash");
					break;
				case MONSTER_ONLY:
					result.append("bite");
					break;
				}
			}
			result.append(" the ");
			final MKind mkind = attacked.getMonsterKind();
			result.append(presentMonsterKind(mkind));

			if (kill) {
				result.append(" and kill ");
				result.append(toComplementPronoun(getGender(mkind)));
			}
		} else {
			result.append("The ");
			final MKind mkind = attacker.getMonsterKind();
			result.append(presentMonsterKind(attacker.getMonsterKind()));
			result.append(" ");
			switch (mkind) {
			case DEATH_MAGE:
			case LICH:
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
				result.append("caresses");
				break;
			case GARGOYLE:
			case GHOUL:
				result.append("scratches");
				break;
			case SPIDER_EGG:
			case WHITE_GHOST:
				Global.errLog(Tags.COMBAT, "A " + mkind + " shouldn't attack");
				//$FALL-THROUGH$
			case CERBERUS:
				result.append("grinds");
				break;
			case CHAOS_DANCER:
			case GOBLIN:
			case GOBLIN_MECHANIC:
			case GOBLIN_NECROMANCER:
			case GOBLIN_QUEEN:
			case KNIGHT:
			case BLUE_KNIGHT:
			case SKELETON:
				result.append("cuts");
				break;
			case GOBLIN_ASSASSIN:
			case GOBLIN_NINJA:
				result.append("stabs");
				break;
			case MUD_GOLEM:
				result.append("punches");
				break;
			case PINK_ARCHER:
			case CHAOS_DWARF_HANDGUNNER:
			case GOBLIN_ARCHER:
			case KOBOLD:
			case KOBOLD_WIZARD:
			case BOUNTY_HUNTRESS:
			case MASTER_OF_RATS:
			case OGRE_ARTILLERYMAN:
			case ORC:
			case ORC_CROSSBOWMAN:
			case ORC_SHAMAN:
			case ORC_WITCH:
			case YOUNG_VAMPIRE:
			case PLAYER:
				result.append("hits");
				break;
			case CHAOS_FAIRY:
			case FAIRY:
				result.append("slaps");
				break;
			case CHAOS_DOG:
			case GREEN_BABY_DRAGON:
			case BLUE_BABY_DRAGON:
			case GREEN_DRAGON:
			case BLUE_DRAGON:
			case BLACK_DRAGON:
			case RED_DRAGON:
			case GOLD_DRAGON:
			case RAT:
			case POISON_WORM:
				result.append("bites");
				break;
			case BLACK_SPIDER:
			case GREEN_SPIDER:
			case MOTHER_OF_SPIDERS:
			case PINK_SPIDER:
			case WHITE_SPIDER:
				result.append("stings");
				break;
			case OGRE:
			case OGRE_SHAMAN:
				result.append("batters");
				break;
			case GOBLIN_KING:
			case TROLL:
			case MOUNTAIN_TROLL:
			case URUK_HAI:
				result.append("slams");
				break;
			case UNICORN:
				result.append("stomps on");
				break;
			}
			if (attacked.isPlayer())
				result.append(" you");
			else {
				result.append(" the ");
				result.append(presentMonsterKind(attacked.getMonsterKind()));
			}
			if (kill)
				result.append(" to death");
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String defense() {
		return "defense";
	}

	@Override
	public <I extends ILevelIdentifier> String depth(HTitle<I> title, I depth_, int score, boolean crash,
			boolean dies) {
		final StringBuilder result = new StringBuilder();
		switch (title.getKind()) {
		case DM:
			final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
			if (crash) {
				result.append("You crash on depth " + depth + "'s floor");
				if (dies) {
					result.append(" and dies!");
					return result.toString();
				} else
					result.append("!");
			} else
				result.append("You arrive at depth " + depth + ".");
			if (depth == MudColors.START_DEPTH)
				result.append(" The walls seem to be made of wattle and daub.");
			@SuppressWarnings("unchecked")
			final LinearTitle<I> linear = (LinearTitle<I>) title;
			if (!linear.isFirst(depth_) && !dies)
				result.append(" Your score is currently " + score + ".");
			return result.toString();
		}
		throw Utils.newUnmatchedTitle(title);
	}

	@Override
	public String description() {
		return "Description";
	}

	@Override
	public String disappearsIntoTheVoid(IAnimate ae) {
		if (ae.isPlayer())
			return "You disappear into the void!";
		else
			return "The " + presentMonsterKind(ae.getMonsterKind()) + " disappears into the void!";
	}

	@Override
	public String diveIntoTheDepthsQuestion() {
		return "Are you sure you want to jump into the dark pit? You can't see the bottom…";
	}

	@Override
	public String emptyInventory() {
		return "Empty inventory";
	}

	public String en_presentArmorKind(Armor.ArmorKind akind) {
		switch (akind) {
		case BANDED_MAIL:
			return "banded mail";
		case CHAIN_MAIL:
			return "chain mail";
		case LEATHER:
			return "leather armor";
		case PLATE:
			return "plate armor";
		case STUDDED_LEATHER:
			return "studded leather armor";
		case SPLINT_MAIL:
			return "splint mail";
		}
		throw Utils.newUnmatchedISE(akind);
	}

	public String en_presentAWeaponKind(Weapon.WeaponKind wkind, boolean capitalizeFirst) {
		final StringBuilder result = new StringBuilder();
		final String suffix = en_presentWeaponKind(wkind);
		result.append(capitalizeFirst ? "A" : "a");
		if (needN(suffix))
			result.append("n");
		result.append(" ");
		result.append(suffix);
		return result.toString();
	}

	public String en_presentBombKind(BombKind bkind) {
		switch (bkind) {
		case DYNAMITE:
			return "dynamite";
		case PARALYSIS:
			return "paralysis";
		case POISON:
			return "poison";
		}
		throw Exceptions.newUnmatchedISE(bkind);
	}

	public String en_presentMiscKind(MiscItemKind kind) {
		switch (kind) {
		case KEY:
			return "key";
		}
		throw Exceptions.newUnmatchedISE(kind);
	}

	public String en_presentPotion(Potion pKind) {
		switch (pKind) {
		case HEALTH:
			return "health";
		case FURY:
			return "fury";
		case LIFE:
			return "life";
		case MANY_COLORS:
			return "many colors";
		case NEGATION:
			return "negation";
		case POISON_IMMUNITY:
			return "poison immunity";
		case STONE_HEART:
			return "stone heart";
		case TELEPATHY:
			return "telepathy";
		}
		throw Utils.newUnmatchedISE(pKind);
	}

	public String en_presentRingKind(RingKind k) {
		switch (k) {
		case AWARENESS:
		case DEXTERITY:
		case STRENGTH:
		case TOUGHNESS:
		case SIGHT:
			// case WISDOM:
			return k.name().toLowerCase();
		}
		throw Utils.newUnmatchedISE(k);
	}

	public String en_presentShieldKind(Shield.ShieldKind sk) {
		switch (sk) {
		case LIGHT_WOOD_SHIELD:
			return "buckler";
		case MIDDLE_WOOD_SHIELD:
			return "heater shield";
		case HEAVY_METAL_SHIELD:
			return "kite shield";
		}
		throw Utils.newUnmatchedISE(sk);
	}

	public String en_presentWeaponKind(Weapon.WeaponKind wkind) {
		switch (wkind) {
		case AXE:
			return "small axe";
		case BOW:
			return "bow";
		case LONG_BOW:
			return "long bow";
		case CANON:
			return "canon";
		case CROSSBOW:
			return "crossbow";
		case DAGGER:
			return "dagger";
		case FALCHION:
			return "falchion";
		case GREAT_AXE:
			return "great axe";
		case HAMMER:
			return "hammer";
		case MUSKET:
			return "musket";
		case WARHAMMER:
			return "warhammer";
		case MONSTER_ONLY:
			return "weird weapon";
		case SWORD:
			return "sword";
		}
		throw Utils.newUnmatchedISE(wkind);
	}

	@Override
	public String escapedTheDungeon() {
		return "Escaped the dungeon!";
	}

	@Override
	public String feelHealthierAsFooDefenseBlocksABlow(IAnimate sucker, Item item, IAnimate sucked) {
		final StringBuilder result = new StringBuilder();
		if (sucker.isPlayer()) {
			result.append("You feel healthier as ");
			if (sucked.isPlayer())
				result.append(sucked.getName());
			else {
				result.append("the ");
				result.append(presentMonsterKind(sucked.getMonsterKind()));
			}
			result.append(" lands a blow on your ");
			result.append(en_presentItemUsingType(item));
		} else {
			result.append("The ");
			final MKind mkind = sucker.getMonsterKind();
			result.append(presentMonsterKind(mkind));
			result.append(" looks healthier as ");
			if (sucked.isPlayer())
				result.append("you land a blow on ");
			else {
				result.append("the ");
				result.append(presentMonsterKind(sucked.getMonsterKind()));
				result.append("lands a blow on ");
			}
			result.append(toPossessive(getGender(mkind)));
			result.append(" ");
			result.append(en_presentItemUsingType(item));
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String feelHealthierAsFooWeaponSucksUpTheBlahLife(IAnimate sucker, Weapon w, IAnimate sucked) {
		final StringBuilder result = new StringBuilder();
		if (sucker.isPlayer()) {
			result.append("You feel healthier as your ");
			result.append(en_presentWeaponKind(w.getWeaponKind()));
			result.append(" sucks up ");
			if (sucked.isPlayer())
				result.append(sucked.getName());
			else {
				result.append("the ");
				result.append(presentMonsterKind(sucked.getMonsterKind()));
			}
			result.append("'s life");
		} else {
			result.append("The ");
			final MKind mkind = sucker.getMonsterKind();
			result.append(presentMonsterKind(mkind));
			result.append(" looks healthier as ");
			result.append(toPossessive(getGender(mkind)));
			result.append(" ");
			result.append(en_presentWeaponKind(w.getWeaponKind()));
			result.append(" sucks up ");
			if (sucked.isPlayer())
				result.append("your life");
			else {
				result.append("the ");
				result.append(presentMonsterKind(sucked.getMonsterKind()));
				result.append("'s life");
			}
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String fingerOfDeath(/* @Nullable */ IAnimate caster, IAnimate dier) {
		final StringBuilder result = new StringBuilder();
		if (caster == null) {
			result.append("With a violent crack, ");
			if (dier.isPlayer())
				result.append("you");
			else
				result.append("the " + presentMonsterKind(dier.getMonsterKind()));
			result.append(" disappear");
			result.append(dier.isPlayer() ? "" : "s");
		} else {
			if (caster.isPlayer())
				result.append("You brush");
			else {
				result.append("The " + presentMonsterKind(caster.getMonsterKind()));
				result.append(" brushes");
			}
			result.append(" ");
			if (dier.isPlayer()) {
				if (caster.isPlayer())
					result.append("player");
				else
					result.append("you");
			} else
				result.append("the " + presentMonsterKind(dier.getMonsterKind()));

			result.append(" with the tip of ");
			result.append(caster.isPlayer() ? "your" : "its");
			result.append(" finger, and with a violent crack ");
			if (dier.isPlayer())
				result.append(caster.isPlayer() ? "he disappears" : "you disappear");
			else
				result.append(toSubjectPronoun(dier.getMonsterKind(), false) + " disappears");
		}
		result.append(" into the void!");
		return result.toString();
	}

	@Override
	public String firstKill() {
		return "You've spilled the first blood.";
	}

	@Override
	public String fledTheDungeon() {
		return "Fled the dungeon";
	}

	@Override
	public String fooIsUnaffectedByBlah(IAnimate ae, RunicKind rk, Item item, IAnimate dealer) {
		final StringBuilder result = new StringBuilder();
		if (ae.isPlayer()) {
			result.append("You are unaffected by the ");
			final MKind monster = dealer.getMonsterKind();
			result.append(presentMonsterKind(monster));
			result.append("'s ");
		} else {
			final MKind monster = ae.getMonsterKind();
			result.append("The ");
			result.append(presentMonsterKind(monster));
			result.append(" isn't affected by your ");
		}
		switch (item.getItemKind()) {
		case ARMOR:
		case BOMB:
		case MISC:
		case POTION:
		case RING:
		case RUNIC:
		case SHIELD:
			Global.errLog(Tags.INFOS, getClass().getSimpleName()
					+ ".fooIsUnaffectedByBlah: Not expecting this item kind: " + item.getItemKind());
			//$FALL-THROUGH$
		case WEAPON:
			result.append(getSimpleNounPhrase(item));
			result.append(" of ");
			result.append(presentRunicKind(rk));
			break;
		case SPELL:
			Global.errLog(Tags.INFOS, getClass().getSimpleName()
					+ ".fooIsUnaffectedByBlah: Not expecting this item kind: " + item.getItemKind());
			result.append(presentRunicKind(rk));
			result.append(" spell");
			break;
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String forgettingAllHisWoundsTheFooEntersARagingFury(IAnimate animate, boolean drinkOrSpill) {
		if (animate.isPlayer())
			return "Forgetting all your wounds, you enter a raging fury.";
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The " + presentMonsterKind(animate.getMonsterKind()));
			if (drinkOrSpill)
				result.append(" drinks a potion of fury");
			else {
				result.append(" is covered in fury liquid");
			}
			result.append(".");
			return result.toString();
		}
	}

	@Override
	public IClassesDescriptions getClassesDescriptions() {
		return classesDescs;
	}

	@Override
	public IDescriptions getDescriptions() {
		return descs;
	}

	@Override
	public IHelp getHelp() {
		return help;
	}

	@Override
	public IColoredString<IColor> getLooseText(int howItWent, int score) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		switch (howItWent) {
		case -2:
			break;
		case -1:
			result.append("It seems you need some training…", null);
			break;
		case 0:
			result.append("Monsters will remember your name…", null);
			break;
		case 1:
			result.append("Monsters will fear your kind for years to come, but the dungeon still beats you…", null);
			break;
		default:
			Global.errLog(Tags.GAME, "Unexpected value in EnglishMessages.getLooseText: " + howItWent);
			break;
		}
		if (!result.isEmpty())
			result.append(" ");
		result.append("Your final score is ", null);
		result.appendInt(score, IDescriptions.Skeleton.POSITIVE);
		result.append(".", null);
		return result;
	}

	@Override
	public String getMenuName(ToggableMenu tm, boolean firstWord) {
		switch (tm) {
		case CAST:
			return firstWord ? "Cast" : "cast";
		case DROP:
			return firstWord ? "Drop" : "drop";
		case INVENTORY:
			return firstWord ? "Inventory" : "inventory";
		case QUAFF:
			return firstWord ? "Quaff" : "quaff";
		case THROW:
			return firstWord ? "Throw" : "throw";
		}
		throw Utils.newUnmatchedISE(tm);
	}

	@Override
	public IMonstersPitch getMonstersPitch() {
		return mPitchs;
	}

	@Override
	public ISuggestions getSuggestions() {
		return suggestions;
	}

	@Override
	public IColoredString<IColor> getWinText(int score) {
		IColoredString<IColor> result = IColoredString.Impl.create();
		result.append(
				"You return to your village, with enough treasures to live a long peaceful life, surrounded by admirers…",
				null);
		result.append(" Your final score is ", null);
		result.appendInt(score, IDescriptions.Skeleton.POSITIVE);
		result.append(".", null);
		return result;
	}

	@Override
	public String hand(Hands hands) {
		switch (hands) {
		case BOTH:
			return "in both hands";
		case LEFT:
			return "left hand";
		case RIGHT:
			return "right hand";
		}
		throw Exceptions.newUnmatchedISE(hands);
	}

	@Override
	public String health() {
		return "health";
	}

	@Override
	public String help() {
		return "Help";
	}

	@Override
	public String heresYourKillList(boolean plural) {
		return "Here's the list of monster" + (plural ? "s" : "s") + " you killed";
	}

	@Override
	public String highScores() {
		return "High Scores";
	}

	@Override
	public String highScoresCannotBeLoaded() {
		return "High Scores cannot be loaded :-(";
	}

	@Override
	public String hitByDragonBreath(IAnimate hit, IAnimate caster, DragonColor color) {
		final StringBuilder result = new StringBuilder();
		final boolean player = hit.isPlayer();
		if (player) {
			result.append("As you're engulfed in the ");
		} else {
			result.append("The ");
			result.append(presentMonsterKind(hit.getMonsterKind()));
			result.append(" is engulfed in the ");
		}
		result.append(colorOf(color, false));
		if (caster.getMonsterKind().isDragon())
			result.append(" dragon ");
		result.append("breath");
		result.append(player ? ", " : " and ");
		switch (color) {
		case GREEN:
			result.append(player ? "you feel sick" : "and starts looking sick");
			break;
		case BLUE:
			result.append(player ? "you are electrocuted" : " gets electrocuted");
			break;
		case BLACK:
		case GOLD:
		case RED:
			result.append(player ? "you are burnt" : " gets burnt");
			break;
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String inventory() {
		return "Inventory";
	}

	@Override
	public String inventoryIsFull() {
		return "Your inventory is full.";
	}

	@Override
	public String isHitByALightning(IAnimate hit, boolean dies) {
		if (hit.isPlayer())
			return "You are struck by lightning" + (dies ? " and dies" : "") + ".";
		else {
			return "The " + presentMonsterKind(hit.getMonsterKind()) + " is struck by lightning"
					+ (dies ? " and dies" : "") + ".";
		}
	}

	@Override
	public String isThatOkayWithYou() {
		return "Is that OK with you ?";
	}

	@Override
	public String killedBy(IAttacker killer, ILevelIdentifier depth) {
		if (killer == null)
			return "Killed by something unknown";

		final String end = (depth == null || !(depth instanceof IntegerLevelIdentifier)) ? "."
				: (" on depth " + ((IntegerLevelIdentifier) depth).getDepth().toString() + ".");

		switch (killer.getAttackerKind()) {
		case ANIMATE_ELEMENT:
			final IAnimate ae = (IAnimate) killer;
			final StringBuilder result = new StringBuilder("Killed by a");
			final String mkind = presentMonsterKind(ae.getMonsterKind());
			if (needN(mkind))
				result.append("n");
			result.append(" " + mkind);
			return result.toString() + end;
		case BARREL:
			return "Killed by a barrel's explosion" + end;
		case BOMB:
			return "Killed by a bomb's explosion" + end;
		case POISON:
			return "Died of poisoning" + end;
		case POISONOUS_AREA:
			return "Died because of a poisonous area" + end;
		}
		throw Utils.newUnmatchedISE(killer.getAttackerKind());
	}

	@Override
	public String kills(IAnimate dealer, MKind killed) {
		if (dealer.isPlayer()) {
			return "You kill the " + presentMonsterKind(killed) + ".";
		} else
			return "The " + presentMonsterKind(killed) + " kills you.";
	}

	@Override
	public String landsABlowOnAndDisappearsIntoTheVoid(IAnimate hit, boolean armorOrShield, IAnimate dealer) {
		final StringBuilder result = new StringBuilder();
		final boolean s;
		if (hit.isPlayer()) {
			result.append("You");
			s = false;
		} else {
			result.append("The ");
			result.append(presentMonsterKind(hit.getMonsterKind()));
			s = true;
		}
		result.append(" land");
		if (s)
			result.append('s');
		result.append(" a blow on ");
		if (dealer.isPlayer())
			result.append("your ");
		else {
			result.append("the ");
			result.append(presentMonsterKind(dealer.getMonsterKind()));
			result.append("'s ");
		}
		result.append(armorOrShield ? "armor" : "shield");
		result.append(" and disappear");
		if (s)
			result.append('s');
		result.append(" into the void!");
		return result.toString();
	}

	@Override
	public String language() {
		return "Language";
	}

	@Override
	public String language(Language l) {
		switch (l) {
		case ENGLISH:
			return "English";
		// case GERMAN:
		// return "German";
		}
		/* Not using a 'default', to have a warning when enum is extended */
		return "English";
	}

	@Override
	public String lockedAchievement() {
		return "You should find out yourself how to unlock this achievement…";
	}

	@Override
	public String melt() {
		return "Melt";
	}

	@Override
	public String menuHelp(boolean cancel, boolean mouse, boolean mouseLeft, boolean mouseRight) {
		String result = "Tip: use arrow keys or h/j to move the selection, Enter to select"
				+ (cancel ? ", Escape to cancel" : "");
		if (mouse) {
			result += "; or the mouse";
			if (mouseLeft) {
				if (mouseRight)
					result += " (left/right click to select/cancel)";
				else
					result += " (left click to select)";
			} else {
				if (mouseRight)
					result += " (right click to cancel)";
			}
		}
		return result;
	}

	@Override
	public String movingPastThisBenchIsSlow() {
		return "Moving past this bench is slow.";
	}

	@Override
	public String neutral() {
		return "neutral";
	}

	@Override
	public String newGame() {
		return "New Game";
	}

	@Override
	public String no() {
		return "No";
	}

	@Override
	public String noEligibleItemToMeltAtForge() {
		return "You can only melt an item that at least one runic, that is metallic, and that isn't cursed. You have no such item in your inventory.";
	}

	@Override
	public <T> IColoredString<T> noEligibleRunicToTransmuteAtForge(HColorCenter<T> hcc, Forge forge) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append("This ", null);
		final ForgeKind fk = forge.getForgeKind();
		final T color = hcc.getFGColor(forge);
		switch (fk) {
		case DWARF_FORGE:
			result.append("dwarf", color);
			break;
		case ELF_FORGE:
			result.append("elvish", color);
			break;
		case HUMAN_FORGE:
			result.append("human", color);
			break;
		}
		result.append(" forge can only transmute any of the following runics: ", null);
		final List<RunicKind> domain = new ArrayList<RunicKind>(ForgeKind.getDomain(fk));
		final int nb = domain.size();
		for (int i = 0; i < nb; i++) {
			final RunicKind rk = domain.get(i);
			result.append(en_presentItemUsingType(IRunic.Util.getReadOnlyLevel1(rk)), hcc.get(rk.getColor()));
			if (i < nb - 2) {
				result.append(", ", null);
			} else if (i < nb - 1) {
				result.append(nb == 2 ? " and " : ", and ", null);
			}
		}
		result.append(". But you have ", null);
		result.append("no such runic", hcc.get(IDescriptions.Skeleton.NEGATIVE));
		result.append(".", null);
		return result;
	}

	@Override
	public String ok() {
		return "OK";
	}

	@Override
	public String options() {
		return "Options";
	}

	@Override
	public String parry(IAnimate parrier, IAnimate attacker, /* @Nullable */Weapon w) {
		if (parrier.isPlayer()) {
			final StringBuilder builder = new StringBuilder("You parry ");
			if (attacker.isPlayer())
				builder.append(attacker.getName());
			else {
				builder.append("the ");
				builder.append(presentMonsterKind(attacker.getMonsterKind()));
			}
			builder.append("'s blow");
			if (w != null)
				builder.append(" with your " + en_presentWeaponKind(w.getWeaponKind()) + ".");
			return builder.toString();
		} else {
			final StringBuilder builder = new StringBuilder("The ");
			builder.append(presentMonsterKind(parrier.getMonsterKind()));
			builder.append(" parries ");
			if (attacker.isPlayer())
				builder.append("your");
			else {
				builder.append("the ");
				builder.append(presentMonsterKind(attacker.getMonsterKind()));
				builder.append("'s");
			}
			builder.append(" blow.");
			return builder.toString();
		}
	}

	@Override
	public String pickUpOnRackOrBookshelf(boolean you, String name, Item item, boolean rackOrBookshelf) {
		final int nbRunics = Item.Util.nbBrandedRunics(item);
		final String runics;
		if (nbRunics == 0 || !item.eligibleToReceiveRunics())
			runics = "";
		else {
			runics = " (" + nbRunics + " runic" + (nbRunics == 1 ? "" : "s") + ")";
		}
		return (you ? "You" : name) + " pick" + (you ? "" : "s") + " up the " + getSimpleNounPhrase(item) + runics
				+ " on the " + (rackOrBookshelf ? "rack" : "bookshelf") + ".";
	}

	@Override
	public String plural(MKind mk) {
		switch (mk) {
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			final StringBuilder result = new StringBuilder();
			result.append("totems of " + presentTotemKind(mk.toTotemKind()));
			return result.toString();
		case CERBERUS:
			return "cerberuses";
		case CHAOS_DWARF_HANDGUNNER:
			return "chaos dwarf handgunners";
		case BOUNTY_HUNTRESS:
			return "bounty huntresses";
		case LICH:
			return "liches";
		case MASTER_OF_RATS:
			return "masters of rats";
		case MOTHER_OF_SPIDERS:
			return "mothers of spiders";
		case OGRE_ARTILLERYMAN:
			return "ogre artillerymen";
		case ORC_CROSSBOWMAN:
			return "orc crossbowmen";
		case SPIDER_EGG:
			return "spiders eggs";
		case PINK_ARCHER:
		case BLACK_DRAGON:
		case BLUE_BABY_DRAGON:
		case BLUE_DRAGON:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case WHITE_GHOST:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case GOLD_DRAGON:
		case GREEN_BABY_DRAGON:
		case GREEN_DRAGON:
		case KNIGHT:
		case BLUE_KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case MOUNTAIN_TROLL:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case RED_DRAGON:
		case SKELETON:
		case TROLL:
		case UNICORN:
		case URUK_HAI:
		case BLACK_SPIDER:
		case GREEN_SPIDER:
		case PINK_SPIDER:
		case WHITE_SPIDER:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return presentMonsterKind(mk) + "s";
		}
		throw Exceptions.newUnmatchedISE(mk);
	}

	@Override
	public String poisonedToDeath() {
		return "poisoned to death";
	}

	@Override
	public String presentArmorActionKind(ArmorActionKind k) {
		switch (k) {
		case DROP:
			return "Drop";
		case EQUIP:
			return "Equip";
		case UNEQUIP:
			return "Unequip";
		}
		throw Utils.newUnmatchedISE(k);
	}

	@Override
	public String presentBombActionKind(BombActionKind bak) {
		switch (bak) {
		case ACTIVATE:
			return "Activate";
		case THROW:
			return "Throw";
		case DROP:
			return "Drop";
		}
		throw Exceptions.newUnmatchedISE(bak);
	}

	@Override
	public String presentEffectKind(EffectKind k, boolean pastPerfect) {
		switch (k) {
		case AIMING:
			return pastPerfect ? "aiming" : "aims";
		case BLOOD_LUST:
			return "blood lust";
		case DASH_COOLDOWN:
			return "dash";
		case FURY:
		case TOTEM_FURY:
			return "infuriated";
		case HATCHING:
			return "hatching";
		case LAYING_EGG:
			return pastPerfect ? "laying egg" : "egg laying";
		case MANY_COLORS:
			return "of many colors";
		case MONOCHROMATISM:
			return "colorblind";
		case NEGATED:
			return pastPerfect ? "negated" : "negation";
		case PARALYSIS:
			return pastPerfect ? "paralysed" : "paralysis";
		case ON_FIRE:
			return "burning";
		case PERMANENTLY_TELEPATHIC:
			return pastPerfect ? "permanently telepathic" : "permanent telepathy";
		case POISON_IMMUNE:
			return pastPerfect ? "poison immuned" : "poison immunity";
		case POISONED:
			return pastPerfect ? "poisoned" : "poison";
		case MASTER_OF_RATS_POISONOUS:
			return pastPerfect ? "poisonous" : "poison";
		case PROTECTION:
			return "protected";
		case RELOADING:
			return pastPerfect ? "reloading" : "reloads";
		case SPECIAL_ATTACK_COOLDOWN:
			return "special attack";
		case SLOWNESS:
			return pastPerfect ? "slowed down" : "slowness";
		case STONE_HEART:
			return "heart of stone";
		case TELEPATHY:
			return pastPerfect ? "telepathic" : "telepathy";
		case TOTEM_REGENERATION:
			return "regenerates";
		case TOTEM_SLOWNESS:
			return "slowed down";
		case TOTEM_HASTE:
			return "hasted";
		case TOTEM_TOUGHNESS:
			return "tough";
		}
		throw Utils.newUnmatchedISE(k);
	}

	@Override
	public String presentKeyItemActionKind(KeyActionKind a) {
		switch (a) {
		case DROP:
			return "Drop";
		}
		throw Exceptions.newUnmatchedISE(a);
	}

	@Override
	public String presentMonsterKind(MKind mkind) {
		return staticPresentMonsterKind(mkind);
	}

	@Override
	public <I extends ILevelIdentifier> String presentLevelIdentifier(I levelID) {
		if (levelID instanceof IntegerLevelIdentifier) {
			final IntegerLevelIdentifier intID = (IntegerLevelIdentifier) levelID;
			return intID.getDepth().toString();
		} else {
			Global.errLog(Tags.MESSAGES, "Unhandled " + ILevelIdentifier.class.getSimpleName() + ": " + levelID);
			return levelID.toString();
		}
	}

	@Override
	public String presentPotionActionKind(PotionActionKind pak) {
		switch (pak) {
		case DRINK:
			return "Drink";
		case THROW:
			return "Throw";
		case DROP:
			return "Drop";
		}
		throw Utils.newUnmatchedISE(pak);
	}

	@Override
	public String presentRingActionKind(RingActionKind k) {
		switch (k) {
		case DROP:
			return "Drop";
		case EQUIP:
			return "Equip";
		case UNEQUIP:
			return "Unequip";
		}
		throw Utils.newUnmatchedISE(k);
	}

	@Override
	public String presentRunicActionKind(RunicActionKind rak) {
		switch (rak) {
		case APPLY:
			return "Apply";
		case DROP:
			return "Drop";
		}
		throw Utils.newUnmatchedISE(rak);
	}

	@Override
	public String presentRunicKind(IRunic.RunicKind rkind) {
		switch (rkind) {
		case DRAGON_SLAYING:
			return "dragon slaying";
		case FORCE:
			return "force";
		case LIGHTNING:
			return "lightning";
		case ORC_N_GOBS_N_TROLLS_SLAYING:
			return "orc, gobs 'n trolls slaying";
		case PARALYSIS:
			return "paralysis";
		case POISON:
			return "poison";
		case QUIETUS:
			return "quietus";
		// case TROLL_SLAYING:
		// return "troll slaying";
		case UNDEAD_SLAYING:
			return "undead slaying";
		case VAMPIRISM:
			return "vampirism";
		case VANILLA:
			return "boost";
		}
		throw Utils.newUnmatchedISE(rkind);
	}

	@Override
	public String presentRunicKindForItem(IRunic.RunicKind rkind, ItemWithRunicKind iwr) {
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
				// TODO Is that correct ?
				return "boost";
			case SPELL:
				assert false;
				return "spell";
			case ARMOR:
			case SHIELD:
				return "defense";
			case WEAPON:
				return "attack";
			}
			throw Utils.newUnmatchedISE(iwr);
		}
		throw Utils.newUnmatchedISE(rkind);
	}

	@Override
	public String presentSpellActionKind(SpellActionKind a) {
		switch (a) {
		case CAST:
			return "Cast";
		case DROP:
			return "Drop";
		}
		throw Utils.newUnmatchedISE(a);
	}

	@Override
	public String presentSpellKind(SpellKind sk) {
		return en_presentSpellKind(sk);
	}

	@Override
	public String presentWeaponOrShieldActionKind(WeaponOrShieldActionKind wak, boolean weaponOrShield) {
		switch (wak) {
		case DROP:
			return "Drop";
		case UNEQUIP:
			return "Unequip";
		case WIELD:
			return weaponOrShield ? "Wield" : "Equip";
		}
		throw Utils.newUnmatchedISE(wak);
	}

	@Override
	public String protectionProtects(IAnimate wounded, int absorbed, boolean vanishes) {
		final StringBuilder result = new StringBuilder();
		if (wounded.isPlayer())
			result.append("Your ");
		else {
			result.append("The ");
			final String mk = presentMonsterKind(wounded.getMonsterKind());
			result.append(mk);
			result.append(mk.endsWith("s") ? "'" : "'s");
			result.append(" ");
		}
		result.append("protective haze absorbs some damage");
		if (vanishes)
			result.append(" and vanishes");
		result.append(".");
		return result.toString();
	}

	@Override
	public IColoredString<IColor> putRunicOfOn(IRunic.RunicKind runic) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		/*
		 * This, for example, generates: "Put force runic on:" with "force" being
		 * colored
		 */
		result.append("Put ", null); /* Use default color */
		result.append(presentRunicKind(runic), runic.getColor()); /* Use the runic's own color */
		if (!result.toString().endsWith("slaying"))
			/*
			 * To have a shorter sentence for 'dragon slaying'/'orc 'n gobs slaying', etc.
			 */
			result.append(" runic", null);
		result.append(" on:", null); /* Use default color */
		return result;
	}

	@Override
	public String quit() {
		return "Quit";
	}

	@Override
	public String quitWithoutSaving() {
		return "Quit without Saving";
	}

	@Override
	public String regenerates() {
		return "regenerates";
	}

	@Override
	public String resume() {
		return "Resume";
	}

	@Override
	public String saveAndQuit() {
		return "Save and Quit";
	}

	@Override
	public String sleeping() {
		return "sleeping";
	}

	@Override
	public String slitThroatOf(IAnimate attacker, IAnimate attacked) {
		final StringBuilder result = new StringBuilder();
		if (attacker.isPlayer())
			result.append("You slit");
		else {
			result.append("The ");
			result.append(presentMonsterKind(attacker.getMonsterKind()));
			result.append(" slits");
		}
		result.append(" ");
		if (attacked.isPlayer())
			result.append("your throat");
		else {
			result.append("the ");
			result.append(presentMonsterKind(attacked.getMonsterKind()));
			result.append("'s throat");
		}
		result.append("!");
		return result.toString();
	}

	@Override
	public String slowlyOpenTheChestAndFind(/* @Nullable */Item item) {
		if (item == null)
			return "You slowly open the chest and discover it is empty.";
		else {
			final String s = getSimpleNounPhrase(item);
			return "You slowly open the chest and find a" + (needN(s) ? "n " : " ") + s + ".";
		}
	}

	@Override
	public String someArmorKind(int level, Armor.ArmorKind akind) {
		final StringBuilder result = new StringBuilder();
		result.append("A");
		final String end = en_presentArmorKind(akind);
		if (level == 0) {
			if (needN(end))
				result.append('n');
			result.append(' ');
		} else {
			result.append(" ");
			result.append(level < 0 ? '-' : '+');
			result.append(Math.abs(level));
			result.append(' ');
		}
		result.append(end);
		return result.toString();
	}

	@Override
	public String someBombKind(BombKind bk) {
		final StringBuilder result = new StringBuilder();
		result.append("A");
		final String end = en_presentBombKind(bk);
		if (needN(end))
			result.append('n');
		result.append(' ');
		result.append(end);
		result.append(" bomb");
		return result.toString();
	}

	@Override
	public String someMiscItem(MiscItem mi) {
		final MiscItemKind k = mi.getMiscItemKind();
		switch (k) {
		case KEY:
			final Key<? extends ILevelIdentifier> key = (Key<?>) mi;
			return "A key from level " + presentLevelIdentifier(key.getLevel());
		}
		throw Exceptions.newUnmatchedISE(k);
	}

	@Override
	public String someoneSteppedOnGrass(boolean high, int level) {
		if (level == 0)
			return "Did someone step on this patch of grass earlier?";
		else if (level == 1)
			return "Someone stepped on this patch of grass earlier.";
		else if (level == 2)
			return "You step on trampled grass.";
		else {
			/* Should not happen */
			Global.errLog(Tags.INFOS, "Unexpected state in " + getClass().getSimpleName() + ".someoneSteppedOnGrass");
			return null;
		}
	}

	@Override
	public String someRingKind(int level, RingKind k) {
		final StringBuilder result = new StringBuilder();
		result.append("A");
		final String end = en_presentRingKind(k);
		if (level == 0) {
			if (needN(end))
				result.append('n');
			result.append(' ');
		} else {
			result.append(" ");
			result.append(level < 0 ? '-' : '+');
			result.append(Math.abs(level));
			result.append(' ');
		}
		result.append(end);
		result.append(" ring");
		return result.toString();
	}

	@Override
	public String someRunic(int howMany, IRunic.RunicKind kind) {
		final StringBuilder buf = new StringBuilder();
		if (howMany == 1)
			buf.append('A');
		else
			buf.append(howMany);
		final String s = presentRunicKind(kind);
		if (1 == howMany && needN(s))
			buf.append('n');
		buf.append(' ');
		buf.append(s);
		buf.append(" runic");
		if (1 < howMany)
			buf.append("s");
		return buf.toString();
	}

	@Override
	public String someShieldKind(int level, ShieldKind k) {
		final StringBuilder result = new StringBuilder();
		result.append("A");
		final String end = en_presentShieldKind(k);
		if (level == 0) {
			if (needN(end))
				result.append('n');
			result.append(' ');
		} else {
			result.append(" ");
			result.append(level < 0 ? '-' : '+');
			result.append(Math.abs(level));
			result.append(' ');
		}
		result.append(end);
		return result.toString();
	}

	@Override
	public IColoredString<IColor> someSpellKind(/* @Nullable */ SpellKind sk, int level, boolean colorSpell) {
		final IColoredString<IColor> buf = IColoredString.Impl.create();
		final String kind = en_presentSpellKind(sk);
		buf.append('A');
		if (0 == level && needN(kind))
			buf.append('n');
		buf.append(' ');
		if (0 != level) {
			buf.append(level < 0 ? '-' : '+');
			buf.appendInt(Math.abs(level), null);
			buf.append(' ');
		}
		buf.append(kind, colorSpell ? (sk == null ? Colors.WHITE : sk.getIColor(SpellColorClient.TEXT)) : null);
		buf.append(" spell");
		return buf;
	}

	@Override
	public String someWeaponKind(int enchantLevel, Weapon.WeaponKind wkind) {
		final StringBuilder result = new StringBuilder();
		result.append("A");
		final String end = en_presentWeaponKind(wkind);
		if (enchantLevel == 0) {
			if (needN(end))
				result.append('n');
			result.append(' ');
		} else {
			result.append(" ");
			result.append(enchantLevel < 0 ? '-' : '+');
			result.append(Math.abs(enchantLevel));
			result.append(' ');
		}
		result.append(end);
		return result.toString();
	}

	@Override
	public String theBarrelBlowsUp() {
		return "The barrel blows up!";
	}

	@Override
	public String theBombOrBarrelGoesBOOM(BombOrBarrel b) {
		final BombKind bk = b.getBombKind();
		switch (bk) {
		case DYNAMITE:
			return "KABOOM! The dynamite bomb explodes!";
		case PARALYSIS:
		case POISON:
			return "With a " + colorOf(bk.getRunicKind(), true) + " smoke, the " + getSimpleBoBNounPhrase(b)
					+ " explodes!";
		}
		throw Utils.newUnmatchedISE(bk);
	}

	@Override
	public String theBookshelfIsEmpty() {
		return "The bookshelf is empty. Who knows which arcane books it used to hold in the past ?";
	}

	@Override
	public String theChestIsEmpty() {
		return "The chest is empty.";
	}

	@Override
	public String theChestIsOpenedAlready() {
		return "The chest is already opened.";
	}

	@Override
	public String theDoorTeleportsInABlueHaze(boolean disappearance) {
		final StringBuilder builder = new StringBuilder();
		builder.append("With a blue smoke, ");
		builder.append(disappearance ? "the" : "a");
		builder.append(" door ");
		builder.append(disappearance ? "vanishes" : "appears");
		builder.append(".");
		return builder.toString();
	}

	@Override
	public String theDynamiteBlowsUp(boolean bombOrBarrel, DestroyKind what) {
		final String desc = bombOrBarrel ? "bomb" : "barrel";
		switch (what) {
		case BENCH:
		case DOOR:
		case TOMB:
			final StringBuilder result = new StringBuilder();
			result.append("The dynamite ");
			result.append(desc);
			result.append(" blows up the ");
			switch (what) {
			case BENCH:
				result.append("bench");
				break;
			case DOOR:
				result.append("door");
				break;
			case TOMB:
				result.append("tomb");
				break;
			case WALL:
				assert false;
				break;
			}
			result.append("!");
			return result.toString();
		case WALL:
			return "The wall is demolished by the dynamite " + desc + "'s explosion!";
		}
		throw Utils.newUnmatchedISE(what);
	}

	@Override
	public String theDynamitesBlowKills(IAnimate killed) {
		if (killed.isPlayer())
			return "The dynamite bomb's explosion kills you…";
		else
			return "The " + presentMonsterKind(killed.getMonsterKind())
					+ " is killed by the dynamite bomb's explosion!";
	}

	@Override
	public String theEggHatchesAndAFooAppears(IAnimate appears) {
		final StringBuilder result = new StringBuilder();
		result.append("The egg hatches and ");
		if (appears.isPlayer())
			result.append("you appear");
		else {
			result.append(aMonsterKind(false, appears.getMonsterKind()));
			result.append(" appears");
		}
		result.append("!");
		return result.toString();
	}

	@Override
	public String theFloorIsCoveredWithLuxuousCarpets() {
		return "The floor is covered in luxurious carpets.";
	}

	@Override
	public String theFooAuraFades(IAnimate animate) {
		final StringBuilder result = new StringBuilder();
		if (animate.isPlayer())
			result.append("Your");
		else {
			result.append("The ");
			result.append(presentMonsterKind(animate.getMonsterKind()));
			result.append("'s");
		}
		result.append(" colorful aura fades away.");
		return result.toString();
	}

	@Override
	public String theFooBecomesOfManyColors(IAnimate ae, boolean hadAlready, boolean drinkOrSpill) {
		final StringBuilder result = new StringBuilder();
		if (ae.isPlayer()) {
			result.append("As ");
			result.append(drinkOrSpill ? "you drink the potion of" : "the potion of");
			result.append(" ");
			result.append(en_presentPotion(Potion.MANY_COLORS));
			if (!drinkOrSpill)
				result.append(" pours over you");
			result.append(", you start feeling every bit of magic in the air.");
		} else {
			result.append("The ");
			result.append(presentMonsterKind(ae.getMonsterKind()));
			result.append(" suddenly start looking smarter.");
		}
		return result.toString();
	}

	@Override
	public String theFooDiesOfPoisoning(IAnimate ae) {
		if (ae.isPlayer())
			return "You die of poisoning…";
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			result.append(presentMonsterKind(ae.getMonsterKind()));
			result.append(" dies of poisoning.");
			return result.toString();
		}
	}

	@Override
	public String theFooDrinksThePoisonImmunityPotion(IAnimate drinker, boolean drinkOrSpill, boolean poisonWearsOut) {
		final StringBuilder result = new StringBuilder();
		final MKind mk = drinker.getMonsterKind();
		if (drinker.isPlayer()) {
			if (drinkOrSpill) {
				result.append("You drink the ");
				result.append(en_presentPotion(Potion.POISON_IMMUNITY));
				result.append(" potion and");
			} else {
				result.append("As the ");
				result.append(en_presentPotion(Potion.POISON_IMMUNITY));
				result.append(" potion pour over you, you");
			}
			result.append(" feel ");
			if (poisonWearsOut)
				result.append("that the poison in your veins wears out.");
			else
				result.append("immune to poisoning.");
		} else {
			if (drinkOrSpill) {
				result.append("The ");
				result.append(presentMonsterKind(mk));
				result.append(" drinks the ");
				result.append(en_presentPotion(Potion.POISON_IMMUNITY));
				result.append(" potion");
			} else {
				result.append("The ");
				result.append(en_presentPotion(Potion.POISON_IMMUNITY));
				result.append(" potion pours over the ");
				result.append(presentMonsterKind(mk));
			}
			if (poisonWearsOut) {
				result.append(" and ");
				result.append(toSubjectPronoun(mk, false));
				result.append(" starts looking better");
			}
			result.append(".");
		}
		return result.toString();
	}

	@Override
	public String theFooDrinksTheStoneHeartPotion(IAnimate ae, boolean drinkOrSpill) {
		final StringBuilder result = new StringBuilder();
		if (ae.isPlayer()) {
			result.append("As ");
			result.append(drinkOrSpill ? "you drink the" : "the potion of");
			result.append(" ");
			result.append(en_presentPotion(Potion.STONE_HEART));
			result.append(" ");
			result.append(drinkOrSpill ? "potion" : "pours over you");
			result.append(", you feel as if little crumbs of rocks were gathering in your veins and blood.");
		} else {
			result.append("The ");
			result.append(presentMonsterKind(ae.getMonsterKind()));
			result.append("'s eyes start looking slightly greyish.");
		}
		return result.toString();
	}

	@Override
	public String theFooExplodesUponDying(IAnimate foo) {
		final StringBuilder result = new StringBuilder();
		if (foo.isPlayer())
			result.append("You explode!");
		else {
			result.append("Upon dying, the ");
			result.append(presentMonsterKind(foo.getMonsterKind()));
			result.append(" explodes!");
		}
		return result.toString();
	}

	@Override
	public String theFooGrimacesAsHeCastsQuietus(IAnimate attacker) {
		final StringBuilder result = new StringBuilder();
		if (attacker.isPlayer())
			result.append("You wince in pain as you feel quietus' feedback");
		else {
			result.append("The ");
			result.append(presentMonsterKind(attacker.getMonsterKind()));
			result.append(" winces in pain");
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String theFooGrimacesAsHeHitsTheDefenseOfBlah(IAnimate attacker, boolean armorOrShield, IAnimate attacked) {
		final StringBuilder result = new StringBuilder();
		if (attacker.isPlayer()) {
			result.append("You wince in pain as you land a blow on ");
		} else {
			result.append("The ");
			final MKind mk = attacker.getMonsterKind();
			result.append(presentMonsterKind(mk));
			result.append(" winces in pain as ");
			result.append(toSubjectPronoun(mk, false));
			result.append(" lands a blow on ");
		}
		final String blocker = armorOrShield ? "armor" : "shield";
		if (attacked.isPlayer()) {
			result.append("your " + blocker);
		} else {
			result.append("the ");
			final String mkind = presentMonsterKind(attacked.getMonsterKind());
			result.append(mkind);
			result.append("'");
			if (!endsWithS(mkind))
				result.append('s');
			result.append(" " + blocker);
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String theFooHitsTheAmorPieceOfAndGetsParalysed(IAnimate ae, IAnimate defender, boolean armorOrShield) {
		final StringBuilder result = new StringBuilder();
		if (ae.isPlayer()) {
			result.append("You hit ");
		} else {
			result.append("The ");
			result.append(presentMonsterKind(ae.getMonsterKind()));
			result.append(" hits ");
		}
		final String item = armorOrShield ? "armor" : "shield";
		if (defender.isPlayer())
			result.append("your " + item + " and is paralyzed!");
		else {
			result.append("the ");
			final String mkind = presentMonsterKind(defender.getMonsterKind());
			result.append(mkind);
			result.append(endsWithS(mkind) ? "'" : "'s");
			result.append(" ");
			result.append(item);
			result.append(" and is paralyzed!");
		}
		return result.toString();
	}

	@Override
	public String theFooIsAtFullHealthAlready(IAnimate foo) {
		final StringBuilder result = new StringBuilder();
		if (foo.isPlayer())
			result.append("You are");
		else {
			result.append("The ");
			result.append(presentMonsterKind(foo.getMonsterKind()));
			result.append(" is");
		}
		result.append(" in perfect health already.");
		return result.toString();
	}

	@Override
	public String theFooIsCoveredWithPoisonLiquid(IAnimate foo) {
		final StringBuilder result = new StringBuilder();
		if (foo.isPlayer())
			result.append("You are");
		else {
			result.append("The ");
			result.append(presentMonsterKind(foo.getMonsterKind()));
			result.append(" is");
		}
		result.append(" covered with poisonous liquid");
		result.append(foo.isPlayer() ? "!" : ".");
		return result.toString();
	}

	@Override
	public String theFooIsKilledByTheNegationPotion(IAnimate animate, boolean drinkOrSpill) {
		if (animate.isPlayer()) {
			if (drinkOrSpill)
				return "You drink the negation potion and dies…";
			else
				return "As the negation potion flask explodes, you are covered in its liquid; and dies…";
		} else {
			final StringBuilder result = new StringBuilder();
			final MKind mk = animate.getMonsterKind();
			if (drinkOrSpill) {
				result.append("The ");
				result.append(presentMonsterKind(mk));
				result.append(" drinks a negation potion and dies.");
			} else {
				result.append("As the negation potion flask explodes, the ");
				result.append(presentMonsterKind(mk));
				result.append(" is covered in its liquid and vanishes.");
			}
			return result.toString();
		}
	}

	@Override
	public String theFooIsParalysed(IAnimate ae) {
		if (ae.isPlayer())
			return "You're paralyzed!";
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			result.append(presentMonsterKind(ae.getMonsterKind()));
			result.append(" is paralyzed!");
			return result.toString();
		}
	}

	@Override
	public String theFooIsSlowedDownAsAPurpleHaze(IAnimate affected) {
		if (affected.isPlayer())
			return "You feel that your entire body becomes slower as a purple haze coalesces around you.";
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			final MKind mkind = affected.getMonsterKind();
			result.append(presentMonsterKind(mkind));
			result.append(" gets slowed down as a purple haze coalesces around ");
			result.append(toComplementPronoun(getGender(mkind)));
			result.append(".");
			return result.toString();
		}
	}

	@Override
	public String theFooIsUnaffectedByTheProjectile(IAnimate hit, ProjectileSpellKind psk) {
		final StringBuilder result = new StringBuilder();
		if (hit.isPlayer())
			result.append("You are");
		else
			result.append("The " + presentMonsterKind(hit.getMonsterKind()) + " is");
		result.append(" unaffected by ");
		if (psk == null) {
			result.append("the dragon's breath");
		} else {
			switch (psk) {
			case DRAGON_SLAYING:
				result.append("the " + presentRunicKind(RunicKind.DRAGON_SLAYING) + " projectile");
				break;
			case FIREBOLT:
				result.append("the firebolt");
				break;
			case ORC_N_GOBS_N_TROLLS_SLAYING:
				result.append("the " + presentRunicKind(RunicKind.ORC_N_GOBS_N_TROLLS_SLAYING) + " projectile");
				break;
			case UNDEAD_SLAYING:
				result.append("the " + presentRunicKind(RunicKind.UNDEAD_SLAYING) + " projectile");
				break;
			}
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String theFooLooksHealthier(IAnimate animate, Boolean lifeOrHealth, boolean woundsClose) {
		if (animate.isPlayer())
			return "You feel better" + (woundsClose ? " as your wounds heal" : "") + ".";
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			result.append(presentMonsterKind(animate.getMonsterKind()));
			if (lifeOrHealth == null)
				/* Health spell */
				result.append(" looks");
			else {
				/* Life or health option */
				result.append(" drinks a potion and suddenly looks ");
				if (lifeOrHealth.booleanValue())
					result.append("much");
			}
			result.append(" healthier");
			result.append(".");
			return result.toString();
		}
	}

	@Override
	public String theFooLooksSick(IAnimate ae) {
		if (ae.isPlayer())
			return "You feel sick.";
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			result.append(presentMonsterKind(ae.getMonsterKind()));
			result.append(" looks sick.");
			return result.toString();
		}
	}

	@Override
	public String theFooMissesItsSpecialAttack(IAnimate a, Weapon w) {
		final StringBuilder result = new StringBuilder();
		final boolean player = a.isPlayer();
		if (a.isPlayer())
			result.append("You miss your");
		else {
			result.append("The ");
			result.append(presentMonsterKind(a.getMonsterKind()));
			result.append(" misses its");
		}
		result.append(" ");
		result.append(en_presentWeaponKind(w.getWeaponKind()));
		result.append("'s special attack and hence ");
		result.append(player ? "do" : "does");
		result.append(" not hit at all.");
		return result.toString();
	}

	@Override
	public String theFooOpensTheLockedDoorWithAKey(IAnimate element) {
		final StringBuilder result = new StringBuilder();
		if (element.isPlayer())
			result.append("You insert the key into the lock... and the door opens.");
		else {
			result.append("The ");
			presentMonsterKind(element.getMonsterKind());
			result.append(" opens the door with a key.");
		}
		return result.toString();
	}

	@Override
	public String theFooSeemsToHaveForgottenSomething(IAnimate animate) {
		if (animate.isPlayer())
			return "You had something in mind, but you can't remember what it was…";
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			result.append(presentMonsterKind(animate.getMonsterKind()));
			result.append(" seems disoriented for a second.");
			return result.toString();
		}
	}

	@Override
	public String theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(IAnimate hit, ProjectileSpellKind psk,
			boolean dies) {
		final StringBuilder result = new StringBuilder();
		if (dies) {
			if (hit.isPlayer())
				result.append("You are");
			else {
				result.append("The ");
				result.append(presentMonsterKind(hit.getMonsterKind()));
				result.append(" is");
			}
			result.append(" reduced to ashes as ");
			if (hit.isPlayer())
				result.append("you are");
			else {
				switch (getGender(hit.getMonsterKind())) {
				case FEMALE:
					result.append("she");
					break;
				case MALE:
					result.append("he");
					break;
				case NEUTRAL:
					result.append("it");
					break;
				}
				result.append(" is");
			}
			result.append(" ");
			if (psk == null) {
				/* Dragon breath */
				result.append("engulfed in a cone of burning fire");
			} else {
				switch (psk) {
				case FIREBOLT:
					result.append("hit by the firebolt");
					break;
				case DRAGON_SLAYING:
				case ORC_N_GOBS_N_TROLLS_SLAYING:
				case UNDEAD_SLAYING:
					result.append("hit by the magic projectile");
					break;
				}
			}
		} else {
			if (hit.isPlayer())
				result.append("Your skin");
			else {
				result.append("The ");
				result.append(presentMonsterKind(hit.getMonsterKind()));
				result.append("'s skin");
			}
			result.append(" burns as ");
			if (hit.isPlayer())
				result.append("you're hit");
			else {
				switch (getGender(hit.getMonsterKind())) {
				case FEMALE:
					result.append("she");
					break;
				case MALE:
					result.append("he");
					break;
				case NEUTRAL:
					result.append("it");
					break;
				}
				result.append(" is hit");
			}
			result.append(" by ");
			if (psk == null)
				/* Dragon breath */
				result.append("a cone of burning fire");
			else {
				switch (psk) {
				case FIREBOLT:
					result.append("the firebolt");
					break;
				case DRAGON_SLAYING:
				case ORC_N_GOBS_N_TROLLS_SLAYING:
				case UNDEAD_SLAYING:
					result.append("the magic projectile");
					break;
				}
			}
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String theFooSpellsAreDrained(IAnimate animate) {
		final StringBuilder result = new StringBuilder();
		result.append(animate.isPlayer() ? "Your" : "The " + presentMonsterKind(animate.getMonsterKind()) + "'s");
		result.append(" spells are drained.");
		return result.toString();
	}

	@Override
	public String theFooTeleportsInABlueHaze(IAnimate animate, boolean disappearance, boolean disappearanceWasVisible) {
		final StringBuilder result = new StringBuilder();
		final boolean player = animate.isPlayer();
		if (disappearance) {
			if (player)
				result.append("You are");
			else
				result.append("The " + presentMonsterKind(animate.getMonsterKind()) + " is");
			result.append(" enveloped in a blue haze and suddenly vanish");
			if (!player)
				result.append("es");
		} else {
			if (disappearanceWasVisible) {
				result.append("… and ");
				if (player)
					result.append("you reappear");
				else
					result.append("reappears");
				result.append(" in the middle of a fading blue mist");
			} else {
				result.append(player ? "You appear" : "The " + presentMonsterKind(animate.getMonsterKind()));
				result.append(" appears out of a fading blue mist");
			}
		}
		result.append("!");
		return result.toString();
	}

	@Override
	public String theFooUsesChessKnightMove(IAnimate mover) {
		if (mover.isPlayer())
			return "You move amazingly fast.";
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			result.append(presentMonsterKind(mover.getMonsterKind()));
			result.append(" moves amazingly fast.");
			return result.toString();
		}
	}

	@Override
	public String theFooUsesJump(IAnimate jumper, /* @Nullable */ IAnimate jumpedAbove) {
		final StringBuilder result = new StringBuilder();
		if (jumper.isPlayer())
			result.append("You jump");
		else
			result.append("The " + presentMonsterKind(jumper.getMonsterKind()) + " jumps");
		if (jumpedAbove != null) {
			result.append(" above ");
			if (jumpedAbove.isPlayer()) {
				result.append(jumper.isPlayer() ? "the other player" : "you");
			} else
				result.append("the " + presentMonsterKind(jumpedAbove.getMonsterKind()));
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String theGhostWandersSilently() {
		return "A soft breeze passes by, as you see a ghost silently wandering.";
	}

	@Override
	public String theNinjaUnravelsHisHidingCloak(IAnimate ae) {
		return "The " + presentMonsterKind(ae.getMonsterKind()) + " unravels his hiding cloak!";
	}

	@Override
	public String thePotionHasNoEffect(Potion pk, IAnimate target) {
		final StringBuilder result = new StringBuilder();
		result.append("The ");
		result.append(en_presentPotion(pk));
		result.append(" potion has no effect on ");
		if (target.isPlayer())
			result.append("you");
		else {
			result.append("the ");
			result.append(presentMonsterKind(target.getMonsterKind()));
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String thePotionLiquidSplahesTheWhat(Potion potion, Wetable wet, boolean splashOrDrip) {
		final StringBuilder result = new StringBuilder();
		result.append("The ");
		result.append(en_presentPotion(potion));
		result.append(" ");
		result.append("potion ");
		result.append(splashOrDrip ? "contents" : "liquid");
		result.append(" ");
		result.append(splashOrDrip ? "splashes" : "slowly drips on");
		switch (wet.getWetKind()) {
		case STATUE:
			final Statue statue = (Statue) wet;
			result.append(" the ");
			result.append(presentMonsterKind(statue.getMKind()));
			result.append("'s statue");
			break;
		case TEXT_NOTE:
			result.append(" the parchment");
			break;
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String thePotionsFlaskUselessBreaksOn(Potion pk, EnumSet<IMapCell.MapCellKind> spiltOn) {
		final StringBuilder result = new StringBuilder();
		result.append("The ");
		result.append(en_presentPotion(pk));
		result.append(" potion liquid uselessly spills on ");
		int dones = 0;
		final Iterator<MapCellKind> it = spiltOn.iterator();
		while (it.hasNext()) {
			final MapCellKind mck = it.next();
			if (0 < dones) {
				result.append(", ");
				if (!it.hasNext() && 2 < spiltOn.size())
					result.append("and ");
			}
			dones++;
			switch (mck) {
			case CHASM:
				result.append("the pit");
				continue;
			case FLOOR:
				result.append("the floor");
				continue;
			case WALL:
				result.append("walls");
				continue;
			}
			throw Exceptions.newUnmatchedISE(mck);
		}
		return result.toString();
	}

	@Override
	public String thePotionSpillsOnTheFoo(IAnimate animate, Potion pk) {
		final StringBuilder result = new StringBuilder();
		result.append("As the ");
		result.append(en_presentPotion(pk));
		result.append(" flask breaks, ");
		if (animate.isPlayer())
			result.append("you are");
		else {
			result.append("the ");
			result.append(presentMonsterKind(animate.getMonsterKind()));
			result.append(" is");
		}
		result.append(" covered in liquid!");
		return result.toString();
	}

	@Override
	public String theSpellHasNoEffect(IAnimate caster, SpellKind k) {
		final StringBuilder result = new StringBuilder();
		if (caster.isPlayer())
			result.append("Your spell");
		else {
			result.append("The ");
			result.append(presentMonsterKind(caster.getMonsterKind()));
			result.append("'s spell");
		}
		result.append(" of ");
		result.append(en_presentSpellKind(k));
		result.append(" has no effect.");
		return result.toString();
	}

	@Override
	public String theThingTeleportsInABlueHaze(boolean disappearance, Movable m) {
		final StringBuilder builder = new StringBuilder();
		builder.append("With a blue smoke, ");
		builder.append(disappearance ? "the" : "a");
		builder.append(" ");
		switch (m.getMovableKind()) {
		case ANIMATE:
			assert false;
			return "";
		case BARREL:
			final BarrelNCoord bnc = ((BarrelNCoord) m);
			builder.append(en_presentBarrelKind(bnc.bk));
			builder.append(" barrel");
			break;
		case ITEM:
			final ItemNCoord inc = ((ItemNCoord) m);
			builder.append(getSimpleNounPhrase(inc.item));
			break;
		}
		builder.append(" ");
		builder.append(disappearance ? "vanishes" : "appears");
		builder.append(".");
		return builder.toString();
	}

	@Override
	public String theWallCrumblesToDustAndAFooAppears(IAnimate appears) {
		final StringBuilder result = new StringBuilder();
		result.append("A wall crumbles and ");
		result.append(aMonsterKind(false, appears.getMonsterKind()));
		result.append(" surfaces from the dust.");
		return result.toString();
	}

	@Override
	public String theWallTeleportsInABlueHaze(boolean disappearance, WallKind k) {
		final StringBuilder builder = new StringBuilder();
		builder.append("With a blue smoke, ");
		builder.append(disappearance ? "the" : "a");
		String toAdd = "";
		switch (k) {
		case ALTAR:
			toAdd = "altar";
			break;
		case BOOKSHELF:
			toAdd = "bookshelf";
			break;
		case CHEST:
			toAdd = "chest";
			break;
		case FORGE:
			toAdd = "forge";
			break;
		case ITEM_ON_RACK:
			toAdd = "rack";
			break;
		case STAIR:
			toAdd = "stair";
			break;
		case STATUE:
			toAdd = "statue";
			break;
		case TEXT_NOTE:
			toAdd = "parchment";
			break;
		case TORCH:
			toAdd = "torch";
			break;
		case VANILLA:
			toAdd = "wall";
			break;
		}
		if (needN(toAdd) && !disappearance)
			builder.append('n');
		builder.append(" ");
		builder.append(toAdd);
		builder.append(" ");
		builder.append(disappearance ? "vanishes" : "appears");
		builder.append(".");
		return builder.toString();
	}

	@Override
	public String theWhatBurns(Burnable b) {
		switch (b.getBurntKind()) {
		case DOOR:
			return "The door burns down.";
		case ITEM:
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			result.append(getSimpleNounPhrase((Item) b));
			result.append(" burns down!");
			return result.toString();
		case TEXT_NOTE:
			return "The parchment burns.";
		}
		throw Exceptions.newUnmatchedISE(b.getBurntKind());
	}

	@Override
	public String theWhatFallsIntoTheChasm(Movable addable, boolean swoop) {
		final StringBuilder result = new StringBuilder();
		switch (addable.getMovableKind()) {
		case ANIMATE:
			final IAnimate animate = (IAnimate) addable;
			if (animate.isPlayer())
				result.append("You fall");
			else {
				result.append("The " + presentMonsterKind(animate.getMonsterKind()));
				result.append(" ");
				result.append(swoop ? "swoops" : "falls");
			}
			break;
		case ITEM:
			result.append("The ");
			final ItemNCoord inc = (ItemNCoord) addable;
			result.append(en_presentItemKind(inc.item));
			result.append(" falls");
			break;
		case BARREL:
			result.append("The ");
			final BarrelNCoord bnc = (BarrelNCoord) addable;
			switch (bnc.bk) {
			case DYNAMITE:
			case PARALYSIS:
			case POISON:
				result.append(en_presentBarrelKind(bnc.bk));
				result.append(" ");
				break;
			case VANILLA:
				break;
			}
			result.append("barrel falls");
		}
		result.append(" in the dark pit!");
		return result.toString();
	}

	@Override
	public IColoredString<IColor> toSaveKeyStrokesYouMayUse(IColor shortcutColor, ShortcutSuggestionKind action,
			String[] shortcuts) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		result.append("To save keystrokes, you can use ", null);
		for (int i = 0; i < shortcuts.length; i++) {
			result.append(shortcuts[i], shortcutColor);
			if (i < shortcuts.length - 1)
				result.append(" or ");
		}
		result.append(" to ", null);
		switch (action) {
		case CAST:
			if (0 < shortcuts.length && Character.isDigit(shortcuts[0].charAt(shortcuts[0].length() - 1)))
				/* Dirty */
				result.append("cast this spell", null);
			else
				result.append("cast spells", null);
			break;
		case DROP:
			result.append("drop items", null);
			break;
		case QUAFF:
			result.append("quaff potions", null);
			break;
		case THROW:
			result.append("throw potions", null);
			break;
		case DESCRIBE:
			result.append("enter description mode", null);
			break;
		}
		result.append(".", null);
		return result;
	}

	@Override
	public String toughnessProtectsYou(int reduction, int howManyRings, boolean totem) {
		assert 0 < reduction && (1 <= howManyRings || totem);
		final StringBuilder result = new StringBuilder();
		if (1 <= howManyRings && totem) {
			/* Both a ring and a totem protecting */
			result.append("You feel that your ring");
			if (1 < howManyRings)
				result.append("s");
			result.append(" of toughness and the nearby totem of toughness absorb");
		} else {
			if (1 <= howManyRings) {
				/* Rings */
				assert !totem;
				result.append("Your ring");
				if (reduction == 1 || howManyRings == 1) {
					result.append(" of toughness absorbs");
				} else {
					result.append("s of toughness absorb");
				}
			} else {
				assert totem;
				result.append("You feel that the nearby totem of toughness absorbs");
			}
		}
		result.append(" some of the damage.");
		return result.toString();
	}

	@Override
	public String transmute() {
		return "Transmute";
	}

	@Override
	public <T> IColoredString<T> transmuteInto(HColorCenter<T> hcc, RunicKind rk) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append("Transmute ", null);
		final T c = hcc.get(rk.getColor());
		result.append(presentRunicKind(rk), null);
		result.append(" runic (", null);
		result.append(Constants.RUNIC, c);
		result.append(") into:", null);
		return result;
	}

	@Override
	public String twoHanded() {
		return "two-handed";
	}

	@Override
	public String unequip() {
		return "Unequip:";
	}

	@Override
	public String waitingForAchievements(int remainingTime) {
		return "Loading achievements… " + remainingTime + "s";
	}

	@Override
	public String waitingForHighScores(int remainingTime) {
		return "Loading high scores… " + remainingTime + "s";
	}

	@Override
	public String wakesUp(IAnimate ae) {
		if (ae.isPlayer())
			return ae.getName() + " wakes up.";
		else
			return "The " + presentMonsterKind(ae.getMonsterKind()) + " wakes up.";
	}

	@Override
	public String wavesHisHands(IAnimate caster) {
		return wavesHisHands(caster, true).toString();
	}

	@Override
	public String wavesHisHandsAndAFooAppear(/* @Nullable */ IAnimate caster, /* @Nullable */ MKind appear) {
		assert !(caster == null && appear == null);
		final StringBuilder result;
		if (caster == null) {
			result = new StringBuilder();
			result.append("A ");
		} else {
			final boolean finalDot = appear == null;
			result = wavesHisHands(caster, finalDot);
			if (!finalDot)
				result.append(" and a ");
		}
		if (appear != null) {
			result.append(presentMonsterKind(appear));
			result.append(" appears!");
		}
		return result.toString();
	}

	@Override
	public String wavesHisHandsAndAFooBloodLustGetsDecupled(/* @Nullable */ IAnimate caster,
			/* @Nullable */ IAnimate target) {
		if (caster == null && target == null) {
			assert false;
			return "";
		}

		final StringBuilder result;
		if (caster == null)
			result = new StringBuilder();
		else {
			final boolean finalDot = target == null;
			result = wavesHisHands(caster, finalDot);
			if (finalDot)
				return result.toString();
			result.append(" and ");
		}
		final boolean capitalizeFirst = result.length() == 0;
		if (target.isPlayer())
			result.append(capitalizeFirst("your", capitalizeFirst));
		else if (caster == target)
			result.append(capitalizeFirst(toPossessive(getGender(target.getMonsterKind())), capitalizeFirst));
		else {
			result.append(capitalizeFirst("the ", capitalizeFirst));
			result.append(presentMonsterKind(target.getMonsterKind()));
			result.append("'s");
		}
		result.append(" blood lust looks decupled.");
		return result.toString();
	}

	@Override
	public String wavesHisHandsAndAProtectiveHazeCoalesesAround(IAnimate caster, IAnimate target) {
		assert !(caster == null && target == null);
		final StringBuilder result;
		if (caster == null) {
			result = new StringBuilder();
			result.append("A ");
		} else {
			final boolean finalDot = target == null;
			result = wavesHisHands(caster, finalDot);
			if (finalDot)
				return result.toString();
			result.append(" and a ");
		}
		assert target != null;
		result.append("protective haze coalesces around ");
		if (target.isPlayer())
			result.append("you");
		else if (caster == target)
			result.append(toPossessive(getGender(target.getMonsterKind())));
		else {
			result.append("the ");
			result.append(presentMonsterKind(target.getMonsterKind()));
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String wavesHisHandsAndCastsMagicDrainOn(/* @Nullable */ IAnimate caster, /* @Nullable */ IAnimate target,
			int drained) {
		if (caster == null && target == null) {
			assert false;
			return "";
		}

		final StringBuilder result;
		if (caster == null) {
			assert 0 < drained;
			result = new StringBuilder();
		} else {
			final boolean finalDot = target == null || drained == 0;
			result = wavesHisHands(caster, finalDot);
			if (finalDot)
				return result.toString();
			result.append(" and ");
		}
		final boolean capitalizeFirst = result.length() == 0;
		if (target.isPlayer())
			result.append(capitalizeFirst("your", capitalizeFirst));
		else if (caster == target)
			result.append(capitalizeFirst(toPossessive(getGender(target.getMonsterKind())), capitalizeFirst));
		else {
			result.append(capitalizeFirst("the ", capitalizeFirst));
			result.append(presentMonsterKind(target.getMonsterKind()));
			result.append("'s");
		}
		result.append(" spells are drained.");
		return result.toString();
	}

	@Override
	public String wavesHisHandsButProtectionFails(/* @Nullable */ IAnimate caster, /* @Nullable */ IAnimate target) {
		assert !(caster == null && target == null);
		final StringBuilder result;
		if (caster == null) {
			result = new StringBuilder();
			result.append("The air around ");
			if (target.isPlayer())
				result.append("you");
			else {
				result.append("the ");
				result.append(presentMonsterKind(target.getMonsterKind()));
			}
			result.append(" is saturated with protection magic.");
		} else {
			final boolean finalDot = target == null;
			result = wavesHisHands(caster, finalDot);
			if (finalDot)
				return result.toString();
			assert target != null;
			result.append(", but nothing happens as the air around ");
			if (target.isPlayer())
				result.append("you");
			else {
				if (target == caster)
					result.append(toComplementPronoun(getGender(target.getMonsterKind())));
				else
					result.append("the " + presentMonsterKind(target.getMonsterKind()));
			}
			result.append(" is saturated with protection magic already.");
		}
		return result.toString();
	}

	@Override
	public String welcome(LevelKind level) {
		switch (level) {
		case GENERATED:
		case UNKNOWN_HANDWRITTEN:
		case GOBLIN_BRIDGE:
			return null;
		case MASTER_OFFICE:
			return "You hear someone shout in the back: \"Who dare enter my office unannouced ?\"";
		case DRAGONS_DEN:
			return "You start to gag as you are overwhelmed by the smell of burnt and blackened flesh.";
		}
		throw Utils.newUnmatchedISE(level);
	}

	@Override
	public String welcomeBackToDepth(int depth) {
		return "Welcome back to depth " + depth;
	}

	@Override
	public String worn() {
		return "worn";
	}

	@Override
	public String xBombsOf(int count, BombKind k) {
		if (count == 1) {
			final String s = en_presentBombKind(k);
			return (needN(s) ? "An" : "A") + " " + s + " bomb";
		} else
			return count + " " + en_presentBombKind(k) + " bombs";
	}

	@Override
	public String xpotionsOf(int count, Potion k) {
		if (count == 1) {
			final String s = en_presentPotion(k);
			return (needN(s) ? "An" : "A") + " " + s + " potion";
		} else
			return count + " " + en_presentPotion(k) + " potions";
	}

	@Override
	public String yes() {
		return "Yes";
	}

	@Override
	public <T> IColoredString<T> youAchieved(HColorCenter<T> hcc, Achievement a) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append("Congratulations, you just unlocked the '", null);
		final String brief = achievementBrief(a);
		switch (a) {
		case BARFLY:
		case DWARF_DOOR_KNOCK:
		case CHUCK_NORRIS:
		case ITS_A_TRAP:
		case PEASANT:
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
		case ROOKIE:
			result.append(brief, hcc.getMessagesRedish());
			break;
		case FRODO:
		case GIMLI:
		case GKING_SLAYER:
		case GQUEEN_SLAYER:
		case DRAGON_SLAYER:
		case PURIFIER:
			result.append(brief, hcc.get(IDescriptions.Skeleton.POSITIVE));
			break;
		case PERMANENTLY_TELEPATHIC:
			result.append(brief, hcc.get(Potion.TELEPATHY.getIColor()));
			break;
		}
		result.append("' achievement", null);
		switch (a) {
		case BARFLY:
			result.append(", because you drank a potion!", null);
			break;
		case DWARF_DOOR_KNOCK:
			result.append(", because you blew up a locked door!", null);
			break;
		case CHUCK_NORRIS:
			result.append(", because you killed a monster with your fists!", null);
			break;
		case FRODO:
			result.append(", because you killed a spider!", null);
			break;
		case GIMLI:
			result.append(", because you killed an uruk-hai!", null);
			break;
		case GKING_SLAYER:
			result.append(", because you killed the goblin king!", null);
			break;
		case GQUEEN_SLAYER:
			result.append(", because you killed the goblin queen!", null);
			break;
		case DRAGON_SLAYER:
			result.append(", because you killed a dragon!", null);
			break;
		case ITS_A_TRAP:
			result.append(", because you killed a monster with a barrel's explosion!", null);
			break;
		case PEASANT:
			result.append(", because you walked on grass!", null);
			break;
		case PERMANENTLY_TELEPATHIC:
			result.append(", because you became permanently telepathic!", null);
			break;
		case PURIFIER:
			result.append(", because you killed a lich!", null);
			break;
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
			break;
		case ROOKIE:
			result.append(", because you killed a monster!", null);
			break;
		}
		result.append(".", null);
		return result;
	}

	@Override
	public String youBatterYourOnTheForgeAndExtract(ItemWithRunics iwr, int nbRunics) {
		final StringBuilder result = new StringBuilder();
		result.append("You batter your ");
		result.append(getSimpleNounPhrase(iwr));
		result.append(", melt it, and extract ");
		result.append(nbRunics);
		result.append(" runic" + (nbRunics == 1 ? "" : "s"));
		result.append(" out of it.");
		return result.toString();
	}

	@Override
	public String youBecomeColorblind() {
		return "You become colorblind!";
	}

	@Override
	public String youBecomePermanentlyTelepathic() {
		return "You feel that your blood is saturated with magic, you've got a headache for a moment; and then discover an unexplored area of your brain. You become permanently telepathic!";
	}

	@Override
	public String youBumpIntoTheBarrel(BarrelKind bk, boolean keyboard) {
		String result = "You can't get past this big " + en_presentBarrelKind(bk) + " barrel. ";
		if (keyboard)
			result += "Press Ctrl while moving to push/pull it.";
		else
			result += "Tap the 'Pull/Push' button, then move to push/pull it.";
		return result;
	}

	@Override
	public IColoredString<IColor> youCannotCastThisSpellYet(SpellKind sk, int cooldown) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		if (sk == null)
			result.append("A blank spell cannot be cast.", null);
		else {
			result.append("You cannot cannot this spell of ", null);
			result.append(presentSpellKind(sk), sk.getIColor(SpellColorClient.TEXT));
			result.append(" yet. It will be available in ", null);
			result.appendInt(cooldown, null);
			result.append(" turn" + (cooldown != 1 ? "s" : "") + ".", null);
		}
		return result;
	}

	@Override
	public String youCannotDashBecauseYourEquipmentIsTooHeavy() {
		return "You cannot dash, because your equipment is too heavyweight.";
	}

	@Override
	public String youCannotDiveIntoTheDepthsItWouldKillYou() {
		return "Given your multiple wounds, you feel that jumping into the dark pit is too dangerous…";
	}

	@Override
	public String youCannotEquip(Item i) {
		return "You cannot equip the " + getSimpleNounPhrase(i) + ".";
	}

	@Override
	public String youCannotPullOrPushTheBarrels() {
		return "You cannot pull/push the barrel(s).";
	}

	@Override
	public String youCannotRaiseAnAdditional(MKind mkind, int max) {
		final StringBuilder result = new StringBuilder();
		result.append("You cannot raise an additional ");
		result.append(presentMonsterKind(mkind));
		result.append(", because you control ");
		result.append(String.valueOf(max));
		result.append(" of them already.");
		return result.toString();
	}

	@Override
	public String youCannotSlitTheFooThroat(IAnimate animate, ImpossibleSlithing is) {
		assert is != null;
		final StringBuilder result = new StringBuilder();
		result.append("You cannot slit the ");
		final MKind mk = animate.getMonsterKind();
		assert mk.getSlithingImpossibility() == is;
		result.append(presentMonsterKind(mk));
		result.append("'s throat, as ");
		result.append(toSubjectPronoun(mk, false));
		switch (is) {
		case NO_THROAT:
			result.append(" doesn't have one");
			break;
		case TOO_TALL:
			result.append(" is too tall");
			break;
		case TOO_SMALL:
			result.append(" is too small");
			break;
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String youCannotUnequip(Item i) {
		return "You cannot unequip the " + getSimpleNounPhrase(i);
	}

	@Override
	public String youCannotUnequipNorDrop(Item item, boolean cursed) {
		String result = "";
		switch (item.getItemKind()) {
		case RUNIC:
		case BOMB:
		case MISC:
		case RING:
		case POTION:
		case SPELL:
		case ARMOR:
		case SHIELD:
		case WEAPON:
			result = "You can neither unequip nor drop this " + getSimpleNounPhrase(item);
			break;
		}
		if (cursed)
			result += ", because it is cursed";
		result += ".";
		return result;
	}

	@Override
	public String youCannotUseASpecialAttackYet(int cooldown) {
		final StringBuilder result = new StringBuilder();
		result.append("You cannot perform a special attack yet. It'll be possible again in ");
		result.append(cooldown);
		result.append(" turn");
		result.append(cooldown == 1 ? "" : "s");
		result.append(".");
		return result.toString();
	}

	@Override
	public String youCannotWield(Weapon item) {
		return "You cannot wield the " + en_presentWeaponKind(item.getWeaponKind()) + ".";
	}

	@Override
	public String youDie() {
		return "You draw your parting groan, then die…";
	}

	@Override
	public String youDieByFallingIntoTheAbyss() {
		return "You die by falling into the abyss…";
	}

	@Override
	public String youDontHaveAnyHighScoreYet() {
		return "You don't have any high score yet. Get your mercenary inside the dungeon!";
	}

	@Override
	public String youDrop(Item item, boolean inChasm) {
		final StringBuilder result = new StringBuilder();
		result.append("You drop the ");
		result.append(getSimpleNounPhrase(item));
		if (inChasm)
			result.append(" into the pit");
		result.append(".");
		return result.toString();
	}

	@Override
	public String youEnterWhatSeemsToBeAnOldTreasureVault(/* @Nullable */ char[] tellDescribeShortcut) {
		final StringBuilder result = new StringBuilder();
		result.append("You enter what seems to be an old treasure vault.");
		if (tellDescribeShortcut != null && 0 < tellDescribeShortcut.length) {
			final boolean many = 1 < tellDescribeShortcut.length;
			result.append(" Press ");
			if (many)
				result.append("one of ");
			for (int i = 0; i < tellDescribeShortcut.length; i++) {
				result.append("'");
				result.append(tellDescribeShortcut[i]);
				result.append("'");
				if (many && i < tellDescribeShortcut.length - 1)
					result.append(" or ");
			}
			result.append(" to see the items' details (and Enter to select) or hover over them with the mouse.");
		}
		return result.toString();
	}

	@Override
	public String youEquip(Item item, Hands hands) {
		switch (item.getItemKind()) {
		case ARMOR:
			return youPut((Armor) item);
		case RING:
			boolean right = true;
			switch (hands) {
			case RIGHT:
				break;
			case LEFT:
				right = false;
				break;
			case BOTH:
				Global.errLog(Tags.INVENTORY, "Equipping a ring on both hands");
				break;
			}
			return youPutOnYourFinger((Ring) item, right);
		case SHIELD:
			return youStrapOnYourArm((Shield) item);
		case BOMB:
		case MISC:
		case POTION:
		case RUNIC:
		case SPELL:
			/*
			 * Should not happen, because bombs, misc, potions, and runics cannot be
			 * equipped
			 */
			Global.errLog(Tags.INFOS,
					"Unexpected state. Seeing a " + item.getItemKind() + " in EnglishMessages::youEquip");
			return "";
		case WEAPON:
			return youWield((Weapon) item, hands);
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public String youFeelNearbyCreaturesAndMagic() {
		return "You can feel the minds of nearby creatures and the magic from nearby items.";
	}

	@Override
	public String youFeelThatSomethingIsMovingUnderground() {
		return "You feel that something is moving underground.";
	}

	@Override
	public String youFeelThatTheMagnificientColorAuraAroundYouDrainSomeOfYourLife() {
		return "You feel that the splendid colorful aura around you drains some of your life.";
	}

	@Override
	public String youFeelThatYourWeaponAbsorbsYourVitalEnergy(WeaponKind wk) {
		return "You feel that your " + en_presentWeaponKind(wk) + " absorbs your vital energy.";
	}

	@Override
	public String youHearAGrindingSoundAndSeeTheWallsBehindYou(boolean wallVisible, boolean closingUp) {
		final StringBuilder result = new StringBuilder();
		result.append("You hear a grinding sound");
		if (wallVisible) {
			result.append(" and you see the walls behind you ");
			result.append(closingUp ? "closing" : "opening");
			result.append(" up");
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String youHearTheAssassinShoutAMenace(boolean visible) {
		final StringBuilder result = new StringBuilder();
		result.append(visible ? "The goblin assassin shouts:" : "You hear someone shout in the distance:");
		result.append(" \"You've killed too many of us. Now is time for you to suffer, and then die!\"");
		return result.toString();
	}

	@Override
	public String youNeedToUnequip(boolean exactlyOne, ItemWithRunics toUnequip) {
		final StringBuilder result = new StringBuilder();
		if (toUnequip == null)
			result.append("Y");
		else {
			result.append("To equip your ");
			result.append(en_presentItemKind(toUnequip));
			if (toUnequip instanceof Weapon && ((Weapon) toUnequip).getWeaponKind().isTwoHanded()) {
				result.append(" (");
				result.append(twoHanded());
				result.append(")");
			}
			result.append(", y");
		}
		result.append("ou need to unequip the following item");
		if (!exactlyOne)
			result.append("s");
		result.append(":");
		return result.toString();
	}

	@Override
	public String youPickup(Item item) {
		final String result = pickUpOnRackOrBookshelf(true, "", item, true);
		return result.replace(" on the rack", "");
	}

	@Override
	public String youPullOrPushTheBarrels(boolean pullOrPush, int nbBarrels) {
		return "You " + (pullOrPush ? "pull" : "push") + " the " + (nbBarrels == 1 ? "" : (nbBarrels + " ")) + "barrel"
				+ (nbBarrels == 1 ? "" : "s") + ".";
	}

	@Override
	public String youPut(Armor item) {
		return "You put the " + en_presentArmorKind(item.getArmorKind()) + " on.";
	}

	@Override
	public String youPutOnYourFinger(Ring r, boolean rightHand) {
		final StringBuilder result = new StringBuilder("You put the ");
		result.append(getSimpleNounPhrase(r));
		result.append(" on your ");
		result.append(rightHand ? "right" : "left");
		result.append(" hand.");
		return result.toString();
	}

	@Override
	public String youreInWaterUntilTheKnees() {
		return "You're in water up to the knees.";
	}

	@Override
	public String yourFooGlowsAsYouHitTheBlah(IAnimate dealer, Weapon w, RunicKind weakness, IAnimate hit) {
		final StringBuilder result = new StringBuilder();
		if (dealer.isPlayer())
			result.append("Your ");
		else {
			result.append("The ");
			final String mkind = presentMonsterKind(dealer.getMonsterKind());
			result.append(mkind);
			result.append("'");
			if (!endsWithS(mkind))
				result.append('s');
			result.append(' ');
		}
		result.append(en_presentWeaponKind(w.getWeaponKind()));
		result.append(" glows as ");
		if (hit.isPlayer()) {
			if (dealer.isPlayer())
				result.append(toSubjectPronoun(dealer.getMonsterKind(), false));
			else
				result.append(dealer.getName());
			result.append(" hits you");
		} else {
			result.append("you hit the ");
			result.append(presentMonsterKind(hit.getMonsterKind()));
		}
		result.append(".");
		return result.toString();
	}

	@Override
	public String yourFooMergesWithYourBody(ItemWithRunics iwr) {
		final StringBuilder result = new StringBuilder();
		result.append("Your ");
		result.append(getSimpleNounPhrase(iwr));
		result.append(" merges with your flesh. You won't be able to remove it!");
		return result.toString();
	}

	@Override
	public String yourHealthIncreasesFooPourcent(int pourcent) {
		final StringBuilder result = new StringBuilder();
		result.append("Your health increases by ");
		result.append(pourcent);
		result.append("%.");
		return result.toString();
	}

	@Override
	public String yourItemRusts(Item item) {
		return "Your " + getSimpleNounPhrase(item) + " rusts!";
	}

	@Override
	public IColoredString<IColor> yourSpellIsReady(SpellKind sk) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		result.append("Your spell of ", null);
		result.append(presentSpellKind(sk), sk.getIColor(SpellColorClient.TEXT));
		result.append(" is ready.", null);
		return result;
	}

	@Override
	public String yourTeammateLikesThisCaress() {
		return "Humm, your teammate likes this caress.";
	}

	@Override
	public String youRushOnTheFooAndDealADevastatingBlow(IAnimate attacked) {
		final StringBuilder result = new StringBuilder();
		result.append("You rush on ");
		if (attacked.isPlayer())
			result.append(attacked.getName());
		else
			result.append("the " + presentMonsterKind(attacked.getMonsterKind()));
		result.append(" and deal a devastating blow!");
		return result.toString();
	}

	@Override
	public String youSearchYourPackForAMatchingKeyButCannotFindOne(int numberOfKeysYouHave) {
		assert 0 <= numberOfKeysYouHave;
		if (numberOfKeysYouHave == 0)
			return "The door is firmly shut. Is there a way to open it?";
		else {
			if (numberOfKeysYouHave == 1)
				return "Your only key doesn't fit in the lock.";
			else
				return "None of your keys fit in the lock.";
		}
	}

	@Override
	public String youSeeFumesComingOutTheFloor(PoisonousAreaKind pak) {
		final StringBuilder result = new StringBuilder();
		result.append("You see ");
		switch (pak) {
		case PARALYSIS:
			result.append("pink");
			break;
		case POISON:
			result.append("green stinking");
			break;
		}
		result.append(" fumes coming out of the floor.");
		return result.toString();
	}

	@Override
	public String youStartSwimming(boolean worriedAboutMetallicItems) {
		return "You start swimming"
				+ (worriedAboutMetallicItems ? " and worrying about metallic items in your pack" : "") + ".";
	}

	@Override
	public String youStepOnGrass(boolean high) {
		return "You step on " + (high ? "tall" : "short") + " grass.";
	}

	@Override
	public String youStepOnRubble() {
		return "You step on rubble.";
	}

	@Override
	public String youStrapOnYourArm(Shield s) {
		final StringBuilder result = new StringBuilder("You strap the ");
		result.append(en_presentShieldKind(s.getShieldKind()));
		result.append(" on your forearm.");
		return result.toString();
	}

	@Override
	public IColoredString<IColor> youTransmute(RunicKind in, RunicKind out) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		result.append("You transmute the ", null);
		result.append(presentRunicKind(in), in.getColor());
		result.append(" runic into a", null);
		final String out_ = presentRunicKind(out);
		if (needN(out_))
			result.append("n", null);
		result.append(" ", null);
		result.append(out_, out.getColor());
		result.append(" runic.", null);
		return result;
	}

	@Override
	public String youUnequip(Item item) {
		switch (item.getItemKind()) {
		case ARMOR:
			return "You take the " + getSimpleNounPhrase(item) + " off.";
		case SHIELD:
			return "You unstrap the " + getSimpleNounPhrase(item) + " from your forearm.";
		case RING:
			return "You remove the " + getSimpleNounPhrase(item) + " from your finger.";
		case BOMB:
		case MISC:
		case POTION:
		case RUNIC:
		case SPELL:
			return "You're not supposed to unequip a " + item.getItemKind() + ". This is a bug.";
		case WEAPON:
			final Weapon w = (Weapon) item;
			final WeaponKind wk = w.getWeaponKind();
			switch (wk) {
			case BOW:
				return "You strap your bow on your back.";
			case LONG_BOW:
				return "You strap your long bow on your back.";
			case CANON:
				return "You strap your canon on your back.";
			case CROSSBOW:
				return "You strap your crossbow on your lap.";
			case DAGGER:
				return "You put your dagger in its sheath.";
			case SWORD:
				return "You put your sword in its scabbard.";
			case FALCHION:
				return "You put your falchion in its sheath.";
			case MUSKET:
				return "You strap your musket on your back.";
			case AXE:
			case GREAT_AXE:
				return "You put your " + en_presentItemUsingType(w) + " on you back.";
			case HAMMER:
			case WARHAMMER:
				return "You strap your " + en_presentItemUsingType(w) + " to your side.";
			case MONSTER_ONLY:
				/* Should not happen */
				return "You cut your claws.";
			}
			throw Utils.newUnmatchedISE(wk);
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public String youWait() {
		return "You wait";
	}

	@Override
	public String youWield(Weapon item, Hands hands) {
		final WeaponKind wk = item.getWeaponKind();
		final StringBuilder result = new StringBuilder();
		result.append("You wield the ");
		result.append(en_presentWeaponKind(wk));
		if (hands == null)
			assert false;
		else {
			result.append(" ");
			switch (hands) {
			case BOTH:
				result.append("in both hands");
				break;
			case LEFT:
				result.append("in your left hand");
				break;
			case RIGHT:
				result.append("in your right hand");
				break;
			}
		}
		if (wk.hasSpecialAttack())
			result.append(". Its special attack (requested with Alt) could be handy");
		result.append(".");
		return result.toString();
	}

	/* You may be searching for getSimpleNounPhrase(Item) */
	String en_presentItemKind(Item i) {
		final ItemKind ik = i.getItemKind();
		switch (ik) {
		case BOMB:
			return "bomb";
		case MISC:
			final MiscItem mi = (MiscItem) i;
			switch (mi.getMiscItemKind()) {
			case KEY:
				return "key";
			}
			throw Exceptions.newUnmatchedISE(mi.getMiscItemKind());
		case RING:
			return "ring";
		case RUNIC:
			return "runic";
		case SHIELD:
			return "shield";
		case SPELL:
			return "spell";
		case ARMOR:
			return "armor";
		case POTION:
			return "potion";
		case WEAPON:
			return "weapon";
		}
		throw Utils.newUnmatchedISE(ik);
	}

	String en_presentItemKind(ItemWithRunics iwr) {
		switch (iwr.getIWRKind()) {
		case ARMOR:
			return en_presentArmorKind(((Armor) iwr).getArmorKind());
		case RING:
			return en_presentRingKind(((Ring) iwr).getRingKind());
		case SHIELD:
			return en_presentShieldKind(((Shield) iwr).getShieldKind());
		case SPELL:
			return en_presentSpellKind(((Spell) iwr).getSpellKind());
		case WEAPON:
			return en_presentWeaponKind(((Weapon) iwr).getWeaponKind());
		}
		throw Utils.newUnmatchedISE(iwr.getIWRKind());
	}

	/* You may be searching for getSimpleNounPhrase(Item) */
	final String en_presentItemUsingType(Item item) {
		switch (item.getItemKind()) {
		case BOMB:
			return en_presentBombKind(((Bomb) item).getBombKind());
		case MISC:
			return en_presentMiscKind(((MiscItem) item).getMiscItemKind());
		case RING:
			return en_presentRingKind(((Ring) item).getRingKind());
		case RUNIC:
			return presentRunicKind(((IRunic) item).getRunicKind());
		case ARMOR:
			return en_presentArmorKind(((Armor) item).getArmorKind());
		case POTION:
			return en_presentPotion((Potion) item);
		case SPELL:
			return en_presentSpellKind(((Spell) item).getSpellKind());
		case WEAPON:
			return en_presentWeaponKind(((Weapon) item).getWeaponKind());
		case SHIELD:
			return en_presentShieldKind(((Shield) item).getShieldKind());
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	String en_presentSpellKind(/* @Nullable */ SpellKind wkind) {
		if (wkind == null)
			return "blank";

		switch (wkind) {
		case BLOOD_LUST:
			return "blood lust";
		case CRUMBLE_WALL:
			return "crumble walls";
		case DRAGON_BREATH:
			return "dragon breath";
		case FINGER_OF_DEATH:
			return "finger of death";
		case LAY_EGG:
			return "lay egg";
		case FIREBOLT:
			return "firebolt";
		case HEALTH:
			return "health";
		case DARK_INVOCATION:
			return "dark invocation";
		case MAGIC_DRAIN:
			return "magic drain";
		case PROTECTION:
			return "protection";
		case SLOWNESS:
			return "slowness";
		case TELEPORTATION:
			return "teleportation";
		case RAISE_SKELETON:
			return "raise skeleton";
		case DRAGON_SLAYING:
		case FORCE:
		case LIGHTNING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
			return presentRunicKind(RunicKind.ofSpellKind(wkind));
		}
		throw Utils.newUnmatchedISE(wkind);
	}

	protected String en_presentBarrelKind(BarrelKind bkind) {
		switch (bkind) {
		case DYNAMITE:
		case PARALYSIS:
		case POISON:
			return en_presentBombKind(bkind.toBombKind());
		case VANILLA:
			return "";
		}
		throw Utils.newUnmatchedISE(bkind);
	}

	@Override
	protected String theFooIsAffectedByTheBeamFiredBy(IAnimate hit, BeamSpellKind bsk, IAnimate caster) {
		final StringBuilder result = new StringBuilder();
		final boolean hitIsPlayer = hit.isPlayer();
		if (hitIsPlayer)
			result.append("You");
		else
			result.append("The " + presentMonsterKind(hit.getMonsterKind()));
		switch (bsk) {
		case FORCE:
			result.append((hitIsPlayer ? "'re" : " is") + " pushed back");
			break;
		case LIGHTNING:
			result.append((hitIsPlayer ? "'re" : " is") + " electrocuted");
			break;
		case PARALYSIS:
			result.append((hitIsPlayer ? "'re" : " is") + " paralysed");
			break;
		case POISON:
			result.append((hitIsPlayer ? "'re" : " is") + " poisoned");
			break;
		case QUIETUS:
			result.append(" disappear" + (hitIsPlayer ? "" : "s") + " into the void");
			break;
		case SLOWNESS:
			result.append((hitIsPlayer ? "'re" : " is") + " slowed down");
			break;
		case VAMPIRISM:
			if (hitIsPlayer)
				result.append(" feel that your life is sucked out of you");
			else
				result.append("'s life is sucked out");
			break;
		}
		if (caster == null) {
			result.append(".");
			return result.toString();
		}
		result.append(" as ");
		if (hitIsPlayer)
			result.append("you're hit");
		else {
			switch (getGender(hit.getMonsterKind())) {
			case MALE:
				result.append("he's");
				break;
			case FEMALE:
				result.append("she's");
				break;
			case NEUTRAL:
				result.append("it's");
				break;
			}
			result.append(" hit");
		}

		if (caster.isPlayer()) {
			if (caster == hit) {
				switch (bsk) {
				case QUIETUS:
					result.append(" by your quietus beam");
					break;
				case VAMPIRISM:
					result.append(" by your vampirism beam");
					break;
				case FORCE:
				case LIGHTNING:
				case PARALYSIS:
				case POISON:
				case SLOWNESS:
					result.append(" by your own beam");
					break;
				}
			} else {
				result.append(" by ");
				if (hit.isPlayer())
					result.append("the other player's");
				else
					result.append("your");
				result.append(" beam");
			}
		} else
			result.append(" by the " + presentMonsterKind(caster.getMonsterKind()) + "'s beam");
		result.append(".");
		return result.toString();
	}

	@Override
	protected String theFooIsUnaffectedByTheBeamFiredBy(IAnimate hit, BeamSpellKind bsk,
			/* @Nullable */ IAnimate caster) {
		final StringBuilder result = new StringBuilder();
		final boolean hitIsPlayer = hit.isPlayer();
		if (hitIsPlayer)
			result.append("You aren't");
		else
			result.append("The " + presentMonsterKind(hit.getMonsterKind()) + " isn't");
		result.append(" affected by the ");
		switch (bsk) {
		case FORCE:
			result.append("force ");
			break;
		case LIGHTNING:
			result.append("lightning ");
			break;
		case PARALYSIS:
			result.append("paralysing ");
			break;
		case POISON:
			result.append("poisonous ");
			break;
		case QUIETUS:
			result.append("quietus ");
			break;
		case SLOWNESS:
			result.append("slowing ");
			break;
		case VAMPIRISM:
			break;
		}
		result.append("beam");
		if (caster == null) {
			result.append(".");
			return result.toString();
		}
		result.append(" ");
		if (caster.isPlayer()) {
			if (hitIsPlayer && caster != hit)
				result.append("fired by the other player");
			else
				result.append("you fired");
		} else
			result.append("fired by the " + presentMonsterKind(caster.getMonsterKind()));
		result.append(".");
		return result.toString();
	}

	private void addForceBlocker(StringBuilder buf, ForceBlocker blocker) {
		switch (blocker.getKind()) {
		case ANIMATE:
			Global.errLog(Tags.INFOS,
					"Unexpected " + ForceBlockerKind.class.getSimpleName() + ": " + blocker.getKind());
			return;
		case BARREL:
			final BarrelKind bk = (BarrelKind) blocker.get();
			buf.append(en_presentBarrelKind(bk) + " barrel");
			return;
		case WALL:
			buf.append("wall");
			return;
		}
		throw Utils.newUnmatchedISE(blocker.getKind());
	}

	private String difficulty(AchievementDifficulty difficulty) {
		switch (difficulty) {
		case BRONZE:
			return "Bronze";
		case SILVER:
			return "Silver";
		case GOLD:
			return "Gold";
		case PLATINUM:
			return "Platinum";
		}
		throw Utils.newUnmatchedISE(difficulty);
	}

	private String getSimpleBoBNounPhrase(BombOrBarrel bob) {
		return en_presentBombKind(bob.getBombKind()) + " " + (bob.isBombOrIsBarrel() ? "bomb" : "barrel");
	}

	private String getSimpleNounPhrase(Item item) {
		switch (item.getItemKind()) {
		case BOMB:
			return getSimpleBoBNounPhrase((Bomb) item);
		case MISC:
			final MiscItem mi = (MiscItem) item;
			switch (mi.getMiscItemKind()) {
			case KEY:
				return "key";
			}
			throw Exceptions.newUnmatchedISE(mi.getMiscItemKind());
		case RING:
			return en_presentRingKind(((Ring) item).getRingKind()) + " ring";
		case RUNIC:
			return presentRunicKind(((IRunic) item).getRunicKind()) + " runic";
		case SHIELD:
			return en_presentShieldKind(((Shield) item).getShieldKind());
		case SPELL: {
			return en_presentSpellKind(((Spell) item).getSpellKind()) + " spell";
		}
		case WEAPON:
			return en_presentWeaponKind(((Weapon) item).getWeaponKind());
		case POTION:
			return en_presentPotion((Potion) item) + " " + "potion";
		case ARMOR:
			return en_presentArmorKind(((Armor) item).getArmorKind());
		}
		throw Exceptions.newUnmatchedISE(item.getItemKind());
	}

	private String toComplementPronoun(Gender gender) {
		switch (gender) {
		case FEMALE:
			return "her";
		case MALE:
			return "him";
		case NEUTRAL:
			return "it";
		}
		throw Utils.newUnmatchedISE(gender);
	}

	private String toPossessive(Gender gender) {
		switch (gender) {
		case FEMALE:
			return "her";
		case MALE:
			return "his";
		case NEUTRAL:
			return "its";
		}
		throw Utils.newUnmatchedISE(gender);
	}

	private StringBuilder wavesHisHands(IAnimate caster, boolean finalDot) {
		final StringBuilder result = new StringBuilder();
		if (caster != null && caster.isPlayer())
			result.append("You wave your hands");
		else {
			result.append("The ");
			if (caster == null) {
				assert false;
				result.append("? waves its hands");
			} else {
				final MKind mkind = caster.getMonsterKind();
				result.append(presentMonsterKind(mkind));
				result.append(" waves ");
				result.append(toPossessive(getGender(mkind)));
				result.append(" hands");
			}
		}
		if (finalDot)
			result.append(".");
		return result;
	}

	public static String toSubjectPronoun(MKind mk, boolean capitalize) {
		return toSubjectPronoun(getGender(mk), capitalize);
	}

	static String aFoo(boolean capitalizeFirst, IAnimate animate) {
		if (animate.isPlayer())
			return animate.getName();
		else
			return aMonsterKind(capitalizeFirst, animate.getMonsterKind());
	}

	static String aMonsterKind(boolean capitalizeFirst, MKind mk) {
		final String base = staticPresentMonsterKind(mk);
		return (capitalizeFirst ? "A" : "a") + (needN(base) ? "n" : "") + " " + base;
	}

	static boolean isVowel(char c) {
		return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'y';
	}

	static boolean needN(String s) {
		if (s.isEmpty())
			return false;
		final char c = s.charAt(0);
		return c != 'y' && isVowel(c);
	}

	static String presentTotemKind(TotemKind tk) {
		switch (tk) {
		case FURY:
			return "fury";
		case HASTE:
			return "haste";
		case REGENERATION:
			return "regeneration";
		case SLOWNESS:
			return "slowness";
		case TOUGHNESS:
			return "toughness";
		}
		throw Exceptions.newUnmatchedISE(tk);
	}

	static boolean startsWithVowel(String s) {
		return !s.isEmpty() && isVowel(s.charAt(0));
	}

	static String staticPresentMonsterKind(MKind mkind) {
		switch (mkind) {
		case PINK_ARCHER:
			return "pink archer";
		case CERBERUS:
			return "cerberus";
		case CHAOS_DANCER:
			return "chaos dancer";
		case CHAOS_DOG:
			return "chaos dog";
		case CHAOS_DWARF_HANDGUNNER:
			return "chaos dwarf handgunner";
		case CHAOS_FAIRY:
			return "chaos fairy";
		case DEATH_MAGE:
			return "death mage";
		case FAIRY:
			return "fairy";
		case GARGOYLE:
			return "gargoyle";
		case GHOUL:
			return "ghoul";
		case WHITE_GHOST:
			return "ghost";
		case GOBLIN:
			return "goblin";
		case GOBLIN_ARCHER:
			return "goblin archer";
		case GOBLIN_ASSASSIN:
			return "goblin assassin";
		case GOBLIN_KING:
			return "goblin king";
		case GOBLIN_MECHANIC:
			return "goblin mechanic";
		case GOBLIN_NECROMANCER:
			return "goblin necromancer";
		case GOBLIN_NINJA:
			return "goblin ninja";
		case GOBLIN_QUEEN:
			return "goblin queen";
		case GREEN_BABY_DRAGON:
		case BLUE_BABY_DRAGON:
			return colorOf(mkind.toDragonColor(), false) + " baby dragon";
		case GREEN_DRAGON:
		case BLUE_DRAGON:
		case BLACK_DRAGON:
		case RED_DRAGON:
		case GOLD_DRAGON:
			return colorOf(mkind.toDragonColor(), false) + " dragon";
		case KNIGHT:
			return "knight";
		case BLUE_KNIGHT:
			return "blue knight";
		case BOUNTY_HUNTRESS:
			return "bounty huntress";
		case MUD_GOLEM:
			return "mud golem";
		case KOBOLD:
			return "kobold";
		case KOBOLD_WIZARD:
			return "kobold wizard";
		case LICH:
			return "lich";
		case OGRE:
			return "ogre";
		case OGRE_ARTILLERYMAN:
			return "ogre artilleryman";
		case OGRE_SHAMAN:
			return "ogre shaman";
		case ORC:
			return "orc";
		case ORC_CROSSBOWMAN:
			return "orc crossbowman";
		case ORC_SHAMAN:
			return "orc shaman";
		case ORC_WITCH:
			return "orc witch";
		case URUK_HAI:
			return "uruk hai";
		case PLAYER:
			return "him";
		case RAT:
			return "rat";
		case MASTER_OF_RATS:
			return "master of rats";
		case SKELETON:
			return "skeleton";
		case BLACK_SPIDER:
			return "black spider";
		case GREEN_SPIDER:
			return "green spider";
		case MOTHER_OF_SPIDERS:
			return "mother of spiders";
		case SPIDER_EGG:
			return "spider egg";
		case PINK_SPIDER:
			return "pink spider";
		case WHITE_SPIDER:
			return "white spider";
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			return "totem of " + presentTotemKind(mkind.toTotemKind());
		case TROLL:
			return "troll";
		case MOUNTAIN_TROLL:
			return "black troll";
		case UNICORN:
			return "unicorn";
		case YOUNG_VAMPIRE:
			return "young vampire";
		case POISON_WORM:
			return "poisonous worm";
		}
		throw Exceptions.newUnmatchedISE(mkind);
	}

	private static final String capitalizeFirst(String s, boolean capitalize) {
		return capitalize ? Utils.capitalizeFirst(s) : s;
	}

	private static String colorOf(DragonColor dragonColor, boolean adjective) {
		switch (dragonColor) {
		case BLACK:
			return "black";
		case BLUE:
		case GREEN:
			return colorOf(dragonColor.toRunic(), adjective);
		case GOLD:
			return colorOf(RunicKind.DRAGON_SLAYING, adjective);
		case RED:
			return "red";
		}
		throw Exceptions.newUnmatchedISE(dragonColor);
	}

	private static String colorOf(IRunic.RunicKind rKind, boolean adjective) {
		switch (rKind) {
		case DRAGON_SLAYING:
			return adjective ? "golden" : "gold";
		case FORCE:
			return "pink";
		case LIGHTNING:
			return "blue";
		case POISON:
			return "green";
		case QUIETUS:
			return "purple";
		case VAMPIRISM:
			return "red";
		case VANILLA:
			return "white";
		case UNDEAD_SLAYING:
			return "grey";
		case ORC_N_GOBS_N_TROLLS_SLAYING:
			return "green";
		case PARALYSIS:
			return "pink";
		// case TROLL_SLAYING:
		// return "dark green";
		}
		throw Exceptions.newUnmatchedISE(rKind);
	}

	private static boolean endsWithS(String s) {
		if (s.isEmpty())
			return false;
		final char last = s.charAt(s.length() - 1);
		return last == 's' || last == 'S';
	}

	private static final Gender getGender(final MKind kind) {
		switch (kind) {
		case PINK_ARCHER:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case DEATH_MAGE:
		case GREEN_DRAGON:
		case BLUE_DRAGON:
		case BLACK_DRAGON:
		case RED_DRAGON:
		case GOLD_DRAGON:
		case GARGOYLE:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GREEN_BABY_DRAGON:
		case BLUE_BABY_DRAGON:
		case KNIGHT:
		case BLUE_KNIGHT:
		case MUD_GOLEM:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case MASTER_OF_RATS:
		case TROLL:
		case MOUNTAIN_TROLL:
		case URUK_HAI:
		case YOUNG_VAMPIRE:
		case PLAYER:
			return Gender.MALE;
		case CHAOS_FAIRY:
		case FAIRY:
		case GOBLIN_QUEEN:
		case BOUNTY_HUNTRESS:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC_WITCH:
		case BLACK_SPIDER:
		case GREEN_SPIDER:
		case MOTHER_OF_SPIDERS:
		case PINK_SPIDER:
		case WHITE_SPIDER:
		case UNICORN:
			return Gender.FEMALE;
		case CERBERUS:
		case GHOUL:
		case LICH:
		case SKELETON:
		case SPIDER_EGG:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case WHITE_GHOST:
		case RAT:
		case POISON_WORM:
			return Gender.NEUTRAL;
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static String toSubjectPronoun(Gender gender, boolean capitalize) {
		switch (gender) {
		case FEMALE:
			return capitalize ? "She" : "she";
		case MALE:
			return capitalize ? "He" : "he";
		case NEUTRAL:
			return capitalize ? "It" : "it";
		}
		throw Utils.newUnmatchedISE(gender);
	}
}
