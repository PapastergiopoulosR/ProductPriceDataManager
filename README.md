# Product Price Data Manager

An academic Java application for loading, processing and analyzing historical product price data.

## Features
- Loading price and metadata files
- Product and year-based views
- Statistical summaries and category highlights
- Product and category appearance rankings
- Graphical and command-line clients
- Automated unit tests

## Technologies
Java, Maven, Swing and JUnit 4.

## Getting started
The project targets Java 8. Import the root `pom.xml` as a Maven project.

The configuration file is `src/main/resources/config/config.ini`. The supplied example data paths are:

```ini
dataFile=src/test/resources/Input/data.tsv
metadataFile=src/test/resources/Input/metadata.tsv
```

Run the `clients.gui.AppMain` class from the project root using your IDE.

After adding the JUnit 4 dependency to `pom.xml`, use `mvn test` to run the automated tests.

## Contributors
Rafail Papastergiopoulos and Themistoklis Blioumis.

Developed as a team-based academic project at the University of Ioannina.
