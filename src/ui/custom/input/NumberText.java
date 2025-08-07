package ui.custom.input;

import model.Space;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import Service.EventEnum;
import Service.EventListener;

import java.awt.Dimension;
import java.awt.Font;

import static java.awt.Font.PLAIN;

public class NumberText extends JTextField implements EventListener {

    public NumberText(final Space space) {
        var dimension = new Dimension(50, 50);
        this.setSize(dimension);
        this.setPreferredSize(dimension);
        this.setVisible(true);
        this.setFont(new Font("Arial", PLAIN, 20));
        this.setHorizontalAlignment(CENTER);
        this.setDocument(new NumberTextLimit());
        this.setEnabled(!space.isFixed());
        if (space.isFixed()) {
            this.setText(space.getActual().toString());
        }
        this.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(final DocumentEvent e) {
                changeSpace();
            }

            @Override
            public void removeUpdate(final DocumentEvent e) {
                changeSpace();
            }

            @Override
            public void changedUpdate(final DocumentEvent e) {
                changeSpace();
            }

            private void changeSpace() {
                if (getText().isEmpty()) {
                    space.clearSpace();
                    return;
                }
                try {
                    space.setActual(Integer.parseInt(getText()));
                } catch (NumberFormatException ex) {
                    // Tratar exceção
                }
            }
        });
    }

    public void update(final EventEnum eventType) {
        if (eventType.equals(EventEnum.CLEAR_SPACE) && (this.isEnabled())) {
            this.setText("");
        }
    }
}

