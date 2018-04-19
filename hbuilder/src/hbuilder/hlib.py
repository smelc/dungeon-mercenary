'''
Created on Apr 18, 2018

@author: churlin
'''

import os
from subprocess import call
import zipfile


def add_filecontent_to_jar(filepath, extra_filename, extra_content):
    """
        :param filepath: a path to a zip/jar file
        :param extra_filename: a string which is the name of the file to add to filepath
        :param extra_content: the content of the file to create
    """
    check_exists(filepath)
    print("Adding %s with filename %s in %s" % (extra_content,
                                                extra_filename,
                                                filepath))
    zfile = zipfile.ZipFile(filepath, 'a')
    zfile.writestr(extra_filename, extra_content)
    error = zfile.testzip()
    if error is not None:
        raise Exception("Erroneous zip archive: %s. %s is wrong." % (filepath, error))
    zfile.close()


def check_exists(path):
    if not os.path.exists(path):
        raise Exception(path + " should exist")

def file_to_strings(path):
    """
        :param path: The path of the file to load
    """
    check_exists(path)
    with open(path) as f:
        return f.read().splitlines()


def run_cmd(cmdline, cwd=None):
    """
        :return: The return code
    """
    assert isinstance(cmdline, list)
    assert all(isinstance(x, str) for x in cmdline)
    print(" ".join(cmdline))
    return_code = call(cmdline, cwd=cwd)
    if return_code != 0:
        msg = "%s failed (while at %s)" % (" ".join(cmdline),
                                           os.getcwd() if cwd is None else cwd)
        raise Exception(msg)
    return return_code


def write_file(filepath, content):
    """
        :param filepath: What to write
        :param content: Where to write
    """
    assert isinstance(filepath, str)
    assert isinstance(content, str)
    with open(filepath, 'w') as f:
        f.write(content)
        print("Written " + filepath)