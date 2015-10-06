package com.hgames.gdx;

import com.hgames.shared.color.IColorCenter;

/**
 * @author Clément Hurlin
 */
public class GDXColorCenter extends IColorCenter.Skeleton<GDXColor> {

    @Override
    public GDXColor create(int red, int green, int blue, int transparent) {
        return new GDXColor(red, green, blue, transparent);
    }
}
