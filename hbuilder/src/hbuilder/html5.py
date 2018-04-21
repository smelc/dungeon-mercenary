'''
Created on Apr 18, 2018

Module to compile html5 versions

@author: churlin
'''

import os, shutil, tempfile

from hbuilder import constants, hlib


_EXTRA_FILES = ["index.html",
                "soundmanager2-jsmin.js",
                "soundmanager2-setup.js",
                "styles.css",
                "refresh.png"]
_HTML_PROJECT = "com.hgames.gdx.html"
_KONG_DIR = "kongregate-build"


def _clean_build_files():
    hlib.delete_dir_if_exists(os.path.join(_HTML_PROJECT, "gwt-unitCache"))
    hlib.delete_dir_if_exists(os.path.join(_HTML_PROJECT, "build"))


def _get_destination_dir(game):
    return os.path.join(constants.WEBSITE_DIRECTORY, game)


def _fill_directory(builddir):
    assert isinstance(builddir, str)
    assert os.path.exists(builddir) and os.path.isdir(builddir)
    for extra_file in _EXTRA_FILES:
        src = os.path.join(_HTML_PROJECT, "war", extra_file)
        print("cp %s %s/." % (src, builddir))
        shutil.copy(src, builddir)

    hlib.copy_directory(os.path.join(_HTML_PROJECT, "war", "assets"),
                        os.path.join(builddir, "assets"))

    hlib.copy_directory(os.path.join(_HTML_PROJECT, "build", "gwt", "out", "html"),
                        os.path.join(builddir, "html"))

    src = os.path.join("com.hgames.gdx.closed", "assets", "at-icon-48x48.png")
    dest = os.path.join(builddir, "assets")
    print(dest)
    hlib.copy_file_to_dir(src, dest)


def _kongregate_build(game, version, htmlpath):
    """
        :param game: the game's acronym
        :param version: the game's version
        :param html: the directory where the html version lives
    """
    assert isinstance(game, str)
    assert isinstance(version, str)
    assert isinstance(htmlpath, str) and os.path.isdir(htmlpath)
    archive_filename = "%s-%s-kongregate" % (game, version)
    archive_ext = "zip"
    # archive_file = archive_filename + "." + archive_ext
    kong_zip = shutil.make_archive(archive_filename, archive_ext,
                                   None,
                                   htmlpath)
    print("Created " + kong_zip)
    hlib.ensure_empty_dir(_KONG_DIR)
    hlib.move_file_to_dir(kong_zip, _KONG_DIR)
    hlib.copy_file_to_dir(os.path.join(_HTML_PROJECT, "war", "index-kongregate.html"), _KONG_DIR)
    print(_KONG_DIR + "/ is ready")


def clean(game, clean_all):
    """
        :param game:
        :param clean_all:
    """
    assert game in constants.GAMES
    assert isinstance(clean_all, bool)

    print("html5: honoring --clean" + ("-all" if clean_all else ""))

    if clean_all:
        _clean_build_files()
    hlib.delete_dir_if_exists(_KONG_DIR)


def compile_(game, version, gradle):
    """
        :param game: the game's acronym
        :param version: the version number
        :param gradle: Whether to call gradle
    """
    assert isinstance(game, str)
    assert isinstance(version, str)
    assert isinstance(gradle, bool)
    destination_dir = _get_destination_dir(game)
    if os.path.exists(destination_dir):
        if not os.path.isdir(destination_dir):
            raise Exception(destination_dir + " should be a directory")
    else:
        os.mkdir(destination_dir)

    if gradle:
        _clean_build_files()

        gradle_dir = "gradle"
        hlib.check_exists(gradle_dir)
        hlib.check_exists(os.path.join(gradle_dir, "gradlew"))
        hlib.run_cmd(["./gradlew", "clean"], gradle_dir)
        gradle_task = ":%s:%s" % (_HTML_PROJECT, "compileGwt")
        hlib.run_cmd(["./gradlew", gradle_task], gradle_dir)
    else:
        print("Not compiling html5 version with gradle because --no-gradle was given")

    with tempfile.TemporaryDirectory() as tmpdir:
        _fill_directory(tmpdir)
        dest = os.path.join(_HTML_PROJECT, "pack")
        hlib.delete_dir_if_exists(dest)
        hlib.copy_directory(tmpdir, dest)
    print(dest + "/ is ready")

    _kongregate_build(game, version, dest)
    
