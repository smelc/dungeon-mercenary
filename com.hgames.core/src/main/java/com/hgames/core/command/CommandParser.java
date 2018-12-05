package com.hgames.core.command;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.RingImpl;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield.ShieldKind;
import com.hgames.core.item.shield.ShieldImpl;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.MKind;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public class CommandParser {

	protected final Foundry foundry;

	/** The command entered */
	protected final String text;

	protected final List<Parser> itemParsers;

	/** Parser for the :gimme command */
	protected final Parser gimmeParser;

	/** Parser for the :invoke command */
	protected final Parser invokeParser;

	/** Parser for the :rejuvenate command */
	protected final Parser rejuvenateParser;

	/** Parser for the :fall command, that makes you fall to the next level */
	protected final Parser fallParser;

	/** Parser for the :killall command, that kills all animates in the level */
	protected final Parser killAllParser;

	/** Parser for the :traps{hide,show} commands, that hides all traps */
	protected final Parser hideShowAllTrapsParser;

	/** Parser for the :rebuildlevel command, that kills all animates in the level */
	protected final Parser rebuildLevelParser;

	/** Parser for the :win command, that wins the current dungeon */
	protected final Parser winParser;

	public CommandParser(final Foundry foundry, final EnglishMessages emsgs, String text) {
		this.foundry = foundry;
		this.text = text;
		this.itemParsers = new ArrayList<Parser>();

		{
			final GenericBoostedItemParser<RingKind> parser = new GenericBoostedItemParser<RingKind>(RingKind.values(),
					true) {
				@Override
				protected String presentKind(RingKind k) {
					return emsgs.briefs.presentRingKind(k);
				}

				@Override
				protected Item buildItem(RingKind k, int boost) {
					return new RingImpl(k, boost, false);
				}
			};
			itemParsers.add(new BoostedItemParser<RingKind>(parser, "ring of"));
		}

		{
			final GenericBoostedItemParser<RunicKind> parser = new GenericBoostedItemParser<RunicKind>(
					RunicKind.values(), true) {
				@Override
				protected String presentKind(RunicKind k) {
					return emsgs.briefs.presentRunicKind(k);
				}

				@Override
				protected Item buildItem(RunicKind k, int boost) {
					return new IRunic.Impl(boost, k);
				}
			};
			itemParsers.add(new BoostedItemParser<RunicKind>(parser, "runic of"));
		}

		{
			final GenericBoostedItemParser<SpellKind> parser = new GenericBoostedItemParser<SpellKind>(
					SpellKind.values(), true) {
				@Override
				protected String presentKind(SpellKind k) {
					return emsgs.briefs.presentSpellKind(k);
				}

				@Override
				protected Item buildItem(SpellKind k, int boost) {
					return new SpellImpl(boost, k, false);
				}
			};
			itemParsers.add(new BoostedItemParser<SpellKind>(parser, "spell of"));
		}

		{
			final GenericBoostedItemParser<Potion> parser = new GenericBoostedItemParser<Potion>(Potion.values(),
					true) {
				@Override
				protected String presentKind(Potion k) {
					return emsgs.en_presentPotion(k);
				}

				@Override
				protected Item buildItem(Potion k, int boost) {
					return k;
				}
			};
			itemParsers.add(new BoostedItemParser<Potion>(parser, "potion of"));
		}

		{
			final GenericBoostedItemParser<WeaponKind> parser = new GenericBoostedItemParser<WeaponKind>(
					WeaponKind.values(), true) {
				@Override
				protected String presentKind(WeaponKind k) {
					return emsgs.briefs.presentWeaponKind(k);
				}

				@Override
				protected Item buildItem(WeaponKind k, int boost) {
					Weapon result = foundry.getWeapon(k, true);
					if (result == null)
						return result;
					if (0 < boost)
						result = result.addToRunicKindLevel(RunicKind.VANILLA, boost);
					return result;
				}
			};
			itemParsers.add(new BoostedItemParser<WeaponKind>(parser, "weapon"));
		}

		{
			final GenericBoostedItemParser<ArmorKind> parser = new GenericBoostedItemParser<ArmorKind>(
					ArmorKind.values(), true) {
				@Override
				protected String presentKind(ArmorKind k) {
					return emsgs.en_presentArmorKind(k);
				}

				@Override
				protected Item buildItem(ArmorKind k, int boost) {
					ItemWithRunics result = foundry.getArmor(k, true);
					if (0 < boost)
						result = result.addToRunicKindLevel(RunicKind.VANILLA, boost);
					return result;
				}
			};
			itemParsers.add(new BoostedItemParser<ArmorKind>(parser, "armor"));
		}

		{
			final GenericBoostedItemParser<ShieldKind> parser = new GenericBoostedItemParser<ShieldKind>(
					ShieldKind.values(), true) {
				@Override
				protected String presentKind(ShieldKind k) {
					return emsgs.briefs.presentShieldKind(k);
				}

				@Override
				protected Item buildItem(ShieldKind k, int boost) {
					ItemWithRunics result = new ShieldImpl(k, null, false);
					if (0 < boost)
						result = result.addToRunicKindLevel(RunicKind.VANILLA, boost);
					return result;
				}
			};
			itemParsers.add(new BoostedItemParser<ShieldKind>(parser, "shield"));
		}

		{
			final GenericBoostedItemParser<BombKind> parser = new GenericBoostedItemParser<BombKind>(BombKind.values(),
					false) {
				@Override
				protected String presentKind(BombKind k) {
					return emsgs.briefs.presentBombKind(k);
				}

				@Override
				protected Item buildItem(BombKind k, int boost) {
					return Bomb.Impl.unplantedBomb(k);
				}
			};
			itemParsers.add(new BoostedItemParser<BombKind>(parser, "bomb of"));
		}

		this.gimmeParser = new DisjunctiveParser(null, "gimme", itemParsers) {
			@Override
			public String getHelp() {
				return "obtain an item";
			}
		};

		this.invokeParser = new Parser() {

			private final PriorityCell<MKind> longestMatch = PriorityCell.createEmpty();

			@Override
			public Sum<Command, String> parseSuffix(String full, String tail) {
				longestMatch.clear();
				for (MKind mk : MKind.values()) {
					match(tail, mk);
				}
				final MKind match = longestMatch.get();
				longestMatch.clear();
				if (match == null) {
					/* Failure */
					final StringBuilder msg = new StringBuilder(MKind.values().length * 16);
					msg.append("Unrecognized monster kind: " + tail + ". Recognized monster kinds are:");
					for (MKind mk : MKind.values()) {
						if (mk == MKind.PLAYER)
							continue;
						final String presented = presentMonsterKindInInvoke(emsgs, mk);
						/* (EOL) */
						msg.append("\n  " + presented);
					}
					return explanation(msg.toString());
				} else {
					final String presented = presentMonsterKindInInvoke(emsgs, match);
					final String rest = tail.substring(presented.length());
					final boolean ally = rest.contains(" ally");
					final boolean group = rest.contains(" group");
					final boolean hord = rest.contains(" hord");
					final int howMany = hord ? 6 : group ? 3 : 1;
					return Sum.<Command, String>createLeft(
							new InvokeCommand(true, full, match, ally, howMany));
				}
			}

			@Override
			public String getDiscriminatingPrefix() {
				return "invoke";
			}

			@Override
			public String getHelp() {
				return "invoke a monster, enemy or ally";
			}

			@Override
			public boolean parsesSuffix() {
				return true;
			}

			private void match(String txt, MKind mk) {
				if (mk == MKind.PLAYER)
					return;
				final String presented = presentMonsterKindInInvoke(emsgs, mk);
				final boolean match = txt.startsWith(presented);
				if (match)
					longestMatch.union(mk, Integer.MAX_VALUE - presented.length());
			}

			@Override
			public List<String> getCompletions() {
				final List<String> result = new ArrayList<String>();
				for (MKind mkind : MKind.values()) {
					if (mkind != MKind.PLAYER)
						result.add(presentMonsterKindInInvoke(emsgs, mkind));
				}
				return result;
			}
		};

		this.rejuvenateParser = new KeywordParser("rejuvenate", "remove cooldowns (spells + dash)") {
			@Override
			public Sum<Command, String> parseSuffix(String full, String tail) {
				return Sum.<Command, String>createLeft(new RejuvenateCommand(full));
			}
		};
		this.fallParser = new KeywordParser("fall", "fall to the next level") {
			@Override
			public Sum<Command, String> parseSuffix(String full, String tail) {
				return Sum.<Command, String>createLeft(new FallCommand(full));
			}
		};
		this.killAllParser = new KeywordParser("killall", "kill all enemies in the level") {
			@Override
			public Sum<Command, String> parseSuffix(String full, String tail) {
				return Sum.<Command, String>createLeft(new KillAllCommand(full));
			}
		};
		{
			final List<Parser> traps = Lists.newArrayListWithExpectedSize(2);
			traps.add(new KeywordParser("hide", "hide all traps in the level") {
			@Override
			public Sum<Command, String> parseSuffix(String full, String tail) {
				return Sum.<Command, String>createLeft(new HideShowAllTrapsCommand(full, true));
			}});
			traps.add(new KeywordParser("show", "show all traps in the level") {
			@Override
			public Sum<Command, String> parseSuffix(String full, String tail) {
				return Sum.<Command, String>createLeft(new HideShowAllTrapsCommand(full, false));
			}});
			this.hideShowAllTrapsParser = new DisjunctiveParser(null, "traps", traps);
		}
		this.rebuildLevelParser = new KeywordParser("rebuildlevel", "rebuild the current level") {
			@Override
			public Sum<Command, String> parseSuffix(String full, String tail) {
				return Sum.<Command, String>createLeft(new RebuildLevelCommand(full));
			}
		};
		this.winParser = new KeywordParser("win", "win the current dungeon") {
			@Override
			public Sum<Command, String> parseSuffix(String full, String tail) {
				return Sum.<Command, String>createLeft(new WinCommand(full));
			}
		};
	}

	/**
	 * @return The built command or the explanation as to why {@link #text} could
	 *         not be parsed.
	 */
	public Sum<Command, String> parse() {
		if (text == null)
			return explanation("Command is null");
		if (text.isEmpty())
			return explanation("Command is empty");
		final Parser topLevel = new DisjunctiveParser(null, "", getParsers());
		return topLevel.parseSuffix(text, text);
	}

	public List<Parser> getParsers() {
		final List<Parser> result = new ArrayList<Parser>();
		result.add(gimmeParser);
		result.add(invokeParser);
		result.add(rejuvenateParser);
		result.add(fallParser);
		result.add(killAllParser);
		result.add(hideShowAllTrapsParser);
		result.add(rebuildLevelParser);
		result.add(winParser);
		return result;
	}

	protected String getText() {
		return text;
	}

	public static String presentMonsterKindInInvoke(EnglishMessages msgs, MKind mk) {
		return msgs.briefs.presentMonsterKind(mk);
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
				return Sum.<IRunics, String>createRight(atom.getRight());
			else {
				final IRunic left = atom.getLeft();
				if (result == null)
					result = new IRunics.Impl(left);
				else
					result = result.addToKind(left.getRunicKind(), left.getLevel());
			}
		}
		return result == null ? null : Sum.<IRunics, String>createLeft(result);
	}

	static Sum<IRunic, String> parseRunic(String string) {
		if (string.startsWith("+")) {
			if (string.length() == 1)
				return Sum.<IRunic, String>createRight("Expecting number after '+' in runic.");
			final String tail = string.substring(1, string.length());
			assert !tail.isEmpty();
			try {
				final int level = Integer.parseInt(tail);
				return Sum.<IRunic, String>createLeft(new IRunic.Impl(level, RunicKind.VANILLA));
			} catch (Exception __) {
				return Sum.<IRunic, String>createRight("Expecting number after '+' in runic. Received: " + tail);
			}
		} else
			return Sum.<IRunic, String>createRight("Expecting runic to begin with '+'. Received: " + string);
	}

	static Sum<Command, String> explanation(String text) {
		return Sum.<Command, String>createRight(text);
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
			cur = idx + 1;
		}
		if (result.isEmpty() && !text.isEmpty())
			result.add(text.trim());
		return result;
	}

}
