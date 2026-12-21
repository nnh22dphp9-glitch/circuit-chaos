package de.phlup.circuitchaos.client.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.phlup.circuitchaos.client.ClientToServerConnection;
import de.phlup.circuitchaos.client.gui.CourseArranger;
import de.phlup.circuitchaos.client.gui.EditorGui;
import de.phlup.circuitchaos.client.gui.GameGui;
import de.phlup.circuitchaos.client.gui.GuiHelper;
import de.phlup.circuitchaos.client.gui.PictureConstants;
import de.phlup.circuitchaos.client.gui.TextSupplier;
import de.phlup.circuitchaos.common.CircuitChaosException;
import de.phlup.circuitchaos.common.model.GameAttributes;
import de.phlup.circuitchaos.common.model.GameItem;
import de.phlup.circuitchaos.common.model.Registration;
import de.phlup.circuitchaos.common.settings.ClientSettings;
import de.phlup.circuitchaos.common.settings.GameSettings;
import de.phlup.circuitchaos.server.GlobalServerAttributes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@Profile("!headless")
public class CircuitChaosGui implements GuiHelper {

    public static UUID lastRequestedNewGame;

    private final ResourceLoader           resourceLoader;
    private final ResourcePatternResolver  resourcePatternResolver;
    private final ClientSettings           clientSettings;
    private final ClientToServerConnection clientToServerConnection;
    private final GameSettings             gameSettings;
    private final AudioSupplier            audioSupplier;
    private final CourseLoader             courseLoader;
    private final ObjectMapper             objectMapper;
    private final TextSupplier             textSupplier;

    private ImageSupplier       imageSupplier;
    private JTextArea           serverAddressInput;
    private JComboBox<GameItem> gameChooser;
    private JButton             watchButton;
    private JButton             playButton;

    public CircuitChaosGui(ResourceLoader resourceLoader, ResourcePatternResolver resourcePatternResolver, ClientSettings clientSettings,
                           ClientToServerConnection clientToServerConnection, GameSettings gameSettings, AudioSupplier audioSupplier,
                           CourseLoader courseLoader, ObjectMapper objectMapper) {
        this.resourceLoader = resourceLoader;
        this.resourcePatternResolver = resourcePatternResolver;
        this.clientSettings = clientSettings;
        this.clientToServerConnection = clientToServerConnection;
        this.gameSettings = gameSettings;
        this.audioSupplier = audioSupplier;
        this.courseLoader = courseLoader;
        this.objectMapper = objectMapper;
        this.textSupplier = new TextSupplier(resourcePatternResolver, clientSettings.getLanguage());
    }

    @SuppressWarnings("unused")
    @EventListener(ApplicationReadyEvent.class)
    public void initClientGUI() throws IOException {
        ClientSettings.Theme theme = determineTheme();
        this.imageSupplier = new ImageSupplier(theme, resourceLoader, resourcePatternResolver);
        JFrame frame = new JFrame(textSupplier.get("window.title") + " - " + clientSettings.getOwnUrl());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(getStartPanel());
        frame.setResizable(false);
        addMenuBar(frame);
        frame.pack();
        frame.setVisible(true);
        refreshServerGames();
    }

    private ClientSettings.Theme determineTheme() {
        Collection<ClientSettings.Theme> themes = clientSettings.getThemeCollection();
        if (themes.isEmpty()) {
            log.error("No theme found");
        }
        for (ClientSettings.Theme t : themes) {
            if (t.getName().equals(clientSettings.getDefaultTheme())) {
                return t;
            }
        }
        //noinspection OptionalGetWithoutIsPresent
        ClientSettings.Theme theme = themes.stream().findFirst().get();
        log.info("No default theme set - using '{}'", theme.getName());
        return theme;
    }

