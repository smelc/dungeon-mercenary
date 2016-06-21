package com.hgames.gdx.achievements;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.gdx.gamejolt.AbstractRequest;
import com.hgames.gdx.gamejolt.AddTrophyRequest;
import com.hgames.gdx.gamejolt.AuthRequest;
import com.hgames.gdx.gamejolt.FetchTrophyAnswer;
import com.hgames.gdx.gamejolt.FetchTrophyRequest;
import com.hgames.gdx.gamejolt.GdxGameJolt;
import com.hgames.gdx.gamejolt.IGdxGameJoltResponseListener;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.achievements.AchievementsCenter;
import com.hgames.shared.achievements.AchievementsRecordingHandler;

/**
 * @author smelC
 */
public class GameJoltAchievementsCenter implements AchievementsCenter {

	protected final GdxGameJolt gamejoltAPI;
	protected AchievementsRecordingHandler handler;

	protected final GameJoltForwarder forwarder;

	/**
	 * Achievements that are known to be achieved already. Progressively filled
	 * during the game, to avoid sending uselses requests.
	 */
	private final EnumSet<Achievement> achieveds = EnumSet.noneOf(Achievement.class);

	public GameJoltAchievementsCenter(GdxGameJolt gamejoltAPI) {
		this.gamejoltAPI = gamejoltAPI;
		this.forwarder = new GameJoltForwarder();

		gamejoltAPI.setListener(forwarder);
	}

	@Override
	public void recordAchievement(Achievement a) {
		if (a == null) {
			Global.log(Tags.ACHIEVEMENTS, "Invalid null achievement", true);
			return;
		}

		if (achieveds.contains(a)) {
			Global.log(Tags.ACHIEVEMENTS, "Not sending an achievement already known to be achieved: " + a,
					false);
			return;
		}

		final String id = achievementToTrophyID(a);
		if (id == null)
			return;

		final AddTrophyRequest request = new AddTrophyRequest(id);
		forwarder.toForwardAsRecorded.add(request);

		gamejoltAPI.addTrophy(request);
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		this.handler = handler;
	}

	/* If you change this method, change 'trophyIDToAchievement' too */
	private String achievementToTrophyID(Achievement a) {
		/* Put me in the same order as the other method */
		switch (a) {
		case CHUCK_NORRIS:
			return "60592";
		case REACH_DEPTH_2:
			return "60593";
		case REACH_DEPTH_6:
			return "59133";
		case PYROTECHNIST:
		case FRODO:
		case GIMLI:
		case PERMANENTLY_TELEPATHIC:
		case REACH_DEPTH_10:
		case REACH_DEPTH_3:
		case REACH_DEPTH_4:
		case REACH_DEPTH_5:
		case REACH_DEPTH_7:
		case REACH_DEPTH_8:
		case REACH_DEPTH_9:
			break;
		}
		Global.log(Tags.ACHIEVEMENTS, "Achievement has no GameJolt identifier: " + a, true);
		return null;
	}

	/* If you change this method, change 'achievementToTrophyID' too */
	private Achievement trophyIDToAchievement(String s) {
		/* Put me in the same order as the other method */
		if (s.equals("60592"))
			return Achievement.CHUCK_NORRIS;
		if (s.equals("60593"))
			return Achievement.REACH_DEPTH_2;
		else if (s.equals("59133"))
			return Achievement.REACH_DEPTH_6;
		Global.log(Tags.ACHIEVEMENTS, "GameJolt identifier isn't mapped to an achievement: " + s, true);
		return null;
	}

	/**
	 * @author smelC
	 */
	private class GameJoltForwarder implements IGdxGameJoltResponseListener {

		protected final Set<AddTrophyRequest> toForwardAsRecorded = new HashSet<>();

		@Override
		public void auth(AuthRequest request, boolean answer) {
			/* Nothing to do */
		}

		@Override
		public void addTrophies(AddTrophyRequest request, boolean added) {
			if (!handlerAvailable(request))
				return;

			final Achievement a = trophyIDToAchievement(request.trophyID);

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
		public void fetchedTrophies(FetchTrophyRequest request, List<FetchTrophyAnswer> trophies) {
			if (!handlerAvailable(request))
				return;

			/* Fill cache */
			for (FetchTrophyAnswer trophy : trophies) {
				if (trophy.achieved) {
					final Achievement a = trophyIDToAchievement(trophy.trophyID);
					if (a != null)
						achieveds.add(a);
				}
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
						"Cannot handle answer to request: " + request + ", because handler is null", false);
				return false;
			} else
				return true;
		}

	}

}
