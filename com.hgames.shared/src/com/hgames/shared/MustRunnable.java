package com.hgames.shared;

/**
 * @author smelC
 */
public abstract class MustRunnable implements Runnable {

	private boolean ran = false;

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
