package com.hgames.gdx;

import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.color.IColor;

/**
 * @author Clément Hurlin
 */
public class GDXColor extends Color implements IColor {

    public GDXColor(int r, int g, int b, int a) {
        super(r / 255f, g / 255f, b / 255f, 0.25f);
    }

    public GDXColor(float r, float g, float b, float a) {
        super(r, g, b, a);
    }

    public GDXColor(Color c) {
        this(c.r, c.g, c.b, c.a);
    }

    @Override
    public int getRed() {
        return Float.floatToIntBits(r * 255f);
    }

    @Override
    public int getGreen() {
        return Float.floatToIntBits(g * 255f);
    }

    @Override
    public int getBlue() {
        return Float.floatToIntBits(b * 255f);
    }

    @Override
    public int getAlpha() {
        return Float.floatToIntBits(a * 255f);
    }
}
