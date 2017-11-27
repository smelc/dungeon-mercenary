package com.hgames.core.game;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.IKeysInterpretation;
import com.hgames.core.InRightPartElement;
import com.hgames.core.ItemOrTrap;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.Platform;
import com.hgames.core.Utils;
import com.hgames.core.attack.IAttacker;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.command.Command;
import com.hgames.core.command.CommandParser;
import com.hgames.core.command.UnreadyCommand;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.level.Level;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.lib.sum.Sum;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.game.IPlayerService;

import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * A class to weightwatcher {@link Game}.
 * 
 * @author smelC
 */
public final class GameExtras<T> {

	protected final Game<T> game;

	private int score;

	/** A map keeping track of the manners in which the players were killed */

	private Map<IAnimate, IAttacker> killers;
	private /* @Nullable */ List<InRightPartElement> statusRightBuffer;
	private final List<InRightPartElement> highlights;

	/**
	 * When a value of this map hits the number in
	 * {@link #shortcutToNextSuggestion}, a message is shown, suggesting the use of
	 * the shortcut. Value sin this map are always lower than in
	 * {@link #shortcutToNextSuggestion}.
	 */
	private final EnumMap<ShortcutSuggestionKind, Integer> shortcutToActionCount;
	private final EnumMap<ShortcutSuggestionKind, Integer> shortcutToNextSuggestion;

	private /* @Nullable */ Command command;

	GameExtras(Game<T> game, int score, Map<IAnimate, IAttacker> killers) {
		this.game = game;
		this.score = score;
		this.killers = killers;
		this.shortcutToActionCount = new EnumMap<ShortcutSuggestionKind, Integer>(ShortcutSuggestionKind.class);
		this.shortcutToNextSuggestion = new EnumMap<ShortcutSuggestionKind, Integer>(ShortcutSuggestionKind.class);
		for (ShortcutSuggestionKind ssk : ShortcutSuggestionKind.values())
			shortcutToNextSuggestion.put(ssk, 1);
		this.highlights = new ArrayList<InRightPartElement>();
	}

	/**
	 * @param c
	 * @return The coordinate corresponding to {@code c}, according to the portion
	 *         of the map being shown now; in SquidLib's coordinates ((0,0) is top
	 *         left). It may be negative if it is not being shown now.
	 * 
	 *         <p>
	 *         Or {@code null} if unavailable.
	 *         <p>
	 */
	public/* @Nullable */Coord absoluteToSquidMapViewPort(Coord c) {
		final Level<?> current = game.getCurrentLevel();
		return current == null ? null : current.absoluteToSquidMapViewPort(c);
	}

	/**
	 * @param where
	 * @param wherec
	 * @return true if {@code wherec} is visible in {@code where}, by a player
	 */
	public boolean visibleFromAPlayer(/* @Nullable */ Level<?> where, Coord wherec) {
		for (IAnimate livingPlayer : game.getPlayers(true)) {
			final Level<?> current = livingPlayer.getLevel();
			if (current != where || current == null)
				continue;
			if (Boolean.TRUE.equals(current.getFovService().visibleByPlayersFOV(wherec)))
				return true;
		}
		return false;
	}

	public boolean isLost() {
		/*
		 * We avoid allocating an Iterator. This method is called quite often.
		 */
		final int bound = game.players.size();
		for (int i = 0; i < bound; ++i) {
			final IAnimate player = game.players.get(i);
			if (!player.isDead())
				return false;
		}
		return true;
	}

	public boolean isInPathChoosingMode() {
		return game.throwMode != null;
	}

	public void turnPathChoosingModeOFF() {
		game.togglePathChoosingMode(null);
	}

	/* The player can change level in this call */
	public void resolvePathChoosingMode() {
		final PathChoosingMode throwMode = game.getThrowMode();
		if (throwMode == null) {
			Global.log(Tags.GAME, "Requesting to end the 'throw' mode, but it isn't ON", true);
			return;
		}

		final PathChoosingSolver solver = throwMode.getSolver();
		if (solver == null) {
			assert false;
			Global.log(Tags.GAME, "Avoiding an NPE on an empty solver when resolving the 'throw' mode", true);
			return;
		}

		if (throwMode.impactPoint != null) {
			/* The player can change level in this call */
			solver.doThrow(throwMode.completePath, throwMode.impactPoint);
			if (solver.isTurnConsumed())
				game.rightAfterPlayerTurn(solver.getDoer());
		}

		turnPathChoosingModeOFF();
	}

	public List<InRightPartElement> getHighlights() {
		return highlights;
	}

	public void clearHighlights() {
		highlights.clear();
	}

