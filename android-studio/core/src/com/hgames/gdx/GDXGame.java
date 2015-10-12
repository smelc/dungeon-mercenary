package com.hgames.gdx;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.ICombinedPanel;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidgrid.gui.gdx.TextCellFactory;
import squidpony.squidmath.Coord;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.andmyaxe.AMALevelGenerator;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.mouse.IMouseListener;
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.scheduling.IEvent;

/**
 * The GDX implementation of {@link Game}.
 *
 * @author Clément Hurlin
 */
public class GDXGame extends Game<GDXColor> {

	// protected final SpriteBatch batch;
	protected Stage stage;

	protected @Nullable SquidPanel mapBGPanel;

	protected @Nullable SquidPanel mapFGPanel;

	protected @Nullable SquidPanel mapLightsPanel;

	protected @Nullable SquidPanel mapFowPanel;

	protected @Nullable SquidPanel infoPanel;

	protected boolean pendingResize = false;

	protected boolean needRendering;
	protected boolean needMarginRendering = true;

	protected InputProcessor inputProcessor;

	public GDXGame(GDXGameInput gi) {
		this(gi, new Global());
	}

	private GDXGame(GDXGameInput gi, Global g) {
		super(new GameInput<GDXColor>(gi.title, g, gi.screenSize, gi.desiredMapCellSize,
				new GDXColorCenter(), new AMALevelGenerator(g), gi.players));

		// this.batch = gi.spriteBatch;
		this.stage = buildStage();

		this.inputProcessor = new GDXInputProcessor(this, new GDXKeysInterpretation());
	}

	public void go() {
		initScheduler();

		putMaps(true);

		initLayout();
	}

	public void render() {
		if (pendingResize) {
			/* Repaint everything in black */
			Gdx.gl.glClearColor(0, 0, 0, 1);
			Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
			pendingResize = false;

			needRendering = true;
			needMarginRendering = true;
		}

		if (needRendering || needMarginRendering) {
			// Gdx.gl.glClearColor(1, 0, 0, 1);
			// Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
			// // not sure if this is always needed...
			// Gdx.gl.glEnable(GL20.GL_BLEND);

			if (needMarginRendering) {
				if (0 < sizeManager.botMargin)
					drawMargin(Coord.get(0, 0), sizeManager.screenWidth, sizeManager.botMargin);
				if (0 < sizeManager.topMargin)
					drawMargin(Coord.get(0, sizeManager.getTotalHeight() + sizeManager.botMargin),
							sizeManager.screenWidth, sizeManager.topMargin);
				if (0 < sizeManager.leftMargin)
					drawMargin(Coord.get(0, 0), sizeManager.leftMargin, sizeManager.screenHeight);
				if (0 < sizeManager.rightMargin)
					drawMargin(Coord.get(sizeManager.leftMargin + sizeManager.getTotalWidth(), 0),
							sizeManager.rightMargin, sizeManager.screenHeight);
				needMarginRendering = false;
			}

			stage.draw();

			needRendering = false;
		}
	}

	public InputProcessor getInputProcessor() {
		return inputProcessor;
	}

	boolean isPlayerTurn() {
		return scheduler.isPlayerTurnNext();
	}

	void playUntilPlayerTurn() {
		scheduler.playBeforePlayerTurn();
	}

	/**
	 * Method that should be called when the next event is a player turn. This
	 * method pops the scheduler if required.
	 * 
	 * @param d
	 */
	void tryMove(Direction d) {
		final IAnimateElement e = scheduler.getPlayerWhoseTurnIsNext();
		final boolean consume = super.tryMove(e, d);
		if (consume && !e.isDead()) {
			scheduler.popAndReschedulePlayerTurn();
		}
	}

	@Override
	public void putMaps(boolean fow) {
		super.putMaps(fow);
		needRendering = true;
	}

	@Override
	public void writeInInfoPanel(String s, @Nullable GDXColor color) {
		/* This call writes to our structure, but does not redraw the screen */
		final boolean written = super.infoPanel.write(s, color);
		if (written) {
			/* Clear the screen */
			super.infoPanel.squidClear();
			/* Now draw */
			super.infoPanel.reput();
			needRendering = true;
		}
	}

	@Override
	public boolean hasFontForCellOfSize(int sz) {
		if (!Utils.isEven(sz))
			return false;
		else
			return sz == 12 || (24 <= sz && sz <= 36);
	}

	public boolean acceptsCellSizeOffset(boolean plus) {
		return sizeManager.acceptsCellSizeOffset(this, plus);
	}

	public void handleCellSizeOffset(Boolean offset) {
		/* To repaint everything black */
		pendingResize = true;
		needRendering = true;
		needMarginRendering = true;

		/* Cleanup existing state */
		stage.dispose();

		/* Change size */
		sizeManager = sizeManager.clone(offset);

		/* Build new state */
		stage = buildStage();

		super.handleSizeManagerChange();

		initLayout();

		putMaps(true);

		render();
	}

	@Override
	protected ISquidPanel<GDXColor> buildMapPanel(MapPanels.Kind kind, int width, int height) {
		final SquidPanel sp = buildSquidPanel(width, height);
		switch (kind) {
		case BG:
			mapBGPanel = sp;
			break;
		case FG:
			mapFGPanel = sp;
			break;
		case LIGHTS:
			mapLightsPanel = sp;
			break;
		case FOW:
			mapFowPanel = sp;
			break;
		}
		return new ForwardingGDXPanel(sp, colorCenter);
	}

