package com.hgames.core.color;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.IFGColorProvider.FGColorProviderKind;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.IGame.ColorFilterKind;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Chest;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.level.colors.ILevelColors.Layer;
import com.hgames.core.level.colors.IPixelsTheme;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;

import squidpony.IColorCenter;
import squidpony.IFilter;
import squidpony.panel.IColoredString;
import squidpony.squidmath.IRNG;

/**
 * The color center to depend on.
 * 
 * @author smelC
 * 
 * @param <T>
 */
public interface HColorCenter<T> extends IColorCenter<T> {

	/**
	 * @param c
	 * @return The color corresponding to {@code c}.
	 */
	public T get(IColor c);

	/**
	 * @param c
	 * @param alpha
	 * @return The color corresponding to {@code c}, with its alpha component
	 *         overriden.
	 */
	public T get(IColor c, int alpha);

	/**
	 * @param t
	 * @return The color corresponding to {@code t}.
	 */
	public IColor toIColor(T t);

	/**
	 * Prefer {@link #toIColor(Object)}.
	 * 
	 * @param o
	 * @return The color corresponding to {@code o}.
	 */
	public IColor unsafeToIColor(Object o);

	/**
	 * @param base
	 * @param amount
	 *            A float in-between -1 and 1.
	 * @param changeAlpha
	 * @return {@code base} translated by {@code amount}.
	 */
	public T add(T base, float amount, boolean changeAlpha);

	public static enum Component {
		RED, GREEN, BLUE, ALPHA
	}

	public T set(T base, Component c, float f);

	/**
	 * Sets {@Code color} in {@code mutated}.
	 *
	 * @param color
	 * @param mutated
	 */
	public void pourInto(IColor color, T mutated);

	/** @return The float component in libgdx's terms of {@code color} */
	public float get(IColor color, Component c);

	public IColoredString<T> add(IColoredString<T> base, float amount, boolean changeAlpha);

	public T mean(T t1, T t2);

	public IColoredString<T> translate(IColoredString<? extends IColor> cs);

	/**
	 * {@link #translate(IColoredString)}'s lifting.
	 * 
	 * @param css
	 * @return {@code css} translated
	 */
	public List<IColoredString<T>> translate(Collection<? extends IColoredString<? extends IColor>> css);

	/** @return A fresh copy of {@code t} */
	public T cpy(T t);

	List<T> copyOf(/* @Nullable */ List<? extends IColor> list);

	public T getFGColor(/* @Nullable */IFGColorProvider icp);

	/**
	 * @return The level colors, or {@code null} if not yet initialized.
	 */
	public/* @Nullable */ILevelColors<T> getLevelColors();

	public /* @Nullable */ IPixelsTheme getPixelsTheme();

	public List<T> getTelepathyLights();

	/**
	 * @return The color to paint the inside of buttons in {@code ButtonsPanel} and
	 *         friends.
	 */
	public T getButtonsInside();

	/**
	 * @return The color to paint the margin of buttons in {@code ButtonsPanel} and
	 *         friends.
	 */
	public T getButtonsMargin();

	public T getInGameMenusDefaultTextColor();

	public T getDisabledButtonColor();

	public T getDefaultBackgroundColor();

	public T getFocusColor();

	public T getInventoryBorderColor();

	public T getInventoryBackgroundColor();

	public T getActionPanelBorderColor();

	public T getActionPanelBackgroundColor();

	public T getPanelWarningBorderColor();

	public T getThrowEndColor();

	public T getThrowEffectAreaColor();

	/**
	 * @return A red-like color, used in the info panel.
	 */
	public T getMessagesRedish();

	public T getNeutral();

	/**
	 * @return A yellowish color.
	 */
	public T getMostItemColor();

	public T getArchOrEscapeOrStairColor();

	/** @return The color when hovering over a button */
	public T getOverColor();

	/** @return The color for characters that are shortcuts. */
	public T getShortcutColor();

	public T getStageMarginColor();

	/**
	 * Method that should be called before the first usage, and to change the theme
	 * later on.
	 * 
	 * @param igcb
	 */
	public void setLevelColors(LevelColorsBuilder igcb);

	/**
	 * @param f
	 *            The filter to set.
	 * @return A clone of {@code this}, or {@code this} itself it has {@code f}
	 *         already.
	 */
	public HColorCenter<T> withFilter(IFilter<T> f);

