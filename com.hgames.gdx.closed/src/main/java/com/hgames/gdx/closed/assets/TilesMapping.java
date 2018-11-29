package com.hgames.gdx.closed.assets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.utils.Array;
import com.hgames.core.Global;
import com.hgames.rhogue.Tags;

/**
 * Instances of this class are built automatically by reading
 * {@code *tiles_mapping.json} files.
 * 
 * @author smelC
 */
// name of the class is (JSON-DEPENDENT)
public class TilesMapping {

	private /*@gwtfinal*/ Array<Bucket> tiles; // (JSON-DEPENDENT)
	private transient Map<String, Bucket> asMap;
	private transient String filepath;

	// Must be public for GWT reflection
	public TilesMapping() {
		this.tiles = new Array<Bucket>(Bucket.class);
	}

	/**
	 * @param filename
	 *            The path of the file from which {@code this}.
	 */
	void setFilepath(String filename) {
		this.filepath = filename;
	}

	/**
	 * @param acc
	 */
	public void addFilenames(Collection<String> acc) {
		if (tiles == null)
			return;
		final int sz = tiles.size;
		for (int i = 0; i < sz; i++) {
			final Bucket bucket = tiles.get(i);
			if (bucket.file == null)
				Global.errLog(Tags.ASSETS, "Entry in " + filepath + " has no \"file\" field");
			else
				acc.add(bucket.file);
		}
	}

	/**
	 * @param filepath
	 *            The name of the tiles_mapping.json file (for debug)
	 */
	public /* @Nullable */ Map<String, Bucket> asMap() {
		if (asMap == null && tiles != null) {
			asMap = new HashMap<String, Bucket>();
			final int sz = tiles.size;
			for (int i = 0; i < sz; i++) {
				final Bucket bucket = tiles.get(i);
				if (bucket.name == null)
					Global.errLog(Tags.ASSETS, "Entry in " + filepath + " has no \"name\" field");
				else {
					final Bucket inThere = asMap.put(bucket.name, bucket);
					if (inThere != null)
						Global.errLog(Tags.ASSETS,
								"There are two tiles entries named " + bucket.name + " in " + inThere.file + ". Keeping the last one.");
				}
			}
		}
		return asMap;
	}

	/** @return The path from which {@code this} was loaded */
	public String getFilepath() {
		return filepath;
	}

	/** @return The filename from which {@code this} was loaded */
	public String getFilename() {
		final int idx = filepath.lastIndexOf('/');
		if (idx < 0) return filepath;
		else { assert false; return filepath.substring(idx + 1, filepath.length()); }
	}

	/**
	 * A DEBUG method.
	 * 
	 * @return The available names.
	 */
	public List<String> getNames() {
		final List<String> result = new ArrayList<String>();
		if (tiles != null) {
			final int sz = tiles.size;
			for (int i = 0; i < sz; i++)
				result.add(tiles.get(i).name);
		}
		return result;
	}

	/* For GWT Json reading */
	public void setTiles(Array<Bucket> ts) {
		this.tiles = ts;
	}

	/** @return The number of mappings */
	public int size() {
		return tiles == null ? 0 : tiles.size;
	}

	/**
	 * @author smelC
	 */
	// Whole class is (JSON-DEPENDENT)
	public static class Bucket {

		/** The name of the tile */
		public String name;
		/** The name of the file where this tile lives */
		public String file;
		/** The width of the tile */
		public int w;
		/** The height coordinate of the tile */
		public int h;
		/** The x coordinate of the tile */
		public int x;
		/** The y coordinate of the tile */
		public int y;

		// Must be public for GWT reflection
		public Bucket() {
			
		}

		@Override
		public String toString() {
			return "name:" + name + " file:" + file + " w:" + w + " h: " + h + " x:" + x + "y:" + y;
		}

	}

}
