package com.hgames.core.title;

import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.title.Title;

/**
 * @author smelC
 * 
 * @param <I>
 */
public interface HTitle<I extends ILevelIdentifier> extends Title<I> {

	/** @return Whether to destroy something falling from {@code levelID} */
	public boolean destroyFallingFrom(I levelID);

	/** @return Whether falling this level makes you fall into the abyss and die */
	public boolean fallIntoTheAbyss(I levelID);

	public I getFirst();

	public TitleKind getKind();

	public Tier getTier(I levelID);

	/** @return The path to the {@code tiles_mapping.json} file to use */
	public String getTilesMappingFile();

	public boolean showsInfoPanel();

	public boolean showsInventoryBar();

	public boolean showItemCharacter();

	public boolean showsPermanentInventoryPanel();

	public boolean stackItemsInInventoryBar();

	public boolean useBriefMessages();

	/** @return Whether items can rust */
	public boolean useRust();

	boolean useClasses();

	boolean useVerticalStatusPanel();

}
