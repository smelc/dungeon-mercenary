package com.hgames.core.dm.command;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.item.armor.Armor.ArmorKind;
import com.hgames.core.dm.item.armor.ArmorImpl;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.potion.PotionImpl;
import com.hgames.core.dm.item.ring.RingImpl;
import com.hgames.core.dm.item.ring.RingKind;
import com.hgames.core.dm.item.shield.Shield.ShieldKind;
import com.hgames.core.dm.item.shield.ShieldImpl;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.item.weapon.Weapon.WeaponKind;
import com.hgames.core.dm.item.weapon.Weapons;
import com.hgames.core.dm.messages.english.EnglishMessages;
import com.hgames.lib.Strings;
import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public class CommandParser {

	/** The command entered */
	protected final String text;

	protected final List<SubParser> itemParsers;

	public CommandParser(String text) {
		this.text = text;
		this.itemParsers = new ArrayList<SubParser>();

		final EnglishMessages emsgs = new EnglishMessages();
		{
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
			itemParsers.add(new SubParserImpl<RingKind>(parser, "ring of"));
		}

		{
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
			itemParsers.add(new SubParserImpl<RunicKind>(parser, "runic of"));
		}

		{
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
			itemParsers.add(new SubParserImpl<SpellKind>(parser, "spell of"));
		}

		{
			final GenericBoostedItemParser<PotionKind> parser = new GenericBoostedItemParser<PotionKind>(
					PotionKind.values()) {
				@Override
				protected String presentKind(PotionKind k) {
					return emsgs.en_presentPotionKind(k);
				}

				@Override
				protected Item buildItem(PotionKind k, int boost) {
					return new PotionImpl(k);
				}
			};
			itemParsers.add(new SubParserImpl<PotionKind>(parser, "potion of"));
		}

		{
			final GenericBoostedItemParser<WeaponKind> parser = new GenericBoostedItemParser<WeaponKind>(
					WeaponKind.values()) {
				@Override
				protected String presentKind(WeaponKind k) {
					return emsgs.en_presentWeaponKind(k);
				}

				@Override
				protected Item buildItem(WeaponKind k, int boost) {
					Weapon result = Weapons.getFreshClone(k);
					if (result == null)
						return result;
					if (0 < boost)
						result = result.addToRunicKindLevel(RunicKind.VANILLA, boost);
					return result;
				}
			};
			itemParsers.add(new SubParserImpl<WeaponKind>(parser, "weapon"));
		}

		{
			final GenericBoostedItemParser<ArmorKind> parser = new GenericBoostedItemParser<ArmorKind>(
					ArmorKind.values()) {
				@Override
				protected String presentKind(ArmorKind k) {
					return emsgs.en_presentArmorKind(k);
				}

				@Override
				protected Item buildItem(ArmorKind k, int boost) {
					ItemWithRunics result = new ArmorImpl(k, null, false);
					if (0 < boost)
						result = result.addToRunicKindLevel(RunicKind.VANILLA, boost);
					return result;
				}
			};
			itemParsers.add(new SubParserImpl<ArmorKind>(parser, "armor"));
		}

		{
			final GenericBoostedItemParser<ShieldKind> parser = new GenericBoostedItemParser<ShieldKind>(
					ShieldKind.values()) {
				@Override
				protected String presentKind(ShieldKind k) {
					return emsgs.en_presentShieldKind(k);
				}

				@Override
				protected Item buildItem(ShieldKind k, int boost) {
					ItemWithRunics result = new ShieldImpl(k, null, false);
					if (0 < boost)
						result = result.addToRunicKindLevel(RunicKind.VANILLA, boost);
					return result;
				}
			};
			itemParsers.add(new SubParserImpl<ShieldKind>(parser, "shield"));
		}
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

	protected String getText() {
		return text;
	}

	/**
	 * @param text
	 *            The part of the text after {@code "gimme "}.
	 */
	private Sum<Command, String> parseGimme(String text) {
		for (SubParser itemParser : itemParsers) {
			final String prefix = itemParser.getDiscriminatingPrefix() + " ";
			if (text.startsWith(prefix))
				return itemParser.parseSuffix(text, text.substring(prefix.length()));
		}
		final List<String> prefixes = new ArrayList<String>();
		for (SubParser itemParser : itemParsers)
			prefixes.add("'" + itemParser.getDiscriminatingPrefix() + "'");
		return explanation("Expecting " + Strings.join(prefixes, " or ") + " after 'gimme '");
	}

	static <K> Sum<Command, String> useParser(GenericBoostedItemParser<K> parser, String full, String tail) {
		final Sum<Item, String> parsed = parser.parse(tail);
		if (parsed.isLeft()) {
			final Item item = parsed.getLeft();
			return item == null ? explanation("requested item cannot be obtained")
					: newGimmeCommand(full, item);
		} else
			return explanation(parsed.getRight());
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

	private static Sum<Command, String> newGimmeCommand(String full, /* @Nullable */ Item item) {
		return Sum.<Command, String> createLeft(new GimmeCommand(full, item));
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
