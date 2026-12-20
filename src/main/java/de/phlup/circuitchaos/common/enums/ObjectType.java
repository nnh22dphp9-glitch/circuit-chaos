package de.phlup.circuitchaos.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ObjectType {

    OIL,
    GLUE,
    MINE,
    PROXIMITY_MINE,
    RANDOMIZER,
    TELEPORTER,
    PORTAL_BLUE,
    PORTAL_GREEN,
    PORTAL_PURPLE,
    PORTAL_RED,
    PORTAL_YELLOW,
    ;

    public boolean isPortal() {
        return this == PORTAL_RED || this == PORTAL_BLUE || this == PORTAL_YELLOW || this == PORTAL_PURPLE || this == PORTAL_GREEN;
    }

}
