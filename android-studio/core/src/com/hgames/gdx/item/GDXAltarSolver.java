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
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.ItemWithRunics;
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
			/* Double the runic on an item + curse this item */
			new ChaosSolver(gdxGame, item, ae).solve();
			return;
		case WAR: {
			/* Double a runic on an item */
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
				/* Is there a choice ? */
				final List<IRunic> eligibler = new ArrayList<>();
				for (IRunic r : target.getRunics().getOrderedRunics(true)) {
					if (eligibleForWarOrChaos(r))
						eligibler.add(r);
				}
				if (eligibler.isEmpty())
					handleUnapplicable();
				else {
					final Map<T, List<IRunic>> weaponToCandidate = new LinkedHashMap<>(1);
					weaponToCandidate.put(target, eligibler);
					solve0(weaponToCandidate);
				}
				/* end 'case 1:' */
				return;
			}
			default: {
				final Map<T, List<IRunic>> weaponToCandidate = new LinkedHashMap<>(esz);
				for (T eligible : eligibles) {
					final List<IRunic> runics = eligible.getRunics().getOrderedRunics(true);
					if (runics == null)
						continue;
					final List<IRunic> good = new ArrayList<>();
					for (IRunic r : runics) {
						if (eligibleForWarOrChaos(r))
							good.add(r);
					}
					if (!good.isEmpty())
						weaponToCandidate.put(eligible, good);
				}
				if (weaponToCandidate.isEmpty())
					handleUnapplicable();
				else
					solve0(weaponToCandidate);
				/* end 'case default:' */
				return;
			}
			}
		}

		protected abstract List<T> eligible();

		protected abstract AltarSolver<Color> buildCoreSolver(T t, IRunic runic);

		protected boolean eligibleForWarOrChaos(IRunic runic) {
			return 0 < runic.getLevel();
		}

		protected void handleUnapplicable() {
			final IMessages msgs = gdxGame.getGlobal().messages;
			final List<IColoredString<IColor>> text = new ArrayList<>(1);
			text.add(IColoredString.Impl.<IColor> create(msgs.cannotActivateAltar(altar.ak), null));
			DescriptionPanel.openWarningDescriptionPanel(gdxGame,
					new DescriptionPanel.CloseAllMenusAtDisposalDescriptionPanel(text, gdxGame));
		}

		/**
		 * @param weaponToCandidate
		 *            A map from items to runics they contain and that are
		 *            applicable for the war/chaos altars.
		 */
		private void solve0(final Map<T, List<IRunic>> weaponToCandidate) {
			final int sz = weaponToCandidate.size();
			switch (sz) {
			case 0:
				Global.errLog(Tags.GAME, "Useless call to " + getClass().getSimpleName() + "::solve0(Map)");
				return;
			case 1:
				/* Display the list of runics directly */
				final Map.Entry<T, List<IRunic>> next = weaponToCandidate.entrySet().iterator().next();
				solve1(next.getKey(), next.getValue());
				return;
			default: {
				final List<IColoredString<IColor>> text = new ArrayList<>();
				final IMessages msgs = gdxGame.getGlobal().messages;
				text.add(IColoredString.Impl.<IColor> create(msgs.doubleRunicOf(true) + ':', null));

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
		private void solve1(final T iwr, final List<IRunic> candidates) {
			final List<IColoredString<IColor>> text = new ArrayList<>();
			final HColorCenter<Color> hcc = gdxGame.getColorCenter();
			final Global global = gdxGame.getGlobal();
			final IMessages msgs = global.messages;
			{
				final IColoredString<IColor> first = IColoredString.Impl.create();
				/* Header */
				first.append(msgs.doubleRunicOf(false), null);
				first.append(" '", null);
				first.append(iwr.presentInInventory(hcc, msgs));
				first.append("':", null);
				text.add(first);
			}

			for (IRunic candidate : candidates)
				text.add(IRunic.Util.presentRunic(msgs, candidate));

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

		private void solve2(T iwr, IRunic runic) {
			buildCoreSolver(iwr, runic).solve();
			gdxGame.putStatusPanel(ae, true, false);
			gdxGame.requestRendering();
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
					if (w == null)
						continue;
					final IRunics runics = w.getRunics();
					if (runics != null && runics.hasPositiveRunic())
						eligibles.add(w);
				}
			}
			return eligibles;
		}

		@Override
		protected AltarSolver<Color> buildCoreSolver(IWeapon t, IRunic runic) {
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
				if (!w.eligibleToReceiveRunics() || w.isCursed())
					continue;
				final IRunics runics = w.getRunics();
				if (runics != null && runics.hasPositiveRunic())
					eligibles.add(w);
			}
			return eligibles;
		}

		@Override
		protected AltarSolver<Color> buildCoreSolver(ItemWithRunics t, IRunic runic) {
			return new AltarSolver.WarOrChaosAltarSolver<Color>(gdxGame, ae, altar, t, runic, false);
		}

	}
}
