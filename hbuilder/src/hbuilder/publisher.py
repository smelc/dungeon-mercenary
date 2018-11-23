'''
Created on Apr 23, 2018

@author: churlin
'''

from hbuilder import constants, hlib

import os
import shutil

class Publisher() :

    def __init__(self, args, version):
        game = args.game
        assert game in constants.GAMES
        self.game = game
        assert isinstance(version, str)
        self.version = version
        desktop = args.desktop_all
        assert isinstance(desktop, bool)
        self.desktop = desktop
        html5 = args.html5_all
        assert isinstance(html5, bool)
        self.html5 = html5

        self.build_dir_is_fresh = False

    def get_build_dir(self):
        return os.path.join(constants.BUILD_DIR, self.name)

    def ensure_build_dir(self):
        build_dir = self.get_build_dir()
        if not self.build_dir_is_fresh:
            hlib.ensure_empty_dir(build_dir)
            self.build_dir_is_fresh = True
        return build_dir

    def put_html5_zip_in_build_dir(self, htmlpath):
        """
            :param htmlpath: Where the compiled html game is
            :return: The fullpath to the zip created
        """
        assert isinstance(htmlpath, str) and os.path.isdir(htmlpath)
        archive_filename = "%s-%s-%s" % (self.game, self.version, self.name)
        archive_ext = "zip"
        print("zip -r %s %s" % (archive_filename, htmlpath))
        # archive_file = archive_filename + "." + archive_ext
        publisher_zip = shutil.make_archive(archive_filename, archive_ext,
                                            None,
                                            htmlpath)
        build_dir = self.get_build_dir()
        hlib.ensure_empty_dir(build_dir)
        print("Created " + publisher_zip)
        hlib.move_file_to_dir(publisher_zip, build_dir)
        result= os.path.join(build_dir, archive_filename + "." + archive_ext)
        print("%s is ready" % result)
        return result