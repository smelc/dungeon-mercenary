package com.hgames.core.dm.command;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.potion.PotionImpl;
import com.hgames.core.dm.item.ring.RingImpl;
import com.hgames.core.dm.item.ring.RingKind;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.messages.english.EnglishMessages;
import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public class CommandParser {

	/** The command entered */
	protected final String text;

	public CommandParser(String text) {
		this.text = text;
	}

	/**
	 * @return The built command or the explanation as to why {@link #text}
	 *         could not be parsed.
	 */
	public Sum<Command, String> parse() {
		if (text == null)
			return explanation("Command is null");
		if (text.startsWith("gimme "))
			return parseGimme(text.substring("gimme ".length()));
		return explanation("Command doesn't start with 'gimme ' (received '" + text + "')");
	}

	/**
	 * @param text
	 *            The part of the text after {@code "gimme "}.
	 */
	private Sum<Command, String> parseGimme(String text) {
		if (text.startsWith("ring of "))
			return parseRing(text.substring("ring of ".length()));
		else if (text.startsWith("runic of "))
			return parseRunic_(text.substring("runic of ".length()));
		else if (text.startsWith("spell of "))
			return parseSpell(text.substring("spell of ".length()));
		else if (text.startsWith("potion of "))
			return parsePotion(text.substring("potion of ".length()));

		return explanation("expecting 'ring of' or 'runic of' or 'spell of' or 'potion of' after 'gimme '");
	}

	/**
	 * @param tail
	 *            The text after 'gimme ring of '
	 */
	private Sum<Command, String> parseRing(String tail) {
		final EnglishMessages emsgs = new EnglishMessages();
		final GenericBoostedItemParser<RingKind> parser = new GenericBoostedItemParser<RingKind>(
				RingKind.values()) {
			@Override
			protected String presentKind(RingKind k) {
				return emsgs.en_presentRingKind(k);
			}

			@Override
			protected Item buildItem(RingKind k, int boost) {
				return new RingImpl(k, boost, false);
			}
		};
		return useParser(parser, tail);
	}

	/**
	 * @param tail
	 *            The text after 'gimme runic of '
	 */
	private Sum<Command, String> parseRunic_(String tail) {
		final EnglishMessages emsgs = new EnglishMessages();
		final GenericBoostedItemParser<RunicKind> parser = new GenericBoostedItemParser<RunicKind>(
				RunicKind.values()) {
			@Override
			protected String presentKind(RunicKind k) {
				return emsgs.presentRunicKind(k);
			}

			@Override
			protected Item buildItem(RunicKind k, int boost) {
				return new IRunic.Impl(boost, k);
			}
		};
		return useParser(parser, tail);
	}

	/**
	 * @param tail
	 *            The text after 'gimme spell of '
	 */
	private Sum<Command, String> parseSpell(String tail) {
		final EnglishMessages emsgs = new EnglishMessages();
		final GenericBoostedItemParser<SpellKind> parser = new GenericBoostedItemParser<SpellKind>(
				SpellKind.values()) {
			@Override
			protected String presentKind(SpellKind k) {
				return emsgs.presentSpellKind(k);
			}

			@Override
			protected Item buildItem(SpellKind k, int boost) {
				return new SpellImpl(boost, k, false);
			}
		};
		return useParser(parser, tail);
	}

	private <K> Sum<Command, String> useParser(GenericBoostedItemParser<K> parser, String tail) {
		final Sum<Item, String> parsed = parser.parse(tail);
		if (parsed.isLeft())
			return newGimmeCommand(parsed.getLeft());
		else
			return explanation(parsed.getRight());
	}

	/**
	 * @param tail
	 *            The text after 'gimme potion of '
	 */
	private Sum<Command, String> parsePotion(String tail) {
		final EnglishMessages emsgs = new EnglishMessages();
		for (PotionKind k : PotionKind.values()) {
			if (tail.startsWith(emsgs.en_presentPotionKind(k)))
				return newGimmeCommand(new PotionImpl(k));
		}
		final StringBuilder expl = new StringBuilder(
				"In command: unrecognized potion kind: " + tail + ". Recognized potion kinds:");
		for (PotionKind k : PotionKind.values())
			expl.append(" " + emsgs.en_presentPotionKind(k));

		return Sum.<Command, String> createRight(expl.toString());
	}

	private Sum<Command, String> newGimmeCommand(/* @Nullable */ Item item) {
		return Sum.<Command, String> createLeft(new GimmeCommand(text, item));
	}

	static /* @Nullable */ Sum<IRunics, String> parseRunics(String tail) {
		if (tail == null || tail.isEmpty())
			/* It's okay */
			return null;
		IRunics result = null;
		final List<String> split = splitAccordingToSpaces(tail);
		if (split.isEmpty())
			/* It's okay */
			return null;
		for (String inSplit : split) {
			final Sum<IRunic, String> atom = parseRunic(inSplit);
			if (atom.isRight())
				return Sum.<IRunics, String> createRight(atom.getRight());
			else {
				final IRunic left = atom.getLeft();
				if (result == null)
					result = new IRunics.Impl(left);
				else
					result = result.addToKind(left.getRunicKind(), left.getLevel());
			}
		}
		return result == null ? null : Sum.<IRunics, String> createLeft(result);
	}

	static Sum<IRunic, String> parseRunic(String string) {
		if (string.startsWith("+")) {
			if (string.length() == 1)
				return Sum.<IRunic, String> createRight("Expecting number after '+' in runic.");
			final String tail = string.substring(1, string.length());
			assert !tail.isEmpty();
			try {
				final int level = Integer.parseInt(tail);
				return Sum.<IRunic, String> createLeft(new IRunic.Impl(level, RunicKind.VANILLA));
			} catch (Exception __) {
				return Sum.<IRunic, String> createRight(
						"Expecting number after '+' in runic. Received: " + tail);
			}
		} else
			return Sum.<IRunic, String> createRight("Expecting runic to begin with '+'. Received: " + string);
	}

	private static Sum<Command, String> explanation(String text) {
		return Sum.<Command, String> createRight(text);
	}

	private static List<String> splitAccordingToSpaces(String text) {
		final List<String> result = new ArrayList<String>(2);
		int cur = 0;
		final int len = text.length();
		while (cur < len) {
			final int idx = text.indexOf(' ', cur);
			if (idx < 0)
				break;
			result.add(text.substring(cur, idx).trim());
		}
		if (result.isEmpty() && !text.isEmpty())
			result.add(text.trim());
		return result;
	}

}
