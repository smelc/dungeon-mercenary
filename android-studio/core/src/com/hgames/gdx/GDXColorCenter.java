package com.hgames.gdx;

import com.hgames.shared.color.HColorCenter;

/**
 * The instance of {@link HColorCenter} to use.
 * 
 * @author Clément Hurlin
 */
public class GDXColorCenter extends HColorCenter.Skeleton<GDXColor> {

	@Override
	public GDXColor create(int red, int green, int blue, int transparent) {
		return new GDXColor(red, green, blue, transparent);
	}
}
