# Grand Theft Arcadia — Next-Generation Direction

## Product direction
Arcadia is a character-first, third-person open-world action/driving game for a worldwide audience. The player begins on foot. Driving is an optional gameplay system unlocked through in-world vehicle interactions; the game never boots directly into a car.

Payback 3 is a visual and feel reference only. Arcadia must use original characters, city layout, vehicles, UI, mission writing, audio and assets. Do not copy or extract proprietary game assets or code.

## Major technical decision
The current Android app is a hand-written OpenGL ES 2.0 renderer made from coloured cubes. It is a prototype, not a suitable foundation for Payback-level presentation. Do not keep adding visual hacks to this renderer and call it a major graphics upgrade.

The next production build should move to a real 3D engine with:
- physically based materials and proper metallic/roughness response
- real-time lighting and shadow maps, with mobile quality tiers
- authored 3D meshes, UVs, normal maps, environment props and LODs
- skeletal character rigs, animation blending and root-motion-aware locomotion
- vehicle suspension, wheel steering, tire grip and collision physics
- occlusion/frustum culling, baked lighting where suitable, texture compression and streaming
- Android profiling on low/mid-range hardware, with a scalable performance preset

Recommended evaluation: Godot 4 Mobile renderer for an open, reproducible Android pipeline; compare Unity URP only if a reliable licensed build pipeline and project access are available. Do not promise Payback 3 parity: quality depends on original art, animation, engineering, and device budget.

## Core gameplay loop
1. Spawn as a human character in a safe, readable city hub.
2. Explore on foot; walk, jog, sprint, jump and interact with the world.
3. Discover missions and optional activities.
4. Approach a usable vehicle and receive a contextual interaction prompt.
5. Enter the vehicle through a short character animation; switch to a vehicle camera and driving controller.
6. Exit at a safe location and return to the on-foot controller.
7. Complete missions, earn in-game currency and unlock districts, vehicles, clothing and activities.

## On-foot controller requirements
- Third-person over-the-shoulder camera with smooth follow, collision avoidance and adjustable sensitivity.
- Camera-relative movement; character rotates toward movement direction with acceleration/deceleration rather than instant snapping.
- Distinct walk, jog and sprint speeds; responsive start/stop and direction changes.
- Jump with grounded checks, coyote-time tuning and sensible landing recovery.
- Animation state machine: idle, walk, jog, sprint, start/stop, turn-in-place, jump, fall, land, interact, enter vehicle, exit vehicle.
- Mobile controls: left virtual stick; right-side camera drag; contextual action button; sprint button. Keep touch targets large and allow control layout/sensitivity settings.
- Collision-aware movement, slopes/stairs support, footstep surface audio and no camera clipping through walls.

## Vehicle interaction and driving
- Vehicles are world objects, not the default player state.
- Contextual enter/exit interaction with door-side checks and short transition animation.
- Separate on-foot and driving input maps; never let both controllers consume input at once.
- Driving must use speed-sensitive steering, acceleration curves, braking, reverse, handbrake, traction and suspension response.
- Chase camera with spring smoothing, obstacle avoidance, speed-sensitive look-ahead and manual recenter.
- Vehicle damage/visual response can be added later; first priority is stable handling and collision behaviour.
- Provide fictional, non-instructional game interactions; no real-world vehicle theft guidance.

## Original mission framework
Missions should support different play styles and not be only delivery checkpoints:
- Story missions: character-led objectives and district progression.
- Street challenges: time trials, precision driving and checkpoint routes.
- Exploration: discover landmarks, hidden routes and collectibles.
- Rescue/support: reach an NPC and escort them to a safe destination.
- Recovery: locate and return a misplaced fictional item.
- Skill activities: parkour routes, driving tests and photography challenges.
- Optional free roam with no forced mission.

Mission flow: discover -> briefing -> objective markers -> staged objectives -> completion/failure feedback -> reward/unlock. Support localisation-ready text and culturally neutral onboarding for a global audience.

## Mobile performance tiers
- Low: reduced shadow distance/resolution, fewer traffic/pedestrians, lower LOD distance, compressed textures, 30 FPS target.
- Balanced: medium shadows and effects, moderate crowd/traffic, 30–45 FPS target where stable.
- High: higher render scale, longer LOD distance and improved effects on capable devices.
Never trade input responsiveness for visual effects. Detect thermal throttling and reduce load gracefully.

## Milestones
1. Engine foundation: Android export, input, camera, character controller, test environment.
2. Character-first vertical slice: polished locomotion, animation, interaction prompt, enter/exit one vehicle.
3. Driving vertical slice: stable vehicle physics and camera.
4. Art pass: original hero vehicle, modular city kit, materials, lighting, environment dressing.
5. Mission slice: one complete original story mission plus one optional activity.
6. Device QA: profile on Galaxy A06-class hardware and at least one stronger Android device; tune quality tiers.
7. Expand content only after the vertical slice is fun, stable and visually coherent.

## Acceptance criteria for the next playable vertical slice
- Game starts on foot every time.
- Character can move, turn, sprint, jump and stop predictably.
- Camera remains stable and avoids walls.
- Nearby vehicle shows a clear enter prompt; entering switches to driving; exiting returns to on-foot control.
- No simultaneous input conflicts between character and vehicle.
- One original mission can be started, completed and replayed.
- No claim of Payback 3-level visuals until original assets, lighting and on-device footage demonstrate it.
