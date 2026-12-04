#!/bin/bash

###############################
# Name: Donghun (James) Won
# CSE 391 - Autumn 2026
# Homework 8 - Task 1
###############################

problem1() {
    tar -xzvf hw8.tar.gz
}
problem2() {
    chmod uo+x README.md
}
problem3() {
    find . -type f -name "*.java" -print0 | xargs -0 chmod +r
}
problem4a() {
    find . -type f -name "*.html" -print0 | xargs -0 chmod u+rwx,g+r-wx,o+r-wx
}
problem4b() {
    find . -type f -name "*.html" -print0 | xargs -0 chmod 744
}
problem5() {
    sudo chgrp -R wheel .
}
problem6() {
    umask 377
}
problem7() {
    sudo cat /etc/ssh/sshd_config
}
