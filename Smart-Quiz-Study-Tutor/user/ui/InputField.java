package user.ui;

import javax.swing.*;
import java.awt.*;

// ===============================
// INPUT FIELD - a modern text box (see InputStyle for the look).
// new InputField("Enter your username", Icons.get(Icons.USER, 18, Theme.SUBTLE))
// new InputField("Option A", "A")   <- with a round letter badge instead of an icon
// ===============================
public class InputField extends JTextField {

    private final String placeholder;
    private final Icon icon;
    private final String letter;

    public InputField(String placeholder, Icon icon) {
        this(placeholder, icon, null);
    }

    public InputField(String placeholder, String letter) {
        this(placeholder, null, letter);
    }

    private InputField(String placeholder, Icon icon, String letter) {
        this.placeholder = placeholder;
        this.icon = icon;
        this.letter = letter;
        InputStyle.setup(this, icon != null || letter != null);
    }

    protected void paintComponent(Graphics g) {
        InputStyle.paintBack(this, g);
        super.paintComponent(g);
        InputStyle.paintFront(this, g, placeholder, icon, letter);
    }

    public Dimension getPreferredSize() {
        return InputStyle.size(this, super.getPreferredSize());
    }

    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
