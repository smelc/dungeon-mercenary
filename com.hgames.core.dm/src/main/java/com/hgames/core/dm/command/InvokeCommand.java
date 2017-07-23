package com.hgames.core.dm.command;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.animations.ApparitionAnimation;
import com.hgames.core.dm.animations.IAnimation;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.monster.Monsters.MonstersFactory;
import com.hgames.core.dm.team.Team;
import com.hgames.lib.ByRef;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.grid.DoerInACircle;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class InvokeCommand extends AbstractCommand {

	/** The kind of monster to invoke */
	protected final MKind mkind;
	private final boolean ally;

	InvokeCommand(CommandKind kind, boolean ready, String text, MKind mkind, boolean ally) {
		super(kind, ready, text);
		this.mkind = mkind;
		this.ally = ally;
	}

	@Override
	protected void execute0(Game<?> game, IAnimate player) {
		if (mkind == MKind.PLAYER) {
			Global.errLog(Tags.GAME, "Cannot invoke a player");
			return;
		}
		final MonstersFactory mf = new MonstersFactory(game.getStableRNG());
		final IAnimate monster = mf.createMonster(mkind);
		final Level<?> level = player.getLevel();
		if (level == null)
			return;
		final ByRef<Coord> destRef = ByRef.make(null);
		final DoerInACircle destFinder = new DoerInACircle() {
			@Override
			protected boolean doOnACell(int x, int y) {
				final Coord c = Coord.get(x, y);
				final boolean placed = level.getAddService().addAnimateElementAt(false, monster, c, null,
						true);
				if (placed)
					destRef.set(c);
				return placed;
			}
		};
		destFinder.doInACircle(player.getX(), player.getY(), 3);
		final Coord dest = destRef.get();
		if (dest == null) {
			Global.infoLog(Tags.GAME, "Cannot find a destination for the invokation");
			return;
		}
		if (ally)
			monster.setTeam(Team.PLAYER_ALLIES);
		monster.setCoord(dest);
		final IAnimation apparition = ApparitionAnimation.create(game, level,
				Lists.newSingletonArrayList(monster), Colors.WHITE, Colors.WHITE);
		game.getAnimationsPerformer().enqueueAnimation(apparition);
	}

}
