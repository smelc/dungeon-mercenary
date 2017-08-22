package com.hgames.gdx.closed;

import java.util.EnumMap;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.hgames.core.Global.ILogger;
import com.hgames.core.Tags;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.color.ColorCenter;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.generation.map.DungeonGenerator;
import com.hgames.rhogue.generation.map.DungeonGenerators;
import com.hgames.rhogue.generation.map.DungeonProgression;
import com.hgames.rhogue.generation.map.DungeonProgression.Progression;
import com.hgames.rhogue.generation.map.DungeonSymbol;
import com.hgames.rhogue.tests.generation.map.ConsoleDungeonDrawer;
import com.hgames.rhogue.tests.generation.map.DungeonSymbolDrawer;

import squidpony.SquidTags;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidmath.RNG;

/**
 * Class containing everything to draw how {@link DungeonGenerator} proceeds.
 * 
 * @author smelC
 */
public final class DungeonGeneratorApplicationAdapter extends ApplicationAdapter {

	// private TextureRegion region;
	// ...
	// texture = new Texture(Gdx.files.internal("image.png"));
	// region = new TextureRegion(texture, 20, 20, 50, 50);
	// ...
	// batch.begin();
	// batch.draw(region, 10, 10);
	// batch.end();

	public final PlatformDependent ipd;
	public final HAssetManager assetManager;

	protected final HColorCenter<Color> colorCenter;
	protected final IPanelBuilder ipb;

	protected final int chosenCellSize = 24;

	protected final ILogger logger;

	protected Screen screen;

	// For testing purposes
	private static final int FIRST_SEED = 32;

	public DungeonGeneratorApplicationAdapter(PlatformDependent ipd) {
		this.ipd = ipd;
		this.assetManager = new HAssetManager();
		this.colorCenter = new ColorCenter(ipd.newRNG(), null);
		this.logger = ipd.getLogger();
		this.ipb = new HPanelBuilder(colorCenter, assetManager);
	}

	@Override
	public void create() {
		{
			/* Cannot do that during the constructor. Gdx.input isn't ready. */
			if (Gdx.input.getInputProcessor() == null)
				/* Initial creation */
				Gdx.input.setInputProcessor(getInputProcessor());
		}

		logger.log(Tags.LIFE_CYCLE, "Receiving a CREATE event", false);
		create0(FIRST_SEED);
	}

	@Override
	public void render() {
		final long start = System.nanoTime();
		render0();
		final long end = System.nanoTime();
		System.out.println("Top-level render in " + TimeUnit.NANOSECONDS.toMillis(end - start) + "ms");
	}

	@Override
	public void pause() {
		logger.log(Tags.LIFE_CYCLE, "Receiving a PAUSE event", false);
	}

	@Override
	public void resize(int width, int height) {
		logger.log(Tags.LIFE_CYCLE, "Receiving a RESIZE event: " + width + "x" + height, false);
		create0(FIRST_SEED);
	}

	@Override
	public void resume() {
		logger.log(Tags.LIFE_CYCLE, "Receiving a RESUME event", false);
		render0();
	}

	private void create0(int seed) {
		Gdx.graphics.setContinuousRendering(false);
		Gdx.graphics.requestRendering();
		screen = new DungeonScreen(logger, assetManager, seed);
		render0();
	}

	private void render0() {
		if (screen != null)
			screen.render(Gdx.graphics.getDeltaTime());
	}

	private InputProcessor getInputProcessor() {
		return new InputProcessor() {

			@Override
			public boolean keyDown(int keycode) {
				return true;
			}

			@Override
			public boolean keyUp(int keycode) {
				if (Keys.F5 == keycode) {
					DungeonGeneratorApplicationAdapter.this.create0(new Random().nextInt());
					return true;
				}
				return false;
			}

			@Override
			public boolean keyTyped(char character) {
				return false;
			}

			@Override
			public boolean touchDown(int screenX, int screenY, int pointer, int button) {
				return false;
			}

			@Override
			public boolean touchUp(int screenX, int screenY, int pointer, int button) {
				return false;
			}

			@Override
			public boolean touchDragged(int screenX, int screenY, int pointer) {
				return false;
			}

			@Override
			public boolean mouseMoved(int screenX, int screenY) {
				return false;
			}

			@Override
			public boolean scrolled(int amount) {
				return false;
			}
		};
	}

