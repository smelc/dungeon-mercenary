package com.hgames.gdx.closed.backend.pixels;

import static com.hgames.gdx.actions.GDXActions.TINT_BACK_RATIO;
import static com.hgames.gdx.actions.GDXActions.TINT_GO_RATIO;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.RunnableAction;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.backend.AbstractCellHighlighter;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.backend.tiles.TileStack;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.level.colors.IPixelsTheme;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.actions.GDXActions;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.actor.UniformActor;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.assets.TileToTextureRegion;
import com.hgames.gdx.closed.backend.ascii.AsciiMapBackend;
import com.hgames.gdx.closed.color.Vector2AndColor;
import com.hgames.gdx.closed.pool.GamePool;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @see PixelsLayersDrawer
 * @see AsciiMapBackend
 */
public final class PixelsMapBackend extends AbstractMapBackend<Color> {

	private Group actor;
	private /* @Nullable */ List<Vector2AndColor> highlights;
	private final PixelsLayersDrawer<Color> ldrawer;

	private Group mapGroup;
	private final TileToTextureRegion<Tile> tile2TextureRegion;

	public static final float DEFAULT_ALPHA = -1f;

	private static final boolean debug_grass_neighbor_bits = false;
	private static final boolean debug_wall_neighbor_bits = false;

	public PixelsMapBackend(GDXGame<?> game) {
		super(game);
		this.ldrawer = new PixelsLayersDrawer<Color>();
		this.tile2TextureRegion = game.gameScreen.getAssetManager().getTileToTextureRegion(game.getTitle());
	}

	@Override
	public void addAction(Action a) {
		if (actor != null)
			actor.addAction(a);
	}

	@Override
	public Actor createStandaloneActor(/* @Nullable */ BitmapFont font, Item item) {
		final StandaloneTileMachine tileMachine = new StandaloneTileMachine();
		tileMachine.pushItem(item);
		final Actor acteur = new StandaloneTileActor(this, tileMachine);
		return acteur;
	}

	@Override
	public Actor createStandaloneActor(BitmapFont font, IAnimate animate) {
		final StandaloneTileMachine tileMachine = new StandaloneTileMachine();
		tileMachine.pushAnimate(animate);
		final Actor acteur = new StandaloneTileActor(this, tileMachine);
		return acteur;
	}

	@Override
	public void dispose() {
		ldrawer.dispose();
		if (highlights != null) {
			highlights.clear();
			highlights = null;
		}
	}

	public void drawStack(Batch batch, TileStack stack, float xdrawn, float ydrawn, float rotation) {
		final int sz = stack.size();
		final IPixelsTheme theme = getPixelsTheme();
		for (int i = 0; i < sz; i++) {
			final Tile tile = stack.get(i);
			drawTile(batch, tile, theme, xdrawn, ydrawn, rotation);
		}
	}

	public void drawTile(Batch batch, Tile tile_, /* @Nullable */ IPixelsTheme theme_, float xdrawn, float ydrawn) {
		drawTile(batch, tile_, theme_, xdrawn, ydrawn, /* no rotation */ 0f);
	}

	/**
	 * @param batch
	 * @param tile_
	 * @param xdrawn
	 * @param ydrawn
	 * @param theme
	 *            To give if at hand, otherwise obtained internally.
	 */
	public void drawTile(Batch batch, Tile tile_, /* @Nullable */ IPixelsTheme theme_, float xdrawn, float ydrawn,
			float rotation) {
		if (tile_ == null) {
			assert false;
			return;
		}
		final Tile tile;
		{
			final IPixelsTheme theme = theme_ == null ? game.getColorCenter().getPixelsTheme() : theme_;
			assert theme != null;
			tile = theme == null ? tile_ : theme.interpret(tile_);
		}
		/* Set tile alpha */
		final Color bcolor = batch.getColor();
		batch.setColor(bcolor.r, bcolor.g, bcolor.b, bcolor.a * tile.alpha());
		final TextureRegion region = tile2TextureRegion.getTextureRegion(tile);
		final SizeManager sizeManager = game.getSizeManager();
		final int width = sizeManager.cellPixelsWidth;
		final int height = sizeManager.cellPixelsHeight;
		final float originx = width / 2;
		final float originy = height / 2;
		final float scaleX = 1f;
		final float scaleY = 1f;
		// public void draw (TextureRegion region, float x, float y, float originX,
		// float originY, float width, float height,
		// float scaleX, float scaleY, float rotation);
		batch.draw(region, xdrawn, ydrawn, originx, originy, width, height, scaleX, scaleY, rotation);
		/* Restore */
		batch.setColor(1, 1, 1, 1);
	}

