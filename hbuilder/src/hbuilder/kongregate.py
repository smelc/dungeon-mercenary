'''
Created on Apr 23, 2018

@author: churlin
'''

from hbuilder import constants, hlib, publisher
import os, shutil

class Kongregate(publisher.Publisher):

    # Part of the Publisher API
    def init(self):
        self.name = "kongregate"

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
        build_dir = self.get_build_dir()
        hlib.ensure_empty_dir(build_dir)
        print("Created " + kong_zip)
        hlib.move_file_to_dir(kong_zip, build_dir)
        hlib.copy_file_to_dir(os.path.join(constants.HTML_PROJECT, "war", "index-kongregate.html"), build_dir)
        print(build_dir + "/ is ready")

    # Part of the Publisher API
    def clean(self, clean_all):
        assert isinstance(clean_all, bool)
        hlib.delete_dir_if_exists(self.get_build_dir())

    # Part of the Publisher API
    def www(self):
        pass