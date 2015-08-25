package com.hgames.shared.opensource.keylistener;

import java.awt.event.KeyEvent;

import squidpony.squidgrid.Direction;

import com.google.common.collect.ImmutableSet;

/**
 * A key-listener tuned for roguelikes.
 * 
 * @author Clément Hurlin
 */
public abstract class KeyListener implements java.awt.event.KeyListener {

	/** {@code true} if the listener listens now */
	protected volatile boolean on;

	/** Characters to go right */
	protected final ImmutableSet<Integer> right;

	/** Characters to go up and right */
	protected final ImmutableSet<Integer> upright;

	/** Characters to go up */
	protected final ImmutableSet<Integer> up;

	/** Characters to go up and left */
	protected final ImmutableSet<Integer> upleft;

	/** Characters to go left */
	protected final ImmutableSet<Integer> left;

	/** Characters to go down left */
	protected final ImmutableSet<Integer> downleft;

	/** Characters to go down */
	protected final ImmutableSet<Integer> down;

	/** Characters to go down left */
	protected final ImmutableSet<Integer> downright;

	/**
	 * A fresh listener. It is OFF now, call {@link #turnON} to activate it.
	 */
	public KeyListener() {
		/* Vim-style, keypad arrow, non-keypard arrow */
		this.right = ImmutableSet.of(KeyEvent.VK_L, KeyEvent.VK_KP_RIGHT, KeyEvent.VK_RIGHT,
				KeyEvent.VK_NUMPAD6);
		this.upright = ImmutableSet.of(KeyEvent.VK_U, KeyEvent.VK_NUMPAD9);
		this.up = ImmutableSet.of(KeyEvent.VK_K, KeyEvent.VK_KP_UP, KeyEvent.VK_UP);
		this.upleft = ImmutableSet.of(KeyEvent.VK_Y, KeyEvent.VK_NUMPAD7);
		this.left = ImmutableSet.of(KeyEvent.VK_H, KeyEvent.VK_KP_LEFT, KeyEvent.VK_LEFT);
		this.downleft = ImmutableSet.of(KeyEvent.VK_B, KeyEvent.VK_NUMPAD1);
		this.down = ImmutableSet.of(KeyEvent.VK_J, KeyEvent.VK_KP_DOWN, KeyEvent.VK_DOWN);
		this.downright = ImmutableSet.of(KeyEvent.VK_N, KeyEvent.VK_NUMPAD3);

		this.on = false;
	}

	@Override
	public void keyTyped(KeyEvent e) {
		if (!on)
			return;

		/* Nothing done */
		// System.out.println("Receiving key typed event: " + e);
	}

	@Override
	public void keyPressed(KeyEvent e) {
		if (!on)
			return;

		// System.out.println("Receiving key pressed event: " + e);
	}

	@Override
	public void keyReleased(KeyEvent e) {
		if (!on)
			return;

		final int ekc = e.getExtendedKeyCode();
		if (right.contains(ekc))
			direction(Direction.RIGHT);
		else if (upright.contains(ekc))
			direction(Direction.UP_RIGHT);
		else if (up.contains(ekc))
			direction(Direction.UP);
		else if (upleft.contains(ekc))
			direction(Direction.UP_LEFT);
		else if (left.contains(ekc))
			direction(Direction.LEFT);
		else if (downleft.contains(ekc))
			direction(Direction.DOWN_LEFT);
		else if (down.contains(ekc))
			direction(Direction.DOWN);
		else if (downright.contains(ekc))
			direction(Direction.DOWN_RIGHT);
		else
			unrecognized(e);
	}

	/**
	 * Makes {@code this} active.
	 */
	public void turnON() {
		on = true;
	}

	/**
	 * Makes {@code this} inactive.
	 */
	public void turnOFF() {
		on = false;
	}

	/**
	 * Call done when this listener received a request to go to {@code d}.
	 * 
	 * @param d
	 */
	protected abstract void direction(Direction d);

	protected void unrecognized(KeyEvent ke) {
		System.err.println("Unrecognized KeyEvent: " + ke);
	}
}
