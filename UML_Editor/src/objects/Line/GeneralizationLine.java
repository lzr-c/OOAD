package objects.Line;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

import objects.Object.BasicObject;
import objects.Object.PortDirection;

public class GeneralizationLine extends ConnectionLine {
    public GeneralizationLine(BasicObject s, PortDirection sp, BasicObject e, PortDirection ep) {
        super(s, sp, e, ep);
    }

    @Override
    protected void drawArtifact(Graphics g, Point p, double angle) {
        Point[] wings = getArrowWings(p, angle, 15);
        int[] xPoints = { p.x, wings[0].x, wings[1].x };
        int[] yPoints = { p.y, wings[0].y, wings[1].y };

        g.setColor(Color.WHITE);
        g.fillPolygon(xPoints, yPoints, 3);
        g.setColor(Color.BLACK);
        g.drawPolygon(xPoints, yPoints, 3);
    }
}