'''
Created on Apr 23, 2018

@author: churlin
'''

from hbuilder import constants

_KONG_DIR = "kongregate-build"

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