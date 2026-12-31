# BotCats #30521: Flower Intake Ramp (v6)

**FTC** (FIRST Tech Challenge) robot part for the 2026-27 BIOBUZZ season.

## Terms

- **STL**: a 3D model file that a slicer turns into printer instructions. Print these.
- **SCAD**: an OpenSCAD source file. OpenSCAD is a free program that builds 3D models from code with numbers you can edit.
- **Slicer**: the program (here Bambu Studio) that turns an STL into a print job.
- **Extrusion**: the long aluminum bar with slots on each side, here REV's 15 mm bar.
- **Collar**: the square socket on each end of the ramp that the vertical extrusion legs press into.
- **Diverter**: the angled block at each end that pushes flowers toward the middle.
- **Dovetail**: a flared tab (the tongue) that slides into a matching slot (the socket) to join two printed pieces.
- **Press fit**: parts sized so they push together snugly and hold by friction.
- **Clearance (fit)**: the small gap left between parts so they go together, in mm per side.
- **PETG**: the tough plastic filament used for these parts.
- **M3**: metric screw size, 3 mm diameter. **M3x10** means 10 mm long.

A 3D-printed wedge ramp that mounts across the bottom of the rotating extension arm. When the arm swings down, the ramp sits just above the tiles. Flowers ride over it toward the intake roller, and angled diverters at each end push them toward the center so they don't jam on the vertical legs.

![Joint preview](joint_preview.png)

## Files

| File | What it is |
|---|---|
| `botcats_intake_ramp.scad` | The master design. Edit this, not the STLs. |
| `*.stl` | Ready-to-print files (listed below). |
| `joint_preview.png`, `logo_preview.png` | Preview images. |

## The parts

| File | Qty | What it is |
|---|---|---|
| `ramp_end_left_v6.stl` | 1 | Left end: ramp section, leg collar, diverter |
| `ramp_end_right_v6.stl` | 1 | Right end (mirror of left) |
| `ramp_center_v6.stl` | 1 | Center section with a dovetail tongue on each end and the BOTCATS logo |
| `collar_fit_test_v3.stl` | optional | Four test collars (05/10/15/20) to re-check the leg press fit if you change filament or printer |

The ramp is three pieces because the Bambu A1 mini bed is 180 x 180 mm and the ramp is 450.85 mm (17.75 in) long.

## Key dimensions

- Overall ramp width, outside to outside: **450.85 mm (17.75 in)**
- Leg outer face to outer face: **442.65 mm (17.43 in)**. Set the frame to this.
- Leg inner face to inner face: 412.65 mm (16.25 in)
- Leg center to center: 427.65 mm (16.84 in)
- Ramp profile: 50 mm deep, 15 mm tall. The steep face points forward, with the crest 12 mm back from the front edge.
- Legs: REV 15 mm extrusion. The collar fit is 0.10 mm per side.

## Hardware

- 2x M3x10 screws, driven up through each collar floor into the threaded end of the leg. REV hex-head screws are fine; the 10 mm recess fits a driver.
- 4x M3x10 socket-head screws and 4x M3 hex nuts for the two dovetail joints. Screws go in from the top, and the nuts sit in traps underneath.

## Printing (Bambu A1 mini, Bambu PETG)

- **Orientation:** flat on the bottom face, as exported. Don't rotate.
- **Supports:** end pieces need none. The center piece needs tree supports, build plate only, under the two tongues, with top Z distance 0.2 mm.
- **Walls:** 6. **Top/bottom layers:** 6. **Infill:** 40% gyroid.
- **Layer height:** 0.20 mm. Keep it the same as the fit test.
- **Nozzle:** 255°C. **Part cooling fan:** 15% minimum, 30% maximum, off for the first 3 layers.
- **Line widths:** keep the outer wall at 0.42 mm, because it controls fit. Inner walls and sparse infill 0.50 mm, internal solid infill 0.45 mm.
- **Elephant foot compensation:** 0.15 mm.
- **Seam:** Back or Aligned.
- Print in a warm room away from drafts. The A1 mini is open-frame, and cold air weakens PETG layers.

## Assembly

1. Remove the supports from the center tongues. The tongue undersides must be flat; trim any nubs.
2. Slide the two dovetails together. If one binds, sand the sides of the tongue, not the socket.
3. Fit the M3 nuts into the traps underneath, then snug the 4 joint screws from the top. Don't crush the plastic.
4. Press the ramp onto both legs and drive an M3x10 up into each leg end.
5. Set the frame's leg spacing with the ramp on, then tighten the frame brackets.

## How to edit

1. Install [OpenSCAD](https://openscad.org) (free).
2. Open `botcats_intake_ramp.scad`.
3. Open the Customizer (Window > Customizer). Every dimension is listed there, grouped by section.
4. Choose what to show with the `part` dropdown: `assembly`, `left_end`, `center`, `right_end` or `fit_test`.
5. Press F6 to render, then File > Export > STL. Name the export with the next version number, for example `ramp_center_v7.stl`.
6. Commit the `.scad` file and the new STLs together, and add a line to the change log below.

### Common changes

| You want to... | Change |
|---|---|
| Loosen or tighten the leg press fit | `FIT` (0.05 = tight, 0.20 = slip fit). Re-print the fit test first if you change filament. |
| Use a different extrusion | `LEG` (15 for REV) |
| Make the ramp longer or shorter overall | `TOTAL_LENGTH`. Keep the center piece plus tongues under 180 mm, or adjust `END_LENGTH`. |
| Move the ramp forward or back relative to the legs | `LEG_FRONT_Y` (distance from the ramp's front edge to the leg's front face) |
| Make the joints stronger | Raise `HEIGHT` (15 to 18 thickens the tongue about 20%), or move the split higher with `SHELF` |
| Change the diverter or collar height | `COLLAR_HEIGHT`. Keep it above the center of the game piece. |
| Change the logo | `LOGO_TEXT`, `LOGO_SIZE`, `LOGO_DEPTH`, `LOGO_FONT` |

Fit tolerances depend on the printer, filament and slicer settings. If any of those change, print `collar_fit_test_v3.stl` again before printing the full ramp.

## Change log

- **v6:** BOTCATS logo debossed on the center front face.
- **v5:** Leg fit set to 0.10 mm per side. The fit test favored "05" at 10 mm depth, but the 39 mm collars needed more clearance.
- **v4:** 10 mm driver recess for REV hex-head screws.
- **v3:** Switched to REV 15 mm extrusion. Bigger dovetail (22 mm long) with 2 screws per joint, and a shorter fit test.
- **v2:** Flipped the profile so the steep face leads. Collars mount with one screw into the leg end instead of T-nuts.
- **v1:** First design: 20 mm extrusion, T-slot bolts, small dovetail.
