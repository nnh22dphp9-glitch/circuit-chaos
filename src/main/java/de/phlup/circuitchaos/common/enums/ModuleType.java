package de.phlup.circuitchaos.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@AllArgsConstructor
public enum ModuleType {

    MAIN_LASER(true, true),
    DOUBLE_BARREL_LASER(false, true),
    HIGH_POWER_LASER(false, true),
    RAMMING_ARMOR(false, false),
    REAR_LASER(false, true),
    EXCHANGE_BEAM(false, true),
    PRESSURE_BEAM(false, true),
    SPIN_LEFT_BEAM(false, true),
    SPIN_RIGHT_BEAM(false, true),
    TRACTOR_BEAM(false, true),

    BRIDGE_PROJECTOR(false, false, 3),
    GLUE_DISPENSER(false, false, 2),
    HOVERCRAFT(true, false),
    MECHANICAL_ARM(true, false),
    MINE_LAYER(false, false, 2),
    MOBILE_TELEPORTER(false, false, 1),
    MOBILE_RANDOMIZER(false, false, 1),
    OIL_DISPENSER(false, false, 2),
    PROXIMITY_MINE_LAYER(false, false, 3),

    EXTRA_PROGRAM(true, false, 1),
    LAYERED_ARMOR(true, false, 4),
    OVERDRIVE(true, false),
    POWER_DOWN_SHIELD(true, false),
    REVERSE_DRIVE(true, false),
    SUPERIOR_ARCHIVE_COPY(true, false),

    BRAKES(false, false),
    GYROSCOPIC_STABILIZER(true, false),
    SHIELD(true, false),
    ;

    private final boolean defaultActiveInPhase;
    private final boolean weapon;
    private       int     stock;

}