	/**
	 * @author smelC
	 */
	public static class DungeonDrawer {

		/** The x offset when drawing */
		protected final float xpos;
		/** The y offset when drawing */
		protected final float ypos;

		protected final Texture texture;
		private final EnumMap<oryx_16bit_fantasy_world, TextureRegion> sprite2region;

		protected DungeonDrawer(AssetManager assetManager, float xpos, float ypos) {
			this.xpos = xpos;
			this.ypos = ypos;

			System.out.println("Starting loading the texture");
			assetManager.load(oryx_16bit_fantasy_world.FILENAME, Texture.class);
			assetManager.finishLoading();
			this.texture = assetManager.get(oryx_16bit_fantasy_world.FILENAME, Texture.class);
			System.out.println("Done loading the texture");
			this.sprite2region = new EnumMap<oryx_16bit_fantasy_world, TextureRegion>(
					oryx_16bit_fantasy_world.class);
		}

		// protected DungeonDrawer(DungeonDrawer previous) {
		// this.texture = previous.texture;
		// this.sprite2region = previous.sprite2region;
		// }

		public void draw(Batch batch, DungeonSymbol[][] dungeon) {
			gdxDraw(batch, dungeon);
		}

		protected void gdxDraw(Batch batch, DungeonSymbol[][] dungeon) {
			drawDebug(dungeon);

			final long start = System.nanoTime();
			final int width = dungeon.length;
			final int height = width == 0 ? 0 : dungeon[0].length;
			for (int x = 0; x < width; x++) {
				for (int y = height - 1; 0 <= y; y--) {
					final DungeonSymbol sym = dungeon[x][y];
					if (sym == null)
						continue;
					final TextureRegion region = getTextureRegion(mapDungeonSymbol(sym));
					batch.draw(region, xpos + (x * 24), ypos + (y * 24));
				}
			}
			final long end = System.nanoTime();
			System.out.println("Drawn in " + TimeUnit.NANOSECONDS.toMillis(end - start) + "ms");
		}

		private TextureRegion getTextureRegion(oryx_16bit_fantasy_world sprite) {
			TextureRegion region = sprite2region.get(sprite);
			if (region == null) {
				final int[] buf = new int[2];
				sprite.pourBottomLeft(buf);
				region = new TextureRegion(texture, buf[0], buf[1], oryx_16bit_fantasy_world.SIZE,
						oryx_16bit_fantasy_world.SIZE);
				sprite2region.put(sprite, region);
			}
			assert region != null;
			return region;
		}

		private static oryx_16bit_fantasy_world mapDungeonSymbol(DungeonSymbol sym) {
			switch (sym) {
			case CHASM:
				return oryx_16bit_fantasy_world.CHASM;
			case DEEP_WATER:
				return oryx_16bit_fantasy_world.DEEP_WATER;
			case DOOR:
				return oryx_16bit_fantasy_world.DOOR;
			case FLOOR:
				return oryx_16bit_fantasy_world.FLOOR1;
			case GRASS:
				return oryx_16bit_fantasy_world.GRASS;
			case HIGH_GRASS:
				throw Exceptions.newUnmatchedISE(sym);
			case SHALLOW_WATER:
				throw Exceptions.newUnmatchedISE(sym);
			case STAIR_DOWN:
				return oryx_16bit_fantasy_world.STAIR_DOWN;
			case STAIR_UP:
				return oryx_16bit_fantasy_world.STAIR_UP;
			case WALL:
				return oryx_16bit_fantasy_world.BOULDER;
			}
			throw Exceptions.newUnmatchedISE(sym);
		}

