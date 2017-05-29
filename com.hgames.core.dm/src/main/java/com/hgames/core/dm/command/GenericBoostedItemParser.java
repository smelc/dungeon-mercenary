package com.hgames.core.dm.command;

import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 * @param <K>
 */
abstract class GenericBoostedItemParser<K> {

	protected final K[] domain;
	protected final boolean acceptBoost;

	GenericBoostedItemParser(K[] domain, boolean acceptBoost) {
		this.domain = domain;
		this.acceptBoost = acceptBoost;
	}

	Sum<Item, String> parse(String tail) {
		K chosen = null;
		int next = -1;
		for (K k : domain) {
			final String name = presentKind(k);
			if (tail.startsWith(name)) {
				chosen = k;
				next = name.length();
				break;
			}
		}
		if (chosen == null) {
			final StringBuilder expl = new StringBuilder(
					"In command: unrecognized kind: " + tail + ". Recognized kinds:");
			for (int i = 0; i < domain.length; i++) {
				final K k = domain[i];
				expl.append((i == 0 ? " " : ", ") + presentKind(k));
			}

			return Sum.<Item, String> createRight(expl.toString());
		}

		final int boost;
		if (acceptBoost) {
			final String rest = next == -1 || tail.length() <= next ? "" : tail.substring(next);
			final Sum<IRunics, String> runics = CommandParser.parseRunics(rest.trim());
			if (runics == null)
				boost = 1;
			else if (runics.isLeft())
				boost = runics.getLeft().getLevel(RunicKind.VANILLA);
			else
				return Sum.<Item, String> createRight(runics.getRight());
		} else
			boost = 0;
		return Sum.<Item, String> createLeft(buildItem(chosen, boost));
	}

	protected abstract String presentKind(K k);

	/**
	 * @param k
	 * @param boost
	 * @return null if {@code k} cannot be honored.
	 */
	protected abstract /* @Nullable */ Item buildItem(K k, int boost);

}
