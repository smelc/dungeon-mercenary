package com.hgames.core.gridelement.wall;

import java.util.EnumSet;

import com.hgames.core.Utils;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.item.IRunic.RunicKind;

/**
 * @author smelC
 */
public enum ForgeKind implements IFGColorProvider {
	HUMAN_FORGE, ELF_FORGE, DWARF_FORGE;

	private static final EnumSet<RunicKind> HUMAN_FORGE_DOMAIN;

	private static final EnumSet<RunicKind> ELF_FORGE_DOMAIN;

	private static final EnumSet<RunicKind> DWARF_FORGE_DOMAIN;

	static {
		HUMAN_FORGE_DOMAIN = EnumSet.noneOf(RunicKind.class);
		ELF_FORGE_DOMAIN = EnumSet.noneOf(RunicKind.class);
		DWARF_FORGE_DOMAIN = EnumSet.noneOf(RunicKind.class);

		ELF_FORGE_DOMAIN.add(RunicKind.PARALYSIS);
		ELF_FORGE_DOMAIN.add(RunicKind.QUIETUS);

		DWARF_FORGE_DOMAIN.add(RunicKind.DRAGON_SLAYING);
		DWARF_FORGE_DOMAIN.add(RunicKind.FORCE);
		DWARF_FORGE_DOMAIN.add(RunicKind.ORC_N_GOBS_N_TROLLS_SLAYING);
		DWARF_FORGE_DOMAIN.add(RunicKind.UNDEAD_SLAYING);

		HUMAN_FORGE_DOMAIN.add(RunicKind.VAMPIRISM);
		HUMAN_FORGE_DOMAIN.add(RunicKind.LIGHTNING);
		HUMAN_FORGE_DOMAIN.add(RunicKind.POISON);
	}

	public int getMeltingCharges() {
		switch (this) {
		case DWARF_FORGE:
			return 3;
		case ELF_FORGE:
			return 2;
		case HUMAN_FORGE:
			return 1;
		}
		throw Utils.newUnmatchedISE(this);
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.FORGE;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	public static EnumSet<RunicKind> getDomain(ForgeKind fk) {
		switch (fk) {
		case DWARF_FORGE:
			return DWARF_FORGE_DOMAIN;
		case ELF_FORGE:
			return ELF_FORGE_DOMAIN;
		case HUMAN_FORGE:
			return HUMAN_FORGE_DOMAIN;
		}
		throw Utils.newUnmatchedISE(fk);
	}
}
