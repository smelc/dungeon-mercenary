package com.hgames.shared.ui;

import java.awt.event.KeyEvent;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;

import org.eclipse.jdt.annotation.Nullable;

/**
 * The listener of key events. What key mean is in
 * {@link KeyEventInterpretation}.
 * 
 * @author Clément Hurlin
 */
public class HGamesKeyListener implements java.awt.event.KeyListener {

	protected final BlockingQueue<KeyEvent> queue;

	protected boolean on;

	/**
	 * A fresh listener.
	 * 
	 * @param listen
	 *            Whether {@code this} listens (toggle with
	 *            {@link #setListening(boolean)}).
	 */
	public HGamesKeyListener(boolean listen) {
		this.queue = new LinkedBlockingDeque<KeyEvent>();
		this.on = true;
	}

	/**
	 * Changes whether this listener listens to events.
	 * 
	 * @param b
	 */
	public void setListening(boolean b) {
		this.on = b;
	}

	/**
	 * Empties the underlying queue of events.
	 */
	public void clear() {
		queue.clear();
	}

	/**
	 * @return The oldest event, if any.
	 */
	public @Nullable KeyEvent poll() {
		return queue.poll();
	}

	/**
	 * This method is BLOCKING if the queue is empty at the call. This method
	 * should NEVER EVER be called from the EDT thread.
	 * 
	 * @return The oldest event, if any. If none, the freshly received event,
	 *         once it is received. {@code null} if the thread was
	 *         {@link Thread#isInterrupted() interrupted}.
	 */
	public @Nullable KeyEvent take() {
		try {
			return queue.take();
		} catch (InterruptedException e) {
			return null;
		}
	}

	@Override
	/* Method called from the EDT thread */
	public void keyTyped(KeyEvent e) {
		if (!on)
			return;
		queue.add(e);
	}

	@Override
	/* Method called from the EDT thread */
	public void keyPressed(KeyEvent e) {
		if (!on)
			return;
		queue.add(e);
	}

	@Override
	/* Method called from the EDT thread */
	public void keyReleased(KeyEvent e) {
		/*
		 * That's the trick to stop quickly after releasing a key that was
		 * pressed for some time
		 */
		queue.clear();
	}
}
