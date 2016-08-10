package com.hgames.shared.player;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Platform;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.attack.IAttacker.AttackerKind;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeapon.WeaponKind;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.ISuggestions;
import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.HPropertiesKeys;
import com.hgames.shared.persistent.IPlatformHandler;

import squidpony.ColoredStringList;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class PrePlayerTurn<T> {

	protected final Game<T> game;

	public PrePlayerTurn(Game<T> game) {
		this.game = game;
	}

	public void doIt(IAnimateElement player) {
		/*
		 * We need to update's the status panel of 'player' to display the
		 * health of monsters that entered its FOV.
		 */

		final Level<?> current = player.getLevel();

		game.putMapsForPlayers(true);
		game.putStatusPanel(player, true, true);
		game.requestRendering();

		final boolean monochromatic = player.getAttributes().hasEffect(TemporaryEffectKind.MONOCHROMATISM);

		final Global global = game.getGlobal();

		/*
		 * We tick the player's turn before its turn, like monsters (see
		 * MonsterTurnEvent)
		 */
		final boolean change = IAnimateElement.Util.tickTurn(player);
		final boolean dead = player.isDead();
		if (change) {
			if (dead) {
				final HColorCenter<T> hcc = game.getColorCenter();
				game.writeInInfoPanel(global.messages.theFooDiesOfPoisoning(player), hcc.getMessagesRedish());
				if (current != null)
					current.remove(player, true, null);
				game.handleWinOrLose(
						new IWinOrLose.Lost(new IAttacker.Impl(null, null, AttackerKind.POISON)));
			}
			if (!dead && monochromatic
					&& !player.getAttributes().hasEffect(TemporaryEffectKind.MONOCHROMATISM)) {
				/* Monochromatism went OFF */
				game.setColorFilter(null);
			}
			/* in doubt */
			game.requestRendering();
		}

		final Suggestion suggestion = dead ? null : suggestion(player);
		if (suggestion != null)
			showSuggestion(player, suggestion);

		if (!dead && player.getAttributes().isParalyzed()) {
			game.getScheduler().popAndReschedulePlayerTurn();
			try {
				/* So that the player can see the monsters' turns */
				Thread.sleep(250);
			} catch (InterruptedException e) {
				/* Ignore */
			}
		}
	}

	protected void showSuggestion(IAnimateElement player, /* @Nullable */ Suggestion s) {
		if (s == null)
			return;
		final HColorCenter<T> hcc = game.getColorCenter();
		if (hcc == null)
			/* Should not happen */
			return;
		final Global global = game.getGlobal();
		final ISuggestions suggestions = global.messages.getSuggestions();
		final ColoredStringList<T> text = new ColoredStringList<T>();
		switch (s) {
		case USE_DAGGER_SPECIAL_ATTACK: {
			text.add(suggestions.getDaggerSpecialAttackSuggestion(hcc.getMessagesRedish(),
					getDaggerSpecialModifier(player)));
			break;
		}
		case DRINK_LIFE_OR_HEALTH: {
			final Boolean lifeOrHealth = hasLifeOrHealthPotion(player);
			if (lifeOrHealth == null) {
				Global.log(Tags.GAME, "Unexpected state when suggesting to drink a life or health pot", true);
			} else {
				text.add(suggestions.getLifeOrHealthSuggestion(lifeOrHealth,
						(lifeOrHealth ? PotionKind.LIFE : PotionKind.HEALTH).toColor(hcc)));
			}
			break;
		}
		case DO_A_DASH_MOVE:
			final Direction dashDir = recommendedDashDirection(player, true);
			if (dashDir == null) {
				Global.log(Tags.GAME, "Unexpected state when suggesting a dash", true);
			} else {
				final Platform platform = game.getPropertiesHandler().getPlatform();
				text.add(suggestions.getDashSuggestion(dashDir, hcc.get(RunicKind.FORCE.getColor()),
						platform));
			}
			break;
		}
		if (text.isEmpty())
			return;
		text.replaceColor(null, hcc.getBlack());
		game.showSuggestion(text);
	}

	private Suggestion suggestion(IAnimateElement player) {
		final IPlatformHandler phandler = game.getPropertiesHandler();
		final HProperties properties = phandler.getProperties();

		final Suggestion result;

		if (Boolean.TRUE.equals(inDangerOfNearbyMonsters(player))) {
			if (wields(player, WeaponKind.DAGGER)
					&& !player.getAttributes().hasEffect(TemporaryEffectKind.SPECIAL_ATTACK_COOLDOWN)
					&& !properties.containsKey(Suggestion.USE_DAGGER_SPECIAL_ATTACK.toPropertyKey())) {
				result = Suggestion.USE_DAGGER_SPECIAL_ATTACK;
			} else if (hasLifeOrHealthPotion(player) != null
					&& !properties.containsKey(Suggestion.DRINK_LIFE_OR_HEALTH.toPropertyKey())) {
				result = Suggestion.DRINK_LIFE_OR_HEALTH;
			} else if (!player.getAttributes().hasEffect(TemporaryEffectKind.DASH_COOLDOWN)
					&& !properties.containsKey(Suggestion.DO_A_DASH_MOVE.toPropertyKey())
					&& recommendedDashDirection(player, true) != null) {
				/*
				 * We only recommend cardinal dashs, because we can explain them
				 * with the keyboard's arrows.
				 */
				result = Suggestion.DO_A_DASH_MOVE;
			} else
				result = null;
		} else
			result = null;

		if (result != null) {
			properties.setProperty(result.toPropertyKey(), Boolean.toString(true));
			phandler.writePreferences(properties);
		}

		return result;
	}

	private static Boolean inDangerOfNearbyMonsters(IAnimateElement player) {
		final Level<?> level = player.getLevel();
		if (level == null)
			return null;

		final int width = level.grid.map.length;
		final int height = width == 0 ? 0 : level.grid.map[0].length;

		final Coord pcoord = player.toCoord();
		for (Direction dir : Direction.OUTWARDS) {
			final Coord close = pcoord.translate(dir);
			if (close.x < 0 || close.y < 0 || width <= close.x || height <= close.y)
				/* Out of bounds */
				continue;
			final IStackedGridElements sge = level.grid.map[close.x][close.y];
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				final IAnimateElement walker = stack.getWalker();
				if (inDangerOfMonster(player, walker))
					return true;
				final IAnimateElement rider = stack.getRider();
				if (inDangerOfMonster(player, rider))
					return true;
				continue;
			case WALL:
				continue;
			}
		}
		return false;
	}

	private static boolean inDangerOfMonster(IAnimateElement player, /* @Nullable */ IAnimateElement other) {
		if (other == null)
			return false;
		if (!player.getTeam().adversaries(other.getTeam()))
			/* Looks like we're friends after all! */
			return false;
		final Inventory inventory = other.getInventory();
		if (inventory == null)
			return false;
		if (inDangerOfWeapon(player, inventory.getFirstWieldedWeapon()))
			return true;
		if (inDangerOfWeapon(player, inventory.getSecondWieldedWeapon()))
			return true;
		return false;
	}

	private static boolean inDangerOfWeapon(IAnimateElement player, /* @Nullable */ IWeapon w) {
		if (w == null)
			return false;
		else {
			return player.getHealth() <= w.getMaxDamage();
		}
	}

	private static boolean wields(IAnimateElement ae, WeaponKind wk) {
		final Inventory inventory = ae.getInventory();
		if (inventory == null)
			return false;
		{
			final IWeapon right = inventory.getFirstWieldedWeapon();
			if (right != null && wk == right.getWeaponKind())
				return true;
		}
		{
			final IWeapon left = inventory.getSecondWieldedWeapon();
			if (left != null && wk == left.getWeaponKind())
				return true;
		}
		return false;
	}

	/**
	 * @return {@code null} if no health or life potion, {@code true} for life,
	 *         {@code false} for health.
	 */
	private static Boolean hasLifeOrHealthPotion(IAnimateElement ae) {
		final Inventory inventory = ae.getInventory();
		if (inventory == null)
			return null;
		/* Prefer suggesting health over life, hence health first */
		if (0 < inventory.numberOfPotions(PotionKind.HEALTH))
			return false;
		else if (0 < inventory.numberOfPotions(PotionKind.LIFE))
			return true;
		return null;
	}

	/**
	 * @return {@code null} if any alt works, {@code true} for right,
	 *         {@code false} for left.
	 */
	private static Boolean getDaggerSpecialModifier(IAnimateElement player) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			/* Unexpected */
			return null;
		final IWeapon first = inventory.getFirstWieldedWeapon();
		final IWeapon secondHand = inventory.getSecondWieldedWeapon();
		if (first == null || secondHand == null)
			/* Any alt will work */
			return null;
		final boolean firstWork = 0 < first.getWeaponKind().getSpecialLikeness();
		final boolean secondWork = 0 < first.getWeaponKind().getSpecialLikeness();
		if (firstWork) {
			if (secondWork) {
				/* We need the exact Alt */
				return first.getWeaponKind() == WeaponKind.DAGGER;
			} else
				/* Any alt will work */
				return null;
		} else {
			/* Any alt will work */
			return null;
		}
	}

	private static /* @Nullable */ Direction recommendedDashDirection(IAnimateElement player,
			boolean cardinalOnly) {
		/*
		 * To propose a good dash, we only propose it if there's only one
		 * adjacent enemy. Then it's easy to propose the opposite move.
		 */
		final Level<?> level = player.getLevel();
		if (level == null)
			return null;
		final int width = level.grid.map.length;
		final int height = width == 0 ? 0 : level.grid.map[0].length;
		IAnimateElement closeEnemy = null;
		final Coord center = player.toCoord();
		for (Direction dir : Direction.OUTWARDS) {
			final Coord close = center.translate(dir);
			if (close.x < 0 || close.y < 0 || width <= close.x || height <= close.y)
				continue;
			final IStackedGridElements sge = level.grid.map[close.x][close.y];
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				final IAnimateElement walker = stack.getWalker();
				if (walker == null)
					continue;
				if (closeEnemy != null)
					/* More than one enemy */
					return null;
				closeEnemy = walker;
				continue;
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}
		if (closeEnemy == null)
			/* No close enemy */
			return null;
		final Coord closeCoord = closeEnemy.toCoord();
		assert center.isAdjacent(closeCoord);
		if (!center.isAdjacent(closeCoord))
			return null;
		final Direction dashDir = center.toGoTo(closeCoord).opposite();
		if (cardinalOnly && dashDir.isDiagonal())
			return null;
		/*
		 * We need at least two empty cells from 'center' when applying
		 * 'dashDir', for a dash to be possible.
		 */
		int roll = 0;
		Coord toCheck = center;
		while (roll < 2) {
			toCheck = toCheck.translate(dashDir);
			if (toCheck.x < 0 || toCheck.y < 0 || width <= toCheck.x || height <= toCheck.y)
				return null;
			final IStackedGridElements sge = level.grid.map[toCheck.x][toCheck.y];
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				if (stack.getWalker() != null || stack.getRider() != null)
					return null;
				roll++;
				continue;
			case WALL:
				return null;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}
		return dashDir;
	}

	/**
	 * @author smelC
	 */
	public static enum Suggestion {
		USE_DAGGER_SPECIAL_ATTACK, DRINK_LIFE_OR_HEALTH, DO_A_DASH_MOVE;

		public String toPropertyKey() {
			switch (this) {
			case DO_A_DASH_MOVE:
				return HPropertiesKeys.DASH_SUGGESTION;
			case DRINK_LIFE_OR_HEALTH:
				return HPropertiesKeys.LIFE_OR_HEALTH_SUGGESTION;
			case USE_DAGGER_SPECIAL_ATTACK:
				return HPropertiesKeys.DAGGER_SPECIAL_ATTACK_SUGGESTION;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}
