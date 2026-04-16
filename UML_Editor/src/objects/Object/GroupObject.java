package objects;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import objects.Object.BasicObject;
import objects.Object.PortDirection;

public class GroupObject extends BasicObject {
    private final List<BasicObject> children;

    public GroupObject(List<BasicObject> children) {
        this.children = new ArrayList<>(children);
        calculateBounds();
    }

    public List<BasicObject> getChildren() {
        return this.children;
    }

    @Override
    public PortDirection[] getSupportedPorts() {
        return new PortDirection[0];
    }

    private void calculateBounds() {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        for (BasicObject child : children) {
            // 使用 Getter 代替直接存取變數，符合封裝原則
            minX = Math.min(minX, child.getX());
            minY = Math.min(minY, child.getY());
            maxX = Math.max(maxX, child.getX() + child.getWidth());
            maxY = Math.max(maxY, child.getY() + child.getHeight());
        }

        this.x = minX;
        this.y = minY;
        this.width = maxX - minX;
        this.height = maxY - minY;
    }

    @Override
    public void move(int dx, int dy) {
        // 先移動群組本身的座標（BasicObject 的 x, y）
        super.move(dx, dy);
        // 同步移動所有子物件
        for (BasicObject child : children) {
            child.move(dx, dy);
        }
    }

    @Override
    public void draw(Graphics g) {
        for (BasicObject child : children) {
            child.draw(g);
        }

        // 2. 畫出群組專用的藍色半透明外框
        if (isSelected) {
            g.setColor(new Color(0, 120, 255, 100));
            g.drawRect(x, y, width, height);

        }
    }
}