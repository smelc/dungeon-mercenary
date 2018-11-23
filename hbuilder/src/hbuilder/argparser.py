'''
Created on Apr 18, 2018

@author: smelC
'''

import argparse

from hbuilder import constants

parser = argparse.ArgumentParser()
# No short option names, coz when there's one, the long name isn't shown in --help
parser.add_argument("--butler", dest='butler', default=False, action='store_true', help="whether to push to itch.io using butler")
parser.add_argument("--clean", dest='clean', default=False, action='store_true', help="specify to clean build files (but not the jar produced by gradle, nor gwt artifacts)")
parser.add_argument("--clean-all", dest='clean_all', default=False, action='store_true', help="specify to clean everything that can be produced by this program")
parser.add_argument("--continue", dest='continue_', default=False, action='store_true', help="specify to ignore questions")
parser.add_argument("--desktop-all", dest='desktop_all', default=False, action='store_true', help="specify to compile all desktop versions")
parser.add_argument(dest="game", type=str, choices=constants.GAMES, help='the game\'s short acronym. One of ["dm"]')
parser.add_argument("--html5-all", dest="html5_all", default=False, action='store_true', help="specify to compile all html5 versions")
parser.add_argument("--no-gradle", dest="no_gradle", default=False, action='store_true', help="specify to skip gradle compilation")
parser.add_argument("--no-packr", dest="no_packr", default=False, action='store_true', help="specify to skip packr compilation")
parser.add_argument("--serve", dest="serve", default=False, action='store_true', help="serve an http server on %s" % constants.WEBSITE_DIRECTORY)
parser.add_argument("--ship-website", dest="ship_website", default=False, action='store_true', help="send directory %s/ to " % constants.WEBSITE_DIRECTORY)
parser.add_argument("--verbose", dest="verbose", default=False, action='store_true', help="output debug information")
parser.add_argument("--www", dest="www", default=False, action='store_true', help="build the website")
