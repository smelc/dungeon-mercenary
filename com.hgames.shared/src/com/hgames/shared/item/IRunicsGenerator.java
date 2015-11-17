package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidmath.RNG;

/**
 * @author Clément Hurlin
 */
public interface IRunicsGenerator {

	/**
	 * @return Some runics, or none.
	 */
	public @Nullable IRunics generate(RNG stable);

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IRunicsGenerator {

		@Override
		public IRunics generate(RNG stable) {
			// temporary, to implement lightning
			// final List<IRunic> runics = new ArrayList<>();
			// runics.add(new IRunic.Impl(12, stable.nextBoolean() ?
			// IRunic.RunicKind.QUIETUS : IRunic.RunicKind.FORCE));
			// return new IRunics.Impl(runics);

			// Normal code
			/* 1/5 chance to get a runics */
			if (stable.nextInt(5) != 0)
				return null;

			final List<IRunic> runics = new ArrayList<>();

			runics.add(getRunic(stable));
			if (stable.nextInt(100) == 0) {
				/* Two runics */
				runics.add(getRunic(stable));
				if (stable.nextInt(1000) == 0)
					/* Three runics */
					runics.add(getRunic(stable));
			}

			return new IRunics.Impl(runics);
		}

		protected IRunic getRunic(RNG stable) {
			return new IRunic.Impl(getRunicLevel(stable), getRunicKind(stable));
		}

		protected IRunic.RunicKind getRunicKind(RNG stable) {
			return stable.getRandomElement(IRunic.RunicKind.values());
		}

		protected int getRunicLevel(RNG stable) {
			int howmany = 1;
			if (stable.nextInt(10) == 0) {
				/* +2 */
				howmany++;
				if (stable.nextInt(10) == 0)
					/* + 3 */
					howmany++;
			}
			return howmany;
		}
	}
}
