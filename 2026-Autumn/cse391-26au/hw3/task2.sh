#!/bin/bash

####################################
# Name: Donghun (James) Won
# CSE 391 - Autumn 2026
# Homework 3 - Task 2
####################################

function problem1 {
  # Type your answer to problem #1 below this line
  cut -d ',' -f 1 intro_survey_26au.csv
}

function problem2 {
  # Type your answer to problem #2 below this line
  cat intro_survey_26au.csv > combined_results.csv && tail -n +2 intro_survey_26sp.csv >> combined_results.csv
}

function problem3 {
  # Type your answer to problem #3 below this line
  tail -n +2 combined_results.csv | grep 'anything' -i -w | cut -d ',' -f 3 | grep 'cats' -i | wc -l
}

function problem4 {
  # Type your answer to problem #4 below this line
  tail -n +2 combined_results.csv | cut -d ',' -f 1 | sort -f | uniq -i -c | sort -n -r | head -n3
}

function problem5 {
  # Type your answer to problem #5 below this line
  # How many people that are not in CSE 351 have a favorite dinner that no one else that is not enrolled in CSE 351 chose in the combined_results.csv (case-insensitively)?
  tail -n +2 combined_results.csv | cut -d ',' -f 2,4 | grep ",No" -i | cut -d ',' -f 1 | sort -f | uniq -i -u | wc -l
}
