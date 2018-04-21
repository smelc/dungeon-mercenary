#!/usr/bin/env python3
'''
Created on Apr 18, 2018

@author: smelC
'''

# Python
import re

# My libraries
from hbuilder.argparser import parser
from hbuilder import checks, desktop, hlib, html5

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
    if args.clean or args.clean_all:
        desktop.clean(args.game, args.clean_all)
        html5.clean(args.game, args.clean_all)
        return

    build_code = args.desktop_all or args.html5_all
    if build_code:
        checks.check_starting_depth(args.continue_)
        checks.check_game_input_processor(args.continue_)
    if args.desktop_all:
        desktop.compile_(args.game, VERSION, not args.no_gradle, not args.no_packr)
    if args.html5_all:
        checks.check_gwt_debug(args.continue_)
        html5.compile_(args.game, VERSION, not args.no_gradle)

if __name__ == "__main__":
    main()