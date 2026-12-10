package de.phlup.circuitchaos.client.gui;

import de.phlup.circuitchaos.client.service.ImageSupplier;
import de.phlup.circuitchaos.common.settings.ClientSettings;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;

import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

import static de.phlup.circuitchaos.client.gui.PictureConstants.*;
import static de.phlup.circuitchaos.common.enums.ModuleType.*;

public class TextAndMenuSupplier {

    private static final String LANGUAGE_RESOURCE_PATTERN = "classpath*:help/messages_*.properties";
    private static final String DEFAULT_LANGUAGE          = "en";

    private final ImageSupplier           imageSupplier;
    private final ResourcePatternResolver resourcePatternResolver;
    private final Map<String, Language>   languages = new TreeMap<>();

    private final ClientSettings clientSettings;

    private JMenu helpMenu;

    public TextAndMenuSupplier(ImageSupplier imageSupplier, ResourcePatternResolver resourcePatternResolver, ClientSettings clientSettings) {
        this.imageSupplier = imageSupplier;
        this.resourcePatternResolver = resourcePatternResolver;
        this.clientSettings = clientSettings;
        loadLanguages();
        if (!languages.containsKey(clientSettings.getLanguage())) {
            clientSettings.setLanguage(languages.containsKey(DEFAULT_LANGUAGE) ? DEFAULT_LANGUAGE : languages.keySet().stream().findFirst().orElse(DEFAULT_LANGUAGE));
        }
    }

    public JMenu createLanguageSelectorMenu() {
        JMenu       menu          = new JMenu(text("menu.language"));
        ButtonGroup languageGroup = new ButtonGroup();

        languages.values().forEach(language -> {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(language.displayName());
            item.setSelected(language.code().equals(clientSettings.getLanguage()));
            item.addActionListener(event -> {
                clientSettings.setLanguage(language.code());
                rebuildHelpMenu();
            });
            languageGroup.add(item);
            menu.add(item);
        });

        return menu;
    }

    public JMenu createHelpMenu() {
        helpMenu = new JMenu(text("menu.help"));
        rebuildHelpMenu();
        return helpMenu;
    }

    private void rebuildHelpMenu() {
        if (helpMenu != null) {
            helpMenu.removeAll();

            JMenu modules = new JMenu(text("menu.modules"));
            JMenu weapons = new JMenu(text("menu.weapons"));
            weapons.add(createEntry("module.main_laser", getGfxOfModuleType(MAIN_LASER)));
            weapons.add(createEntry("module.high_power_laser", getGfxOfModuleType(HIGH_POWER_LASER)));
            modules.add(weapons);

            JMenu dispensers = new JMenu(text("menu.dispensers"));
            dispensers.add(createEntry("module.mine_layer", getGfxOfModuleType(MINE_LAYER)));
            modules.add(dispensers);
            helpMenu.add(modules);

            JMenu courseElements = new JMenu(text("menu.course_elements"));
            JMenu walls          = new JMenu(text("menu.walls"));
            walls.add(createEntry("wall.solid", ICON_WALL_SOLID));
            walls.add(createEntry("wall.repulsor", ICON_WALL_REPULSOR));
            walls.add(createEntry("wall.one-way", ICON_WALL_ONE_WAY));
            walls.add(createEntry("wall.ledge", ICON_WALL_LEDGE));
            walls.add(createEntry("wall.ramp", ICON_WALL_RAMP));
            courseElements.add(walls);
            helpMenu.add(courseElements);
        }
    }

    private JMenu createEntry(String key, String imagePath) {
        JMenu     entry = new JMenu(text(key + ".name"));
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

        JTextArea description = new JTextArea(text(key + ".description"));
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

    public String text(String key) {
        Language language = languages.get(clientSettings.getLanguage());
        String   value    = language == null ? null : language.messages().getProperty(key);
        if (value == null && !DEFAULT_LANGUAGE.equals(clientSettings.getLanguage())) {
            Language fallback = languages.get(DEFAULT_LANGUAGE);
            value = fallback == null ? null : fallback.messages().getProperty(key);
        }
        return value == null ? key : value;
    }

    private void loadLanguages() {
        try {
            Resource[] resources = resourcePatternResolver.getResources(LANGUAGE_RESOURCE_PATTERN);
            Arrays.stream(resources).forEach(this::loadLanguage);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load help languages", e);
        }
    }

    private void loadLanguage(Resource resource) {
        Properties properties = new Properties();
        try (InputStream input = resource.getInputStream(); InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            properties.load(reader);
            String code = properties.getProperty("language.code");
            String name = properties.getProperty("language.name");
            if (code == null || name == null) {
                throw new IllegalStateException("Missing language.code or language.name in " + resource);
            }
            languages.put(code, new Language(code, name, properties));
        } catch (IOException e) {
            throw new IllegalStateException("Could not load help language " + resource, e);
        }
    }

    private record Language(String code, String displayName, Properties messages) {
    }
}
