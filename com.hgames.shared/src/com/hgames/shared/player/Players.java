package com.hgames.shared.player;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hgames.shared.IRace;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Weapons;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.team.Team;

/**
 * @author smelC
 */
public class Players implements Serializable {

	protected Map<IAnimateElement, PlayerGameState> player2State;

	public Players(List<IAnimateElement> players) {
		this.player2State = new HashMap<IAnimateElement, PlayerGameState>();
	}

	private static final int INITIAL_PLAYER_HEALTH = 30;

	private static final long serialVersionUID = 3866071997444604212L;

	/**
	 * @param x
	 *            The player's initial location.
	 * @param y
	 *            The player's initial location.
	 * @return A player at (x,y) whose starting health is {@code health}.
	 */
	public static IAnimateElement createPlayer(IRace race, String name, int x, int y, Team team) {
		final IAnimateElement result = new IAnimateElement.Impl(race, name, MKind.PLAYER,
				INITIAL_PLAYER_HEALTH, team, new PlayerAIState(), null);
		result.setXY(x, y);
		result.setInventory(Players.createInitialPlayerInventory());
		return result;
	}

	protected static Inventory createInitialPlayerInventory() {
		final Inventory inventory = new Inventory(4, 2, 2, 8, 4, 16);
		inventory.add(Weapons.DAGGER.deepClone());
		return inventory;
	}

}
