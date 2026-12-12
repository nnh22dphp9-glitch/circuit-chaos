package de.phlup.circuitchaos.client.gui;

import de.phlup.circuitchaos.client.service.ImageSupplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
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
            weapons.add(createEntry("menu.help.modules.weapons.main_laser", getGfxOfModuleType(MAIN_LASER)));
            weapons.add(createEntry("menu.help.modules.weapons.high_power_laser", getGfxOfModuleType(HIGH_POWER_LASER)));
            modules.add(weapons);

            JMenu dispensers = new JMenu(textSupplier.get("menu.help.modules.dispensers"));
            dispensers.add(createEntry("menu.help.modules.dispensers.mine_layer", getGfxOfModuleType(MINE_LAYER)));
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

    private JMenu createEntry(String key, String imagePath) {
        JMenu     entry = new JMenu(textSupplier.get(key + ".name"));
        ImageIcon image = null;
        if (imagePath != null) {
            image = imageSupplier.getImageIconPlain(imagePath);
            entry.setIcon(scale(image, 32, 32));
        }

        JPanel content = new JPanel(new BorderLayout(12, 0));
        content.setBorder(new EmptyBorder(8, 8, 8, 8));
        if (image != null) {
            content.add(new JLabel(scale(image, 96, 96)), BorderLayout.WEST);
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

    private ImageIcon scale(ImageIcon icon, int maxWidth, int maxHeight) {
        Image image          = icon.getImage();
        int   originalWidth  = icon.getIconWidth();
        int   originalHeight = icon.getIconHeight();

        double scale  = Math.min((double) maxWidth / originalWidth, (double) maxHeight / originalHeight);
        int    width  = (int) Math.round(originalWidth * scale);
        int    height = (int) Math.round(originalHeight * scale);

        return new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

}
