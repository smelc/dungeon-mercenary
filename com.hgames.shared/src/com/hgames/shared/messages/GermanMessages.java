package com.hgames.shared.messages;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.MudColors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.item.IArmor.ArmorKind;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeapon.WeaponKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.ItemKind;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.Shield.ShieldKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level.DestroyKind;
import com.hgames.shared.monster.MKind;

import squidpony.panel.IColoredString;

/**
 * implementation of {@link IMessages} for the german language.
 * <p>
 * I have avoided to translate "dungeon" into german, since there is no
 * satisfactory generic translation that has the same broad feeling as the
 * english word. Every translation would change the setting of the game
 * </p>
 *
 * @author David Becker
 */
public class GermanMessages extends EnglishMessages implements IMessages {

	private static final String N = "n";
	private static final String ES = "es";
	private static final String EM = "em";
	private static final String EN = "en";
	private static final String E = "e";
	private static final String ER = "er";
	private static final String DOT = ".";
	private static final String SPACE = " ";
	private static final String EMPTY_STRING = "";
	private static final String DAS = "das";
	private static final String DES = "des";
	private static final String DEM = "dem";
	private static final String DEN = "den";
	private static final String DER = "der";
	private static final String DIE = "die";

	protected static final String[] bumpedIntoWall = { "Der Stein ist kalt.", "Diese Wand sieht dick aus." };

	protected final IDescriptions descs;

	public GermanMessages() {
		/* Until the 'description' part is done */
		descs = new EnglishDescriptions(new EnglishMessages());
	}

	@Override
	public IDescriptions getDescriptions() {
		return descs;
	}

	@Override
	public String newGame() {
		return "Neues Spiel";
	}

	@Override
	public String continue_() {
		return "Fortfahren";
	}

	@Override
	public String credits() {
		return "Credits";
	}

	@Override
	public String cancel() {
		return "Abbrechen";
	}

	@Override
	public String description() {
		return "Beschreibung";
	}

	@Override
	public String quit() {
		return "Beenden";
	}

	@Override
	public String resume() {
		return "Fortfahren";
	}

	@Override
	public String saveAndQuit() {
		return "Speichern und Beenden";
	}

	@Override
	public String quitWithoutSaving() {
		return "Beenden ohne zu Speichern";
	}

	@Override
	public String getLooseText(final int howItWent) {
		switch (howItWent) {
			case -1:
				return "Es scheint als bräuchtest du noch etwas Training…";
			case 0:
				return "Monster werden sich an deinen Namen erinnern…";
			case 1:
				return "Monster werden dich noch in den kommenden Jahren fürchten, aber dennoch wurdest du geschlagen…";
			default:
				Global.errLog(Tags.GAME, "Unexpected value in GermanMessages.getLooseText: " + howItWent);
				return EMPTY_STRING;
		}
	}

	@Override
	public String getWinText() {
		return "Du kehrst mit genügend Reichtümern, um umgeben von deinen Verehrern ein langes und fiedliches Leben zu leben, in dein Dorf zurück…";
	}

	@Override
	public String heresYourKillList(final boolean plural) {
		// in german it is fine to always use plural here
		return "Hier ist die Liste der Monster, die du getötet hast";
	}

	@Override
	public String plural(final MKind monsterKind) {
		switch (monsterKind) {
			case CHAOS_DOG:
				return "Chaos Hunde";
			case GOBLIN:
				return presentMonsterKind(monsterKind) + "s";
			case GOBLIN_LEADER:
			case GOBLIN_NECROMANCER:
			case GOBLIN_NINJA:
			case GREEN_BABY_DRAGON:
			case BLUE_BABY_DRAGON:
				/* TODO I (smelC) wrote this one */
				return presentMonsterKind(monsterKind) + "s";
			case MUD_GOLEM:
				// same form as singular for all 4
				return presentMonsterKind(monsterKind);
			case KOBOLD:
				return presentMonsterKind(monsterKind) + E;
			case ORC:
				return presentMonsterKind(monsterKind) + "s";
			case ORC_SHAMAN:
			case ORC_WITCH:
				return presentMonsterKind(monsterKind) + N;
			case URUK_HAI:
				return presentMonsterKind(monsterKind);
			case PLAYER:
				return "Sie";
			case RAT:
			case RAT_LEADER:
				return presentMonsterKind(monsterKind) + N;
			case SKELETON:
				return presentMonsterKind(monsterKind) + E;
			case BLACK_SPIDER:
			case PINK_SPIDER:
			case WHITE_SPIDER:
				return presentMonsterKind(monsterKind) + N;
		}
		throw Utils.newUnmatchedISE(monsterKind);
	}

	@Override
	public String boostHeader() {
		return "Boost:";
	}

	@Override
	public String attack() {
		return "Angriff";
	}

	@Override
	public String defense() {
		return "Verteidigung";
	}

	@Override
	public String hand(boolean rightOrLeft) {
		return rightOrLeft ? "Rechte Hand" : "Linke Hand";
	}

	@Override
	public String worn() {
		return "abgenutzt";
	}

	@Override
	public String presentMonsterKind(final MKind mkind) {
		switch (mkind) {
			case CHAOS_DOG:
				return "Chaos Hund";
			case GOBLIN:
				return "Goblin";
			case GOBLIN_LEADER:
				return "Goblin Anführer";
			case GOBLIN_NECROMANCER:
				return "Goblin Totenbeschwörer";
			case GOBLIN_NINJA:
				return "Goblin Ninja";
			case GREEN_BABY_DRAGON:
			case BLUE_BABY_DRAGON:
				return super.presentMonsterKind(mkind);
			case MUD_GOLEM:
				return "Schlamm-Golem";
			case KOBOLD:
				return "Kobold";
			case ORC:
				return "Ork";
			case ORC_SHAMAN:
				return "Ork Schamane";
			case ORC_WITCH:
				return "Ork Hexe";
			case URUK_HAI:
				return "Uruk Hai";
			case PLAYER:
				return "Spieler";
			case RAT:
				return "Ratte";
			case RAT_LEADER:
				return "Große Ratte";
			case SKELETON:
				return "Skelett";
			case BLACK_SPIDER:
				return "Schwarze Spinne";
			case PINK_SPIDER:
				return "Pinke Spinne";
			case WHITE_SPIDER:
				return "Weiße Spinne";
		}
		throw Utils.newUnmatchedISE(mkind);
	}

	@Override
	public String cannotGoGeneric() {
		return "Du kann nicht in diese Richtung gehen.";
	}

	@Override
	public String[] bumpIntoWall() {
		return bumpedIntoWall;
	}

	@Override
	public String bumpIntoArch() {
		return "Du hast ein schlechtest Gefühl, als du merkst, dass der Ausgang fest verschlossen ist…";
	}

	@Override
	public String youreInWaterUntilTheKnees() {
		return "Du steht bis zu den Knien im Wasser.";
	}

	@Override
	public String youStartSwimming(final boolean worriedAboutMetallicItems) {
		return "Du fängst zu schwimmen" + (worriedAboutMetallicItems
				? " und beginnst dich um metallene Gegenstände in deinem Rucksack zu sorgen." : DOT);
	}

	@Override
	public String youBumpIntoTheClosedDoor() {
		return "Die Tür ist fest verschlossen. Gibt es einen Weg sie zu öffnen?";
	}

	@Override
	public String depth(final int depth) {
		final StringBuilder builder = new StringBuilder("Du erreichst Tiefe ");
		builder.append(depth);
		builder.append(DOT);
		if (depth == MudColors.START_DEPTH) {
			builder.append(" Die Wände scheinen aus Zweigen und Lehm zu bestehen.");
		}
		return builder.toString();
	}

	@Override
	public String welcomeBackToDepth(final int depth) {
		final StringBuilder builder = new StringBuilder("Willkommen zurück in der Tiefe ");
		builder.append(depth);
		builder.append(DOT);
		return builder.toString();
	}

	@Override
	public String comesFromTheStair(final IAnimateElement ae, final boolean down) {
		if (ae.isPlayer()) {
			return ae.getName() + " steigt die Treppe " + (down ? "herunter." : "herauf.");
		} else {
			final String monster = presentMonsterKind(ae.getMonsterKind());
			final String prefix = Gender.FEMALE.equals(getGender(ae.getMonsterKind())) ? "Eine" : "Ein";
			return prefix + SPACE + monster + " kommt die Treppe " + (down ? "herunter." : "herauf.");
		}
	}

