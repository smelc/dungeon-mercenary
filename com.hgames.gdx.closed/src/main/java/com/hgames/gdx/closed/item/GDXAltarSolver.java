package com.hgames.gdx.closed.item;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.item.AltarSolver;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.item.StuffSolver;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.panel.DescriptionPanel;
import com.hgames.gdx.closed.panel.InGameMenu;
import com.hgames.gdx.closed.panel.StuffPanel;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * The UI part of the altar solver. It does quite a lot of stuff, because there
 * are many menus for altars. We do not optimize menus, by shainting them once
 * they will contain only a single entry; because it'd be complicated for
 * newcomers. We could maybe do that for experts later on.
 * 
 * @author smelC
 * 
 * @see AltarSolver The non-UI part.
 */
public class GDXAltarSolver<I extends ILevelIdentifier> extends StuffSolver<I, Color, Altar> {

	protected final GDXGame<I> gdxGame;

	public GDXAltarSolver(GDXGame<I> game, IAnimate ae, Altar item) {
		super(game, ae, item);
		this.gdxGame = game;
	}

	@Override
	public void solve() {
		Global.infoLog(Tags.GAME, "About to solve a " + item.ak + " altar");
		switch (item.ak) {
		// case PEACE:
		// break;
		case CHAOS:
			/* Add +3 to a runic on an item + curse this item */
			new ChaosSolver<I>(gdxGame, item, ae).solve();
			return;
		case WAR: {
			/* Add +3 to a runic on an item, cut life by 33% */
			new WarSolver<I>(gdxGame, item, ae).solve();
			return;
		}
		}
		throw Utils.newUnmatchedISE(item.ak);
	}

	/**
	 * @author smelC
	 */
	protected static abstract class AbstractSolver<I extends ILevelIdentifier, T extends ItemWithRunics> {

		protected final GDXGame<I> game;
		protected final Altar altar;
		protected final IAnimate ae;

		protected AbstractSolver(GDXGame<I> game, Altar altar, IAnimate ae) {
			this.game = game;
			this.altar = altar;
			this.ae = ae;
		}

		protected void solve() {
			final List<T> eligibles = eligible();
			final int esz = eligibles.size();
			switch (esz) {
			case 0: {
				handleUnapplicable();
				return;
			}
			case 1: {
				final T target = eligibles.get(0);
				final Map<T, List<RunicKind>> weaponToCandidate = new LinkedHashMap<>(1);
				weaponToCandidate.put(target, kindsOfPlusVanilla(target));
				solve0(weaponToCandidate);
				/* end 'case 1:' */
				return;
			}
			default: {
				final Map<T, List<RunicKind>> weaponToCandidate = new LinkedHashMap<>(esz);
				for (T eligible : eligibles)
					weaponToCandidate.put(eligible, kindsOfPlusVanilla(eligible));
				solve0(weaponToCandidate);
				/* end 'case default:' */
				return;
			}
			}
		}

		protected abstract List<T> eligible();

		protected abstract AltarSolver<I, Color> buildCoreSolver(T t, RunicKind runicKind);

		protected void handleUnapplicable() {
			final IMessages msgs = game.getMessages();
			final List<IColoredString<IColor>> text = new ArrayList<>(1);
			text.add(IColoredString.Impl.<IColor>create(msgs.cannotActivateAltar(altar.ak), null));
			final DescriptionPanel dp = new DescriptionPanel(text, game);
			dp.atClosing = new Runnable() {
				@Override
				public void run() {
					game.getMenusManager().closeAnyMenu();
				}
			};
			DescriptionPanel.openWarning(game, dp);
		}

		/**
		 * @param weaponToCandidate
		 *            A map from items to runics they contain and that are applicable
		 *            for the war/chaos altars.
		 */
		private void solve0(final Map<T, List<RunicKind>> weaponToCandidate) {
			final int sz = weaponToCandidate.size();
			switch (sz) {
			case 0:
				Global.errLog(Tags.GAME, "Useless call to " + getClass().getSimpleName() + "::solve0(Map)");
				return;
			case 1:
				/* Display the list of runics directly */
				final Map.Entry<T, List<RunicKind>> next = weaponToCandidate.entrySet().iterator().next();
				solve1(next.getKey(), next.getValue());
				return;
			default: {
				final List<IColoredString<IColor>> text = new ArrayList<>();
				final IMessages msgs = game.getMessages();
				text.add(IColoredString.Impl.<IColor>create(msgs.addPlusThreeToRunicOf(true) + ':', null));

				final Set<T> keys = weaponToCandidate.keySet();
				final List<T> keysl = new ArrayList<>(keys.size());
				final Set<Character> unbindable = new HashSet<Character>();

				final ItemPresenter<Color> ip = game.getItemPresenter();
				for (T iwr : keys) {
					text.add(ip.presentIColor(iwr, 1, true));
					keysl.add(iwr);
					unbindable.add(Character.valueOf(iwr.toDraw()));
				}

				text.add(IColoredString.Impl.<IColor>create(msgs.bundle_get("Cancel"), null));
				final int nbb = text.size();

				final HColorCenter<Color> hcc = game.getColorCenter();
				final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);
				shelper.addUnbindables(unbindable);
				shelper.setFocusedIndex(nbb, 1);

				/* Display the list of weapons */
				final InGameMenu<I> cbp = new StuffPanel<I>(game, hcc.translate(text), shelper) {
					@Override
					protected void selectedButton(int i) {
						if (i == 0)
							/* The header */
							return;
						/* To skip the header */
						final int j = i - 1;
						if (0 <= j && j < keysl.size()) {
							/* A weapon got selected */
							final GameMenusManager<?> mm = game.getMenusManager();
							mm.closeAnyMenu();
							final T iwr = keysl.get(j);
							assert iwr != null;
							solve1(iwr, weaponToCandidate.get(iwr));
						} else {
							/* The cancel button */
							back();
						}
					}

					@Override
					protected void back() {
						final IGameMenusManager mm = game.getMenusManager();
						/* Close me */
						mm.closeAnyMenu();
						/* Reopen parent */
						mm.openAltarMenu(ae, altar);
					}

				};

				final GameMenusManager<?> mm = game.getMenusManager();
				mm.closeAnyMenu();
				mm.openPanelAtMapWhat(cbp, true, Direction.UP_RIGHT);

				return;
			}
			}
		}

