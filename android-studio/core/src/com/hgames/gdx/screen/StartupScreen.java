package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.hgames.gdx.GDXColor;
import com.hgames.gdx.GDXColorCenter;
import com.hgames.gdx.panel.ButtonsPanel;
import com.hgames.gdx.panel.ForwardingGDXPanel;
import com.hgames.shared.color.HColorCenter;

/**
 * The startup screen, shown when the game is launched.
 * 
 * @author Clément Hurlin
 */
public class StartupScreen extends AbstractScreen<GDXColor> {

	protected @Nullable ButtonsPanel<GDXColor> buttonsPanel;

	protected final GDXColor shortcutColor;
	protected final GDXColor textColor;

	public StartupScreen(Coord screenSize, int desiredMapCellSize, HColorCenter<GDXColor> colorCenter) {
		super(screenSize, desiredMapCellSize, colorCenter);
		this.shortcutColor = colorCenter.get(245, 151, 8);
		this.textColor = colorCenter.getWhite();
	}

	@Override
	public void render(float __) {
		if (buttonsPanel != null) {
			/* No need to render */
			return;
		}

		final SquidPanel bg = buildScreenWideSquidPanel();
		final SquidPanel fg = buildScreenWideSquidPanel();
		final ISquidPanel<GDXColor> bgf = new ForwardingGDXPanel(bg, colorCenter);
		final ISquidPanel<GDXColor> fgf = new ForwardingGDXPanel(fg, colorCenter);
		final List<IColoredString<GDXColor>> buttonsText = buildButtonsText();
		buttonsPanel = new ButtonsPanel<GDXColor>(bgf, fgf, buttonsText, colorCenter.get(30, 30, 30, 255),
				colorCenter.get(200, 30, 30)) {
			@Override
			protected void selectedButton(int i) {
				if (i == 0) {
					/* Let's launch a new game */
					StartupScreen.this.dispose();
				} else if (i == 1) {
					/* FIXME CH Implement me */
				} else if (i == 2) {
					/* Quit */
					System.exit(0);
				}
			}
		};
		buttonsPanel.setInterButtonMargin(1);
		buttonsPanel.setXPadding(2);
		// buttonsPanel.setYPadding(1);
		buttonsPanel.setMargin(10);
		buttonsPanel.setShortcutCharacterColor(shortcutColor);
		stage.addActor(buttonsPanel);
		final InputProcessor pi = buttonsPanel.putAll();
		Gdx.input.setInputProcessor(pi);
		{
			final IColoredString<GDXColor> legend = new IColoredString.Impl<GDXColor>();
			legend.append("Coded with ", textColor);
			legend.append("♥", colorCenter.get(255, 0, 0));
			legend.append(" by smelC", textColor);
			buttonsPanel.putBottomRight(legend);
		}
		stage.draw();
	}

	@Override
	public @Nullable AbstractScreen<GDXColor> getNext() {
		return new GameScreen(sizeManager.toScreenSize(), sizeManager.cellSize, (GDXColorCenter) colorCenter);
	}

	protected List<IColoredString<GDXColor>> buildButtonsText() {
		final List<IColoredString<GDXColor>> result = new ArrayList<IColoredString<GDXColor>>(3);
		result.add(new IColoredString.Impl<GDXColor>("New Game ", null));
		result.add(new IColoredString.Impl<GDXColor>("Credits", null));
		result.add(new IColoredString.Impl<GDXColor>("Quit", null));
		return result;
	}
}
