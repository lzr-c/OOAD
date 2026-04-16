package objects.Line;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

import objects.Object.BasicObject;
import objects.Object.PortDirection;

public class CompositionLine extends ConnectionLine {
    public CompositionLine(BasicObject s, PortDirection sp, BasicObject e, PortDirection ep) {
        super(s, sp, e, ep);
    }

    @Override
    protected void drawArtifact(Graphics g, Point p, double angle) {
        Point[] wings = getArrowWings(p, angle, 15);
        int x3 = wings[0].x + wings[1].x - p.x;
        int y3 = wings[0].y + wings[1].y - p.y;

        int[] xPoints = { p.x, wings[0].x, x3, wings[1].x };
        int[] yPoints = { p.y, wings[0].y, y3, wings[1].y };

        g.setColor(Color.BLACK);
        g.fillPolygon(xPoints, yPoints, 4);
    }
}