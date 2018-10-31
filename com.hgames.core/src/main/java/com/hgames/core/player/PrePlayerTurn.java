package com.hgames.core.player;

import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Platform;
import com.hgames.core.Utils;
import com.hgames.core.attack.attacker.PoisonAttacker;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.ISuggestions;
import com.hgames.core.panel.InventoryPanel;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class PrePlayerTurn<I extends ILevelIdentifier, T> {

	protected final Game<I, T> game;

	private transient List<Spell> cooldowning = null;

	public PrePlayerTurn(Game<I, T> game) {
		this.game = game;
	}

	/**
	 * @param player
	 * @return Whether the screen was redrawn
	 */
	public boolean doIt(IAnimate player) {
		@SuppressWarnings("unchecked")
		final Level<I, T> current = (Level<I, T>) player.getLevel();

		final boolean monochromatic = player.getAttributes().hasEffect(EffectKind.MONOCHROMATISM);

		fillCooldowning(player);

		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		/*
		 * We tick the player's turn before its turn, like monsters (see
		 * MonsterTurnEvent)
		 */
		final boolean change = Animates.tickTurn(game, player);
		final boolean dead = player.isDead();
		if (change) {
			if (dead) {
				ms.write(msgs.theFooDiesOfPoisoning(player), Colors.MESSAGES_REDISH);
				if (current != null)
					current.remove(game, player, true, null, false);
				final PlayerState pst = game.getPlayerService().getPlayerState(player);
				if (pst == null)
					assert false;
				else
					pst.setKiller(PoisonAttacker.INSTANCE);
			}
			if (!dead) {
				if (monochromatic && !player.getAttributes().hasEffect(EffectKind.MONOCHROMATISM)) {
					/* Monochromatism went OFF */
					game.setColorFilter(null);
				}
				final int nbc = cooldowning == null ? 0 : cooldowning.size();
				for (int i = 0; i < nbc; i++) {
					final Spell spell = cooldowning.get(i);
					assert spell != null;
					if (spell.isReady()) {
						assert !spell.isBlank();
						ms.write(msgs.yourSpellIsReady(spell.getSpellKind()));
						final InventoryPanel pip = game.getInventoryPanel();
						if (pip != null)
							pip.addSpellCooldownEndAnimation(spell);
					}
				}
			}
		}

		final Suggestion suggestion = dead ? null : suggestion(player);
		if (suggestion != null)
			showSuggestion(player, suggestion);

		game.putAllOnScreen();
		return true;
	}

	protected void showSuggestion(IAnimate player, /* @Nullable */ Suggestion s) {
		if (s == null)
			return;
		final HColorCenter<T> hcc = game.getColorCenter();
		if (hcc == null)
			/* Should not happen */
			return;
		final ISuggestions suggestions = game.getMessages().getSuggestions();
		if (suggestions == null) {
			Global.infoLog(Tags.UI, "Suggestions are unavailable. Not showing " + s);
			return;
		}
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
				final boolean lifeOrHealthb = lifeOrHealth.booleanValue();
				text.add(suggestions.getLifeOrHealthSuggestion(lifeOrHealthb,
						hcc.get((lifeOrHealthb ? Potion.LIFE : Potion.HEALTH).getIColor())));
			}
			break;
		}
		case DO_A_DASH_MOVE:
			final Direction dashDir = recommendedDashDirection(player, true);
			if (dashDir == null) {
				Global.log(Tags.GAME, "Unexpected state when suggesting a dash", true);
			} else {
				final Platform platform = game.getPlatformHandler().getPlatform();
				text.add(suggestions.getDashSuggestion(dashDir, hcc.get(RunicKind.FORCE.getColor()), platform));
			}
			break;
		}
		if (text.isEmpty())
			return;
		text.replaceColor(null, hcc.getBlack());
		game.showSuggestion(text);
	}

	private Suggestion suggestion(IAnimate player) {
		final IPlatformHandler phandler = game.getPlatformHandler();
		final HProperties properties = phandler.getProperties();

		final Suggestion result;

		if (Boolean.TRUE.equals(inDangerOfNearbyMonsters(player))) {
			if (wields(player, WeaponKind.DAGGER)
					&& !player.getAttributes().hasEffect(EffectKind.SPECIAL_ATTACK_COOLDOWN)
					&& !properties.containsKey(Suggestion.USE_DAGGER_SPECIAL_ATTACK.toPropertyKey())) {
				result = Suggestion.USE_DAGGER_SPECIAL_ATTACK;
			} else if (hasLifeOrHealthPotion(player) != null
					&& !properties.containsKey(Suggestion.DRINK_LIFE_OR_HEALTH.toPropertyKey())) {
				result = Suggestion.DRINK_LIFE_OR_HEALTH;
			} else if (!player.getAttributes().hasEffect(EffectKind.DASH_COOLDOWN)
					&& !properties.containsKey(Suggestion.DO_A_DASH_MOVE.toPropertyKey())
					&& recommendedDashDirection(player, true) != null) {
				/*
				 * We only recommend cardinal dashs, because we can explain them with the
				 * keyboard's arrows.
				 */
				result = Suggestion.DO_A_DASH_MOVE;
			} else
				result = null;
		} else
			result = null;

		if (result != null) {
			properties.setBooleanProperty(result.toPropertyKey(), true);
			phandler.writePreferences(properties);
		}

		return result;
	}

	private void fillCooldowning(IAnimate player) {
		final List<Spell> spells = player.getInventory().getSpells();
		if (spells != null) {
			if (cooldowning == null)
				cooldowning = Lists.newArrayList();
			else
				cooldowning.clear();
			assert cooldowning != null;
			final int nbs = spells.size();
			for (int i = 0; i < nbs; i++) {
				final Spell spell = spells.get(i);
				if (spell != null && !spell.isReady())
					cooldowning.add(spell);
			}
		}
	}

	private static Boolean inDangerOfNearbyMonsters(IAnimate player) {
		final Level<?, ?> level = player.getLevel();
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
			final IMapCell sge = level.grid.map[close.x][close.y];
			switch (sge.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
				final IAnimate walker = stack.getWalker();
				if (inDangerOfMonster(player, walker))
					return Boolean.TRUE;
				continue;
			case WALL:
				continue;
			}
		}
		return Boolean.FALSE;
	}

	private static boolean inDangerOfMonster(IAnimate player, /* @Nullable */ IAnimate other) {
		if (other == null)
			return false;
		if (!player.getTeam().adversaries(other.getTeam()))
			/* Looks like we're friends after all! */
			return false;
		final IInventory oinventory = other.getInventory();
		if (oinventory == null)
			return false;
		final int ostrength = oinventory.getSumOfWornRings(RingKind.STRENGTH);
		int max = 0;
		final Weapon fst = oinventory.getFirstWieldedWeapon();
		max += (fst == null ? 1 : fst.getMaxDamage(ostrength));
		final Weapon snd = oinventory.getSecondWieldedWeapon();
		max += (snd == null ? 1 : snd.getMaxDamage(ostrength));
		final boolean result = player.getHealth() <= max;
		return result;
	}

	private static boolean wields(IAnimate ae, WeaponKind wk) {
		final IInventory inventory = ae.getInventory();
		if (inventory == null)
			return false;
		{
			final Weapon right = inventory.getFirstWieldedWeapon();
			if (right != null && wk == right.getWeaponKind())
				return true;
		}
		{
			final Weapon left = inventory.getSecondWieldedWeapon();
			if (left != null && wk == left.getWeaponKind())
				return true;
		}
		return false;
	}

	/**
	 * @return {@code null} if no health or life potion, {@code true} for life,
	 *         {@code false} for health.
	 */
	private static Boolean hasLifeOrHealthPotion(IAnimate ae) {
		final IInventory inventory = ae.getInventory();
		if (inventory == null)
			return null;
		/* Prefer suggesting health over life, hence health first */
		if (0 < inventory.count(Potion.HEALTH))
			return Boolean.FALSE;
		else if (0 < inventory.count(Potion.LIFE))
			return Boolean.TRUE;
		return null;
	}

	/**
	 * @return {@code null} if any alt works, {@code true} for right, {@code false}
	 *         for left.
	 */
	private static Boolean getDaggerSpecialModifier(IAnimate player) {
		final IInventory inventory = player.getInventory();
		if (inventory == null)
			/* Unexpected */
			return null;
		final Weapon first = inventory.getFirstWieldedWeapon();
		final Weapon second = inventory.getSecondWieldedWeapon();
		if (first == null || second == null)
			/* Any alt will work */
			return null;
		final boolean firstWork = first.getWeaponKind().hasSpecialAttack();
		final boolean secondWork = second.getWeaponKind().hasSpecialAttack();
		if (firstWork) {
			if (secondWork) {
				/* We need the exact Alt */
				return Boolean.valueOf(first.getWeaponKind() == WeaponKind.DAGGER);
			} else
				/* Any alt will work */
				return null;
		} else {
			/* Any alt will work */
			return null;
		}
	}

	private static /* @Nullable */ Direction recommendedDashDirection(IAnimate player, boolean cardinalOnly) {
		/*
		 * To propose a good dash, we only propose it if there's only one adjacent
		 * enemy. Then it's easy to propose the opposite move.
		 */
		final Level<?, ?> level = player.getLevel();
		if (level == null)
			return null;
		final int width = level.grid.map.length;
		final int height = width == 0 ? 0 : level.grid.map[0].length;
		IAnimate closeEnemy = null;
		final Coord center = player.toCoord();
		for (Direction dir : Direction.OUTWARDS) {
			final Coord close = center.translate(dir);
			if (close.x < 0 || close.y < 0 || width <= close.x || height <= close.y)
				continue;
			final IMapCell sge = level.grid.map[close.x][close.y];
			switch (sge.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
				final IAnimate walker = stack.getWalker();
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
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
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
		 * We need at least two empty cells from 'center' when applying 'dashDir', for a
		 * dash to be possible.
		 */
		int roll = 0;
		Coord toCheck = center;
		while (roll < 2) {
			toCheck = toCheck.translate(dashDir);
			if (toCheck.x < 0 || toCheck.y < 0 || width <= toCheck.x || height <= toCheck.y)
				return null;
			final IMapCell sge = level.grid.map[toCheck.x][toCheck.y];
			switch (sge.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
				if (stack.getWalker() != null)
					return null;
				roll++;
				continue;
			case WALL:
				return null;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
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
