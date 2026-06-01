# Tower Defense Game

A Java Swing tower defense game.

## Requirements

- Java JDK 17 or newer

## Run

### Windows

```bat
run.bat
```

### macOS / Linux

```bash
chmod +x run.sh
./run.sh
```

### Manual run

```bash
rm -rf out
mkdir out
javac -encoding UTF-8 -d out src/termProject/*.java
cp -R resources/* out/
java -cp out termProject.Main
```

On Windows, the equivalent manual commands are:

```bat
rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\termProject\*.java
xcopy /E /I /Y resources\* out\
java -cp out termProject.Main
```

## Project structure

```text
src/termProject/              Java source files
resources/PNG/Default size/   Game image assets
LICENSE-ASSETS.txt            Asset license
```

## Notes

- `users.csv` and `scores.csv` are generated while playing and are intentionally ignored by Git.
- The included game assets are from Kenney's Tower Defense pack. See `LICENSE-ASSETS.txt`.