	public boolean hasFilter(/* @Nullable */ ColorFilterKind cfk);

	public String print(T t);

	/**
	 * A skeletal implementation of {@link IColorCenter}. That's the type we depend
	 * on.
	 * 
	 * @author smelC
	 * 
	 * @param <T>
	 */
	public static abstract class Skeleton<T> extends IColorCenter.Skeleton<T> implements HColorCenter<T> {

		protected/* @Nullable */ILevelColors<T> levelColors;

		protected final IRNG detail;

		protected final List<T> telepathyLights;

		protected final T inventoryBorderColor;
		protected final T inventoryBackgroundColor;

		protected final T actionPanelBorderColor;
		protected final T actionPanelBackgroundColor;

		protected final T messagesRedish;
		protected final T throwEndColor;
		protected final T throwEffectAreaColor;

		protected final T item;
		protected final T bookshelf;
		protected final T vanillaBarrel;

		protected final T king;
		protected final T mechanic;
		protected final T queen;
		protected final T wizard;

		protected final T banshee;
		protected final T chaosDancer;
		protected final T chaosDog;
		protected final T goblin;
		protected final T goblinAssassin;
		protected final T greenDragon;
		protected final T blueDragon;
		protected final T blackDragon;
		protected final T redDragon;
		protected final T goldDragon;
		protected final T knight;
		protected final T mudGolem;
		protected final T kobold;
		protected final T spearman;
		protected final T necromancer;
		protected final T ninja;
		protected final T ogre;
		protected final T orc;
		protected final T rat;
		protected final T skeleton;
		protected final T troll;
		protected final T moutainTroll;
		protected final T youngVampire;
		protected final T spiderMother;
		protected final T unicorn;
		protected final T urukHai;

		protected Skeleton(IRNG detail, IFilter<T> filter) {
			super(filter);

			this.detail = detail;

			this.item = get(255, 246, 0);
			this.bookshelf = get(124, 60, 41);
			this.vanillaBarrel = get(101, 57, 25);

			this.telepathyLights = new ArrayList<T>(6);
			{
				final T base = get(Potion.TELEPATHY.getIColor());
				final int abase = 100;
				telepathyLights.add(setAlpha(base, abase));
				for (int i = 1; i <= 5; i++)
					telepathyLights.add(setAlpha(base, abase + (i * 10)));
			}

			this.inventoryBorderColor = get(30, 30, 30);
			this.inventoryBackgroundColor = get(50, 50, 50, 230);

			this.actionPanelBorderColor = get(Colors.DESCRIPTION_DAMAGE);
			this.actionPanelBackgroundColor = get(35, 35, 35, 230);

			this.messagesRedish = get(Colors.MESSAGES_REDISH);
			this.throwEndColor = get(255, 148, 0);
			/* pink */
			this.throwEffectAreaColor = get(194, 54, 158);

			this.mechanic = get(163, 0, 0);
			this.king = get(Potion.TELEPATHY.getIColor());
			this.wizard = king;
			/* I know, this is so cliché */
			this.queen = get(218, 35, 183);

			this.banshee = get(89, 200, 206);
			this.chaosDancer = get(13, 237, 255);
			this.chaosDog = get(97, 22, 22);
			this.goblin = get(64, 202, 0);
			this.goblinAssassin = get(RunicKind.POISON.getColor());
			this.greenDragon = get(DragonColor.GREEN.getColor());
			this.blueDragon = get(DragonColor.BLUE.getColor());
			this.blackDragon = get(DragonColor.BLACK.getColor());
			this.redDragon = get(DragonColor.RED.getColor());
			this.goldDragon = get(DragonColor.GOLD.getColor());
			this.knight = get(199, 199, 199);
			this.mudGolem = get(Colors.MUD_GOLEM);
			this.kobold = get(126, 85, 39);
			this.spearman = get(255, 252, 30);
			this.necromancer = get(61, 0, 39);
			this.ninja = get(221, 46, 46);
			this.ogre = get(150, 61, 61); // as in brogue
			this.orc = get(160, 213, 0);
			this.rat = getUniformNoAlpha(200);
			this.skeleton = getUniformNoAlpha(255);
			this.troll = get(27, 197, 0);
			this.moutainTroll = get(16, 118, 0); // greenish
			this.youngVampire = get(Colors.YOUNG_VAMPIRE);
			this.spiderMother = get(255, 144, 218);
			this.unicorn = get(81, 95, 255);
			this.urukHai = get(82, 109, 0);
		}

