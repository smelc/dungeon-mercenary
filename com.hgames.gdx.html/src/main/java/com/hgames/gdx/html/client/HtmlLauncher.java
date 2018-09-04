package com.hgames.gdx.html.client;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.backends.gwt.GwtApplication;
import com.badlogic.gdx.backends.gwt.GwtApplicationConfiguration;
import com.google.gwt.dom.client.Document;
import com.google.gwt.dom.client.Element;
import com.google.gwt.dom.client.NodeList;
import com.google.gwt.dom.client.Style;
import com.google.gwt.i18n.client.DateTimeFormat;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.HasVerticalAlignment;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.hgames.core.Global;
import com.hgames.core.Global.ILogger;
import com.hgames.core.achievements.IKongregateAPI;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.Save;
import com.hgames.core.persistent.SkeletalHProperties;
import com.hgames.gdx.closed.GdxApplicationAdapter;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.gdx.gamejolt.GdxGameJolt;
import com.hgames.gdx.gamejolt.GwtGdxGameJolt;
import com.hgames.gdx.html.KongregateAPI;
import com.hgames.gdx.rng.GdxRNG;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * The main entry point for the HTML5 backend.
 * 
 * @author smelC
 * @author https://github.com/kwlum/canvas-resize-demo
 */
public class HtmlLauncher extends GwtApplication {

	// https://www.reddit.com/r/incremental_games/comments/42p9g7/recommended_ideal_canvas_size_for_kongregate/
	static final int WIDTH = 1050;
	static final int HEIGHT = 700;

	static HtmlLauncher INSTANCE;

	@Override
	public GwtApplicationConfiguration getConfig() {
		final GwtApplicationConfiguration result = new GwtApplicationConfiguration(WIDTH, HEIGHT);
		/* No sound for now, don't require flash */
		result.preferFlash = false;

		Element element = Document.get().getElementById("embed-html");
		VerticalPanel panel = new VerticalPanel();
		panel.setWidth("100%");
		panel.setHeight("100%");
		panel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);
		panel.setVerticalAlignment(HasVerticalAlignment.ALIGN_MIDDLE);
		element.appendChild(panel.getElement());
		result.rootPanel = panel;

		INSTANCE = this;

