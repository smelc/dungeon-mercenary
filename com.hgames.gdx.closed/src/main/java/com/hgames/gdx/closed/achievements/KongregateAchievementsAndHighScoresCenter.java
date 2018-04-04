package com.hgames.gdx.closed.achievements;

import java.util.EnumSet;

import com.hgames.core.Future;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.achievements.AchievementsRecordingHandler;
import com.hgames.core.achievements.IKongregateAPI;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public class KongregateAchievementsAndHighScoresCenter implements AchievementsAndHighScoresCenter {

	private final EnumSet<Achievement> sent;
	private final IKongregateAPI kapi;
	private AchievementsRecordingHandler handler;

	public KongregateAchievementsAndHighScoresCenter(IKongregateAPI kapi) {
		this.kapi = kapi;
		this.sent = EnumSet.noneOf(Achievement.class);
		Global.infoLog(Tags.KONGREGATE, "Creating Kongregate Achievements and HighScores center");
	}

	@Override
	public boolean recordAchievement(Achievement a) {
		if (sent.contains(a))
			/* Sent already */
			return false;
		String stat = getStatName(a);
		final int val;
		if (stat == null) {
			final int depth = a.depth();
			if (depth < 0)
				return false;
			stat = "Deepest dungeon depth reached";
			val = depth;
		} else
			val = 1;
		assert stat != null;
		final boolean done = kapi.submitStat(stat, val);
		if (handler == null || !done)
			return false;

		Global.infoLog(Tags.KONGREGATE, "Submitting " + a);
		handler.recorded(a);
		sent.add(a);
		return true;
	}

	@Override
	public boolean supportsGetAchievedAchievements() {
		// Kongregate does it on its own
		return false;
	}

	@Override
	public Future<EnumSet<Achievement>> getAchievedAchievements() {
		return Future.of(null);
	}

	@Override
	public boolean supportGetsHighScores() {
		// Kongregate has its own high scores.
		return false;
	}

	@Override
	public Future<HighScores> getHighScores(String id) {
		return Future.of(null);
	}

	@Override
	public void recordHighScore(String id, HighScore hs) {
		final int score = hs.getLocalRank();
		if (score < 0)
			return;
		kapi.submitScore(score);
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		this.handler = handler;
	}

	private static /* @Nullable */ String getStatName(Achievement a) {
		// Must be consistent with
		// http://www.kongregate.com/games/hgames/dungeon-mercenary/
		switch (a) {
		case BARFLY:
			return "Barfly";
		case CHUCK_NORRIS:
			return "Chuck Norris";
		case DRAGON_SLAYER:
			return "Dragon Slayer";
		case DWARF_DOOR_KNOCK:
			return "Dwarf door knock";
		case FRODO:
			return "Frodo";
		case GIMLI:
			return "Gimli";
		case GKING_SLAYER:
			return "Goblin King Slayer";
		case GQUEEN_SLAYER:
			return "Goblin Queen Slayer";
		case ITS_A_TRAP:
			return "It's a trap";
		case PEASANT:
			return "Peasant";
		case PERMANENTLY_TELEPATHIC:
			return "Permanently telepathic";
		case PURIFIER:
			return "Purifier";
		case REACH_DEPTH_10:
		case REACH_DEPTH_11:
		case REACH_DEPTH_12:
		case REACH_DEPTH_13:
		case REACH_DEPTH_14:
		case REACH_DEPTH_2:
		case REACH_DEPTH_3:
		case REACH_DEPTH_4:
		case REACH_DEPTH_5:
		case REACH_DEPTH_6:
		case REACH_DEPTH_7:
		case REACH_DEPTH_8:
		case REACH_DEPTH_9:
			return null;
		case ROOKIE:
			return "Rookie";
		}
		throw Utils.newUnmatchedISE(a);
	}

}
