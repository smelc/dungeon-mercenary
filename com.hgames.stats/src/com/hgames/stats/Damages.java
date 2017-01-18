package com.hgames.stats;

import static java.lang.String.format;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.LightningSolver;
import com.hgames.shared.color.IColor;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeaponDamage;
import com.hgames.shared.item.Weapons;

/**
 * @author smelC
 */
public class Damages {

	private static final int MAX_LEVEL = 10;

	public static void main(String[] args) {
		final List<DataFile> datas = new ArrayList<>();
		for (SpellKind sk : SpellKind.values()) {
			switch (sk) {
			case BLOOD_LUST:
			case FORCE:
			case HEALTH:
			case PARALYSIS:
			case PROTECTION:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
				continue;
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case POISON:
			case QUIETUS:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				final SpellDataProvider dprov = new SpellDataProvider(sk);
				final DataFile d = generateData("instadamages", sk.name() + ".dat", dprov);
				datas.add(d);
				continue;
			}
			throw Utils.newUnmatchedISE(sk);
		}
		for (IWeapon weapon : Weapons.ALL_WIELDABLE_WEAPONS) {
			final WeaponDataProvider wprov = new WeaponDataProvider(weapon);
			final DataFile d = generateData("instadamages", weapon.getWeaponKind().name() + ".dat", wprov);
			datas.add(d);
		}
		generateGnuplotScript("instadamages", datas, "Damages of a single spell casting/weapon blow", true);
	}

	private static void generateGnuplotScript(String folder, List<DataFile> datas, String title,
			boolean compile) {
		final StringBuilder result = new StringBuilder();
		final String filename = "script.gpi";
		final String script = folder + System.getProperty("file.separator") + filename;

		final String EOL = System.getProperty("line.separator");

		result.append("load '/home/churlin/gnuplot-colorbrewer/qualitative/Dark2.plt'" + EOL);
		result.append("set terminal pngcairo size 1920, 1080" + EOL);
		result.append(format("set output \"%s.png\"%n", folder));
		result.append(format("set title \"%s\"%n", title));
		result.append(EOL);
		result.append("set xlabel \"Level\"" + EOL);
		result.append("set xtics nomirror rotate by -90" + EOL);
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

	private static DataFile generateData(String folder, String filename, DataProvider dprov) {
		final StringBuilder result = new StringBuilder();
		boolean alwaysZero = true;
		for (int i = 0; i < MAX_LEVEL; i++) {
			final Integer damages = dprov.getDamages(i);
			if (damages != 0)
				alwaysZero = false;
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

		public IColor getColor();

	}

	/**
	 * @author smelC
	 */
	private static class SpellDataProvider implements DataProvider {

		private final SpellKind sk;

		protected SpellDataProvider(SpellKind sk) {
			this.sk = sk;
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
			case FORCE:
			case HEALTH:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return SpellKind.getDamages(sk, level);
			case LIGHTNING:
				final IWeaponDamage iwd = LightningSolver.getLightningDamages(level);
				return (iwd.getMin() + iwd.getMax()) / 2;
			}
			throw Utils.newUnmatchedISE(sk);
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

		private final IWeapon weapon;

		protected WeaponDataProvider(IWeapon weapon) {
			this.weapon = weapon;
		}

		@Override
		public String getTitle() {
			return weapon.getWeaponKind().name().toLowerCase();
		}

		@Override
		public int getDamages(int level) {
			return level + (weapon.getMinDamage() + weapon.getMaxDamage()) / 2;
		}

		@Override
		public IColor getColor() {
			// final RunicKind[] rks = RunicKind.values();
			// return rks[weapon.getWeaponKind().ordinal()].getColor();
			return new IColor.Impl(0, 0, 0);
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
