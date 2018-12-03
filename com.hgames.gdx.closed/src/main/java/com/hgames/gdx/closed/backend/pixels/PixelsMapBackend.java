package com.hgames.gdx.closed.backend.pixels;

import static com.hgames.gdx.actions.GDXActions.TINT_BACK_RATIO;
import static com.hgames.gdx.actions.GDXActions.TINT_GO_RATIO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.backend.AbstractCellHighlighter;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.TileStack;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.wall.Stair;
import com.hgames.core.gridelement.wall.Stair.StairKind;
import com.hgames.core.item.Item;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.level.colors.IPixelsTheme;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.actions.GDXActions;
import com.hgames.gdx.actor.TextureRegionActor;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.backend.ascii.AsciiMapBackend;
import com.hgames.gdx.closed.color.Vector2AndColor;
import com.hgames.gdx.closed.pool.GamePool;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * Drawing pixels-stuff on the map.
 * 
 * @author smelC
 * 
 * @see PixelsLayersDrawer
 * @see AsciiMapBackend
 * @see IPixelsBackend
 */
public final class PixelsMapBackend extends AbstractMapBackend<Color> {

	private Group actor;
	private /* @Nullable */ List<Vector2AndColor> highlights;
	private final PixelsLayersDrawer<Color> ldrawer;

	private Group mapGroup;
	private final PixelsBackend<Color> core;

	private final List<HAnimation<TextureRegion>> animations;

	private /*@Nullable*/ Map<IAnimate, Actor> animateToColor;
	private /*@Nullable*/ Map<IAnimate, Actor> animateToOffset;

	private float stateTime = 0;

	public static final float DEFAULT_ALPHA = -1f;

	private static final boolean debug_grass_neighbor_bits = false;
	private static final boolean debug_wall_neighbor_bits = false;

	public PixelsMapBackend(final GDXGame<?> game) {
		super(game);
		this.animations = Lists.newArrayList();
		final HTitle<?> title = game.getTitle();

		this.ldrawer = new PixelsLayersDrawer<Color>(title) { 
			@Override
			protected void notifyOfLevelChange() {
				super.notifyOfLevelChange();
				animations.clear();
			}
		};

		final SizeManager szm = game.getSizeManager();
		this.core = new PixelsBackend<Color>(game.gameScreen.getAssetManager(), title) {
			@Override
			public int getCellPixelsHeight() {
				return szm.cellPixelsHeight;
			}

			@Override
			public int getCellPixelsWidth() {
				return szm.cellPixelsWidth;
			}

			@Override
			public IPixelsTheme getPixelsTheme() {
				return game.getColorCenter().getPixelsTheme();
			}

			@Override
			protected Color tint(IAnimate animate) {
				if (animateToColor == null) return null;
				final Actor a = animateToColor.get(animate);
				return a == null ? null : a.getColor();
			}

			@Override
			protected boolean offset(IAnimate animate, Vector2 buf) {
				if (animateToOffset == null) return false;
				final Actor a = animateToOffset.get(animate);
				if (a == null) return false;
				buf.x = a.getX();
				buf.y = a.getY();
				return true;
			}
		};
	}

	@Override
	public void addAction(Action a) {
		if (actor != null)
			actor.addAction(a);
	}

	@Override
	public Actor createStandaloneActor(/* @Nullable */ BitmapFont font, Item item) {
		return core.createStandaloneActor(item);
	}

	@Override
	public Actor createStandaloneActor(/*@Nullable*/ BitmapFont font, IAnimate animate) {
		return core.createStandaloneActor(animate);
	}

	@Override
	public void dispose() {
		ldrawer.dispose();
		if (animations != null) { animations.clear(); }
		if (highlights != null) { highlights.clear(); highlights = null; }
	}

