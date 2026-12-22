package de.phlup.circuitchaos.client.gui;

import de.phlup.circuitchaos.client.service.ImageSupplier;
import de.phlup.circuitchaos.common.enums.ProgramType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Image;

import static de.phlup.circuitchaos.client.gui.PictureConstants.*;
import static de.phlup.circuitchaos.common.enums.ModuleType.*;
import static de.phlup.circuitchaos.common.enums.ObjectType.*;

@RequiredArgsConstructor
public class HelpMenuSupplier {

    private final ImageSupplier imageSupplier;
    private final TextSupplier  textSupplier;

    @Getter
    private JMenu helpMenu;

    public JMenu createHelpMenu() {
        helpMenu = new JMenu(textSupplier.get("menu.help"));
        rebuildHelpMenu();
        return helpMenu;
    }

    public void rebuildHelpMenu() {
        if (helpMenu != null) {
            helpMenu.removeAll();
            helpMenu.add(createGeneralHelpMenu());
            helpMenu.add(createProgramCardsHelpMenu());
            helpMenu.add(createCourseElementsHelpMenu());
            helpMenu.add(createModuleHelpMenu());
        }
    }

    private JMenu createGeneralHelpMenu() {
        JMenu general = new JMenu(textSupplier.get("menu.help.general"));
        general.add(createEntry("menu.help.general.concept", GFX_START, GFX_CHECKPOINT, GFX_FINISH));

        JMenu programming = new JMenu(textSupplier.get("menu.help.general.programming"));
        programming.add(createEntry("menu.help.general.programming.programming"));
        programming.add(createEntry("menu.help.general.programming.power_down"));
        programming.add(createEntry("menu.help.general.programming.sequence"));
        programming.add(createEntry("menu.help.general.programming.end"));
        general.add(programming);

        JMenu movement = new JMenu(textSupplier.get("menu.help.general.movement"));
        movement.add(createEntry("menu.help.general.movement.normal"));
        movement.add(createEntry("menu.help.general.movement.abysses"));
        movement.add(createEntry("menu.help.general.movement.walls"));
        movement.add(createEntry("menu.help.general.movement.flying"));
        movement.add(createEntry("menu.help.general.movement.interaction"));
        general.add(movement);

        JMenu damage = new JMenu(textSupplier.get("menu.help.general.damage"));
        damage.add(createEntry("menu.help.general.damage.damage"));
        damage.add(createEntry("menu.help.general.damage.repair"));
        damage.add(createEntry("menu.help.general.damage.modules"));
        general.add(damage);

        return general;
    }

