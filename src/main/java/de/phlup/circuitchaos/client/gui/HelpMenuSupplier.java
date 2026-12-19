package de.phlup.circuitchaos.client.gui;

import de.phlup.circuitchaos.client.service.ImageSupplier;
import de.phlup.circuitchaos.common.enums.ObjectType;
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
            dispensers.add(createEntry("menu.help.modules.dispensers.mine_layer", getGfxOfModuleType(MINE_LAYER), getGfxOfObjectType(ObjectType.MINE)));
            modules.add(dispensers);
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
        JMenu  entry   = new JMenu(textSupplier.get(key + ".name"));
        JPanel content = new JPanel(new BorderLayout(12, 0));
        content.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel images = new JPanel();
        images.setLayout(new BoxLayout(images, BoxLayout.Y_AXIS));
        ImageIcon menuIcon = null;
        if (imagePaths != null) {
            menuIcon = createMenuItem(imagePaths, menuIcon, images);
        }
        if (menuIcon != null) {
            entry.setIcon(menuIcon);
        }
        if (images.getComponentCount() > 0) {
            content.add(images, BorderLayout.WEST);
        }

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

    private ImageIcon createMenuItem(String[] imagePaths, ImageIcon menuIcon, JPanel images) {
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
