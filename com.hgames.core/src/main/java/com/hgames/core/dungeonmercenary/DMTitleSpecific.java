package com.hgames.core.dungeonmercenary;

import java.util.List;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.MKind;
import com.hgames.core.player.PlayerState;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.DMTitle.Tier;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.SkeletalTitleSpecific;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 *
 * @param <T>
 *            The type of colors
 */
public class DMTitleSpecific<T> extends SkeletalTitleSpecific<IntegerLevelIdentifier, T> {

	public DMTitleSpecific(Game<IntegerLevelIdentifier, T> game) {
		super(game);
	}

	@Override
	public void contributeKillList(int score, List<IColoredString<T>> text, Level<IntegerLevelIdentifier, ?> current,
			IAnimate player, boolean lossOrWin) {
		final IMessages messages = game.getMessages();
		final PlayerState pstate = game.getPlayerService().getPlayerState(player);
		assert pstate != null;
		final /* @Nullable */ EnumMultiset<MKind> killList = pstate == null ? null : pstate.getKillList();

		{
			final IColoredString<IColor> start;
			if (lossOrWin) {
				int level = -1;
				if (current == null)
					assert false;
				else {
					final HTitle<IntegerLevelIdentifier> title = game.getTitle();
					final Tier tier = ((DMTitle) title).getTier(current.getIdentifier());
					switch (tier) {
					case FIRST:
						level = -1;
						break;
					case SECOND:
						level = 0;
						break;
					case THIRD:
						/* Baby you got it going on */
						level = 1;
						break;
					}
				}
				start = messages.getLooseText(level, score);
			} else
				start = messages.getWinText(score);

			if (killList != null && !killList.isEmpty()) {
				start.append(" " + messages.heresYourKillList(1 < killList.size()) + ":", null);
			}

			text.add(game.getColorCenter().translate(start));
			/* Align left */
		}

		final T numberColor = game.getColorCenter().getMostItemColor();
		if (killList != null && !killList.isEmpty()) {
			/* Empty line between header and kill list */
			text.add(IColoredString.Impl.<T>create());

			for (MKind mk : MKind.values()) {
				final int value = killList == null ? 0 : killList.count(mk);
				if (value <= 0)
					continue;
				final IColoredString<T> buf = IColoredString.Impl.create();
				/* Cannot indent, as IColoredString's wrapping eats spaces */
				final String number = String.valueOf(value);
				buf.append(number, numberColor);
				final int len = number.length();
				if (len < 3) {
					for (int i = len; i <= 3; i++)
						/*
						 * Cheap way to align the names of monsters. It'll look bad for > 999 kills.
						 */
						buf.append(' ', null);
				}
				/* Space between number and monster kind */
				buf.append(' ', null);
				buf.append(1 == value ? messages.presentMonsterKind(mk) : messages.plural(mk), null);
				text.add(buf);
			}
		}
	}

}
