# Arcadia Visual Upgrade — Rendering Direction

This specification adds the requested visual targets to the Unity project. Effects must be quality-scalable and profiled on the Samsung Galaxy A06 before being enabled by default.

## Art direction
Cinematic, grounded urban realism with a warm late-afternoon / golden-hour palette. Use physically plausible hard-surface forms, readable silhouettes, restrained bloom, atmospheric perspective and controlled reflections. Avoid a permanently over-saturated orange grade.

## Feature requirements

### 1. Hard-surface modelling
- Replace all primitive blockout buildings and the placeholder car with original, modular, bevelled assets.
- Use weighted normals / smooth shading where appropriate, bevelled edges, trim sheets, decals and physically based materials.
- Use LOD groups, mesh combining for static district geometry, occlusion culling and collision meshes simpler than render meshes.
- Keep silhouettes and material roughness readable on a phone display.

### 2. Displacement mapping
- Use height/displacement maps for selected close-up materials (road damage, stone, concrete, selected props), not every surface.
- Prefer parallax/normal mapping on mobile; reserve true vertex displacement for hero assets where geometry density supports it.
- Use compressed, tiled textures and mipmaps. Provide a non-displacement fallback for low quality.

### 3. Golden-hour lighting
- Directional sun at a low angle, warm key light, cooler sky/ambient fill and long soft shadows.
- Bake static environment lighting where practical; use a small number of realtime shadow casters.
- Add quality presets for shadow distance, cascades and resolution.

### 4. Volumetric haze
- Atmospheric depth should be subtle, especially around the skyline and sun.
- Use URP-compatible volumetric fog only on supported high tiers. On mobile, use height fog / distance fog and layered transparent haze cards or particles as a cheaper fallback.
- Never obscure navigation, traffic or mission objectives.

### 5. Planar reflections
- Reserve true planar reflections for selected hero surfaces (wet road patches, glass/water feature) and update them at reduced resolution/rate.
- On low settings, replace with reflection probes, reflection cubemaps and roughness-controlled material response.
- Do not run full-resolution planar reflection cameras continuously on the A06.

### 6. Particle systems
- Add restrained dust motes, light atmospheric particles, tyre dust and small environment effects.
- Use pooled particle systems, short lifetimes, conservative overdraw and capped emission.
- Effects must not obscure the player or reduce touch-control visibility.

### 7. Motion blur
- Use camera/object motion blur only on the high-quality preset, preferably with URP post-processing.
- Default it off on the A06 until frame-time tests prove it is affordable. Never blur the HUD or reduce driving readability.

## Quality tiers
- **Performance (A06 baseline):** baked lighting, distance/height fog, reflection probes, low particle density, no motion blur, no realtime planar reflections, normal/parallax maps instead of true displacement.
- **Balanced:** selected realtime shadows, denser particles, selective close-up displacement/parallax, low-resolution occasional planar reflections on one hero surface.
- **High:** volumetric haze and post-processing motion blur where supported, selected planar reflections, higher shadow quality and asset detail.

## Performance acceptance
- Target 30 FPS on the Galaxy A06 with stable frame pacing.
- Profile GPU and CPU separately; measure thermal throttling and memory use during a sustained play session.
- Each effect must have a runtime quality toggle and a cheaper fallback.
- Do not claim visual parity with a high-end PC/console title without device testing.

## Current implementation status
The current Unity project is still a greybox prototype. This document is a production rendering specification, not a claim that the listed effects or final art assets are already implemented.
