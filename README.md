# Stream API Playground (Java 21 + Maven)

A self-contained playground to practice Java Stream API with **50 problems** (10 easy, 20 medium, 20 hard).  
It loads sample data from `data.json` using **Jackson ObjectMapper**.

## Prerequisites
- Java 21
- Maven 3.9+

## How to run
```bash
mvn -q -e -DskipTests clean package
mvn -q exec:java
```

You should see outputs for all 50 questions printed to the console.

## Project layout
```
src/main/java/com/example/playground
  ├─ model/ (POJOs)
  ├─ questions/ (Easy/Medium/Hard)
  ├─ util/ (DataStore & loader)
  └─ PlaygroundApp.java
src/main/resources/data.json
pom.xml
```

## Editing data
All expected outputs in the JavaDocs refer to the default `data.json`.  
If you change the data, the **program output** will always reflect real results from the updated dataset.