    private JMenu createProgramCardsHelpMenu() {
        JMenu programCards = new JMenu(textSupplier.get("menu.help.program_instructions"));
        programCards.add(createEntry("menu.help.program_instructions.move_1", GFX_PROGRAMME.get(ProgramType.MOVE_1), GFX_PROGRAMME.get(ProgramType.MOVE_1) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.MOVE_1) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        programCards.add(createEntry("menu.help.program_instructions.move_2", GFX_PROGRAMME.get(ProgramType.MOVE_2), GFX_PROGRAMME.get(ProgramType.MOVE_2) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.MOVE_2) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        programCards.add(createEntry("menu.help.program_instructions.move_3", GFX_PROGRAMME.get(ProgramType.MOVE_3), GFX_PROGRAMME.get(ProgramType.MOVE_3) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.MOVE_3) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        programCards.add(createEntry("menu.help.program_instructions.move_4", GFX_PROGRAMME.get(ProgramType.MOVE_4), GFX_PROGRAMME.get(ProgramType.MOVE_4) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.MOVE_4) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        programCards.add(createEntry("menu.help.program_instructions.backup", GFX_PROGRAMME.get(ProgramType.BACKUP), GFX_PROGRAMME.get(ProgramType.BACKUP) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.BACKUP) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        programCards.add(createEntry("menu.help.program_instructions.backup_2", GFX_PROGRAMME.get(ProgramType.BACKUP_2), GFX_PROGRAMME.get(ProgramType.BACKUP_2) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.BACKUP_2) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        programCards.add(createEntry("menu.help.program_instructions.rotate_left", GFX_PROGRAMME.get(ProgramType.ROTATE_LEFT), GFX_PROGRAMME.get(ProgramType.ROTATE_LEFT) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.ROTATE_LEFT) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        programCards.add(createEntry("menu.help.program_instructions.rotate_right", GFX_PROGRAMME.get(ProgramType.ROTATE_RIGHT), GFX_PROGRAMME.get(ProgramType.ROTATE_RIGHT) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.ROTATE_RIGHT) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        programCards.add(createEntry("menu.help.program_instructions.u_turn", GFX_PROGRAMME.get(ProgramType.U_TURN), GFX_PROGRAMME.get(ProgramType.U_TURN) + GFX_PROGRAMME_SLOT_SUFFIX, GFX_PROGRAMME.get(ProgramType.U_TURN) + GFX_PROGRAMME_BLOCKED_SUFFIX));
        return programCards;
    }

    private JMenu createCourseElementsHelpMenu() {
        JMenu courseElements = new JMenu(textSupplier.get("menu.help.course_elements"));

        JMenu floor = new JMenu(textSupplier.get("menu.help.course_elements.floor"));
        floor.add(createEntry("menu.help.course_elements.floor.open_floor", GFX_OPEN_FLOOR + "0", GFX_OPEN_FLOOR + "1", GFX_OPEN_FLOOR + "2", GFX_OPEN_FLOOR + "3"));
        floor.add(createEntry("menu.help.course_elements.floor.abyss", ICON_ABYSS));
        floor.add(createEntry("menu.help.course_elements.floor.trapdoor", GFX_TRAPDOOR_3, GFX_TRAPDOOR_1, GFX_TRAPDOOR_2, GFX_TRAPDOOR_4, GFX_TRAPDOOR_5, GFX_TRAPDOOR_6));
        floor.add(createEntry("menu.help.course_elements.floor.pit_stop", GFX_PIT_STOP));
        floor.add(createEntry("menu.help.course_elements.floor.gears", ICON_GEARS_CW, ICON_GEARS_CCW));
        floor.add(createEntry("menu.help.course_elements.floor.conveyor_belt", ICON_CONVEYOR_BELT_STRAIGHT, ICON_CONVEYOR_BELT_CW, ICON_CONVEYOR_BELT_CCW, ICON_CONVEYOR_BELT_CW_CCW));
        floor.add(createEntry("menu.help.course_elements.floor.express_conveyor_belt", ICON_CONVEYOR_BELT_EXPRESS_STRAIGHT, ICON_CONVEYOR_BELT_EXPRESS_CW, ICON_CONVEYOR_BELT_EXPRESS_CCW, ICON_CONVEYOR_BELT_EXPRESS_CW_CCW));
        floor.add(createEntry("menu.help.course_elements.floor.switch", GFX_SWITCH));
        floor.add(createEntry("menu.help.course_elements.floor.water", GFX_WATER + "0", GFX_WATER + "1", GFX_WATER + "2", GFX_WATER + "3"));
        courseElements.add(floor);

        JMenu walls = new JMenu(textSupplier.get("menu.help.course_elements.walls"));
        walls.add(createEntry("menu.help.course_elements.walls.solid", ICON_WALL_SOLID));
        walls.add(createEntry("menu.help.course_elements.walls.repulsor", ICON_WALL_REPULSOR));
        walls.add(createEntry("menu.help.course_elements.walls.one-way", ICON_WALL_ONE_WAY));
        walls.add(createEntry("menu.help.course_elements.walls.ledge", ICON_WALL_LEDGE));
        walls.add(createEntry("menu.help.course_elements.walls.ramp", ICON_WALL_RAMP));
        courseElements.add(walls);

        JMenu mountedElements = new JMenu(textSupplier.get("menu.help.course_elements.mounted_elements"));
        mountedElements.add(createEntry("menu.help.course_elements.mounted_elements.single_laser", ICON_LASER_1));
        mountedElements.add(createEntry("menu.help.course_elements.mounted_elements.double_laser", ICON_LASER_2));
        mountedElements.add(createEntry("menu.help.course_elements.mounted_elements.triple_laser", ICON_LASER_3));
        mountedElements.add(createEntry("menu.help.course_elements.mounted_elements.pressure_beam", ICON_PRESSURE_BEAM));
        mountedElements.add(createEntry("menu.help.course_elements.mounted_elements.tractor_beam", ICON_TRACTOR_BEAM));
        mountedElements.add(createEntry("menu.help.course_elements.mounted_elements.pusher", ICON_PUSHER));
        courseElements.add(mountedElements);

        JMenu objects = new JMenu(textSupplier.get("menu.help.course_elements.objects"));
        objects.add(createEntry("menu.help.course_elements.objects.glue", getGfxOfObjectType(GLUE) + "0", getGfxOfObjectType(GLUE) + "1", getGfxOfObjectType(GLUE) + "2", getGfxOfObjectType(GLUE) + "3", getGfxOfObjectType(GLUE) + "4"));
        objects.add(createEntry("menu.help.course_elements.objects.oil", getGfxOfObjectType(OIL) + "0", getGfxOfObjectType(OIL) + "1", getGfxOfObjectType(OIL) + "2", getGfxOfObjectType(OIL) + "3", getGfxOfObjectType(OIL) + "4"));
        objects.add(createEntry("menu.help.course_elements.objects.portal", getGfxOfObjectType(PORTAL_BLUE), getGfxOfObjectType(PORTAL_GREEN), getGfxOfObjectType(PORTAL_PURPLE), getGfxOfObjectType(PORTAL_RED), getGfxOfObjectType(PORTAL_YELLOW)));
        objects.add(createEntry("menu.help.course_elements.objects.mine", getGfxOfObjectType(MINE)));
        objects.add(createEntry("menu.help.course_elements.objects.proximity_mine", getGfxOfObjectType(PROXIMITY_MINE)));
        objects.add(createEntry("menu.help.course_elements.objects.randomizer", getGfxOfObjectType(RANDOMIZER)));
        objects.add(createEntry("menu.help.course_elements.objects.teleporter", getGfxOfObjectType(TELEPORTER)));
        courseElements.add(objects);

        return courseElements;
    }

    private JMenu createModuleHelpMenu() {
        JMenu modules = new JMenu(textSupplier.get("menu.help.modules"));
        JMenu weapons = new JMenu(textSupplier.get("menu.help.modules.weapons"));
        weapons.add(createEntry("menu.help.modules.weapons.main_laser", getGfxOfModuleType(MAIN_LASER), GFX_LASER_BEAM_1));
        weapons.add(createEntry("menu.help.modules.weapons.double_barrel_laser", getGfxOfModuleType(DOUBLE_BARREL_LASER), GFX_LASER_BEAM_1));
        weapons.add(createEntry("menu.help.modules.weapons.high_power_laser", getGfxOfModuleType(HIGH_POWER_LASER), GFX_LASER_BEAM_1));
        weapons.add(createEntry("menu.help.modules.weapons.rear_laser", getGfxOfModuleType(REAR_LASER), GFX_LASER_BEAM_1));
        weapons.add(createEntry("menu.help.modules.weapons.exchange_beam", getGfxOfModuleType(EXCHANGE_BEAM), GFX_EXCHANGE_BEAM));
        weapons.add(createEntry("menu.help.modules.weapons.pressure_beam", getGfxOfModuleType(PRESSURE_BEAM), GFX_PRESSURE_BEAM));
        weapons.add(createEntry("menu.help.modules.weapons.tractor_beam", getGfxOfModuleType(TRACTOR_BEAM), GFX_TRACTOR_BEAM));
        weapons.add(createEntry("menu.help.modules.weapons.spin_left_beam", getGfxOfModuleType(SPIN_LEFT_BEAM), GFX_SPIN_LEFT_BEAM));
        weapons.add(createEntry("menu.help.modules.weapons.spin_right_beam", getGfxOfModuleType(SPIN_RIGHT_BEAM), GFX_SPIN_RIGHT_BEAM));
        modules.add(weapons);

        JMenu dispensers = new JMenu(textSupplier.get("menu.help.modules.dispensers"));
        dispensers.add(createEntry("menu.help.modules.dispensers.bridge_projector", getGfxOfModuleType(BRIDGE_PROJECTOR), GFX_OPEN_FLOOR + "0"));
        dispensers.add(createEntry("menu.help.modules.dispensers.glue_dispenser", getGfxOfModuleType(GLUE_DISPENSER), getGfxOfObjectType(GLUE) + "0", getGfxOfObjectType(GLUE) + "1", getGfxOfObjectType(GLUE) + "2"));
        dispensers.add(createEntry("menu.help.modules.dispensers.oil_dispenser", getGfxOfModuleType(OIL_DISPENSER), getGfxOfObjectType(OIL) + "0", getGfxOfObjectType(OIL) + "1", getGfxOfObjectType(OIL) + "2"));
        dispensers.add(createEntry("menu.help.modules.dispensers.mobile_teleporter", getGfxOfModuleType(MOBILE_TELEPORTER), getGfxOfObjectType(TELEPORTER)));
        dispensers.add(createEntry("menu.help.modules.dispensers.mobile_randomizer", getGfxOfModuleType(MOBILE_RANDOMIZER), getGfxOfObjectType(RANDOMIZER)));
        dispensers.add(createEntry("menu.help.modules.dispensers.mine_layer", getGfxOfModuleType(MINE_LAYER), getGfxOfObjectType(MINE)));
        dispensers.add(createEntry("menu.help.modules.dispensers.proximity_mine_layer", getGfxOfModuleType(PROXIMITY_MINE_LAYER), getGfxOfObjectType(PROXIMITY_MINE)));
        modules.add(dispensers);

        JMenu movement = new JMenu(textSupplier.get("menu.help.modules.movement"));
        movement.add(createEntry("menu.help.modules.movement.hovercraft", getGfxOfModuleType(HOVERCRAFT), FOLDER_ROBOTS_FLYING + imageSupplier.getKnownRobotPictures().getFirst()));
        movement.add(createEntry("menu.help.modules.movement.extra_program", getGfxOfModuleType(EXTRA_PROGRAM), GFX_PROGRAMME_NOT_SET));
        movement.add(createEntry("menu.help.modules.movement.overdrive", getGfxOfModuleType(OVERDRIVE), GFX_PROGRAMME.get(ProgramType.MOVE_4)));
        movement.add(createEntry("menu.help.modules.movement.reverse_drive", getGfxOfModuleType(REVERSE_DRIVE), GFX_PROGRAMME.get(ProgramType.BACKUP_2)));
        movement.add(createEntry("menu.help.modules.movement.brakes", getGfxOfModuleType(BRAKES)));
        movement.add(createEntry("menu.help.modules.movement.gyroscopic_stabilizer", getGfxOfModuleType(GYROSCOPIC_STABILIZER)));
        modules.add(movement);

        JMenu defense = new JMenu(textSupplier.get("menu.help.modules.defense"));
        defense.add(createEntry("menu.help.modules.defense.layered_armor", getGfxOfModuleType(LAYERED_ARMOR)));
        defense.add(createEntry("menu.help.modules.defense.shield", getGfxOfModuleType(SHIELD), GFX_ADD_ON_SHIELD));
        defense.add(createEntry("menu.help.modules.defense.power_down_shield", getGfxOfModuleType(POWER_DOWN_SHIELD), GFX_ADD_ON_POWER_DOWN_SHIELD));
        modules.add(defense);

        JMenu other = new JMenu(textSupplier.get("menu.help.modules.other"));
        other.add(createEntry("menu.help.modules.other.mechanical_arm", getGfxOfModuleType(MECHANICAL_ARM)));
        other.add(createEntry("menu.help.modules.other.ramming_armor", getGfxOfModuleType(RAMMING_ARMOR), GFX_ADD_ON_RAMMING_ARMOR));
        other.add(createEntry("menu.help.modules.other.superior_archive_copy", getGfxOfModuleType(SUPERIOR_ARCHIVE_COPY)));
        modules.add(other);

        return modules;
    }

    private JMenu createEntry(String key, String... imagePaths) {
        String title   = textSupplier.get(key + ".name");
        JMenu  entry   = new JMenu(title);
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        content.add(titleLabel, BorderLayout.NORTH);

        JPanel details = new JPanel(new BorderLayout(12, 0));
        JPanel images  = new JPanel();
        images.setLayout(new BoxLayout(images, BoxLayout.Y_AXIS));
        if (imagePaths != null) {
            ImageIcon menuIcon = createMenuIcon(imagePaths, images);
            if (menuIcon != null) {
                entry.setIcon(menuIcon);
            }
        }
        if (images.getComponentCount() > 0) {
            details.add(images, BorderLayout.WEST);
        }

        JTextArea description = new JTextArea(textSupplier.get(key + ".description"));
        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setOpaque(false);
        description.setFocusable(false);
        Dimension descriptionSize = getDescriptionSize(description);
        description.setPreferredSize(descriptionSize);
        JScrollPane descriptionPane = new JScrollPane(description);
        descriptionPane.setBorder(null);
        descriptionPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        descriptionPane.setFocusable(false);
        descriptionPane.setPreferredSize(new Dimension(descriptionSize.width, Math.min(420, descriptionSize.height)));
        details.add(descriptionPane, BorderLayout.CENTER);
        content.add(details, BorderLayout.CENTER);
        entry.add(content);
        return entry;
    }

    private Dimension getDescriptionSize(JTextArea description) {
        int         width     = 360;
        int         wrapWidth = width - 32;
        FontMetrics metrics   = description.getFontMetrics(description.getFont());
        int         lineCount = 0;

        for (String paragraph : description.getText().split("\\R", -1)) {
            if (paragraph.isEmpty()) {
                lineCount++;
                continue;
            }
            int lineWidth = 0;
            for (String word : paragraph.split("\\s+")) {
                int wordWidth      = metrics.stringWidth(word);
                int separatorWidth = lineWidth == 0 ? 0 : metrics.charWidth(' ');
                if (lineWidth > 0 && lineWidth + separatorWidth + wordWidth > wrapWidth) {
                    lineCount++;
                    lineWidth = wordWidth;
                } else {
                    lineWidth += separatorWidth + wordWidth;
                }
            }
            lineCount++;
        }

        int height = Math.max(90, lineCount * metrics.getHeight() + 16);
        return new Dimension(width, height);
    }

    private ImageIcon createMenuIcon(String[] imagePaths, JPanel images) {
        ImageIcon menuIcon = null;
        for (String imagePath : imagePaths) {
            if (imagePath == null) {
                continue;
            }
            ImageIcon image = imageSupplier.getImageIconPlain(imagePath);
            if (image == null) {
                continue;
            }
            if (menuIcon == null) {
                menuIcon = scale(image, 32);
            }
            if (images.getComponentCount() > 0) {
                images.add(Box.createVerticalStrut(8));
            }
            JLabel imageLabel = new JLabel(scale(image, 96));
            imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            images.add(imageLabel);
        }
        return menuIcon;
    }

    private ImageIcon scale(ImageIcon icon, int maxWidth) {
        Image image          = icon.getImage();
        int   originalWidth  = icon.getIconWidth();
        int   originalHeight = icon.getIconHeight();

        double scale  = Math.min(1.0, (double) maxWidth / originalWidth);
        int    width  = (int) Math.round(originalWidth * scale);
        int    height = (int) Math.round(originalHeight * scale);

        return new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

}
