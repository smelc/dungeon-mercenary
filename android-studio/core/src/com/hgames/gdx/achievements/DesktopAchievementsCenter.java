package com.hgames.gdx.achievements;

import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.achievements.AchievementsCenter;
import com.hgames.shared.achievements.AchievementsRecordingHandler;
import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.IPlatformHandler;

/**
 * @author smelC
 */
public class DesktopAchievementsCenter extends AchievementsCenter.Impl {

	protected /* @Nullable */ AchievementsRecordingHandler handler;

	public DesktopAchievementsCenter(IPlatformHandler iph) {
		super(iph);
	}

	@Override
	public void recordAchievement(Achievement a) {
		final HProperties added = addAchievementToRuntime(a);
		if (added == null)
			/* Not added */
			return;

		/* Record it do disk */
		iph.writeAchievements(added);
		if (handler != null)
			handler.recorded(a);
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		this.handler = handler;
	}

}
