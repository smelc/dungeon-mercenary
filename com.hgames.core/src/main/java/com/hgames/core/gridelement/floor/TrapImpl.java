package com.hgames.core.gridelement.floor;

public final class TrapImpl implements Trap {

	protected final TrapKind kind;
	protected boolean known = false;

	private static final long serialVersionUID = -823238119723961375L;

	public TrapImpl(TrapKind kind) {
		this.kind = kind;
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.TRAP;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	@Override
	public TrapKind getTrapKind() {
		return kind;
	}

	@Override
	public boolean isKnown() {
		return known;
	}

	@Override
	public void setKnown() {
		known |= true;
	}

	@Override
	public char toDraw() {
		return '^';
	}

}
