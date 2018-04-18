#!/usr/bin/env python3
'''
Created on Apr 18, 2018

@author: smelC
'''

# Python
import re

# My libraries
from hbuilder.argparser import parser
from hbuilder import desktop, hlib, html5

args = parser.parse_args()

_CHECKS_DONE=False
VERSION=None

def _do_checks():
    if _CHECKS_DONE:
        # Nothing to do
        return
    _CHECKS_DONE = True
    

def _set_version():
    global VERSION
    if VERSION is not None:
        return  # Done already

    src_file = "com.hgames.core/src/main/java/com/hgames/core/Global.java"
    global_content = hlib.file_to_strings(src_file)
    assert isinstance(global_content, list)
    assert all(isinstance(x, str) for x in global_content)
    for line in global_content:
        if "public static final String VERSION" not in line:
            continue
        m = re.match('.*public static final String VERSION = "(.*)";', line)
        if m is None:
            raise Exception("regexp didn't match line: " + line)
        VERSION = m.group(1)
        print("Found VERSION: " + VERSION)
        return
    raise Exception("Could not extract VERSION from " + src_file)
    

def main():
    _set_version()
    if args.desktop_all:
        _do_checks()
        desktop.compile()
    if args.html5_all:
        _do_checks()
        html5.compile()

if __name__ == "__main__":
    main()