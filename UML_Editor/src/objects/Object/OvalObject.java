package objects.Object;

import java.awt.Color;
import java.awt.Graphics;

public class OvalObject extends BasicObject {

    public OvalObject(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public PortDirection[] getSupportedPorts() {
        return new PortDirection[] { PortDirection.TOP, PortDirection.BOTTOM, PortDirection.LEFT, PortDirection.RIGHT };
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(fillColor); // 修正：使用動態顏色
        g.fillOval(x, y, width, height);
        g.setColor(Color.BLACK);
        g.drawOval(x, y, width, height);

        super.draw(g);
        drawLabel(g);
    }
}