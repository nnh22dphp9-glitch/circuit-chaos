package de.phlup.circuitchaos.client.gui;

import de.phlup.circuitchaos.common.CourseHandler;
import de.phlup.circuitchaos.common.enums.Floortype;
import de.phlup.circuitchaos.common.enums.ModuleType;
import de.phlup.circuitchaos.common.enums.WallType;
import de.phlup.circuitchaos.common.model.course.Course;
import de.phlup.circuitchaos.common.model.course.CourseObject;
import de.phlup.circuitchaos.common.model.course.Floor;
import de.phlup.circuitchaos.common.model.course.Module;
import de.phlup.circuitchaos.common.model.course.Robot;

import java.util.List;
import java.util.Locale;

public class ToolTipTexts {

    private static final String INCREMENT = "&nbsp;&nbsp;&nbsp;&nbsp;";
    private static final String NEW_LINE  = "<br>";

    public static String getToolTipText(Course course, Floor floor, TextSupplier textSupplier) {
        if (floor == null) {
            return "";
        }
        StringBuilder text = new StringBuilder("<html><font face=\"sans-serif\"><strong>");
        text.append(textSupplier.get("floortype." + floor.getFloortype().name().toLowerCase(Locale.ROOT)));
        if (floor.isWater()) {
            text.append(" ").append(textSupplier.get("tooltip.underwater"));
        }
        text.append("</strong>")
            .append(NEW_LINE);
        if (floor.getFloortype().isConveyorBelt()) {
            text.append(textSupplier.get("tooltip.facing")).append(" ")
                .append(textSupplier.get("direction." + floor.getFacingDirection().name().toLowerCase(Locale.ROOT)))
                .append(NEW_LINE);
        }
        if (floor.isHasPusher()) {
            text.append(textSupplier.get("tooltip.pusher_facing")).append(" ")
                .append(textSupplier.get("direction." + floor.getPusherDirection().name().toLowerCase(Locale.ROOT)))
                .append(NEW_LINE);
        }
        if (floor.getActiveInPhase()[0] || floor.getActiveInPhase()[1] || floor.getActiveInPhase()[2] || floor.getActiveInPhase()[3] || floor.getActiveInPhase()[4]) {
            text.append(textSupplier.get("tooltip.active_phases")).append(": ")
                .append(floor.getActiveInPhase()[0] ? " 1 " : "")
                .append(floor.getActiveInPhase()[1] ? " 2 " : "")
                .append(floor.getActiveInPhase()[2] ? " 3 " : "")
                .append(floor.getActiveInPhase()[3] ? " 4 " : "")
                .append(floor.getActiveInPhase()[4] ? " 5 " : "")
                .append(NEW_LINE);
        } else if (floor.isHasPusher() || floor.getWallNorth() == WallType.REPULSOR_FIELD || floor.getWallEast() == WallType.REPULSOR_FIELD
                || floor.getWallSouth() == WallType.REPULSOR_FIELD || floor.getWallWest() == WallType.REPULSOR_FIELD || floor.getFloortype() == Floortype.TRAPDOOR) {
            text.append(textSupplier.get("tooltip.active_phases")).append(": -").append(NEW_LINE);
        }
        for (CourseObject co : CourseHandler.getObjects(course, floor.getPosition())) {
            text.append(INCREMENT).append(NEW_LINE)
                .append("<strong>").append(textSupplier.get("object." + co.getType().name())).append("</strong>").append(NEW_LINE);
        }
        List<Robot> robots = CourseHandler.getRobots(course, floor.getPosition());
        if (!robots.isEmpty()) {
            for (Robot robot : robots) {
                text.append(getToolTipText(robot, textSupplier));
            }
        }
        text.append("</font></html>");
        return text.toString();
    }

    private static String getToolTipText(Robot r, TextSupplier textSupplier) {
        StringBuilder ttt = new StringBuilder()
                .append(INCREMENT).append(NEW_LINE)
                .append("<strong>").append(r.getName()).append("</strong>, ").append(textSupplier.get("tooltip.damage")).append(": ")
                .append(r.getDamage()).append(", ").append(textSupplier.get("tooltip.next_checkpoint")).append(": ").append(r.getNextCheckpoint());
        if (r.isPoweredDown()) {
            ttt.append(" - ").append(textSupplier.get("tooltip.powered_down"));
        }
        if (r.isPowerDownAnnounced()) {
            ttt.append(" - ").append(textSupplier.get("tooltip.will_power_down"));
        }
        ttt.append(NEW_LINE);
        for (Module module : r.getModules()) {
            ttt.append(getToolTipText(module, textSupplier));
        }
        return ttt.toString();
    }

    private static String getToolTipText(Module module, TextSupplier textSupplier) {
        StringBuilder ttt = new StringBuilder()
                .append(INCREMENT).append(INCREMENT).append("<strong>").append(textSupplier.get("module." + module.getType().name())).append("</strong>");
        if (module.getType().getStock() > 0) {
            ttt.append(", ").append(textSupplier.get("tooltip.stock")).append(": ").append(module.getStock()).append(" / ").append(module.getType().getStock());
        }
        if ((!module.getActiveInPhase()[0] || !module.getActiveInPhase()[1] || !module.getActiveInPhase()[2] || !module.getActiveInPhase()[3] || !module.getActiveInPhase()[4])
                && (module.getActiveInPhase()[0] || module.getActiveInPhase()[1] || module.getActiveInPhase()[2] || module.getActiveInPhase()[3] || module.getActiveInPhase()[4])) {
            ttt.append(", ").append(textSupplier.get("tooltip.active_phases")).append(": ")
               .append(module.getActiveInPhase()[0] ? " 1 " : "")
               .append(module.getActiveInPhase()[1] ? " 2 " : "")
               .append(module.getActiveInPhase()[2] ? " 3 " : "")
               .append(module.getActiveInPhase()[3] ? " 4 " : "")
               .append(module.getActiveInPhase()[4] ? " 5 " : "");
        }
        if (module.getType() == ModuleType.SHIELD) {
            ttt.append(", ").append(textSupplier.get("tooltip.direction"))
               .append(": ").append(textSupplier.get("tooltip.direction." + module.getShieldDirection()[0].name().toLowerCase(Locale.ROOT)))
               .append(" - ").append(textSupplier.get("tooltip.direction." + module.getShieldDirection()[1].name().toLowerCase(Locale.ROOT)))
               .append(" - ").append(textSupplier.get("tooltip.direction." + module.getShieldDirection()[2].name().toLowerCase(Locale.ROOT)))
               .append(" - ").append(textSupplier.get("tooltip.direction." + module.getShieldDirection()[3].name().toLowerCase(Locale.ROOT)))
               .append(" - ").append(textSupplier.get("tooltip.direction." + module.getShieldDirection()[4].name().toLowerCase(Locale.ROOT)));
        }
        return ttt.append(NEW_LINE).toString();
    }

}
