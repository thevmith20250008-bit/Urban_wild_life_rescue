Urban Wildlife Rescue Coordination System

Aditha Siriwardena
RGU ID: 2609825
IIT ID: 20250008

## Requirements
Java 17 or later (developed and tested with JDK 21). No external libraries.

## How to run
Run from the project root - the data file paths are relative.

macOS / Linux:
    find src -name "*.java" > sources.txt
    javac -d out @sources.txt
    java -cp out ui.Main

Windows (cmd):
    dir /s /b src\*.java > sources.txt
    javac -d out @sources.txt
    java -cp out ui.Main
