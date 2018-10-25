package com.hgames.core.backend.tiles;

import static com.hgames.lib.Exceptions.newUnmatchedISE;

import java.util.EnumSet;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.InRightPartElement;
import com.hgames.core.Utils;
import com.hgames.core.color.IBloodSpatterColorProvider;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.gridelement.wall.Bookshelf;
import com.hgames.core.gridelement.wall.Stair;
import com.hgames.core.gridelement.wall.Stair.StairKind;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.persistent.BloodSpatterLevel;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public class TileMachine implements ITileMachine {

	protected final HTitle<?> title;

	public float rotation;
	private TileStack current;

	public TileMachine(HTitle<?> title) {
		this.title = title;
	}

	@Override
	public final HTitle<?> getTitle() {
		return title;
	}

	public final boolean invariant() {
		final Set<Tile> tiles = EnumSet.noneOf(Tile.class);
		boolean result = true;
		for (Potion potion : Potion.values()) {
			if (!tiles.add(getPotionTile(potion))) {
				Global.infoLog(Tags.RENDER, "two potions are mapped to the same tile");
				result &= false;
			}
		}
		return result;
	}

	@Override
	public final void push(Tile tile) {
		if (current == null)
			Global.errLog(Tags.RENDER, "Cannot draw tile: " + tile);
		else
			current.push(tile);
	}

	@Override
	public final void pushAnimate(IAnimate animate) {
		final MKind mkind = animate.getMonsterKind();
		if (mkind == MKind.PLAYER)
			push(Tile.MONSTER_SWORDMAN_BLUE);
		else
			push(mkind.toTile());
	}

	@Override
	public final void pushBarrel(BarrelKind barrelKind) {
		switch (barrelKind) {
		case DYNAMITE:  push(Tile.BARREL_DYNAMITE); return;
		case PARALYSIS: push(Tile.BARREL_PARALYSIS); return;
		case POISON:    push(Tile.BARREL_POISON); return;
		case VANILLA:   push(Tile.BARREL_VANILLA); return;
		}
		throw Exceptions.newUnmatchedISE(barrelKind);
	}

	@Override
	public final void pushBloodSpatter(int level, BloodSpatterLevel pref) {
		if (level == 0 || pref == BloodSpatterLevel.NONE)
			return;
		final Tile tile;
		final int length = IBloodSpatterColorProvider.Members.LEVELS.length;
		if (level <= (length / 3))
			tile = Tile.BLOOD_SPATTER;
		else if (level <= (2 * (length / 3)) || pref == BloodSpatterLevel.A_BIT)
			tile = Tile.BLOOD_SPATTER_MORE;
		else
			tile = Tile.BLOOD_SPATTER_MORE_MORE;
		push(tile);
	}

	@Override
	public final void pushBookshelf(Bookshelf bs) {
		push(bs.getItem() == null ? Tile.BOOKSHELF_EMPTY : Tile.BOOKSHELF_FILLED);
	}

	@Override
	public final void pushDoor(IDoor door) {
		push(door.requiresKey() ? Tile.DOOR_LOCKED : Tile.DOOR_OPENABLE);
	}

	@Override
	public final void pushGrassNeighbors(int bits) {
		switch (title.getKind()) {
		case DM:
			if (0 < bits)
				push(getAutoTiledGrass(bits));
			return;
		case RVE:
			push(Tile.GRASS);
			return;
		}
		throw Utils.newUnmatchedTitle(title);
	}

	@Override
	public final void pushItem(Item item) {
		switch (item.getItemKind()) {
		case ARMOR:
			push(getArmorTile((Armor) item));
			return;
		case BOMB:
			push(getBombTile((Bomb) item));
			return;
		case MISC:
			final MiscItem misc = (MiscItem) item;
			switch (misc.getMiscItemKind()) {
			case KEY:
				push(Tile.KEY_0);
				return;
			}
			throw newUnmatchedISE(misc.getMiscItemKind());
		case POTION:
			push(getPotionTile((Potion) item));
			return;
		case RING:
			push(getRingTile((Ring) item));
			return;
		case RUNIC:
			push(getRunicTile((IRunic) item));
			return;
		case SHIELD:
			push(getShieldTile((Shield) item));
			return;
		case SPELL:
			push(getSpellTile((Spell) item));
			return;
		case WEAPON:
			push(getWeaponTile((Weapon) item));
			return;
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	public final void pushRightPartElement(InRightPartElement rpe, IPixelsDrawingConfiguration cdc) {
		switch (rpe.getRightPartKind()) {
		case ALTAR:
		case BOOKSHELF:
		case CHEST:
		case FORGE:
		case ITEM_ON_RACK:
		case STAIR:
		case STATUE:
		case TEXT_NOTE:
			((IMapCell.Wall) rpe).pushTiles(this, cdc);
			return;
		case ANIMATE_ELEMENT:
			pushAnimate((IAnimate) rpe);
			return;
		case BARREL:
			break;
		case DOOR:
			break;
		case ITEM:
			pushItem((Item) rpe);
			return;
		}
		throw Exceptions.newUnmatchedISE(rpe.getRightPartKind());
	}

	@Override
	public final void pushStair(Stair stair) {
		final StairKind stairKind = stair.getStairKind();
		push(Tile.VANILLA_WALL);
		switch (stairKind) {
		case ARCH:
			push(Tile.ARCH);
			return;
		case DOWN:
			push(Tile.STAIR_DOWN);
			return;
		case ESCAPE:
			push(Tile.ESCAPE);
			return;
		case UP:
			push(Tile.STAIR_UP);
			return;
		}
		throw Exceptions.newUnmatchedISE(stairKind);
	}

	@Override
	public void pushTrap(Trap trap) {
		if (trap.isKnown())
			push(trap.getTrapKind().isSmall() ? Tile.TRAP_SMALL : Tile.TRAP_LARGE);
	}

	public final void setCurrentStack(TileStack current) {
		this.current = current;
	}

	private Tile getAutoTiledGrass(int neighborsBits) {
		switch (neighborsBits) {
		case 1:
			return Tile.GRASS_BORDER_EXCEPT_NORTH;
		case 2:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH;
		case 3:
			return Tile.GRASS_BORDER_EAST_WEST;
		case 4:
			return Tile.GRASS_BORDER_EXCEPT_WEST;
		case 5:
			// north west corner could be carved
			return Tile.GRASS_BORDER_SOUTH_EAST;
		case 6:
			// south west corner could be carved
			return Tile.GRASS_BORDER_NORTH_EAST;
		case 7:
			return Tile.GRASS_BORDER_EAST;
		case 8:
			return Tile.GRASS_BORDER_EXCEPT_EAST;
		case 9:
			return Tile.GRASS_BORDER_SOUTH_WEST;
		case 10:
			return Tile.GRASS_BORDER_NORTH_WEST;
		case 11:
			return Tile.GRASS_BORDER_WEST;
		case 12:
			return Tile.GRASS_BORDER_NORTH_SOUTH;
		case 13:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_EAST_WEST;
		case 14:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH_EAST_WEST;
		case 15:
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		case 21:
			return Tile.GRASS_BORDER_SOUTH_EAST;
		case 23:
			return Tile.GRASS_BORDER_EAST;
		case 29:
			// north east corner could be carved
			return Tile.GRASS_BORDER_SOUTH;
		case 41:
			return Tile.GRASS_BORDER_SOUTH_WEST;
		case 43:
			// south east corner could be carved
			return Tile.GRASS_BORDER_WEST;
		case 45:
			// north west corner could be carved
			return Tile.GRASS_BORDER_SOUTH;
		case 47:
			// all corners except north east could be carved
			return Tile.GRASS;
		case 61:
			return Tile.GRASS_BORDER_SOUTH;
		case 63:
			// south corners could be carved
			return Tile.GRASS;
		case 70:
			return Tile.GRASS_BORDER_NORTH_EAST;
		case 71:
			// north west corner could be carved
			return Tile.GRASS_BORDER_EAST;
		case 78:
			return Tile.GRASS_BORDER_NORTH;
		case 79:
			// north corners and south east corner could be carved
			return Tile.GRASS;
		case 87:
			return Tile.GRASS_BORDER_EAST;
		case 95:
			// east corners could be carved
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		case 127:
			// south east corner could be carved
			return Tile.GRASS;
		case 138:
			return Tile.GRASS_BORDER_NORTH_WEST;
		case 139:
			// north east corner could be carved
			return Tile.GRASS_BORDER_WEST;
		case 142:
			// north west corner could be carved
			return Tile.GRASS_BORDER_NORTH;
		case 171:
			return Tile.GRASS_BORDER_WEST;
		case 175:
			// west corners could be carved
			return Tile.GRASS;
		case 191:
			// north west corner could be carved
			return Tile.GRASS;
		case 206:
			return Tile.GRASS_BORDER_NORTH;
		case 207:
			// north corners could be carved
			return Tile.GRASS;
		case 223:
			// north east corner could be carved
			return Tile.GRASS;
		case 239:
			// north west corner could be carved
			return Tile.GRASS;
		case 255:
			return Tile.GRASS;
		default:
			Global.errLog(Tags.RENDER, "Unexpected value of grasss neighbors bits: " + neighborsBits);
			return Tile.GRASS_BORDER_ALL;
		}
	}

	private static Tile getArmorTile(Armor armor) {
		switch (armor.getArmorKind()) {
		case CHAIN_MAIL:
			return Tile.ARMOR_CHAIN_MAIL;
		case LEATHER:
			return Tile.ARMOR_LEATHER;
		case MONSTER_ONLY:
			Global.errLog(Tags.RENDER, "Tile of monsters' armor should not be requested");
			return Tile.ARMOR_LEATHER;
		case PLATE_ARMOR:
			return Tile.ARMOR_PLATE;
		case HAUBERK:
			return Tile.ARMOR_HAUBERK;
		case STUDDED_LEATHER:
			return Tile.ARMOR_STUDDED_LEATHER;
		}
		throw Exceptions.newUnmatchedISE(armor.getArmorKind());
	}

	private static Tile getBombTile(Bomb bomb) {
		switch (bomb.getBombKind()) {
		case DYNAMITE:
			return Tile.FLASK_YELLOW;
		case PARALYSIS:
			return Tile.FLASK_PURPLE;
		case POISON:
			// (MISSING-TILE) I should craft a green one
			return Tile.FLASK_BROWN;
		}
		throw Exceptions.newUnmatchedISE(bomb.getBombKind());
	}

	private static Tile getPotionTile(Potion potion) {
		switch (potion) {
		case FURY:
			return Tile.POTION_FURY;
		case HEALTH:
			return Tile.POTION_HEALTH;
		case LIFE:
			return Tile.POTION_LIFE;
		case MANY_COLORS:
			return Tile.POTION_MANY_COLORS;
		case NEGATION:
			return Tile.POTION_NEGATION;
		case POISON_IMMUNITY:
			return Tile.POTION_POISON_IMMUNITY;
		case STONE_HEART:
			return Tile.POTION_STONE_HEART;
		case TELEPATHY:
			return Tile.POTION_TELEPATHY;
		}
		throw newUnmatchedISE(potion);
	}

	private static Tile getRingTile(Ring ring) {
		switch (ring.getRingKind()) {
		case AWARENESS:
			return Tile.RING_CIRCLE_PURPLE;
		case DEXTERITY:
			return Tile.RING_GOLD;
		case SIGHT:
			return Tile.RING_CIRCLE_BLUE;
		case STRENGTH:
			return Tile.RING_SQUARE_RED;
		case TOUGHNESS:
			return Tile.RING_BRONZE;
		}
		throw newUnmatchedISE(ring.getRingKind());
	}

	private static Tile getRunicTile(IRunic runic) {
		switch (runic.getRunicKind()) {
		case DRAGON_SLAYING:
			return Tile.RUNIC_DRAGON_SLAYING;
		case FORCE:
			return Tile.RUNIC_FORCE;
		case LIGHTNING:
			return Tile.RUNIC_LIGHTNING;
		case ORC_N_GOBS_N_TROLLS_SLAYING:
			return Tile.RUNIC_ORC_N_GOBS_N_TROLLS_SLAYING;
		case PARALYSIS:
			return Tile.RUNIC_PARALYSIS;
		case POISON:
			return Tile.RUNIC_POISON;
		case QUIETUS:
			return Tile.RUNIC_QUIETUS;
		case UNDEAD_SLAYING:
			return Tile.RUNIC_UNDEAD_SLAYING;
		case VAMPIRISM:
			return Tile.RUNIC_VAMPIRISM;
		case VANILLA:
			return Tile.RUNIC_VANILLA;
		}
		throw newUnmatchedISE(runic.getRunicKind());
	}

	private static Tile getShieldTile(Shield shield) {
		switch (shield.getShieldKind()) {
		case HEAVY_METAL_SHIELD:
			return Tile.SHIELD_HEAVY;
		case LIGHT_WOOD_SHIELD:
			return Tile.SHIELD_LIGHT;
		case MIDDLE_WOOD_SHIELD:
			return Tile.SHIELD_MIDDLE;
		}
		throw newUnmatchedISE(shield.getShieldKind());
	}

	private static Tile getSpellTile(Spell spell) {
		if (spell.isBlank())
			return Tile.BOOK_GREY;
		else if (RunicKind.ofSpellKind(spell.getSpellKind()) == null)
			return Tile.BOOK_BROWN;
		else
			/* A spell corresponding to a runic */
			return Tile.BOOK_GREY_RED;

	}

	private static Tile getWeaponTile(Weapon weapon) {
		switch (weapon.getWeaponKind()) {
		case BATTLE_AXE: return Tile.WEAPON_BATTLE_AXE;
		case BOW: return Tile.WEAPON_BOW;
		case CANON:
			// (MISSING-TILE) but harmless (should not be shown)
			return Tile.BALL_RED;
		case CROSSBOW:
			// (MISSING-TILE) but harmless (should not be shown)
			return Tile.WEAPON_CROSSBOW;
		case DAGGER: return Tile.WEAPON_DAGGER;
		case FALCHION: return Tile.WEAPON_FALCHION;
		case GREAT_AXE: return Tile.WEAPON_GREAT_AXE;
		case BATTLE_HAMMER: return Tile.WEAPON_HAMMER;
		case SPEAR: return Tile.WEAPON_SPEAR;
		case LONG_BOW: return Tile.WEAPON_BOW_FANCIER;
		case MONSTER_ONLY:
			// (MISSING-TILE) but harmless (should not be shown)
			return Tile.BALL_RED;
		case MUSKET:
			// (MISSING-TILE) but harmless (should not be shown)
			return Tile.WEAPON_CROSSBOW_METAL;
		case SWORD:     return Tile.WEAPON_SWORD;
		case WARHAMMER: return Tile.WEAPON_WARHAMMER;
		}
		throw Exceptions.newUnmatchedISE(weapon.getWeaponKind());
	}
}