	@Override
	public String aStair(final boolean down) {
		return "Eine " + (down ? "hinunterführende" : "hochführende") + " Treppe.";
	}

	@Override
	public String aSpecialStair(final int width, final boolean arch) {
		if (arch) {
			final String trial = "Der Eingang";
			return trial.length() <= width ? trial : "Eingang";
		} else {
			final String trial = "Der Ausgang";
			return trial.length() <= width ? trial : "Ausgang";
		}
	}

	@Override
	public String aDoor(final boolean closed) {
		return "Eine " + (closed ? "verschlossene " : EMPTY_STRING) + "Tür.";
	}

	@Override
	public String yourTeammateLikesThisCaress() {
		return "Hm, deinem Mitspieler gefällt die Umarmung.";
	}

	@Override
	public String health() {
		return "Gesundheit";
	}

	@Override
	public String youWield(final IWeapon item, final boolean rightHand) {
		String nounMarker = EMPTY_STRING;
		switch (getGender(item.getWeaponKind())) {
			case MALE:
				nounMarker = " den ";
				break;
			case FEMALE:
				nounMarker = " die ";
				break;
			case NEUTER:
				nounMarker = " das ";
				break;
		}
		final String base = "Du führst" + nounMarker + presentWeaponKind(item.getWeaponKind());
		if (rightHand) {
			return base;
		} else {
			return base + " in deiner linken Hand";
		}
	}

	@Override
	public String youPut(final IArmor item) {
		final StringBuilder builder = new StringBuilder("Du legst dir ");
		builder.append(getArticle(getGender(item), Case.ACCUSATIVE));
		builder.append(SPACE);
		builder.append(presentArmorKind(item.getArmorKind()));
		builder.append(" an.");
		return builder.toString();
	}

	@Override
	public String youStrapOnYourArm(final Shield s, final boolean rightHand) {
		final StringBuilder result = new StringBuilder("Du schnallst dir ");
		final ShieldKind kind = s.getShieldKind();
		result.append(getArticle(getGender(kind), Case.ACCUSATIVE));
		result.append(SPACE);
		result.append(presentShieldKind(kind));
		result.append(" an deinen Unterarm.");
		return result.toString();
	}

