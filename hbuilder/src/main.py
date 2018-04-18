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

_CHECKS_DONE=False
VERSION=None

def _do_checks():
    global _CHECKS_DONE
    if _CHECKS_DONE:
        # Nothing to do
        return
    _CHECKS_DONE = True
    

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
    build_code = args.desktop_all or args.html5_all
    if build_code:
        checks.check_starting_depth(args.continue_)
        checks.check_game_input_processor(args.continue_)
    if args.desktop_all:
        _do_checks()
        desktop.compile()
    if args.html5_all:
        _do_checks()
        html5.compile()

if __name__ == "__main__":
    main()