    private void addMenuBar(JFrame frame) {
        JMenuBar menuBar    = new JMenuBar();
        JMenu    editorMenu = new JMenu(textSupplier.get("menu.editor"));
        menuBar.add(editorMenu);
        JMenuItem showEditor = new JMenuItem(textSupplier.get("menu.editor.open"));
        showEditor.setEnabled(true);
        showEditor.addActionListener(e -> {
            try {
                new EditorGui(resourceLoader, resourcePatternResolver, clientSettings, courseLoader, textSupplier).open();
            } catch (IOException ioe) {
                log.error("IOException on initiating theme", ioe);
            }
        });
        editorMenu.add(showEditor);
        frame.setJMenuBar(menuBar);
    }

    private Container getStartPanel() {
        GridBagLayout gridBagLayout = new GridBagLayout();
        JPanel        mainPanel     = new JPanel(gridBagLayout);
        JCheckBox     pollingBox    = new JCheckBox(" " + textSupplier.get("polling") + " ");
        JTextArea robotName = new JTextArea(clientSettings.getDefaultRobotNames().get(
                GlobalServerAttributes.RANDOM.nextInt(clientSettings.getDefaultRobotNames().size())), 1, 50);
        int y = 1;
        addComponentToPanel(createRobotChooser(robotName), mainPanel, gridBagLayout, 1, y++, 1, GridBagConstraints.WEST);
        addComponentToPanel(new JLabel(" "), mainPanel, gridBagLayout, 1, y++, 1, GridBagConstraints.WEST);
        addComponentToPanel(createNewGamePanel(pollingBox, robotName), mainPanel, gridBagLayout, 1, y++, 1, GridBagConstraints.WEST);
        addComponentToPanel(new JLabel(" "), mainPanel, gridBagLayout, 1, y++, 1, GridBagConstraints.WEST);
        addComponentToPanel(createConnectToPreparingGamePanel(pollingBox, robotName), mainPanel, gridBagLayout, 1, y++, 1, GridBagConstraints.WEST);
        addComponentToPanel(new JLabel(" "), mainPanel, gridBagLayout, 1, y++, 1, GridBagConstraints.WEST);
        addComponentToPanel(new JLabel(" "), mainPanel, gridBagLayout, 1, y, 1, GridBagConstraints.WEST);

        JPanel headerPanel = getHeaderPanel();
        headerPanel.add(mainPanel, BorderLayout.SOUTH);
        return getSidePanel(headerPanel);
    }

    private JPanel createConnectToPreparingGamePanel(JCheckBox pollingBox, JTextArea robotName) {
        JPanel connectPanel = new JPanel(new BorderLayout());
        connectPanel.setBorder(new TitledBorder(new LineBorder(Color.black), " " + textSupplier.get("connect") + " "));
        connectPanel.add(createServerRow(), BorderLayout.NORTH);
        connectPanel.add(createGameChooserRow(), BorderLayout.CENTER);
        watchButton = new JButton(textSupplier.get("connect.watch"));
        watchButton.addActionListener(e -> playOrWatch(true, pollingBox.isSelected(), robotName.getText().trim()));
        watchButton.setEnabled(false);
        playButton = new JButton(textSupplier.get("connect.play"));
        playButton.addActionListener(e -> playOrWatch(false, pollingBox.isSelected(), robotName.getText().trim()));
        playButton.setEnabled(false);
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(pollingBox);
        panel.add(watchButton);
        panel.add(playButton);
        connectPanel.add(panel, BorderLayout.SOUTH);
        return connectPanel;
    }

    private JPanel createRobotChooser(JTextArea robotName) {
        robotName.setLineWrap(false);
        JPanel robotNamePanel = new JPanel(new BorderLayout());
        robotNamePanel.setBorder(new TitledBorder(new LineBorder(Color.black), " " + textSupplier.get("robot") + " "));
        robotNamePanel.add(new JLabel(" " + textSupplier.get("robot.name") + ":   "), BorderLayout.WEST);
        robotNamePanel.add(robotName, BorderLayout.EAST);
        return robotNamePanel;
    }