		@Override
		public IColor toIColor(T t) {
			return new ImmutableIColor(getRed(t), getGreen(t), getBlue(t), getAlpha(t));
		}

		@Override
		public T mean(T t1, T t2) {
			return get(((getRed(t1) + getRed(t2)) / 2), ((getGreen(t1) + getGreen(t2)) / 2),
					((getBlue(t1) + getBlue(t2)) / 2), ((getAlpha(t1) + getAlpha(t2)) / 2));
		}

		@Override
		public T getFGColor(/* @Nullable */IFGColorProvider icp) {
			return getFGColor0(null, icp);
		}

		private T getFGColor0(/* @Nullable */ FGColorProviderKind kind_, /* @Nullable */IFGColorProvider icp) {
			if (icp == null)
				return getWhite();

			final FGColorProviderKind kind = kind_ == null ? icp.getFGColorProviderKind() : kind_;
			final Object target = kind_ == null ? icp.toFGColorProvider() : icp;

			switch (kind) {
			case ANIMATE:
				final IAnimate ae = (IAnimate) target;
				return getAEColor(ae);
			case ALTAR:
				final Altar altar = (Altar) target;
				final IColor base = altar.ak.toColor();
				return get(altar.isActive() ? base : ImmutableIColor.blackify(base, 50));
			case BARREL:
				final BarrelKind bk = (BarrelKind) target;
				switch (bk) {
				case DYNAMITE:
				case PARALYSIS:
				case POISON:
					return get(bk.toBombKind());
				case VANILLA:
					return vanillaBarrel;
				}
				throw Utils.newUnmatchedISE(bk);
			case BLOOD_SPATTER:
				final IBloodSpatterColorProvider bscp = (IBloodSpatterColorProvider) target;
				int level = bscp.getBloodSpatterLevel();
				final IFGColorProvider bloodied = bscp.getSource();
				final FGColorProviderKind bloodiedKind = bscp.getSourceKind();
				/* Reset after consuming it */
				bscp.setSource(null, null);
				final T source = bloodied == null ? null : getFGColor0(bloodiedKind, bloodied);
				if (level == 0)
					return bloodied == null ? getWhite() : source;
				else {
					assert level <= 10 : "blood spatter should be in [0,10]";
					if (10 < level)
						level = 10;
					final T blood = get(255, 0, 0, 100 + level * 15);
					return source == null ? blood : mean(source, blood);
				}
			case BOMB:
				final Bomb bomb = (Bomb) target;
				return get(bomb.getBombKind());
			case BOOKSHELF:
				return bookshelf;
			case BURNT:
				return get(Colors.BURNT);
			case CHASM:
				return levelColors.getChasm(Layer.FG);
			case CHEST: {
				final Chest chest = (Chest) target;
				return chest.openedByPlayer() ? /* not interesting anymore */ levelColors.getWalls(Layer.FG).get(0)
						: item;
			}
			case DOOR:
				/* Lhs should not happen */
				return levelColors == null ? getWhite() : levelColors.getDoorFG();
			case FIRE:
				return get(EffectKind.FIRE_COLOR);
			case FORGE: {
				final ForgeKind fk = (ForgeKind) target;
				switch (fk) {
				case DWARF_FORGE:
					return get(RunicKind.FORCE.getColor());
				case ELF_FORGE:
					return get(RunicKind.ORC_N_GOBS_N_TROLLS_SLAYING.getColor());
				case HUMAN_FORGE:
					return item;
				}
				throw Exceptions.newUnmatchedISE(fk);
			}
			case LIQUID_OR_PLANT: {
				final FloorTerrain lop = (FloorTerrain) target;
				switch (lop.kind) {
				case BENCH:
					return bookshelf;
				case CHASM_NEIGHBOR:
					return getWhite();
				case GRAVAS:
					return getWhite();
				case GRASS:
					return levelColors.getGrass(lop.i);
				case HIGH_GRASS:
					return levelColors.getGrass(lop.i * 2);
				case TOMB:
					if (levelColors == null)
						/* Should not happen */
						return getUniformNoAlpha(67);
					else {
						final T tombs = levelColors.getTombs();
						return /* should not happen */ tombs == null ? getUniformNoAlpha(67) : tombs;
					}
				case SHALLOW_WATER:
					return levelColors.getWater(true, Layer.FG, lop.i);
				case DEEP_WATER:
					return levelColors.getWater(false, Layer.FG, lop.i);
				case LAVA:
				case MUD:
					throw new IllegalStateException("TODO CH Implement me");
				}
				throw Utils.newUnmatchedISE(lop.kind);
			}
			case ITEM:
				return item;
			case POISONOUS: {
				final PoisonousAreaKind pak = (PoisonousAreaKind) target;
				return get(pak.getIColor());
			}
			case POTION:
				final Potion p = (Potion) target;
				return this.get(p.getIColor());
			case RING:
				final Ring ring = (Ring) target;
				return get(ring.getRingKind().getColor());
			case RUNIC:
				final IRunic r = (IRunic) target;
				return get(r.getRunicKind().getColor());
			case SPELL:
				final Spell s = (Spell) target;
				final SpellKind sk = s.getSpellKind();
				if (sk == null)
					/* Blank spell */
					return item;
				else {
					final RunicKind rk = RunicKind.ofSpellKind(sk);
					return rk == null ? item : get(rk.getColor());
				}
			case TEXT_NOTE: {
				final TextNote textNote = (TextNote) target;
				return textNote.isReadable() ? item
						: /* not interesting anymore */ levelColors.getWalls(Layer.FG).get(0);
			}
			case TORCH:
				if (levelColors == null)
					/* Should not happen */
					return get(255, 0, 0);
				else
					return levelColors.getTorches();
			case TRAP:
				return get(255, 0, 0);
			case VANILLA_WALL:
				final Object cp = target;
				final int idx;
				if (cp instanceof VanillaWall) {
					idx = ((VanillaWall) cp).getForegroundColor();
				} else
					idx = 0;
				if (levelColors == null)
					/* Should not happen */
					return getWhite();
				else {
					final List<T> walls = levelColors.getWalls(Layer.FG);
					if (0 <= idx && idx < walls.size())
						return walls.get(idx);
					else {
						/* Should not happen */
						return walls.get(0);
					}
				}
			case WET:
				return get(Colors.WET);
			}
			throw Utils.newUnmatchedISE(kind);
		}

