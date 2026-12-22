package de.phlup.circuitchaos.client.gui;

import de.phlup.circuitchaos.client.service.CourseLoader;
import de.phlup.circuitchaos.common.CourseHandler;
import de.phlup.circuitchaos.common.enums.CourseState;
import de.phlup.circuitchaos.common.enums.Direction;
import de.phlup.circuitchaos.common.enums.Floortype;
import de.phlup.circuitchaos.common.enums.ObjectType;
import de.phlup.circuitchaos.common.enums.Step;
import de.phlup.circuitchaos.common.enums.WallType;
import de.phlup.circuitchaos.common.model.course.Checkpoint;
import de.phlup.circuitchaos.common.model.course.Course;
import de.phlup.circuitchaos.common.model.course.CourseObject;
import de.phlup.circuitchaos.common.model.course.CourseProperties;
import de.phlup.circuitchaos.common.model.course.Floor;
import de.phlup.circuitchaos.common.records.Position;
import de.phlup.circuitchaos.common.records.Range;
import de.phlup.circuitchaos.common.settings.ClientSettings;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.ResourcePatternResolver;

import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static de.phlup.circuitchaos.client.gui.PictureConstants.GFX_LOGO_SMALL;
import static de.phlup.circuitchaos.client.gui.PictureConstants.GFX_NO_ACTION;
import static de.phlup.circuitchaos.common.enums.Direction.*;
import static de.phlup.circuitchaos.common.enums.Floortype.*;
import static javax.swing.JFileChooser.APPROVE_OPTION;

@Slf4j
public class EditorGui extends BaseGui implements GuiHelper {

    private final CourseLoader courseLoader;
    private final JFrame       editorFrame;

    private File currentFileDirectory;

    private final JComboBox<Floortype> floortypeBox       = new JComboBox<>();
    private final JLabel               directionLabel     = new JLabel();
    private final JButton              directionButton    = new JButton();
    private final JLabel               pusherLabel        = new JLabel();
    private final JButton              pusherButton       = new JButton();
    private final JLabel               switchLabel        = new JLabel();
    private final JTextField           switchTargetX      = new JTextField(4);
    private final JTextField           switchTargetY      = new JTextField(4);
    private final JLabel               activeInPhaseLabel = new JLabel();
    private final JCheckBox[]          activeInPhase      = new JCheckBox[]{new JCheckBox(), new JCheckBox(), new JCheckBox(), new JCheckBox(), new JCheckBox()};
    private final JLabel               waterLabel         = new JLabel();
    private final JCheckBox            waterBox           = new JCheckBox();
    private final JLabel               wallsLabel         = new JLabel();
    private final JComboBox<WallType>  wallNorth          = new JComboBox<>();
    private final JComboBox<WallType>  wallEast           = new JComboBox<>();
    private final JComboBox<WallType>  wallSouth          = new JComboBox<>();
    private final JComboBox<WallType>  wallWest           = new JComboBox<>();
    private final JButton              levelMinus         = new JButton(" - ");
    private final JLabel               levelLabel         = new JLabel(" 0 ");
    private final JButton              levelPlus          = new JButton(" + ");
    private final JLabel               beamLabel          = new JLabel();
    private final JComboBox<String>    beamChooserNorth   = new JComboBox<>();
    private final JComboBox<String>    beamChooserEast    = new JComboBox<>();
    private final JComboBox<String>    beamChooserSouth   = new JComboBox<>();
    private final JComboBox<String>    beamChooserWest    = new JComboBox<>();
    private final JLabel               objectLabel        = new JLabel();
    private final JComboBox<String>    objectBox          = new JComboBox<>();
    private final JTextField           portalTargetX      = new JTextField(4);
    private final JTextField           portalTargetY      = new JTextField(4);
    private final JButton              checkpointButton   = new JButton();
    @Getter
    private final JCheckBox            copyCheckbox       = new JCheckBox();

    private boolean   updatingFields        = true;
    @NotNull
    private Direction conveyorBeltDirection = NORTH;
    @Nullable
    private Direction pusherDirection       = null;

    @Getter
    @Setter
    private Floor selectedFloor;

    public EditorGui(@NotNull ResourceLoader resourceLoader,
                     @NotNull ResourcePatternResolver resourcePatternResolver,
                     @NotNull ClientSettings clientSettings,
                     @NotNull CourseLoader courseLoader,
                     @NotNull TextSupplier textSupplier) throws IOException {
        super(resourceLoader, resourcePatternResolver, clientSettings, textSupplier, null);
        this.courseLoader = courseLoader;
        currentFileDirectory = new File(clientSettings.getCourseDirectories().stream()
                                                      .filter(s -> s.startsWith("file:")).findFirst()
                                                      .orElse("file:.").substring(5));
        state = CourseState.EDITOR;
        editorFrame = new JFrame(textSupplier.get("window.title.editor"));
        log.info("Initialised currentFileDirectory with {}", currentFileDirectory);
    }

