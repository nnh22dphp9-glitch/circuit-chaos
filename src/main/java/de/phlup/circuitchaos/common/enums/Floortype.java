package de.phlup.circuitchaos.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Floortype {

    OPEN_FLOOR,
    ABYSS,
    TRAPDOOR,
    PIT_STOP,
    SWITCH,
    GEARS_CW, GEARS_CCW,
    CONVEYOR_BELT, TURNING_CONVEYOR_BELT_CW, TURNING_CONVEYOR_BELT_CCW, TURNING_CONVEYOR_BELT_CW_CCW,
    EXPRESS_CONVEYOR_BELT, TURNING_EXPRESS_CONVEYOR_BELT_CW, TURNING_EXPRESS_CONVEYOR_BELT_CCW, TURNING_EXPRESS_CONVEYOR_BELT_CW_CCW,
    ;

    public boolean isConveyorBelt() {
        return this == EXPRESS_CONVEYOR_BELT ||
                this == TURNING_EXPRESS_CONVEYOR_BELT_CCW ||
                this == TURNING_EXPRESS_CONVEYOR_BELT_CW ||
                this == TURNING_EXPRESS_CONVEYOR_BELT_CW_CCW ||
                this == CONVEYOR_BELT ||
                this == TURNING_CONVEYOR_BELT_CCW ||
                this == TURNING_CONVEYOR_BELT_CW ||
                this == TURNING_CONVEYOR_BELT_CW_CCW;
    }

    public boolean isSlowConveyorBelt() {
        return this == CONVEYOR_BELT ||
                this == TURNING_CONVEYOR_BELT_CCW ||
                this == TURNING_CONVEYOR_BELT_CW ||
                this == TURNING_CONVEYOR_BELT_CW_CCW;
    }

    public boolean isExpressConveyorBelt() {
        return this == EXPRESS_CONVEYOR_BELT ||
                this == TURNING_EXPRESS_CONVEYOR_BELT_CCW ||
                this == TURNING_EXPRESS_CONVEYOR_BELT_CW ||
                this == TURNING_EXPRESS_CONVEYOR_BELT_CW_CCW;
    }

}