		@Override
		public ILevelColors<T> getLevelColors() {
			return levelColors;
		}

		@Override
		public IPixelsTheme getPixelsTheme() {
			return levelColors == null ? null : levelColors.getPixelsTheme();
		}

		@Override
		public List<T> getTelepathyLights() {
			return telepathyLights;
		}

		@Override
		public T getButtonsInside() {
			return get(30, 30, 30);
		}

		@Override
		public T getButtonsMargin() {
			return get(200, 30, 30);
		}

		@Override
		public T getInGameMenusDefaultTextColor() {
			return getWhite();
		}

		@Override
		public T getDisabledButtonColor() {
			return getInventoryBackgroundColor();
		}

		@Override
		public T getDefaultBackgroundColor() {
			return getBlack();
		}

		@Override
		public T getFocusColor() {
			return get(255, 138, 85);
		}

		@Override
		public T getInventoryBackgroundColor() {
			return inventoryBackgroundColor;
		}

		@Override
		public T getInventoryBorderColor() {
			return inventoryBorderColor;
		}

		@Override
		public T getActionPanelBorderColor() {
			return actionPanelBorderColor;
		}

		@Override
		public T getActionPanelBackgroundColor() {
			return actionPanelBackgroundColor;
		}

		@Override
		public T getPanelWarningBorderColor() {
			return get(255, 177, 0);
		}

		@Override
		public T getThrowEndColor() {
			return throwEndColor;
		}

		@Override
		public T getThrowEffectAreaColor() {
			return throwEffectAreaColor;
		}

		@Override
		public T getMessagesRedish() {
			return messagesRedish;
		}

		@Override
		public T getNeutral() {
			return get(0, 0, 255);
		}

		@Override
		public T getMostItemColor() {
			return item;
		}

		@Override public T getArchOrEscapeOrStairColor() { return item; }
		@Override public T getOverColor() { return get(255, 0, 0); }
		@Override public T getShortcutColor() { return get(245, 151, 8); }
		@Override public T getStageMarginColor() { return get(30, 30, 30); }