	@Override
	protected InfoPanel<GDXColor> buildInfoPanel(int width, int height) {
		infoPanel = buildSquidPanel(width, height);
		return new InfoPanel<GDXColor>(colorCenter, new ForwardingGDXPanel(infoPanel, colorCenter)) {
			@Override
			public void clearAll() {
				/*
				 * Without that, the info panel isn't cleared.
				 * InfoPanel#squidClear() does not suffice.
				 */
				final ShapeRenderer sRender = new ShapeRenderer();
				sRender.begin(ShapeType.Filled);
				sRender.setColor(colorCenter.get(0, 0, 0));
				final Coord bottomLeft = sizeManager.getInfoPanelBottomLeftCorner();
				sRender.rect(bottomLeft.x, bottomLeft.y, sizeManager.getVisibleHorizontalCellsOfMap()
						* sizeManager.cellWidth, sizeManager.getInfoPanelHeight() * sizeManager.cellHeight);
				sRender.end();
				sRender.dispose();
			}
		};
	}

	@Override
	protected ISquidPanel<GDXColor> pushPanel(int panelWidth, int panelHeight, boolean opaque) {
		final SquidPanel backer = buildSquidPanel(panelWidth, panelHeight);
		return new ForwardingGDXPanel(backer, colorCenter);
	}

	@Override
	protected void popPanel(ICombinedPanel<GDXColor> panel) {

	}

	@Override
	protected Object pushMouseListener0(IMouseListener iml) {
		return null;
	}

	@Override
	protected void popMouseListener0(Object concrete) {

	}

	@Override
	protected IEvent buildPlayerTurnEvent(IAnimateElement player) {
		return new GDXPlayerTurnEvent(this, player);
	}

	@Override
	protected void drawMargin(Coord bottomLeft, int width, int height) {
		final ShapeRenderer sRender = new ShapeRenderer();
		sRender.begin(ShapeType.Filled);
		sRender.setColor(colorCenter.get(30, 30, 30));
		sRender.rect(bottomLeft.x, bottomLeft.y, width, height);
		sRender.end();
		sRender.dispose();
	}

	@Override
	protected GDXColor[][] buildFreshColorArray(int width, int height) {
		return new GDXColor[width][height];
	}

	@Override
	protected void refresh(boolean fow) {
		/* Doesn't make sense with libgdx */
	}

	@Override
	protected void refreshInfoPanel() {
		/* Doesn't make sense with libgdx */
	}

	@Override
	protected void putInfoPanel() {
		super.infoPanel.reput();
	}

	private void initLayout() {
		{
			final Group mapGroup = new Group();

			/* At the bottom left */
			mapGroup.setPosition(sizeManager.leftMargin, sizeManager.botMargin);

			mapGroup.addActorAt(0, mapBGPanel);
			mapGroup.addActorAt(1, mapFGPanel);
			mapGroup.addActorAt(2, mapLightsPanel);
			mapGroup.addActorAt(3, mapFowPanel);

			stage.addActor(mapGroup);
		}

		{
			/* Yep a group, otherwise setPosition does not work */
			final Group g = new Group();
			Coord infoPanelBottomLeft = sizeManager.getInfoPanelBottomLeftCorner();
			g.setPosition(infoPanelBottomLeft.x, infoPanelBottomLeft.y);
			g.addActorAt(4, infoPanel);

			stage.addActor(g);
		}

		needMarginRendering = true;
		needRendering = true;
	}

	private Stage buildStage() {
		return new Stage(new ScreenViewport());
	}

	private SquidPanel buildSquidPanel(int panelWidth, int panelHeight) {
		TextCellFactory tcf = new TextCellFactory();

		final int cellWidth = sizeManager.cellWidth;
		final int cellHeight = sizeManager.cellHeight;

		/* Must be coherent with #hasFontOfSize() */
		if (cellWidth == cellHeight) {
			if (cellWidth == 12) {
				tcf = tcf.defaultSquareFont();
				tcf = tcf.initByFont();
			} else if (cellWidth == 15) {
				/* Uses the default font in libgdx */
				tcf = tcf.font(new BitmapFont());
				tcf = tcf.initByFont();
			} else if (24 <= cellWidth && cellWidth <= 36 && Utils.isEven(cellWidth)) {
				// tcf = tcf.font("Zodiac-Square-24x24.fnt");
				// tcf = tcf.font("dejavu-sans-mono-24.fnt");

				final String fontFile = String.format("dejavu-sans-mono-%d.fnt", cellWidth - 2);

				if (Global.DEBUG)
					System.out.println("Using font file: " + fontFile);

				final BitmapFont font = new BitmapFont(Gdx.files.internal(fontFile));

				// font.getData().setScale(24f / 240f);
				tcf = tcf.font(font);
				tcf = tcf.initBySize();
				for (TextureRegion region : font.getRegions())
					region.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
			} else
				throw new IllegalArgumentException("No font for cell of size " + cellWidth);
		} else
			throw new IllegalStateException("Non square cells aren't supported");
		tcf = tcf.width(cellWidth).height(cellHeight);
		final SquidPanel result = new SquidPanel(panelWidth, panelHeight, tcf);
		return result;
	}

	/**
	 * A dumb container. See doc in {@link com.hgames.shared.Game.GameInput}
	 * too.
	 * 
	 * @author Clément Hurlin
	 */
	public static class GDXGameInput {

		public final String title;
		public final Coord screenSize;
		public final Coord widthAndHeight;
		public final int desiredMapCellSize;
		public final List<IPlayerInput> players;
		/* FIXME CH DELETE ME ? */
		public final SpriteBatch spriteBatch;

		public GDXGameInput(String title, Coord screenSize, Coord widthAndHeight, int desiredMapCellSize,
				List<IPlayerInput> players, SpriteBatch spriteBatch) {
			this.screenSize = screenSize;
			this.title = title;
			this.widthAndHeight = widthAndHeight;
			this.desiredMapCellSize = desiredMapCellSize;
			this.players = players;
			this.spriteBatch = spriteBatch;
		}

	}
}
