package com.hgames.core.command;

import com.hgames.core.Global;
import com.hgames.core.animations.ApparitionAnimation;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;
import com.hgames.lib.ByRef;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.grid.DoerInACircle;
import com.hgames.rhogue.level.ILevelIdentifier;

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
	protected <I extends ILevelIdentifier, T> void execute0(final Game<I, T> game, IAnimate player) {
		if (mkind == MKind.PLAYER) {
			Global.errLog(Tags.GAME, "Cannot invoke a player");
			return;
		}
		final HMonstersFactory hatchery = game.getTitle().getHatchery();
		final IAnimate monster = hatchery.create(ally ? Team.PLAYER_ALLIES : Team.MONSTERS, mkind, AIState.WANDERING);
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) player.getLevel();
		if (level == null)
			return;
		final ByRef<Coord> destRef = ByRef.make(null);
		final DoerInACircle destFinder = new DoerInACircle() {
			@Override
			protected boolean doOnACell(int x, int y) {
				final Coord c = Coord.get(x, y);
				final boolean placed = level.getAddService().addAnimateElementAt(game, false, monster, c, null,
						true) != null;
				if (placed)
					destRef.set(c);
				return placed;
			}
		};
		destFinder.init(player.getX(), player.getY(), 3);
		destFinder.doOnCells();
		final Coord dest = destRef.get();
		if (dest == null) {
			Global.infoLog(Tags.GAME, "Cannot find a destination for the invokation");
			return;
		}
		monster.setCoord(dest);
		final IAnimation apparition = ApparitionAnimation.createNineCircle(game, level,
				Lists.newSingletonArrayList(monster), Colors.WHITE, Colors.WHITE, null);
		game.getAnimationsPerformer().enqueueAnimation(apparition);
	}

}
