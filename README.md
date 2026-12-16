# Arabic desktop paint app

A Java Swing canvas with freehand drawing, shapes, text, color and brush controls, undo, redo and PNG export. The interface is in Arabic. A desktop is needed for the app, but the smoke test runs without a display.

## Run with JDK 21

From this directory, compile the sources and run the application:

```sh
javac -encoding UTF-8 -d out @sources.txt
java -cp out FullPaintApp
```

## Check the build

After compiling, run the included smoke test with assertions enabled:

```sh
java -ea -Djava.awt.headless=true -cp out SmokeTest
```
