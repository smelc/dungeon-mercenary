'''
Created on Nov 23, 2018

@author: churlin
'''

from hbuilder import hlib, publisher

class Itch(publisher.Publisher):

    def __init__(self, args, version):
        publisher.Publisher.__init__(self, args, version)
        self.name = "itch"

    # Part of the Publisher API
    def compile_(self, htmlpath):
        if not self.html5:
            return
        assert htmlpath is None or isinstance(htmlpath, str)
        assert isinstance(htmlpath, str)
        itch_zip = self.put_html5_zip_in_build_dir(htmlpath)
        return itch_zip

    # Part of the Publisher API
    def clean(self, clean_all):
        assert isinstance(clean_all, bool)
        hlib.delete_dir_if_exists(self.get_build_dir())

    # Part of the Publisher API
    def www(self):
        pass