		@Override
		public void setLevelColors(LevelColorsBuilder igc) {
			setLevelColors(igc.build(this));
		}

		@Override
		public T get(IColor c) {
			if (c == null) {
				Global.errLog(Tags.GAME, getClass().getSimpleName() + ": receiving request to translate a null "
						+ IColor.class.getSimpleName() + " to gdx's Color. Defaulting to white.");
				return getWhite();
			} else
				return get(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
		}

		@Override
		public T get(IColor c, int alpha) {
			if (c == null) {
				Global.errLog(Tags.GAME, getClass().getSimpleName() + ": receiving request to translate a null "
						+ IColor.class.getSimpleName() + " to gdx's Color. Defaulting to white.");
				return getWhite();
			} else
				return get(c.getRed(), c.getGreen(), c.getBlue(), alpha);
		}

		@Override
		public IColoredString<T> translate(IColoredString<? extends IColor> cs) {
			final IColoredString<T> result = new IColoredString.Impl<T>();
			if (cs == null) {
				Global.errLog(Tags.GAME, "Cannot translate null " + IColoredString.class.getSimpleName() + " in "
						+ getClass().getSimpleName());
			} else {
				for (IColoredString.Bucket<? extends IColor> fragment : cs) {
					final IColor fcolor = fragment.getColor();
					result.append(fragment.getText(), fcolor == null ? null : get(fcolor));
				}
			}
			return result;
		}

		@Override
		public List<IColoredString<T>> translate(Collection<? extends IColoredString<? extends IColor>> css) {
			final List<IColoredString<T>> result = new ArrayList<IColoredString<T>>(css == null ? 0 : css.size());
			if (css == null) {
				Global.errLog(Tags.GAME, "Cannot translate null collection of " + IColoredString.class.getSimpleName()
						+ " in " + getClass().getSimpleName());
			} else {
				for (IColoredString<? extends IColor> cs : css)
					result.add(translate(cs));
			}
			return result;
		}

		@Override
		public final List<T> copyOf(List<? extends IColor> list) {
			if (list == null) {
				/* This happens */
				return Collections.emptyList();
			} else {
				final int bound = list.size();
				final List<T> l = new ArrayList<T>(bound);
				for (int i = 0; i < bound; ++i) {
					final IColor c = list.get(i);
					l.add(create(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()));
				}
				return l;
			}
		}

		@Override
		public IColoredString<T> add(IColoredString<T> base, float amount, boolean changeAlpha) {
			if (amount == 0)
				return base;
			final IColoredString<T> result = IColoredString.Impl.create();
			for (IColoredString.Bucket<T> bucket : base) {
				final String text = bucket.getText();
				final T color = bucket.getColor();
				if (color == null)
					result.append(text, color);
				else
					result.append(text, add(color, amount, changeAlpha));
			}
			return result;
		}

		@Override
		public T greify(T t, boolean doAlpha) {
			if (t == null)
				return get(100, 100, 100, 255);
			else
				return super.greify(t, doAlpha);
		}

		@Override
		public String print(T t) {
			return getRed(t) + "," + getGreen(t) + "," + getBlue(t) + "," + getAlpha(t);
		}

		/**
		 * @param c
		 * @param i
		 * @return Add {@code i} to all components of {@code c}. The resulting color
		 *         MUST be valid.
		 * @throws IllegalArgumentException
		 *             If a component of the result would exceed 255.
		 */
		protected T addAllExceptAlpha(T c, int i) {
			return get(getRed(c) + i, getGreen(c) + i, getBlue(c) + i);
		}

		protected T setAlpha(T c, int a) {
			return get(getRed(c), getGreen(c), getBlue(c), a);
		}

		protected T getUniformNoAlpha(int i) {
			return get(i, i, i);
		}

		protected int clamp(int base) {
			if (base < 0)
				return 0;
			else if (255 < base)
				return 255;
			else
				return base;
		}

		protected void setLevelColors(ILevelColors<T> ilc) {
			assert ilc != null;
			this.levelColors = ilc;
		}

		private T get(BombKind bk) {
			switch (bk) {
			case DYNAMITE:
				return item;
			case PARALYSIS:
			case POISON:
				return get(bk.getRunicKind().getColor());
			}
			throw Utils.newUnmatchedISE(bk);
		}

		private T getAEColor(IAnimate ae) {
			final int manyColor = Animates.getManyColor(ae);
			if (manyColor < 0)
				return getAEColor0(ae);
			else if (manyColor < Colors.MANY_COLORS.length)
				return get(Colors.MANY_COLORS[manyColor]);
			else {
				Global.errLog(Tags.GAME, "Invalid 'many color' index: " + manyColor + ". Valid indexes are [0, "
						+ (Colors.MANY_COLORS.length - 1) + "]");
				return getAEColor0(ae);
			}
		}

		private T getAEColor0(IAnimate ae) {
			final MKind mk = ae.getMonsterKind();
			switch (mk) {
			case BANSHEE:
			case PINK_ARCHER:
				return get(RunicKind.FORCE.getColor());
			case CHAOS_DANCER:
				return chaosDancer;
			case CHAOS_FAIRY:
				return wizard;
			case CHAOS_DOG:
				return chaosDog;
			case DEATH_MAGE:
				return get(RunicKind.QUIETUS.getColor());
			case DWARF_HANDGUNNER: case DWARF_MINER:
				return rat;
			case GOBLIN:
				return goblin;
			case CHAOS_DWARF_HANDGUNNER:
			case GOBLIN_ARCHER:
			case ORC_CROSSBOWMAN:
			case OGRE_ARTILLERYMAN:
				return get(Colors.SHOOTER);
			case GOBLIN_ASSASSIN:
				return goblinAssassin;
			case GOBLIN_KING:
				return king;
			case GOBLIN_MECHANIC:
				return mechanic;
			case GOBLIN_NECROMANCER:
				return necromancer;
			case GOBLIN_NINJA:
				return ninja;
			case GOBLIN_QUEEN:
				return queen;
			case DRAGON_GREEN_BABY:
			case DRAGON_GREEN:
				return greenDragon;
			case DRAGON_BLUE_BABY:
			case DRAGON_BLUE:
				return blueDragon;
			case DRAGON_RED:
				return redDragon;
			case DRAGON_BLACK:
				return blackDragon;
			case DRAGON_GOLD:
				return goldDragon;
			case HUMAN_ARCHER: case HUMAN_DRUID: case HUMAN_FIGHTER: case HUMAN_MAGE: case HUMAN_PRIEST:
				return getWhite();
			case CERBERUS:
			case FAIRY: case KOBOLD_WINGED:
			case BOUNTY_HUNTRESS:
				return get(Colors.MAGIC_DRAIN);
			case KNIGHT:
				return knight;
			case KNIGHT_BLUE:
				return get(RunicKind.LIGHTNING.getColor());
			case MUD_GOLEM:
				return mudGolem;
			case KOBOLD: return kobold;
			case KOBOLD_SPEARMAN: return spearman;
			case KOBOLD_WIZARD:
			case LICH:
			case OGRE_SHAMAN:
			case ORC_SHAMAN:
				return wizard;
			case OGRE: return ogre;
			case ORC: return orc;
			case ORC_WITCH: return necromancer;
			case PLAYER:
				return getWhite();
			case GHOUL:
			case MASTER_OF_RATS:
			case POISON_WORM:
			case SPIDER_GREEN:
				return get(RunicKind.POISON.getColor());
			case BAT:
			case GARGOYLE:
			case RAT:
				return rat;
			case SKELETON: case SKELETON_ARCHER: case SKELETON_GIANT:
			case SKELETON_KING: case SKELETON_SOLDIER: case SKELETON_SORCERER: case SKELETON_WARRIOR:
				return skeleton;
			case SPIDER_BLACK: return getBlack();
			case SPIDER_PINK: return get(RunicKind.PARALYSIS.getColor());
			case SPIDER_WHITE: return getWhite();
			case SPIDER_EGG:
			case SPIDER_MOTHER:
				return spiderMother;
			case TREELING:
				return get(102, 60, 16);
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
				return get(mk.toTotemKind().getIColor());
			case TROLL: return troll;
			case MOUNTAIN_TROLL: return moutainTroll;
			case YOUNG_VAMPIRE: return youngVampire;
			case UNICORN: return unicorn;
			case ORC_WARRIOR: return urukHai;
			case WHITE_GHOST: return getWhite();
			}
			throw Utils.newUnmatchedISE(mk);
		}

	}

}
