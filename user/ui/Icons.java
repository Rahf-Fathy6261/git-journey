package user.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

// ===============================
// ICONS - simple line icons drawn with Java 2D (no image files needed).
// Use: Icons.get(Icons.CHECK, 18, Theme.SUCCESS)
// Every icon is drawn on a 24 x 24 grid and then scaled to the size you ask for.
// ===============================
public final class Icons {

    public static final int CHECK = 0, CROSS = 1, DASH = 2, ARROW_LEFT = 3, ARROW_RIGHT = 4,
            FLAG = 5, TROPHY = 6, SPARKLE = 7, USER = 8, LOCK = 9, PLUS = 10, LIST = 11,
            LOGOUT = 12, BULB = 13, STAR = 14, CAP = 15, BOARD = 16, TARGET = 17;

    private Icons() { }

    public static Icon get(int kind, int size, Color color) {
        return new VectorIcon(kind, size, color);
    }

    // One icon: knows its kind, size and colour, and draws itself
    private static class VectorIcon implements Icon {
        private final int kind, size;
        private final Color color;

        VectorIcon(int kind, int size, Color color) {
            this.kind = kind;
            this.size = size;
            this.color = color;
        }

        public int getIconWidth()  { return size; }
        public int getIconHeight() { return size; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.smooth(g);
            g2.translate(x, y);
            g2.scale(size / 24.0, size / 24.0);       // draw on a 24 x 24 grid
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2);
            g2.dispose();
        }

        private void line(Graphics2D g, double x1, double y1, double x2, double y2) {
            g.draw(new Line2D.Double(x1, y1, x2, y2));
        }

