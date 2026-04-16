package objects.Object;

import java.awt.*;

public abstract class BasicObject {
    // 1. 基礎屬性 (使用 protected 讓子類別能直接存取，或透過 Getter)
    protected int x, y;
    protected int width = 100;
    protected int height = 60;
    protected boolean isSelected = false;
    protected String objectName = "";
    protected int depth = 0;
    protected Color fillColor = Color.LIGHT_GRAY;

    // 2. Getter & Setter
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public void setFillColor(Color color) {
        this.fillColor = color;
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
    }

    public boolean getIsSelected() {
        return this.isSelected;
    }

    public void setName(String name) {
        this.objectName = name;
    }

    public String getName() {
        return this.objectName;
    }

    // 3. 基礎動作邏輯
    public void move(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    // 設定範圍並限制最小尺寸為 20x20，避免元件縮小到消失。
    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = Math.max(width, 20);
        this.height = Math.max(height, 20);
    }

    // 判定點擊座標是否在物件主體範圍內。
    public boolean contains(Point p) {
        return p.x >= x && p.x <= x + width && p.y >= y && p.y <= y + height;
    }

    // 4. 連接點 (Ports) 核心邏輯
    public abstract PortDirection[] getSupportedPorts();

    public Point getPort(PortDirection dir) {
        switch (dir) {
            case TOP:
                return new Point(x + width / 2, y);
            case BOTTOM:
                return new Point(x + width / 2, y + height);
            case LEFT:
                return new Point(x, y + height / 2);
            case RIGHT:
                return new Point(x + width, y + height / 2);
            case TOP_LEFT:
                return new Point(x, y);
            case TOP_RIGHT:
                return new Point(x + width, y);
            case BOTTOM_LEFT:
                return new Point(x, y + height);
            case BOTTOM_RIGHT:
                return new Point(x + width, y + height);
        }
        return new Point(x, y);
    }

    public PortDirection getPortAt(Point p) {
        for (PortDirection dir : getSupportedPorts()) {
            Point pt = getPort(dir);
            Rectangle range = new Rectangle(pt.x - 5, pt.y - 5, 10, 10);
            if (range.contains(p))
                return dir;
        }
        return null;
    }

    // 5. 繪圖職責
    public void draw(Graphics g) {
        if (isSelected) {
            g.setColor(Color.BLACK); // 控制點通常設為黑色
            for (PortDirection dir : getSupportedPorts()) {
                Point p = getPort(dir);
                g.fillRect(p.x - 3, p.y - 3, 6, 6);
            }
        }
    }

    protected void drawLabel(Graphics g) {
        if (objectName != null && !objectName.isEmpty()) {
            g.setColor(Color.BLACK);
            FontMetrics fm = g.getFontMetrics();
            int sw = fm.stringWidth(objectName);
            g.drawString(objectName, x + (width - sw) / 2, y + height / 2 + 5);
        }
    }

}