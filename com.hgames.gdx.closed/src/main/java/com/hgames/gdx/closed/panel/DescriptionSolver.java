package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelUtils;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IPlayerService;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class DescriptionSolver implements PathChoosingSolver {

	protected final GDXGame<?> game;
	protected final IAnimate doer;

	public DescriptionSolver(GDXGame<?> game, IAnimate doer) {
		this.game = game;
		this.doer = doer;
	}

	public static ExplorePanel createExplorePanel(GDXGame<?> game, IAnimate doer, IMapCell mc, Coord where,
			boolean turnThrowModeOffAtClosing) {
		final Object affected = LevelUtils.getToDescribe(mc);
		if (affected == null)
			return null;
		final IMessages msgs = game.getMessages();
		final IDescriptions descs = msgs.getDescriptions();
		if (descs == null) {
			Global.infoLog(Tags.DESCS, "Descriptions unavailable");
			return null;
		}
		final List<IColoredString<Color>> text;
		final HColorCenter<Color> hcc = game.getColorCenter();
		if (affected instanceof Item) {
			final Item item = (Item) affected;
			text = hcc.translate(descs.describe(doer, item));
		} else if (affected instanceof Forge) {
			final Forge forge = (Forge) affected;
			text = descs.describe(game.getColorCenter(), forge);
		} else if (affected instanceof Altar) {
			final Altar altar = (Altar) affected;
			text = hcc.translate(descs.describe(altar.ak));
		} else if (affected instanceof IAnimate && !((IAnimate) affected).isPlayer()) {
			final IAnimate animate = (IAnimate) affected;
			final IPlayerService<IAnimate> ps = game.getPlayerService();
			text = hcc.translate(descs.describe(animate, ps.isPlayerTurn() ? ps.getPlayerWhoseTurnItIs()
					: game.getPlayerService().getPlayers(true).get(0)));
		} else if (affected instanceof Statue) {
			final Statue statue = (Statue) affected;
			text = hcc.translate(descs.describe(statue));
		} else {
			Global.infoLog(Tags.GAME, "Unhandled stuff in " + DescriptionSolver.class.getSimpleName()
					+ "::createExplorePanel:" + affected.getClass().getSimpleName());
			text = null;
		}
		return text == null ? null : new ExplorePanel(game, text, where, turnThrowModeOffAtClosing);
	}

	@Override
	public void doThrow(Coord[] beam, Coord where) {
		final Level<?, ?> level = doer.getLevel();
		if (level == null)
			return;
		final IMapCell mc = level.getMapCellAt(where.x, where.y);
		if (mc == null)
			return;
		final ExplorePanel xpanel = createExplorePanel(game, doer, mc, where, true);
		if (xpanel != null)
			DescriptionPanel.open(game, xpanel);
	}

	@Override
	public boolean mayAffect(IMapCell mc, Coord c) {
		return LevelUtils.getToDescribe(mc) != null;
	}

	@Override
	public final IAnimate getDoer() {
		return doer;
	}

	@Override
	public final boolean showPath() {
		return true;
	}

	@Override
	public int getMaxDistance() {
		return Integer.MAX_VALUE;
	}

	@Override
	public boolean rayIsOnlyStoppedByWalls() {
		return true;
	}

	@Override
	public final boolean requiresConfirmationWhenAppliedAt(IAnimate animate) {
		return false;
	}

	@Override
	public Object getSource() {
		return null;
	}

	@Override
	public ThrowableOrSpellTarget getTargetKind() {
		return ThrowableOrSpellTarget.DESCRIPTIBLE;
	}

	@Override
	public PathChoosingSolverKind getPathChoosingSolverKind() {
		return PathChoosingSolverKind.DESCRIPTION;
	}

	@Override
	public String getCancelMessage(IMessages msgs) {
		return msgs.cancelExploreMode();
	}

	@Override
	public final boolean isTurnConsumed() {
		return false;
	}

	/**
	 * @author smelC
	 */
	public static class ExplorePanel extends DescriptionPanel {

		protected final GDXGame<?> game;
		protected final Coord where;
		private final boolean turnThrowModeOffAtClosing;

		/**
		 * @param desc
		 * @param game
		 * @param where
		 *            What the description describes.
		 */
		public ExplorePanel(List<? extends IColoredString<? extends IColor>> desc, GDXGame<?> game, Coord where,
				boolean turnThrowModeOffAtClosing) {
			super(desc, game);
			this.game = game;
			this.where = where;
			this.turnThrowModeOffAtClosing = turnThrowModeOffAtClosing;
		}

		public ExplorePanel(GDXGame<?> game, List<IColoredString<Color>> desc, Coord where,
				boolean turnThrowModeOffAtClosing) {
			super(game, desc);
			this.game = game;
			this.where = where;
			this.turnThrowModeOffAtClosing = turnThrowModeOffAtClosing;
		}

		public Coord getWhere() {
			return where;
		}

		@Override
		protected void atClosing() {
			if (turnThrowModeOffAtClosing)
				game.getExtras().turnPathChoosingModeOFF();
		}

	}
}
