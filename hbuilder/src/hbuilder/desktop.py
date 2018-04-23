'''
Created on Apr 18, 2018

Module to compile desktop versions

@author: churlin
'''

import json, shutil, os

from hbuilder import constants, hlib

_DESKTOP_PROJECT = "com.hgames.gdx.desktop"
_MAIN_CLASS = "com.hgames.gdx.desktop.DesktopLauncher"
_PACKR_JAR = "packr.jar"
_PACKR_PLATFORMS = [["windows32", "jdks/java-1.8.0-openjdk-1.8.0.131-1.b11.ojdkbuild.windows.x86.zip"],
                    ["windows64", "jdks/zulu8.15.0.1-jdk8.0.92-win_x64.zip"],
                    ["mac", "jdks/openjdk-1.7.0-u80-unofficial-macosx-x86_64-image.zip"]]


def _executable_name(game):
    assert isinstance(game, str)
    if game == "dm":
        return "DungeonMercenary"
    else:
        raise Exception("Unknown game: " + game)


def _get_jar_initial_location():
    return os.path.join(_DESKTOP_PROJECT, "build", "libs",
                        "%s-all.jar" % _DESKTOP_PROJECT)


def get_jar_final_location(game, version):
    """
        :param game: the game's acronym
        :param version: the game's version
        :return: where the game's standalone jar is put
    """
    release_dir = constants._get_release_dir(game)
    filename = "%s-%s.jar" % (game, version)
    return os.path.join(release_dir, filename)


def _get_packr_outputdir(platform):
    return "packr-build-%s" % platform


def _get_archive_filename(game, version, platform):
    assert isinstance(game, str)
    assert isinstance(version, str)
    assert isinstance(platform, str)
    return "%s-%s-%s" % (game, version, platform)


def _generate_packr_config(game, jar, platform, jdk):
    """
        :param jar: The path to the standalone jar
        :param jdk: The path to the jdk to use
        :return: The config's filepath
    """
    assert isinstance(game, str)
    assert isinstance(platform, str)
    assert isinstance(jdk, str)
    hlib.check_exists(jar)

    config = {}
    config["platform"] = platform
    config["jdk"] = jdk
    config["executable"] = _executable_name(game)
    config["classpath"] = [jar]
    config["removelibs"] = [jar]
    config["mainclass"] = _MAIN_CLASS
    config["vmargs"] = ["XmX1G"]
    config["minimizejre"] = "soft"  # hard crashes wine64 + windows64 (missing XML implementation: java.lang.ClassNotFoundException: com/sun/org/apache/xerces/internal/jaxp/DocumentBuilderFactoryImpl)
    config["output"] = _get_packr_outputdir(platform)

    json_data = json.dumps(config, indent=True, sort_keys=True)
    filepath = "packr-config-%s.json" % platform
    hlib.write_file(filepath, json_data)

    return filepath


def _packr(game, version, jar, platform, jdk):
    """
        Call packr to generate a standalone executable

        :param version:
        :param jar: The path to the standalone jar
        :param platform: The platform, one of windows32, windows64, or mac
    """
    assert isinstance(game, str)
    assert isinstance(version, str)
    assert isinstance(jar, str)
    assert isinstance(platform, str)
    assert isinstance(jdk, str)
    hlib.check_exists(jdk)
    configpath = _generate_packr_config(game, jar, platform, jdk)
    assert configpath is not None and isinstance(configpath, str)

    packr_cmdline = ["java", "-jar", _PACKR_JAR, configpath]
    hlib.run_cmd(packr_cmdline, None)
    output_dir = _get_packr_outputdir(platform)

    print("Generated %s executable in directory %s" % (platform, output_dir))

    archive_filename = _get_archive_filename(game, version, platform)  # No extension in there
    archive_ext = "zip"
    archive_file = archive_filename + "." + archive_ext

    # The full path to the jar produced by packr
    standalone_zip = shutil.make_archive(archive_filename, archive_ext,
                                         None,
                                         output_dir)
    print("Here's the zip: " + standalone_zip)
    final_destination = os.path.join(constants._get_release_dir(game), archive_file)
    hlib.delete_file_if_exists(final_destination)
    print("mv %s %s " % (standalone_zip, final_destination))
    shutil.move(standalone_zip, final_destination)
    print("Clean packr build directory:")
    cleaned = hlib.delete_dir_if_exists(output_dir)
    assert cleaned


def _packr_all(game, version, jar):
    """
        Call packr to generate standalone executables

        :param version:
        :param jar: The path of the standalone jar
    """
    hlib.check_exists(_PACKR_JAR)
    assert isinstance(version, str)
    assert isinstance(jar, str)
    for packr_data in _PACKR_PLATFORMS:
        _packr(game, version, jar, packr_data[0], packr_data[1])


def _packr_clean(game, clean_all):  # @UnusedVariable
    """
        :param game:
        :param clean_all:
    """
    assert game in constants.GAMES
    assert isinstance(clean_all, bool)

    for packr_data in _PACKR_PLATFORMS:
        platform = packr_data[0]
        output_dir = _get_packr_outputdir(platform)
        hlib.delete_dir_if_exists(output_dir)


def clean(game, clean_all):
    """
        :param game:
        :param clean_all:
    """
    assert game in constants.GAMES
    assert isinstance(clean_all, bool)

    if clean_all:
        gradle_dir = "gradle"
        hlib.check_exists(gradle_dir)
        hlib.check_exists(os.path.join(gradle_dir, "gradlew"))
        hlib.run_cmd(["./gradlew", "clean"], gradle_dir)
        hlib.delete_file_if_exists(_get_jar_initial_location())

    _packr_clean(game, clean_all)


def compile_(game, version, gradle, packr):
    """
        :param game:
        :param version:
        :param gradle: Whether to execute gradle
        :param packr: Whether to execute packr
    """
    assert isinstance(game, str)
    assert isinstance(version, str)
    assert isinstance(gradle, bool)
    gradle_dir = "gradle"
    hlib.check_exists(gradle_dir)
    hlib.check_exists(os.path.join(gradle_dir, "gradlew"))
    if gradle:
        hlib.run_cmd(["./gradlew", "clean"], gradle_dir)
        gradle_task = ":%s:%s" % (_DESKTOP_PROJECT, "shadowJar")
        hlib.run_cmd(["./gradlew", "--rerun-tasks", "--no-daemon", gradle_task], gradle_dir)
    else:
        print("Not compiling desktop jar with gradle because --no-gradle was given")
    jar_initial_location = _get_jar_initial_location()
    hlib.check_exists(jar_initial_location)
    hlib.add_filecontent_to_jar_or_zip(jar_initial_location, "VERSION", version)
    jar_destination = get_jar_final_location(game, version)
    hlib.run_cmd(["cp", jar_initial_location, jar_destination], None)
    if packr:
        _packr_all(game, version, jar_destination)
    else:
        print("Not generating standalone executables because --no-packr was given")