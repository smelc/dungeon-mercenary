'''
Created on Apr 18, 2018

@author: churlin
'''

import re

from hbuilder import hlib

def check_starting_depth(continue_):
    """
        :param continue_: Whether --continue was specified
    """
    assert isinstance(continue_, bool)
    level_src = "com.hgames.core/src/main/java/com/hgames/core/level/Level.java"
    hlib.file_to_strings(level_src)

    content = hlib.file_to_strings(level_src)
    assert isinstance(content, list)
    assert all(isinstance(x, str) for x in content)
    for line in content:
        if "public static final int STARTING_DEPTH" not in line:
            continue
        m = re.match('.*public static final int STARTING_DEPTH = (.*);', line)
        if m is None:
            raise Exception("regexp didn't match line: " + line)
        starting_depth = m.group(1)
        print("STARTING_DEPTH is " + starting_depth)
        if "1" == starting_depth:
            return
        else:
            if continue_:
                print("But it's okay because --continue was specified.")
                return
            raise Exception("STARTING_DEPTH is %s, whereas 1 is expected: --continue should be specified" %\
                            starting_depth)
    raise Exception("Could not extract STARTING_DEPTH from " + level_src)