		/**
		 * @author smelC
		 */
		private enum oryx_16bit_fantasy_world {
			BOULDER, CHASM, DOOR, FLOOR1, GRASS, DEEP_WATER, STAIR_DOWN, STAIR_UP;

			private static final String FILENAME = "oryx_16bit_fantasy_world.png";
			private static final int SIZE = 24;

			private void pourBottomLeft(int[] buf) {
				switch (this) {
				case BOULDER:
					buf[0] = 24;
					buf[1] = 24;
					return;
				case CHASM:
					buf[0] = 696;
					buf[1] = 168;
					return;
				case DEEP_WATER:
					buf[0] = 120;
					buf[1] = 1232;
					return;
				case DOOR:
					buf[0] = 696;
					buf[1] = 72;
					return;
				case FLOOR1:
					buf[0] = 96;
					buf[1] = 24;
					return;
				case GRASS:
					buf[0] = 960;
					buf[1] = 408;
					return;
				case STAIR_DOWN:
					buf[0] = 216;
					buf[1] = 24;
					return;
				case STAIR_UP:
					buf[0] = 192;
					buf[1] = 24;
					return;
				}
				throw Utils.newUnmatchedISE(this);
			}
		}

		private static void drawDebug(DungeonSymbol[][] dungeon) {
			final ConsoleDungeonDrawer consoleDrawer = new ConsoleDungeonDrawer(new DungeonSymbolDrawer());
			consoleDrawer.draw(dungeon);
		}

	}

	/**
	 * @author smelC
	 */
	public class DungeonScreen implements Screen {

		protected final DungeonDrawer drawer;
		protected final DungeonProgression dprogression;
		protected final DungeonSymbol[][] dungeon;

		protected final Batch batch;
		protected int lastDrawn = -1;

		protected DungeonScreen(ILogger logger, AssetManager manager, int seed) {
			final float fwidth = Gdx.graphics.getWidth();
			final float fheight = Gdx.graphics.getHeight();
			final int width = MathUtils.floor(fwidth / 24);
			final int height = MathUtils.floor(fheight / 24);
			this.batch = new SpriteBatch();

			logger.log(SquidTags.GENERATION, "Generating a " + width + "x" + height + " dungeon", false);
			final DungeonGenerators dgens = new DungeonGenerators(new RNG(seed), width, height);
			final DungeonGenerator dgen = dgens.rogueLikeGenerator();
			drawer = new DungeonDrawer(manager, (fwidth - (width * 24)) / 2, (fheight - (height * 24)) / 2);

			this.dprogression = new DungeonProgression();
			dgen.setDrawer(dprogression);
			dgen.generate();

			this.dungeon = new DungeonSymbol[width][height];

			if (!this.dprogression.isEmpty())
				Gdx.graphics.requestRendering();
		}

		@Override
		public void dispose() {
			/* Nothing done */
		}

		@Override
		public void hide() {
			/* Nothing done */
		}

		@Override
		public void pause() {
			/* Nothing done */
		}

		@Override
		public void render(float arg0) {
			final Progression[][] progression = dprogression.getProgression();
			final int width = progression.length;
			final int height = width == 0 ? 0 : progression[0].length;
			if (width == 0 || height == 0)
				return;
			final int next = lastDrawn + 1;
			final Progression zerozero = progression[0][0];
			final int sz = zerozero.size();
			if (sz <= next)
				/* Everything drawn already */
				return;

			for (int x = 0; x < width; x++) {
				for (int y = height - 1; 0 <= y; y--)
					dungeon[x][y] = progression[x][y].get(next);
			}
			lastDrawn++;
			if (next < sz)
				Gdx.graphics.requestRendering();

			Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
			batch.begin();
			drawer.draw(batch, dungeon);
			batch.end();

			Gdx.graphics.requestRendering();
		}

		@Override
		public void resize(int arg0, int arg1) {
			dispose();
		}

		@Override
		public void resume() {
			/* Nothing done */
		}

		@Override
		public void show() {
			/* Nothing done */
		}

	}
}