	@Override
	public AbstractLayersDrawer<?> getLayersDrawer() {
		return ldrawer;
	}

	@Override
	public int height() {
		return ldrawer == null ? -1 : ldrawer.height();
	}

	@Override
	public boolean isActing() {
		if (actor == null)
			return false;
		if (0 < actor.getActions().size)
			return true;
		final SnapshotArray<Actor> children = actor.getChildren();
		children.begin();
		try {
			for (int i = 0; i < children.size; i++) {
				final Actor child = children.items[i];
				if (child == null)
					assert false;
				else {
					if (0 < child.getActions().size)
						return true;
				}
			}
			return false;
		} finally {
			children.end();
		}
	}

	@Override
	public boolean isASCII() {
		return false;
	}

	@Override
	public void putMaps(Level<?, Color> level, DrawOptions opts, double perlinCounter, int horizontalVisibleCells,
			int verticalVisibleCells) {
		clearHighlights();
		ldrawer.setLevelAndViewport(level, horizontalVisibleCells, verticalVisibleCells);
		ldrawer.draw(game, opts, perlinCounter);
		if (actor == null) {
			actor = new Group() {
				@Override
				public void draw(Batch batch, float parentAlpha) {
					final TileStack[][] layers = ldrawer.getLayers();
					if (layers == null)
						Global.errLog(Tags.RENDER,
								PixelsMapBackend.class.getSimpleName() + ": layers should not be null at this point");
					else {
						PixelsMapBackend.this.drawStack2DArray(batch, parentAlpha, layers);
					}
					// super.draw after, coz children are on top
					super.draw(batch, parentAlpha);
				}
			};
			final SizeManager sizeManager = game.getSizeManager();
			actor.setSize(sizeManager.cellPixelsWidth * horizontalVisibleCells,
					sizeManager.cellPixelsHeight * verticalVisibleCells);
			if (mapGroup == null)
				Global.errLog(Tags.RENDER,
						getClass().getSimpleName() + ": mapGroup should not be null when putting maps");
			else
				mapGroup.addActor(actor);
			// actor.setDebug(true);
		}
		assert mapGroup.getChildren().contains(actor, true);

		highlighter.highlight(game, level);
	}

	@Override
	public void setMapGroup(Group g) {
		this.mapGroup = g;
	}

	@Override
	public void slide(MapPanelKind pkind, Coord absoluteSrc, int xsrc, int ysrc, StandaloneTileMachine tiles, String s,
			Color color, Coord absoluteDst, int xdst, int ydst, float duration, Runnable post) {
		if (actor != null && ldrawer != null) {
			if (tiles == null)
				assert false;
			else {
				final SizeManager szm = game.getSizeManager();
				final Coord gdxStart = ldrawer.absoluteToGdxViewPort(szm, absoluteSrc, true);
				final Coord gdxEnd = ldrawer.absoluteToGdxViewPort(szm, absoluteDst, true);
				if (gdxStart != null && gdxEnd != null) {
					final Actor sactor = new StandaloneTileActor(this, tiles);
					/* Set initial position */
					GDXUtils.setPosition(sactor, gdxStart);
					/* Add action to move */
					sactor.addAction(
							Actions.sequence(Actions.moveTo(gdxEnd.x, gdxEnd.y, duration), new RecallAction(sactor)));
					/* Set origin, required for the rotation */
					sactor.setOrigin(Align.center);
					/* Set rotation */
					final double degrees = -Coord.degrees(absoluteSrc, absoluteDst);
					sactor.setRotation((float) degrees);
					actor.addActor(sactor);
				}
			}
		}
		addPost(duration, post);
	}

