package com.hgames.shared.highscores;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;

/**
 * @author smelC
 */
public interface HighScores {

	/**
	 * @return A list sorted by {@link HighScore#getLocalRank()}.
	 */
	public List<HighScore> getHighScores();

	/**
	 * @author smelC
	 */
	public static class Impl implements HighScores {

		protected final List<HighScore> scores;

		public Impl(List<HighScore> scores) {
			this.scores = scores;
		}

		@Override
		public List<HighScore> getHighScores() {
			return scores;
		}

		public static HighScores parse(String string) {
			final List<HighScore> result = new ArrayList<HighScore>();
			final int len = string.length();
			final String eol = System.getProperty("line.separator");
			int next = 0;
			while (true) {
				final int idx = string.indexOf(string, next);
				if (idx < 0)
					break;
				final String line = string.substring(next, idx);
				final HighScore hs = parseLine(line);
				if (hs == null)
					Global.log(Tags.HIGHSCORES, "Unrecognized high score: " + hs, true);
				else {
					result.add(hs);
				}
				if (len <= idx - 1)
					break;
				else
					next = idx + eol.length();
			}
			Collections.sort(result, HighScore.Impl.COMPARATOR);
			return new HighScores.Impl(result);
		}

		/**
		 * Expected format of the line:
		 * 
		 * <pre>
		 * highscore desc="blah"
		 * </pre>
		 * 
		 * {@code highscore} is an int. {@code blah} is a String.
		 */
		private static /* @Nullable */ HighScore parseLine(String line) {
			final int firstspace = line.indexOf(' ');
			final String scoreString = firstspace < 0 ? line : line.substring(0, firstspace);
			final int score;
			try {
				score = Integer.valueOf(scoreString);
			} catch (NumberFormatException nfe) {
				Global.log(Tags.HIGHSCORES, "Cannot parse highscore value: " + scoreString, nfe);
				return null;
			}
			final String desc;
			/* FIXME CH, handle seed=blah */
			if (0 < firstspace && firstspace < line.length() - 1) {
				desc = desc(line.substring(firstspace + 1));
			} else
				desc = null;
			return new HighScore.Impl(score, null, -1, -1, desc);
		}

		private static String desc(String s) {
			final String prefix = "desc=\"";
			if (s.startsWith(prefix) && prefix.length() < s.length()) {
				final String rest = s.substring(prefix.length());
				final int closingQuote = rest.indexOf("\"");
				if (closingQuote < 0) {
					Global.log(Tags.HIGHSCORES, "Missing quote in highscore description: " + s, true);
					return null;
				} else {
					return rest.substring(0, closingQuote);
				}
			} else
				return null;
		}
	}

}
