#!/bin/bash

####################################
# Name: Donghun (James) Won
# CSE 391 - Autumn 2026
# Homework 7 - Task 1
####################################

function problem1 {
  # Type your answer to problem #1 below this line
  sed -ri.bak 's/Insert Catchy Slogan Here/Supposed to be Catchy/g' GenerateSite.java
}

function problem2 {
  # Type your answer to problem #2 below this line
  sed -ri.bak 's/dirt/soil/gI' Products.java
}

function problem3 {
  # Type your answer to problem #3 below this line
  sed -r 's/ //g; s/([0-9]{4})/\1 /g; s/ $//' cards.txt
}

function problem4 {
  # Type your answer to problem #4 below this line
  sed -ri 's/^( *)public ([^();{}]+) ([A-Za-z0-9_$]+);/\1private \2 \3;/' Product.java Employee.java
}

function problem5 {
  # Type your answer to problem #5 below this line
  sed -ri 's/\/\* *(.*[^ ]) *\*\/[[:space:]]*$/\/\/ \1/; s/\/\* *\*\/ */\/\/ /' Products.java
}

function problem6 {
  # Type your answer to problem #6 below this line
  find -name '*.java' | xargs sed -ri 's/faang/24AndMe/gI'
}

function problem7 {
  # Type your answer to problem #7 below this line
  git log | sed -rn 's/^Author: *//p' | sort -uf > contributors.txt
}

function problem8 {
  # Type your answer to problem #8 below this line
  sed -rn 's/ <.*>//p' contributors.txt | sort -f | uniq -i
}

function problem9 {
  # Type your answer to problem #9 below this line
  sed -r 's/.* <([^ ]*)@[^ ]*>/\1@24AndMe.com/' contributors.txt | sort -uf
}