		return result;
	}

	@Override
	public ApplicationListener createApplicationListener() {
		@SuppressWarnings("rawtypes")
		final PlatformDependent<?> ipd = new HtmlPlatformDependent();
		setLoadingListener(new LoadingListener() {
			@Override
			public void beforeSetup() {

			}

			@Override
			public void afterSetup() {
				scaleCanvas();
				setupResizeHook();
			}
		});
		return new GdxApplicationAdapter(ipd, new String[0]);
	}

	void scaleCanvas() {
		Element element = Document.get().getElementById("embed-html");
		int innerWidth = getWindowInnerWidth();
		int innerHeight = getWindowInnerHeight();
		int newWidth = innerWidth;
		int newHeight = innerHeight;
		float ratio = innerWidth / (float) innerHeight;
		float viewRatio = WIDTH / (float) HEIGHT;

		if (ratio > viewRatio) {
			newWidth = (int) (innerHeight * viewRatio);
		} else {
			newHeight = (int) (innerWidth / viewRatio);
		}

		NodeList<Element> nl = element.getElementsByTagName("canvas");

		if (nl != null && nl.getLength() > 0) {
			Element canvas = nl.getItem(0);
			canvas.setAttribute("width", "" + newWidth + "px");
			canvas.setAttribute("height", "" + newHeight + "px");
			canvas.getStyle().setWidth(newWidth, Style.Unit.PX);
			canvas.getStyle().setHeight(newHeight, Style.Unit.PX);
			canvas.getStyle().setTop((int) ((innerHeight - newHeight) * 0.5f), Style.Unit.PX);
			canvas.getStyle().setLeft((int) ((innerWidth - newWidth) * 0.5f), Style.Unit.PX);
			canvas.getStyle().setPosition(Style.Position.ABSOLUTE);
		}
	}

	native int getWindowInnerWidth() /*-{
										return $wnd.innerWidth;
										}-*/;

	native int getWindowInnerHeight() /*-{
										return $wnd.innerHeight;
										}-*/;

	native void setupResizeHook() /*-{
									var htmlLauncher_onWindowResize = $entry(@com.hgames.gdx.html.client.HtmlLauncher::handleResize());
									$wnd.addEventListener('resize', htmlLauncher_onWindowResize, false);
									}-*/;

	public static void handleResize() {
		INSTANCE.scaleCanvas();
	}

	/**
	 * @author smelC
	 */
	private static class HtmlPlatformDependent<I extends ILevelIdentifier> extends PlatformDependent<I> {

		public HtmlPlatformDependent() {
			super(buildLogger(), /* no command line parameters */ null);
		}

		@Override
		public IRNG newRNG(long seed_) {
			final long seed = seed_ < 0 ? com.google.gwt.user.client.Random.nextInt() : seed_;
			System.out.println("Using seed: " + seed);
			return new GdxRNG(seed);
		}

		@Override
		public IRNG recreateRNG(Serializable state) {
			return recreateGdxRNG(state);
		}

		@Override
		public /* @Nullable */ GdxGameJolt buildGdxGameJolt(String[] commandLine) {
			final String gjUserName = com.google.gwt.user.client.Window.Location.getParameter("gjapi_username");
			if (gjUserName == null)
				return null;
			final String gjToken = com.google.gwt.user.client.Window.Location.getParameter("gjapi_token");
			if (gjToken == null)
				return null;
			return new GwtGdxGameJolt(getGameGameJoltID(), getGameJoltKey(), gjUserName, gjToken, null);
		}

		@SuppressWarnings("deprecation")
		@Override
		public int[] getDate() {
			final Date date = new Date();
			final int[] result = new int[3];
			result[0] = date.getYear() - 100;
			result[1] = date.getMonth() + 1;
			try {
				result[2] = Integer.parseInt(DateTimeFormat.getFormat("d").format(date));
			} catch (NumberFormatException nfe) {
				result[2] = 1;
			}
			return result;
		}

		@Override
		public HighScores getHighScores() {
			Global.log(Tags.STORAGE, "Not loading high scores in non-GameJolt HTML backend", false);
			return null;
		}

		@Override
		public void recordHighScore(String id, HighScore score) {
			Global.log(Tags.STORAGE, "Not recording high score in non-GameJolt HTML backend", false);
		}

		@Override
		public void destroyCurrentSave() {
			Global.log(Tags.STORAGE, "Not destroying save in HTML backend", false);
		}

		@SuppressWarnings({ "rawtypes" })
		@Override
		public void save(Save save) {
			Global.log(Tags.STORAGE, "I should not try to save in the HTML backend", true);
		}

		@SuppressWarnings({ "unchecked", "rawtypes" })
		@Override
		public Save load() {
			Global.log(Tags.STORAGE, "I should not try to load a save in the HTML backend", true);
			return null;
		}

		@Override
		protected HProperties getEmptyProperties() {
			return new HtmlProperties();
		}

		@Override
		protected HProperties getStoredFile(StoredFile sf) {
			return null;
		}

		@Override
		protected void writeProperties(StoredFile sf, HProperties props) {
			Global.log(Tags.STORAGE, "Not writing properties file in HTML backend", false);
		}

		@Override
		protected IKongregateAPI getKongregateAPI() {
			final String href = com.google.gwt.user.client.Window.Location.getHref();
			Global.infoLog(Tags.KONGREGATE, "href is " + href);
			if (href == null)
				return null;
			if (href.contains("konggames") || href.contains("kongregate")) {
				final IKongregateAPI result = new KongregateAPI();
				final boolean fine = result.initialize();
				return fine ? result : null;
			} else
				return null;
		}

		private static ILogger buildLogger() {
			return new ILogger() {
				@Override
				public void log(String tag, String message, boolean err) {
					// Set DEBUG to 'true' in GdxDefiniton.gwt.xml for info
					// debug (in
					// com.hgames.gdx.html.dm/src/main/java/com/hgames/gdx/html/dm/GdxDefinition.gwt.xml)
					if (err || Global.DEBUG)
						nativeLog(tag, message);
				}

				@Override
				public void log(String tag, String message, Throwable t) {
					log(tag, message, true);
					final StackTraceElement[] trace = t.getStackTrace();
					if (trace != null) {
						for (StackTraceElement element : trace) {
							if (element != null)
								log(tag, element.toString(), true);
						}
					}
				}
			};
		}

		static native void nativeLog(String tag, String message) /*-{
																	console.log(tag + ": " + message);
																	}-*/;
	}

	private static final class HtmlProperties extends SkeletalHProperties {

		private final Map<String, String> backup = new HashMap<String, String>();

		@Override
		public boolean canBeSaved() {
			return false;
		}

		@Override
		public void setProperty(String key, String value) {
			backup.put(key, value);
		}

		@Override
		public String getProperty(String key) {
			return backup.get(key);
		}

		@Override
		public boolean containsKey(String key) {
			return backup.containsKey(key);
		}

		@Override
		public void remove(String key) {
			backup.remove(key);
		}

		@Override
		public void loadFromXML(InputStream is) {
			Global.log(Tags.STORAGE, "Not loading preferences in HTML backend", false);
		}

		@Override
		public void storeToXML(OutputStream os, String comment) {
			Global.log(Tags.STORAGE, "Not writing preferences in HTML backend", false);
		}

		@Override
		public String toString() {
			return backup.toString();
		}
	}
}
