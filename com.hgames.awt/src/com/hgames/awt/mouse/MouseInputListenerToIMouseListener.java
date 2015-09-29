package com.hgames.awt.mouse;

import java.awt.event.MouseEvent;

import javax.swing.event.MouseInputListener;

import squidpony.squidgrid.gui.SquidPanel;

import com.hgames.shared.mouse.IMouseListener;

/**
 * @author Clément Hurlin
 */
public class MouseInputListenerToIMouseListener implements MouseInputListener {

	protected final SquidPanel panel;

	protected final IMouseListener delegate;

	/**
	 * @param panel
	 *            The panel attached to.
	 * @param delegate
	 *            The instance delegated to.
	 */
	public MouseInputListenerToIMouseListener(SquidPanel panel, IMouseListener delegate) {
		this.panel = panel;
		this.delegate = delegate;
	}

	@Override
	public void mouseDragged(MouseEvent e) {
		/* Nothing done for now */
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		delegate.hovered(xtranslate(e), ytranslate(e));
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		delegate.clicked(xtranslate(e), ytranslate(e));
	}

	@Override
	public void mousePressed(MouseEvent e) {
		/* Nothing done for now */
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		/* Nothing done for now */
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		/* Nothing done for now */
	}

	@Override
	public void mouseExited(MouseEvent e) {
		/* Nothing done for now */
	}

	protected int getCellWidth() {
		return panel.cellWidth();
	}

	protected int getCellHeight() {
		return panel.cellHeight();
	}

	protected int ytranslate(MouseEvent e) {
		return e.getY() / getCellHeight();
	}

	protected int xtranslate(MouseEvent e) {
		return e.getX() / getCellWidth();
	}

}
