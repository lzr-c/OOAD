package objects.Object;

import java.awt.Color;
import java.awt.Graphics;

public class RectObject extends BasicObject {

    public RectObject(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public PortDirection[] getSupportedPorts() {
        return PortDirection.values();
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(fillColor); // 修正：使用動態顏色
        g.fillRect(x, y, width, height);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, width, height);

        super.draw(g);
        drawLabel(g);
    }
}