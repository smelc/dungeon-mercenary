'''
Created on Nov 23, 2018

@author: churlin
'''

def itch_name(game):
    """
        :return: The game's name in itch's URL
    """
    if "dm" == game:
        return "dungeon-mercenary"
    elif "rve" == game:
        return "rogue-vs-evil"
    else:
        raise Exception("Unknown game: " + game)