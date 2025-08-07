package ui.custom.panel;

import ui.custom.input.NumberText;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;
import java.awt.Dimension;
import java.util.List;
import java.awt.Color;

public class SudokuSector extends JPanel {

    public SudokuSector(final List<NumberText> textFields) {
        var dimension = new Dimension(170, 170);
        this.setSize(dimension);
        this.setPreferredSize(dimension);
        this.setBorder(new LineBorder(Color.BLACK, 2, true));
        this.setVisible(true);
        this.setLayout(null);
        int x = 0, y = 0;
        for (var textField : textFields) {
            textField.setBounds(x, y, 50, 50);
            this.add(textField);
            x += 56; // Alterado para 56 para evitar sobreposição
            if (x >= 150) {
                x = 0;
                y += 56; // Alterado para 56 para evitar sobreposição
            }
        }
    }
}
