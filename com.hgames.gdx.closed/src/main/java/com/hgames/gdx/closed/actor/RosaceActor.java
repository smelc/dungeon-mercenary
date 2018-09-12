package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Disposable;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;

import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public class RosaceActor extends Actor implements Disposable {

	private final TextureRegion arrow;
	private final RosaceActorStyle style;

	public RosaceActor(HAssetManager assets, RosaceActorStyle style) {
		/* TextureRegion has simpler draw methods */
		this.arrow = new TextureRegion(assets.getTexture(TextureKind.BRACKET_RIGHT));
		this.style = style;
	}

	@Override
	public void dispose() {
		arrow.getTexture().dispose();
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		for (Direction dir : Direction.values()) {
			if (style.showDiagonals || !dir.isDiagonal())
				drawArrow(batch, dir);
		}
	}

	private void drawArrow(Batch batch, Direction dir) {
		float rotation = 0;

		float x = getX();
		float y = getY();
		final float width = getWidth();
		final float height = getHeight();

		final float drawnWidth = width / 3;
		final float drawnHeight = height / 3;

		final float originX = drawnWidth / 2;
		final float originY = drawnHeight / 2;

		switch (dir) {
		case DOWN:
			rotation = -90;
			break;
		case DOWN_LEFT:
			rotation = -135;
			break;
		case DOWN_RIGHT:
			rotation = -45;
			break;
		case LEFT:
			rotation = 180;
			break;
		case RIGHT:
			/* Leave rotation to 0 */
			break;
		case UP:
			rotation = 90;
			break;
		case UP_LEFT:
			rotation = 135;
			break;
		case UP_RIGHT:
			rotation = 45;
			break;
		case NONE:
			/* Nothing to do */
			return;
		}
		if (!dir.hasLeft())
			x += (width / 3) * (1 + (dir.hasRight() ? 1 : 0));
		if (!dir.hasDown())
			y += (width / 3) * (1 + (dir.hasUp() ? 1 : 0));

		batch.draw(arrow, x, y, originX, originY, drawnWidth, drawnHeight, 1, 1, rotation);
	}

	/**
	 * @author smelC
	 */
	public static final class RosaceActorStyle {

		public final boolean showDiagonals;

		public RosaceActorStyle(boolean showDiagonals) {
			this.showDiagonals = showDiagonals;
		}

	}

}
