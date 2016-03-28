package com.hgames.shared.panel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of color
 */
public abstract class SkeletalMenu<T> {

	/**
	 * The margin, in number of pixels, in-between buttons. Do not set a
	 * negative value. If set to {@code 0}, {@code this} will layout like:
	 * 
	 * <pre>
	 *    button1
	 * longer button
	 *    button2
	 * </pre>
	 * 
	 * If set to (let's say) {@code 16}, {@code this} will layout like:
	 * 
	 * <pre>
	 *    button1
	 *    
	 * longer button
	 * 
	 *    button2
	 * </pre>
	 */
	public int interButtonMargin;

	/**
	 * The margin to show around each button, in number of pixels. Do not set a
	 * negative value.
	 */
	public int buttonMargin;

	/**
	 * The color to use to paint the background of the inside of buttons, or
	 * {@code null} to disable painting.
	 */
	public /* @Nullable */ T insideButtonBGColor;

	/**
	 * The color for the margin around buttons, or {@code null} to disable
	 * painting.
	 */
	public /* @Nullable */ T buttonsMarginColor;

	/**
	 * The color to use to highlight shortcuts of buttons. Or {@code null} to
	 * disable shortcuts.
	 */
	public /* @Nullable */ T shortcutCharacterColor;

	/**
	 * Indexes of buttons that should not receive a shortcut, neither click
	 * events. Ignored if {@link #shortcutCharacterColor} is {@code null}.
	 */
	public /* @Nullable */ Set<Integer> doNotBind;

	/**
	 * If non-{@code null}, {@code this} will avoid characters in this set to
	 * bind keyboard presses to buttons. Note that this class already rules out
	 * characters that aren't {@link Character#isLetter(char)}, so you don't
	 * need it to fill this set with characters such as '#', '/', etc; but you
	 * need to put 'é', 'à', etc. if you want to rule out "complex" letters.
	 */
	public /* @Nullable */ Set<Character> unbindable;

	public float paddingWhenScrolling = 8;

	public float yMarginOffset = 0;

	/**
	 * The shortcuts to select the buttons. Keys are the shortcuts (always in
	 * lowercase) while values are indexes of actors. Or {@code null} if
	 * shortcuts are disabled.
	 * 
	 * <p>
	 * Initialized and filled in {@link #prepare()}.
	 * </p>
	 */
	protected /* @Nullable */ Map<Character, Integer> shortcuts;

	protected final List<IColoredString<T>> buttons;

	protected final /* @Nullable */ IMarkup<T> markup;

	protected SkeletalMenu(/* @Nullable */ IMarkup<T> markup) {
		this.buttons = new ArrayList<>();
		this.markup = markup;
	}

	/**
	 * @param ics
	 * @return The button's index
	 */
	public abstract int addButton(IColoredString<T> ics);

	/**
	 * Method to call before drawing this menu. It does the layout of all
	 * buttons {@link #addButton(IColoredString) added} so far.
	 */
	public abstract void prepare();

	/**
	 * @return The text of buttons added so far.
	 */
	public List<IColoredString<T>> getButtonsText() {
		return Collections.unmodifiableList(buttons);
	}

}
