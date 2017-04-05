package com.hgames.stats;

import static java.lang.String.format;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.LightningSolver;
import com.hgames.core.dm.attack.force.ForceSolver;
import com.hgames.core.dm.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.dm.dungeonmercenary.DMMonsterGenerator;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.item.weapon.IWeaponDamage;
import com.hgames.core.dm.item.weapon.Weapons;
import com.hgames.core.dm.level.LevelGenerator;
import com.hgames.core.dm.monster.Monsters.MonstersFactory;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class Damages {

	private static final int MAX_LEVEL = 13;

	/**
	 * The time to consider when computing damages. Give 1 for damages at a
	 * given point in time.
	 */
	private static final int DURATION = 1024;

	private static final Boolean DO_SPELLS = Boolean.TRUE;
	private static final Boolean DO_WEAPONS = Boolean.FALSE;

	public static void main(String[] args) {
		final List<DataFile> datas = new ArrayList<>();
		final String folder = "damages";
		if (DO_SPELLS) {
			final Map<Integer, Collection<IAnimate>> monstersAtDepth = new HashMap<Integer, Collection<IAnimate>>();
			boolean doneSlaying = false;
			for (SpellKind sk : SpellKind.values()) {
				switch (sk) {
				case BLOOD_LUST:
				case HEALTH:
				case RAISE_SKELETON:
				case SLOWNESS:
				case TELEPORTATION:
					continue;
				case DRAGON_BREATH:
					/* Like firebolt */
					continue;
				case FIREBOLT:
					doSpell(folder, sk, datas, monstersAtDepth);
					continue;
				case DRAGON_SLAYING:
				case ORC_N_GOBS_N_TROLLS_SLAYING:
				case UNDEAD_SLAYING:
					if (!doneSlaying) {
						doneSlaying = true;
						doSpell(folder, sk, datas, monstersAtDepth);
					}
					continue;
				case PROTECTION:
				case FORCE:
				case LIGHTNING:
				case PARALYSIS:
				case POISON:
				case QUIETUS:
				case VAMPIRISM:
					doSpell(folder, sk, datas, monstersAtDepth);
					continue;
				}
				throw Utils.newUnmatchedISE(sk);
			}
		}
		if (DO_WEAPONS) {
			for (Weapon weapon : Weapons.ALL_WIELDABLE_WEAPONS) {
				final WeaponDataProvider wprov = new WeaponDataProvider(weapon);
				final DataFile d = generateData(folder, weapon.getWeaponKind().name() + ".dat", wprov);
				datas.add(d);
			}
		}
		String title;
		if (DURATION == 1) {
			title = "Damages of ";
			if (DO_SPELLS)
				title += "a single spell casting";
			if (DO_WEAPONS) {
				if (DO_SPELLS)
					title += "/";
				title += "weapon blow";
			}
		} else {
			title = "Damages of ";
			if (DO_SPELLS)
				title += "spell casting";
			if (DO_WEAPONS) {
				if (DO_SPELLS)
					title += "/";
				title += "weapon blows";
			}
			title += " smoothed over " + DURATION + " turns";
		}

		generateGnuplotScript(folder, datas, title, true);
	}

	private static void generateGnuplotScript(String folder, List<DataFile> datas, String title,
			boolean compile) {
		final StringBuilder result = new StringBuilder();
		final String filename = "script.gpi";
		final String script = folder + System.getProperty("file.separator") + filename;

		final String EOL = System.getProperty("line.separator");

		result.append("load '~/gnuplot-colorbrewer/qualitative/Dark2.plt'" + EOL);
		result.append("set terminal pngcairo size 1920, 1080" + EOL);
		result.append(format("set output \"%s.png\"%n", folder));
		result.append(format("set title \"%s\"%n", title));
		result.append(EOL);
		result.append("set xlabel \"Level\"" + EOL);
		result.append("set grid xtics lt 0" + EOL);
		result.append(EOL);
		result.append("set ylabel \"Damages\"" + EOL);
		result.append("set ytics nomirror" + EOL);
		result.append("set grid ytics lt 0" + EOL);
		result.append(EOL);
		final Iterator<DataFile> it = datas.iterator();
		int roll = 0;
		while (it.hasNext()) {
			if (roll == 0)
				result.append("plot ");
			final DataFile next = it.next();
			result.append("\"" + next.filename + "\"");
			result.append(" using 2:xticlabels(1)");
			result.append(" title \"" + next.title.toLowerCase() + "\"");
			result.append(" lc rgb \"#");
			result.append(toHex(next.color.getRed()));
			result.append(toHex(next.color.getGreen()));
			result.append(toHex(next.color.getBlue()));
			result.append("\"");
			result.append(" with linespoints");
			if (it.hasNext())
				result.append(", \\" + EOL);
			roll++;
		}

		writeFile(script, result.toString());

		if (compile) {
			final List<String> args = new ArrayList<>(2);
			args.add("gnuplot");
			args.add(filename);
			try {
				new ProcessBuilder(args).directory(new File(folder)).inheritIO().start();
				System.out.println(args.get(0) + " " + args.get(1));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	private static String toHex(int c) {
		return c == 0 ? "00" : Integer.toHexString(c);
	}

	private static void doSpell(String folder, SpellKind sk, List<DataFile> datas,
			Map<Integer, Collection<IAnimate>> monstersAtDepth) {
		final SpellDataProvider dprov = new SpellDataProvider(sk, monstersAtDepth);
		final DataFile d = generateData(folder, sk.name() + ".dat", dprov);
		datas.add(d);
	}

	private static DataFile generateData(String folder, String filename, DataProvider dprov) {
		final StringBuilder result = new StringBuilder();
		boolean alwaysZero = true;
		for (int i = 1; i < MAX_LEVEL; i++) {
			final Integer insta = dprov.getDamages(i);
			if (insta != 0)
				alwaysZero = false;
			final int frequency = dprov.getCooldown(i);
			final int damages;
			if (DURATION == 1)
				damages = insta;
			else {
				final float damageOverTime = (DURATION / frequency) * insta;
				damages = Math.round(damageOverTime);
			}
			result.append(String.format("%d %d", i, damages));
			if (i < MAX_LEVEL - 1)
				result.append(String.format("%n"));
		}
		if (alwaysZero) {
			System.err.println("Damages of " + dprov.getTitle() + " are always 0. This is weird.");
		}
		final String content = result.toString();
		final File ffolder = new File(folder);
		if (!ffolder.exists())
			ffolder.mkdir();
		final String path = folder + System.getProperty("file.separator") + filename;
		writeFile(path, content);
		final DataFile d = new DataFile(filename, dprov.getTitle(), dprov.getColor());
		return d;
	}

	private static void writeFile(String filename, String content) {
		final File file = new File(filename);
		try (OutputStream os = new BufferedOutputStream(new FileOutputStream(file))) {
			os.write(content.getBytes());
			System.out.println("Written " + filename);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * @author smelC
	 */
	private interface DataProvider {

		public String getTitle();

		public int getDamages(int level);

		public int getCooldown(int level);

		public IColor getColor();

	}

	/**
	 * @author smelC
	 */
	private static class SpellDataProvider implements DataProvider {

		private final SpellKind sk;
		private final Map<Integer, Collection<IAnimate>> monstersAtDepth;

		protected SpellDataProvider(SpellKind sk, Map<Integer, Collection<IAnimate>> monstersAtDepth) {
			this.sk = sk;
			this.monstersAtDepth = monstersAtDepth;
		}

		@Override
		public String getTitle() {
			return sk.name().toLowerCase();
		}

		@Override
		public int getDamages(int level) {
			switch (sk) {
			case BLOOD_LUST:
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case HEALTH:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case POISON:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return SpellKind.getDamages(sk, level);
			case PROTECTION:
				return SpellKind.getProtectionAmount(level);
			case FORCE:
				return IRunic.Util.forceFlyingDamages(ForceSolver.getForceFlyingDistance(level));
			case LIGHTNING:
				final IWeaponDamage iwd = LightningSolver.getLightningDamages(level);
				return (iwd.getMin() + iwd.getMax()) / 2;
			case PARALYSIS:
			case QUIETUS:
				if (level == 0)
					/*
					 * Because MonsterGenerator of the first level is special,
					 * the code below is wrong.
					 */
					return 5;
				final RNG stable = new RNG();
				final Collection<IAnimate> monsters;
				final int depth = level + 1;
				if (monstersAtDepth.containsKey(depth))
					monsters = monstersAtDepth.get(depth);
				else {
					final LevelGenerator lg = new DMLevelGenerator(null, stable);
					final DMMonsterGenerator dmm = new DMMonsterGenerator(new MonstersFactory(), depth);
					monsters = dmm.getMonsters(new RNG(), lg.getNumberOfMonsters(depth));
					monstersAtDepth.put(depth, monsters);
					int nb = monsters.size();
					if (nb == 0) {
						System.err.println("Seeing an empty list of monsters at depth " + depth + ". Weird.");
						return 0;
					}
				}
				int sum = 0;
				for (IAnimate monster : monsters)
					sum += monster.getFullHealth();
				return sum / monsters.size();
			}
			throw Utils.newUnmatchedISE(sk);
		}

		@Override
		public int getCooldown(int level) {
			final Spell spell = new SpellImpl(level, sk, false);
			return spell.getFormalCooldown();
		}

		@Override
		public IColor getColor() {
			return sk.getIColor();
		}

	}

	/**
	 * @author smelC
	 */
	private static class WeaponDataProvider implements DataProvider {

		private final Weapon weapon;

		protected WeaponDataProvider(Weapon weapon) {
			this.weapon = weapon;
		}

		@Override
		public String getTitle() {
			return weapon.getWeaponKind().name().toLowerCase();
		}

		@Override
		public int getDamages(int level) {
			return level + (weapon.getMinDamage(0) + weapon.getMaxDamage(0)) / 2;
		}

		@Override
		public int getCooldown(int level) {
			/* Not giving 1, to account for hit probability */
			return 4;
		}

		@Override
		public IColor getColor() {
			// final RunicKind[] rks = RunicKind.values();
			// return rks[weapon.getWeaponKind().ordinal()].getColor();
			return new ImmutableIColor(0, 0, 0);
		}

	}

	/**
	 * @author smelC
	 */
	private static class DataFile {

		/** It's not the path, really just the filename */
		private final String filename;
		private final String title;
		private final IColor color;

		protected DataFile(String file, String title, IColor color) {
			this.filename = file;
			this.title = title;
			this.color = color;
		}

	}
}
