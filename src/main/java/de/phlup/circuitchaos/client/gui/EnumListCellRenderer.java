package de.phlup.circuitchaos.client.gui;

import de.phlup.circuitchaos.common.enums.Direction;
import de.phlup.circuitchaos.common.enums.Floortype;
import de.phlup.circuitchaos.common.enums.Goal;
import de.phlup.circuitchaos.common.enums.ObjectType;
import de.phlup.circuitchaos.common.enums.WallType;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;
import java.util.Locale;

public class EnumListCellRenderer extends DefaultListCellRenderer {

    private final TextSupplier textSupplier;

    public EnumListCellRenderer(TextSupplier textSupplier) {
        super();
        this.textSupplier = textSupplier;
    }

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        String key = "";
        if (value instanceof WallType selectedWalltype) {
            key = "walls." + selectedWalltype.name().toLowerCase(Locale.ROOT);
        } else if (value instanceof Floortype selectedFloortype) {
            key = "floortype." + selectedFloortype.name().toLowerCase(Locale.ROOT);
        } else if (value instanceof Goal selectedGoal) {
            key = "goal." + selectedGoal.name().toLowerCase(Locale.ROOT);
        } else if (value instanceof ObjectType selectedObjectType) {
            key = "object." + selectedObjectType.name().toLowerCase(Locale.ROOT);
        } else if (value instanceof Direction selectedDirection) {
            key = "direction." + selectedDirection.name().toLowerCase(Locale.ROOT);
        }
        setText(textSupplier.get(key));
        return this;
    }
}
