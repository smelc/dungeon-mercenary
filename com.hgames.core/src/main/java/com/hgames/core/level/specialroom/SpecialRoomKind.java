package com.hgames.core.level.specialroom;

import com.hgames.core.Utils;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.assassincorridor.AssassinCorridorCreator;
import com.hgames.core.level.specialroom.closingroomtrap.ClosingRoomTrapCreator;
import com.hgames.core.level.specialroom.defendedreward.DefendedRewardCreator;
import com.hgames.core.level.specialroom.defendedreward.DefendedRewardCreator.RewardDefenderKind;
import com.hgames.core.level.specialroom.invokecell.InvokeCellRoomCreator;
import com.hgames.core.level.specialroom.packedmonsters.PackedMonstersRoomCreator;
import com.hgames.core.level.specialroom.priestsinvoking.PriestsInvokingRoomCreator;
import com.hgames.core.level.specialroom.prisoner.PrisonerRoomCreator;
import com.hgames.core.level.specialroom.statues.CrackingStatueRoomCreator;
import com.hgames.core.level.specialroom.statuesguardeditem.StatuesGuardedItemCreator;
import com.hgames.core.level.specialroom.treasurechoiceroom.TreasureChoiceRoomCreator;
import com.hgames.core.level.specialroom.vampirecross.VampireCrossRoomCreator;
import com.hgames.core.level.specialroom.wizardlibrary.WizardLibraryRoomCreator;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

/**
 * The kind of special areas that can be generated.
 * 
 * @author smelC
 */
public enum SpecialRoomKind {
	/*
	 * If you add a kind corresponding to a quest, update
	 * QuestKind.toSpecialRoomKind
	 */
	ASSASSIN_CORRIDOR, CRACKING_STATUE, CLOSING_ROOM_TRAP,
	/** Reward defended by something */
	DEFENDED_REWARD,
	/** Dogs in a locked room */
	PACKED_MONSTERS_ROOM,
	/** Cell that invokes a monster when stepped upon */
	INVOKE_EVIL_CELL,
	PRIESTS_INVOKING,
	/** Room decorated like a library and a kobold wizard shows up after entering it */
	WIZARD_LIBRARY,
	TREASURE_CHOICE_ROOM, PRISONER_ROOM,
	/** Room where 4 statues are around a special weapon */
	STATUES_GUARDED_WEAPON, VAMPIRE_CROSS;

	public <I extends ILevelIdentifier, T> /* @Nullable */ SpecialRoomCreator<I, T> questToSpecialRoomCreator(HTitle<I> title,
			QuestKind quest, I depth) {
		switch (this) {
		case ASSASSIN_CORRIDOR: return new AssassinCorridorCreator<I, T>();
		case CRACKING_STATUE: return CrackingStatueRoomCreator.<I, T>create(quest);
		case CLOSING_ROOM_TRAP: return new ClosingRoomTrapCreator<I, T>();
		case DEFENDED_REWARD:
			switch (title.getKind()) {
			case DM:
				return new DefendedRewardCreator<I, T>(((IntegerLevelIdentifier) depth).getDepth().intValue());
			case RVE:
				final RVELevelIdentifier rveID = (RVELevelIdentifier) depth;
				assert rveID.toDungeonKind() == RVEDungeonKind.KOBOLDS;
				return new DefendedRewardCreator<I, T>(RewardDefenderKind.KOBOLD_SPEARMEN);
			}
			throw Utils.newUnmatchedTitle(title);
		case PACKED_MONSTERS_ROOM: return new PackedMonstersRoomCreator<I, T>(quest);
		case INVOKE_EVIL_CELL: return new InvokeCellRoomCreator<I, T>();
		case PRIESTS_INVOKING: return new PriestsInvokingRoomCreator<I, T>();
		case PRISONER_ROOM: return new PrisonerRoomCreator<I, T>();
		case STATUES_GUARDED_WEAPON: return StatuesGuardedItemCreator.<I, T>create(quest);
		case TREASURE_CHOICE_ROOM: return new TreasureChoiceRoomCreator<I, T>();
		case VAMPIRE_CROSS: return new VampireCrossRoomCreator<I, T>();
		case WIZARD_LIBRARY: return new WizardLibraryRoomCreator<I, T>();
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	/**
	 * @return Whether the corresponding implementation of
	 *         {@link SpecialRoomCreator} wanna receives rooms already created by
	 *         previous creators of the same kind. Useful for quests that can spawn
	 *         multiple rooms and wanna do something with the previous rooms
	 *         (chained rooms).
	 */
	public boolean trackGeneratedRooms() {
		switch (this) {
		case PRISONER_ROOM:
			return true;
		case ASSASSIN_CORRIDOR: case CLOSING_ROOM_TRAP: case CRACKING_STATUE:
		case DEFENDED_REWARD: case PACKED_MONSTERS_ROOM: case INVOKE_EVIL_CELL:
		case PRIESTS_INVOKING: case STATUES_GUARDED_WEAPON: case TREASURE_CHOICE_ROOM:
		case VAMPIRE_CROSS: case WIZARD_LIBRARY:
			return false;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}