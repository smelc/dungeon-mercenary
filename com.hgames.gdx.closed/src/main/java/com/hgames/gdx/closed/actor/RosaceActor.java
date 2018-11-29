package com.hgames.gdx.closed.actor;

import java.util.EnumMap;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.ColorAction;
import com.badlogic.gdx.utils.Disposable;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;

import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public class RosaceActor extends Actor implements Disposable {

	private final TextureRegion arrow;
	private /* @Nullable */ EnumMap<Direction, Color> dir2Color;
	private final RosaceActorStyle style;

	public RosaceActor(HAssetManager assets, RosaceActorStyle style) {
		/* TextureRegion has simpler draw methods */
		this.arrow = new TextureRegion(assets.getTextureRegion(TextureKind.BRACKET_RIGHT));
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

	/**
	 * @param direction
	 * @param honored
	 *            Whether the direction could be honored
	 */
	public void pressed(Direction direction, boolean honored) {
		if (dir2Color == null)
			dir2Color = new EnumMap<Direction, Color>(Direction.class);

		final float duration = 1f;
		final Color now = Color.WHITE;
		final Color target = honored ? Color.GREEN : Color.RED;
		final Color c = new Color();
		c.set(now); // Record starting color
		final ColorAction go = Actions.color(/* end color */target, duration * 0.5f);
		go.setColor(c); // Set color to modify
		final ColorAction back = Actions.color(/* end color */now, duration * 0.5f);
		back.setColor(c); // Set color to modify

		dir2Color.put(direction, c);

		addAction(Actions.sequence(go, back));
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

		final /* @Nullable */ Color color = dir2Color == null ? null : dir2Color.get(dir);
		final Color save;
		if (color == null)
			save = null;
		else {
			save = batch.getColor();
			batch.setColor(color);
		}
		batch.draw(arrow, x, y, originX, originY, drawnWidth, drawnHeight, 1, 1, rotation);
		if (save != null)
			batch.setColor(save);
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
