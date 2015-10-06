package com.hgames.gdx;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.ICombinedPanel;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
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

	protected final SpriteBatch batch;
	protected final Stage stage;
	protected/* Never null after initialization */@Nullable Group group;

	protected @Nullable SquidPanel mapBGPanel;

	protected @Nullable SquidPanel mapFGPanel;

	protected @Nullable SquidPanel mapLightsPanel;

	protected @Nullable SquidPanel mapFowPanel;

	protected @Nullable SquidPanel infoPanel;

	protected boolean needRendering;

	protected InputProcessor inputProcessor;

	public GDXGame(GDXGameInput gi) {
		this(gi, new Global());
	}

	private GDXGame(GDXGameInput gi, Global g) {
		super(new GameInput<GDXColor>(gi.title, new Global(), gi.widthAndHeight, new GDXColorCenter(),
				new AMALevelGenerator(g), gi.players));

		this.batch = gi.spriteBatch;
		this.stage = new Stage(new ScreenViewport(), gi.spriteBatch);

		this.inputProcessor = new GDXInputProcessor(this, new GDXKeysInterpretation());
	}

	public void go() {
		initScheduler();

		updateMaps(true);

		infoPanel.setPosition(width, mapHeight);

		stage.addActor(infoPanel);

		this.group = new Group();

		group.addActorAt(0, mapBGPanel);
		group.addActorAt(1, mapFGPanel);
		group.addActorAt(2, mapLightsPanel);
		group.addActorAt(3, mapFowPanel);

		group.setPosition(0, 0);

		stage.addActor(group);

		needRendering = true;
	}

	public void render() {
		if (needRendering) {
			Gdx.gl.glClearColor(1, 0, 0, 1);
			Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
			// not sure if this is always needed...
			Gdx.gl.glEnable(GL20.GL_BLEND);
			stage.draw();

			batch.begin();

			batch.end();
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
			System.out.println("Moved " + e + " to " + d);
			scheduler.popAndReschedulePlayerTurn();
		}
	}

	@Override
	public void updateMaps(boolean fow) {
		super.updateMaps(fow);
		needRendering = true;
	}

	@Override
	protected ISquidPanel<GDXColor> buildMapPanel(MapPanels.Kind kind, int width, int height) {
		final SquidPanel sp = new SquidPanel(width, height);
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
		infoPanel = new SquidPanel(width, height);
		return new InfoPanel<GDXColor>(colorCenter, new ForwardingGDXPanel(infoPanel, colorCenter));
	}

	@Override
	protected ISquidPanel<GDXColor> pushPanel(int panelWidth, int panelHeight, boolean opaque) {
		final SquidPanel backer = new SquidPanel(panelWidth, panelHeight);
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
	protected GDXColor[][] buildFreshColorArray(int width, int height) {
		return new GDXColor[width][height];
	}

	@Override
	protected void UIRun(Runnable r) {
		r.run();
	}

	/**
	 * A dumb container.
	 * 
	 * @author Clément Hurlin
	 */
	public static class GDXGameInput {

		public final String title;
		public final Coord widthAndHeight;
		public final List<IPlayerInput> players;
		public final SpriteBatch spriteBatch;

		public GDXGameInput(String title, Coord widthAndHeight, List<IPlayerInput> players,
				SpriteBatch spriteBatch) {
			this.title = title;
			this.widthAndHeight = widthAndHeight;
			this.players = players;
			this.spriteBatch = spriteBatch;
		}

	}
}
