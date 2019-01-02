'''
Created on Apr 18, 2018

@author: churlin
'''

import re
import os

from hbuilder import hlib

def check_java_version():
    return

    # In the past:
    if not "JAVA_HOME" in os.environ:
        value = "/usr/lib/jvm/jdk1.7.0_80"  # specified in gradle/gradle.properties too
        if not os.path.isdir(value):
            raise Exception("%s should be a directory" % value)
        print("Setting JAVA_HOME automatically to %s" % value)
        os.environ["JAVA_HOME"] = value
    print("Using JAVA_HOME: " + os.environ["JAVA_HOME"])


def check_game_input_processor(continue_):
    """
        :param continue_: Whether --continue was specified
    """
    assert isinstance(continue_, bool)
    src = "com.hgames.gdx.closed/src/main/java/com/hgames/gdx/closed/input/GameInputProcessor.java"
    content = hlib.file_to_strings(src)

    assert isinstance(content, list)
    assert all(isinstance(x, str) for x in content)
    for line in content:
        if "private static final Boolean ALLOW_COMMAND_MODE" not in line:
            continue
        m = re.match('.*private static final Boolean ALLOW_COMMAND_MODE = Boolean\.(.*);', line)
        if m is None:
            raise Exception("regexp didn't match line: " + line)
        allow = m.group(1)
        print("ALLOW_COMMANDE_MODE is " + allow)
        if "FALSE" == allow:
            return
        else:
            if continue_:
                print("But it's okay because --continue was specified.")
                return
            raise Exception("ALLOW_COMMANDE_MODE is %s, whereas FALSE is expected: --continue should be specified" %\
                            allow)
    raise Exception("Could not extract ALLOW_COMMANDE_MODE from " + src)


def check_demo(continue_):
    """
        :param continue_: Whether --continue was specified
    """
    assert isinstance(continue_, bool)
    src = "com.hgames.core/src/main/java/com/hgames/core/Global.java"
    content = hlib.file_to_strings(src)

    assert isinstance(content, list)
    assert all(isinstance(x, str) for x in content)
    for line in content:
        if "public static final boolean DEMO" not in line:
            continue
        m = re.match('.*public static final boolean DEMO = (.*);', line)
        if m is None:
            raise Exception("regexp didn't match line: " + line)
        allow = m.group(1)
        print("DEMO is " + allow)
        read = input("Is that okay (y/n) ?")
        if read[0].lower() == 'y':
            print("Read %s. Continuing." % read)
            return    
        else:
            raise Exception("Read %s. Stopping." % read)
    raise Exception("Could not extract DEMO from " + src)


def check_gwt_debug(continue_):
    """
        :param continue_: Whether --continue was specified
    """
    assert isinstance(continue_, bool)
    src = "com.hgames.gdx.html/src/main/java/com/hgames/gdx/html/GdxDefinition.gwt.xml"
    content = hlib.file_to_strings(src)

    assert isinstance(content, list)
    assert all(isinstance(x, str) for x in content)
    for line in content:
        if 'set-configuration-property name="com.hgames.core.global.debug' not in line:
            continue
        m = re.match('.*name="com.hgames.core.global.debug" value="(.*)"', line)
        if m is None:
            raise Exception("regexp didn't match line: " + line)
        allow = m.group(1)
        print("gwt debug is " + allow)
        if "FALSE" == allow:
            return
        else:
            if continue_:
                print("But it's okay because --continue was specified.")
                return
            raise Exception("gwt debug is %s, whereas FALSE is expected: --continue should be specified" %\
                            allow)
    raise Exception("Could not extract gwt debug from " + src)


def check_starting_depth(continue_, game):
    """
        :param continue_: Whether --continue was specified
    """
    assert isinstance(continue_, bool)
    assert isinstance(game, str)
    if "rve" == game:
        print("Not checking STARTING_DEPTH for RVE. It is irrelevant")
        return
    src = "com.hgames.core/src/main/java/com/hgames/core/title/%sTitle.java" % game.upper()
    content = hlib.file_to_strings(src)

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
    raise Exception("Could not extract STARTING_DEPTH from " + src)
