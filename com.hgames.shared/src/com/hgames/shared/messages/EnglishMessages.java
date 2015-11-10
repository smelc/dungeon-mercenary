package com.hgames.shared.messages;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeapon.Kind;
import com.hgames.shared.item.IWeapon.WeaponActionKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.monster.MKind;

import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 */
public class EnglishMessages implements IMessages {

	protected static final String[] bumpedIntoWall = { "The stone is cold", "This wall looks thick" };

	public EnglishMessages() {
		/* Nothing to do */
	}

	@Override
	public String newGame() {
		return "New Game";
	}

	@Override
	public String credits() {
		return "Credits";
	}

	@Override
	public String quit() {
		return "Quit";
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
	public String quitWithoutSaving() {
		return "Quit without Saving";
	}

	@Override
	public String present(MKind mkind) {
		switch (mkind) {
		case GOBLIN:
			return "goblin";
		case GOBLIN_LEADER:
			return "goblin leader";
		case KOBOLD:
			return "kobold";
		case PLAYER:
			return "him";
		case RAT:
			return "rat";
		case RAT_LEADER:
			return "big rat";
		}
		throw Utils.newUnmatchedISE(mkind);
	}

	@Override
	public String cannotGoGeneric() {
		return "You cannot go to this location";
	}

	@Override
	public String[] bumpIntoWall() {
		return bumpedIntoWall;
	}

	@Override
	public String yourTeammateLikesThisCaress() {
		return "Humm, your teammate likes this caress";
	}

	@Override
	public String health() {
		return "health";
	}

	@Override
	public String youWield(IWeapon item, boolean rightHand) {
		final String base = String.format("You wield the " + present(item.getWeaponKind()));
		if (rightHand)
			return base;
		else
			return base + " in your left hand";
	}

	@Override
	public String youKill(MKind monsterKind) {
		return String.format("You kill the " + present(monsterKind));
	}

	@Override
	public String youDie() {
		return "You draw your parting groan, then die…";
	}

	@Override
	public String firstKill() {
		return "You've spilled the first blood";
	}

	@Override
	public String pickUpOnRack(boolean you, String name, Item item) {
		final int nbRunics = Item.Util.nbNonVanillaRunics(item);
		final String runics;
		if (nbRunics == 0)
			runics = "";
		else
			runics = String.format(" (%d runic%s)", nbRunics, nbRunics == 1 ? "" : "s");
		return String.format("%s pick up the %s%s on the rack", you ? "You" : name, getSimpleNoun(item),
				runics);
	}

	@Override
	public IColoredString<IColor> putRunicOfOn(IRunic.RunicKind runic) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		/*
		 * This, for example, generates: "Put force runic on:" with "force"
		 * being colored
		 */
		result.append("Put ", null); /* Use default color */
		result.append(present(runic),
				runic.getColor()); /* Use the runic's own color */
		if (!result.toString().endsWith("slaying"))
			/*
			 * To have a shorter sentence for 'dragon slaying'/'orc 'n gobs
			 * slaying', etc.
			 */
			result.append(" runic", null);
		result.append(" on:", null); /* Use default color */
		return result;
	}

	@Override
	public String youPickup(Item item) {
		final String result = pickUpOnRack(true, "", item);
		return result.replace(" on the rack", "");
	}

