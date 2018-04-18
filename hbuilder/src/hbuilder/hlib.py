'''
Created on Apr 18, 2018

@author: churlin
'''

import os

def file_to_strings(path):
    """
        :param path: The path of the file to load
    """
    if not os.path.exists(path):
        raise Exception("%s doesn't exist" % path)
    with open(path) as f:
        return f.read().splitlines()
