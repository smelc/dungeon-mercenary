package com.hgames.core.backend.tiles;

import java.util.EnumSet;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.potion.Potion;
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
	public void pushItem(Item item) {
		switch (item.getItemKind()) {
		case ARMOR:
			break;
		case BOMB:
			break;
		case MISC:
			break;
		case POTION:
			push(getPotionTile((Potion) item));
			return;
		case RING:
			break;
		case RUNIC:
			break;
		case SHIELD:
			break;
		case SPELL:
			break;
		case WEAPON:
			break;
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	public void setCurrentStack(TileStack current) {
		this.current = current;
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
		throw Exceptions.newUnmatchedISE(potion);
	}

}
