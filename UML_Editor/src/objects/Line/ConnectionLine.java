package objects.Line;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

import objects.Object.BasicObject;
import objects.Object.PortDirection;

public abstract class ConnectionLine {
    protected final BasicObject startObj;
    protected final PortDirection startPortDirection;
    protected final BasicObject endObj;
    protected final PortDirection endPortDirection;

    public ConnectionLine(BasicObject startObj, PortDirection startPortDirection, BasicObject endObj,
            PortDirection endPortDirection) {
        this.startObj = startObj;
        this.startPortDirection = startPortDirection;
        this.endObj = endObj;
        this.endPortDirection = endPortDirection;
    }

    public void draw(Graphics g) {
        Point p1 = startObj.getPort(startPortDirection);
        Point p2 = endObj.getPort(endPortDirection);

        g.setColor(Color.BLACK);
        // 畫出主幹連線
        g.drawLine(p1.x, p1.y, p2.x, p2.y);

        // 計算角度
        double angle = Math.atan2(p2.y - p1.y, p2.x - p1.x);

        // 由子類別實作特定的箭頭/符號
        drawArtifact(g, p2, angle);
    }

    protected abstract void drawArtifact(Graphics g, Point p, double angle);

    // 共用的翅膀座標計算工具
    protected Point[] getArrowWings(Point p, double angle, int size) {
        int x1 = p.x - (int) (size * Math.cos(angle - Math.PI / 6));
        int y1 = p.y - (int) (size * Math.sin(angle - Math.PI / 6));
        int x2 = p.x - (int) (size * Math.cos(angle + Math.PI / 6));
        int y2 = p.y - (int) (size * Math.sin(angle + Math.PI / 6));
        return new Point[] { new Point(x1, y1), new Point(x2, y2) };
    }
}