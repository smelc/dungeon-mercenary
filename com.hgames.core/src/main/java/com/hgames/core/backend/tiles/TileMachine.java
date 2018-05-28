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
		if (0 < bits)
			push(getGrass(bits));
	}

	private Tile getGrass(int neighborsBits) {
		switch (neighborsBits) {
		case 1:
			return Tile.GRASS_BORDER_EXCEPT_NORTH;
		case 4:
			return Tile.GRASS_BORDER_EXCEPT_SOUTH;
		case 5:
			return Tile.GRASS_BORDER_EAST_WEST;
		case 9:
			return Tile.GRASS_BORDER_EXCEPT_WEST;
		case 10:
			return Tile.GRASS_BORDER_SOUTH_EAST;
		case 13:
			return Tile.GRASS_BORDER_NORTH_EAST;
		case 14:
			return Tile.GRASS_BORDER_EAST;
		case 16:
			return Tile.GRASS_BORDER_EXCEPT_EAST;
		case 17:
			return Tile.GRASS_BORDER_SOUTH_WEST;
		case 20:
			return Tile.GRASS_BORDER_NORTH_WEST;
		case 25:
			return Tile.GRASS_BORDER_NORTH_SOUTH;
		case 26:
			return Tile.GRASS_BORDER_EXCEPT_NORTH_EAST_WEST;
		case 30:
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		case 35:
			return Tile.GRASS_BORDER_SOUTH_EAST;
		case 51:
			return Tile.GRASS_BORDER_SOUTH;
		case 53:
			return Tile.GRASS_BORDER_SOUTH_WEST;
		case 55:
			// both south corners and north_east corner could be carved
			return Tile.GRASS;
		case 57:
			// south east corner could be carved
			return Tile.GRASS_BORDER_WEST;
		case 62:
			return Tile.GRASS_BORDER_NORTH_EAST;
		case 63:
			return Tile.GRASS_BORDER_EAST;
		case 78:
			// south east corner could be carved
			return Tile.GRASS_BORDER_NORTH;
		case 84:
			return Tile.GRASS_BORDER_NORTH_WEST;
		case 85:
			// north east corner could be carved
			return Tile.GRASS_BORDER_WEST;
		case 87:
			return Tile.GRASS_BORDER_SOUTH;
		case 88:
			return Tile.GRASS_BORDER_EAST;
		case 91:
			// all except both south corners
			return Tile.GRASS;
		case 93:
			return Tile.GRASS_BORDER_NORTH;
		case 94:
			// both north corners as well as south west corner could be carved
			return Tile.GRASS;
		case 121:
			return Tile.GRASS_BORDER_WEST;
		case 130:
			// both west corners could be carved
			return Tile.GRASS;
		case 140:
			// all except south_east corner
			return Tile.GRASS;
		case 142:
			return Tile.GRASS_BORDER_NORTH;
		case 143:
			// all except both north corners
			return Tile.GRASS_BORDER_EXCEPT_CORNERS;
		case 155:
			// all except south_west corner
			return Tile.GRASS;
		case 168:
			// all except north_east corner
			return Tile.GRASS;
		case 179:
			// all except north_west corner
			return Tile.GRASS;
		case 204:
			return Tile.GRASS;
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
