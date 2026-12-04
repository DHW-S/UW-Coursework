#!/bin/bash

####################################
# Name: Donghun (James) Won
# CSE 391 - Autumn 2026
# Homework 6
####################################

problem1() {
    grep -E "[0-9]" names.txt
}

problem2() {
    grep -E "^[A-Za-z]{4}$" names.txt
}

problem3() {
    grep -E "^[A-Z][a-z]+ [A-Z][a-z]+$" names.txt
}
