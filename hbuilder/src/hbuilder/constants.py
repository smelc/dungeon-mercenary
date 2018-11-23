'''
Created on Apr 18, 2018

@author: churlin
'''

import os

BUILD_DIR = "build"
GAMES = ["dm", "rve"]
HTML_PROJECT = "com.hgames.gdx.html"
WEBSITE_DIRECTORY = "www"
WEBSITE_SOURCE = "www-src"
WEBSITE_DM_MAIN_FILE = "middle.markdown"

_RELEASES_DIRECTORY = os.path.join(WEBSITE_DIRECTORY, "releases")

def _get_release_dir(game):
    assert isinstance(game, str)
    return os.path.join(_RELEASES_DIRECTORY, game)