package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;

// ===============================
// STAT TILE - a small white card with an icon, a big number and a label,
// e.g.  (check)  2  Correct
// ===============================
public class StatTile extends Card {

    public StatTile(int iconKind, Color color, Color soft, int number, String label) {
        super(new BorderLayout(14, 0), 16);

        // round coloured icon on the left
        JComponent badge = new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(soft);
                g2.fill(new Ellipse2D.Float(0, 0, 44, 44));
                Icons.get(iconKind, 22, color).paintIcon(this, g2, 11, 11);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(44, 44));
        JPanel badgeHolder = Theme.clear(new GridBagLayout());
        badgeHolder.add(badge);

        JPanel text = Theme.column();
        JLabel num = Theme.label(String.valueOf(number), Theme.H1, Theme.INK);
        num.setName("stat-" + label);
        text.add(num);
        text.add(Theme.label(label, Theme.SMALL_MED, Theme.MUTED));

        add(badgeHolder, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
    }
}
