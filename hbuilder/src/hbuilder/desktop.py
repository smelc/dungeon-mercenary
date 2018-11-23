'''
Created on Apr 18, 2018

Module to compile desktop versions

@author: churlin
'''

import json, shutil, os

from hbuilder import constants, hlib, utils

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
    elif game == "rve":
        return "RogueVsEvil"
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


def _get_packr_outputdir(game, platform, config):
    """
        :param game:
        :param platform:
        :param config: If it's for packr config
    """
    assert isinstance(game, str)
    assert isinstance(platform, str)
    assert isinstance(config, bool)
    config = False
    if game == "dm" or config:
        return "packr-build-%s" % platform
    elif game == "rve":
        return "RogueVsEvil"
    else:
        raise Exception("Unknown game: " + game)


def _get_archive_filename(game, version, platform):
    assert isinstance(game, str)
    assert isinstance(version, str)
    assert isinstance(platform, str)
    if platform == "mac":
        platform = "osx"  # So that archive name matches butler's convention
    return "%s-%s-%s" % (game, version, platform)

def _get_butler_channel(platform):
    if platform == "mac":
        return "osx"
    elif platform == "windows32":
        return "windows-32"
    elif platform == "windows64":
        return "windows-64"
    else:
        raise Exception("Unrecognized packr platform: " + platform)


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
    config["output"] = _get_packr_outputdir(game, platform, True)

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
        :return: the list of arguments to give to `butler push`. A list of string.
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
    output_dir = _get_packr_outputdir(game, platform, False)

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
    channel = _get_butler_channel(platform)
    return [final_destination, "hgames/%s:%s" % (utils.itch_name(game), channel)]


def _packr_all(game, version, jar):
    """
        Call packr to generate standalone executables

        :param version:
        :param jar: The path of the standalone jar
        :return: a list of list of arguments to give to `butler push`. Each inner list
                 represents a configuration
    """
    hlib.check_exists(_PACKR_JAR)
    assert isinstance(version, str)
    assert isinstance(jar, str)
    result = []
    for packr_data in _PACKR_PLATFORMS:
        butler_args = _packr(game, version, jar, packr_data[0], packr_data[1])
        assert isinstance(butler_args, list)
        assert all(isinstance(x, str) for x in butler_args)
        print("Storing arguments for butler push command: " + " ".join(butler_args))
        result.append(butler_args)
    return result


def _packr_clean(game, clean_all):  # @UnusedVariable
    """
        :param game:
        :param clean_all:
    """
    assert game in constants.GAMES
    assert isinstance(clean_all, bool)

    for packr_data in _PACKR_PLATFORMS:
        platform = packr_data[0]
        output_dir = _get_packr_outputdir(game, platform)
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


def compile_(args, version):
    """
        :param args:
        :param version:
        :param gradle: Whether to execute gradle
        :param packr: Whether to execute packr
        :return: a list of list of arguments to give to `butler push`. Each inner list
                 represents a configuration
    """
    gradle = not args.no_gradle
    packr = not args.no_packr
    game = args.game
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
    butler_args_args = []
    # Add Linux butler arguments
    butler_args_args.append([jar_destination, "hgames/%s:%s" % (utils.itch_name(game), "linux")])
    if packr:
        butler_args_args.extend(_packr_all(game, version, jar_destination))
    else:
        print("Not generating standalone executables because --no-packr was given")
    return butler_args_args