	public IPixelsBackend getCore() {
		return core;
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
		final int nba = animations.size();
		for (int i = 0; i < nba; i++) {
			if (animations.get(i).on) return true;
		}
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
					if (layers == null) Global.errLog(Tags.RENDER, PixelsMapBackend.class.getSimpleName() + ": layers should not be null at this point");
					else PixelsMapBackend.this.drawStack2DArray(batch, parentAlpha, layers);

					{
						batch.setColor(1, 1, 1, 0.75f);
						final int nba = animations.size();
						stateTime += Gdx.graphics.getDeltaTime();
						boolean any = false;
						for (int i = 0; i < nba; i++) {
							final HAnimation<TextureRegion> anim = animations.get(i);
							if (!anim.on) continue;
							final TextureRegion frame = anim.getKeyFrame(stateTime);
							core.drawTextureRegion(batch, frame, anim.x, anim.y, 0);
							any |= true;
						}
						if (any) Gdx.graphics.requestRendering();
						batch.setColor(1, 1, 1, 1);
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

		updateAnimations(level);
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
					final Actor sactor = new StandaloneTileActor(core, tiles);
					/* Set initial position */
					GDXUtils.setPosition(sactor, gdxStart);
					sactor.addAction(
							Actions.sequence(Actions.moveTo(gdxEnd.x, gdxEnd.y, duration),
											 Actions.removeActor(sactor)));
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
	public void slidenback(final IAnimate animate, Direction dir) {
		if (actor == null) { Global.errLog(Tags.RENDER, "Cannot slidenback " + animate); return; }
		if (animateToOffset == null) animateToOffset = new HashMap<IAnimate, Actor>();
		else animateToOffset.remove(animate);
		/* This Actor simply serves as a container to the updated color */
		final Actor holder = new Actor();
		final SizeManager szm = game.getSizeManager();
		final float div = 5;
		final Action action = Actions.sequence(
				GDXActions.slidenbackAction(holder,
						(szm.cellPixelsWidth / div) * dir.deltaX,
						(szm.cellPixelsHeight / div) * (-dir.deltaY),
						Interpolation.smooth, 0.1f),
				Actions.run(new Runnable() {
					@Override
					public void run() {
						if (animateToOffset.get(animate) == holder)
							animateToOffset.remove(animate);
					}
				}),
				Actions.removeActor());
		holder.addAction(action);
		actor.addActor(holder);
		animateToOffset.put(animate, holder);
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
					tintedActor = new TextureRegionActor(szm.cellPixelsWidth, szm.cellPixelsHeight,
							game.gameScreen.getAssetManager().getTextureRegion(TextureKind.PIXMAP));
					tintedActor.getColor().set(Color.CLEAR);
					actions[i++] = GDXActions.tintAction(tintedActor, tinter, pixelsDuration);
				} else {
					tintedActor = new StandaloneTileActor(core, machine);
					tintedActor.setColor(1, 1, 1, 0);
					actions[i++] = Actions.fadeIn(TINT_GO_RATIO * pixelsDuration);
					actions[i++] = Actions.fadeOut(TINT_BACK_RATIO * pixelsDuration);
				}

				/* Finish actions */
				actions[i++] = Actions.removeActor(tintedActor);
				tintedActor.addAction(Actions.sequence(actions));
				tintedActor.setDebug(true);

				/* Prepare display */
				GDXUtils.setPosition(tintedActor, gdxPos);
				actor.addActor(tintedActor);
			}
		}
		addPost(duration, post);
	}

	@Override
	public void tint(final IAnimate animate, Color color) {
		if (actor == null) { Global.errLog(Tags.RENDER, "Cannot tint " + animate); return; }
		if (animateToColor == null) animateToColor = new HashMap<IAnimate, Actor>();
		else animateToColor.remove(animate);
		/* This Actor simply serves as a container to the updated color */
		final Actor holder = new Actor();
		final Action action = Actions.sequence(
				GDXActions.tintAction(holder, color, 1),
				Actions.run(new Runnable() {
					@Override
					public void run() {
						if (animateToColor.get(animate) == holder)
							animateToColor.remove(animate);
					}
				}),
				Actions.removeActor());
		holder.addAction(action);
		actor.addActor(holder);
		animateToColor.put(animate, holder);
	}

	@Override
	public int width() {
		return ldrawer == null ? -1 : ldrawer.width();
	}

	@Override
	protected Actor createActor(StandaloneTileMachine tiles, String str, Color color) {
		return core.createActor(tiles);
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

	protected void updateAnimations(Level<?, ?> level) {
		final SizeManager szm = game.getSizeManager();
		final List<Coord> exits = level.getExits();
		final ILevelFovService fov = level.getFovService();
		final int nbe = exits.size();
		for (int i = 0; i < nbe; i++) {
			final Coord exit = exits.get(i);
			final IMapCell mc = level.getMapCellAt(exit);
			final boolean visible = fov.visibleByPlayersFOV(exit);
			if (!visible) {
				final HAnimation<TextureRegion> animation = findAnimation(exit);
				if (animation != null) { animation.on = false; }
				continue;
			}
			if (mc == null || mc.getMapCellKind() != MapCellKind.WALL) { assert false; continue; }
			final Wall wall = (Wall) mc;
			if (!(wall instanceof Stair)) { assert false; continue; }
			final StairKind sk = ((Stair) wall).getStairKind();
			switch (sk) {
			case ARCH: continue; /* No highlighting */
			case DOWN: case UP: case ESCAPE: 
				break;
			}
			HAnimation<TextureRegion> animation = findAnimation(exit);
			if (animation == null) { animation = HAnimation.create(game, exit);
			                         animations.add(animation); }
			else animation.on |= true;
			assert animation.on == true;
			final Coord abs = ldrawer.absoluteToGdxViewPort(szm, exit, false);
			if (abs == null) { animation.on = false; continue; }
			animation.x = abs.x;
			animation.y = abs.y;
		}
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
				final TextureRegion texture = game.gameScreen.getAssetManager().getTextureRegion(TextureKind.PIXMAP);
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
				final float xdrawn = x * tileWidth;
				assert 0 <= xdrawn;
				final float ydrawn = ytop - (y * tileHeight) - tileHeight;
				if (debugNeighborsBits) batch.setColor(1, 1, 1, 0.5f);
				core.drawStack(batch, stack, xdrawn, ydrawn, 0);
				if (debugNeighborsBits) {
					batch.setColor(1, 1, 1, 1);
					debugNeighbors(batch, tileHeight, x, y, ytop, xdrawn, ydrawn, debug_grass_neighbor_bits,
							debug_wall_neighbor_bits);
				}

			}
		}

		drawHighlights(batch);
	}

	private HAnimation<TextureRegion> findAnimation(Coord coord) {
		final int nba = animations.size();
		for (int i = 0; i < nba; i++) {
			final HAnimation<TextureRegion> animation = animations.get(i);
			if (animation.where.equals(coord)) return animation;
		}
		return null;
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
		if (map == null) return;
		if (highlights == null)
			highlights = Lists.newArrayList();
		final GamePool<?, Color> gpool = game.getGamePool();
		/* (V2C-ALLOC/FREE) */
		final Vector2AndColor vec2c = gpool.obtainVector2AndColor();
		vec2c.set(map.x, map.y);
		vec2c.setColor(color);
		highlights.add(vec2c);
	}

}
