package com.hgames.gdx.dm.panel;

import java.util.List;

import com.hgames.core.dm.PathChoosingSolver;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LevelUtils;
import com.hgames.core.dm.messages.IDescriptions;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class DescriptionSolver implements PathChoosingSolver {

	protected final GDXGame game;
	protected final IAnimate doer;

	public DescriptionSolver(GDXGame game, IAnimate doer) {
		this.game = game;
		this.doer = doer;
	}

	public static ExplorePanel createExplorePanel(GDXGame game, IAnimate doer, IMapCell mc, Coord where) {
		final Object affected = LevelUtils.getToDescribe(mc);
		if (affected == null)
			return null;
		if (affected instanceof Item) {
			final IMessages msgs = game.getMessages();
			final IDescriptions descs = msgs.getDescriptions();
			final Item item = (Item) affected;
			final List<IColoredString<IColor>> text = descs.describe(doer, item);
			return new ExplorePanel(text, game, where);
		} else {
			return null;
		}
	}

	@Override
	public void doThrow(Coord[] beam, Coord where) {
		final Level<?> level = doer.getLevel();
		if (level == null)
			return;
		final IMapCell mc = level.getMapCellAt(where.x, where.y);
		if (mc == null)
			return;
		final ExplorePanel xpanel = createExplorePanel(game, doer, mc, where);
		if (xpanel != null)
			DescriptionPanel.open(game, xpanel);
	}

	@Override
	public boolean mayAffect(IMapCell mc) {
		return LevelUtils.getToDescribe(mc) != null;
	}

	@Override
	public IAnimate getThrower() {
		return doer;
	}

	@Override
	public int getThrowDistance() {
		return Integer.MAX_VALUE;
	}

	@Override
	public boolean throwOrBeamIsOnlyStoppedByWalls() {
		return true;
	}

	@Override
	public final boolean requiresConfirmationWhenCastOrThrownAtItself() {
		return mayRequireConfirmation();
	}

	@Override
	public boolean mayRequireConfirmation() {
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
	public String getCancelMessage(IMessages msgs) {
		return msgs.cancelDescriptionMode();
	}

	/**
	 * @author smelC
	 */
	public static class ExplorePanel extends DescriptionPanel.CloseAllMenusAtDisposalDescriptionPanel {

		protected final Coord where;

		/**
		 * @param desc
		 * @param game
		 * @param where
		 *            What the description describes.
		 */
		public ExplorePanel(List<? extends IColoredString<? extends IColor>> desc, GDXGame game,
				Coord where) {
			super(desc, game);
			this.where = where;
		}

		public Coord getWhere() {
			return where;
		}

	}
}