	public void addHighLight(/* @Nullable */ InRightPartElement rpe) {
		if (rpe != null) {
			assert !highlights.contains(rpe);
			highlights.add(rpe);
		}
	}

	public boolean isInCommandMode() {
		return command != null;
	}

	public void enterCommandMode() {
		if (command != null) {
			Global.errLog(Tags.INPUT, "Trying to enter command mode, but it is ON already");
			return;
		}
		command = new UnreadyCommand(null, "");
		game.getMessageService().write(":");
	}

	public void handleCommandBackspace() {
		if (command == null)
			return;
		final String text = command.getText();
		if (text == null || text.isEmpty())
			return;
		final String newText = text.substring(0, text.length() - 1);
		handleCommandText(newText);
	}

	public void handleCommandCharacter(char character) {
		String text = null;
		if (command == null)
			text = "";
		else
			text = command.getText();
		text += character;
		handleCommandText(text);
	}

	public /* @Nullable */ Command getCommand() {
		return command;
	}

	private void handleCommandText(String text) {
		final CommandParser parser = new CommandParser(text);
		final Sum<Command, String> parsed = parser.parse();
		final IColor color;
		if (parsed.isLeft()) {
			command = parsed.getLeft();
			color = Colors.WHITE;
		} else {
			color = Colors.RED;
			command = new UnreadyCommand(null, text);
			Global.infoLog(Tags.INPUT, parsed.getRight());
		}
		if (Global.DEBUG)
			Global.infoLog(Tags.INPUT, "Storing command text: " + command.getText());
		final IMessageService ms = game.getMessageService();
		ms.write(game.getKeysInterpretation().getCommand() + text, color);
	}

	public void exitCommandMode(boolean execute) {
		if (command == null) {
			Global.errLog(Tags.INPUT, "Trying to exit command mode, but it wasn't ON");
			return;
		}
		if (execute) {
			if (command.isReady()) {
				final IPlayerService<IAnimate> ps = game.getPlayerService();
				final IAnimate player = ps.getPlayerWhoseTurnItIs();
				if (player != null)
					command.execute(game, player);
			} else
				game.getMessageService().write("Cannot execute unready command: " + command.getText());
		}
		command = null;
		game.getMessageService().write("Leaving command mode");
	}

	public int getScore() {
		return score;
	}

	public void incrementScore(int i) {
		this.score += i;
	}

	public void setKiller(IAnimate ae, IAttacker killer) {
		if (ae.isPlayer())
			this.killers.put(ae, killer);
		else
			Global.log(Tags.COMBAT, "Not recording killer of non-monster. This is a harmless bug.", false);
	}

	public Map<IAnimate, IAttacker> getKillers() {
		return killers;
	}

