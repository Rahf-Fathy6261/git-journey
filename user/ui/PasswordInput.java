package user.ui;

import javax.swing.*;
import java.awt.*;

// ===============================
// PASSWORD INPUT - same look as InputField, but hides the typed letters.
// ===============================
public class PasswordInput extends JPasswordField {

    private final String placeholder;
    private final Icon icon;

    public PasswordInput(String placeholder, Icon icon) {
        this.placeholder = placeholder;
        this.icon = icon;
        InputStyle.setup(this, icon != null);
        setEchoChar('\u2022');   // a round dot for each letter
    }

    protected void paintComponent(Graphics g) {
        InputStyle.paintBack(this, g);
        super.paintComponent(g);
        InputStyle.paintFront(this, g, placeholder, icon, null);
    }

    public Dimension getPreferredSize() {
        return InputStyle.size(this, super.getPreferredSize());
    }

    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
