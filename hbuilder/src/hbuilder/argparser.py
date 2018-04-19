'''
Created on Apr 18, 2018

@author: smelC
'''

import argparse

parser = argparse.ArgumentParser()
parser.add_argument("-c", "--continue", dest='continue_', default=False, action='store_true', help="specify to ignore questions")
parser.add_argument("--desktop-all", dest='desktop_all', default=False, action='store_true', help="specify to compile all desktop versions")
parser.add_argument("-g", "--game", dest="game", type=str, required=True, help='the game\'s short acronym. One of ["dm"]')
parser.add_argument("--html5-all", dest="html5_all", default=False, action='store_true', help="specify to compile all html5 versions")
parser.add_argument("-ng", "--no-gradle", dest="no_gradle", default=False, action='store_true', help="specify to skip gradle compilation (for debug)")
parser.add_argument("-np", "--no-packr", dest="no_packr", default=False, action='store_true', help="specify to skip packr compilation")
parser.add_argument("-v", "--verbose", dest="verbose", default=False, action='store_true', help="output debug information")
