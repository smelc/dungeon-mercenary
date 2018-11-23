'''
Created on Apr 23, 2018

@author: churlin
'''

from hbuilder import constants, desktop, hlib, publisher

import os, shutil

class GameJolt(publisher.Publisher):

    def __init__(self, args, version):
        publisher.Publisher.__init__(self, args, version)
        self.name = "gamejolt"

    # Part of the Publisher API
    def compile_(self, htmlpath):  # @UnusedVariable
        build_dir = self.get_build_dir()
        archive_filename = self._get_mac_linux_archive_extless_filename()
        zip_dir = os.path.join(build_dir, archive_filename)
        hlib.ensure_empty_dir(zip_dir)
        self.build_dir_is_fresh = True
        if self.desktop:
            standalone_jar = desktop.get_jar_final_location(self.game, self.version)
            hlib.copy_file_to_dir(standalone_jar, zip_dir)
            launch_sh = os.path.join(zip_dir, "launch.sh")
            with open(launch_sh, 'w') as launcher:
                # We forward argument ($@) from GameJolt's launcher, for credentials
                launcher.write("""#!/bin/sh

java -jar %s $@
""" % os.path.basename(standalone_jar))
            print("Written " + launch_sh)
            # Now generates a zip file containing the standalone zip file and the launcher
            ext = "zip"
            # Writes the archive in cwd()
            created = shutil.make_archive(archive_filename, ext,
                                          zip_dir, None) # None: no top-level directory
            print("Written " + created)
            # Move archive out of cwd()
            hlib.move_file_to_dir(created, build_dir)
            done = hlib.delete_dir_if_exists(zip_dir)
            assert done

    # Part of the Publisher API
    def clean(self, clean_all):  # @UnusedVariable
        hlib.delete_dir_if_exists(self.get_build_dir())

    # Part of the Publisher API
    def www(self):  # @UnusedVariable
        build_dir = self.ensure_build_dir()
        cmd = ["gpp", "-DGAMEJOLT=true", "-DVERSION=" + self.version, "-H",
               os.path.join(constants.WEBSITE_SOURCE, constants.WEBSITE_DM_MAIN_FILE),
               "-o",
               os.path.join(build_dir, constants.WEBSITE_DM_MAIN_FILE)]
        hlib.run_cmd(cmd, None)

    def _get_mac_linux_archive_extless_filename(self):
        return "%s-%s-mac-linux" % (self.game, self.version)