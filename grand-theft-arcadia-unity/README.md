# Grand Theft Arcadia — Unity Android Prototype

This is the Unity/C# implementation track for the supplied Game Design Document. It deliberately starts with the first build-order milestone: a third-person character in a small test district, mobile movement/look controls, and one vehicle that can be entered and exited.

## Requirements
- Unity 2022.3 LTS (Android Build Support, Android SDK & NDK Tools, OpenJDK)
- Android device for real touch/performance testing

## Open
Open this folder as a Unity project. Open the empty starter scene or create a new scene, then press Play. `ArcadiaBootstrap` starts automatically and creates a greybox test blockout at runtime.

## Current prototype scope
- Third-person on-foot controller: walk, sprint and jump
- Touch joystick, right-side camera drag, jump/sprint/interact controls
- One drivable placeholder car; enter/exit with the interaction button
- Small original city blockout with roads and building masses
- Designed as a starting vertical slice, not a finished open-world game

## Android build
In Unity: install Android Build Support, switch platform to Android, set package ID to `com.sas.arcadia`, set orientation to Landscape, then Build APK. This source repository does not contain a compiled APK yet.

## Art direction and scope
Follow the supplied eight-page design document: semi-realistic mobile visuals, sharp nearby assets, chunked districts, 30 FPS target on mid-range phones, offline play, and original/licensed content only. The greybox meshes here are temporary gameplay scaffolding. Production characters, animation, vehicle models, audio, traffic, pedestrians, missions, saving, and graphics settings remain future milestones.