		/**
		 * @param iwr
		 *            The weapon to boost for a war altar.
		 * @param candidates
		 *            The runics of {@code weapon} that are applicable for a war altar.
		 */
		private void solve1(final T iwr, final List<RunicKind> candidates) {
			final List<IColoredString<IColor>> text = new ArrayList<>();
			final IMessages msgs = game.getMessages();
			{
				final IColoredString<IColor> first = IColoredString.Impl.create();
				/* Header */
				first.append(msgs.addPlusThreeToRunicOf(false), null);
				first.append(" '", null);
				final ItemPresenter<Color> ip = game.getItemPresenter();
				first.append(ip.presentIColor(iwr, 1, true));
				first.append("':", null);
				text.add(first);
			}

			final ItemWithRunicKind iwrk = iwr.getIWRKind();
			for (RunicKind candidate : candidates) {
				final String runicName = msgs.presentRunicKindForItem(candidate, iwrk);
				text.add(IColoredString.Impl.create(Utils.capitalizeFirst(runicName), candidate.getColor()));
			}

			text.add(IColoredString.Impl.<IColor>create(msgs.bundle_get("Cancel"), null));
			final int nbb = text.size();

			final HColorCenter<Color> hcc = game.getColorCenter();
			final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc) {
				@Override
				protected boolean canBeShortcut(char c, boolean checkUnbindable) {
					return super.canBeShortcut(c, checkUnbindable) || c == '+';
				}
			};
			shelper.setFocusedIndex(nbb, 1);

			final int csz = candidates.size();

			final InGameMenu<I> cpb = new StuffPanel<I>(game, hcc.translate(text), shelper) {
				@Override
				protected void selectedButton(int i) {
					final int j = i - 1;
					if (0 <= j && j < csz) {
						solve2(iwr, candidates.get(i - 1));
					} else if (j == csz) {
						/* The cancel button */
						back();
					} else {
						Global.errLog(Tags.GAME,
								"Unexpected runic index: " + j + ". List of runic has size " + candidates.size());
					}
				}

				@Override
				protected void back() {
					final IGameMenusManager mm = game.getMenusManager();
					/* Close me */
					mm.closeAnyMenu();
					/* Reopen parent */
					mm.openAltarMenu(ae, altar);
				}
			};

			final GameMenusManager<?> mm = game.getMenusManager();
			mm.closeAnyMenu();
			mm.openPanelAtMapWhat(cpb, true, Direction.UP_RIGHT);
		}

		private void solve2(T iwr, RunicKind runicKind) {
			buildCoreSolver(iwr, runicKind).solve();
			game.putStatusPanel(ae, true, false);
			game.requestRendering();
		}

		private static List<RunicKind> kindsOfPlusVanilla(ItemWithRunics iwr) {
			final List<IRunic> orderedRunics = iwr.getOrderedRunics(false);
			final int nbor = orderedRunics.size();
			final List<RunicKind> result = new ArrayList<RunicKind>(nbor + 1);
			result.add(RunicKind.VANILLA);
			for (int i = 0; i < nbor; i++)
				result.add(orderedRunics.get(i).getRunicKind());
			return result;
		}

	}

	/**
	 * @author smelC
	 */
	protected final static class WarSolver<I extends ILevelIdentifier> extends AbstractSolver<I, Weapon> {

		protected WarSolver(GDXGame<I> gdxGame, Altar altar, IAnimate ae) {
			super(gdxGame, altar, ae);
		}

		@Override
		protected List<Weapon> eligible() {
			final List<Weapon> eligibles = new ArrayList<>();
			final IInventory inventory = ae.getInventory();
			if (inventory != null) {
				final List<Weapon> weapons = inventory.getWeapons();
				if (weapons != null) {
					for (Weapon w : weapons) {
						if (w != null && w.eligibleToReceiveRunics())
							eligibles.add(w);
					}
				}
			}
			return eligibles;
		}

		@Override
		protected AltarSolver<I, Color> buildCoreSolver(Weapon t, RunicKind runic) {
			return new AltarSolver.WarOrChaosAltarSolver<I, Color>(game, ae, altar, t, runic, true);
		}

	}

	/**
	 * @author smelC
	 */
	protected final static class ChaosSolver<I extends ILevelIdentifier> extends AbstractSolver<I, ItemWithRunics> {

		protected ChaosSolver(GDXGame<I> gdxGame, Altar altar, IAnimate ae) {
			super(gdxGame, altar, ae);
		}

		@Override
		protected List<ItemWithRunics> eligible() {
			final List<ItemWithRunics> eligibles = new ArrayList<>();
			final IInventory inventory = ae.getInventory();
			for (ItemWithRunics w : inventory.getEquippedItems()) {
				if (w.isCursed() || !w.eligibleToReceiveRunics())
					continue;
				eligibles.add(w);
			}
			return eligibles;
		}

		@Override
		protected AltarSolver<I, Color> buildCoreSolver(ItemWithRunics t, RunicKind runic) {
			return new AltarSolver.WarOrChaosAltarSolver<I, Color>(game, ae, altar, t, runic, false);
		}

	}
}
