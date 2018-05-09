package com.hgames.core.command;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.team.Team;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public class KillAllCommand extends AbstractCommand {

	public KillAllCommand(String text) {
		super(CommandKind.KILLALL, true, text);
	}

	@Override
	protected <I extends ILevelIdentifier, T> void execute0(Game<I, T> game, IAnimate player) {
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) player.getLevel();
		int kill = 0;
		if (level != null) {
			final Team pteam = player.getTeam();
			for (IAnimate monster : Lists.newArrayList(level.getMonsters())) {
				if (monster == null) {
					assert false;
					continue;
				}
				if (monster.getTeam().adversaries(pteam)) {
					monster.kill();
					level.remove(game, monster, true, null, false);
					kill++;
				}
			}
		}
		game.getMessageService().write("kill X" + String.valueOf(kill));
	}

}
