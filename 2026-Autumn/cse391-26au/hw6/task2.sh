#!/bin/bash

####################################
# Name: Donghun (James) Won
# CSE 391 - Autumn 2026
# Homework 6
####################################

problem4() {
    grep -E "^[A-Za-z0-9._-]{3,}$" usernames.txt
}

problem5() {
    grep -E "^[A-Za-z0-9]{1,16}@[a-z]+\.[a-z]{2,}$" emails.txt
}

problem6() {
    grep -E "^.{12,}$" passwords.txt | grep -E "[A-Z]" | grep -E "[a-z]" | grep -E "[0-9]"
}

problem7() {
    grep -E "^(5[0-9]{3}( [0-9]{4}){3}|4[0-9]{3}( [0-9]{4}){2} [0-9]{1,4})$" cards.txt
}

problem8() {
    grep -E "^(https?://)?([a-z]+\.)+[a-z]{2,}/?$" urls.txt
}
