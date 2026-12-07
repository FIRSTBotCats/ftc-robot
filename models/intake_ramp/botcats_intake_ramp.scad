// BotCats FTC #30521 - Flower intake ramp for the rotating extension arm (v6: REV 15 mm extrusion, big dovetail, BOTCATS logo)
// Open in OpenSCAD. Pick a part below, press F6 to render, then File > Export > STL.
// Coordinates (mm): X across robot (0 = left outer end), Y front to back (0 = leading edge), Z up.

/* [Which part] */
part = "assembly"; // [assembly, left_end, center, right_end, fit_test]

/* [Overall] */
TOTAL_LENGTH = 450.85;   // 17.75 in, outside to outside
END_LENGTH = 165;        // each end piece; center = TOTAL - 2*END (center incl. tongues must stay < 180)

/* [Wedge profile] */
DEPTH = 50;
HEIGHT = 15;
CREST_FROM_FRONT = 12;   // steep face leads
LIP = 1;                 // flat at front and back edges

/* [Leg collar, REV 15 mm extrusion] */
LEG = 15;
FIT = 0.10;              // clearance per side: "10" chosen for the deeper 39 mm collar (fit test "05" felt best at 10 mm depth)
OUTER_WALL = 4;
INNER_WALL = 5;
FRONT_WALL = 4;
BACK_WALL = 4;
LEG_FRONT_Y = 34;        // leg front face, measured back from leading edge
COLLAR_HEIGHT = 45;      // also diverter height
COLLAR_FLOOR = 6;
LEAD_IN = 0.6;
LEG_SCREW_CLEAR = 3.4;   // M3 up into the threaded center hole of the extrusion
LEG_SCREW_CBORE_D = 10;  // wide enough for a nut driver on REV hex-head M3 screws
LEG_SCREW_CBORE_DEPTH = 3.2; // 2.8 mm left under head -> M3x10 gives ~7 mm of thread

/* [Diverter] */
DIVERTER_TIP = 2;

/* [Segment joint] */
DT_LEN = 22;
DT_NECK = 18;
DT_TIP = 28;
DT_CENTER_Y = 20;
BOLT_Y = 16;             // screws sit where the wedge is thickest
BOLT_XS = [6, 16];       // two M3 screws per joint, measured in from the joint line
SHELF = 4;
DT_FIT = 0.2;
M3_CLEAR = 3.4;
M3_CBORE_D = 6.2;
M3_CBORE_FLOOR_Z = 10;   // M3x10 from here ends flush with underside
M3_NUT_AF = 5.7;
M3_NUT_DEPTH = 2.6;

/* [Logo] */
LOGO_TEXT = "BOTCATS";
LOGO_SIZE = 9;           // cap height-ish, fits the ~18 mm steep front face
LOGO_DEPTH = 0.6;        // light deboss
LOGO_FONT = "Liberation Sans:style=Bold Italic";
LOGO_SPACING = 1.15;

/* [Fit test] */
FIT_TEST_FITS = [0.05, 0.10, 0.15, 0.20];
FIT_TEST_DEPTH = 10;     // under 1/2 in

/* [Hidden] */
$fn = 48;
e = 0.01;
L = TOTAL_LENGTH;
POCKET = LEG + 2 * FIT;
COLLAR_X1 = OUTER_WALL + POCKET + INNER_WALL;
COLLAR_Y0 = LEG_FRONT_Y - FIT - FRONT_WALL;
COLLAR_Y1 = LEG_FRONT_Y - FIT + POCKET + BACK_WALL;
PX0 = OUTER_WALL;
PY0 = LEG_FRONT_Y - FIT;
PCX = PX0 + POCKET / 2;
PCY = PY0 + POCKET / 2;
JOINT_X = END_LENGTH;

// Wedge prism from x0 to x1
module wedge(x0, x1) {
    translate([x0, 0, 0]) rotate([90, 0, 90])
        linear_extrude(x1 - x0)
            polygon([[0, 0], [0, LIP], [CREST_FROM_FRONT, HEIGHT], [DEPTH, LIP], [DEPTH, 0]]);
}

module dovetail_2d(g = 0) {
    xt = JOINT_X - DT_LEN;
    polygon([
        [JOINT_X + 1, DT_CENTER_Y - DT_NECK / 2 - g],
        [JOINT_X,     DT_CENTER_Y - DT_NECK / 2 - g],
        [xt - g,      DT_CENTER_Y - DT_TIP / 2 - g],
        [xt - g,      DT_CENTER_Y + DT_TIP / 2 + g],
        [JOINT_X,     DT_CENTER_Y + DT_NECK / 2 + g],
        [JOINT_X + 1, DT_CENTER_Y + DT_NECK / 2 + g]]);
}

module nut_trap() { cylinder(d = M3_NUT_AF / cos(30), h = M3_NUT_DEPTH, $fn = 6); }

