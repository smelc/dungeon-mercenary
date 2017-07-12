package com.hgames.gdx.html.dm;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.achievements.IKongregateAPI;

/**
 * An unsurprising implementation of {@link IKongregateAPI}.
 * 
 * @author smelC
 */
public class KongregateAPI implements IKongregateAPI {

	private Boolean initialized;
	private String username;

	public KongregateAPI() {
		/* Nothing to do */
	}

	@Override
	public boolean initialize() {
		if (initialized == null) {
			try {
				nativeInitialize();
				initialized = true;
			} catch (Throwable t) {
				Global.log(Tags.KONGREGATE, "Cannot initialize instance of " + getClass().getSimpleName()
						+ ". Is kongregate_api.js included in index.html file ? ", t);
				initialized = false;
			}
		}
		assert initialized != null;
		return initialized;
	}

	@Override
	public boolean submitStat(String stat, int value) {
		if (stat == null) {
			Global.errLog(Tags.KONGREGATE, "Not submitting a null statistics");
			return false;
		}
		if (!isReady())
			return false;
		nativeSubmitStat(stat, value);
		return true;
	}

	@Override
	public boolean submitScore(int score) {
		if (!isReady())
			return false;
		nativeSubmitStat("High Score", score);
		return true;
	}

	private /* @Nullable */ String getUsername() {
		if (!isReady())
			return null;
		if (username == null && !nativeIsGuest())
			username = nativeGetUsername();
		return username;
	}

	private boolean isReady() {
		if (initialized == null || !initialized) {
			Global.errLog(Tags.KONGREGATE,
					"Uninitialized instance of " + getClass().getSimpleName() + " should not be used");
			return false;
		} else
			return true;
	}

	private static native void nativeInitialize() /*-{
		$wnd.kongregateAPI.loadAPI(function() {
			$wnd.kongregate = $wnd.kongregateAPI.getAPI();
		});
	}-*/;

	private static native void nativeSubmitStat(String stat, int score) /*-{
		$wnd.kongregate.stats.submit(stat, score);
	}-*/;

	private static native boolean nativeIsGuest() /*-{
		return kongregate.services.isGuest();
	}-*/;

	private static native String nativeGetUsername() /*-{
		return $wnd.kongregate.services.getUsername();
	}-*/;

}
