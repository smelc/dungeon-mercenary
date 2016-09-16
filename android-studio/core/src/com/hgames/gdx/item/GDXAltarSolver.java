package com.hgames.gdx.item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.MenusManager;
import com.hgames.gdx.panel.DescriptionPanel;
import com.hgames.gdx.panel.InGameMenu;
import com.hgames.gdx.panel.StuffPanel;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.AltarSolver;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.shared.item.StuffSolver;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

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
public class GDXAltarSolver extends StuffSolver<Color, Altar> {

	protected final GDXGame gdxGame;

	public GDXAltarSolver(GDXGame game, IAnimateElement ae, Altar item) {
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
			new ChaosSolver(gdxGame, item, ae).solve();
			return;
		case WAR: {
			/* Add +3 to a runic on an item, cut life by 33% */
			new WarSolver(gdxGame, item, ae).solve();
			return;
		}
		}
		throw Utils.newUnmatchedISE(item.ak);
	}

	/**
	 * @author smelC
	 */
	protected static abstract class AbstractSolver<T extends ItemWithRunics> {

		protected final GDXGame gdxGame;
		protected final Altar altar;
		protected final IAnimateElement ae;

		protected AbstractSolver(GDXGame gdxGame, Altar altar, IAnimateElement ae) {
			this.gdxGame = gdxGame;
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

		protected abstract AltarSolver<Color> buildCoreSolver(T t, RunicKind runicKind);

		protected void handleUnapplicable() {
			final IMessages msgs = gdxGame.getGlobal().messages;
			final List<IColoredString<IColor>> text = new ArrayList<>(1);
			text.add(IColoredString.Impl.<IColor> create(msgs.cannotActivateAltar(altar.ak), null));
			DescriptionPanel.openWarning(gdxGame,
					new DescriptionPanel.CloseAllMenusAtDisposalDescriptionPanel(text, gdxGame));
		}

		/**
		 * @param weaponToCandidate
		 *            A map from items to runics they contain and that are
		 *            applicable for the war/chaos altars.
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
				final IMessages msgs = gdxGame.getGlobal().messages;
				text.add(IColoredString.Impl.<IColor> create(msgs.addPlusThreeToRunicOf(true) + ':', null));

				final HColorCenter<Color> hcc = gdxGame.getColorCenter();

				final Set<T> keys = weaponToCandidate.keySet();
				final List<T> keysl = new ArrayList<>(keys.size());

				for (T iwr : keys) {
					text.add(iwr.presentInInventory(hcc, msgs));
					keysl.add(iwr);
				}

				text.add(IColoredString.Impl.<IColor> create(msgs.cancel(), null));

				final int nbb = text.size();

				/* Display the list of weapons */
				final InGameMenu cbp = new StuffPanel(text, gdxGame) {
					@Override
					protected void selectedButton(int i) {
						final int j = i - 1;
						if (0 <= j && j < nbb) {
							/* A weapon got selected */
							final MenusManager mm = game.getMenusManager();
							mm.closeAnyMenu();
							final T iwr = keysl.get(j);
							assert iwr != null;
							solve1(iwr, weaponToCandidate.get(iwr));
						} else if (j == nbb) {
							/* The cancel button */
							cancel();
						} else {
							Global.errLog(Tags.GAME,
									getClass().getSimpleName()
											+ " built from GDXAltarSoler: unexpected but harmless state (button index: "
											+ i + ")");
						}
					}

					@Override
					protected void cancel() {
						final IGameMenusManager mm = game.getMenusManager();
						/* Close me */
						mm.closeAnyMenu();
						/* Reopen parent */
						mm.openAltarMenu(ae, altar);
					}

					@Override
					protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
						assert !text.isEmpty();
						/* Skip header */
						return text.isEmpty() ? -1 : 1;
					}

				};

				final MenusManager mm = gdxGame.getMenusManager();
				mm.closeAnyMenu();
				mm.openMenuAtMapTopWhat(cbp, true, false);

				return;
			}
			}
		}

		/**
		 * @param iwr
		 *            The weapon to boost for a war altar.
		 * @param candidates
		 *            The runics of {@code weapon} that are applicable for a war
		 *            altar.
		 */
		private void solve1(final T iwr, final List<RunicKind> candidates) {
			final List<IColoredString<IColor>> text = new ArrayList<>();
			final HColorCenter<Color> hcc = gdxGame.getColorCenter();
			final Global global = gdxGame.getGlobal();
			final IMessages msgs = global.messages;
			{
				final IColoredString<IColor> first = IColoredString.Impl.create();
				/* Header */
				first.append(msgs.addPlusThreeToRunicOf(false), null);
				first.append(" '", null);
				first.append(iwr.presentInInventory(hcc, msgs));
				first.append("':", null);
				text.add(first);
			}

			final ItemWithRunicKind iwrk = iwr.getIWRKind();
			for (RunicKind candidate : candidates) {
				final String runicName = msgs.presentRunicKindForItem(candidate, iwrk);
				text.add(IColoredString.Impl.create(Utils.capitalizeFirst(runicName), candidate.getColor()));
			}

			text.add(IColoredString.Impl.<IColor> create(msgs.cancel(), null));

			final int csz = candidates.size();

			final InGameMenu cpb = new StuffPanel(text, gdxGame) {
				@Override
				protected void selectedButton(int i) {
					final int j = i - 1;
					if (0 <= j && j < csz) {
						solve2(iwr, candidates.get(i - 1));
					} else if (j == csz) {
						/* The cancel button */
						cancel();
					} else {
						Global.errLog(Tags.GAME, "Unexpected runic index: " + j + ". List of runic has size "
								+ candidates.size());
					}
				}

				@Override
				protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
					assert !text.isEmpty();
					/* Skip header */
					return text.isEmpty() ? -1 : 1;
				}

				@Override
				protected void cancel() {
					final IGameMenusManager mm = game.getMenusManager();
					/* Close me */
					mm.closeAnyMenu();
					/* Reopen parent */
					mm.openAltarMenu(ae, altar);
				}

				@Override
				protected boolean canBeShortcut(char c) {
					return super.canBeShortcut(c) || c == '+';
				}
			};

			final MenusManager mm = gdxGame.getMenusManager();
			mm.closeAnyMenu();
			mm.openMenuAtMapTopWhat(cpb, true, false);
		}

		private void solve2(T iwr, RunicKind runicKind) {
			buildCoreSolver(iwr, runicKind).solve();
			gdxGame.putStatusPanel(ae, true, false);
			gdxGame.requestRendering();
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
	protected final static class WarSolver extends AbstractSolver<IWeapon> {

		protected WarSolver(GDXGame gdxGame, Altar altar, IAnimateElement ae) {
			super(gdxGame, altar, ae);
		}

		@Override
		protected List<IWeapon> eligible() {
			final List<IWeapon> eligibles = new ArrayList<>();
			final Inventory inventory = ae.getInventory();
			if (inventory != null) {
				for (IWeapon w : inventory.getWeapons()) {
					if (w == null || !w.eligibleToReceiveRunics())
						continue;
					eligibles.add(w);
				}
			}
			return eligibles;
		}

		@Override
		protected AltarSolver<Color> buildCoreSolver(IWeapon t, RunicKind runic) {
			return new AltarSolver.WarOrChaosAltarSolver<Color>(gdxGame, ae, altar, t, runic, true);
		}

	}

	/**
	 * @author smelC
	 */
	protected final static class ChaosSolver extends AbstractSolver<ItemWithRunics> {

		protected ChaosSolver(GDXGame gdxGame, Altar altar, IAnimateElement ae) {
			super(gdxGame, altar, ae);
		}

		@Override
		protected List<ItemWithRunics> eligible() {
			final List<ItemWithRunics> eligibles = new ArrayList<>();
			final Inventory inventory = ae.getInventory();
			for (ItemWithRunics w : inventory.getEquippedItems()) {
				if (w.isCursed() || !w.eligibleToReceiveRunics())
					continue;
				eligibles.add(w);
			}
			return eligibles;
		}

		@Override
		protected AltarSolver<Color> buildCoreSolver(ItemWithRunics t, RunicKind runic) {
			return new AltarSolver.WarOrChaosAltarSolver<Color>(gdxGame, ae, altar, t, runic, false);
		}

	}
}
