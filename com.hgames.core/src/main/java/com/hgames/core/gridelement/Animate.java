package com.hgames.core.gridelement;

import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.ProtectionEffect;
import com.hgames.core.grid.Constants;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.lighting.LightSourceKind;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class Animate implements IAnimate {

	protected final IRace race;
	/* non-null iff a player */
	protected String name;
	/* Can be unfinalized for polymorphism */
	protected final MKind mkind;

	protected int x;
	protected int y;

	protected int health;
	protected int fullHealth;

	protected int delayModifier = 0;

	protected Team team;

	/**
	 * Used even for players. We record the (presumed) target of a player in there,
	 * so that allies of players can use it.
	 */
	protected final AI ai;
	protected final /* @Nullable */Attributes attrs;

	protected/* @Nullable */IGroup group;

	protected IInventory inventory;

	protected Level<?> level;

	private static final long serialVersionUID = -8298592408501369825L;

	/**
	 * An element, at {@code (0,0)}.
	 * 
	 * @param health
	 *            The element's starting (and maximum) health.
	 */
	public Animate(IRace race, /* @Nullable */ String name, MKind mkind, int health, Team team, AI ai,
			/* @Nullable */ Attributes attrs) {
		this.race = race;
		this.name = name;
		this.mkind = mkind;
		this.x = 0;
		this.y = 0;
		this.health = health;
		this.fullHealth = health;
		this.team = team;
		assert ai != null;
		this.ai = ai;
		this.attrs = attrs == null ? Attributes.newEmpty(mkind) : attrs;
	}

	@Override
	public IRace getRace() {
		return race;
	}

	@Override
	public final boolean hasLevel() {
		return level != null;
	}

	@Override
	public final /* @Nullable */ Level<?> getLevel() {
		return level;
	}

	@Override
	public MKind getMonsterKind() {
		return mkind;
	}

	@Override
	public int getPreferredAttackDistance() {
		if (isPlayer()) {
			Global.errLog(Tags.GAME, "getPreferredAttackDistance should not be called on a player");
			return 1;
		}

		if (attrs == null || attrs.spellBook == null)
			/* Not a spellcaster */
			return 1;

		if (attrs.hasBloodLust())
			/* Blood lusted spell casters go to contact! */
			return 1;

		int sum = 0;
		int nb = 0;

		for (Spell spell : attrs.spellBook.getSpells()) {
			sum += (spell.getCastDistance(this) / 2);
			nb++;
		}

		return nb == 0 ? 1 : Math.max(1, sum / nb);
	}

	@Override
	public boolean isMostlyContactFighter() {
		if (isPlayer()) {
			Global.errLog(Tags.GAME, "isMostlyContactFighter should not be called on a player");
			/* Whatever */
			return false;
		}

		if (attrs == null || attrs.spellBook == null)
			/* Not a spellcaster */
			return true;

		/*
		 * That was the point of this method: dragons have a spell but are nonetheless
		 * mostly contact fighters. Note that testing if the book has multiple spells
		 * doesn't work, because adult dragons have other spells than the BREATH.
		 */
		if (attrs.spellBook.hasSpell(SpellKind.DRAGON_BREATH))
			return true;

		return mkind == MKind.YOUNG_VAMPIRE;
	}

	@Override
	public int getDelay() {
		return race.getDelay() + delayModifier;
	}

	@Override
	public double getSightDistance() {
		final double base = race.getSightDistance();
		return base + (inventory == null ? 0 : (inventory.getSight() * RingKind.SIGHT_MULTIPLIER));
	}

	@Override
	public final int getThrowCastDistance() {
		return (int) Math.ceil(getSightDistance());
	}

	@Override
	public int getX() {
		return x;
	}

	@Override
	public int getY() {
		return y;
	}

	@Override
	public final Coord toCoord() {
		return Coord.get(getX(), getY());
	}

	@Override
	public void setXY(int x, int y) {
		this.x = x;
		this.y = y;
	}

	@Override
	public final boolean setCoord(Coord c) {
		setXY(c.x, c.y);
		return true;
	}

	@Override
	public boolean setX(int x) {
		this.x = x;
		return true;
	}

	@Override
	public boolean setY(int y) {
		this.y = y;
		return true;
	}

	@Override
	public boolean ensureCoord(int ensuredX, int ensuredY) {
		final boolean result = this.x == ensuredX && this.y == ensuredY;
		setX(ensuredX);
		setY(ensuredY);
		return result;
	}

	@Override
	public void setLevel(Level<?> level) {
		this.level = level;
	}

	@Override
	public boolean ensureLevel(Level<?> l) {
		final boolean result = this.level == l;
		this.level = l;
		return result;
	}

	@Override
	public boolean isPlayer() {
		return mkind == MKind.PLAYER;
	}

	@Override
	public int getHealth() {
		return health;
	}

	@Override
	public int getHealthAndProtection() {
		final ProtectionEffect pe = attrs.getProtectionEffect();
		// Math.max is a defense
		return getHealth() + (pe == null ? 0 : Math.max(0, pe.getAbsorb()));
	}

	@Override
	public int getFullHealth() {
		return fullHealth;
	}

	@Override
	public IColor getLightColor() {
		final AnimateLightSourceKind alsk = getMonsterKind().getLightSourceKind();
		return alsk == null ? null : alsk.getColor();
	}

	@Override
	public int getLightIntensity() {
		final AnimateLightSourceKind alsk = getMonsterKind().getLightSourceKind();
		return alsk == null ? 0 : alsk.getIntensity();
	}

	@Override
	public LightSourceKind getLightSourceKind() {
		return LightSourceKind.ANIMATE;
	}

	@Override
	public final boolean isAt(Coord c) {
		return x == c.x && y == c.y;
	}

	@Override
	public boolean isDead() {
		return health <= 0;
	}

	@Override
	public boolean isFlying() {
		return mkind.isFlying();
	}

	@Override
	public boolean isImmuneTo(RunicKind rk, boolean considerDynamics) {
		switch (rk) {
		case POISON:
			if (considerDynamics && attrs != null && attrs.hasEffect(EffectKind.POISON_IMMUNE))
				return true;
			break;
		case DRAGON_SLAYING:
		case FORCE:
		case LIGHTNING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case QUIETUS:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
		case VANILLA:
			break;
		}
		return getRace().isImmuneTo(rk);
	}

	@Override
	public final AITKind getAITKind() {
		return AITKind.ANIMATE;
	}

	@Override
	public char getSymbol() {
		return isDead() ? Constants.CORPSE : mkind.getSymbol();
	}

	@Override
	public Team getTeam() {
		return team;
	}

	@Override
	public/* @Nullable */IGroup getGroup() {
		return group;
	}

	@Override
	public void setFullHealth(int fh) {
		this.fullHealth = fh;
	}

	@Override
	public void setHealth(int h) {
		if (h <= fullHealth)
			this.health = h;
		else {
			Global.errLog(Tags.GAME, "Trying to set " + this + "'s health to " + h + ", but its full health is "
					+ fullHealth + ", hence clamping it.");
			this.health = fullHealth;
		}
	}

	@Override
	public void dealDamage(int amount, boolean useProtectionIfAny) {
		if (amount < 0)
			Global.errLog(Tags.COMBAT, "Dealing a negative amount of damages: " + amount + ". Weird, but doing it.");
		final ProtectionEffect pe = useProtectionIfAny ? attrs.getProtectionEffect() : null;
		if (pe == null)
			this.health -= amount;
		else {
			final int absorb = pe.getAbsorb();
			final int reduction = Math.min(amount, absorb);
			pe.addToAbsorb(-reduction);
			if (pe.shouldBeRemoved())
				attrs.removeEffect(EffectKind.PROTECTION);
			this.health -= (amount - reduction);
		}
	}

	@Override
	public void setGroup(IGroup group) {
		this.group = group;
	}

	@Override
	public void setTeam(Team team) {
		this.team = team;
	}

	@Override
	public final void kill() {
		this.health = 0;
	}

	@Override
	public AI getAI() {
		return ai;
	}

	@Override
	public Attributes getAttributes() {
		return attrs;
	}

	@Override
	public IInventory getInventory() {
		return inventory;
	}

	@Override
	public void setInventory(IInventory i) {
		assert i != null;
		this.inventory = i;
	}

	@Override
	public boolean triggersTelepathy() {
		return !isDead() && getMonsterKind() != MKind.PLAYER;
	}

	@Override
	public final AttackerKind getAttackerKind() {
		return AttackerKind.ANIMATE_ELEMENT;
	}

	@Override
	public final IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.ANIMATE;
	}

	@Override
	public final Object toFGColorProvider() {
		return this;
	}

	@Override
	public/* @Nullable */IGuardable toIGuardable() {
		return isDead() ? IGuardable.GUARDABLE_CORPSE : null;
	}

	@Override
	public final RightPartKind getRightPartKind() {
		return RightPartKind.ANIMATE_ELEMENT;
	}

	@Override
	public final MovableKind getMovableKind() {
		return MovableKind.ANIMATE;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String toString() {
		final StringBuilder result = new StringBuilder();
		result.append(getMonsterKind());
		result.append(" (");
		result.append(getSymbol());
		result.append(") at ");
		result.append(x);
		result.append(",");
		result.append(y);
		result.append(" [");
		result.append(health);
		result.append("/");
		result.append(fullHealth);
		result.append("]");
		result.append(" at depth " + (level == null ? "?" : level.depth) + " ");
		result.append("(ai:" + ai.toString() + ")");
		result.append(" ");
		if (Global.EXTRA_DEBUG) {
			final List<Coord> path = ai.getPath();
			if (path != null)
				result.append(" " + path.toString() + " ");
		}
		result.append(Integer.toHexString(hashCode()));
		return result.toString();
	}

}