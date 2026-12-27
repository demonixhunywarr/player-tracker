# Player Tracker (Fabric, Minecraft 1.21.11)

Keys: O = settings screen, H = show/hide. With Mod Menu installed, the settings
also open from the Mods list. Shows the nearest player and counts the others.

## Build the .jar in your browser (no install needed)
1. Create a free account on github.com, then make a new repository.
2. Click "uploading an existing file" and drag in everything inside this folder, then commit.
3. Check that `.github/workflows/build.yml` is in the repository. If not (hidden folders are
   sometimes skipped): Add file > Create new file, type that exact path, paste the file's contents, commit.
4. Open the Actions tab, open the finished "build" run, download "Artifacts".
5. Inside is playertracker-1.1.0.jar (not the -sources one).

## Build on a PC instead
Install JDK 21 or newer, open a terminal in this folder, run `gradlew.bat build`
(Mac/Linux: `./gradlew build`). The jar is in build/libs.

## Install
Install Fabric Loader for 1.21.11, then put the jar and Fabric API in your `mods` folder.

## Limits
It only sees players your game has loaded nearby. Many servers ban tracker mods, so check
the rules first.