    private JPanel createNewGamePanel(JCheckBox pollingBox, JTextArea robotName) {
        JPanel newGamePanel = new JPanel(new BorderLayout());
        newGamePanel.setBorder(new TitledBorder(new LineBorder(Color.black), " " + textSupplier.get("create") + " "));
        JPanel newGameNamePanel = new JPanel(new BorderLayout());
        newGameNamePanel.add(new JLabel(" " + textSupplier.get("create.name") + ":   "), BorderLayout.WEST);
        JTextArea nameOfNewGame = new JTextArea(textSupplier.get("create.name.suggestion"), 1, 50);
        nameOfNewGame.setLineWrap(false);
        newGameNamePanel.add(nameOfNewGame, BorderLayout.EAST);
        newGameNamePanel.add(new JLabel(" "), BorderLayout.SOUTH);
        newGamePanel.add(newGameNamePanel, BorderLayout.WEST);
        JButton newGameButton = new JButton(textSupplier.get("create.create"));
        newGameButton.addActionListener(e -> startNewGame(nameOfNewGame.getText(), pollingBox.isSelected(), robotName.getText().trim()));
        newGameButton.setEnabled(true);
        newGamePanel.add(newGameButton, BorderLayout.EAST);
        return newGamePanel;
    }

    private JPanel getSidePanel(JPanel content) {
        JPanel sidePanel = new JPanel(new BorderLayout());
        sidePanel.add(new JLabel(new ImageIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB))), BorderLayout.NORTH);
        sidePanel.add(new JLabel(new ImageIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB))), BorderLayout.WEST);
        sidePanel.add(new JLabel(new ImageIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB))), BorderLayout.EAST);
        sidePanel.add(content, BorderLayout.CENTER);
        return sidePanel;
    }

    private JPanel getHeaderPanel() {
        JLabel headerImageLabel = new JLabel(createNewHeaderImageIcon());
        JPanel borderPanel      = new JPanel(new BorderLayout());
        borderPanel.add(headerImageLabel, BorderLayout.CENTER);
        return borderPanel;
    }

    private ImageIcon createNewHeaderImageIcon() {
        String        logoFile = PictureConstants.GFX_LOGO;
        BufferedImage bi       = new BufferedImage(450, 225, BufferedImage.TYPE_INT_ARGB);
        Graphics2D    gr       = bi.createGraphics();
        gr.drawImage(imageSupplier.getImageIconPlain(logoFile).getImage(), 0, 0, null);
        gr.dispose();
        return new ImageIcon(bi);
    }

    private void startNewGame(String gameName, boolean pull, String robotName) {
        GameAttributes gameAttributes = null;
        try {
            lastRequestedNewGame = UUID.randomUUID();

            Registration clientRegistration = new Registration();
            clientRegistration.setGameName(gameName);
            clientRegistration.setId(lastRequestedNewGame);
            clientRegistration.setUrl(clientSettings.getOwnUrl() + "/client/" + clientRegistration.getId());
            clientRegistration.setWatchOnly(false);
            clientRegistration.setPull(pull);
            clientRegistration.setRobotName(robotName);

            String gameUrl = serverAddressInput.getText().trim() + "/game";
            UUID   gameId  = clientToServerConnection.createGame(gameUrl, clientRegistration);

            gameAttributes = new GameAttributes(gameId, clientRegistration, gameUrl + "/" + gameId, false);

            GameGui gui = new GameGui(resourceLoader, resourcePatternResolver, audioSupplier, textSupplier, clientToServerConnection, gameAttributes, clientSettings);
            gameAttributes.setGameGui(gui);
            gui.setCourseArranger(new CourseArranger(gui, gameSettings, courseLoader, objectMapper, clientSettings, textSupplier));
        } catch (Exception exc) {
            log.error("Exception occurred - shutting game down", exc);
            if (gameAttributes != null) {
                GameGui gameGui = gameAttributes.getGameGui();
                if (gameGui != null) {
                    gameGui.end();
                }
            }
        }
    }

    private void playOrWatch(boolean watchOnly, boolean pull, String robotName) {
        GameItem selectedGame = (GameItem) gameChooser.getSelectedItem();
        if (selectedGame == null || StringUtils.hasText(selectedGame.getErrorMessage())) {
            throw new CircuitChaosException(textSupplier.get("no_game_selected"));
        }
        GameAttributes gameAttributes = null;
        try {
            Registration clientRegistration = new Registration();
            clientRegistration.setId(UUID.randomUUID());
            if (!pull) {
                clientRegistration.setUrl(clientSettings.getOwnUrl() + "/client/" + clientRegistration.getId());
            }
            clientRegistration.setWatchOnly(watchOnly);
            clientRegistration.setGameName(selectedGame.getGameName());
            clientRegistration.setPull(pull);
            clientRegistration.setRobotName(robotName);

            UUID   gameId  = selectedGame.getGameId();
            String gameUrl = serverAddressInput.getText().trim() + "/game/" + gameId;
            clientToServerConnection.registerAsWatcher(gameUrl, clientRegistration);

            gameAttributes = new GameAttributes(gameId, clientRegistration, gameUrl, watchOnly);
            GameGui gameGui = new GameGui(resourceLoader, resourcePatternResolver, audioSupplier, textSupplier, clientToServerConnection, gameAttributes, clientSettings);
            gameAttributes.setGameGui(gameGui);
        } catch (Exception exc) {
            log.error("Exception occurred - shutting game down", exc);
            if (gameAttributes != null) {
                GameGui gameGui = gameAttributes.getGameGui();
                if (gameGui != null) {
                    gameGui.end();
                }
            }
        }
    }

    private JPanel createGameChooserRow() {
        JPanel gameRow   = new JPanel(new BorderLayout());
        JLabel gameLabel = new JLabel("   " + textSupplier.get("game") + ":   ");
        gameRow.add(gameLabel, BorderLayout.WEST);
        gameChooser = new JComboBox<>();
        gameChooser.setEditable(false);
        gameChooser.addItem(new GameItem("  ---   " + textSupplier.get("no_game_found") + "  ---   "));
        gameRow.add(gameChooser, BorderLayout.CENTER);
        return gameRow;
    }

    private JPanel createServerRow() {
        JPanel serverRow   = new JPanel(new FlowLayout());
        JLabel serverLabel = new JLabel(textSupplier.get("server") + ":   ");
        serverRow.add(serverLabel);
        serverAddressInput = new JTextArea(clientSettings.getServerUrl(), 1, 50);
        serverRow.add(serverAddressInput);
        JButton refreshButton = new JButton(textSupplier.get("server.refresh"));
        refreshButton.addActionListener(e -> refreshServerGames());
        serverRow.add(refreshButton);
        return serverRow;
    }

    private void refreshServerGames() {
        String serverAddress = serverAddressInput.getText();
        try {
            Set<GameItem> allPreparingGames = clientToServerConnection.getAllPreparingGames(serverAddress);
            gameChooser.removeAllItems();
            if (allPreparingGames.isEmpty()) {
                gameChooser.addItem(new GameItem("  ---   " + textSupplier.get("no_game_found") + "  ---   "));
                watchButton.setEnabled(false);
                playButton.setEnabled(false);
            } else {
                for (GameItem game : allPreparingGames) {
                    gameChooser.addItem(game);
                }
                watchButton.setEnabled(true);
                playButton.setEnabled(true);
            }
        } catch (Exception exc) {
            gameChooser.removeAllItems();
            gameChooser.addItem(new GameItem("ERROR: %s - %s".formatted(exc.getClass().getSimpleName(), exc.getMessage())));
            log.info(exc.getMessage(), exc);
            watchButton.setEnabled(false);
            playButton.setEnabled(false);
        }
    }

}