	@Override
	public String youDrop(Item item) {
		switch (item.getItemKind()) {
		case RUNIC:
			/*
			 * Should not happen, as runics should not make it to the inventory.
			 * Not crashing though, this is for display only
			 */
			return "";
		case POTION:
			return String.format("You drop the potion of %s", of(((Potion) item).getPotionKind()));
		case ARMOR:
		case WEAPON:
			return String.format("You drop the %s", present(item.getItemKind()));
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public String dealtDamageWithTo(IAnimateElement attacker, @Nullable IWeapon w, IAnimateElement attacked) {
		if (attacker.isPlayer())
			return playerDealsDamageWithTo(w, attacked);
		else {
			final StringBuilder result = new StringBuilder();
			result.append("The ");
			final MKind mkind = attacker.getMonsterKind();
			result.append(present(attacker.getMonsterKind()));
			result.append(" ");
			switch (mkind) {
			case GOBLIN:
			case GOBLIN_LEADER:
				result.append("cuts");
				break;
			case KOBOLD:
			case PLAYER:
				result.append("hits");
				break;
			case RAT:
			case RAT_LEADER:
				result.append("bites");
				break;
			}
			result.append(" you");
			return result.toString();
		}
	}

	@Override
	public String disappearsIntoTheVoid(IAnimateElement ae) {
		return "The " + present(ae.getMonsterKind()) + " disappears into the void!";
	}

	@Override
	public String blownAwayByWeapon(IAnimateElement pushed, IWeapon w) {
		return "The " + present(pushed.getMonsterKind()) + " is blown away by the hit of your "
				+ present(w.getWeaponKind());
	}

	@Override
	public String crashesAgainstTheWall(IAnimateElement blownAway, boolean dies) {
		String start = "Blown away by your hit, the " + present(blownAway.getMonsterKind())
				+ " crashes against the wall";
		if (dies)
			start += " and dies";
		return start + "!";
	}

	@Override
	public String crashesAgainstThe(IAnimateElement blownAway, IAnimateElement crashedInto, boolean dies,
			boolean crashedIntoDies) {
		final MKind bk = blownAway.getMonsterKind();
		final MKind ck = crashedInto.getMonsterKind();
		String result;
		if (bk == ck)
			result = "Blown away by your hit, the " + present(bk) + " crashes against the other "
					+ present(ck);
		else
			result = "The " + present(bk) + " crashes against the " + present(ck);
		if (dies && crashedIntoDies)
			result += ", killing them both";
		else if (dies)
			result += ", and dies";
		else if (crashedIntoDies)
			result += ", killing the latter";
		return result;
	}

	@Override
	public String inventoryIsFull() {
		return "Your inventory is full";
	}

	@Override
	public String cannotPickup(Item.Kind ik) {
		return String.format("You cannot pickup the %s", present(ik));
	}

	@Override
	public String cannotDrop(Item.Kind ik) {
		return String.format("You cannot drop the %s", present(ik));
	}

	@Override
	public String emptyInventory() {
		return "Empty inventory";
	}

	@Override
	public String xpotionsOf(int quantity, PotionKind pKind) {
		if (quantity == 1)
			return String.format("A %s potion", of(pKind));
		else
			return String.format("%d %s potions", quantity, of(pKind));
	}

	@Override
	public String yourWoundsInstantlyHeal() {
		return "Your wounds instantly heal";
	}

	@Override
	public String of(PotionKind pKind) {
		switch (pKind) {
		case HEALTH:
			return "health";
		}
		throw Utils.newUnmatchedISE(pKind);
	}

	@Override
	public String cellSize(int cellSize) {
		return "Cell size: " + cellSize;
	}

	@Override
	public String some(Kind wkind) {
		final String end = present(wkind);
		if (end.isEmpty())
			return end;
		if (isVowel(end.charAt(0)))
			return "An " + end;
		else
			return "A " + end;
	}

	@Override
	public String some(int enchantLevel, Kind wkind) {
		return String.format("A %c%d %s", enchantLevel < 0 ? '-' : '+', Math.abs(enchantLevel),
				present(wkind));
	}

	@Override
	public String present(IWeapon.Kind wkind) {
		switch (wkind) {
		case AXE:
			return "axe";
		case FALCHION:
			return "falchion";
		case GREAT_AXE:
			return "great axe";
		case HAMMER:
			return "hammer";
		case WARHAMMER:
			return "war hammer";
		case MONSTER_ONLY:
			return "weird monster weapon";
		case SWORD:
			return "sword";
		}
		throw Utils.newUnmatchedISE(wkind);
	}

	@Override
	public String present(IArmor.Kind akind) {
		switch (akind) {
		case LEATHER:
			return "leather armor";
		case PLATE:
			return "plate armor";
		case SCALE_MAIL:
			return "scale mail";
		}
		throw Utils.newUnmatchedISE(akind);
	}

	@Override
	public String present(IRunic.RunicKind rkind) {
		switch (rkind) {
		case DRAGON_SLAYING:
			return "dragon slaying";
		case FORCE:
			return "force";
		case LIGHTNING:
			return "lighting";
		case ORC_N_GOBS_SLAYING:
			return "orc 'n gobs slaying";
		case PARALYSIS:
			return "paralysis";
		case POISON:
			return "poison";
		case QUIETUS:
			return "quietus";
		case TROLL_SLAYING:
			return "troll slaying";
		case UNDEAD_SLAYING:
			return "undead slaying";
		case VAMPIRISM:
			return "vampirism";
		case VANILLA:
			/* Should not be displayed */
			return "strength";
		}
		throw Utils.newUnmatchedISE(rkind);
	}

	@Override
	public String present(PotionActionKind pak) {
		switch (pak) {
		case DRINK:
			return "Drink";
		case DROP:
			return "Drop";
		case THROW:
			return "Throw";
		}
		throw Utils.newUnmatchedISE(pak);
	}

	@Override
	public String present(WeaponActionKind wak) {
		switch (wak) {
		case DROP:
			return "Drop";
		case THROW:
			return "Throw";
		case WIELD:
			return "Wield";
		}
		throw Utils.newUnmatchedISE(wak);
	}

	@Override
	public String of(IRunic.RunicKind kind) {
		return "of " + present(kind);
	}

	private String present(Item.Kind ik) {
		switch (ik) {
		case RUNIC:
			return "runic";
		case ARMOR:
			return "armor";
		case POTION:
			return "potion";
		case WEAPON:
			return "weapon";
		}
		throw Utils.newUnmatchedISE(ik);
	}

	private String playerDealsDamageWithTo(@Nullable IWeapon w, IAnimateElement attacked) {
		final StringBuilder result = new StringBuilder();
		result.append("You ");
		if (w == null)
			result.append("punch");
		else {
			switch (w.getWeaponKind()) {
			case AXE:
			case GREAT_AXE:
				result.append("slice");
				break;
			case FALCHION:
			case SWORD:
			case WARHAMMER:
				result.append("cut");
				break;
			case HAMMER:
				result.append("smash");
				break;
			case MONSTER_ONLY:
				result.append("bite");
				break;
			}
		}
		result.append(" the ");
		result.append(present(attacked.getMonsterKind()));

		return result.toString();
	}

	private boolean isVowel(char c) {
		return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'y';
	}

	private String getSimpleNoun(Item item) {
		switch (item.getItemKind()) {
		case RUNIC:
			return present(((IRunic) item).getRunicKind());
		case WEAPON:
			return present(((IWeapon) item).getWeaponKind());
		case POTION:
			final Potion p = (Potion) item;
			return of(((Potion) item).getPotionKind()) + " " + "potion" + (p.getQuantity() == 1 ? "" : "s");
		case ARMOR:
			return present(((IArmor) item).getArmorKind());
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

}
