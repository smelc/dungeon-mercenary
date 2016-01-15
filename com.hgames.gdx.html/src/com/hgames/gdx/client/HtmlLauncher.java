package com.hgames.gdx.client;

import java.io.InputStream;
import java.io.OutputStream;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.backends.gwt.GwtApplication;
import com.badlogic.gdx.backends.gwt.GwtApplicationConfiguration;
import com.hgames.gdx.GdxApplicationAdapter;
import com.hgames.gdx.IPlatformDependent;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.Save;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class HtmlLauncher extends GwtApplication {

	@Override
	public GwtApplicationConfiguration getConfig() {
		final GwtApplicationConfiguration result = new GwtApplicationConfiguration(1024, 450);
		/* No sound for now, don't require flash */
		result.preferFlash = false;
		return result;
	}

	@Override
	public ApplicationListener getApplicationListener() {
		final IPlatformDependent ipd = new HtmlPlatformDependent("dm");
		return new GdxApplicationAdapter(ipd);
	}

	/**
	 * @author smelC
	 */
	private static class HtmlPlatformDependent extends IPlatformDependent.Impl {

		public HtmlPlatformDependent(String gameAcronym) {
			super(gameAcronym);
		}

		@Override
		public RNG newRNG() {
			return new RNG(com.google.gwt.user.client.Random.nextInt());
		}

		@Override
		public HProperties getEmptyProperties() {
			return new HtmlProperties();
		}

		@Override
		public HProperties getPreferences() {
			return null;
		}

		@Override
		public void writePreferences(HProperties property) {
			Global.log(Tags.STORAGE, "Not writing preferences in HTML backend");
		}

		@Override
		public void destroyCurrentSave() {
			Global.log(Tags.STORAGE, "Not destroying save in HTML backend");
		}

		@Override
		public void save(Save save) {
			Global.log(Tags.STORAGE, "I should not try to save in the HTML backend");
		}

		@Override
		public Save load() {
			Global.log(Tags.STORAGE, "I should not try to load a save in the HTML backend");
			return null;
		}

	}

	private static class HtmlProperties implements HProperties {

		@Override
		public boolean canBeSaved() {
			return false;
		}

		@Override
		public void setProperty(String key, String value) {
			/* Nothing to do */
		}

		@Override
		public String getProperty(String key) {
			return null;
		}

		@Override
		public boolean containsKey(String preferFullscreen) {
			return false;
		}

		@Override
		public void remove(String key) {
			/* Nothing to do */
		}

		@Override
		public void loadFromXML(InputStream is) {
			Global.log(Tags.STORAGE, "Not loading preferences in HTML backend");
		}

		@Override
		public void storeToXML(OutputStream os, String comment) {
			Global.log(Tags.STORAGE, "Not writing preferences in HTML backend");
		}

	}
}