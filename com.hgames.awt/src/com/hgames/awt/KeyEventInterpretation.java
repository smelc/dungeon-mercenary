package com.hgames.awt;

import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.Direction;

import com.hgames.shared.IKeysInterpretation;
import com.hgames.shared.KeysInterpretation;

/**
 * How to interpret key events. Key events are captured in
 * {@link HGamesKeyListener}.
 * 
 * @author Clément Hurlin
 */
public class KeyEventInterpretation extends KeysInterpretation implements IKeysInterpretation<KeyEvent> {

	protected final Set<Integer> right;
	protected final Set<Integer> upright;
	protected final Set<Integer> up;
	protected final Set<Integer> upleft;
	protected final Set<Integer> left;
	protected final Set<Integer> downleft;
	protected final Set<Integer> down;
	protected final Set<Integer> downright;

	protected final Integer iOmniscienceToggle;
	protected final Integer iWaiting;
	protected final Integer iOpenInventory;

	public KeyEventInterpretation() {
		this.right = setOf(KeyEvent.VK_L, KeyEvent.VK_KP_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_NUMPAD6);
		this.upright = setOf(KeyEvent.VK_U, KeyEvent.VK_NUMPAD9);
		this.up = setOf(KeyEvent.VK_K, KeyEvent.VK_KP_UP, KeyEvent.VK_UP);
		this.upleft = setOf(KeyEvent.VK_Y, KeyEvent.VK_NUMPAD7);
		this.left = setOf(KeyEvent.VK_H, KeyEvent.VK_KP_LEFT, KeyEvent.VK_LEFT);
		this.downleft = setOf(KeyEvent.VK_B, KeyEvent.VK_NUMPAD1);
		this.down = setOf(KeyEvent.VK_J, KeyEvent.VK_KP_DOWN, KeyEvent.VK_DOWN);
		this.downright = setOf(KeyEvent.VK_N, KeyEvent.VK_NUMPAD3);
		this.iOmniscienceToggle = KeyEvent.getExtendedKeyCodeForChar(super.omniscienceToggle);
		this.iWaiting = KeyEvent.getExtendedKeyCodeForChar(super.waiting);
		this.iOpenInventory = KeyEvent.getExtendedKeyCodeForChar(super.openInventory);
	}

	/**
	 * @param ke
	 * @return The interpretation of {@code ke} as a direction, or {@code null}
	 *         if not a direction.
	 */
	@Override
	public @Nullable Direction getDirection(KeyEvent ke) {
		final int ekc = ke.getExtendedKeyCode();
		if (right.contains(ekc))
			return Direction.RIGHT;
		else if (upright.contains(ekc))
			return Direction.UP_RIGHT;
		else if (up.contains(ekc))
			return Direction.UP;
		else if (upleft.contains(ekc))
			return Direction.UP_LEFT;
		else if (left.contains(ekc))
			return Direction.LEFT;
		else if (downleft.contains(ekc))
			return Direction.DOWN_LEFT;
		else if (down.contains(ekc))
			return Direction.DOWN;
		else if (downright.contains(ekc))
			return Direction.DOWN_RIGHT;
		else
			return null;
	}

	@Override
	public boolean isOmniscienceToggle(KeyEvent ke) {
		return iOmniscienceToggle.equals(ke.getExtendedKeyCode());
	}

	@Override
	public boolean isOpenInventory(KeyEvent ke) {
		return iOpenInventory.equals(ke.getExtendedKeyCode());
	}

	@Override
	public boolean isWaiting(KeyEvent ke) {
		return iWaiting.equals(ke.getExtendedKeyCode());
	}

	private static Set<Integer> setOf(Integer... is) {
		final Set<Integer> result = new HashSet<>(is.length);
		for (Integer i : is)
			result.add(i);
		return result;
	}

}
