# Travel Offers

A Java program that reads travel offers from files of different
travel agencies, saves them to a database and shows them in a table.
Every agency writes in its own language, so the program understands
for example "morze", "sea" and "Meer", and prices like "4000,10"
and "5,400.20".

I made it for a university assignment at PJATK and later improved it.

## Features

- reads all files from the `data` folder
- prints the offers in Polish and English
- saves them to an Apache Derby database
- shows a table where you can change the language and date format
- shows which lines in the files are wrong and why

## Technologies

Java 21, Swing, JDBC, Apache Derby, JUnit 5, Maven

## How to run

    mvn compile exec:java

(or run `Main` in IntelliJ)

## Tests

    mvn test

## Bugs I fixed

- the price `10 000,20` was read as `10`
- one wrong line removed the whole file without any message
- an unknown place was saved as "sea"

---
Anton Hoshtanar, PJATK