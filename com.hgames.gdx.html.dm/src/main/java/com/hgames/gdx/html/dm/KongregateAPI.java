package com.hgames.gdx.html.dm;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.achievements.IKongregateAPI;

/**
 * @author smelC
 */
public class KongregateAPI implements IKongregateAPI {

	private String username;

	public KongregateAPI() {
		/* Nothing to do */
	}

	@Override
	public boolean submitStat(String stat, int value) {
		if (stat == null) {
			Global.errLog(Tags.KONGREGATE, "Not submitting a null statistics");
			return false;
		}
		nativeSubmitStat(stat, value);
		return true;
	}

	@Override
	public void submitScore(int score) {
		nativeSubmitStat("High Score", score);
	}

	// private /* @Nullable */ String getUsername() {
	// if (username == null)
	// username = nativeGetUsername();
	// return username;
	// }

	private static native void nativeSubmitStat(String stat, int score) /*-{
		$wnd.kongregate.stats.submit(stat, score);
	}-*/;

	// private static native String nativeGetUsername() /*-{
	// return $wnd.kongregate.services.getUsername();
	// }-*/;

}
