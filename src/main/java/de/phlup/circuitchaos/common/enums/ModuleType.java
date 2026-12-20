package de.phlup.circuitchaos.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@AllArgsConstructor
public enum ModuleType {

    MAIN_LASER("module_name.main_laser", "main-laser", true, true),
    DOUBLE_BARREL_LASER("module_name.double_barrel_laser", "double-barrel-laser", false, true),
    HIGH_POWER_LASER("module_name.high_power_laser", "high-power-laser", false, true),
    RAMMING_ARMOR("module_name.ramming_armor", "ramming-armor", false, false),
    REAR_LASER("module_name.rear_laser", "rear-laser", false, true),
    EXCHANGE_BEAM("module_name.exchange_beam", "exchange-beam", false, true),
    PRESSURE_BEAM("module_name.pressure_beam", "pressure-beam", false, true),
    SPIN_LEFT_BEAM("module_name.spin_left_beam", "spin-left-beam", false, true),
    SPIN_RIGHT_BEAM("module_name.spin_right_beam", "spin-right-beam", false, true),
    TRACTOR_BEAM("module_name.tractor_beam", "tractor-beam", false, true),

    BRIDGE_PROJECTOR("module_name.bridge_projector", "bridge-projector", false, false, 3),
    GLUE_DISPENSER("module_name.glue_dispenser", "glue-dispenser", false, false, 2),
    HOVERCRAFT("module_name.hovercraft", "hovercraft", true, false),
    MECHANICAL_ARM("module_name.mechanical_arm", "mechanical-arm", true, false),
    MINE_LAYER("module_name.mine_layer", "mine-layer", false, false, 2),
    MOBILE_TELEPORTER("module_name.mobile_teleporter", "mobile-teleporter", false, false, 1),
    MOBILE_RANDOMIZER("module_name.mobile_randomizer", "mobile-randomizer", false, false, 1),
    OIL_DISPENSER("module_name.oil_dispenser", "oil-dispenser", false, false, 2),
    PROXIMITY_MINE_LAYER("module_name.proximity_mine_layer", "proximity-mine-layer", false, false, 3),

    EXTRA_PROGRAM("module_name.extra_program", "extra-program", true, false, 1),
    LAYERED_ARMOR("module_name.layered_armor", "layered-armor", true, false, 4),
    OVERDRIVE("module_name.overdrive", "overdrive", true, false),
    POWER_DOWN_SHIELD("module_name.power_down_shield", "power-down-shield", true, false),
    REVERSE_DRIVE("module_name.reverse_drive", "reverse-drive", true, false),
    SUPERIOR_ARCHIVE_COPY("module_name.superior_archive_copy", "superior-archive-copy", true, false),

    BRAKES("module_name.brakes", "brakes", false, false),
    GYROSCOPIC_STABILIZER("module_name.gyroscopic_stabilizer", "gyroscopic-stabilizer", true, false),
    SHIELD("module_name.shield", "shield", true, false),
    ;

    private final String  moduleNameKey;
    private final String  picture;
    private final boolean defaultActiveInPhase;
    private final boolean weapon;
    private       int     stock;

}
