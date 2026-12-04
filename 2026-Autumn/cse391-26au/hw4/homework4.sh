#!/bin/bash

####################################
# Name: Donghun (James) Won
# CSE 391 - Autumn 2026
# Homework 4
####################################

function print_link {
  echo "https://gitlab.cs.washington.edu/cse391/26au/hw4/wond2846" 
}

function problem1 {
  # Type your answer to problem #1 below this line
  git log -n1
}

function problem2 {
  # Type your answer to problem #2 below this line
  git diff HEAD~2 HEAD
}

function problem3 {
  # Type your answer to problem #3 below this line
  git blame Factorial.java
}
