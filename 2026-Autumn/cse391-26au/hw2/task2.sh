#!/bin/bash

####################################
# Name: Donghun (James) Won
# CSE 391 - Autumn 2026
# Homework 2 - Task 2
####################################

function problem1 {
  # Type your answer to problem #1 below this line
  javac ParseColumn.java
}

function problem2 {
  # Type your answer to problem #2 below this line
  cat intro_survey.csv | java ParseColumn 1 > candies.txt
}

function problem3 {
  # Type your answer to problem #3 below this line
  grep -i 'chocolate' candies.txt
}

function problem4 {
  # Type your answer to problem #4 below this line
  grep -i -v 'chocolate' candies.txt
}

function problem5 {
  # Type your answer to problem #5 below this line
  tail -n +2 intro_survey.csv > intro_survey_no_header.csv
}

function problem6 {
  # Type your answer to problem #6 below this line
  tail -n1 intro_survey_no_header.csv | java ParseColumn 2
}

function problem7 {
  # Type your answer to problem #7 below this line
  wc -l intro_survey_no_header.csv
}

function problem8 {
  # Type your answer to problem #8 below this line
  java ParseColumn 4 < intro_survey_no_header.csv | grep -x "No" | wc -l
}

function problem9 {
  # Type your answer to problem #9 below this line
  tail -n +2 candies.txt | sort -f | uniq -i | wc -l
}
