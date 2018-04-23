'''
Created on Apr 23, 2018

@author: churlin
'''

from hbuilder import constants, hlib

import os

class Publisher() :

    def __init__(self, game, version, desktop, html5):
        assert game in constants.GAMES
        self.game = game
        assert isinstance(version, str)
        self.version = version
        assert isinstance(desktop, bool)
        self.desktop = desktop
        assert isinstance(html5, bool)
        self.html5 = html5

        self.build_dir_is_fresh = False
        self.init()

    def get_build_dir(self):
        return os.path.join(constants.BUILD_DIR, self.name)

    def ensure_build_dir(self):
        build_dir = self.get_build_dir()
        if not self.build_dir_is_fresh:
            hlib.ensure_empty_dir(build_dir)
            self.build_dir_is_fresh = True
        return build_dir