        private void draw(Graphics2D g) {
            Path2D p = new Path2D.Double();
            switch (kind) {
                case CHECK:
                    p.moveTo(5, 12.5); p.lineTo(10, 17.5); p.lineTo(19, 7);
                    g.draw(p);
                    break;
                case CROSS:
                    line(g, 6.5, 6.5, 17.5, 17.5);
                    line(g, 17.5, 6.5, 6.5, 17.5);
                    break;
                case DASH:
                    line(g, 6, 12, 18, 12);
                    break;
                case ARROW_LEFT:
                    line(g, 19, 12, 5, 12);
                    p.moveTo(11, 6); p.lineTo(5, 12); p.lineTo(11, 18);
                    g.draw(p);
                    break;
                case ARROW_RIGHT:
                    line(g, 5, 12, 19, 12);
                    p.moveTo(13, 6); p.lineTo(19, 12); p.lineTo(13, 18);
                    g.draw(p);
                    break;
                case FLAG:
                    line(g, 6, 21, 6, 4);
                    p.moveTo(6, 4.5); p.lineTo(18, 4.5); p.lineTo(15, 9); p.lineTo(18, 13.5); p.lineTo(6, 13.5);
                    g.draw(p);
                    break;
                case TROPHY:
                    p.moveTo(7, 4); p.lineTo(17, 4); p.lineTo(17, 9);
                    p.curveTo(17, 12.5, 14.8, 14.5, 12, 14.5);
                    p.curveTo(9.2, 14.5, 7, 12.5, 7, 9);
                    p.closePath();
                    g.draw(p);
                    g.draw(new Arc2D.Double(3, 5, 5, 6, 90, 180, Arc2D.OPEN));
                    g.draw(new Arc2D.Double(16, 5, 5, 6, 90, -180, Arc2D.OPEN));
                    line(g, 12, 14.5, 12, 18.5);
                    line(g, 8, 20, 16, 20);
                    break;
                case SPARKLE:
                    p.moveTo(11, 3);
                    p.quadTo(12, 10, 19, 11); p.quadTo(12, 12, 11, 19);
                    p.quadTo(10, 12, 3, 11);  p.quadTo(10, 10, 11, 3);
                    g.fill(p);
                    Path2D s = new Path2D.Double();
                    s.moveTo(19, 14);
                    s.quadTo(19.4, 17.6, 23, 18); s.quadTo(19.4, 18.4, 19, 22);
                    s.quadTo(18.6, 18.4, 15, 18); s.quadTo(18.6, 17.6, 19, 14);
                    g.fill(s);
                    break;
                case USER:
                    g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                    p.moveTo(4.5, 20.5);
                    p.curveTo(4.5, 16, 8, 14, 12, 14);
                    p.curveTo(16, 14, 19.5, 16, 19.5, 20.5);
                    g.draw(p);
                    break;
                case LOCK:
                    g.draw(new RoundRectangle2D.Double(5, 10.5, 14, 10, 3, 3));
                    p.moveTo(8, 10.5); p.lineTo(8, 7.5);
                    p.curveTo(8, 2.5, 16, 2.5, 16, 7.5);
                    p.lineTo(16, 10.5);
                    g.draw(p);
                    break;
                case PLUS:
                    line(g, 12, 5, 12, 19);
                    line(g, 5, 12, 19, 12);
                    break;
                case LIST:
                    line(g, 9, 6.5, 20, 6.5);
                    line(g, 9, 12, 20, 12);
                    line(g, 9, 17.5, 20, 17.5);
                    g.fill(new Ellipse2D.Double(3.5, 5, 3, 3));
                    g.fill(new Ellipse2D.Double(3.5, 10.5, 3, 3));
                    g.fill(new Ellipse2D.Double(3.5, 16, 3, 3));
                    break;
                case LOGOUT:
                    p.moveTo(13, 4); p.lineTo(6, 4); p.lineTo(6, 20); p.lineTo(13, 20);
                    g.draw(p);
                    line(g, 10, 12, 20, 12);
                    Path2D h = new Path2D.Double();
                    h.moveTo(16, 8); h.lineTo(20, 12); h.lineTo(16, 16);
                    g.draw(h);
                    break;
                case BULB:
                    p.moveTo(9, 16.5);
                    p.curveTo(9, 14, 6, 12.5, 6, 9.5);
                    p.curveTo(6, 6, 8.7, 3.5, 12, 3.5);
                    p.curveTo(15.3, 3.5, 18, 6, 18, 9.5);
                    p.curveTo(18, 12.5, 15, 14, 15, 16.5);
                    g.draw(p);
                    line(g, 9, 19.5, 15, 19.5);
                    line(g, 10.5, 22, 13.5, 22);
                    break;
                case STAR:
                    for (int i = 0; i < 10; i++) {
                        double r = (i % 2 == 0) ? 9.5 : 4;
                        double a = Math.PI / 5 * i - Math.PI / 2;
                        double px = 12 + r * Math.cos(a), py = 12.5 + r * Math.sin(a);
                        if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
                    }
                    p.closePath();
                    g.fill(p);
                    break;
                case CAP:
                    p.moveTo(2.5, 9); p.lineTo(12, 4.5); p.lineTo(21.5, 9); p.lineTo(12, 13.5); p.closePath();
                    g.draw(p);
                    Path2D b = new Path2D.Double();
                    b.moveTo(6.5, 11); b.lineTo(6.5, 16);
                    b.curveTo(9, 18.5, 15, 18.5, 17.5, 16); b.lineTo(17.5, 11);
                    g.draw(b);
                    line(g, 21.5, 9, 21.5, 14);
                    break;
                case BOARD:
                    g.draw(new RoundRectangle2D.Double(3.5, 4, 17, 11.5, 2.5, 2.5));
                    line(g, 12, 15.5, 12, 19);
                    line(g, 8, 20.5, 16, 20.5);
                    line(g, 7.5, 8.5, 13, 8.5);
                    line(g, 7.5, 11.5, 11, 11.5);
                    break;
                case TARGET:
                    g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                    g.draw(new Ellipse2D.Double(7.5, 7.5, 9, 9));
                    g.fill(new Ellipse2D.Double(10.5, 10.5, 3, 3));
                    break;
                default:
                    break;
            }
        }
    }
}
