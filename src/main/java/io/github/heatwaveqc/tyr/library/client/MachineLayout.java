package io.github.heatwaveqc.tyr.library.client;

import io.github.heatwaveqc.tyr.library.discovery.MachineDisplay;

/** Shared positions for two 3×2 grids. Coordinates include the one-pixel slot frame. */
final class MachineLayout {
    static final int WIDTH = 144, HEIGHT = 38, ARROW_X = 60, ARROW_Y = 11;
    enum Role { RETAINED, CONSUMED, OUTPUT }
    interface Placement {
        void add(MachineDisplay.Slot slot, Role role, int x, int y);
    }

    private MachineLayout() {}
    static void place(MachineDisplay row, Placement placement) {
        int i = 0;
        int count = row.retained().size() + row.consumed().size();
        for (var cell : row.retained()) add(placement, cell, Role.RETAINED, i++, count);
        for (var cell : row.consumed()) add(placement, cell, Role.CONSUMED, i++, count);
        i = 0;
        for (var cell : row.outputs()) add(placement, cell, Role.OUTPUT, i++, row.outputs().size());
    }
    private static void add(Placement placement, MachineDisplay.Slot cell, Role role, int i, int count) {
        int start = role == Role.OUTPUT ? 89 : 1 + 18 * Math.max(0, 3 - count);
        placement.add(cell, role, start + i % 3 * 18, count <= 3 ? 10 : 1 + i / 3 * 18);
    }
}
