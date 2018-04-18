'''
Created on Apr 18, 2018

@author: smelC
'''

import argparse

parser = argparse.ArgumentParser()
parser.add_argument("-c", "--continue", dest='continue_', default=False, action='store_true', help="specify to ignore questions")
parser.add_argument("--desktop-all", dest='desktop_all', default=False, action='store_true', help="specify to compile all desktop versions")
parser.add_argument("--html5-all", dest="html5_all", default=False, action='store_true', help="specify to compile all html5 versions")
parser.add_argument("-v", "--verbose", dest="verbose", default=False, action='store_true', help="output debug information")