	@Override
	public String youEquip(final Item item, final boolean rightHand) {
		switch (item.getItemKind()) {
			case ARMOR:
				return youPut((IArmor) item);
			case SHIELD:
				return youStrapOnYourArm((Shield) item, rightHand);
			case BOMB:
			case POTION:
			case RUNIC:
				/*
				 * Should not happen, because runics cannot make it to the
				 * inventory and potions/bombs cannot be equipped
				 */
				return EMPTY_STRING;
			case WEAPON:
				return youWield((IWeapon) item, rightHand);
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public String youUnequip(final Item item) {
		switch (item.getItemKind()) {
			case ARMOR:
			case SHIELD:
				final StringBuilder builder = new StringBuilder("Du legst ");
				builder.append(getArticle(getGender(item), Case.ACCUSATIVE));
				builder.append(SPACE);
				builder.append(getSimpleNounPhrase(item));
				builder.append(" ab");
				return builder.toString();
			case BOMB:
				return "You're not supposed to unequip a bomb. This is a bug.";
			case POTION:
				return "You're not supposed to unequip a potion. This is a bug.";
			case RUNIC:
				return "You're not supposed to unequip a runic. This is a bug.";
			case WEAPON:
				final IWeapon w = (IWeapon) item;
				final WeaponKind wk = w.getWeaponKind();
				switch (wk) {
					case DAGGER:
						return "Du steckst deinen Dolch zurück in seine Hülle.";
					case SWORD:
						return "Du steckst dein Schwert zurück in seine Scheide.";
					case FALCHION:
						return "Du steckst deinen Falchion zurück in seine Hülle.";
					case AXE:
					case GREAT_AXE:
						return "Du legst dir deine " + presentWeaponKind(wk) + " über den Rücken.";
					case HAMMER:
					case WARHAMMER:
						return "Du schnallst dir deinen " + presentWeaponKind(wk) + " an deine Seite.";
					case MONSTER_ONLY:
						/* Should not happen */
						return "You cut your claws";
				}
				throw Utils.newUnmatchedISE(wk);
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public String youCannotEquip(final Item i) {
		final StringBuilder builder = new StringBuilder("Du kannst ");
		builder.append(getArticle(getGender(i), Case.NOMINATIVE));
		builder.append(SPACE);
		builder.append(getSimpleNounPhrase(i));
		builder.append(" nicht anlegen.");
		return builder.toString();
	}

	@Override
	public String youCannotUnequip(final Item i, boolean cursed) {
		final StringBuilder builder = new StringBuilder("Du kannst ");
		builder.append(getArticle(getGender(i), Case.NOMINATIVE));
		builder.append(SPACE);
		builder.append(getSimpleNounPhrase(i));
		builder.append(" nicht ablegen");
		if (cursed)
			builder.append(", because it is cursed");
		builder.append(".");
		return builder.toString();
	}

	@Override
	public String youCannotWield(final IWeapon i) {
		final StringBuilder builder = new StringBuilder("Du kannst ");
		builder.append(getArticle(getGender(i), Case.NOMINATIVE));
		builder.append(SPACE);
		builder.append(getSimpleNounPhrase(i));
		builder.append(" nicht führen.");
		return builder.toString();
	}

	@Override
	public String youPickup(final Item item) {
		return pickUp(true, EMPTY_STRING, item) + " auf.";
	}

	@Override
	public String youDrop(final Item i) {
		final StringBuilder builder = new StringBuilder("Du lässt ");
		builder.append(getArticle(getGender(i), Case.NOMINATIVE));
		builder.append(SPACE);
		builder.append(getSimpleNounPhrase(i));
		builder.append(" fallen.");
		return builder.toString();
	}

	@Override
	public String youCannotUnequipNorDrop(final Item item) {
		final StringBuilder builder = new StringBuilder("Du kannst dies");
		Gender g = null;
		String s = null;
		final ItemKind itemKind = item.getItemKind();
		switch (itemKind) {
			case RUNIC:
				/*
				 * Should not happen, as runics should not make it to the
				 * inventory. Not crashing though, this is for display only
				 */
				return EMPTY_STRING;
			case BOMB:
				g = getGender(item);
				s = fullBombName(((Bomb) item).getBombKind());
				break;
			case POTION:
				g = getGender(item);
				s = fullPotionName(((Potion) item).getPotionKind());
				break;
			case ARMOR:
			case SHIELD:
			case WEAPON:
				g = getGender(itemKind);
				s = present(itemKind);
				break;
			default:
				throw Utils.newUnmatchedISE(itemKind);
		}
		builder.append(declination(g, Case.ACCUSATIVE));
		builder.append(SPACE);
		builder.append(s);
		builder.append(" weder ablegen noch fallen lassen.");
		return builder.toString();
	}

	@Override
	public String kills(final IAnimateElement dealer, final MKind killed) {
		final String article = getArticle(getGender(killed), Case.NOMINATIVE);
		final String monster = presentMonsterKind(killed);
		final StringBuilder builder = new StringBuilder();
		if (dealer.isPlayer()) {
			builder.append("Du tötest ");
			builder.append(article);
			builder.append(SPACE);
			builder.append(monster);
			builder.append(DOT);
		} else {
			builder.append(capitalize(article));
			builder.append(SPACE);
			builder.append(monster);
			builder.append(" tötet dich.");
		}
		return builder.toString();
	}

	@Override
	public String youDie() {
		return "Du stöhnst noch einmal auf, bevor du stirbst…";
	}

	@Override
	public String firstKill() {
		return "Du hast das erste Blut vergossen.";
	}

	@Override
	public String pickUpOnRack(final boolean you, final String name, final Item item) {
		return pickUp(you, name, item) + " vom Regal auf.";
	}

	private final String pickUp(final boolean you, final String name, final Item item) {
		final StringBuilder builder = new StringBuilder();
		if (you) {
			builder.append("Du sammelst ");
		} else {
			builder.append(name);
			builder.append(" sammelt ");
		}
		builder.append(getArticle(getGender(item), Case.ACCUSATIVE));
		builder.append(SPACE);
		builder.append(getSimpleNounPhrase(item));
		final int nbRunics = Item.Util.nbNonVanillaRunics(item);
		if (nbRunics > 0) {
			builder.append(" (");
			builder.append(nbRunics);
			if (nbRunics == 1) {
				builder.append(" Rune");
			} else {
				builder.append(" Runen");
			}
			builder.append(")");
		}
		builder.append(DOT);
		return builder.toString();
	}

	@Override
	public String theChestIsEmpty() {
		return "Die Truhe ist leer.";
	}

	@Override
	public String theChestIsOpenedAlready() {
		return "Die Truhe ist schon offen.";
	}

	@Override
	public String slowlyOpenTheChestAndFind(/* @Nullable */final Item item) {
		if (item == null) {
			return "Du öffnest langsam die Truhe und entdeckst, das sie leer ist.";
		} else {
			final StringBuilder builder = new StringBuilder("Du öffnest langsam die Truhe und findest ");
			builder.append(single(getGender(item), Case.ACCUSATIVE));
			builder.append(SPACE);
			builder.append(getSimpleNounPhrase(item));
			builder.append(DOT);
			return builder.toString();
		}
	}

	@Override
	public String aChest(final boolean open) {
		return open ? "Eine offene Truhe" : "Eine geschlossene Truhe";
	}

	@Override
	public String youStepOnGrass() {
		return "Du trittst auf kurzes Grass.";
	}

	@Override
	public String youStepOnRubble() {
		return "Du trittst auf Schutt.";
	}

	@Override
	public String someoneSteppedOnGrass(final int level) {
		if (level == 0) {
			return "Ist schon jemand auf disees Stück Grass getreten?";
		} else if (level == 1) {
			return "Jemand ist schon auf dieses Stück Grass getreten.";
		} else if (level == 2) {
			return "Du trittst auf ausgetretes Grass.";
		} else {
			/* Should not happen */
			Global.errLog(Tags.INFOS,
					"Unexpected state in " + getClass().getSimpleName() + ".someoneSteppedOnGrass");
			return null;
		}
	}

	@Override
	public IColoredString<IColor> putRunicOfOn(final IRunic.RunicKind runic) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		/*
		 * This, for example, generates: "Put force runic on:" with "force"
		 * being colored
		 */
		result.append("Benutze ", null); /* Use default color */
		result.append(fullRunicName(runic),
				runic.getColor()); /* Use the runic's own color */
		result.append(" mit:", null); /* Use default color */
		return result;
	}

	@Override
	public String unequip() {
		return "Ablegen:";
	}

	@Override
	public String aHazeCoalescesAround(final Item item, final RunicKind runic) {
		final StringBuilder builder = new StringBuilder("Ein ");
		builder.append(colorOf(runic, Gender.MALE));
		builder.append(" Nebel verschmilzt mit ");
		builder.append(your(getGender(item), Case.DATIVE));
		builder.append(SPACE);
		builder.append(getSimpleNounPhrase(item));
		builder.append(DOT);
		return builder.toString();
	}

	@Override
	public String yourItemRusts(final Item item) {
		final StringBuilder builder = new StringBuilder(capitalize(your(getGender(item), Case.NOMINATIVE)));
		builder.append(SPACE);
		builder.append(getSimpleNounPhrase(item));
		builder.append(" rostet!");
		return builder.toString();
	}

	@Override
	public String dealtDamageWithTo(final IAnimateElement attacker, /* @Nullable */final IWeapon w,
			final IAnimateElement attacked, final boolean kill) {
		final StringBuilder result = new StringBuilder();
		if (attacker.isPlayer()) {
			final MKind kind = attacked.getMonsterKind();
			final Gender gender = getGender(kind);
			result.append("Du ");
			if (w == null) {
				/* No weapon: fists */
				result.append("schlägst");
			} else {
				switch (w.getWeaponKind()) {
					case AXE:
					case GREAT_AXE:
						result.append("hackst");
						break;
					case DAGGER:
						result.append("stichst");
						break;
					case FALCHION:
					case SWORD:
						result.append("schneidest");
						break;
					case HAMMER:
					case WARHAMMER:
						result.append("zerstrümmerst");
						break;
					case MONSTER_ONLY:
						result.append("beißt");
						break;
				}
			}
			result.append(SPACE);
			result.append(getArticle(gender, Case.ACCUSATIVE));
			result.append(SPACE);
			result.append(presentMonsterKind(kind));
			if (kill) {
				result.append(" und tötest ");
				result.append(it(gender));
			}
		} else {
			final MKind kind = attacker.getMonsterKind();
			final Gender gender = getGender(kind);
			result.append(capitalize(getArticle(gender, Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(kind));
			result.append(SPACE);
			switch (kind) {
				case GOBLIN:
				case GOBLIN_LEADER:
				case GOBLIN_NECROMANCER:
					/* TODO Those two added by smelC */
				case GREEN_BABY_DRAGON:
				case BLUE_BABY_DRAGON:
				case SKELETON:
					result.append("schneidet");
					break;
				case GOBLIN_NINJA:
					result.append("sticht");
					break;
				case MUD_GOLEM:
					result.append("schlägt");
					break;
				case KOBOLD:
				case ORC:
				case ORC_SHAMAN:
				case ORC_WITCH:
				case PLAYER:
					result.append("trifft");
					break;
				case CHAOS_DOG:
				case RAT:
				case RAT_LEADER:
					result.append("beißt");
					break;
				case BLACK_SPIDER:
				case PINK_SPIDER:
				case WHITE_SPIDER:
					result.append("sticht");
					break;
				case URUK_HAI:
					result.append("schlägt");
					break;
			}
			result.append(" dich");
			if (kill) {
				result.append(" zu Tode");
			}
		}
		result.append(DOT);
		return result.toString();
	}

	@Override
	public String disappearsIntoTheVoid(final IAnimateElement ae) {
		if (ae.isPlayer()) {
			return "Du verschwindest in die Leere!";
		} else {
			final StringBuilder result = new StringBuilder();
			final MKind monsterKind = ae.getMonsterKind();
			result.append(capitalize(getArticle(getGender(monsterKind), Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(monsterKind));
			result.append(" verschwindet in die Leere.");
			return result.toString();
		}
	}

	@Override
	public String landsABlowOnAndDisappearsIntoTheVoid(final IAnimateElement hit, final boolean armorOrShield,
			final IAnimateElement dealer) {
		final StringBuilder result = new StringBuilder();
		final boolean isPlayer = hit.isPlayer();
		if (isPlayer) {
			result.append("Du");
			result.append(" landest");
		} else {
			final MKind kind = hit.getMonsterKind();
			final Gender gender = getGender(kind);
			result.append(capitalize(getArticle(gender, Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(kind));
			result.append(" landet");
		}
		result.append(" einen Schlag auf ");
		final ItemKind target = armorOrShield ? ItemKind.ARMOR : ItemKind.SHIELD;
		final Gender genderTarget = getGender(target);
		if (dealer.isPlayer()) {
			result.append(your(genderTarget, Case.ACCUSATIVE));
			result.append(SPACE);
			result.append(present(target));
		} else {
			result.append(getArticle(genderTarget, Case.ACCUSATIVE));
			result.append(SPACE);
			result.append(present(target));
			// TODO proper declination with usage of genitive
			result.append(" von ");
			result.append(presentMonsterKind(dealer.getMonsterKind()));
		}
		result.append(" und ");
		result.append(isPlayer ? "verschwindest" : "verschwindet");
		result.append(" in die Leere!");
		return result.toString();
	}

	@Override
	public String blownAwayByWeapon(final IAnimateElement pushed, final IAnimateElement pusher,
			final IWeapon w) {
		final StringBuilder result = new StringBuilder();
		final MKind pusherKind = pusher.getMonsterKind();
		final boolean pusherIsPlayer = pusher.isPlayer();
		if (pushed.isPlayer()) {
			result.append("Du wirst durch den Schlag von ");
			if (pusherIsPlayer) {
				result.append(pusher.getName());
			}
		} else {
			final MKind pushedKind = pushed.getMonsterKind();
			result.append(capitalize(getArticle(getGender(pushedKind), Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(pushedKind));
			result.append(" wird durch den Schlag von ");
			if (pusherIsPlayer) {
				result.append("deiner ");
				result.append(presentWeaponKind(w.getWeaponKind()));
			}
		}
		if (!pusherIsPlayer) {
			result.append(getArticle(getGender(pusherKind), Case.DATIVE));
			result.append(SPACE);
			addDeclinatedMonsterName(result, presentMonsterKind(pusherKind));
		}
		result.append(" zurückgestoßen.");
		return result.toString();
	}

	@Override
	public String blownAwayByArmorOrShieldForce(final IAnimateElement pushed, final IAnimateElement defender,
			final Item i) {
		final StringBuilder result = new StringBuilder();
		final boolean isPlayerPushed = pushed.isPlayer();
		final MKind pushedKind = pushed.getMonsterKind();
		final Gender pushedGender = getGender(pushedKind);
		final ItemKind itemKind = i.getItemKind();
		final Gender itemGender = getGender(itemKind);
		final MKind defenderKind = defender.getMonsterKind();
		if (isPlayerPushed) {
			result.append("Du landest");
		} else {
			result.append(capitalize(getArticle(pushedGender, Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(pushedKind));
			result.append(" landet");
		}
		result.append(" einen Treffer auf ");
		if (defender.isPlayer()) {
			result.append(your(itemGender, Case.DATIVE));
			result.append(SPACE);
			result.append(present(itemKind));
		} else {
			result.append(getArticle(itemGender, Case.DATIVE));
			result.append(SPACE);
			result.append(present(itemKind));
			result.append(" von ");
			result.append(getArticle(getGender(defenderKind), Case.DATIVE));
			result.append(SPACE);
			addDeclinatedMonsterName(result, presentMonsterKind(defenderKind));
		}
		result.append(" und ");
		if (isPlayerPushed) {
			result.append("du");
		} else {
			result.append(their(pushedGender, Case.NOMINATIVE));
		}
		result.append(isPlayerPushed ? " wirst" : " wird");
		result.append(" weg gestoßen!");
		return result.toString();
	}

	@Override
	public String isHitByALightning(final IAnimateElement hit, final boolean dies) {
		final MKind kind = hit.getMonsterKind();
		final StringBuilder builder = new StringBuilder(
				capitalize(getArticle(getGender(kind), Case.NOMINATIVE)));
		builder.append(SPACE);
		builder.append(presentMonsterKind(kind));
		builder.append(" wird durch einen Blitz getroffen");
		builder.append(dies ? " und stirbt." : DOT);
		return builder.toString();
	}

	@Override
	public String yourFooGlowsAsYouHitTheBlah(final IAnimateElement dealer, final IWeapon w,
			final RunicKind weakness, final IAnimateElement hit) {
		final WeaponKind weaponKind = w.getWeaponKind();
		final Gender weaponGender = getGender(weaponKind);
		final StringBuilder result = new StringBuilder();
		final boolean dealerIsPlayer = dealer.isPlayer();
		if (dealerIsPlayer) {
			result.append(capitalize(your(weaponGender, Case.NOMINATIVE)));
		} else {
			result.append(capitalize(getArticle(weaponGender, Case.NOMINATIVE)));
		}
		result.append(SPACE);
		result.append(presentWeaponKind(weaponKind));
		final MKind dealerMonsterKind = dealer.getMonsterKind();
		if (!dealerIsPlayer) {
			result.append(" von ");
			result.append(presentMonsterKind(dealerMonsterKind));
		}
		result.append(" glüht auf als ");
		if (hit.isPlayer()) {
			result.append(their(getGender(dealerMonsterKind), Case.NOMINATIVE));
			result.append(" dich trifft.");
		} else {
			result.append("als du ");
			final MKind hitMonsterKind = hit.getMonsterKind();
			result.append(getArticle(getGender(hitMonsterKind), Case.ACCUSATIVE));
			result.append(SPACE);
			result.append(presentMonsterKind(hitMonsterKind));
			result.append(" triffst.");
		}
		return result.toString();
	}

	@Override
	public String theFooGrimacesAsHeHitsTheDefenseOfBlah(final IAnimateElement attacker,
			final boolean armorOrShield, final IAnimateElement attacked) {
		final StringBuilder result = new StringBuilder();
		final boolean attackerIsPlayer = attacker.isPlayer();
		if (attackerIsPlayer) {
			result.append("Du zuckst vor Schmerzen zusammen als du einen Treffer auf ");
		} else {
			final MKind mk = attacker.getMonsterKind();
			result.append(capitalize(getArticle(getGender(mk), Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(mk));
			result.append(" zuckt vor Schmerzen zusammen als ");
			result.append(their(getGender(mk), Case.NOMINATIVE));
			result.append(" einen Treffer auf ");
		}
		final ItemKind ik = armorOrShield ? ItemKind.ARMOR : ItemKind.SHIELD;
		final Gender ikGender = getGender(ik);
		final String blocker = present(ik);
		if (attacked.isPlayer()) {
			result.append(your(ikGender, Case.DATIVE));
			result.append(SPACE);
			result.append(blocker);
		} else {
			result.append(getArticle(ikGender, Case.DATIVE));
			result.append(SPACE);
			result.append(blocker);
			result.append(" von ");
			result.append(presentMonsterKind(attacked.getMonsterKind()));
		}
		if (attackerIsPlayer) {
			result.append(" landest.");
		} else {
			result.append(" landet.");
		}
		return result.toString();
	}

	@Override
	public String theFooIsParalysed(final IAnimateElement ae) {
		if (ae.isPlayer()) {
			return "Du bist paralysiert!";
		} else {
			final StringBuilder result = new StringBuilder();
			final MKind monsterKind = ae.getMonsterKind();
			result.append(capitalize(getArticle(getGender(monsterKind), Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(monsterKind));
			result.append(" ist paralysiert.");
			return result.toString();
		}
	}

	@Override
	public String theFooHitsTheAmorPieceOfAndGetsParalysed(final IAnimateElement ae,
			final IAnimateElement defender, boolean armorOrShield) {
		/*
		 * TODO. smelC: I added parameter 'armorOrShield' since this method's
		 * writing.
		 */
		final StringBuilder result = new StringBuilder();
		final boolean playerIsAttacker = ae.isPlayer();
		if (playerIsAttacker) {
			result.append("Du triffst ");
		} else {
			final MKind kind = ae.getMonsterKind();
			result.append(capitalize(getArticle(getGender(kind), Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(kind));
			result.append(" trifft ");
		}
		if (defender.isPlayer()) {
			result.append("deinen Schild");
		} else {
			result.append("den Schild ");
			final MKind kind = defender.getMonsterKind();
			final Gender gender = getGender(kind);
			result.append(getArticle(gender, Case.GENITIVE));
			result.append(SPACE);
			addDeclinatedMonsterName(result, presentMonsterKind(kind));
			if (!Gender.FEMALE.equals(gender)) {
				result.append("s");
			}
		}
		result.append(playerIsAttacker ? " und wirst paralysiert!" : " und wird paralysiert!");
		return result.toString();
	}

	@Override
	public String feelHealthierAsFooWeaponSucksUpTheBlahLife(final IAnimateElement sucker, final IWeapon w,
			final IAnimateElement sucked) {
		final StringBuilder result = new StringBuilder();
		final MKind kindSucked = sucked.getMonsterKind();
		final MKind kindSucker = sucker.getMonsterKind();
		final Gender genderSucker = getGender(kindSucker);
		final boolean suckerIsPlayer = sucker.isPlayer();
		if (suckerIsPlayer) {
			result.append("Du");
		} else {
			result.append(capitalize(getArticle(genderSucker, Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(kindSucker));
		}
		result.append(suckerIsPlayer ? " siehst " : " sieht ");
		result.append("gesünder aus, als ");
		if (suckerIsPlayer) {
			result.append("dein");
		} else {
			result.append(Gender.FEMALE.equals(genderSucker) ? "ihr" : "sein");
		}
		final WeaponKind weaponKind = w.getWeaponKind();
		if (Gender.FEMALE.equals(getGender(weaponKind))) {
			result.append("e ");
		} else {
			result.append(SPACE);
		}
		result.append(presentWeaponKind(weaponKind));
		if (sucked.isPlayer()) {
			result.append(" dein Leben");
		} else {
			result.append(" das Leben ");
			final Gender genderSucked = getGender(kindSucked);
			result.append(getArticle(genderSucked, Case.GENITIVE));
			result.append(SPACE);
			addDeclinatedMonsterName(result, presentMonsterKind(kindSucked));
			if (!Gender.FEMALE.equals(genderSucked)) {
				result.append("s");
			}
		}
		result.append(" aufsaugt");
		result.append(DOT);
		return result.toString();
	}

	@Override
	public String feelHealthierAsFooDefenseBlocksABlow(final IAnimateElement sucker, final Item item,
			final IAnimateElement sucked) {
		// TODO
		final StringBuilder result = new StringBuilder();
		if (sucker.isPlayer()) {
			result.append("You feel healthier as ");
			if (sucked.isPlayer()) {
				result.append(sucked.getName());
			} else {
				result.append("the ");
				result.append(presentMonsterKind(sucked.getMonsterKind()));
			}
			result.append(" lands a blow on your ");
			result.append(presentItemUsingType(item));
		} else {
			result.append("The ");
			final MKind mkind = sucker.getMonsterKind();
			result.append(presentMonsterKind(mkind));
			result.append(" looks healthier as ");
			if (sucked.isPlayer()) {
				result.append("you land a blow on ");
			} else {
				result.append("the ");
				result.append(presentMonsterKind(sucked.getMonsterKind()));
				result.append("lands a blow on ");
			}
			result.append(mkind.isMale() ? "his" : "her");
			result.append(SPACE);
			result.append(presentItemUsingType(item));
		}
		return result.toString();
	}

	@Override
	public String theFooLooksSick(final IAnimateElement ae) {
		if (ae.isPlayer()) {
			return "Du fühlst dich krank.";
		} else {
			final StringBuilder result = new StringBuilder();
			final MKind monsterKind = ae.getMonsterKind();
			result.append(capitalize(getArticle(getGender(monsterKind), Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(monsterKind));
			result.append(" sieht krank aus.");
			return result.toString();
		}
	}

	@Override
	public String fooIsUnaffectedByBlah(final IAnimateElement ae, final RunicKind rk, final Item item,
			final IAnimateElement dealer) {
		// TODO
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
			case POTION:
			case RUNIC:
			case SHIELD:
				Global.errLog(Tags.INFOS, getClass().getSimpleName()
						+ ".fooIsUnaffectedByBlah: Not expecting this item kind: " + item.getItemKind());
				//$FALL-THROUGH$
			case WEAPON:
				result.append(getSimpleNounPhrase(item));
				break;
		}
		result.append(" of ");
		switch (rk) {
			case VANILLA:
				Global.errLog(Tags.INFOS,
						getClass().getSimpleName() + ".fooIsUnaffectedByBlah: Not expecting a boost runic");
				//$FALL-THROUGH$
			case FORCE:
			case LIGHTNING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case VAMPIRISM:
				result.append(presentRunicKind(rk));
				break;
			// case TROLL_SLAYING:
			case UNDEAD_SLAYING:
			case ORC_N_GOBS_SLAYING:
		    case DRAGON_SLAYING:
				result.append("slaying");
				break;
		}
		return result.toString();
	}

	@Override
	public String theFooDiesOfPoisoning(final IAnimateElement ae) {
		if (ae.isPlayer()) {
			return "Du stirbst an Vergiftung…";
		} else {
			final StringBuilder result = new StringBuilder();
			final MKind monsterKind = ae.getMonsterKind();
			result.append(capitalize(getArticle(getGender(monsterKind), Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(monsterKind));
			result.append(" stirbt an Vergiftung.");
			return result.toString();
		}
	}

	@Override
	public String crashesAgainstTheWall(final IAnimateElement dealer, final IAnimateElement blownAway,
			final boolean againstWall, final boolean dies) {
		// TODO
		if (againstWall) {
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
				result.append("you crash against the wall");
			} else {
				result.append("the ");
				result.append(presentMonsterKind(blownAway.getMonsterKind()));
				result.append(" crashes against the wall");
			}
			if (dies) {
				result.append(" and die");
				if (!blownAway.isPlayer()) {
					result.append("s");
				}
			}
			result.append("!");
			return result.toString();
		} else {
			if (dealer.isPlayer()) {
				return "The " + presentMonsterKind(blownAway.getMonsterKind()) + " is blown away by your hit";
			} else {
				return "You're blown away by the " + presentMonsterKind(blownAway.getMonsterKind())
						+ "'s blow";
			}
		}
	}

	@Override
	public String crashesAgainstThe(final IAnimateElement dealer, final IAnimateElement blownAway,
			final IAnimateElement crashedInto, final boolean dies, final boolean crashedIntoDies) {
		final StringBuilder result = new StringBuilder();
		// TODO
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
			result.append("you crash against ");
			if (crashedInto.isPlayer()) {
				result.append("him");
			} else {
				result.append("the ");
				result.append(presentMonsterKind(crashedInto.getMonsterKind()));
				if (crashedIntoDies) {
					if (dies) {
						result.append(" and you both die");
					} else {
						result.append(" and kill him");
					}
				} else {
					if (dies) {
						result.append(" and die");
					}
				}
			}
		} else {
			result.append("the ");
			result.append(presentMonsterKind(dealer.getMonsterKind()));
			result.append(" crashes against");
			if (crashedInto.isPlayer()) {
				result.append("you");
			} else {
				result.append("the ");
				result.append(presentMonsterKind(crashedInto.getMonsterKind()));
				if (crashedIntoDies) {
					if (dies) {
						result.append(" and they die");
					} else {
						result.append(" and kills him");
					}
				} else {
					if (dies) {
						result.append(" and dies");
					}
				}
			}
		}
		result.append("!");
		return result.toString();
	}

	@Override
	public String parry(final IAnimateElement parrier, final IAnimateElement attacker,
			/* @Nullable */final IWeapon w) {
		final StringBuilder builder = new StringBuilder();
		final MKind monsterKind = attacker.getMonsterKind();
		final Gender gender = getGender(monsterKind);
		if (parrier.isPlayer()) {
			builder.append("Du parierst den Schlag von ");
			// TODO ???
			// if (attacker.isPlayer()) {
			// builder.append(attacker.getName());
			// } else {
			builder.append(getArticle(gender, Case.DATIVE));
			builder.append(SPACE);
			builder.append(presentMonsterKind(monsterKind));
			// FIXME endung "goblin"+"s"
			// }
			builder.append("'s blow");
			if (w != null) {
				builder.append(" with your " + presentWeaponKind(w.getWeaponKind()));
			}
			return builder.toString();
		} else {
			// final StringBuilder builder = new StringBuilder("The ");
			builder.append(presentMonsterKind(parrier.getMonsterKind()));
			builder.append(" parries ");
			if (attacker.isPlayer()) {
				builder.append("your");
			} else {
				builder.append("the ");
				builder.append(presentMonsterKind(monsterKind));
				builder.append("'s");
			}
			builder.append(" blow");
			return builder.toString();
		}
	}

	@Override
	public String wakesUp(final IAnimateElement ae) {
		final StringBuilder builder = new StringBuilder();
		if (ae.isPlayer()) {
			builder.append(ae.getName());
		} else {
			final MKind monsterKind = ae.getMonsterKind();
			builder.append(capitalize(getArticle(getGender(monsterKind), Case.NOMINATIVE)));
			builder.append(SPACE);
			builder.append(presentMonsterKind(monsterKind));
		}
		builder.append(" wacht auf.");
		return builder.toString();
	}

	@Override
	public String wavesHisHandAndAFooAppear(final IAnimateElement caster, final MKind appear) {
		final StringBuilder result = wavesHisHands(caster);
		result.append(" und ");
		result.append(single(getGender(appear), Case.ACCUSATIVE));
		result.append(SPACE);
		result.append(presentMonsterKind(appear));
		result.append(" erscheint!");
		return result.toString();
	}

	@Override
	public String wavesHisHandAndAFooBloodLustGetsDecupled(final IAnimateElement caster,
			final IAnimateElement target) {
		final StringBuilder result = wavesHisHands(caster);
		result.append(" und die Blutlust ");
		if (target.isPlayer()) {
			result.append("von dir");
		} else {
			final MKind kind = target.getMonsterKind();
			final Gender g = getGender(kind);
			if (caster == target) {
				result.append("von ");
				result.append(their(g, Case.DATIVE));
			} else {
				result.append(getArticle(g, Case.DATIVE));
				result.append(SPACE);
				final String monster = presentMonsterKind(kind);
				addDeclinatedMonsterName(result, monster);
			}
		}
		result.append(" sieht verstärkt aus.");
		return result.toString();
	}

	@Override
	public String wavesHisHandAndAShieldCoalesesAround(final IAnimateElement caster,
			final IAnimateElement target) {
		final StringBuilder result = wavesHisHands(caster);
		result.append(" und ein Schild verschmilzt mit ");
		if (target.isPlayer()) {
			result.append("dir");
		} else {
			final MKind kind = target.getMonsterKind();
			final Gender g = getGender(kind);
			if (caster == target) {
				result.append(their(g, Case.DATIVE));
			} else {
				result.append(getArticle(g, Case.DATIVE));
				result.append(SPACE);
				final String monster = presentMonsterKind(kind);
				addDeclinatedMonsterName(result, monster);
			}
		}
		result.append(DOT);
		return result.toString();
	}

	@Override
	public String theNinjaUnravelsHisHidingCloak(final IAnimateElement ae) {
		final MKind kind = ae.getMonsterKind();
		final Gender gender = getGender(kind);
		final StringBuilder builder = new StringBuilder(capitalize(getArticle(gender, Case.NOMINATIVE)));
		builder.append(SPACE);
		builder.append(presentMonsterKind(kind));
		builder.append(" entfernt ");
		builder.append(Gender.FEMALE.equals(gender) ? "ihre" : "seine");
		builder.append(" Tarnung!");
		return builder.toString();
	}

	private StringBuilder wavesHisHands(final IAnimateElement caster) {
		final StringBuilder result = new StringBuilder();
		if (caster.isPlayer()) {
			result.append("Du winkst mit deiner Hand");
		} else {
			final MKind kind = caster.getMonsterKind();
			final Gender gender = getGender(kind);
			result.append(capitalize(getArticle(gender, Case.NOMINATIVE)));
			result.append(SPACE);
			result.append(presentMonsterKind(kind));
			result.append(" winkt mit ");
			result.append(their(gender, Case.GENITIVE));
			result.append(" Hand");
		}
		return result;
	}

	@Override
	public String inventoryIsFull() {
		return "Dein Inventar ist voll";
	}

	@Override
	public String cannotPickup(final Item.ItemKind ik, final int q) {
		final StringBuilder result = new StringBuilder("Du kannst kein");
		final String end = present(ik, q);
		if (q == -1) {
			result.append(declination(getGender(ik), Case.ACCUSATIVE));
			result.append(SPACE);
			result.append(end);
			if (startsWithVowel(end)) {
				result.append('n');
			}
		} else if (q == 0 || q == 1) {
			result.append("e ");
			result.append(end);
		} else {
			result.append("e zusätzlichen ");
			result.append(end);
			result.append(" mehr");
		}
		result.append(" aufheben.");
		return result.toString();
	}

	@Override
	public String cannotDrop(final Item.ItemKind ik, final boolean rightHere) {
		final StringBuilder builder = new StringBuilder("Du kannst ");
		builder.append(getArticle(getGender(ik), Case.ACCUSATIVE));
		builder.append(SPACE);
		builder.append(present(ik));
		builder.append(" nicht");
		if (rightHere) {
			builder.append(" hier");
		}
		builder.append(" ablegen.");
		return builder.toString();
	}

	@Override
	public String emptyInventory() {
		return "Leeres Inventar";
	}

	@Override
	public String xpotionsOf(final int quantity, final PotionKind pKind) {
		if (quantity == 1) {
			return "Ein " + fullPotionName(pKind);
		} else {
			return quantity + SPACE + fullPotionName(pKind, quantity);
		}
	}

	@Override
	public String yourWoundsInstantlyHeal() {
		return "Deine Wunden verheilen augenblicklich.";
	}

	@Override
	public String yourLifeIncreasesByFooPourcent(final int percent) {
		final StringBuilder result = new StringBuilder();
		result.append("Deine Gesundheit erhöht sich um ");
		result.append(percent);
		result.append("%.");
		return result.toString();
	}

	@Override
	public String forgettingAllYourWoundsYouEnterARagingFury() {
		return "Du vergisst alle deine Wunden und verfällst in blinde Rasesei.";
	}

	@Override
	public String youFeelNearbyCreaturesAndMagic() {
		return "Du fühlst die Gedanken von Monstern und die Magie von Gegenständen in deiner Nähe.";
	}

	@Override
	public String youBecomePermanentlyTelepathic() {
		return "Du wirst permanent telepathisch!";
	}

	@Override
	public String youBecomeColorblind() {
		return "Du wirst farbenblind!";
	}

	@Override
	public String theBombGoesBOOM(final Bomb b) {
		final BombKind bk = b.getBombKind();
		switch (bk) {
			case DYNAMITE:
				return "KABOOM! Die Dynamit-Bombe explodiert!";
			case PARALYSIS:
			case POISON:
				final StringBuilder builder = new StringBuilder("Die Dynamit-Bombe explodiert mit ");
				builder.append(colorOf(bk.getRunicKind(), Gender.MALE, Case.DATIVE));
				builder.append(" Rauch!");
				return builder.toString();
		}
		throw Utils.newUnmatchedISE(bk);
	}

	@Override
	public String theDynamitesBlowKills(final IAnimateElement killed) {
		if (killed.isPlayer()) {
			return "Die Explosion der Bombe tötet dich…";
		} else {
			final MKind kind = killed.getMonsterKind();
			final StringBuilder builder = new StringBuilder(
					capitalize(getArticle(getGender(kind), Case.NOMINATIVE)));
			builder.append(SPACE);
			builder.append(presentMonsterKind(kind));
			builder.append(" wird von der Explosion der Bombe getötet!");
			return builder.toString();
		}
	}

	@Override
	public String theDynamiteBlowsUp(final DestroyKind what) {
		switch (what) {
			case DOOR:
				return "Die Dynamit-Bombe sprengt die Tür!";
			case WALL:
				return "Die Wand wird durch die Dynamit-Bombe zerstört!";
		}
		throw Utils.newUnmatchedISE(what);
	}

	@Override
	public String someWeaponKind(final int enchantLevel, final IWeapon.WeaponKind wkind) {
		final Gender gender = getGender(wkind);
		final StringBuilder result = new StringBuilder(capitalize(single(gender, Case.NOMINATIVE)));
		final String end = presentWeaponKind(wkind);
		result.append(SPACE);
		if (enchantLevel != 0) {
			result.append(enchantLevel < 0 ? '-' : '+');
			result.append(Math.abs(enchantLevel));
			result.append(' ');
		}
		result.append(end);
		return result.toString();
	}

	@Override
	public String someArmorKind(final int level, final IArmor.ArmorKind akind) {
		final Gender gender = getGender(akind);
		final StringBuilder result = new StringBuilder(capitalize(single(gender, Case.NOMINATIVE)));
		final String end = presentArmorKind(akind);
		result.append(SPACE);
		if (level != 0) {
			result.append(level < 0 ? '-' : '+');
			result.append(Math.abs(level));
			result.append(' ');
		}
		result.append(end);
		return result.toString();
	}

	@Override
	public String someShieldKind(final int level, final ShieldKind sKind) {
		final Gender gender = getGender(sKind);
		final StringBuilder result = new StringBuilder(capitalize(single(gender, Case.NOMINATIVE)));
		final String end = presentShieldKind(sKind);
		result.append(SPACE);
		if (level != 0) {
			result.append(level < 0 ? '-' : '+');
			result.append(Math.abs(level));
			result.append(' ');
		}
		result.append(end);
		return result.toString();
	}

	@Override
	public String someRunic(final int howMany, final IRunic.RunicKind kind) {
		// Clément: I adapted this one myself, the plural should be handled TODO
		return howMany + fullRunicName(kind);
	}

	@Override
	public String someBombKind(final BombKind bk) {
		return "Eine " + fullBombName(bk);
	}

	@Override
	public String presentEffectKind(final TemporaryEffectKind tek) {
		switch (tek) {
			case BLOOD_LUST:
				return "Blutdurst";
			case FURY:
				return "Rage";
			case MONOCHROMATISM:
				return "Farbenblindheit";
			case ON_FIRE:
				return super.presentEffectKind(tek);
			case PARALYSIS:
				return "Paralysierung";
			case POISON:
				return "Gift";
			case PROTECTION:
				return "Schutz";
			case SPECIAL_ATTACK_COOLDOWN:
				return super.presentEffectKind(tek);
			case TELEPATHY:
				return "Telepathie";
		}
		throw Utils.newUnmatchedISE(tek);
	}

	private final String presentItemUsingType(final Item ik) {
		switch (ik.getItemKind()) {
			case BOMB:
				return presentBombKind(((Bomb) ik).getBombKind());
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

	private static final String presentWeaponKind(final IWeapon.WeaponKind wkind) {
		switch (wkind) {
			case AXE:
				return "Axt";
			case DAGGER:
				return "Dolch";
			case FALCHION:
				return "Falchion";
			case GREAT_AXE:
				return "Große Axt";
			case HAMMER:
				return "Hammer";
			case WARHAMMER:
				return "Kriegshammer";
			case MONSTER_ONLY:
				return "Seltsame Waffe";
			case SWORD:
				return "Schwert";
		}
		throw Utils.newUnmatchedISE(wkind);
	}

	final String presentArmorKind(final IArmor.ArmorKind akind) {
		switch (akind) {
			case BANDED_MAIL:
				return "Bänderpanzer";
			case CHAIN_MAIL:
				return "Kettenpanzer";
			case LEATHER:
				return "Lederrüstung";
			case PLATE:
				return "Plattenrüstung";
			case STUDDED_LEATHER:
				return "Beschlagene Lederrüstung";
			case SPLINT_MAIL:
				return "Schienenpanzer";
		}
		throw Utils.newUnmatchedISE(akind);
	}

	private static final String fullPotionName(final PotionKind pKind) {
		return fullPotionName(pKind, 1);
	}

	private static final String fullPotionName(final PotionKind pKind, final int quantity) {
		final StringBuilder builder = new StringBuilder(presentPotionKind(pKind));
		if (PotionKind.HEALTH.equals(pKind) || PotionKind.LIFE.equals(pKind)) {
			builder.append("s");
		}
		if (quantity < 2) {
			builder.append("-Trank");
		} else {
			builder.append("-Tränke");
		}
		return builder.toString();
	}

	static final String presentPotionKind(final PotionKind pKind) {
		switch (pKind) {
			case HEALTH:
				return "Gesundheit";
			case FURY:
				return "Rage";
			case LIFE:
				return "Leben";
			case TELEPATHY:
				return "Telepathie";
		}
		throw Utils.newUnmatchedISE(pKind);
	}

	private final String fullRunicName(final IRunic.RunicKind kind) {
		return presentRunicKind(kind) + "-Rune";
	}

	@Override
	public String presentRunicKind(final IRunic.RunicKind rkind) {
		switch (rkind) {
			case DRAGON_SLAYING:
			    return "Drachentöter";
			case FORCE:
				return "Kraft";
			case LIGHTNING:
				return "Blitzschlag";
			case ORC_N_GOBS_SLAYING:
				return "Plünderertöter";
			case PARALYSIS:
				return "Paralysierung";
			case POISON:
				return "Gift";
			case QUIETUS:
				return "Todesstoß";
			// case TROLL_SLAYING:
			// return "Trolltöter";
			case UNDEAD_SLAYING:
				return "Untotentöter";
			case VAMPIRISM:
				return "Vampirismus";
			case VANILLA:
				return "Booster";
		}
		throw Utils.newUnmatchedISE(rkind);
	}

	private static final String fullBombName(final BombKind bkind) {
		return presentBombKind(bkind) + (BombKind.PARALYSIS.equals(bkind) ? "s-Bombe" : "-Bombe");
	}

	static final String presentBombKind(final BombKind bkind) {
		switch (bkind) {
			case DYNAMITE:
				return "Dynamit";
			case PARALYSIS:
				return "Paralysierung";
			case POISON:
				return "Gift";
		}
		throw Utils.newUnmatchedISE(bkind);
	}

	private static final String presentShieldKind(final Shield.ShieldKind sk) {
		switch (sk) {
			case LIGHT_WOOD_SHIELD:
				return "Buckler";
			case MIDDLE_WOOD_SHIELD:
				return "Dreieckschild";
			case HEAVY_METAL_SHIELD:
				return "Normannenschild";
		}
		throw Utils.newUnmatchedISE(sk);
	}

	@Override
	public String presentPotionActionKind(final PotionActionKind pak) {
		switch (pak) {
			case DRINK:
				return "Trinken";
			case DROP:
				return "Fallen lassen";
		}
		throw Utils.newUnmatchedISE(pak);
	}

	@Override
	public String presentBombActionKind(final BombActionKind bak) {
		switch (bak) {
			case ACTIVATE:
				return "Aktivieren";
			case DROP:
				return "Fallen lassen";
		}
		throw Utils.newUnmatchedISE(bak);
	}

	@Override
	public String presentWeaponOrShieldActionKind(final WeaponOrShieldActionKind wak) {
		switch (wak) {
			case DROP:
				return "Fallen lassen";
			case UNEQUIP:
				return "Ablegen";
			case WIELD:
				return "Führen";
		}
		throw Utils.newUnmatchedISE(wak);
	}

	@Override
	public String presentArmorActionKind(final ArmorActionKind aak) {
		/*
		 * info: translation works only well for "heavy" armor types, so if you
		 * want to add something like rags it will sound a little off
		 */
		switch (aak) {
			case DROP:
				return "Fallen lassen";
			case EQUIP:
				return "Anlegen";
			case UNEQUIP:
				return "Ablegen";
		}
		throw Utils.newUnmatchedISE(aak);
	}

	private static final String present(final Item.ItemKind ik) {
		switch (ik) {
			case BOMB:
				return "Bombe";
			case RUNIC:
				return "Rune";
			case SHIELD:
				return "Schild";
			case ARMOR:
				return "Rüstung";
			case POTION:
				return "Trank";
			case WEAPON:
				return "Waffe";
		}
		throw Utils.newUnmatchedISE(ik);
	}

	private static final String present(final Item.ItemKind ik, final int q) {
		if (q < 2) {
			return present(ik);
		}
		switch (ik) {
			case BOMB:
				return "Bomben";
			case RUNIC:
				return "Runen";
			case SHIELD:
				return "Schilder";
			case ARMOR:
				return "Rüstungen";
			case POTION:
				return "Tränke";
			case WEAPON:
				return "Waffen";
		}
		throw Utils.newUnmatchedISE(ik);
	}

	private static final String colorOf(final IRunic.RunicKind kind) {
		switch (kind) {
			case DRAGON_SLAYING:
			    return "golden";
			case FORCE:
				return "pink";
			case LIGHTNING:
				return "blau";
			case POISON:
				return "grün";
			case QUIETUS:
				return "purpur";
			case VAMPIRISM:
				return "rot";
			case VANILLA:
				return "weiß";
			case UNDEAD_SLAYING:
				return "grau";
			case ORC_N_GOBS_SLAYING:
				return "grün";
			case PARALYSIS:
				return "pink";
			/*
			 * if you want to reintroduce this color it can have the same name
			 * in german
			 */
			// case TROLL_SLAYING:
			// return "dunkel grün";
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static final String colorOf(final IRunic.RunicKind kind, final Gender g) {
		String c = colorOf(kind);
		if (endsWithR(c)) {
			c = c + N;
		}
		switch (g) {
			case FEMALE:
				return c + E;
			case MALE:
				return c + ER;
			case NEUTER:
				return c + ES;
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static final String colorOf(final IRunic.RunicKind kind, final Gender g, final Case c) {
		final String s = colorOf(kind);
		final StringBuilder builder = new StringBuilder(s);
		if (endsWithR(s)) {
			builder.append(N);
		}
		builder.append(declination(g, c));
		return builder.toString();
	}

	private static final boolean startsWithVowel(final String s) {
		return !s.isEmpty() && isVowel(s.charAt(0));
	}

	private static final boolean isVowel(final char c) {
		return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'y';
	}

	private static final boolean endsWithR(final String s) {
		if (s.isEmpty()) {
			return false;
		}
		final char last = s.charAt(s.length() - 1);
		return last == 'r' || last == 'R';
	}

	private final String getSimpleNounPhrase(final Item item) {
		switch (item.getItemKind()) {
			case BOMB:
				return fullBombName(((Bomb) item).getBombKind());
			case RUNIC:
				return fullRunicName(((IRunic) item).getRunicKind());
			case SHIELD:
				return presentShieldKind(((Shield) item).getShieldKind());
			case WEAPON:
				return presentWeaponKind(((IWeapon) item).getWeaponKind());
			case POTION:
				final Potion p = (Potion) item;
				return fullPotionName(p.getPotionKind(), p.getQuantity());
			case ARMOR:
				return presentArmorKind(((IArmor) item).getArmorKind());
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	/*
	 * silly things related to german grammar following here. beware ye who
	 * enters...
	 */

	private static enum Gender {
		FEMALE, MALE, NEUTER
	}

	private static enum Case {
		ACCUSATIVE, DATIVE, GENITIVE, NOMINATIVE
	}

	private static final String getArticle(final Gender g, final Case c) {
		switch (g) {
			case FEMALE:
				if (Case.NOMINATIVE.equals(c) || Case.ACCUSATIVE.equals(c)) {
					return DIE;
				}
				return DER;
			case MALE:
				switch (c) {
					case ACCUSATIVE:
						return DEN;
					case DATIVE:
						return DEM;
					case GENITIVE:
						return DES;
					case NOMINATIVE:
						return DER;
				}
				throw Utils.newUnmatchedISE(c);
			case NEUTER:
				if (Case.NOMINATIVE.equals(c) || Case.ACCUSATIVE.equals(c)) {
					return DAS;
				}
				if (Case.DATIVE.equals(c)) {
					return DEM;
				}
				return DES;
		}
		return EMPTY_STRING;
	}

	@SuppressWarnings("unused")
	private static final String getArticlePlural(final Case c) {
		switch (c) {
			case ACCUSATIVE:
				return DIE;
			case DATIVE:
				return DEN;
			case GENITIVE:
				return DER;
			case NOMINATIVE:
				return DIE;
		}
		return EMPTY_STRING;
	}

	private static final Gender getGender(final Item item) {
		switch (item.getItemKind()) {
			case ARMOR:
				return getGender(((IArmor) item).getArmorKind());
			case BOMB:
				return Gender.FEMALE;
			case POTION:
				return Gender.MALE;
			case RUNIC:
				return Gender.FEMALE;
			case SHIELD:
				return getGender(((Shield) item).getShieldKind());
			case WEAPON:
				return getGender(((IWeapon) item).getWeaponKind());
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	private static final Gender getGender(final ItemKind kind) {
		switch (kind) {
			case ARMOR:
				return Gender.FEMALE;
			case BOMB:
				return Gender.FEMALE;
			case POTION:
				return Gender.MALE;
			case RUNIC:
				return Gender.FEMALE;
			case SHIELD:
				return Gender.MALE;
			case WEAPON:
				return Gender.FEMALE;
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static final Gender getGender(final MKind kind) {
		switch (kind) {
			case CHAOS_DOG:
			case GOBLIN:
			case GOBLIN_LEADER:
			case GOBLIN_NECROMANCER:
			case GOBLIN_NINJA:
			case GREEN_BABY_DRAGON:
			case BLUE_BABY_DRAGON:
			case MUD_GOLEM:
			case KOBOLD:
			case ORC:
			case ORC_SHAMAN:
				return Gender.MALE;
			case ORC_WITCH:
				return Gender.FEMALE;
			case URUK_HAI:
			case PLAYER:
				return Gender.MALE;
			case RAT:
			case RAT_LEADER:
				return Gender.FEMALE;
			case SKELETON:
				return Gender.NEUTER;
			case BLACK_SPIDER:
			case PINK_SPIDER:
			case WHITE_SPIDER:
				return Gender.FEMALE;
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static final Gender getGender(final ArmorKind kind) {
		switch (kind) {
			case BANDED_MAIL:
			case CHAIN_MAIL:
			case SPLINT_MAIL:
				return Gender.MALE;
			case LEATHER:
			case PLATE:
			case STUDDED_LEATHER:
				return Gender.FEMALE;
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static final Gender getGender(final IWeapon.WeaponKind kind) {
		switch (kind) {
			case AXE:
				return Gender.FEMALE;
			case DAGGER:
				return Gender.MALE;
			case FALCHION:
				return Gender.NEUTER;
			case GREAT_AXE:
				return Gender.FEMALE;
			case HAMMER:
				return Gender.MALE;
			case WARHAMMER:
				return Gender.MALE;
			case MONSTER_ONLY:
				return Gender.FEMALE;
			case SWORD:
				return Gender.NEUTER;
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static final Gender getGender(final Shield.ShieldKind kind) {
		switch (kind) {
			case LIGHT_WOOD_SHIELD:
				return Gender.MALE;
			case MIDDLE_WOOD_SHIELD:
				return Gender.NEUTER;
			case HEAVY_METAL_SHIELD:
				return Gender.NEUTER;
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static final String single(final Gender g, final Case c) {
		return "ein" + declination(g, c);
	}

	private static final String it(final Gender g) {
		switch (g) {
			case FEMALE:
				return "sie";
			case MALE:
				return "ihn";
			case NEUTER:
				return ES;
		}
		throw Utils.newUnmatchedISE(g);
	}

	private static final String your(final Gender g, final Case c) {
		return "dein" + declination(g, c);
	}

	private static final String their(final Gender g, final Case c) {
		switch (g) {
			case FEMALE:
				switch (c) {
					case ACCUSATIVE:
						return "sie";
					case DATIVE:
						return "ihr";
					case GENITIVE:
						return "ihrer";
					case NOMINATIVE:
						return "sie";
				}
				throw Utils.newUnmatchedISE(c);
			case MALE:
				switch (c) {
					case ACCUSATIVE:
						return "ihn";
					case DATIVE:
						return "ihm";
					case GENITIVE:
						return "seiner";
					case NOMINATIVE:
						return ER;
				}
				throw Utils.newUnmatchedISE(c);
			case NEUTER:
				switch (c) {
					case ACCUSATIVE:
						return ES;
					case DATIVE:
						return "ihm";
					case GENITIVE:
						return "seiner";
					case NOMINATIVE:
						return ES;
				}
				throw Utils.newUnmatchedISE(c);
		}
		throw Utils.newUnmatchedISE(g);
	}

	static final String declination(final Gender g, final Case c) {
		switch (g) {
			case FEMALE:
				switch (c) {
					case ACCUSATIVE:
						return E;
					case DATIVE:
						return ER;
					case GENITIVE:
						return ER;
					case NOMINATIVE:
						return E;
				}
				throw Utils.newUnmatchedISE(c);
			case MALE:
				switch (c) {
					case ACCUSATIVE:
						return EN;
					case DATIVE:
						return EM;
					case GENITIVE:
						return ES;
					case NOMINATIVE:
						return EMPTY_STRING;
				}
				throw Utils.newUnmatchedISE(c);
			case NEUTER:
				switch (c) {
					case ACCUSATIVE:
						return EMPTY_STRING;
					case DATIVE:
						return EM;
					case GENITIVE:
						return ES;
					case NOMINATIVE:
						return EMPTY_STRING;
				}
				throw Utils.newUnmatchedISE(c);
		}
		throw Utils.newUnmatchedISE(g);
	}

	private static final String capitalize(final String s) {
		return String.valueOf(s.charAt(0)).toUpperCase() + s.substring(1);
	}

	private static final String lowerCase(final String s) {
		return String.valueOf(s.charAt(0)).toLowerCase() + s.substring(1);
	}

	/**
	 * converts "Schwarze Spinne" into "schwarzen Spinne" and appends it to
	 * {@link StringBuilder}
	 *
	 * @param result
	 * @param monster
	 */
	private static final void addDeclinatedMonsterName(final StringBuilder result, final String monster) {
		if (monster.contains(SPACE)) {
			final int index = monster.indexOf(SPACE);
			if ('e' == monster.charAt(index - 1)) {
				final String m = lowerCase(monster);
				result.append(m.substring(0, index));
				result.append(N);
				result.append(m.substring(index));
				return;
			}
		}
		result.append(monster);
	}

}
