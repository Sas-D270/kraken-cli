# Grand Theft Arcadia — Godot vertical slice

This is the new character-first prototype foundation. It is intentionally separate from the legacy Android cube-renderer app.

## Current slice
- Starts on foot.
- Third-person camera-relative character movement, sprint and jump.
- Small original city blockout with lighting and collision.
- Nearby vehicle interaction (E) with enter/exit transitions.
- Basic arcade vehicle controller.
- First Contact mission: find three signal beacons, then drive to the amber destination.

## Controls (desktop prototype)
- WASD: move / drive
- Mouse: orbit camera
- Shift: sprint
- Space: jump / brake
- E: enter or exit a nearby vehicle

## Build status
This folder is source code, not an APK. It requires Godot 4.3 or newer to open and run. Android export templates and a verified Android export pipeline still need to be configured. The current prototype uses procedural placeholder geometry; it does not yet have production character animation, authored vehicle meshes, high-resolution materials, traffic, pedestrians, audio, or a large open world.

## Art and performance direction
Use original assets only. Build mobile-first quality presets, profile on real devices, and prioritize stable input and frame pacing over expensive effects.
