package com.hgames.core.backend.tiles;

import static com.hgames.lib.Exceptions.newUnmatchedISE;

import java.util.EnumSet;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.IBloodSpatterColorProvider;
import com.hgames.core.gridelement.IAnimate;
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
import com.hgames.core.monster.MKind;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public class TileMachine implements ITileMachine {

	private TileStack current;

	public boolean invariant() {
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
	public void push(Tile tile) {
		if (current == null)
			Global.errLog(Tags.RENDER, "Cannot draw tile: " + tile);
		else
			current.push(tile);
	}

	@Override
	public void pushAnimate(IAnimate animate) {
		final MKind mkind = animate.getMonsterKind();
		if (mkind == MKind.PLAYER)
			push(Tile.SWORDMAN_BLUE);
		else
			push(mkind.toTile());
	}

	@Override
	public void pushBloodSpatter(int level) {
		if (level == 0)
			return;
		final Tile tile;
		final int length = IBloodSpatterColorProvider.Members.LEVELS.length;
		if (level <= (length / 3))
			tile = Tile.BLOOD_SPATTER;
		else if (level <= (2 * (length / 3)))
			tile = Tile.BLOOD_SPATTER_MORE;
		else
			tile = Tile.BLOOD_SPATTER_MORE_MORE;
		push(tile);
	}

	@Override
	public void pushGrassNeighbors(int bits) {
		push(getGrass(bits));
	}

	private Tile getGrass(int neighborsBits) {
		// 2 = 1
		// 8 = 2
		// 10 = 3
		// 11 = 4
		// 16 = 5
		// 18 = 6
		// 22 = 7
		// 24 = 8
		// 26 = 9
		// 27 = 10
		// 30 = 11
		// 31 = 12
		// 64 = 13
		// 66 = 14
		// 72 = 15
		// 74 = 16
		// 75 = 17
		// 80 = 18
		// 82 = 19
		// 86 = 20
		// 88 = 21
		// 90 = 22
		// 91 = 23
		// 94 = 24
		// 95 = 25
		// 104 = 26
		// 106 = 27
		// 107 = 28
		// 120 = 29
		// 122 = 30
		// 123 = 31
		// 126 = 32
		// 127 = 33
		// 208 = 34
		// 210 = 35
		// 214 = 36
		// 216 = 37
		// 218 = 38
		// 219 = 39
		// 222 = 40
		// 223 = 41
		// 248 = 42
		// 250 = 43
		// 251 = 44
		// 254 = 45
		// 255 = 46
		// 0 = 47
		switch (neighborsBits) {
		// First row
		// 2 = 1
		// 8 = 2
		// 10 = 3
		// 11 = 4
		// 16 = 5
		// 18 = 6
		// 22 = 7
		// 24 = 8
		case 2:
			return Tile.GRASS;
		case 8:
			return Tile.GRASS_BORDER_EXCEPT_NORTH;
		case 10:
			return Tile.GRASS_BORDER_EXCEPT_WEST;
		case 11:
		case 16:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_WEST;
		case 18:
			return Tile.GRASS_BORDER_EAST;
		case 22:
		case 24:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_EAST;
		// Second row
		// 26 = 9
		// 27 = 10
		// 30 = 11
		// 31 = 12
		// 64 = 13
		// 66 = 14
		// 72 = 15
		// 74 = 16
		case 26:
			return Tile.GRASS_BORDER_EXCEPT_EAST_WEST;
		case 27:
		case 30:
		case 31:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_EAST_WEST;
		case 64:
			return Tile.GRASS_BORDER_SOUTH;
		case 66:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH;
		case 72:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH;
		case 74:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH_WEST;
		// Third row
		// 75 = 17
		// 80 = 18
		// 82 = 19
		// 86 = 20
		// 88 = 21
		// 90 = 22
		// 91 = 23
		// 94 = 24
		case 75:
		case 70:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH_WEST;
		case 82:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH_EAST;
		case 86:
		case 88:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH_EAST;
		case 90:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH_EAST_WEST;
		case 91:
		case 94:
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		// Fourth row
		// 95 = 25
		// 104 = 26
		// 106 = 27
		// 107 = 28
		// 120 = 29
		// 122 = 30
		// 123 = 31
		// 126 = 32
		case 95:
		case 104:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH_WEST;
		case 106:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH_WEST;
		case 107:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH_WEST;
		case 120:
			return Tile.GRASS_BORDER_EXCEPT_EAST;
		case 122:
			return Tile.GRASS_BORDER_EXCEPT_NORTH;
		case 123:
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		case 126:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH_EAST;
		// Fifth row
		// 127 = 33
		// 208 = 34
		// 210 = 35
		// 214 = 36
		// 216 = 37
		// 218 = 38
		// 219 = 39
		// 222 = 40
		case 127:
		case 208:
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		case 210:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH_EAST;
		case 214:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH_EAST;
		case 216:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH_EAST;
		case 218:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH_EAST_WEST;
		case 219:
		case 222:
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		// Sixth row
		// 222 = 40
		// 223 = 41
		// 248 = 42
		// 250 = 43
		// 251 = 44
		// 254 = 45
		// 255 = 46
		// 0 = 47
		case 223:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_SOUTH_WEST;
		case 248:
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		case 250:
			return Tile.GRASS_BORDER_NORTH;
		case 251: // FIXME
		case 254: // FIXME
		case 255: // FIXME
			return Tile.GRASS;
		case 0:
			return Tile.GRASS_BORDER_ALL;
		default:
			Global.errLog(Tags.RENDER, "Unexpected value of neighbors bits: " + neighborsBits);
			return Tile.GRASS_BORDER_ALL;
		}
	}

	@Override
	public void pushItem(Item item) {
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
				push(Tile.KEY_GREY);
			}
			throw newUnmatchedISE(misc.getMiscItemKind());
		case POTION:
			push(getPotionTile((Potion) item));
			return;
		case RING:
			push(getRingTile((Ring) item));
			return;
		case RUNIC:
			/* (MISSING-TILE) */
			push(Tile.STONE_PRECIOUS_GREY);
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

	public void setCurrentStack(TileStack current) {
		this.current = current;
	}

	private static Tile getArmorTile(Armor armor) {
		switch (armor.getArmorKind()) {
		case BANDED_MAIL:
			return Tile.ARMOR_BANDED_MAIL;
		case CHAIN_MAIL:
			return Tile.ARMOR_CHAIN_MAIL;
		case LEATHER:
			return Tile.ARMOR_LEATHER;
		case PLATE:
			return Tile.ARMOR_PLATE;
		case SPLINT_MAIL:
			return Tile.ARMOR_SPLINT_MAIL;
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
			return Tile.POTION_CIRCLE_PURPLE;
		case HEALTH:
			return Tile.POTION_CIRCLE_RED;
		case LIFE:
			return Tile.POTION_CIRCLE_HANDLES_GREEN;
		case MANY_COLORS:
			return Tile.POTION_CIRCLE_GREY;
		case NEGATION:
			return Tile.POTION_SQUARE_BLUE;
		case POISON_IMMUNITY:
			return Tile.POTION_SQUARE_GREEN;
		case STONE_HEART:
			return Tile.POTION_CIRCLE_HANDLES_GREY;
		case TELEPATHY:
			return Tile.POTION_CIRCLE_BLUE;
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

	private static Tile getShieldTile(Shield shield) {
		switch (shield.getShieldKind()) {
		case HEAVY_METAL_SHIELD:
			return Tile.SHIELD_RECTANGULAR_RED_YELLOW;
		case LIGHT_WOOD_SHIELD:
			return Tile.SHIELD_CIRCLE_BROWN;
		case MIDDLE_WOOD_SHIELD:
			return Tile.SHIELD_TRIANGLE_BLUE_GREY;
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
		case AXE:
			return Tile.WEAPON_AXE;
		case BOW:
			return Tile.WEAPON_BOW;
		case CANON:
			// (MISSING-TILE)
			return Tile.BALL_RED;
		case CROSSBOW:
			// (MISSING-TILE)
			return Tile.WEAPON_CROSSBOW;
		case DAGGER:
			return Tile.WEAPON_DAGGER;
		case FALCHION:
			return Tile.WEAPON_FALCHION;
		case GREAT_AXE:
			return Tile.WEAPON_GREATAXE;
		case HAMMER:
			return Tile.WEAPON_HAMMER;
		case LONG_BOW:
			return Tile.WEAPON_BOW_FANCIER;
		case MONSTER_ONLY:
			// (MISSING-TILE) but harmless (should not be shown)
			return Tile.BALL_RED;
		case MUSKET:
			// (MISSING-TILE)
			return Tile.WEAPON_CROSSBOW_METAL;
		case SWORD:
			return Tile.WEAPON_SWORD;
		case WARHAMMER:
			return Tile.WEAPON_WARHAMMER;
		}
		throw Exceptions.newUnmatchedISE(weapon.getWeaponKind());
	}
}
