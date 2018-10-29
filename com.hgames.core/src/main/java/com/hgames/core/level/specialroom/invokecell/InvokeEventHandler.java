package com.hgames.core.level.specialroom.invokecell;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.animations.ApparitionAnimation;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.IEventHandler.NopEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
final class InvokeEventHandler<I extends ILevelIdentifier, T> extends NopEventHandler<I, T> {

	/** The cell triggering invokation */
	private final Coord trigger;

	private int nbInvokations = 0;

	private static final long serialVersionUID = -6407397690214314540L;

	InvokeEventHandler(Coord trigger) {
		this.trigger = trigger;
	}

	@Override
	public void preMove(Game<I, T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		if (!ae.isPlayer() || placementOrMove)
			return;
		final Coord coord = ae.toCoord();
		if (coord == null || !coord.equals(trigger))
			return;
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) ae.getLevel();
		if (level == null)
			/* Cannot do */
			return;
		/* We should not to check if 'coord' is busy, it'll be freeed after the move */
		/* Nothing should stop us now */
		final HMonstersFactory hatchery = game.getTitle().getHatchery();
		final IAnimate monster;
		final List<IAnimate> apparitions = new ArrayList<IAnimate>(1);
		{
			monster = hatchery.create(Team.MONSTERS, getApparitionKind(level.getIdentifier(), game.getStableRNG()), AIState.WANDERING);
			intercept(game, level, monster);
			apparitions.add(monster);
			monster.setCoord(coord);
		}
		final HColorCenter<T> hcc = game.getColorCenter();
		final IColor end = hcc == null ? Colors.WHITE : com.hgames.core.Colors.MESSAGES_REDISH;
		final IAnimation apparition = ApparitionAnimation.createNineCircle(game, level, apparitions, Colors.WHITE, end,
				null);
		final IMessages msgs = game.getMessages();
		game.getMessageService().write(msgs.aFooAppears(monster));
		game.getAnimationsPerformer().enqueueAnimation(apparition);
		nbInvokations++;
	}

	@Override
	public boolean shouldBeRemoved() {
		return false;
	}

	private MKind getApparitionKind(I levelID, IRNG stable) {
		if (levelID instanceof RVELevelIdentifier) {
			final RVELevelIdentifier rveID = (RVELevelIdentifier) levelID;
			switch (rveID.toDungeonKind()) {
			case EVIL:
			case GOBLINS:
			case KOBOLDS:
			case OGRES_N_TROLLS:
			case ORCS:
				assert false;
				return MKind.SKELETON;
			case RATS:
				return MKind.SKELETON;
			case UNDEAD_EASY:
				switch (stable.nextInt(3)) {
				case 0:
				case 1:
					return MKind.SKELETON;
				case 2:
					return MKind.GHOUL;
				default:
					assert false;
					return MKind.SKELETON;
				}
			case UNDEAD_HARD:
				return stable.nextBoolean() ? MKind.LICH : MKind.YOUNG_VAMPIRE;
			}
			throw Utils.newUnmatchedISE(rveID.toDungeonKind());
		} else {
			assert false;
			return MKind.SKELETON;
		}
	}

	private void intercept(Game<I, T> game, Level<I, T> level, IAnimate monster) {
		switch (game.getTitle().getKind()) {
		case DM: return;
		case RVE:
			final RVELevelIdentifier rveID = (RVELevelIdentifier) level.getIdentifier();
			if (rveID == RVELevelIdentifier.RATS1 && nbInvokations == 0)
				monster.setDrop(Potion.HEALTH);
			return;
		}
	}

}
