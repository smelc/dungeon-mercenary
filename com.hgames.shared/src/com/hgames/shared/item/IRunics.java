package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * @author Clément Hurlin
 */
public interface IRunics {

	/**
	 * @return The {@link IRunic runics} on this weapon.
	 */
	public List<IRunic> getRunics();

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IRunics {

		protected final List<IRunic> runics;

		public Impl(Collection<? extends IRunic> runics) {
			final List<IRunic> l = new ArrayList<>(runics.size());
			l.addAll(runics);
			this.runics = Collections.unmodifiableList(l);
		}

		@Override
		public List<IRunic> getRunics() {
			return null;
		}

		@Override
		public String toString() {
			switch (runics.size()) {
			case 0:
				return "[]";
			case 1:
				return runics.get(0).toString();
			default:
				return runics.toString();
			}
		}
	}
}
