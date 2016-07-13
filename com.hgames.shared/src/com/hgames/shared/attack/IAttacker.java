package com.hgames.shared.attack;

import com.hgames.shared.Positioned;
import com.hgames.shared.team.Team;

/**
 * @author smelC
 */
public interface IAttacker extends Positioned {

	/**
	 * @return This element's team or {@code null} if unapplicable.
	 */
	public Team getTeam();

	public AttackerKind getAttackerKind();

	/**
	 * @author smelC
	 */
	public static enum AttackerKind {
		ANIMATE_ELEMENT, BOMB_OR_EXPLOSIVE_BARREL;
	}

}