	@Override
	public void tint(MapPanelKind pkind, float delay, Coord absolute, int relativex, int relativey, Color tinter,
			StandaloneTileMachine machine, float duration, Runnable post) {
		if (actor != null && ldrawer != null) {
			final SizeManager szm = game.getSizeManager();
			final Coord gdxPos = ldrawer.absoluteToGdxViewPort(szm, absolute, true);
			if (gdxPos != null) {
				/* Because base durations are too small */
				final float pixelsDuration = duration * 2f;
				/* Prepare actions */
				final boolean bdelay = 0 < delay;
				final int nbActions = (bdelay ? 1 : 0) + (machine == null ? 1 : 2) + 1;
				final Action[] actions = new Action[nbActions];
				int i = 0;
				if (bdelay)
					actions[i++] = Actions.delay(delay);

				/* Build the actor */
				final Actor tintedActor;
				if (machine == null) {
					tintedActor = new UniformActor(szm.cellPixelsWidth, szm.cellPixelsHeight);
					tintedActor.getColor().set(Color.CLEAR);
					actions[i++] = GDXActions.tintAction(tintedActor, tinter, pixelsDuration);
				} else {
					tintedActor = new StandaloneTileActor(this, machine);
					tintedActor.setColor(1, 1, 1, 0);
					actions[i++] = Actions.fadeIn(TINT_GO_RATIO * pixelsDuration);
					actions[i++] = Actions.fadeOut(TINT_BACK_RATIO * pixelsDuration);
				}

				/* Finish actions */
				actions[i++] = new RecallAction(tintedActor);
				tintedActor.addAction(Actions.sequence(actions));

				/* Prepare display */
				GDXUtils.setPosition(tintedActor, gdxPos);
				actor.addActor(tintedActor);
			}
		}
		addPost(duration, post);
	}

	@Override
	public int width() {
		return ldrawer == null ? -1 : ldrawer.width();
	}

	@Override
	protected Actor createActor(StandaloneTileMachine tiles, String str, Color color) {
		return new StandaloneTileActor(this, tiles);
	}

	@Override
	protected AbstractCellHighlighter<Color> createHighlighter() {
		return new AbstractCellHighlighter<Color>() {
			@Override
			protected void highlight(MapPanelKind pkind, Coord coord, boolean meanOrFull, Color color) {
				switch (pkind) {
				case BG:
				case FG:
				case FOW:
				case LIGHTS:
					return;
				case LIGHTS_UNDER_FOW:
					putHighlight(coord, color);
					return;
				}
				throw Exceptions.newUnmatchedISE(pkind);
			}
		};
	}

	@Override
	protected Actor createMapActor(Item item) {
		final Actor acteur = createStandaloneActor(null, item);
		final SizeManager szm = game.getSizeManager();
		acteur.setSize(szm.cellPixelsWidth, szm.cellPixelsHeight);
		return acteur;
	}

	@Override
	protected /* @Nullable */ Group getSupport() {
		return actor;
	}

	private void addPost(float delay, /* @Nullable */ Runnable post) {
		if (post == null)
			return;
		final Action runnable = Actions.run(post);
		final Action posted = delay == 0f ? runnable : Actions.sequence(Actions.delay(delay), runnable);
		addAction(posted);
	}

	private void clearHighlights() {
		if (highlights == null)
			return;
		final GamePool<?, Color> gpool = game.getGamePool();
		final int sz = highlights.size();
		for (int i = 0; i < sz; i++) {
			final Vector2AndColor vec2c = highlights.get(i);
			if (vec2c == null)
				assert false;
			else
				/* (V2C-ALLOC/FREE) */
				gpool.freeVector2AndColor(vec2c);
		}
		highlights.clear();
	}

