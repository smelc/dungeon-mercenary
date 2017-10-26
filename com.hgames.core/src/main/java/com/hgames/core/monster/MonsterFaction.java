package com.hgames.core.monster;

import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;

/**
 * An helper to generate monsters.
 * 
 * @author smelC
 */
public class MonsterFaction {

	private final IMonstersGroupGenerator<MKind, IAnimate> band;
	private final IMonstersGroupGenerator<MKind, IAnimate> army;
	private /* @Nullable */ final IMonstersGroupGenerator<MKind, IAnimate> spicing;
	private /* @Nullable */ final IMonstersGroupGenerator<MKind, IAnimate> roulette;

	/**
	 * @param band
	 *            A basic group
	 * @param army
	 *            A bigger group
	 * @param spicing
	 *            How to spice groups.
	 */
	public MonsterFaction(IMonstersGroupGenerator<MKind, IAnimate> band, IMonstersGroupGenerator<MKind, IAnimate> army,
			/* @Nullable */ IMonstersGroupGenerator<MKind, IAnimate> spicing) {
		this.band = band;
		this.army = army;
		this.spicing = spicing;
		this.roulette = spicing == null ? null : MGGBuilder.roulette(band, spicing);
	}

	public IMonstersGroupGenerator<MKind, IAnimate> getArmy() {
		return army;
	}

	public IMonstersGroupGenerator<MKind, IAnimate> getBand() {
		return band;
	}

	public /* @Nullable */ IMonstersGroupGenerator<MKind, IAnimate> getSpicing() {
		return spicing;
	}

	public /* @Nullable */ IMonstersGroupGenerator<MKind, IAnimate> getRoulette() {
		return roulette;
	}

	public IMonstersGroupGenerator<MKind, IAnimate> getSpicedArmy() {
		if (spicing == null) {
			Global.errLog(Tags.GENERATION, "Faction has no spicing");
			return army;
		} else
			return MGGBuilder.and(army, spicing);
	}

	public IMonstersGroupGenerator<MKind, IAnimate> getSpicedBand() {
		if (spicing == null) {
			Global.errLog(Tags.GENERATION, "Faction has no spicing");
			return band;
		} else
			return MGGBuilder.and(band, spicing);
	}

	public IMonstersGroupGenerator<MKind, IAnimate> getVerySpicedArmy() {
		if (spicing == null) {
			Global.errLog(Tags.GENERATION, "Faction has no spicing");
			return army;
		} else
			return MGGBuilder.and(army, spicing, spicing);
	}

	public IMonstersGroupGenerator<MKind, IAnimate> getVerySpicedBand() {
		if (spicing == null) {
			Global.errLog(Tags.GENERATION, "Faction has no spicing");
			return band;
		} else
			return MGGBuilder.and(band, spicing, spicing);
	}

}
