#!/usr/bin/env python3
'''
Created on Apr 18, 2018

@author: smelC
'''

# Python
import re

# My libraries
from hbuilder.argparser import parser
from hbuilder import checks, constants, desktop, gamejolt, hlib, html5, kongregate, ship, wwwgen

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

    do_desktop = args.desktop_all
    do_html5 = args.html5_all
    www = args.www

    publishers = [kongregate.Kongregate(args.game, VERSION, do_desktop, do_html5),
                  gamejolt.GameJolt(args.game, VERSION, do_desktop, do_html5)]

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
    if do_desktop:
        butler_args_args = desktop.compile_(args, VERSION)
        assert isinstance(butler_args_args, list)
        if args.butler:
            for butler_args in butler_args_args:
                print("butler arguments: " + " ".join(butler_args))
            for butler_args in butler_args_args:
                assert isinstance(butler_args, list)
                assert all(isinstance(x, str) for x in butler_args)
                cmd = ["butler", "push"]
                cmd.extend(butler_args)
                hlib.run_cmd(cmd)
    if do_html5:
        checks.check_gwt_debug(args.continue_)
        htmlpath = html5.compile_(args.game, VERSION, not args.no_gradle)
    if build_code:
        for publisher in publishers:
            publisher.compile_(htmlpath)
    if www:
        wwwgen.compile_(args.game, VERSION)
        for publisher in publishers:
            publisher.www()
    if args.ship_website:
        ship.ship_to_website()
    if args.serve:
        cmd = ["python3", "-m", "http.server"]
        served_dir = html5._get_destination_dir(args.game)
        print("Serving " + served_dir)
        hlib.run_cmd(cmd, served_dir)

if __name__ == "__main__":
    main()