package com.hgames.shared.messages.english;

import java.util.Iterator;
import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.grid.ILevelColors.Layer;
import com.hgames.shared.gridelement.wall.Altar;
import com.hgames.shared.gridelement.wall.Altar.AltarKind;
import com.hgames.shared.gridelement.wall.Bookshelf;
import com.hgames.shared.gridelement.wall.Chest;
import com.hgames.shared.gridelement.wall.Forge;
import com.hgames.shared.gridelement.wall.ForgeKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IHelp;
import com.hgames.shared.team.Team;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishHelp implements IHelp {

	@Override
	public <T> List<IColoredString<IColor>> getHelp(HColorCenter<T> hcc) {
		final ColoredStringList<IColor> result = ColoredStringList.create();
		final Iterator<IColor> colorIt = Utils.newCyclingIterator(EnglishDescriptions.DIFFERENT_COLORS);
		assert colorIt.hasNext();
		addBasics(result, colorIt);
		result.addEmptyLine();
		addDungeonSymbols(hcc, result, colorIt);
		return result;
	}

	private void addBasics(ColoredStringList<IColor> result, Iterator<IColor> colorIt) {
		result.addColoredText("Basics", colorIt.next());
		result.addText(": You are the " + Constants.AT + ". ");
		result.addText("You move with the ");
		result.addColoredText("arrow keys", colorIt.next());
		result.addText(" (numpad works too) or the vim keys. ");
		result.addText("To ");
		result.addColoredText(" fight a monster", null); // colorIt.next());
		result.addText(" move towards him (bump into him). ");
		result.addText("To ");
		final IColor zc = colorIt.next();
		result.addColoredText(" adjust the display's size ", zc);
		result.addText("(");
		result.addColoredText("zoom in", zc);
		result.addText("/");
		result.addColoredText("zoom out", zc);
		result.addText(") press ");
		final IColor symc = colorIt.next();
		result.addColoredText("+", symc);
		result.addText(" or ");
		result.addColoredText("-", symc);
		result.addText(". ");
		result.addText("Your goal is to reach the dungeon's exit located in depth " + Level.MAX_DEPTH + ".");
	}

	private <T> void addDungeonSymbols(HColorCenter<T> hcc, ColoredStringList<IColor> result,
			Iterator<IColor> colorIt) {
		result.addColoredText("The dungeon", colorIt.next());
		result.addText(": ");
		result.addTextOnNewLine("  ");
		final ILevelColors<T> levelColors = hcc.getLevelColors();
		{
			addDisplayExplanation(result, "Walls", null, true, Constants.WALL,
					levelColors == null ? null : hcc.toIColor(levelColors.getWalls(Layer.FG).get(0)), false);
			startNewListItem(result);
			result.addColoredText("Floors", null);
			result.addText(" are depicted by " + Constants.DOT + " (i.e. by a dot). ");
		}
		{
			startNewListItem(result);
			addDisplayExplanation(result, "Grass", null, false, Constants.GRASS,
					levelColors == null ? null : hcc.toIColor(levelColors.getGrass(0)), false);
		}
		{
			startNewListItem(result);
			final IColor stairColor = hcc.toIColor(hcc.getArchOrEscapeOrStairColor());
			addDisplayExplanation(result, "A stair down", null, false, Constants.STAIR_DOWN, stairColor,
					false);
			addDisplayExplanation(result, "A stair up", null, false, Constants.STAIR_UP, stairColor, false);
		}
		{
			final Chest chest = new Chest(0, 0, Potions.getReadOnly(PotionKind.HEALTH));
			{
				startNewListItem(result);
				addDisplayExplanation(result, "A closed chest", null, false, Constants.CHEST_BLACK,
						hcc.toIColor(hcc.getFGColor(chest)), false);
				startNewListItem(result);
				chest.addOpenedBy(Team.PLAYER);
				addDisplayExplanation(result, "An open chest containing an item", null, false,
						Constants.CHEST_WHITE, hcc.toIColor(hcc.getFGColor(chest)), false);
				chest.removeItemFromChest();
				addDisplayExplanation(result, "An empty open chest", null, false, Constants.CHEST_WHITE,
						hcc.toIColor(hcc.getFGColor(chest)), false);
			}
			{
				startNewListItem(result);
				final Bookshelf bookshelf = new Bookshelf(0, 0, null);
				chest.addOpenedBy(Team.PLAYER);
				addDisplayExplanation(result, "A bookshelf", null, false, Constants.BOOKSHELF,
						hcc.toIColor(hcc.getFGColor(bookshelf)), false);
			}
		}
		{
			startNewListItem(result);
			result.addText("Shallow water is depicted by a light blue floor cell.");
			startNewListItem(result);
			result.addText("Deep water is depicted by ");
			result.addColoredText(String.valueOf(Constants.DEEP_WATER),
					levelColors == null ? null : hcc.toIColor(levelColors.getWater(false, Layer.BG, 0)));
			result.addText(" on a dark blue cell.");
		}
		{
			startNewListItem(result);
			result.addText("Pits are depicted by ");
			result.addColoredText(String.valueOf(Constants.CHASM),
					levelColors == null ? null : hcc.toIColor(levelColors.getChasm(Layer.FG)));
			result.addText(" (i.e. by a dark colon).");
			if (!false)
				result.addText(" ");
		}
		{
			startNewListItem(result);
			final AltarKind[] aks = AltarKind.values();
			for (int i = 0; i < aks.length; i++) {
				final AltarKind ak = aks[i];
				final Altar altar = new Altar(ak);
				result.addColoredText(String.valueOf(Constants.ALTAR), hcc.toIColor(hcc.getFGColor(altar)));
				if (i < aks.length - 1)
					result.addText(i < aks.length - 2 ? ", " : " and ");
			}
			result.addText(" represent altars.");
		}
		{
			startNewListItem(result);
			final ForgeKind[] fks = ForgeKind.values();
			for (int i = 0; i < fks.length; i++) {
				final ForgeKind fk = fks[i];
				final Forge forge = new Forge(fk);
				result.addColoredText(String.valueOf(Constants.FORGE), hcc.toIColor(hcc.getFGColor(forge)));
				if (i < fks.length - 1)
					result.addText(i < fks.length - 2 ? ", " : " and ");
			}
			result.addText(" represent forges.");
		}

		result.addEmptyLine();
		result.addText("To interact with a stair, a chest, a bookshelf, an altar, or a forge; bump into it.");
	}

	private void addDisplayExplanation(ColoredStringList<IColor> result, String what,
			/* @Nullable */ IColor whatColor, boolean plural, char c, /* @Nullable */ IColor charColor,
			boolean last) {
		result.addColoredText(what, whatColor);
		result.addText(" " + (plural ? "are" : "is") + " depicted by ");
		result.addColoredText(String.valueOf(c), charColor);
		result.addText(".");
		if (!last)
			result.addText(" ");
	}

	private void startNewListItem(ColoredStringList<?> buf) {
		buf.addTextOnNewLine("  ");
	}

}
