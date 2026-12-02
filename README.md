# Algortithmic Cognitive Distortion Detector

A Java console application that analyzes journal entries and finds cognitive distortions (for example "I always fail" -> Overgeneralization).
It uses the ten distortion categories of David Burns and 147 trigger phrases.

Senior Project, American University in Bulgaria
Author: Ganimete Salihi
Supervisor: Vladimir Georgiev

## Requirements
    -Java Development Kit (JDK) 21 or newer.
    -No other libraries needed.

## How to run:

On Windows, open a terminal in the project folder and run:
    .\run.bat

On macOS or Linux:
    javac -d out -sourcepath src src/app/Main.java
    java -cp out app.Main

## Menu
    1  Write a new entry (finds distortions and shows a tip)
    2  Show all entries
    3  Show entries between two dates
    4  Show today's insight
    5  Show groups of distortions
    0  Exit

## Tests and benchmarks
Compile everything first with run.bat (it also compiles the tests and benchmarks). And then run:

    java -cp out test.AllTests (37 automated tests)
    java -cp out bench.MatchingBenchmark   (Aho-Corasick vs naive vs KMP)
    java -cp out bench.StrideBenchmark (stride vs lottery scheduling)

## Project structure

    src/app               console menu (Main)
    src/detection         Aho-Corasick automaton (KeywordTrie, Match)
    src/classification    rules and classifier
    src/insight           stride scheduling of the daily insight
    src/patterns          co-occurrence graph and label propagation
    src/storage           entries, skip list, reading and saving files
    src/bench             comparison algorithms and benchmarks
    src/test              automated tests
    data/distortions.txt  trigger phrases (category|phrase)
    data/insights.txt     tips for each category

## Data and privacy
All entries are stored only on your own computer in data/history.txt.
This file is excluded from Git, so personal entries are never uploaded.