    public void open() {
        initCourse();
        synchronized (courseJPanel) {
            courseJPanel.arrangeElements(this, Step.SETUP, null, null, 1, -1);
        }
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                mainFrame.dispose();
            }
        });
        addMenuBar(mainFrame);
        configureMainFrame(textSupplier.get("window.title.editor"));
        openEditorFrame();
        adjustSelectionToFloor();
    }

    private void initCourse() {
        course = new Course();
        selectedFloor = new Floor();
        course.getFloor().add(selectedFloor);
        course.setRange(new Range(0, 0, 0, 0).wide());
        fillMissingCourseElementsWithAbyss();
        redrawAll();
    }

    private void openEditorFrame() {
        JPanel borderPanel = new JPanel(new BorderLayout());
        JPanel mainPanel   = new JPanel(new BorderLayout());
        mainPanel.add(createContent(), BorderLayout.NORTH);
        borderPanel.add(mainPanel, BorderLayout.CENTER);
        borderPanel.add(new JLabel(new ImageIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB))), BorderLayout.SOUTH);
        borderPanel.add(new JLabel(new ImageIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB))), BorderLayout.EAST);
        borderPanel.add(new JLabel(new ImageIcon(new BufferedImage(10, 5, BufferedImage.TYPE_INT_ARGB))), BorderLayout.WEST);

        editorFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        editorFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                mainFrame.dispose();
            }
        });
        editorFrame.setContentPane(borderPanel);
        editorFrame.setResizable(false);
        editorFrame.setLocationRelativeTo(mainFrame);
        editorFrame.setLocation(editorFrame.getX() + mainFrame.getWidth() / 2,
                                editorFrame.getY() - mainFrame.getHeight() / 2 + 20);
        editorFrame.pack();
        editorFrame.setVisible(true);
        editorFrame.requestFocus();
    }

    private JPanel createContent() {
        AbstractAction floorChangedActionEvent = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent ignored) {
                adjustFloorToSelection();
            }
        };
        FocusListener floorChangedFocusEvent = new FocusListener() {
            @Override
            public void focusGained(FocusEvent ignored) {
            }

            @Override
            public void focusLost(FocusEvent ignored) {
                adjustFloorToSelection();
            }
        };
        GridBagLayout     layout            = new GridBagLayout();
        JPanel            courseEditorPanel = new JPanel(layout);
        PusherButtonEvent pusherButtonEvent = new PusherButtonEvent();

        int y = 0;
        addComponentToPanel(new JLabel(imageSupplier.getImageIconPlain(GFX_LOGO_SMALL)), courseEditorPanel, layout, 0, y++, 2, GridBagConstraints.CENTER);
        addComponentToPanel(new JLabel(" "), courseEditorPanel, layout, 0, y++, 2, GridBagConstraints.WEST);

        floortypeBox.setRenderer(new EnumListCellRenderer(textSupplier));
        for (Floortype ft : Floortype.values()) {
            floortypeBox.addItem(ft);
        }
        floortypeBox.setEnabled(true);
        floortypeBox.addActionListener(floorChangedActionEvent);
        addComponentToPanel(floortypeBox, courseEditorPanel, layout, 0, y++, 2, GridBagConstraints.EAST);

        wallsLabel.setText(textSupplier.get("editor.walls") + ": ");
        addComponentToPanel(wallsLabel, courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        JPanel borderPanel = new JPanel(new BorderLayout());
        JPanel flowPanel   = new JPanel(new FlowLayout());
        flowPanel.add(wallNorth);
        borderPanel.add(flowPanel, BorderLayout.NORTH);
        borderPanel.add(wallEast, BorderLayout.EAST);
        flowPanel = new JPanel(new FlowLayout());
        flowPanel.add(wallSouth);
        borderPanel.add(flowPanel, BorderLayout.SOUTH);
        borderPanel.add(wallWest, BorderLayout.WEST);
        borderPanel.add(new JLabel(" "), BorderLayout.CENTER);
        addComponentToPanel(borderPanel, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.CENTER);
        wallNorth.setRenderer(new EnumListCellRenderer(textSupplier));
        wallNorth.removeAllItems();
        wallEast.setRenderer(new EnumListCellRenderer(textSupplier));
        wallEast.removeAllItems();
        wallSouth.setRenderer(new EnumListCellRenderer(textSupplier));
        wallSouth.removeAllItems();
        wallWest.setRenderer(new EnumListCellRenderer(textSupplier));
        wallWest.removeAllItems();
        for (WallType wt : WallType.values()) {
            if (wt == WallType.NONE || wt == WallType.SOLID || wt == WallType.REPULSOR_FIELD
                    || wt == WallType.ONE_WAY_GREEN || wt == WallType.ONE_WAY_RED) {
                wallNorth.addItem(wt);
                wallEast.addItem(wt);
                wallSouth.addItem(wt);
                wallWest.addItem(wt);
            }
        }
        wallNorth.addActionListener(floorChangedActionEvent);
        wallEast.addActionListener(floorChangedActionEvent);
        wallSouth.addActionListener(floorChangedActionEvent);
        wallWest.addActionListener(floorChangedActionEvent);

        directionLabel.setText(textSupplier.get("editor.conveyor_belt_direction") + ": ");
        directionLabel.setEnabled(false);
        addComponentToPanel(directionLabel, courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        directionButton.setIcon(imageSupplier.getImageIconPlain(Direction.NORTH));
        directionButton.setMinimumSize(new Dimension(60, 60));
        directionButton.setPreferredSize(new Dimension(60, 60));
        directionButton.setMaximumSize(new Dimension(60, 60));
        directionButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                selectedFloor.setFacingDirection(selectedFloor.getFacingDirection().add(EAST));
                directionButton.setIcon(imageSupplier.getImageIconPlain(selectedFloor.getFacingDirection()));
                conveyorBeltDirection = selectedFloor.getFacingDirection();
                redrawAll();
            }
        });
        directionButton.setEnabled(false);
        addComponentToPanel(directionButton, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.WEST);

        pusherLabel.setText(textSupplier.get("editor.pusher") + ": ");
        addComponentToPanel(pusherLabel, courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        pusherButton.setIcon(imageSupplier.getImageIconPlain(GFX_NO_ACTION));
        pusherButton.setMinimumSize(new Dimension(60, 60));
        pusherButton.setPreferredSize(new Dimension(60, 60));
        pusherButton.setMaximumSize(new Dimension(60, 60));
        pusherButton.addActionListener(pusherButtonEvent);
        pusherButton.setEnabled(true);
        addComponentToPanel(pusherButton, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.WEST);

        switchTargetX.setText("0");
        switchTargetY.setText("0");
        flowPanel = new JPanel(new FlowLayout());
        flowPanel.add(new JLabel(" "));
        flowPanel.add(switchTargetX);
        flowPanel.add(new JLabel(" "));
        flowPanel.add(switchTargetY);
        switchTargetX.setEnabled(false);
        switchTargetX.addActionListener(floorChangedActionEvent);
        switchTargetX.addFocusListener(floorChangedFocusEvent);
        switchTargetY.setEnabled(false);
        switchTargetY.addActionListener(floorChangedActionEvent);
        switchTargetY.addFocusListener(floorChangedFocusEvent);
        switchLabel.setEnabled(false);
        switchLabel.setText(textSupplier.get("editor.switch_target") + ":");
        addComponentToPanel(switchLabel, courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        addComponentToPanel(flowPanel, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.WEST);

        flowPanel = new JPanel(new FlowLayout());
        for (int i = 0; i < 5; i++) {
            activeInPhase[i].setSelected(false);
            activeInPhase[i].setEnabled(false);
            activeInPhase[i].addActionListener(floorChangedActionEvent);
            flowPanel.add(activeInPhase[i]);
        }
        activeInPhaseLabel.setEnabled(false);
        activeInPhaseLabel.setText(textSupplier.get("editor.active_in_phase") + ": ");
        addComponentToPanel(activeInPhaseLabel, courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        addComponentToPanel(flowPanel, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.WEST);

        waterLabel.setEnabled(true);
        waterLabel.setText(textSupplier.get("editor.water") + ": ");
        addComponentToPanel(waterLabel, courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        waterBox.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                selectedFloor.setWater(waterBox.isSelected());
                redrawAll();
            }
        });
        waterBox.setEnabled(true);
        addComponentToPanel(waterBox, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.WEST);

        addComponentToPanel(new JLabel(textSupplier.get("editor.level") + ": "), courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        flowPanel = new JPanel(new FlowLayout());
        flowPanel.add(levelMinus);
        levelMinus.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedFloor.setLevel(selectedFloor.getLevel() - 1);
                levelAdjustments();
            }
        });
        flowPanel.add(levelLabel);
        flowPanel.add(levelPlus);
        levelPlus.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedFloor.setLevel(selectedFloor.getLevel() + 1);
                levelAdjustments();
            }
        });
        addComponentToPanel(flowPanel, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.WEST);

        beamLabel.setText(textSupplier.get("editor.beams") + ": ");
        addComponentToPanel(beamLabel, courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        borderPanel = new JPanel(new BorderLayout());
        flowPanel = new JPanel(new FlowLayout());
        flowPanel.add(beamChooserNorth);
        borderPanel.add(flowPanel, BorderLayout.NORTH);
        borderPanel.add(beamChooserEast, BorderLayout.EAST);
        flowPanel = new JPanel(new FlowLayout());
        flowPanel.add(beamChooserSouth);
        borderPanel.add(flowPanel, BorderLayout.SOUTH);
        borderPanel.add(beamChooserWest, BorderLayout.WEST);
        borderPanel.add(new JLabel(" "), BorderLayout.CENTER);
        addComponentToPanel(borderPanel, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.CENTER);
        beamChooserNorth.addItem(textSupplier.get("editor.beams.none"));
        beamChooserNorth.addItem(textSupplier.get("editor.beams.one"));
        beamChooserNorth.addItem(textSupplier.get("editor.beams.two"));
        beamChooserNorth.addItem(textSupplier.get("editor.beams.three"));
        beamChooserNorth.addItem(textSupplier.get("editor.beams.pressure"));
        beamChooserNorth.addItem(textSupplier.get("editor.beams.tractor"));
        beamChooserNorth.addActionListener(floorChangedActionEvent);
        beamChooserNorth.setEnabled(false);
        beamChooserEast.addItem(textSupplier.get("editor.beams.none"));
        beamChooserEast.addItem(textSupplier.get("editor.beams.one"));
        beamChooserEast.addItem(textSupplier.get("editor.beams.two"));
        beamChooserEast.addItem(textSupplier.get("editor.beams.three"));
        beamChooserEast.addItem(textSupplier.get("editor.beams.pressure"));
        beamChooserEast.addItem(textSupplier.get("editor.beams.tractor"));
        beamChooserEast.addActionListener(floorChangedActionEvent);
        beamChooserEast.setEnabled(false);
        beamChooserSouth.addItem(textSupplier.get("editor.beams.none"));
        beamChooserSouth.addItem(textSupplier.get("editor.beams.one"));
        beamChooserSouth.addItem(textSupplier.get("editor.beams.two"));
        beamChooserSouth.addItem(textSupplier.get("editor.beams.three"));
        beamChooserSouth.addItem(textSupplier.get("editor.beams.pressure"));
        beamChooserSouth.addItem(textSupplier.get("editor.beams.tractor"));
        beamChooserSouth.addActionListener(floorChangedActionEvent);
        beamChooserSouth.setEnabled(false);
        beamChooserWest.addItem(textSupplier.get("editor.beams.none"));
        beamChooserWest.addItem(textSupplier.get("editor.beams.one"));
        beamChooserWest.addItem(textSupplier.get("editor.beams.two"));
        beamChooserWest.addItem(textSupplier.get("editor.beams.three"));
        beamChooserWest.addItem(textSupplier.get("editor.beams.pressure"));
        beamChooserWest.addItem(textSupplier.get("editor.beams.tractor"));
        beamChooserWest.addActionListener(floorChangedActionEvent);
        beamChooserWest.setEnabled(false);

        objectLabel.setText(textSupplier.get("editor.object") + ": ");
        objectLabel.setEnabled(true);
        addComponentToPanel(objectLabel, courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        objectBox.addItem(textSupplier.get("editor.object.none"));
        for (ObjectType ot : ObjectType.values()) {
            objectBox.addItem(textSupplier.get("object." + ot.name().toLowerCase(Locale.ROOT)));
        }
        portalTargetX.setText("0");
        portalTargetY.setText("0");
        flowPanel = new JPanel(new FlowLayout());
        flowPanel.add(objectBox);
        flowPanel.add(new JLabel(" "));
        flowPanel.add(portalTargetX);
        flowPanel.add(new JLabel(" "));
        flowPanel.add(portalTargetY);
        objectBox.setEnabled(true);
        objectBox.addActionListener(floorChangedActionEvent);
        portalTargetX.setEnabled(false);
        portalTargetX.addActionListener(floorChangedActionEvent);
        portalTargetX.addFocusListener(floorChangedFocusEvent);
        portalTargetY.setEnabled(false);
        portalTargetY.addActionListener(floorChangedActionEvent);
        portalTargetY.addFocusListener(floorChangedFocusEvent);
        addComponentToPanel(flowPanel, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.WEST);

        checkpointButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Checkpoint checkpoint = CourseHandler.getCheckpoint(course, selectedFloor.getPosition());
                if (checkpoint != null) {
                    course.getCheckpoints().remove(checkpoint);
                    adjustCheckpointNumbers();
                    checkpointButton.setText(textSupplier.get("editor.checkpoint.add"));
                } else {
                    Floortype floortype = selectedFloor.getFloortype();
                    if (floortype != ABYSS) {
                        course.getCheckpoints().add(new Checkpoint(selectedFloor.getPosition(), Integer.MAX_VALUE));
                        adjustCheckpointNumbers();
                        checkpointButton.setText(textSupplier.get("editor.checkpoint.remove"));
                    }
                }
                redrawAll();
            }
        });
        addComponentToPanel(new JLabel(textSupplier.get("editor.checkpoint.title") + ": "), courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        checkpointButton.setText(textSupplier.get("editor.checkpoint.add"));
        addComponentToPanel(checkpointButton, courseEditorPanel, layout, 1, y++, 1, GridBagConstraints.WEST);
        addComponentToPanel(new JLabel(" "), courseEditorPanel, layout, 0, y++, 2, GridBagConstraints.CENTER);
        addComponentToPanel(new JLabel(textSupplier.get("editor.copy")), courseEditorPanel, layout, 0, y, 1, GridBagConstraints.WEST);
        addComponentToPanel(copyCheckbox, courseEditorPanel, layout, 1, y, 1, GridBagConstraints.WEST);
        updatingFields = false;
        return courseEditorPanel;
    }

    private void addMenuBar(JFrame frame) {
        JMenuBar menuBar    = new JMenuBar();
        JMenu    editorMenu = new JMenu(textSupplier.get("menu.editor"));
        menuBar.add(editorMenu);
        JMenuItem loadMenuItem = new JMenuItem(textSupplier.get("menu.editor.load"));
        loadMenuItem.addActionListener(e -> loadCourse());
        editorMenu.add(loadMenuItem);
        JMenuItem saveMenuItem = new JMenuItem(textSupplier.get("menu.editor.save"));
        saveMenuItem.addActionListener(e -> saveCourse());
        editorMenu.add(saveMenuItem);
        editorMenu.addSeparator();
        editorMenu.add(createZoomMenu());
        menuBar.add(createLanguageSelectorMenu());
        menuBar.add(helpMenuSupplier.createHelpMenu());
        frame.setJMenuBar(menuBar);
    }

    @Override
    protected void rebuildMenuBar() {
        addMenuBar(mainFrame);
        mainFrame.setTitle(textSupplier.get("window.title.editor"));
        editorFrame.setTitle(textSupplier.get("window.title.editor"));
    }

    @Override
    public void refreshCourse(Course course, String reasonForCourseChange, Step step, Integer phase, Integer subPhase, int animationSteps, UUID movingRobotId) {
        setAndClearIfEmpty(course);
        redrawAll();
    }

    public void redrawAll() {
        synchronized (courseJPanel) {
            courseJPanel.arrangeElements(this, Step.SETUP, null, null, 1, -1);
        }
    }

    public void loadCourse() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(currentFileDirectory);
        fileChooser.setDialogTitle(textSupplier.get("editor.load.title"));
        fileChooser.setFileFilter(new FileNameExtensionFilter(textSupplier.get("editor.load.file_filter"), "json"));

        if (fileChooser.showOpenDialog(mainFrame) == APPROVE_OPTION) {
            Path path = fileChooser.getSelectedFile().toPath();
            currentFileDirectory = path.toFile();
            Course loadedCourse = courseLoader.loadCourse(path, textSupplier);
            if (loadedCourse != null) {
                selectedFloor = loadedCourse.getFloor().getFirst();
                adjustSelectionToFloor();
                refreshCourse(loadedCourse, null, Step.SETUP, null, null, 1, null);
            }
        }
    }

    public void saveCourse() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(currentFileDirectory);
        fileChooser.setDialogTitle(textSupplier.get("editor.save.title"));
        fileChooser.setFileFilter(new FileNameExtensionFilter(textSupplier.get("editor.save.file_filter"), "json"));
        if (cleanupCourse()) {
            if (fileChooser.showSaveDialog(mainFrame) == APPROVE_OPTION) {
                Path path = fileChooser.getSelectedFile().toPath();
                currentFileDirectory = path.toFile();
                if (!path.toString().toLowerCase(Locale.ROOT).endsWith(".json")) {
                    path = path.resolveSibling(path.getFileName() + ".json");
                }
                courseLoader.saveCourse(course, path, textSupplier);
            }
        }
    }

    private boolean cleanupCourse() {
        List<Floor> nonAbyssFloors = course.getFloor().stream()
                                           .filter(f -> f.getFloortype() != ABYSS)
                                           .toList();
        if (nonAbyssFloors.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, textSupplier.get("editor.save.no_floor"));
            return false;
        } else {
            Position firstFloor = nonAbyssFloors.getFirst().getPosition();
            Range    range      = new Range(firstFloor.x(), firstFloor.y(), firstFloor.x(), firstFloor.y());
            for (Floor f : nonAbyssFloors) {
                range = new Range(Math.min(range.minX(), f.getPosition().x()),
                                  Math.min(range.minY(), f.getPosition().y()),
                                  Math.max(range.maxX(), f.getPosition().x()),
                                  Math.max(range.maxY(), f.getPosition().y()));
            }
            Range rangeToCheck = range;
            Range courseRange  = range.wide();

            // Keep Abyss floors inside the course bounds; they may contain edited floor properties.
            course.getFloor().removeIf(f -> f.getFloortype() == ABYSS && !f.getPosition().inRange(courseRange));
            course.getObjects().removeIf(co -> !co.getPosition().inRange(rangeToCheck));
            course.getCheckpoints().removeIf(cp -> !cp.getPosition().inRange(rangeToCheck));
            course.setRange(courseRange);
            adjustCheckpointNumbers();
            fillMissingCourseElementsWithAbyss();
            determineCourseProperties();
            redrawAll();
            return true;
        }
    }

    public void adjustSelectionToFloor() {
        updatingFields = true;
        Floortype newFloortype = selectedFloor.getFloortype();
        floortypeBox.setSelectedItem(newFloortype);
        directionLabel.setEnabled(newFloortype.isConveyorBelt());
        directionButton.setIcon(imageSupplier.getImageIconPlain(selectedFloor.getFacingDirection()));
        directionButton.setEnabled(newFloortype.isConveyorBelt());
        conveyorBeltDirection = selectedFloor.getFacingDirection();
        waterBox.setSelected(selectedFloor.isWater());
        adjustWallTypeSelection();
        if (selectedFloor.isHasPusher()) {
            pusherButton.setIcon(imageSupplier.getImageIconPlain(selectedFloor.getPusherDirection()));
            pusherDirection = selectedFloor.getPusherDirection();
        } else {
            pusherButton.setIcon(imageSupplier.getImageIconPlain(GFX_NO_ACTION));
            pusherDirection = null;
        }
        boolean activationValid = isActivationValid(newFloortype);
        for (int i = 0; i < 5; i++) {
            activeInPhase[i].setSelected(activationValid && selectedFloor.getActiveInPhase()[i]);
            activeInPhase[i].setEnabled(activationValid);
            activeInPhaseLabel.setEnabled(activationValid);
        }
        levelLabel.setText(" " + selectedFloor.getLevel() + " ");
        levelPlus.setEnabled(levelPlusOrMinusAllowed(true));
        levelMinus.setEnabled(levelPlusOrMinusAllowed(false));
        if (isBeamAllowed(NORTH)) {
            beamChooserNorth.setEnabled(true);
            if (selectedFloor.getPressureBeam()[0]) {
                beamChooserNorth.setSelectedIndex(4);
            } else if (selectedFloor.getTractorBeam()[0]) {
                beamChooserNorth.setSelectedIndex(5);
            } else {
                beamChooserNorth.setSelectedIndex(selectedFloor.getLasers()[0]);
            }
        } else {
            beamChooserNorth.setEnabled(false);
            beamChooserNorth.setSelectedIndex(0);
        }
        if (isBeamAllowed(EAST)) {
            beamChooserEast.setEnabled(true);
            if (selectedFloor.getPressureBeam()[1]) {
                beamChooserEast.setSelectedIndex(4);
            } else if (selectedFloor.getTractorBeam()[1]) {
                beamChooserEast.setSelectedIndex(5);
            } else {
                beamChooserEast.setSelectedIndex(selectedFloor.getLasers()[1]);
            }
        } else {
            beamChooserEast.setEnabled(false);
            beamChooserEast.setSelectedIndex(0);
        }
        if (isBeamAllowed(SOUTH)) {
            beamChooserSouth.setEnabled(true);
            if (selectedFloor.getPressureBeam()[2]) {
                beamChooserSouth.setSelectedIndex(4);
            } else if (selectedFloor.getTractorBeam()[2]) {
                beamChooserSouth.setSelectedIndex(5);
            } else {
                beamChooserSouth.setSelectedIndex(selectedFloor.getLasers()[2]);
            }
        } else {
            beamChooserSouth.setEnabled(false);
            beamChooserSouth.setSelectedIndex(0);
        }
        if (isBeamAllowed(WEST)) {
            beamChooserWest.setEnabled(true);
            if (selectedFloor.getPressureBeam()[3]) {
                beamChooserWest.setSelectedIndex(4);
            } else if (selectedFloor.getTractorBeam()[3]) {
                beamChooserWest.setSelectedIndex(5);
            } else {
                beamChooserWest.setSelectedIndex(selectedFloor.getLasers()[3]);
            }
        } else {
            beamChooserWest.setEnabled(false);
            beamChooserWest.setSelectedIndex(0);
        }

        switchLabel.setEnabled(selectedFloor.getFloortype() == SWITCH);
        switchTargetX.setEnabled(selectedFloor.getFloortype() == SWITCH);
        switchTargetX.setText(selectedFloor.getSwitchTarget() == null ? "0" : "" + selectedFloor.getSwitchTarget().x());
        switchTargetY.setEnabled(selectedFloor.getFloortype() == SWITCH);
        switchTargetY.setText(selectedFloor.getSwitchTarget() == null ? "0" : "" + selectedFloor.getSwitchTarget().y());

        Optional<CourseObject> courseObjectOptional = CourseHandler.getObjects(course, selectedFloor.getPosition()).stream().findFirst();
        if (courseObjectOptional.isEmpty()) {
            objectBox.setSelectedIndex(0);
            portalTargetX.setText("0");
            portalTargetX.setEnabled(false);
            portalTargetY.setText("0");
            portalTargetY.setEnabled(false);
        } else {
            CourseObject courseObject = courseObjectOptional.get();
            ObjectType   objectType   = courseObject.getType();
            objectBox.setSelectedItem(textSupplier.get("object." + objectType.name().toLowerCase(Locale.ROOT)));
            if (objectType.isPortal()) {
                portalTargetX.setText("" + courseObject.getTargetPosition().x());
                portalTargetX.setEnabled(true);
                portalTargetY.setText("" + courseObject.getTargetPosition().y());
                portalTargetY.setEnabled(true);
            } else {
                portalTargetX.setText("0");
                portalTargetX.setEnabled(false);
                portalTargetY.setText("0");
                portalTargetY.setEnabled(false);
            }
        }
        objectLabel.setEnabled(newFloortype != ABYSS);
        objectBox.setEnabled(newFloortype != ABYSS);

        boolean checkpointExists = course.getCheckpoints().stream().anyMatch(cp -> selectedFloor.getPosition().equals(cp.getPosition()));
        checkpointButton.setText(textSupplier.get("editor.checkpoint." + (checkpointExists ? "remove" : "add")));
        checkpointButton.setEnabled(newFloortype != ABYSS);
        updatingFields = false;
    }

    private boolean isActivationValid(Floortype newFloortype) {
        return newFloortype == TRAPDOOR || selectedFloor.isHasPusher()
                || selectedFloor.getWallNorth() == WallType.REPULSOR_FIELD
                || selectedFloor.getWallEast() == WallType.REPULSOR_FIELD
                || selectedFloor.getWallSouth() == WallType.REPULSOR_FIELD
                || selectedFloor.getWallWest() == WallType.REPULSOR_FIELD;
    }

    private boolean isBeamAllowed(Direction dir) {
        return !selectedFloor.isHasPusher() && switch (dir) {
            case NORTH -> selectedFloor.getWallSouth();
            case EAST -> selectedFloor.getWallWest();
            case SOUTH -> selectedFloor.getWallNorth();
            case WEST -> selectedFloor.getWallEast();
        } == WallType.SOLID;
    }

    private void adjustWallTypeSelection() {
        wallNorth.removeAllItems();
        int secondFloorLevel = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(NORTH)).getLevel();
        for (WallType wt : WallType.values()) {
            if (wallTypeAllowed(wt, secondFloorLevel)) {
                wallNorth.addItem(wt);
                if (selectedFloor.getWallNorth() == wt) {
                    wallNorth.setSelectedItem(selectedFloor.getWallNorth());
                }
            }
        }
        wallEast.removeAllItems();
        secondFloorLevel = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(EAST)).getLevel();
        for (WallType wt : WallType.values()) {
            if (wallTypeAllowed(wt, secondFloorLevel)) {
                wallEast.addItem(wt);
                if (selectedFloor.getWallEast() == wt) {
                    wallEast.setSelectedItem(selectedFloor.getWallEast());
                }
            }
        }
        wallSouth.removeAllItems();
        secondFloorLevel = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(SOUTH)).getLevel();
        for (WallType wt : WallType.values()) {
            if (wallTypeAllowed(wt, secondFloorLevel)) {
                wallSouth.addItem(wt);
                if (selectedFloor.getWallSouth() == wt) {
                    wallSouth.setSelectedItem(selectedFloor.getWallSouth());
                }
            }
        }
        wallWest.removeAllItems();
        secondFloorLevel = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(WEST)).getLevel();
        for (WallType wt : WallType.values()) {
            if (wallTypeAllowed(wt, secondFloorLevel)) {
                wallWest.addItem(wt);
                if (selectedFloor.getWallWest() == wt) {
                    wallWest.setSelectedItem(selectedFloor.getWallWest());
                }
            }
        }
    }

    private boolean wallTypeAllowed(WallType wt, int levelSecondFlor) {
        return (wt == WallType.SOLID || wt == WallType.REPULSOR_FIELD || wt == WallType.ONE_WAY_GREEN || wt == WallType.ONE_WAY_RED)
                || (levelSecondFlor <= selectedFloor.getLevel() && wt == WallType.NONE)
                || (levelSecondFlor > selectedFloor.getLevel() && wt == WallType.LEDGE)
                || (levelSecondFlor == selectedFloor.getLevel() - 1 && wt == WallType.RAMP_DOWN)
                || (levelSecondFlor == selectedFloor.getLevel() + 1 && wt == WallType.RAMP_UP);
    }

    private boolean levelPlusOrMinusAllowed(boolean isPlus) {
        Floor secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(NORTH));
        if (secondFloor.getLevel() != selectedFloor.getLevel()
                && (isPlus || secondFloor.getLevel() + 1 != selectedFloor.getLevel())
                && (!isPlus || secondFloor.getLevel() - 1 != selectedFloor.getLevel())
        ) {
            return false;
        }
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(EAST));
        if (secondFloor.getLevel() != selectedFloor.getLevel()
                && (isPlus || secondFloor.getLevel() + 1 != selectedFloor.getLevel())
                && (!isPlus || secondFloor.getLevel() - 1 != selectedFloor.getLevel())
        ) {
            return false;
        }
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(SOUTH));
        if (secondFloor.getLevel() != selectedFloor.getLevel()
                && (isPlus || secondFloor.getLevel() + 1 != selectedFloor.getLevel())
                && (!isPlus || secondFloor.getLevel() - 1 != selectedFloor.getLevel())
        ) {
            return false;
        }
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(WEST));
        return secondFloor.getLevel() == selectedFloor.getLevel()
                || (!isPlus && secondFloor.getLevel() + 1 == selectedFloor.getLevel())
                || (isPlus && secondFloor.getLevel() - 1 == selectedFloor.getLevel());
    }

    private void levelAdjustments() {
        updatingFields = true;
        levelLabel.setText(" " + selectedFloor.getLevel() + " ");
        levelPlus.setEnabled(levelPlusOrMinusAllowed(true));
        levelMinus.setEnabled(levelPlusOrMinusAllowed(false));
        Floor secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(NORTH));
        if (secondFloor.getLevel() == selectedFloor.getLevel()) {
            if (selectedFloor.getWallNorth() == WallType.RAMP_UP || selectedFloor.getWallNorth() == WallType.RAMP_DOWN || selectedFloor.getWallNorth() == WallType.LEDGE) {
                selectedFloor.setWallNorth(WallType.NONE);
            }
            if (secondFloor.getWallSouth() == WallType.RAMP_UP || secondFloor.getWallSouth() == WallType.RAMP_DOWN || secondFloor.getWallSouth() == WallType.LEDGE) {
                secondFloor.setWallSouth(WallType.NONE);
            }
        } else if (secondFloor.getLevel() + 1 == selectedFloor.getLevel() && secondFloor.getWallSouth() == WallType.NONE) {
            secondFloor.setWallSouth(WallType.LEDGE);
        } else if (secondFloor.getLevel() - 1 == selectedFloor.getLevel() && selectedFloor.getWallNorth() == WallType.NONE) {
            selectedFloor.setWallNorth(WallType.LEDGE);
        }
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(EAST));
        if (secondFloor.getLevel() == selectedFloor.getLevel()) {
            if (selectedFloor.getWallEast() == WallType.RAMP_UP || selectedFloor.getWallEast() == WallType.RAMP_DOWN || selectedFloor.getWallEast() == WallType.LEDGE) {
                selectedFloor.setWallEast(WallType.NONE);
            }
            if (secondFloor.getWallWest() == WallType.RAMP_UP || secondFloor.getWallWest() == WallType.RAMP_DOWN || secondFloor.getWallWest() == WallType.LEDGE) {
                secondFloor.setWallWest(WallType.NONE);
            }
        } else if (secondFloor.getLevel() + 1 == selectedFloor.getLevel() && secondFloor.getWallWest() == WallType.NONE) {
            secondFloor.setWallWest(WallType.LEDGE);
        } else if (secondFloor.getLevel() - 1 == selectedFloor.getLevel() && selectedFloor.getWallEast() == WallType.NONE) {
            selectedFloor.setWallEast(WallType.LEDGE);
        }
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(SOUTH));
        if (secondFloor.getLevel() == selectedFloor.getLevel()) {
            if (selectedFloor.getWallSouth() == WallType.RAMP_UP || selectedFloor.getWallSouth() == WallType.RAMP_DOWN || selectedFloor.getWallSouth() == WallType.LEDGE) {
                selectedFloor.setWallSouth(WallType.NONE);
            }
            if (secondFloor.getWallNorth() == WallType.RAMP_UP || secondFloor.getWallNorth() == WallType.RAMP_DOWN || secondFloor.getWallNorth() == WallType.LEDGE) {
                secondFloor.setWallNorth(WallType.NONE);
            }
        } else if (secondFloor.getLevel() + 1 == selectedFloor.getLevel() && secondFloor.getWallNorth() == WallType.NONE) {
            secondFloor.setWallNorth(WallType.LEDGE);
        } else if (secondFloor.getLevel() - 1 == selectedFloor.getLevel() && selectedFloor.getWallSouth() == WallType.NONE) {
            selectedFloor.setWallSouth(WallType.LEDGE);
        }
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(WEST));
        if (secondFloor.getLevel() == selectedFloor.getLevel()) {
            if (selectedFloor.getWallWest() == WallType.RAMP_UP || selectedFloor.getWallWest() == WallType.RAMP_DOWN || selectedFloor.getWallWest() == WallType.LEDGE) {
                selectedFloor.setWallWest(WallType.NONE);
            }
            if (secondFloor.getWallEast() == WallType.RAMP_UP || secondFloor.getWallEast() == WallType.RAMP_DOWN || secondFloor.getWallEast() == WallType.LEDGE) {
                secondFloor.setWallEast(WallType.NONE);
            }
        } else if (secondFloor.getLevel() + 1 == selectedFloor.getLevel() && secondFloor.getWallEast() == WallType.NONE) {
            secondFloor.setWallEast(WallType.LEDGE);
        } else if (secondFloor.getLevel() - 1 == selectedFloor.getLevel() && selectedFloor.getWallWest() == WallType.NONE) {
            selectedFloor.setWallWest(WallType.LEDGE);
        }
        adjustWallTypeSelection();
        updatingFields = false;
        redrawAll();
    }

    public void adjustFloorToSelection() {
        if (updatingFields) {
            return;
        }
        Floortype newFloortype = (Floortype) floortypeBox.getSelectedItem();
        if (newFloortype != null) {
            selectedFloor.setFloortype(newFloortype);
            directionLabel.setEnabled(newFloortype.isConveyorBelt());
            selectedFloor.setFacingDirection(conveyorBeltDirection);
            directionButton.setIcon(imageSupplier.getImageIconPlain(selectedFloor.getFacingDirection()));
            directionButton.setEnabled(newFloortype.isConveyorBelt());
            selectedFloor.setPusherDirection(pusherDirection);
            selectedFloor.setHasPusher(pusherDirection != null);
            adjustWallTypes();
            boolean activationValid = isActivationValid(newFloortype);
            for (int i = 0; i < 5; i++) {
                selectedFloor.getActiveInPhase()[i] = activationValid && activeInPhase[i].isSelected();
                activeInPhase[i].setEnabled(activationValid);
                activeInPhaseLabel.setEnabled(activationValid);
            }
            if (isBeamAllowed(NORTH)) {
                beamChooserNorth.setEnabled(true);
                selectedFloor.getLasers()[0] = beamChooserNorth.getSelectedIndex() > 3 ? 0 : beamChooserNorth.getSelectedIndex();
                selectedFloor.getPressureBeam()[0] = beamChooserNorth.getSelectedIndex() == 4;
                selectedFloor.getTractorBeam()[0] = beamChooserNorth.getSelectedIndex() == 5;
            } else {
                beamChooserNorth.setEnabled(false);
                selectedFloor.getLasers()[0] = 0;
                selectedFloor.getPressureBeam()[0] = false;
                selectedFloor.getTractorBeam()[0] = false;
            }
            if (isBeamAllowed(EAST)) {
                beamChooserEast.setEnabled(true);
                selectedFloor.getLasers()[1] = beamChooserEast.getSelectedIndex() > 3 ? 0 : beamChooserEast.getSelectedIndex();
                selectedFloor.getPressureBeam()[1] = beamChooserEast.getSelectedIndex() == 4;
                selectedFloor.getTractorBeam()[1] = beamChooserEast.getSelectedIndex() == 5;
            } else {
                beamChooserEast.setEnabled(false);
                selectedFloor.getLasers()[1] = 0;
                selectedFloor.getPressureBeam()[1] = false;
                selectedFloor.getTractorBeam()[1] = false;
            }
            if (isBeamAllowed(SOUTH)) {
                beamChooserSouth.setEnabled(true);
                selectedFloor.getLasers()[2] = beamChooserSouth.getSelectedIndex() > 3 ? 0 : beamChooserSouth.getSelectedIndex();
                selectedFloor.getPressureBeam()[2] = beamChooserSouth.getSelectedIndex() == 4;
                selectedFloor.getTractorBeam()[2] = beamChooserSouth.getSelectedIndex() == 5;
            } else {
                beamChooserSouth.setEnabled(false);
                selectedFloor.getLasers()[2] = 0;
                selectedFloor.getPressureBeam()[2] = false;
                selectedFloor.getTractorBeam()[2] = false;
            }
            if (isBeamAllowed(WEST)) {
                beamChooserWest.setEnabled(true);
                selectedFloor.getLasers()[3] = beamChooserWest.getSelectedIndex() > 3 ? 0 : beamChooserWest.getSelectedIndex();
                selectedFloor.getPressureBeam()[3] = beamChooserWest.getSelectedIndex() == 4;
                selectedFloor.getTractorBeam()[3] = beamChooserWest.getSelectedIndex() == 5;
            } else {
                beamChooserWest.setEnabled(false);
                selectedFloor.getLasers()[3] = 0;
                selectedFloor.getPressureBeam()[3] = false;
                selectedFloor.getTractorBeam()[3] = false;
            }
            setBeams();

            if (selectedFloor.getFloortype() == SWITCH) {
                selectedFloor.setSwitchTarget(new Position(Integer.parseInt(switchTargetX.getText()), Integer.parseInt(switchTargetY.getText())));
            } else {
                selectedFloor.setSwitchTarget(null);
            }

            switchLabel.setEnabled(selectedFloor.getFloortype() == SWITCH);
            switchTargetX.setEnabled(selectedFloor.getFloortype() == SWITCH);
            switchTargetX.setText(selectedFloor.getSwitchTarget() == null ? "0" : "" + selectedFloor.getSwitchTarget().x());
            switchTargetY.setEnabled(selectedFloor.getFloortype() == SWITCH);
            switchTargetY.setText(selectedFloor.getSwitchTarget() == null ? "0" : "" + selectedFloor.getSwitchTarget().y());

            Position               selectedPosition     = selectedFloor.getPosition();
            Optional<CourseObject> courseObjectOptional = CourseHandler.getObjects(course, selectedPosition).stream().findFirst();
            String                 selectedItem         = (String) objectBox.getSelectedItem();
            if (newFloortype == ABYSS || selectedItem == null || textSupplier.get("editor.object.none").equals(selectedItem)) {
                courseObjectOptional.ifPresent(courseObject -> course.getObjects().remove(courseObject));
                portalTargetX.setEnabled(false);
                portalTargetY.setEnabled(false);
            } else {
                if (courseObjectOptional.isPresent() && !selectedItem.equals(textSupplier.get("object." + courseObjectOptional.get().getType().name().toLowerCase(Locale.ROOT)))) {
                    course.getObjects().remove(courseObjectOptional.get());
                    portalTargetX.setEnabled(false);
                    portalTargetY.setEnabled(false);
                }
                if (CourseHandler.getObjects(course, selectedPosition).isEmpty()) {
                    ObjectType selectedType = Arrays.stream(ObjectType.values())
                                                    .filter(co -> selectedItem.equals(textSupplier.get("object." + co.name().toLowerCase(Locale.ROOT))))
                                                    .findFirst().orElseThrow();
                    switch (selectedType) {
                        case OIL -> CourseHandler.createOil(course, selectedPosition).setActive(true);
                        case GLUE -> CourseHandler.createGlue(course, selectedPosition).setActive(true);
                        default ->
                                CourseHandler.createCircuitChaosObject(course, selectedType, selectedPosition).setActive(true);
                    }
                }
                CourseObject courseObject = CourseHandler.getObjects(course, selectedPosition).stream().findFirst().orElseThrow();
                if (courseObject.getType().isPortal()) {
                    courseObject.setTargetPosition(new Position(Integer.parseInt(portalTargetX.getText()), Integer.parseInt(portalTargetY.getText())));
                    portalTargetX.setEnabled(true);
                    portalTargetY.setEnabled(true);
                } else {
                    portalTargetX.setEnabled(false);
                    portalTargetY.setEnabled(false);
                }
            }
            objectLabel.setEnabled(newFloortype != ABYSS);
            objectBox.setEnabled(newFloortype != ABYSS);

            course.setRange(course.getRange().wideRangeToPosition(selectedPosition));
            fillMissingCourseElementsWithAbyss();
            determineCourseProperties();
            redrawAll();
        }
    }

    private void adjustWallTypes() {
        selectedFloor.setWallNorth((WallType) wallNorth.getSelectedItem());
        Floor secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(NORTH));
        if (selectedFloor.getWallNorth() == WallType.ONE_WAY_GREEN) {
            secondFloor.setWallSouth(WallType.ONE_WAY_RED);
        } else if (selectedFloor.getWallNorth() == WallType.ONE_WAY_RED) {
            secondFloor.setWallSouth(WallType.ONE_WAY_GREEN);
        } else if (selectedFloor.getWallNorth() == WallType.RAMP_UP) {
            secondFloor.setWallSouth(WallType.RAMP_DOWN);
        } else if (selectedFloor.getWallNorth() == WallType.RAMP_DOWN) {
            secondFloor.setWallSouth(WallType.RAMP_UP);
        } else if (secondFloor.getWallSouth() == WallType.ONE_WAY_GREEN
                || secondFloor.getWallSouth() == WallType.ONE_WAY_RED
                || secondFloor.getWallSouth() == WallType.RAMP_UP
                || secondFloor.getWallSouth() == WallType.RAMP_DOWN) {
            secondFloor.setWallSouth(secondFloor.getLevel() < selectedFloor.getLevel() ? WallType.LEDGE : WallType.NONE);
        }
        selectedFloor.setWallEast((WallType) wallEast.getSelectedItem());
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(EAST));
        if (selectedFloor.getWallEast() == WallType.ONE_WAY_GREEN) {
            secondFloor.setWallWest(WallType.ONE_WAY_RED);
        } else if (selectedFloor.getWallEast() == WallType.ONE_WAY_RED) {
            secondFloor.setWallWest(WallType.ONE_WAY_GREEN);
        } else if (selectedFloor.getWallEast() == WallType.RAMP_UP) {
            secondFloor.setWallWest(WallType.RAMP_DOWN);
        } else if (selectedFloor.getWallEast() == WallType.RAMP_DOWN) {
            secondFloor.setWallWest(WallType.RAMP_UP);
        } else if (secondFloor.getWallWest() == WallType.ONE_WAY_GREEN
                || secondFloor.getWallWest() == WallType.ONE_WAY_RED
                || secondFloor.getWallWest() == WallType.RAMP_UP
                || secondFloor.getWallWest() == WallType.RAMP_DOWN) {
            secondFloor.setWallWest(secondFloor.getLevel() < selectedFloor.getLevel() ? WallType.LEDGE : WallType.NONE);
        }
        selectedFloor.setWallSouth((WallType) wallSouth.getSelectedItem());
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(SOUTH));
        if (selectedFloor.getWallSouth() == WallType.ONE_WAY_GREEN) {
            secondFloor.setWallNorth(WallType.ONE_WAY_RED);
        } else if (selectedFloor.getWallSouth() == WallType.ONE_WAY_RED) {
            secondFloor.setWallNorth(WallType.ONE_WAY_GREEN);
        } else if (selectedFloor.getWallSouth() == WallType.RAMP_UP) {
            secondFloor.setWallNorth(WallType.RAMP_DOWN);
        } else if (selectedFloor.getWallSouth() == WallType.RAMP_DOWN) {
            secondFloor.setWallNorth(WallType.RAMP_UP);
        } else if (secondFloor.getWallNorth() == WallType.ONE_WAY_GREEN
                || secondFloor.getWallNorth() == WallType.ONE_WAY_RED
                || secondFloor.getWallNorth() == WallType.RAMP_UP
                || secondFloor.getWallNorth() == WallType.RAMP_DOWN) {
            secondFloor.setWallNorth(secondFloor.getLevel() < selectedFloor.getLevel() ? WallType.LEDGE : WallType.NONE);
        }
        selectedFloor.setWallWest((WallType) wallWest.getSelectedItem());
        secondFloor = CourseHandler.getFloor(course, selectedFloor.getPosition().neighbour(WEST));
        if (selectedFloor.getWallWest() == WallType.ONE_WAY_GREEN) {
            secondFloor.setWallEast(WallType.ONE_WAY_RED);
        } else if (selectedFloor.getWallWest() == WallType.ONE_WAY_RED) {
            secondFloor.setWallEast(WallType.ONE_WAY_GREEN);
        } else if (selectedFloor.getWallWest() == WallType.RAMP_UP) {
            secondFloor.setWallEast(WallType.RAMP_DOWN);
        } else if (selectedFloor.getWallWest() == WallType.RAMP_DOWN) {
            secondFloor.setWallEast(WallType.RAMP_UP);
        } else if (secondFloor.getWallEast() == WallType.ONE_WAY_GREEN
                || secondFloor.getWallEast() == WallType.ONE_WAY_RED
                || secondFloor.getWallEast() == WallType.RAMP_UP
                || secondFloor.getWallEast() == WallType.RAMP_DOWN) {
            secondFloor.setWallEast(secondFloor.getLevel() < selectedFloor.getLevel() ? WallType.LEDGE : WallType.NONE);
        }
        if (selectedFloor.isHasPusher()) {
            if (switch (selectedFloor.getPusherDirection()) {
                case NORTH -> selectedFloor.getWallSouth();
                case EAST -> selectedFloor.getWallWest();
                case SOUTH -> selectedFloor.getWallNorth();
                case WEST -> selectedFloor.getWallEast();
            } != WallType.SOLID) {
                selectedFloor.setHasPusher(false);
                pusherButton.setIcon(imageSupplier.getImageIconPlain(GFX_NO_ACTION));
            }
        }
    }

    private void setBeams() {
        course.getFloor().forEach(f -> {
            f.setCourseMountedLaserBeamsNS(0);
            f.setCourseMountedLaserBeamsWE(0);
            f.setCourseMountedPressureBeamsNS(false);
            f.setCourseMountedPressureBeamsWE(false);
            f.setCourseMountedTractorBeamsNS(false);
            f.setCourseMountedTractorBeamsWE(false);
        });
        for (Floor f : new ArrayList<>(course.getFloor())) {
            for (Direction dir : Direction.values()) {
                int amount;
                if (f.getPressureBeam()[dir.ordinal()]) {
                    amount = 4;
                } else if (f.getTractorBeam()[dir.ordinal()]) {
                    amount = 5;
                } else {
                    amount = f.getLasers()[dir.ordinal()];
                }
                if (amount > 0) {
                    setBeam(f, dir, amount);
                }
            }
        }
    }

    private void setBeam(Floor floor, Direction direction, int amount) {
        if (direction == NORTH || direction == SOUTH) {
            if (amount == 5) {
                floor.setCourseMountedTractorBeamsNS(true);
            } else if (amount == 4) {
                floor.setCourseMountedPressureBeamsNS(true);
            } else {
                floor.setCourseMountedLaserBeamsNS(amount);
            }
        } else {
            if (amount == 5) {
                floor.setCourseMountedTractorBeamsWE(true);
            } else if (amount == 4) {
                floor.setCourseMountedPressureBeamsWE(true);
            } else {
                floor.setCourseMountedLaserBeamsWE(amount);
            }
        }
        Position nextPosition = floor.getPosition().neighbour(direction);
        if (nextPosition.inRange(course.getRange())) {
            Floor    nextFloor    = CourseHandler.getFloor(course, nextPosition);
            WallType wallOutgoing = floor.wall(direction);
            WallType wallIncoming = nextFloor.wall(direction.reverse());
            if (wallOutgoing != WallType.SOLID && wallOutgoing != WallType.RAMP_UP && wallOutgoing != WallType.LEDGE && wallOutgoing != WallType.REPULSOR_FIELD
                    && wallOutgoing != WallType.ONE_WAY_RED && wallIncoming != WallType.SOLID && wallIncoming != WallType.REPULSOR_FIELD) {
                setBeam(nextFloor, direction, amount);
            }
        }
    }

    private class PusherButtonEvent extends AbstractAction {
        @Override
        public void actionPerformed(ActionEvent e) {
            Direction current = selectedFloor.isHasPusher() ? selectedFloor.getPusherDirection() : null;
            Direction next    = findNextPusherDirection(current);
            if (next == null) {
                selectedFloor.setHasPusher(false);
            } else {
                selectedFloor.setHasPusher(true);
                selectedFloor.setPusherDirection(next);
            }
            if (selectedFloor.isHasPusher()) {
                pusherButton.setIcon(imageSupplier.getImageIconPlain(selectedFloor.getPusherDirection()));
                pusherDirection = selectedFloor.getPusherDirection();
            } else {
                pusherButton.setIcon(imageSupplier.getImageIconPlain(GFX_NO_ACTION));
                pusherDirection = null;
            }
            beamChooserNorth.setEnabled(isBeamAllowed(NORTH));
            beamChooserEast.setEnabled(isBeamAllowed(EAST));
            beamChooserSouth.setEnabled(isBeamAllowed(SOUTH));
            beamChooserWest.setEnabled(isBeamAllowed(WEST));
            redrawAll();
        }

        private Direction findNextPusherDirection(Direction current) {
            Direction[] states = {null, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
            int         start  = 0;
            for (int i = 0; i < states.length; i++) {
                if (Objects.equals(states[i], current)) {
                    start = i;
                    break;
                }
            }
            for (int i = 1; i <= states.length; i++) {
                Direction candidate = states[(start + i) % states.length];
                if (candidate == null || isSolidWall(candidate)) {
                    return candidate;
                }
            }
            return null;
        }

        private boolean isSolidWall(Direction direction) {
            return switch (direction) {
                case NORTH -> selectedFloor.getWallSouth() == WallType.SOLID;
                case EAST -> selectedFloor.getWallWest() == WallType.SOLID;
                case SOUTH -> selectedFloor.getWallNorth() == WallType.SOLID;
                case WEST -> selectedFloor.getWallEast() == WallType.SOLID;
            };
        }
    }

    private void fillMissingCourseElementsWithAbyss() {
        Range       range         = course.getRange();
        List<Floor> factoryFloors = course.getFloor();
        for (int i = range.minX(); i <= range.maxX(); i++) {
            for (int j = range.minY(); j <= range.maxY(); j++) {
                boolean notFound = true;
                for (Floor factoryFloor : factoryFloors) {
                    if (factoryFloor.getPosition().x() == i && factoryFloor.getPosition().y() == j) {
                        notFound = false;
                        break;
                    }
                }
                if (notFound) {
                    Floor floor = new Floor();
                    floor.setFloortype(ABYSS);
                    floor.setPosition(new Position(i, j));
                    factoryFloors.add(floor);
                }
            }
        }
    }

    private void determineCourseProperties() {
        CourseProperties courseProperties = new CourseProperties();
        for (Floor floor : course.getFloor()) {
            if (floor.isHasPusher()) {
                courseProperties.setPushers(true);
            }
            switch (floor.getFloortype()) {
                case GEARS_CCW, GEARS_CW -> courseProperties.setGears(true);
                case TRAPDOOR -> courseProperties.setTrapdoor(true);
                case CONVEYOR_BELT, TURNING_CONVEYOR_BELT_CCW, TURNING_CONVEYOR_BELT_CW_CCW,
                     TURNING_CONVEYOR_BELT_CW -> courseProperties.setConveyorBelts(true);
                case EXPRESS_CONVEYOR_BELT, TURNING_EXPRESS_CONVEYOR_BELT_CCW, TURNING_EXPRESS_CONVEYOR_BELT_CW,
                     TURNING_EXPRESS_CONVEYOR_BELT_CW_CCW -> {
                    courseProperties.setConveyorBelts(true);
                    courseProperties.setExpressConveyorBelts(true);
                }
                case SWITCH -> courseProperties.getSwitchPositions().add(floor.getPosition());
            }
            if (Math.max(Math.max(floor.getLasers()[0], floor.getLasers()[1]), Math.max(floor.getLasers()[2], floor.getLasers()[3])) > 0) {
                courseProperties.setLasers(true);
                courseProperties.getLaserPositions().add(floor.getPosition());
            }
            if (floor.getPressureBeam()[0] || floor.getPressureBeam()[1] || floor.getPressureBeam()[2] || floor.getPressureBeam()[3]) {
                courseProperties.setPressureBeams(true);
                courseProperties.getPressureBeamPositions().add(floor.getPosition());
            }
            if (floor.getTractorBeam()[0] || floor.getTractorBeam()[1] || floor.getTractorBeam()[2] || floor.getTractorBeam()[3]) {
                courseProperties.setTractorBeams(true);
                courseProperties.getTractorBeamPositions().add(floor.getPosition());
            }
        }
        course.setProperties(courseProperties);
    }

    private void adjustCheckpointNumbers() {
        if (!course.getCheckpoints().isEmpty()) {
            int              number      = 0;
            List<Checkpoint> orderedList = course.getCheckpoints().stream().sorted(Comparator.comparingInt(Checkpoint::getNumber)).toList();
            for (Checkpoint cp : orderedList) {
                cp.setNumber(number++);
            }
        }
    }

}
