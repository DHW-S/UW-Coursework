#!/bin/bash

####################################
# Name: Donghun (James) Won
# CSE 391 - Autumn 2026
# Homework 6
####################################

problem9() {
    grep -E "200" common_log
}

problem10() {
    grep -E '" 200 ' common_log
}

problem11() {
    grep -E "\+http[^)]*bot[^)]*\)" common_log
}

problem12() {
    grep -Eo "\+http[^)]*bot[^)]*\)" common_log | sort | uniq | wc -l
}
