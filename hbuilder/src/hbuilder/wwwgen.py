'''
Created on Apr 23, 2018

@author: churlin
@brief: File to generate the website
'''

from hbuilder import hlib
from hbuilder.constants import WEBSITE_SOURCE, WEBSITE_DIRECTORY, WEBSITE_DM_MAIN_FILE

import os, shutil, tempfile

_CHANGELOG_FILENAME = "changelog"
_END_HTML = "end.html"
_SCREENSHOTS_HTML = "screenshots.html"
_START_HTML = "start.html"
_DM_MAIN_HTML = "dm.html"


def _generate_screenshots():
    """
        :return: The path to the screenshots html file
    """
    thumbnail_sz = 384
    i = 0
    j = 0
    images_per_row = 3
    screenshots_src_dir = os.path.join("screenshots", "website")
    screenshots_dest_dir = os.path.join(WEBSITE_DIRECTORY, "images")
    hlib.check_exists(screenshots_src_dir)
    screenshots_html_filepath = os.path.join(WEBSITE_SOURCE, _SCREENSHOTS_HTML)
    print("Writing " + screenshots_html_filepath)
    with open(screenshots_html_filepath, 'w') as screenshots:
        screenshots.write("""<TABLE align="center">\n""")
        for filename in os.listdir(screenshots_src_dir):
            filepath = os.path.join(screenshots_src_dir, filename)
            if not os.path.isfile(filepath):
                continue
            if i == images_per_row:
                i = 0
                screenshots.write("\n</TR>")
            if 0 < j:
                screenshots.write("\n")
            if 0 == i:
                screenshots.write("<TR>\n")

            hlib.copy_file_to_dir(filepath, screenshots_dest_dir)
            thumb_file = "thumbnail_" + filename
            cmd = ["convert", filepath,
                   "-resize", "%dx%d" % (thumbnail_sz, thumbnail_sz),
                   os.path.join(screenshots_dest_dir, thumb_file)]
            hlib.run_cmd(cmd)
            screenshots.write("""<TD><a alt="Screenshot %d" href="images/%s"><img alt="Thumbnail of screenshot %d" src="images/%s"></a></TD>"""\
                              % (j, filename, j, thumb_file))

            i += 1
            j += 1
        screenshots.write("\n</TR>\n</TABLE>")
    return screenshots_html_filepath


def _generate_dm_main_page(version):
    src = os.path.join(WEBSITE_SOURCE, _START_HTML)
    dest = os.path.join(WEBSITE_DIRECTORY, _DM_MAIN_HTML)
    print("cp %s %s" % (src, dest))
    shutil.copyfile(src, dest)

    with tempfile.NamedTemporaryFile() as main_gpped,\
            tempfile.NamedTemporaryFile() as main_html:
        cmd = ["gpp", "-DWEBSITE=true", "-DVERSION=%s" % version, "-I" + WEBSITE_SOURCE,
               "-H", os.path.join(WEBSITE_SOURCE, WEBSITE_DM_MAIN_FILE),
               "-o", main_gpped.name
               ]
        # Apply gpp to generate alternate markdown file
        hlib.run_cmd(cmd)
        # Compile alternate markdown-file
        cmd = ["pandoc", main_gpped.name, "-o", main_html.name + ".html"] 
        hlib.run_cmd(cmd)
        # Extend dest
        hlib.append_file_to_file(main_html.name + ".html", dest)
        hlib.append_file_to_file(os.path.join(WEBSITE_SOURCE, _END_HTML), dest)


def _generate_generic(name):
    """
        Generate the HTML of a generic markdown file, that doesn't need gpp
        preprocessing

        :param: the extension less name of the file
    """
    src = os.path.join(WEBSITE_SOURCE, _START_HTML)
    dest = os.path.join(WEBSITE_DIRECTORY, name + ".html")
    print("cp %s %s" % (src, dest))
    shutil.copyfile(src, dest)

    with tempfile.NamedTemporaryFile() as compiled_name:
        tmphtml = compiled_name.name + ".html"
        cmd = ["pandoc", os.path.join(WEBSITE_SOURCE, name + ".markdown"),
               "-o", tmphtml]
        hlib.run_cmd(cmd)
        hlib.append_file_to_file(tmphtml, dest)

    hlib.append_file_to_file(os.path.join(WEBSITE_SOURCE, _END_HTML), dest)


def compile_(game, version):
    _generate_screenshots()
    _generate_dm_main_page("18-04-30")  # Last DM release
    _generate_generic(_CHANGELOG_FILENAME)
    _generate_generic("index")
                          
