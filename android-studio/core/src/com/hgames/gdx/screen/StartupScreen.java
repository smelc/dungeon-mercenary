package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

import com.hgames.gdx.GDXColor;
import com.hgames.gdx.panel.ButtonsPanel;
import com.hgames.gdx.panel.ForwardingGDXPanel;
import com.hgames.shared.color.IColorCenter;

/**
 * @author Clément Hurlin
 */
public class StartupScreen extends AbstractScreen<GDXColor> {

	protected @Nullable ButtonsPanel<GDXColor> buttonsPanel;

	public StartupScreen(Coord screenSize, int desiredMapCellSize, IColorCenter<GDXColor> colorCenter) {
		super(screenSize, desiredMapCellSize, colorCenter);
	}

	@Override
	public void render(float __) {
		if (buttonsPanel != null) {
			// buttonsPanel.putAll();
			/* No need to render */
			return;
		}

		final SquidPanel bg = buildScreenWideSquidPanel();
		final SquidPanel fg = buildScreenWideSquidPanel();
		final ISquidPanel<GDXColor> bgf = new ForwardingGDXPanel(bg, colorCenter);
		final ISquidPanel<GDXColor> fgf = new ForwardingGDXPanel(fg, colorCenter);
		buttonsPanel = new ButtonsPanel<GDXColor>(bgf, fgf, buildButtonsText(), colorCenter.get(30, 30, 30,
				255), colorCenter.get(200, 30, 30));
		buttonsPanel.setInterButtonMargin(1);
		buttonsPanel.setXPadding(1);
		buttonsPanel.setMargin(5);
		stage.addActor(buttonsPanel);
		buttonsPanel.putAll();
		stage.draw();
	}

	protected List<IColoredString<GDXColor>> buildButtonsText() {
		final List<IColoredString<GDXColor>> result = new ArrayList<IColoredString<GDXColor>>(3);
		result.add(new IColoredString.Impl<GDXColor>("New Game", null));
		result.add(new IColoredString.Impl<GDXColor>("Coucou", null));
		result.add(new IColoredString.Impl<GDXColor>("Tchoupitchou", null));
		return result;
	}
}
