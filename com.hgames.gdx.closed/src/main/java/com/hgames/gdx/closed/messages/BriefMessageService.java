package com.hgames.gdx.closed.messages;

import java.util.Collection;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.RunnableAction;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.IMessages.MessageStyle;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.GDXGame.UIElement;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.messages.brief.BriefMessages;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
final class BriefMessageService extends AbstractMessageService {

	protected List<MessageActor> alives = null;
	protected /* @Nullable */ Pool<MessageActor> largeMessageActorsPool;

	protected /* @Nullable */ Pool<MessageActor> smallMessageActorsPool;

	BriefMessageService(GDXGame<?> game) {
		super(game);
	}

	@Override
	public void clear() {
		final Group group = game.getMapGroup();
		if (group == null)
			return;
		final SnapshotArray<Actor> children = group.getChildren();
		for (int i = 0; i < children.size; i++) {
			final Actor actor = children.get(i);
			if (actor instanceof MessageActor)
				runEndAction(this, (MessageActor) actor);
		}
	}

	@Override
	public void handleMapViewPortChange(int deltax, int deltay) {
		if (alives == null)
			return;
		final SizeManager szm = game.getSizeManager();
		final int sz = alives.size();
		final float xchange = szm.cellPixelsWidth * deltax;
		final float ychange = szm.cellPixelsHeight * deltay;
		for (int i = 0; i < sz; i++) {
			final MessageActor actor = alives.get(i);
			actor.moveBy(xchange, ychange);
		}
	}

	@Override
	public boolean isActing() {
		return alives != null && !alives.isEmpty();
	}

	@Override
	public void write(Coord where, String text, IColor color) {
		write1(where, text, translate(game.getColorCenter(), color));
	}

	@Override
	public void write(IColoredString<IColor> text) {
		if (text == null)
			return;

		write0(text.present(), null);
		clearMessagesData();
	}

	@Override
	public void write(List<? extends IColoredString<IColor>> text) {
		if (text == null)
			return;

		final int bound = text.size();
		for (int i = 0; i < bound; i++) {
			final IColoredString<IColor> ics = text.get(i);
			write(ics);
		}
		clearMessagesData();
	}

	@Override
	public void write(String text) {
		if (text == null) return;
		write0(text, null);
		clearMessagesData();
	}

	@Override
	public void write(Coord coord, String text) {
		if (text == null) return;
		write1(coord, text, game.getColorCenter().getWhite());
	}

	public void write(String text, Color color) {
		if (text == null) return;
		write0(text, color);
		clearMessagesData();
	}

	@Override
	public void write(String text, IColor color) {
		if (text == null)
			return;

		final HColorCenter<Color> hcc = game.getColorCenter();
		write0(text, hcc == null ? null : hcc.get(color));
		clearMessagesData();
	}

	protected void clearMessagesData() {
		game.getMessages().clearData();
	}

	private BitmapFont getFont(boolean smallOrBig) {
		final SizeManager szm = game.getSizeManager();
		final int size = szm.cellPixelsWidth / (smallOrBig ? 4 : 1);
		return game.getPanelBuilder().getFontSafely(false, size);
	}

	private Pool<MessageActor> getPool(boolean smallOrBig) {
		if (smallOrBig) {
			if (smallMessageActorsPool == null)
				smallMessageActorsPool = new MessageActorsPool(smallOrBig);
		} else {
			if (largeMessageActorsPool == null)
				largeMessageActorsPool = new MessageActorsPool(smallOrBig);
		}
		return smallOrBig ? smallMessageActorsPool : largeMessageActorsPool;
	}

	private MessageActor obtainActor(boolean smallOrBig) {
		final Group mapGroup = game.getMapGroup();
		if (mapGroup == null)
			/* Cannot do */
			return null;
		final MessageActor actor = getPool(smallOrBig).obtain();
		mapGroup.addActor(actor);
		return actor;
	}

	/**
	 * @param string
	 * @param briefColor
	 *            The color specified by the caller, used if using briefs, and if
	 *            the messages' color is null (which means the color in
	 *            {@link BriefMessages} overrides the color specified by the
	 *            caller).
	 */
	private void write0(/* @Nullable */ String text, Color briefColor) {
		if (text == null)
			return;

		final IMessages msgs = game.getMessages();
		assert msgs.isBrief();

		Coord where = msgs.getWhere();
		final MessageStyle messageStyle = msgs.getMessageStyle();

		if (where == null) {
			switch (messageStyle) {
			case BRIEF:
				/* Can happen when this API is called directly (not via IMessages). It's OK,
				 * msgstyle has precedence over 'where' */
				break;
			case LONG:
				break;
			}
		} else {
			switch (messageStyle) {
			case BRIEF:
				break;
			case LONG:
				/* Can happen when this API is called directly (not via IMessages). It's OK,
				 * msgstyle has precedence over 'where' */
				where = null;
				break;
			}
		}

		final IColor callerColor = msgs.getColor();
		/* Caller color has priority over briefColor */
		write1(where, text, callerColor == null ? briefColor : translate(game.getColorCenter(), callerColor));
	}

