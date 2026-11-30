
import javax.swing.*;
import java.awt.*;

public class GameListRenderer extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(
            JList<?> list,
            Object value,
            int index,
            boolean isSelected,
            boolean cellHasFocus) {

        // Let the default renderer handle selection colors and focus borders.
        super.getListCellRendererComponent(
            list, value, index, isSelected, cellHasFocus
        );

        if (value instanceof Game game) {
            setText(game.getTitle() + "    [" + game.getCategory() + "]");
        }

        return this;
    }
}