	private void debugNeighbors(Batch batch, float tileHeight, int x, int y, float ytop, float xdrawn, float ydrawn,
			boolean grass, boolean wall) {
		final HAssetManager assetManager = game.gameScreen.getAssetManager();
		final BitmapFont font = assetManager.getSerifFont((int) (tileHeight / 2), false);
		final Level<?, Color> level = game.getCurrentLevel();
		final Coord lastBot = ldrawer.getLastBotLeftCellMapDrawn();
		final IMapCell mc = level.getMapCellAt(lastBot.translate(x, -y));
		switch (mc.getMapCellKind()) {
		case CHASM:
			return;
		case FLOOR:
			if (grass) {
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final int bits = floor.getGrassNeighborsBits();
				if (0 < bits)
					font.draw(batch, String.valueOf(bits), xdrawn, (ytop - ydrawn));
			}
			return;
		case WALL:
			if (wall) {
				final IMapCell.Wall w = (IMapCell.Wall) mc;
				final int bits = w.getWallNeighborsBits();
				if (0 < bits)
					font.draw(batch, String.valueOf(bits), xdrawn, (ytop - ydrawn));
			}
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void drawHighlights(Batch batch) {
		if (highlights == null)
			return;
		final int sz = highlights.size();
		if (0 == sz)
			return;
		final SizeManager szm = game.getSizeManager();
		for (int i = 0; i < sz; i++) {
			final Vector2AndColor vec2c = highlights.get(i);
			if (vec2c == null)
				assert false;
			else {
				final float x = vec2c.x;
				final float y = vec2c.y;
				final Color color = vec2c.getColor();
				final float asave = color.a;
				color.a = asave / 2;
				final Texture texture = game.gameScreen.getAssetManager().getTexture(TextureKind.PIXMAP);
				GDXUtils.drawRectangle(batch, texture, color, x, y, szm.cellPixelsWidth, szm.cellPixelsHeight);
				color.a = asave;
				GDXUtils.drawRectangleFrame(batch, texture, color, x, y, szm.cellPixelsWidth, szm.cellPixelsHeight);
			}
		}
	}

	private void drawStack2DArray(Batch batch, @SuppressWarnings("unused") float parentAlpha, TileStack[][] layers) {
		final IPixelsTheme theme = getPixelsTheme();
		if (theme == null)
			/* Cannot do */
			return;

		final int width = layers.length;
		final int height = width == 0 ? 0 : layers[0].length;
		final SizeManager sizeManager = game.getSizeManager();
		final int tileWidth = sizeManager.cellPixelsWidth;
		final int tileHeight = game.getSizeManager().cellPixelsHeight;

		/*
		 * No need to offset by mapGroup.get{X,Y}(), because the drawing actor is a
		 * child of mapGroup. Hence it is offseted already.
		 */
		final float ytop = height * tileHeight;

		/* To avoid https://badlogicgames.com/forum/viewtopic.php?f=11&t=4672 */
		batch.setColor(1, 1, 1, 1);

		final boolean debugNeighborsBits = debug_grass_neighbor_bits || debug_wall_neighbor_bits;

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final TileStack stack = layers[x][y];
				if (stack == null)
					/* Nothing seen there */
					continue;
				final int sz = stack.size();
				final float xdrawn = x * tileWidth;
				assert 0 <= xdrawn;
				final float ydrawn = ytop - (y * tileHeight) - tileHeight;
				if (debugNeighborsBits)
					batch.setColor(1, 1, 1, 0.5f);
				for (int i = 0; i < sz; i++) {
					drawTile(batch, stack.get(i), theme, xdrawn, ydrawn);
				}
				if (debugNeighborsBits) {
					batch.setColor(1, 1, 1, 1);
					debugNeighbors(batch, tileHeight, x, y, ytop, xdrawn, ydrawn, debug_grass_neighbor_bits,
							debug_wall_neighbor_bits);
				}

			}
		}

		drawHighlights(batch);
	}

	private /* @Nullable */ IPixelsTheme getPixelsTheme() {
		final ILevelColors<Color> colors = game.getColorCenter().getLevelColors();
		if (colors == null) {
			Global.errLog(Tags.RENDER, "Cannot draw without " + ILevelColors.class.getSimpleName() + " instance");
			return null;
		} else
			return colors.getPixelsTheme();
	}

	/**
	 * @param batch
	 * @return A coordinate in the map (not the viewport)
	 */
	private void putHighlight(Coord coord, Color color) {
		final SizeManager szm = game.getSizeManager();
		final Coord map = ldrawer.absoluteToGdxViewPort(szm, coord, true);
		if (map == null)
			return;
		if (highlights == null)
			highlights = Lists.newArrayList();
		final GamePool<?, Color> gpool = game.getGamePool();
		/* (V2C-ALLOC/FREE) */
		final Vector2AndColor vec2c = gpool.obtainVector2AndColor();
		vec2c.set(map.x, map.y);
		vec2c.setColor(color);
		highlights.add(vec2c);
	}

	/**
	 * @author smelC
	 */
	private class RecallAction extends RunnableAction {

		private final Actor concerned;

		protected RecallAction(Actor a) {
			this.concerned = a;
		}

		@Override
		public void run() {
			final Group g = PixelsMapBackend.this.actor;
			if (g != null)
				g.removeActor(concerned);
			if (concerned instanceof Disposable) {
				final Disposable disposable = (Disposable) concerned;
				Disposables.safeDispose(disposable);
			}
		}

	}

}