// Square pocket with lead-in chamfer at the top, opening up from z0 to z1
module leg_pocket(p, z0, z1) {
    translate([0, 0, z0]) linear_extrude(z1 - z0 + e) square(p, center = true);
    translate([0, 0, z1 - LEAD_IN])
        linear_extrude(LEAD_IN + e, scale = (p + 2 * LEAD_IN) / p) square(p, center = true);
}

module leg_screw_from_below(floor_h) {
    translate([0, 0, -e]) cylinder(d = LEG_SCREW_CLEAR, h = floor_h + 2 * e);
    translate([0, 0, -e]) cylinder(d = LEG_SCREW_CBORE_D, h = LEG_SCREW_CBORE_DEPTH + e);
}

module left_end() {
    difference() {
        union() {
            wedge(0, JOINT_X);
            translate([0, COLLAR_Y0, 0]) cube([COLLAR_X1, COLLAR_Y1 - COLLAR_Y0, COLLAR_HEIGHT]);
            linear_extrude(COLLAR_HEIGHT)
                polygon([[0, 0], [DIVERTER_TIP, 0], [COLLAR_X1, COLLAR_Y0], [COLLAR_X1, COLLAR_Y0 + 1], [0, COLLAR_Y0 + 1]]);
        }
        translate([PCX, PCY, 0]) {
            leg_pocket(POCKET, COLLAR_FLOOR, COLLAR_HEIGHT);
            leg_screw_from_below(COLLAR_FLOOR);
        }
        // dovetail socket above the shelf
        translate([0, 0, SHELF]) linear_extrude(HEIGHT + 5) dovetail_2d(DT_FIT);
        // M3 through shelf + nut traps from below
        for (bx = BOLT_XS) translate([JOINT_X - bx, BOLT_Y, -e]) {
            cylinder(d = M3_CLEAR, h = SHELF + 2 * e);
            nut_trap();
        }
    }
}

module left_tongue() {
    difference() {
        intersection() {
            translate([0, 0, SHELF]) linear_extrude(HEIGHT + 5) dovetail_2d(0);
            wedge(JOINT_X - DT_LEN - 1, JOINT_X + 1);
        }
        for (bx = BOLT_XS) {
            translate([JOINT_X - bx, BOLT_Y, -e]) cylinder(d = M3_CLEAR, h = HEIGHT + 5);
            translate([JOINT_X - bx, BOLT_Y, M3_CBORE_FLOOR_Z]) cylinder(d = M3_CBORE_D, h = HEIGHT);
        }
    }
}

module mirror_about_center() { translate([L, 0, 0]) mirror([1, 0, 0]) children(); }

FACE_ANGLE = atan((HEIGHT - LIP) / CREST_FROM_FRONT);

// Logo debossed into the steep front face, centered on the ramp
module logo_cut() {
    translate([L / 2, CREST_FROM_FRONT / 2, (HEIGHT + LIP) / 2])
        rotate([FACE_ANGLE, 0, 0]) translate([0, 0, -LOGO_DEPTH])
            linear_extrude(LOGO_DEPTH + 2)
                text(LOGO_TEXT, size = LOGO_SIZE, font = LOGO_FONT, spacing = LOGO_SPACING,
                     halign = "center", valign = "center");
}

module center_piece() {
    difference() {
        union() {
            wedge(JOINT_X, L - JOINT_X);
            left_tongue();
            mirror_about_center() left_tongue();
        }
        logo_cut();
    }
}

module right_end() { mirror_about_center() left_end(); }

module fit_collar(fit) {
    p = LEG + 2 * fit;
    s = p + 2 * OUTER_WALL;
    h = COLLAR_FLOOR + FIT_TEST_DEPTH;
    difference() {
        translate([-s / 2, -s / 2, 0]) cube([s, s, h]);
        leg_pocket(p, COLLAR_FLOOR, h);
        leg_screw_from_below(COLLAR_FLOOR);
        // label: clearance in hundredths of a mm, debossed on front face
        translate([0, -s / 2 - e, h / 2]) rotate([90, 0, 0]) mirror([0, 0, 1])
            linear_extrude(0.6 + e)
                text(str(round(fit * 100) < 10 ? "0" : "", round(fit * 100)),
                     size = 7, halign = "center", valign = "center",
                     font = "Liberation Sans:style=Bold");
    }
}

module fit_test() {
    for (i = [0 : len(FIT_TEST_FITS) - 1])
        translate([i * (LEG + 0.4 + 2 * OUTER_WALL + 6), 0, 0]) fit_collar(FIT_TEST_FITS[i]);
}

if (part == "assembly") {
    color("SteelBlue") left_end();
    color("Orange") center_piece();
    color("SteelBlue") right_end();
} else if (part == "left_end") left_end();
else if (part == "center") center_piece();
else if (part == "right_end") right_end();
else if (part == "fit_test") fit_test();
