package objects.Line;

import java.awt.Graphics;
import java.awt.Point;

import objects.Object.BasicObject;
import objects.Object.PortDirection;

public class AssociationLine extends ConnectionLine {
    public AssociationLine(BasicObject s, PortDirection sp, BasicObject e, PortDirection ep) {
        super(s, sp, e, ep);
    }

    @Override
    protected void drawArtifact(Graphics g, Point p, double angle) {
        Point[] wings = getArrowWings(p, angle, 10);
        g.drawLine(p.x, p.y, wings[0].x, wings[0].y);
        g.drawLine(p.x, p.y, wings[1].x, wings[1].y);
    }
}