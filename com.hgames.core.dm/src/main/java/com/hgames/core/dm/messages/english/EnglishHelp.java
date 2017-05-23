package com.hgames.core.dm.messages.english;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.dm.IKeysInterpretation;
import com.hgames.core.dm.IKeysInterpretation.Action;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.ILevelColors;
import com.hgames.core.dm.grid.ILevelColors.Layer;
import com.hgames.core.dm.gridelement.floor.BarrelOnFloor;
import com.hgames.core.dm.gridelement.wall.Altar;
import com.hgames.core.dm.gridelement.wall.Altar.AltarKind;
import com.hgames.core.dm.gridelement.wall.Bookshelf;
import com.hgames.core.dm.gridelement.wall.Chest;
import com.hgames.core.dm.gridelement.wall.Forge;
import com.hgames.core.dm.gridelement.wall.ForgeKind;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.potion.Potions;
import com.hgames.core.dm.item.ring.RingImpl;
import com.hgames.core.dm.item.ring.RingKind;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.level.BarrelKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.HelpSkeleton;
import com.hgames.core.dm.messages.IHelp;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.team.Team;
import com.hgames.core.dm.ui.ToggableMenu;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishHelp extends HelpSkeleton implements IHelp {

	protected final IMessages msgs;

	public EnglishHelp(IMessages msgs) {
		this.msgs = msgs;
	}

	@Override
	public <T> List<IColoredString<IColor>> getHelp(IKeysInterpretation kinterp, HColorCenter<T> hcc) {
		final ColoredStringList<IColor> result = ColoredStringList.create();
		final Iterator<IColor> colorIt = Lists.newCyclingIterator(EnglishDescriptions.DIFFERENT_COLORS);
		assert colorIt.hasNext();
		addBasics(result, colorIt);
		result.addEmptyLine();
		addMenus(kinterp, result, colorIt);
		result.addEmptyLine();
		addDungeonSymbols(hcc, result, colorIt);
		result.addEmptyLine();
		addItems(hcc, result, colorIt);
		result.addEmptyLine();
		addAdvancedMoves(hcc, kinterp, result, colorIt);
		return result;
	}

	private void addBasics(ColoredStringList<IColor> result, Iterator<IColor> colorIt) {
		result.addColoredText("Basics", ITEMS_COLOR);
		result.addText(": You are the " + Constants.AT + ". ");
		result.addText("You move with the ");
		result.addColoredText("arrow keys", colorIt.next());
		result.addText(" (numpad works too) or the vim keys or you can click where you want to go. ");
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
		result.addColoredText("+", KEY_COLOR);
		result.addText(" or ");
		result.addColoredText("-", KEY_COLOR);
		result.addText(". ");
		result.addText("Your goal is to reach the dungeon's exit located in depth " + Level.MAX_DEPTH + ".");
	}

	private void addMenus(IKeysInterpretation kinterp, ColoredStringList<IColor> result,
			Iterator<IColor> colorIt) {
		result.addColoredText("Menus", ITEMS_COLOR);
		result.addText(": ");
		result.addTextOnNewLine("  ");
		result.addText("The main menu is the ");
		result.addColoredText("inventory", colorIt.next());
		result.addText(" menu, which is toggled by pressing ");
		result.addText(presentShortcuts(kinterp.getShortcuts(Action.TOGGLE_INVENTORY_PANEL)));
		result.addText(" or by clicking on 'Inventory' on the right of the screen.");
		result.addTextOnNewLine("  ");
		result.addText("The other main menu is the ");
		result.addColoredText("help/save/quit", colorIt.next());
		result.addText(" menu which is opened by pressing ");
		result.addColoredText("Escape", KEY_COLOR);
		result.addText(", or by scrolling down or up.");
		final ToggableMenu[] tms = ToggableMenu.values();
		result.addTextOnNewLine(
				"  There are " + String.valueOf(tms.length - 1) + " menus to bypass the inventory:");
		for (ToggableMenu tm : tms) {
			if (tm == ToggableMenu.INVENTORY)
				continue;
			result.addTextOnNewLine(
					"    The " + msgs.getMenuName(tm, false) + " menu is toggled by pressing ");
			result.addText(presentShortcuts(kinterp.getShortcuts(tm.toAction())));
			result.addText(".");
		}
		result.addEmptyLine();
		result.addText(
				"  In all menus, you can move the selection with arrows (and page up/down) and go back with Backspace or Escape.");
		result.addTextOnNewLine("  ");
		result.addText(
				"In all menus, shortcuts for entries are available, as highlighted by the letter with a different color.");
		result.addEmptyLine();
		result.addText("  The ");
		result.addColoredText("explore", colorIt.next());
		result.addText(" mode is toggled by pressing ");
		result.addText(presentShortcuts(kinterp.getShortcuts(Action.GO_IN_DESCRIPTION_MODE)));
		result.addText(". In this mode, pressing ");
		result.addColoredText("Enter", KEY_COLOR);
		result.addText(
				" opens a description of the element under the cursor (works for all items and some walls).");
		result.addText("You can also ");
		result.addColoredText("hover", colorIt.next());
		result.addText(" over elements ");
		result.addColoredText("with the mouse", colorIt.next());
		result.addText(" to see their description.");
	}

	private <T> void addDungeonSymbols(HColorCenter<T> hcc, ColoredStringList<IColor> result,
			Iterator<IColor> colorIt) {
		result.addColoredText("The dungeon", ITEMS_COLOR);
		result.addText(": ");
		result.addTextOnNewLine("  ");
		final ILevelColors<T> levelColors = hcc.getLevelColors();
		{
			addExplanationDisplay(result, "Walls", null, true, Constants.WALL,
					levelColors == null ? null : hcc.toIColor(levelColors.getWalls(Layer.FG).get(0)), false);
			startNewListItem(result);
			result.addColoredText("Floors", null);
			result.addText(" are depicted by " + Constants.DOT + " (i.e. by a dot). ");
		}
		{
			startNewListItem(result);
			addExplanationDisplay(result, "Grass", null, false, Constants.GRASS,
					levelColors == null ? null : hcc.toIColor(levelColors.getGrass(0)), false);
		}
		{
			startNewListItem(result);
			addExplanationDisplay(result, "Tombs", null, true, Constants.TOMB,
					levelColors == null ? null : hcc.toIColor(levelColors.getTombs()), false);
		}
		{
			startNewListItem(result);
			final IColor stairColor = hcc.toIColor(hcc.getArchOrEscapeOrStairColor());
			addExplanationDisplay(result, "A stair down", null, false, Constants.STAIR_DOWN, stairColor,
					false);
			addExplanationDisplay(result, "A stair up", null, false, Constants.STAIR_UP, stairColor, false);
		}
		{
			final Chest chest = new Chest(0, 0, Potions.getReadOnly(PotionKind.HEALTH));
			{
				startNewListItem(result);
				addExplanationDisplay(result, "A closed chest", null, false, chest.getSymbol(),
						hcc.toIColor(hcc.getFGColor(chest)), false);
				startNewListItem(result);
				chest.addOpenedBy(Team.PLAYER);
				addExplanationDisplay(result, "An open chest containing an item", null, false,
						chest.getSymbol(), hcc.toIColor(hcc.getFGColor(chest)), false);
				chest.removeItemFromChest();
				result.addText("An empty open chest is depicted by ");
				result.addColoredText(String.valueOf(chest.getSymbol()), hcc.toIColor(hcc.getFGColor(chest)));
				result.addText(" (i.e. an empty circle).");
			}
			{
				startNewListItem(result);
				final Bookshelf bookshelf = new Bookshelf(0, 0, null);
				chest.addOpenedBy(Team.PLAYER);
				addExplanationDisplay(result, "A bookshelf", null, false, Constants.BOOKSHELF,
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
			new ConstantSymPresenter<T, AltarKind, Altar>(hcc, AltarKind.values(), Constants.ALTAR) {
				@Override
				protected Altar ofKind(AltarKind kind) {
					return new Altar(kind, true);
				}
			}.doIt(result);
			result.addText(" represent altars.");
		}
		{
			startNewListItem(result);
			new ConstantSymPresenter<T, ForgeKind, Forge>(hcc, ForgeKind.values(), Constants.FORGE) {
				@Override
				protected Forge ofKind(ForgeKind kind) {
					return new Forge(kind, null);
				}
			}.doIt(result);
			result.addText(" represent forges.");
		}
		{
			startNewListItem(result);
			new ConstantSymPresenter<T, BarrelKind, BarrelOnFloor>(hcc, BarrelKind.values(),
					Constants.BARREL) {
				@Override
				protected BarrelOnFloor ofKind(BarrelKind kind) {
					return new BarrelOnFloor(kind);
				}
			}.doIt(result);
			result.addText(" represent barrels. Barrels can be pushed and pulled: press ");
			result.addColoredText("Ctrl", MODIFIER_COLOR);
			result.addText(" while moving next to one. They may also explode when you throw stuff at them.");
		}

		result.addEmptyLine();
		result.addText("To interact with a stair, a chest, a bookshelf, an altar, or a forge; bump into it.");
	}

	private <T> void addItems(HColorCenter<T> hcc, ColoredStringList<IColor> result,
			Iterator<IColor> colorIt) {
		result.addColoredText("Items", ITEMS_COLOR);
		result.addText(": ");
		result.addTextOnNewLine("  ");
		final IColor item = hcc.toIColor(hcc.getMostItemColor());
		addDisplayExplanation(result, Constants.WEAPON, item, "weapons", null, false);
		result.addText("Some weapons have a special attack, that you trigger by pressing ");
		result.addColoredText("Alt", MODIFIER_COLOR);
		result.addText(" while doing a move.");
		startNewListItem(result);
		addDisplayExplanation(result, Constants.ARMOR, item, "armors", null, false);
		startNewListItem(result);
		addDisplayExplanation(result, Constants.SHIELD, item, "shields", null, false);
		startNewListItem(result);
		{
			new ItemsPresenter<T, RunicKind>(hcc, RunicKind.values()) {
				@Override
				protected Item ofKind(RunicKind kind) {
					return new IRunic.Impl(1, kind);
				}
			}.doIt(result);
			result.addText(
					" represent runics. Runics are applied on weapons, armors, shields, rings, and spells; to boost them.");
		}
		startNewListItem(result);
		{
			new ItemsPresenter<T, PotionKind>(hcc, PotionKind.values()) {
				@Override
				protected Item ofKind(PotionKind kind) {
					return Potions.getReadOnly(kind);
				}
			}.doIt(result);
			result.addText(
					" represent potions. Potions can be drank or thrown at enemies. A thrown potion has the same effect on covered creatures as when drank.");
		}
		startNewListItem(result);
		{
			new ItemsPresenter<T, BombKind>(hcc, BombKind.values()) {
				@Override
				protected Item ofKind(BombKind kind) {
					return Bomb.Impl.unplantedBomb(kind);
				}
			}.doIt(result);
			result.addText(
					" represent bombs. Bombs can be activated (left on the floor with a timeout of 5 turns) or thrown at enemies.");
		}
		startNewListItem(result);
		{
			new ItemsPresenter<T, RingKind>(hcc, RingKind.values()) {
				@Override
				protected Item ofKind(RingKind kind) {
					return new RingImpl(kind, 0, false);
				}
			}.doIt(result);
			result.addText(" represent rings.");
		}
		startNewListItem(result);
		result.addColoredText(String.valueOf(Constants.BLANK_SPELL), item);
		result.addText(" represents a blank spell.");
		{
			final List<SpellKind> others = new ArrayList<SpellKind>();
			boolean runicSpellAdded = false;
			for (SpellKind sk : SpellKind.values()) {
				if (!sk.canBeGenerated())
					continue;
				final RunicKind rk = RunicKind.ofSpellKind(sk);
				if (rk == null) {
					if (!runicSpellAdded) {
						others.add(sk);
						runicSpellAdded = true;
					}
				} else
					others.add(sk);
			}
			result.addText(" ");
			new ItemsPresenter<T, SpellKind>(hcc, others.toArray(new SpellKind[others.size()])) {
				@Override
				protected Item ofKind(SpellKind kind) {
					return SpellImpl.newSpellForItemPlacement(kind);
				}
			}.doIt(result);
			result.addText(" represent branded spells.");
		}
		result.addEmptyLine();
		result.addText("Interaction with items is done in the inventory menu, opened by pressing ");
		result.addColoredText("i", KEY_COLOR);
		result.addText(" or by pressing the 'Inventory' label on the right of the screen. ");
		result.addText(
				"An item's detailed description can be seen by selecting this item in the inventory and pressing 'Description', or use the ");
		result.addColoredText("explore", colorIt.next());
		result.addText(" mode (see end of 'Menus' entry above), or hover over it with the mouse");
		result.addText(".");
	}

	private <T> void addAdvancedMoves(HColorCenter<T> hcc, IKeysInterpretation kinterp,
			ColoredStringList<IColor> result, Iterator<IColor> colorIt) {
		result.addColoredText("Advanced moves", ITEMS_COLOR);
		result.addText(": ");
		result.addTextOnNewLine("  ");
		result.addText("You can ");
		result.addColoredText("dash", colorIt.next());
		result.addText(" i.e. move multiple cells at once, by pressing ");
		result.addColoredText("Shift", MODIFIER_COLOR);
		result.addText(" and doing a move.");
		startNewListItem(result);
		result.addText("You can jump in pits by moving into a pit's cell. The game will ask a confirmation.");
		startNewListItem(result);
		result.addText("You can swim through deep water, but your equipment won't like it.");
		startNewListItem(result);
		result.addText("To wait, press ");
		result.addText(presentShortcuts(kinterp.getShortcuts(Action.WAIT)));
		result.addText(".");
	}

	private void addExplanationDisplay(ColoredStringList<IColor> result, String what,
			/* @Nullable */ IColor whatColor, boolean plural, char c, /* @Nullable */ IColor charColor,
			boolean last) {
		result.addColoredText(what, whatColor);
		result.addText(" " + (plural ? "are" : "is") + " depicted by ");
		result.addColoredText(String.valueOf(c), charColor);
		result.addText(".");
		if (!last)
			result.addText(" ");
	}

	private void addDisplayExplanation(ColoredStringList<IColor> result, char c,
			/* @Nullable */ IColor charColor, String what, /* @Nullable */ IColor whatColor, boolean last) {
		result.addColoredText(String.valueOf(c), charColor);
		result.addText(" represents ");
		result.addColoredText(what, whatColor);
		result.addText(".");
		if (!last)
			result.addText(" ");
	}

	private void startNewListItem(ColoredStringList<?> buf) {
		buf.addTextOnNewLine("  ");
	}

	private static IColoredString<IColor> presentShortcuts(char[] shortcuts) {
		final IColoredString<IColor> result = IColoredString.Impl.create();
		for (int i = 0; i < shortcuts.length; i++) {
			result.append(String.valueOf(shortcuts[i]), KEY_COLOR);
			if (i < shortcuts.length - 1)
				result.append(" or ");
		}
		return result;
	}
}
