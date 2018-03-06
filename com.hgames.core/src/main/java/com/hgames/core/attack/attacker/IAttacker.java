package com.hgames.core.attack.attacker;

import java.io.Serializable;

import com.hgames.core.team.Team;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface IAttacker extends Serializable {

	/** @return This element's team or {@code null} if unapplicable. */
	public /* @Nullable */ Team getTeam();

	public AttackerKind getAttackerKind();

	/** @return This attacker's coordinate, if any */
	public /* @Nullable */ Coord toCoord();

}