	private void write1(Coord where, String text, Color color) {
		final Level<?, Color> level = game.getLevelService().getCurrentLevel();
		if (level == null && where != null)
			/* Cannot do */
			return;
		final boolean smallFont = where != null;
		final MessageActor actor = obtainActor(smallFont);
		if (actor == null)
			/* Cannot do */
			return;
		/* We don't use markup, it doesn't mix well with Actor coloring */
		actor.setText(text);
		if (where == null) {
			// Because game.getMapGroup doesn't have its size set
			final float width = game.getSize(UIElement.MAP, true);
			final float maxWidth = (width / 8) * 7;

			actor.setWrap(false);
			final float prefWidth = actor.getPrefWidth();
			if (maxWidth < prefWidth) {
				actor.setWrap(true);
				actor.setWidth(maxWidth);
			} else {
				actor.setWidth(actor.getPrefWidth());
			}

			final SizeManager szm = game.getSizeManager();
			final float xpos = szm.screenPixelsWidth / 2;
			final float ypos = szm.screenPixelsHeight / 2;
			actor.setPosition(xpos, ypos, Align.center);
		} else {
			final FullMapBackend<Color> backend = game.getMapBackend();
			final AbstractLayersDrawer<?> drawer = backend == null ? null : backend.getLayersDrawer();
			if (drawer == null) {
				/*
				 * Previously this assert wasn't in a bracket block and it seemed the else was
				 * never executed (on GWT). I suspect there's a bug when compiling assertions. (GWT-ASSERT-BUG)
				 */
				assert false;
			} else {
				final SizeManager szm = game.getSizeManager();
				final Coord gdx = drawer.absoluteToGdxViewPort(szm, where, false);
				if (gdx == null)
					/* Cannot do */
					return;
				actor.setX(gdx.x);
				actor.setY(gdx.y + (szm.cellPixelsHeight / 2));
			}
		}
		if (color != null) {
			actor.getColor().set(color);
		}
		if (alives == null)
			alives = Lists.<MessageActor>newArrayList();
		alives.add(actor);
		actor.addAction(Actions.sequence(Actions.fadeOut(3), new EndingAction(actor)));
	}

	static void runEndAction(BriefMessageService service, MessageActor actor) {
		service.getPool(actor.smallOrBig).free(actor);
		final Collection<MessageActor> alives = service.alives;
		if (alives != null)
			alives.remove(actor);
	}

	private static Color translate(/* @Nullable */ HColorCenter<Color> hcc, IColor color) {
		return (hcc == null || color == null) ? null : hcc.get(color);
	}

	/**
	 * @author smelC
	 */
	private class EndingAction extends RunnableAction {

		private final MessageActor messageActor;

		protected EndingAction(MessageActor actor) {
			this.messageActor = actor;
		}

		@Override
		public void run() {
			runEndAction(BriefMessageService.this, messageActor);
		}

	}

	/**
	 * @author smelC
	 */
	private static class MessageActor extends Label {

		protected final boolean smallOrBig;

		protected MessageActor(BitmapFont font, boolean smallOrBig) {
			super(null, new LabelStyle(font, null));
			this.smallOrBig = smallOrBig;
		}

		@Override
		public void draw(Batch batch, float parentAlpha) {
			super.draw(batch, parentAlpha);
		}
	}

	/**
	 * @author smelC
	 *
	 */
	private final class MessageActorsPool extends Pool<MessageActor> {

		protected final boolean smallOrBig;

		protected MessageActorsPool(boolean smallOrBig) {
			this.smallOrBig = smallOrBig;
		}

		@Override
		public void free(MessageActor actor) {
			final Group mapGroup = game.getMapGroup();
			if (mapGroup != null)
				mapGroup.removeActor(actor); // Match below
			actor.clear();
			actor.setColor(1, 1, 1, 1); // revert any changes
			super.free(actor);
		}

		@Override
		protected MessageActor newObject() {
			Global.infoLog(Tags.MEMORY, "Allocating an instance of " + MessageActor.class.getSimpleName());
			return new MessageActor(BriefMessageService.this.getFont(smallOrBig), smallOrBig);
		}
	}
}
