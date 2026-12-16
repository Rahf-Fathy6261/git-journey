package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;

// ===============================
// DIALOGS - pop-up messages in the app's style (instead of plain JOptionPane).
//   Dialogs.show(this, Dialogs.ERROR, "Login failed", "Wrong username or password.");
//   Dialogs.show(this, Dialogs.SUCCESS, "Saved", "Question added and saved!");
// Press Enter or Esc to close.
// ===============================
public final class Dialogs {

    public static final int SUCCESS = 0, ERROR = 1, INFO = 2;

    private Dialogs() { }

    public static void show(Component parent, int type, String title, String message) {
        JDialog d = makeDialog(parent, title);

        Color color = type == SUCCESS ? Theme.SUCCESS : type == ERROR ? Theme.DANGER : Theme.INDIGO;
        Color soft  = type == SUCCESS ? Theme.SUCCESS_SOFT : type == ERROR ? Theme.DANGER_SOFT : Theme.INDIGO_SOFT;
        int iconKind = type == SUCCESS ? Icons.CHECK : type == ERROR ? Icons.CROSS : Icons.BULB;

        // round icon
        JComponent badge = new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(soft);
                g2.fill(new Ellipse2D.Float(0, 0, 52, 52));
                Icons.get(iconKind, 26, color).paintIcon(this, g2, 13, 13);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(52, 52));
        JPanel badgeHolder = Theme.clear(new BorderLayout());
        badgeHolder.add(badge, BorderLayout.NORTH);

        // title + message
        JPanel text = Theme.column();
        text.add(Theme.label(title, Theme.H3, Theme.INK));
        text.add(Box.createVerticalStrut(4));
        WrapText msg = new WrapText(message, Theme.BODY, Theme.MUTED);
        msg.setSize(300, 10);                    // so it knows how to wrap before showing
        text.add(msg);

        RoundButton ok = new RoundButton("OK", type == ERROR ? RoundButton.SECONDARY : RoundButton.PRIMARY);
        ok.setPreferredSize(new Dimension(110, 46));
        ok.addActionListener(e -> d.dispose());
        JPanel buttons = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(ok);

        Card card = new Card(new BorderLayout(16, 18), 22);
        card.add(badgeHolder, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        finish(d, card, ok, 460, 0);
    }

    // A bigger pop-up that shows any content (e.g. the list of all questions)
    public static void showContent(Component parent, String title, JComponent content, int w, int h) {
        JDialog d = makeDialog(parent, title);
        RoundButton close = new RoundButton("Close", RoundButton.PRIMARY);
        close.addActionListener(e -> d.dispose());
        JPanel buttons = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(close);

        JPanel box = Theme.clear(new BorderLayout(0, 14));
        box.add(Theme.label(title, Theme.H2, Theme.INK), BorderLayout.NORTH);
        box.add(content, BorderLayout.CENTER);
        box.add(buttons, BorderLayout.SOUTH);
        d.setResizable(true);
        finish(d, box, close, w, h);
    }

    private static JDialog makeDialog(Component parent, String title) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (parent instanceof Window) owner = (Window) parent;
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.setResizable(false);
        return d;
    }

    private static void finish(JDialog d, JComponent inner, JButton defaultButton, int w, int h) {
        GradientBackground page = new GradientBackground(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        page.add(inner, BorderLayout.CENTER);
        d.setContentPane(page);
        d.getRootPane().setDefaultButton(defaultButton);
        // Esc closes the pop-up
        d.getRootPane().registerKeyboardAction((ActionEvent e) -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.pack();
        if (h > 0) {
            Theme.fitWindow(d, w, h, 420, 320);
        } else {
            d.setSize(w, d.getHeight());
        }
        d.setLocationRelativeTo(d.getOwner());
        d.setVisible(true);
    }
}
