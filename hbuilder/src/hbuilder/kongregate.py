'''
Created on Apr 23, 2018

@author: churlin
'''

from hbuilder import constants, hlib, publisher
import os, shutil

_KONG_DIR = "kongregate-build"

class Kongregate(publisher.Publisher):

    # Part of the Publisher API
    def compile_(self, htmlpath):
        if not self.html5:
            return
        assert htmlpath is None or isinstance(htmlpath, str)

        assert isinstance(htmlpath, str) and os.path.isdir(htmlpath)
        archive_filename = "%s-%s-kongregate" % (self.game, self.version)
        archive_ext = "zip"
        # archive_file = archive_filename + "." + archive_ext
        kong_zip = shutil.make_archive(archive_filename, archive_ext,
                                       None,
                                       htmlpath)
        print("Created " + kong_zip)
        hlib.ensure_empty_dir(_KONG_DIR)
        hlib.move_file_to_dir(kong_zip, _KONG_DIR)
        hlib.copy_file_to_dir(os.path.join(constants.HTML_PROJECT, "war", "index-kongregate.html"), _KONG_DIR)
        print(_KONG_DIR + "/ is ready")

    # Part of the Publisher API
    def clean(self, clean_all):
        assert isinstance(clean_all, bool)
        hlib.delete_dir_if_exists(_KONG_DIR)