#!/bin/bash

if [ "$#" -eq 0 ]; then
    echo "Usage: ./autograder.sh MAXPOINTS"
    exit 1
fi

max=$1

echo "Autograding CSE 391 Homework"
echo "Grading with a max score of $max"
echo

for student in students/*; do
    if [ ! -d "$student" ]; then
        continue
    fi

    id=$(basename "$student")
    echo "Processing $id ..."

    if [ -f "$student/task1.sh" ]; then
        unmatched=$((cd "$student" && bash ./task1.sh) | diff -w expected.txt - | grep -c '[<>]')
        score=$((10#$max - 5 * unmatched))

        if [ "$score" -lt 0 ]; then
            score=0
        fi

        if [ "$unmatched" -eq 0 ]; then
            echo "$id has correct output"
        else
            echo "$id has incorrect output ($unmatched lines do not match)"
        fi
    else
        score=0
        echo "$id did not turn in the assignment"
    fi

    echo "$id has earned a score of $score / $max"
    echo
done
