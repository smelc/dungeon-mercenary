package com.hgames.shared.attack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.IAnimation;

import squidpony.panel.IColoredString;

/**
 * How to resolve an attack.
 * 
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors
 */
public interface IAttackSolver<T> {

	/**
	 * Resolves the attack.
	 */
	public void solve();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return The amount of blood spattered by this attack.
	 */
	public int getBloodSpatter();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return The animations that must be done.
	 */
	public List<IAnimation> getAnimations();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return What to write on the info panel.
	 */
	public List<IColoredString<T>> getInfos();

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton<T> implements IAttackSolver<T> {

		/** Lazily allocated */
		private @Nullable List<IAnimation> animations;

		/** Lazily allocated */
		private @Nullable List<IColoredString<T>> infos;

		protected Skeleton() {
			/* Nothing to do */
		}

		@Override
		public List<IAnimation> getAnimations() {
			if (animations == null)
				return Collections.emptyList();
			else
				return Collections.unmodifiableList(animations);
		}

		@Override
		public List<IColoredString<T>> getInfos() {
			if (infos == null)
				return Collections.emptyList();
			else
				return Collections.unmodifiableList(infos);
		}

		protected void addAnimation(IAnimation a) {
			if (animations == null)
				animations = new ArrayList<IAnimation>();
			animations.add(a);
		}

		protected void addInfo(IColoredString<T> info) {
			if (infos == null)
				infos = new ArrayList<IColoredString<T>>();
			infos.add(info);
		}

	}
}
