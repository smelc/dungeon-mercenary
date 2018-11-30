#!/usr/bin/env python3
'''
Created on Apr 18, 2018

@author: smelC
'''

# Python
import re

# My libraries
from hbuilder.argparser import parser
from hbuilder import checks, constants, desktop, gamejolt, itch, hlib, html5, kongregate, ship, \
                     utils, wwwgen

args = parser.parse_args()

VERSION=None


def _set_version():
    global VERSION
    if VERSION is not None:
        return  # Done already

    src = "com.hgames.core/src/main/java/com/hgames/core/Global.java"
    content = hlib.file_to_strings(src)
    assert isinstance(content, list)
    assert all(isinstance(x, str) for x in content)
    for line in content:
        if "public static final String VERSION" not in line:
            continue
        m = re.match('.*public static final String VERSION = "(.*)";', line)
        if m is None:
            raise Exception("regexp didn't match line: " + line)
        VERSION = m.group(1)
        print("Found VERSION: " + VERSION)
        return
    raise Exception("Could not extract VERSION from " + src)
    

def main():
    _set_version()
    checks.check_java_version()

    do_desktop = args.desktop_all
    do_html5 = args.html5_all
    www = args.www

    publishers = [kongregate.Kongregate(args, VERSION),
                  gamejolt.GameJolt(args, VERSION),
                  itch.Itch(args, VERSION)]

    if args.clean or args.clean_all:
        hlib.delete_dir_if_exists(constants.BUILD_DIR)
        desktop.clean(args.game, args.clean_all)
        html5.clean(args.game, args.clean_all)
        for publisher in publishers:
            publisher.clean(args.clean_all)
        return

    build_code = do_desktop or do_html5
    htmlpath = None  # Path where the html build is done
    if build_code:
        checks.check_starting_depth(args.continue_, args.game)
        checks.check_game_input_processor(args.continue_)
        checks.check_demo(args.continue_)
    butler_args_args = []
    if do_desktop:
        butler_desktop = desktop.compile_(args, VERSION)
        assert isinstance(butler_desktop, list)
        assert all(isinstance(x, list) for x in butler_desktop)
        butler_args_args.extend(butler_desktop)
    if do_html5:
        checks.check_gwt_debug(args.continue_)
        htmlpath = html5.compile_(args.game, VERSION, not args.no_gradle)
    if build_code:
        for publisher in publishers:
            itch_zip = publisher.compile_(htmlpath)
            if publisher.name == "itch" and do_html5:
                butler_args_args.append([itch_zip, "%s/%s:html5" % ("hgames", utils.itch_name(args.game))])
    if www:
        wwwgen.compile_(args.game, VERSION)
        for publisher in publishers:
            publisher.www()
    print("butler builds to send:")
    for butler_args in butler_args_args:
        print("  %s" % " ".join(butler_args))
    if args.butler:
        for butler_args in butler_args_args:
            assert isinstance(butler_args, list)
            assert all(isinstance(x, str) for x in butler_args)
            cmd = ["butler", "push"]
            cmd.extend(butler_args)
            hlib.run_cmd(cmd)
    else:
        print("but not sending them because --butler wasn't given")
    if args.ship_website:
        ship.ship_to_website()
    if args.serve:
        cmd = ["python3", "-m", "http.server"]
        served_dir = html5._get_destination_dir(args.game)
        print("Serving " + served_dir)
        hlib.run_cmd(cmd, served_dir)

if __name__ == "__main__":
    main()
