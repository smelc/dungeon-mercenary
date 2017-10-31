package com.hgames.gdx.closed.assets;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.SynchronousAssetLoader;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;

/**
 * @author smelC
 */
public class TextFileAssetLoader
		extends SynchronousAssetLoader<String, TextFileAssetLoader.TextFileParameter> {

	public TextFileAssetLoader(FileHandleResolver resolver) {
		super(resolver);
	}

	@Override
	public String load(AssetManager assetManager, String fileName, FileHandle file,
			TextFileParameter parameter) {
		return file.readString();
	}

	@SuppressWarnings("rawtypes")
	@Override
	public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file,
			TextFileParameter parameter) {
		return null;
	}

	/**
	 * @author smelC
	 */
	public static class TextFileParameter extends AssetLoaderParameters<String> {

		public TextFileParameter() {
			/* Nothing to do */
		}

	}
}
