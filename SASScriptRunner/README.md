# SAS Script Runner

A dark-and-gold Android app for running small JavaScript snippets locally on your phone.

## Included
- JavaScript editor
- Run and console output
- Save a local draft
- Import a text file
- Clear the console

## Safety and scope
This is a local JavaScript workspace, not a universal script executor. It does not inject into games, control other apps, access accounts, or request network access. The WebView has no JavaScript-to-Android bridge and file/content access is disabled. Only run code you understand; scripts can still consume CPU or memory.

## Build
The GitHub Actions workflow in the parent repository builds a debug APK on pushes to this folder. Download the APK from the workflow run's Artifacts section.
