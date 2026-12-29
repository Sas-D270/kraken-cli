# Grand Theft Arcadia — Creative Direction

## Product goal
An original, mobile-first open-world driving adventure for players worldwide. Payback 3 is a visual-quality and driving-feel reference only. Arcadia must not reuse its code, models, textures, maps, music, UI, characters, missions, names, or other protected content.

## Original identity
- Working identity: Grand Theft Arcadia
- Setting: Meridian Bay, a fictional international coastal city with distinct districts.
- Tone: energetic, cinematic, welcoming, and accessible; not dependent on knowledge of one country or culture.
- Core loop: explore → discover an activity → complete a skill-based objective → earn currency/reputation → unlock vehicles and districts.

## Original mission flow
1. **First Gear** — a short guided drive that teaches steering, acceleration, braking, camera and checkpoints.
2. **The Missing Parcel** — route-planning delivery with optional time bonus.
3. **Harbour Run** — multi-checkpoint coastal time trial with clean-driving bonuses.
4. **Night Shift** — navigation challenge through a lit city district.
5. **Precision Works** — parking and low-speed vehicle-control challenge.
6. **Skyline Circuit** — advanced route challenge that combines corners, elevation and traffic awareness.
7. **Open City** — free-roam activities, collectibles and repeatable challenges.

Mission types should rotate between delivery, time trial, navigation, precision driving, exploration and optional stunt routes. Progression should not force every player into one linear play style.

## Global audience requirements
- International English first, with architecture ready for additional translations.
- Avoid jokes, slang, currencies, or story assumptions that only make sense in one country.
- Support metric and imperial speed/distance display.
- Keep objectives readable and understandable without long dialogue.
- Plan scalable touch controls, controller support, remappable layout and adjustable sensitivity.
- Use content ratings and age-appropriate presentation suitable for a broad audience.
- No pay-to-win progression. Cosmetic purchases, if ever added, must not affect vehicle performance.

## Visual and technical target
The reference package contains substantial environment, vehicle, character-animation, terrain and lighting data. Its assets are proprietary and are not to be reused. The current Arcadia prototype is a hand-written OpenGL ES blockout with primitive geometry; it cannot reach that visual standard through small shader tweaks alone.

The production path should move the renderer and world pipeline to a full 3D engine (Unity or Godot are candidates), then build original assets:
- authored vehicle meshes with separate body, glass, wheels, lights and interior detail;
- physically based materials, normal/roughness maps and baked lighting where appropriate;
- modular building kits, road markings, street furniture, vegetation and skyline silhouettes;
- LODs, occlusion culling, texture compression and quality presets for budget Android devices;
- suspension, tire grip, braking, traction loss, steering curves and camera damping tuned together;
- deterministic mission/checkpoint data separated from rendering and UI.

## Device strategy
Target a stable baseline on entry-level Android first, with selectable Low / Balanced / High settings. Prioritise consistent frame pacing, fast loading, small install size and thermal stability over expensive effects. A Galaxy A06 is an important low-end test device, not the only target.

## Current prototype milestone
The Kotlin/OpenGL branch is a mechanics and mission-flow experiment. It now has smoothed steering input, a damped chase camera, revised acceleration/braking response, reverse movement and an original four-stage checkpoint sequence. It is not yet a high-fidelity visual build or a finished open-world game.
