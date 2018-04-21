'''
Created on Apr 18, 2018

@author: churlin
'''

import os


GAMES = ["dm"]
WEBSITE_DIRECTORY = "www"

_RELEASES_DIRECTORY = os.path.join(WEBSITE_DIRECTORY, "releases")

def _get_release_dir(game):
    assert isinstance(game, str)
    return os.path.join(_RELEASES_DIRECTORY, game)