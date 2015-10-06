package com.hgames.awt.andmyaxe;

import squidpony.squidmath.Coord;

import com.google.common.collect.ImmutableList;
import com.hgames.awt.AWTGame;
import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.andmyaxe.AMALevelGenerator;
import com.hgames.shared.player.IPlayerInput;

/**
 * The entry point.
 * 
 * @author Clément Hurlin
 */
public class Main {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		final Global global = new Global();

		final Coord widthAndHeight = Coord.get(60, 30);

		new AWTGame("And My Axe!", global, widthAndHeight, new AMALevelGenerator(global),
				ImmutableList.<IPlayerInput> of(new IPlayerInput.Impl(IRace.DWARF, "tchoubitchou"))).go();
	}

}
