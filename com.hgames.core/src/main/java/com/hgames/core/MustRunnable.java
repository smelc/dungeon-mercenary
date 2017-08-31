package com.hgames.core;

import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public abstract class MustRunnable implements Runnable {

	private boolean ran = false;

	/**
	 * Whether {@code this} is being executed in recovery mode, i.e. because
	 * resizing happened.
	 */
	public boolean recovery = false;

	@Override
	public void run() {
		if (ran) {
			Global.infoLog(Tags.ANIMATIONS, "Not running a " + MustRunnable.class.getSimpleName()
					+ " twice. It's unexpected but OK.");
			return;
		}
		try {
			run0();
		} finally {
			ran = true;
		}
	}

	protected abstract void run0();

	public boolean ranAlready() {
		return ran;
	}
}