	/**
	 * @param ssk
	 * @param item
	 *            The item being used.
	 */
	public void maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind ssk, Item item) {
		Integer i = shortcutToActionCount.get(ssk);
		if (i == null)
			i = 0;
		i++;
		final int bound = shortcutToNextSuggestion.get(ssk);
		if (Global.DEBUG)
			Global.infoLog(Tags.INPUT, "Count of " + ShortcutSuggestionKind.class.getSimpleName() + " is " + i
					+ ". Bound for suggesting shorcut is at " + bound + ".");
		if (bound <= i) {
			/* Reset */
			shortcutToActionCount.put(ssk, 0);
			if (shouldSuggestShortcuts()) {
				final String[] shortcuts = getShortcuts(ssk, item);
				if (shortcuts != null && 0 < shortcuts.length) {
					final HColorCenter<T> hcc = game.getColorCenter();
					game.getMessageService().write(game.getMessages()
							.toSaveKeyStrokesYouMayUse(hcc.toIColor(hcc.getShortcutColor()), ssk, shortcuts));
					final int nextBound = bound * 2;
					shortcutToNextSuggestion.put(ssk, nextBound);
					if (Global.DEBUG)
						Global.infoLog(Tags.INPUT,
								"Increasing bound for suggesting shorcut from " + bound + " to " + nextBound);
				}
			}
		} else
			shortcutToActionCount.put(ssk, i);
	}

	public boolean wasNeverSuggestedSoFar(ShortcutSuggestionKind ssk) {
		final Integer count = shortcutToActionCount.get(ssk);
		return count == null || count < 1;
	}

	public void recordSuggestion(ShortcutSuggestionKind ssk) {
		final Integer inThere = shortcutToActionCount.get(ssk);
		shortcutToActionCount.put(ssk, inThere == null ? 1 : inThere + 1);
	}

	private String[] getShortcuts(ShortcutSuggestionKind ssk, Item item) {
		switch (item.getItemKind()) {
		case ARMOR:
		case BOMB:
		case POTION:
		case RING:
		case RUNIC:
		case SHIELD:
		case WEAPON:
			return toStringArray(getShortcuts(ssk));
		case SPELL:
			switch (ssk) {
			case CAST:
				final String s = game.getSpellCastingShortcut((Spell) item);
				if (s == null)
					return toStringArray(getShortcuts(ssk));
				else {
					final String[] result = { s };
					return result;
				}
			case DESCRIBE:
				assert false;
				//$FALL-THROUGH$
			case DROP:
			case QUAFF:
			case THROW:
				return toStringArray(getShortcuts(ssk));
			}
			throw Utils.newUnmatchedISE(ssk);
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	private char[] getShortcuts(ShortcutSuggestionKind ssk) {
		return game.getKeysInterpretation().getShortcuts(ssk.toAction());
	}

	List<InRightPartElement> getStatusRightBuffer() {
		if (statusRightBuffer == null)
			statusRightBuffer = new ArrayList<InRightPartElement>();
		else
			statusRightBuffer.clear();
		return statusRightBuffer;
	}

	/**
	 * @param layer
	 * @param where
	 * @param new_
	 *            An absolute coordinate
	 */
	void setMeanColorInLayer(T[][] layer, Coord where, T new_) {
		final Coord vp = absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		final T in = layer[vp.x][vp.y];
		layer[vp.x][vp.y] = (in == null) ? new_ : game.colorCenter.mean(in, new_);
	}

	/**
	 * @param layer
	 * @param where
	 * @param new_
	 *            An absolute coordinate
	 */
	void setColorInLayer(T[][] layer, Coord where, T new_) {
		final Coord vp = absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		layer[vp.x][vp.y] = new_;
	}

	private boolean shouldSuggestShortcuts() {
		final IPlatformHandler iph = game.getPlatformHandler();
		final Platform platform = iph == null ? null : iph.getPlatform();
		return platform == null ? false : platform.isKeyboardAvailable();
	}

	/**
	 * @param hcc
	 * @param current
	 * @param sge
	 * @param c
	 *            Where {@code sge} is.
	 */
	public static <T> /* @Nullable */ InRightPartElement rightPartElementOf(HColorCenter<T> hcc, Level<T> current,
			/* @Nullable */ IMapCell sge, Coord c, boolean includePlayer) {
		if (sge == null)
			return null;
		switch (sge.getMapCellKind()) {
		case WALL:
			final IMapCell.Wall w = (IMapCell.Wall) sge;
			switch (w.getWallKind()) {
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case STATUE:
			case TEXT_NOTE:
				return w;
			case VANILLA:
			case TORCH:
				return null;
			}
			throw Utils.newUnmatchedISE(w.getWallKind());
		case CHASM:
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) sge;
			final IAnimate walker = cof.getWalker();
			if (walker != null && (!walker.isPlayer() || includePlayer) && !Animates.isHidden(walker))
				return walker;
			if (sge.getMapCellKind() == MapCellKind.CHASM)
				/* Stop here */
				return null;
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			if (stack.hasAttribute(FloorAttribute.DOOR))
				return new InRightPartElement.DoorRPE(stack.getDoor(),
						hcc.toIColor(current.getBackgroundColor(c.x, c.y)));
			if (stack.getBarrelKind() != null)
				return new InRightPartElement.BarrelRPE(stack.getBarrelKind(), c);
			final ItemOrTrap onFloor = stack.getOnFloor();
			if (onFloor != null && onFloor.isItem())
				return (Item) onFloor;
			return null;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	private static String[] toStringArray(char[] chars) {
		final String[] result = new String[chars == null ? 0 : chars.length];
		if (chars != null) {
			int i = 0;
			for (char c : chars)
				result[i++] = String.valueOf(c);
		}
		return result;
	}

	/**
	 * @author smelC
	 */
	public static enum ShortcutSuggestionKind {
		CAST, DROP, QUAFF, THROW, DESCRIBE;

		public IKeysInterpretation.Action toAction() {
			switch (this) {
			case CAST:
				return IKeysInterpretation.Action.TOGGLE_CAST_PANEL;
			case DESCRIBE:
				return IKeysInterpretation.Action.GO_IN_DESCRIPTION_MODE;
			case DROP:
				return IKeysInterpretation.Action.TOGGLE_DROP_PANEL;
			case QUAFF:
				return IKeysInterpretation.Action.TOGGLE_QUAFF_PANEL;
			case THROW:
				return IKeysInterpretation.Action.TOGGLE_THROW_PANEL;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}
