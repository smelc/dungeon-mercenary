'''
Created on Apr 18, 2018

@author: churlin
'''

import os, shutil, zipfile
from subprocess import call


def append_file_to_file(file_containing_content, file_to_extend):
    """
        :param file_containing_content: The file whose content is gonna be poured in 'file_to_extend'
        :param file_to_extend: The file whose content is being augmented
    """
    check_exists(file_containing_content)
    check_exists(file_to_extend)
    print("cat %s >> %s" % (file_containing_content, file_to_extend))
    with open(file_to_extend, 'a') as handle, open(file_containing_content) as ro:
        handle.write(ro.read())


def add_filecontent_to_jar_or_zip(filepath, extra_filename, extra_content):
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


def copy_directory(src, dest):
    assert isinstance(src, str)
    assert isinstance(dest, str)
    print("cp %s -R %s" % (src, dest))
    shutil.copytree(src, dest)


def copy_file_to_dir(src, dest):
    assert os.path.isfile(src)
    assert os.path.isdir(dest)
    print("cp %s %s/." % (src, dest))
    shutil.copy(src, dest)


def check_exists(path):
    if not os.path.exists(path):
        raise Exception(path + " should exist")


def delete_dir_if_exists(location):
    if os.path.exists(location):
        print("rm -Rf " + location)
        shutil.rmtree(location)
        return True
    else:
        return False


def delete_file_if_exists(location):
    if os.path.exists(location):
        print("rm " + location)
        os.remove(location)


def ensure_empty_dir(location):
    """
        Makes sure that 'location' is an empty directory

        :param location:
    """
    if os.path.exists(location):
        print("rm -Rf " + location)
        shutil.rmtree(location)
    print("mkdir -p " + location)
    os.makedirs(location)  # should not fail because of directory already existing
    # we just removed it if it was the case


def file_to_strings(path):
    """
        :param path: The path of the file to load
    """
    check_exists(path)
    with open(path) as f:
        return f.read().splitlines()


def move_file_to_dir(src, dest):
    assert os.path.isfile(src)
    assert os.path.isdir(dest)
    dest_ = os.path.join(dest, os.path.basename(src))
    print("mv %s %s" % (src, dest_))
    shutil.move(src, dest_)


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