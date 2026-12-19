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
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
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
            helpMenu.add(modules);

            JMenu courseElements = new JMenu(textSupplier.get("menu.help.course_elements"));
            JMenu walls          = new JMenu(textSupplier.get("menu.help.course_elements.walls"));
            walls.add(createEntry("menu.help.course_elements.walls.solid", ICON_WALL_SOLID));
            walls.add(createEntry("menu.help.course_elements.walls.repulsor", ICON_WALL_REPULSOR));
            walls.add(createEntry("menu.help.course_elements.walls.one-way", ICON_WALL_ONE_WAY));
            walls.add(createEntry("menu.help.course_elements.walls.ledge", ICON_WALL_LEDGE));
            walls.add(createEntry("menu.help.course_elements.walls.ramp", ICON_WALL_RAMP));
            courseElements.add(walls);
            helpMenu.add(courseElements);
        }
    }

    private JMenu createEntry(String key, String... imagePaths) {
        String title   = textSupplier.get(key + ".name");
        JMenu  entry   = new JMenu(title);
        JPanel content = new JPanel(new BorderLayout(12, 0));
        content.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel images = new JPanel();
        images.setLayout(new BoxLayout(images, BoxLayout.Y_AXIS));
        if (imagePaths != null) {
            ImageIcon menuIcon = createMenuIcon(imagePaths, images);
            if (menuIcon != null) {
                entry.setIcon(menuIcon);
            }
        }
        if (images.getComponentCount() > 0) {
            content.add(images, BorderLayout.WEST);
        }

        JTextArea titleArea = new JTextArea(title);
        titleArea.setEditable(false);
        titleArea.setLineWrap(false);
        titleArea.setWrapStyleWord(false);
        titleArea.setOpaque(false);
        content.add(titleArea, BorderLayout.NORTH);

        JTextArea description = new JTextArea(textSupplier.get(key + ".description"));
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setOpaque(false);
        description.setPreferredSize(new Dimension(300, 90));
        content.add(description, BorderLayout.CENTER);
        entry.add(content);
        return entry;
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
