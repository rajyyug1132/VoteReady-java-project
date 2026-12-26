# VoteReady - First-Time Voter Assistant (Java)

A desktop application for first-time voters in India. It uses Java Swing and AWT, and no
external library. The voter data and the AI answer server come from the VoteReady web app.

## Run the application

You need Java 11 or later. Double-click `VoteReady.jar`, or type:

    java -jar VoteReady.jar

## Compile the source

Open a terminal in this folder.

Windows:

    javac --release 11 -d build -sourcepath src src\voteready\Main.java
    java -cp "build;src" voteready.Main

macOS and Linux:

    javac --release 11 -d build -sourcepath src src/voteready/Main.java
    java -cp build:src voteready.Main

jGRASP: open Settings > PATH/CLASSPATH > Workspace > CLASSPATHS, and add the `src` folder.
Then open `src/voteready/Main.java`, compile it and run it.

## Change the team names

Open `src/voteready/AppInfo.java` and add one line for each student to `TEAM`. Compile the
source again. Then make a new JAR file:

    jar cfe VoteReady.jar voteready.Main -C build voteready -C src data -C src fonts -C src icons licenses

## Pages and keys

| Page          | Key    | Function                                                        |
|---------------|--------|-----------------------------------------------------------------|
| Home          | Ctrl+1 | Next step, progress, and the age check                          |
| Checklist     | Ctrl+2 | 8 steps. Space marks a step as done                             |
| Voting plan   | Ctrl+3 | Add, change, delete and restore plans                           |
| Polling booth | Ctrl+4 | Practice vote. B is the Ballot button, 1 to 5 are the rows      |
| Myth quiz     | Ctrl+5 | 10 statements. T is True, F is False                            |
| State map     | Ctrl+6 | 36 states, 543 constituencies. The arrow keys move on the map   |
| Ask           | Ctrl+7 | AI answers online, and stored answers offline                   |

## Files

| Folder                    | Content                                              |
|---------------------------|------------------------------------------------------|
| `src/voteready/model`     | Classes for the data                                 |
| `src/voteready/data`      | Reads the voter data. Saves the plans and progress   |
| `src/voteready/service`   | Rules, voting machine, quiz, answers and sound       |
| `src/voteready/exception` | Checked exceptions                                   |
| `src/voteready/ui`        | Main window and pages                                |
| `src/voteready/ui/kit`    | Colors, fonts, buttons, fields and layout            |
| `src/data`                | Tab-separated data files                             |
| `test`                    | Test program                                         |

The application saves your plans and progress in the folder `.voteready` in your home folder.
Delete this folder to start again.

## Run the tests

Windows:

    javac --release 11 -cp "build;src" -d build test\voteready\service\AllTests.java
    java -cp "build;src" voteready.service.AllTests

macOS and Linux:

    javac --release 11 -cp build:src -d build test/voteready/service/AllTests.java
    java -cp build:src voteready.service.AllTests

## Sources and licenses

- Voter information: Election Commission of India, through the VoteReady web app.
- Constituency list: Kaggle dataset "Lok Sabha 2024 Results & Candidates" (CC0).
- Font: Anek Latin by Ek Type (SIL Open Font License, see `licenses`).
- Icons: Phosphor Icons (MIT License, see `licenses`).

This is an unofficial student project. For official information, call 1950 or open
voters.eci.gov.in.
