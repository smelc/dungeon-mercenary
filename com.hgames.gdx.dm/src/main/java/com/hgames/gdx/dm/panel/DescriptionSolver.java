package com.hgames.gdx.dm.panel;

import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.PathChoosingSolver;
import com.hgames.core.dm.Tags;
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

	@Override
	public void doThrow(Coord[] beam, Coord where) {
		final Level<?> level = doer.getLevel();
		if (level == null)
			return;
		final IMapCell mc = level.getMapCellAt(where.x, where.y);
		if (mc == null)
			return;
		final Object affected = LevelUtils.getToDescribe(mc);
		if (affected == null)
			return;
		if (affected instanceof Item) {
			final IMessages msgs = game.getMessages();
			final IDescriptions descs = msgs.getDescriptions();
			final Item item = (Item) affected;
			final List<IColoredString<IColor>> text = descs.describe(doer, item);
			final DescriptionPanel panel = new DescriptionPanel.CloseAllMenusAtDisposalDescriptionPanel(text,
					game);
			DescriptionPanel.open(game, panel);
		} else {
			Global.infoLog(Tags.GAME, "Unhandled type in " + getClass().getSimpleName() + ": "
					+ affected.getClass().getSimpleName());
		}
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

}
