'''
Created on Apr 23, 2018

@author: churlin
'''

from hbuilder import constants, hlib, publisher
import os

class Kongregate(publisher.Publisher):

    def __init__(self, args, version):
        publisher.Publisher.__init__(self, args, version)
        self.name = "kongregate"

    # Part of the Publisher API
    def compile_(self, htmlpath):
        if not self.html5:
            return
        assert htmlpath is None or isinstance(htmlpath, str)
        assert isinstance(htmlpath, str)
        self.put_html5_zip_in_build_dir(htmlpath)
        build_dir = self.get_build_dir()
        assert os.path.isdir(htmlpath)
        hlib.copy_file_to_dir(os.path.join(constants.HTML_PROJECT, "war", "index-kongregate.html"), build_dir)
        print(build_dir + "/ is ready")

    # Part of the Publisher API
    def clean(self, clean_all):
        assert isinstance(clean_all, bool)
        hlib.delete_dir_if_exists(self.get_build_dir())

    # Part of the Publisher API
    def www(self):
        pass