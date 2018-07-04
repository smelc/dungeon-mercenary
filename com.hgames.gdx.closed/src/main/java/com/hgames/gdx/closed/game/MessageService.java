package com.hgames.gdx.closed.game;

import java.util.List;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.RunnableAction;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Pool;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.IMessages.MessageStyle;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.GDXGame.UIElement;
import com.hgames.gdx.closed.InfoPanel;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.messages.BriefMessages;
import com.hgames.lib.collection.set.Sets;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class MessageService implements IMessageService {

	protected Set<MessageActor> alives = null;
	protected final GDXGame<?> game;
	protected /* @Nullable */ Pool<MessageActor> largeMessageActorsPool;

	protected final IMarkup<Color> markup = new GDXMarkup();
	protected /* @Nullable */ Pool<MessageActor> smallMessageActorsPool;

	public MessageService(GDXGame<?> game) {
		this.game = game;
	}

	public boolean isActing() {
		return !alives.isEmpty();
	}

	@Override
	public void write(IColoredString<IColor> text) {
		if (text != null) {
			if (useBriefs())
				write0(null, text.present(), null);
			else {
				final HColorCenter<Color> hcc = game.getColorCenter();
				if (hcc == null)
					write(text.present());
				else
					write0(hcc.translate(text), null, null);
			}
		}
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
		if (useBriefs())
			write0(null, text, null);
		else
			write0(IColoredString.Impl.<Color>create(text), null, null);
		clearMessagesData();
	}

	public void write(String text, Color color) {
		if (useBriefs())
			write0(null, text, null);
		else
			write0(IColoredString.Impl.create(text, color), null, null);
		clearMessagesData();
	}

	@Override
	public void write(String text, IColor color) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		if (useBriefs()) {
			write0(null, text, hcc == null ? null : hcc.get(color));
		} else {
			if (hcc == null || color == null)
				write(text);
			else {
				write0(IColoredString.Impl.create(text, hcc.get(color)), null, null);
				clearMessagesData();
			}
		}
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

	private boolean useBriefs() {
		return game.getTitle().useBriefMessages();
	}

	/**
	 * This method has this weird prototype, to save allocations.
	 * 
	 * @param ics
	 * @param string
	 * @param briefColor
	 *            The color specified by the caller, used if using briefs, and if
	 *            the messages' color is null (which means the color in
	 *            {@link BriefMessages} overrides the color specified by the
	 *            caller).
	 */
	private void write0(/* @Nullable */ IColoredString<Color> ics, /* @Nullable */ String string, Color briefColor) {
		assert !(ics != null && string != null);
		if (ics == null && string == null)
			return;

		final InfoPanel<Color> infoPanel = game.getInfoPanel();
		if (infoPanel == null) {
			if (!useBriefs()) {
				Global.infoLog(Tags.GAME, "Cannot write message: '" + (ics == null ? string : ics.present())
						+ "', because I'm initializing. This is not a bug.");
				return;
			}
		}

		if (infoPanel != null) {
			infoPanel.addFirst(ics == null ? IColoredString.Impl.<Color>create(string) : ics);
			return;
		}

		/* using brief messages */

		final IMessages msgs = game.getMessages();
		assert msgs.isBrief();

		Coord where = msgs.getWhere();
		final MessageStyle messageStyle = msgs.getMessageStyle();

		if (where == null) {
			switch (messageStyle) {
			case BRIEF:
				assert false;
				break;
			case LONG:
				break;
			}
		} else {
			switch (messageStyle) {
			case BRIEF:
				break;
			case LONG:
				assert false;
				where = null;
				break;
			}
		}

		final IColor color = msgs.getColor();
		System.out.println("Message color: " + (color == null ? "null" : color.toString()));

		final Level<?, Color> level = game.getLevelService().getCurrentLevel();
		if (level == null && where != null)
			/* Cannot do */
			return;
		final boolean smallFont = where != null;
		final MessageActor actor = obtainActor(smallFont);
		if (actor == null)
			/* Cannot do */
			return;
		System.out.println("Using actor: " + actor.hashCode());
		System.out.println("Actor color: " + actor.getColor());
		/* We don't use markup, it doesn't mix well with Actor coloring */
		final String text = ics == null ? string : ics.present();
		actor.setText(text);
		if (where == null) {
			// Because game.getMapGroup doesn't have its size set
			final float width = game.getSize(UIElement.MAP, true);
			final float height = game.getSize(UIElement.MAP, false);
			// I though that Align.center would avoid the - below, but it doesn't here
			final float xpos = (width / 2) - (actor.getPrefWidth() / 2);
			final float ypos = (height / 2) - (actor.getPrefHeight() / 2);
			actor.setPosition(xpos, ypos);
		} else {
			final FullMapBackend<Color> backend = game.getMapBackend();
			final AbstractLayersDrawer<?> drawer = backend == null ? null : backend.getLayersDrawer();
			if (drawer == null)
				assert false;
			else {
				final SizeManager szm = game.getSizeManager();
				final Coord gdx = drawer.absoluteToGdxViewPort(szm, where, false);
				if (gdx == null)
					/* Cannot do */
					return;
				actor.setX(gdx.x);
				actor.setY(gdx.y + (szm.cellPixelsHeight / 2));
			}
		}
		if (color != null || briefColor != null) {
			if (color != null) {
				System.out.println("Using caller color: " + color);
				final HColorCenter<Color> hcc = game.getColorCenter();
				if (hcc != null)
					hcc.pourInto(color, actor.getColor());
			} else {
				System.out.println("Using brief color: " + briefColor);
				assert briefColor != null;
				actor.getColor().set(briefColor);
			}
		}
		if (alives == null)
			alives = Sets.newHashSet();
		alives.add(actor);
		actor.addAction(Actions.sequence(Actions.fadeOut(3), new EndingAction(actor)));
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
			MessageService.this.getPool(messageActor.smallOrBig).free(messageActor);
			alives.remove(messageActor);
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
			return new MessageActor(MessageService.this.getFont(smallOrBig), smallOrBig);
		}
	}
}
