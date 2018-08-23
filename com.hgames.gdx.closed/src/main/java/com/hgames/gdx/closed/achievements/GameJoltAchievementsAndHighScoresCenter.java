package com.hgames.gdx.closed.achievements;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Future;
import com.hgames.core.Global;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.achievements.AchievementsRecordingHandler;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.gamejolt.GdxGameJolt;
import com.hgames.gdx.gamejolt.IGdxGameJoltResponseListener;
import com.hgames.gdx.gamejolt.answers.FetchScoresAnswer;
import com.hgames.gdx.gamejolt.answers.FetchScoresAnswer.FetchedScore;
import com.hgames.gdx.gamejolt.answers.FetchTrophiesAnswer;
import com.hgames.gdx.gamejolt.answers.FetchTrophiesAnswer.FetchedTrophy;
import com.hgames.gdx.gamejolt.requests.AbstractRequest;
import com.hgames.gdx.gamejolt.requests.AddScoreRequest;
import com.hgames.gdx.gamejolt.requests.AddTrophyRequest;
import com.hgames.gdx.gamejolt.requests.AuthRequest;
import com.hgames.gdx.gamejolt.requests.CloseSessionRequest;
import com.hgames.gdx.gamejolt.requests.FetchScoresRequest;
import com.hgames.gdx.gamejolt.requests.FetchTrophyRequest;
import com.hgames.gdx.gamejolt.requests.OpenSessionRequest;
import com.hgames.gdx.gamejolt.requests.PingSessionRequest;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public final class GameJoltAchievementsAndHighScoresCenter implements AchievementsAndHighScoresCenter {

	protected final HTitle<?> title;
	protected final GdxGameJolt gamejoltAPI;
	protected AchievementsRecordingHandler handler;

	protected final GameJoltForwarder forwarder;

	/**
	 * Achievements that are known to be achieved already. Progressively filled
	 * during the game, to avoid sending uselses requests.
	 */
	private final EnumSet<Achievement> achieveds = EnumSet.noneOf(Achievement.class);

	public GameJoltAchievementsAndHighScoresCenter(HTitle<?> title, GdxGameJolt gamejoltAPI) {
		this.title = title;
		this.gamejoltAPI = gamejoltAPI;
		this.forwarder = new GameJoltForwarder();

		gamejoltAPI.setListener(forwarder);
	}

	@Override
	public boolean recordAchievement(Achievement a) {
		if (a == null) {
			Global.errLog(Tags.ACHIEVEMENTS, "Invalid null achievement");
			return false;
		}

		if (!title.supportsAchievement(a))
			return false;

		if (achieveds.contains(a)) {
			Global.infoLog(Tags.ACHIEVEMENTS, "Not sending an achievement already known to be achieved: " + a);
			return false;
		}

		final String id = title.achievementToGameJoltTrophyID(a);
		if (id == null)
			return false;

		final AddTrophyRequest request = new AddTrophyRequest(id);
		forwarder.toForwardAsRecorded.add(request);

		gamejoltAPI.addTrophy(request);
		logSending(request);
		return true;
	}

	@Override
	public boolean supportsGetAchievedAchievements() {
		return true;
	}

	@Override
	public Future<EnumSet<Achievement>> getAchievedAchievements() {
		final Achievement[] achievements = Achievement.values();
		int nbCorrect = 0;
		for (Achievement a : achievements) {
			final String trophyID = title.achievementToGameJoltTrophyID(a);
			if (trophyID != null && title.supportsAchievement(a))
				nbCorrect++;
		}
		if (nbCorrect == 0)
			return Future.of(EnumSet.noneOf(Achievement.class));
		final String[] trophyIDs = new String[nbCorrect];
		{
			int i = 0;
			for (Achievement a : achievements) {
				final String trophyID = title.achievementToGameJoltTrophyID(a);
				if (trophyID != null) {
					trophyIDs[i] = trophyID;
					i++;
				}
			}
		}

		final FetchTrophyRequest ftr = new FetchTrophyRequest(Boolean.TRUE, trophyIDs);
		final Future<EnumSet<Achievement>> result = Future.unitialized();

		forwarder.futureForFetchedTrophies = result;

		gamejoltAPI.fetchTrophies(ftr);
		logSending(ftr);

		return result;
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		this.handler = handler;
	}

	@Override
	public boolean supportGetsHighScores() {
		return true;
	}

	@Override
	public Future<HighScores> getHighScores(/* @Nullable */ String id) {
		/* Reset previous state, if any */
		forwarder.fss = null;

		final Future<HighScores> result = Future.unitialized();

		final FetchScoresState fss = new FetchScoresState(result);
		forwarder.fss = fss;

		/* This request serves to fill 'fss.local' */
		final FetchScoresRequest reqLocal = new FetchScoresRequest(gamejoltAPI.username,
				gamejoltAPI.userToken, Integer.valueOf(100), id);
		gamejoltAPI.fetchScores(reqLocal);
		logSending(reqLocal);

		/* This request serves to fill 'fss.global' */
		final FetchScoresRequest reqGlobal = new FetchScoresRequest(null, null, Integer.valueOf(100), id);
		gamejoltAPI.fetchScores(reqGlobal);
		logSending(reqGlobal);

		return result;
	}

	@Override
	public void recordHighScore(String id, HighScore hs) {
		final int score = hs.getScore();
		if (score == 0)
			return;
		if (score < 0) {
			Global.log(Tags.HIGHSCORES, "Not submitting an invalid highscore: " + score, true);
			return;
		}

		/* Not forwarding 'hs.getDescription()' because it can contain spaces */
		final AddScoreRequest asr = new AddScoreRequest(String.valueOf(score), score, null,
				hs.toGameJoltDescription(), id);
		gamejoltAPI.addScore(asr);
		logSending(asr);
	}

	private void logSending(AbstractRequest r) {
		Global.log(Tags.NET, "Send a request to GameJolt: " + r, false);
	}

	/**
	 * @author smelC
	 */
	private class GameJoltForwarder implements IGdxGameJoltResponseListener {

		protected final Set<AddTrophyRequest> toForwardAsRecorded = new HashSet<>();

		protected /* @Nullable */ Future<EnumSet<Achievement>> futureForFetchedTrophies;

		protected FetchScoresState fss;

		@Override
		public void addScore(AddScoreRequest request, boolean added) {
			/* Nothing done for now */
		}

		@Override
		public void addTrophies(AddTrophyRequest request, boolean added) {
			if (!handlerAvailable(request))
				return;

			final Achievement a = title.trophyIDToGameJoltAchievement(request.trophyID);

			if (a != null)
				/* Fill cache */
				achieveds.add(a);

			if (toForwardAsRecorded.contains(request)) {
				if (a != null)
					handler.recorded(a);
				toForwardAsRecorded.remove(request);
			} else {
				Global.log(Tags.NET, "I don't know what to do with the answer to this request: " + request,
						true);
			}
		}

		@Override
		public void auth(AuthRequest request, boolean answer) {
			/* Nothing to do */
		}

		@Override
		public void closedSession(CloseSessionRequest csr, Boolean answer) {
			/* Nothing to do */
		}

		@Override
		public void fetchedScores(FetchScoresRequest request, FetchScoresAnswer scores) {
			if (fss == null) {
				Global.log(Tags.HIGHSCORES, "Receiving " + scores + ", but state to handle it is missing",
						true);
				return;
			}

			if (request.username == null) {
				/* The global data */
				if (fss.global != null) {
					Global.log(Tags.HIGHSCORES,
							"Receiving " + scores + ", but global scores have been received already", true);
					return;
				}
				fss.set(request, false, scores);
				Global.log(Tags.GAMEJOLT, "Received global highscores for table " + request.tableID, false);
			} else {
				/* The local data */
				if (fss.local != null) {
					Global.log(Tags.HIGHSCORES,
							"Receiving " + scores + ", but local scores have been received already", true);
					return;
				}
				fss.set(request, true, scores);
				Global.log(Tags.GAMEJOLT, "Received local highscores for table " + request.tableID, false);
			}

			if (fss.local != null && fss.global != null) {
				/* Ready */
				fss.combine();
				Global.log(Tags.HIGHSCORES,
						"Combined local and global highscores for table " + request.tableID, false);
			}
		}

		@Override
		public void fetchedTrophies(FetchTrophyRequest request, FetchTrophiesAnswer answer) {
			final EnumSet<Achievement> toFill = futureForFetchedTrophies == null ? null
					: EnumSet.noneOf(Achievement.class);

			/* Fill cache */
			for (FetchedTrophy trophy : answer.trophies) {
				if (trophy.achieved) {
					final Achievement a = title.trophyIDToGameJoltAchievement(trophy.trophyID);
					if (a != null) {
						achieveds.add(a);
						if (toFill != null)
							toFill.add(a);
					}
				}
			}

			if (futureForFetchedTrophies != null) {
				futureForFetchedTrophies.set(toFill);
				futureForFetchedTrophies = null;
			}
		}

		@Override
		public void openedSession(OpenSessionRequest request, boolean answer) {
			/* Nothing done */
		}

		@Override
		public void pingedSession(PingSessionRequest request, boolean answer) {
			if (!answer) {
				/* Session seems to have been closed. Reopen it */
				gamejoltAPI.openSession(new OpenSessionRequest());
			}
		}

		@Override
		public void failed(AbstractRequest request, Throwable t) {
			Global.log(Tags.NET, "A request failed: " + request, t);
		}

		@Override
		public void cancelled(AbstractRequest request) {
			Global.log(Tags.NET, "A request was cancelled: " + request, false);
		}

		private boolean handlerAvailable(AbstractRequest request) {
			if (handler == null) {
				Global.log(Tags.NET,
						"Cannot forward answer to request: " + request + ", because handler is null", false);
				return false;
			} else
				return true;
		}

	}

	/**
	 * @author smelC
	 */
	private static class FetchScoresState {

		private final Future<HighScores> combination;

		private HighScores local = null;
		private HighScores global = null;

		protected FetchScoresState(Future<HighScores> combination) {
			this.combination = combination;
		}

		private String[] buf = new String[2];

		private void set(FetchScoresRequest request, boolean local, FetchScoresAnswer fsa) {
			final List<HighScore> scores = new ArrayList<HighScore>(fsa.scores.size());
			int idx = 1;
			for (FetchedScore score : fsa.scores) {
				final String desc;
				final String seed;
				if (score.extraData == null) {
					desc = null;
					seed = null;
				} else {
					/* Because GameJolt replaces " by \" in its answers */
					final String extraData = score.extraData.replace("\\\"", "\"");
					HighScores.Impl.parseSeedAndDesc(extraData, buf);
					for (int i = 0; i < buf.length; i++) {
						if (buf[i] != null)
							buf[i] = buf[i].replace(HighScore.Impl.GAMEJOLT_SPACE_REPLACER, ' ');
					}
					seed = buf[0];
					desc = buf[1];
					/* Cleanup #buf */
					for (int i = 0; i < buf.length; i++)
						buf[i] = null;
				}
				if (seed != null && request.tableID != null && !seed.equals(request.tableID)) {
					Global.errLog(Tags.NET,
							"Mismatch in table ID (" + request.tableID + ") and seed received: " + seed);
				}
				scores.add(new HighScore.Impl(score.sort, score.stored, local ? idx : -1, local ? -1 : idx,
						request.tableID == null ? seed : request.tableID, desc));
				idx++;
			}
			final HighScores hs = new HighScores.Impl(scores);
			if (local)
				this.local = hs;
			else
				this.global = hs;
		}

		private void combine() {
			if (combination.isSet())
				return;

			assert local != null && global != null;
			final List<HighScore> locals = local.getHighScores();
			final int nbl = locals.size();
			final List<HighScore> scores = new ArrayList<>(nbl);

			final List<HighScore> globals = global.getHighScores();
			final int nbg = globals.size();

			int worldwide = 1;
			int j = 0;
			for (int i = 0; i < nbl; i++) {
				final HighScore loc = locals.get(i);
				if (j < nbg) {
					/* Local score can appear in globals */
					final int locScore = loc.getScore();
					while (j < nbg && locScore < globals.get(j).getScore()) {
						worldwide++;
						j++;
					}
					final HighScore hs = new HighScore.Impl(locScore, loc.getDate(), loc.getLocalRank(),
							worldwide, loc.getSeed(), loc.getDescription());
					scores.add(hs);
				} else {
					/* Local score cannot appear in globals. No change. */
					scores.add(loc);
				}
			}

			if (!combination.isSet())
				combination.set(new HighScores.Impl(scores));
			/* else a benign race */
		}

	}

}
