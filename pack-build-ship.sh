#!/bin/bash

source common.sh

run cd com.hgames.gdx.html
run ./pack.sh
run cd ..

run ./build-www.sh

run ./ship-www-to-website.sh
