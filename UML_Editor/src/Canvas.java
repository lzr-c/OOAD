import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

import objects.Line.*;
import objects.Object.*;

public class Canvas extends JPanel {

    // 1. 畫布狀態與屬性 (包含單例實例、圖形資料與互動暫存狀態)

    // 確保整個應用程式中只有一個畫布實例 (Singleton)
    private static Canvas instance;

    // 模型資料 (Model Data)
    private List<BasicObject> shapes = new ArrayList<>(); // 儲存所有圖形 (包含基本物件與群組)
    private List<ConnectionLine> lines = new ArrayList<>(); // 儲存所有連線
    private String currentMode = "Select"; // 目前的操作模式 (預設為選取模式)

    // 滑鼠互動狀態 (用於記錄「按下 -> 拖曳 -> 放開」連續過程)
    private Point lastMousePoint = null; // 記錄滑鼠前一個位置 (用於計算移動向量 dx, dy)

    // 連線模式暫存狀態
    private BasicObject lineStartObj = null; // 連線起點所在的圖形
    private PortDirection lineStartPort = null; // 連線起點的控制點 (Port) 索引
    private Point tempLineEnd = null; // 拖曳時產生的「預覽線」終點座標

    // 框選模式暫存狀態
    private Rectangle selectionBox = null; // 畫在畫面上的半透明藍色選取框
    private Point selectionStart = null; // 框選起始點座標

    // 縮放模式暫存狀態
    private BasicObject resizingObj = null; // 目前正在被縮放的圖形
    private PortDirection activePort = null; // 使用者正在拖曳哪一個控制點 (8 個方位之一)

    // 2. 初始化與建構子

    // 私有建構子 (單例模式實作的一部分)
    private Canvas() {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.BLACK));

        // 3. 核心互動邏輯 (滑鼠監聽器)
        MouseAdapter mouseHandler = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                lastMousePoint = e.getPoint();
                int x = e.getX();
                int y = e.getY();

                if (currentMode.equals("Select")) {
                    // 狀況 1：檢查是否點擊到「控制點」準備縮放
                    // 從最上層 (陣列尾端) 開始檢查，確保先點到上層物件
                    for (int i = shapes.size() - 1; i >= 0; i--) {
                        BasicObject s = shapes.get(i);
                        // 只有「已被選取」且「不是群組」的圖形才能縮放
                        if (s.getIsSelected() && !(s instanceof GroupObject)) {
                            PortDirection port = s.getPortAt(e.getPoint()); // 嚴格判定是否點中控制點
                            if (port != null) {
                                resizingObj = s;
                                activePort = port;
                                return; // 判定為縮放動作，提早結束
                            }
                        }
                    }

                    // 狀況 2：檢查是否點擊到「圖形本體」準備移動或單選
                    BasicObject clickedObj = getObjectAt(x, y);
                    if (clickedObj != null) {
                        for (BasicObject s : shapes)
                            s.setSelected(false); // 先清除所有選取狀態
                        clickedObj.setSelected(true); // 選取被點擊的物件

                        // Z-Index 管理：將點擊到的物件移到陣列最後面 (使其繪製在最上層)
                        shapes.remove(clickedObj);
                        shapes.add(clickedObj);
                        updateAllDepths();
                    } else {
                        // 狀況 3：點擊在「空白處」，準備進行多重框選
                        for (BasicObject s : shapes)
                            s.setSelected(false);
                        selectionStart = e.getPoint();
                        selectionBox = new Rectangle(x, y, 0, 0); // 初始化選取框
                    }
                } else if (isLinkMode()) {
                    // 【狀況 4：準備畫連線】
                    for (int i = shapes.size() - 1; i >= 0; i--) {
                        BasicObject s = shapes.get(i);
                        if (!(s instanceof GroupObject)) { // 群組不能當作連線端點
                            // 使用磁吸式判定，尋找滑鼠附近的控制點
                            PortDirection port = findNearestPortSensitive(s, e.getPoint());
                            if (port != null) {
                                lineStartObj = s;
                                lineStartPort = port;
                                tempLineEnd = e.getPoint();
                                return;
                            }
                        }
                    }
                }
                repaint(); // 更新畫面狀態
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (resizingObj != null) {
                    // 執行縮放邏輯
                    handleResize(e);
                } else if (currentMode.equals("Select")) {
                    if (selectionStart != null) {
                        // 執行框選邏輯：計算滑鼠拖曳產生的新矩形
                        int bx = Math.min(selectionStart.x, e.getX());
                        int by = Math.min(selectionStart.y, e.getY());
                        int bw = Math.abs(e.getX() - selectionStart.x);
                        int bh = Math.abs(e.getY() - selectionStart.y);
                        selectionBox = new Rectangle(bx, by, bw, bh);
                    } else {
                        // 執行移動邏輯：計算滑鼠位移量 (dx, dy) 並移動所有被選取的圖形
                        int dx = e.getX() - lastMousePoint.x;
                        int dy = e.getY() - lastMousePoint.y;
                        for (BasicObject s : shapes) {
                            if (s.getIsSelected())
                                s.move(dx, dy);
                        }
                    }
                } else if (lineStartObj != null) {
                    // 執行畫線預覽：更新連線終點為滑鼠目前位置
                    tempLineEnd = e.getPoint();
                }
                lastMousePoint = e.getPoint(); // 更新滑鼠位置基準
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                resizingObj = null; // 清除縮放狀態
                activePort = null;

                if (selectionBox != null) {
                    // 【框選結算】：判定哪些圖形被包覆在框選範圍內
                    for (BasicObject s : shapes) {
                        if (selectionBox.contains(new Rectangle(s.getX(), s.getY(), s.getWidth(), s.getHeight()))) {
                            s.setSelected(true);
                        }
                    }
                    selectionBox = null;
                    selectionStart = null;
                } else if (lineStartObj != null) {
                    // 【連線結算】：尋找滑鼠放開位置的目標控制點
                    for (int i = shapes.size() - 1; i >= 0; i--) {
                        BasicObject s = shapes.get(i);
                        // 防呆：不能連給自己，且不能連給群組
                        if (s != null && s != lineStartObj && !(s instanceof GroupObject)) {
                            PortDirection endPort = findNearestPortSensitive(s, e.getPoint()); // 磁吸判定
                            if (endPort != null) {
                                // 產生一條真正的連線並加入記憶體
                                if (currentMode.equals("Association")) {
                                    lines.add(new AssociationLine(lineStartObj, lineStartPort, s, endPort));
                                } else if (currentMode.equals("Generalization")) {
                                    lines.add(new GeneralizationLine(lineStartObj, lineStartPort, s, endPort));
                                } else if (currentMode.equals("Composition")) {
                                    lines.add(new CompositionLine(lineStartObj, lineStartPort, s, endPort));
                                }
                                break;
                            }
                        }
                    }
                    lineStartObj = null; // 清除畫線狀態
                    tempLineEnd = null;
                }
                repaint();
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    // 4. 輔助運算與判定邏輯

    // 磁吸式連接點尋找：放寬滑鼠點擊範圍，找尋最近的 Port
    private PortDirection findNearestPortSensitive(BasicObject obj, Point p) {
        int margin = 20; // 感應區外推範圍

        // 1. 粗略判定：滑鼠是否在這個圖形的感應區附近？
        boolean isNear = p.x >= obj.getX() - margin &&
                p.x <= obj.getX() + obj.getWidth() + margin &&
                p.y >= obj.getY() - margin &&
                p.y <= obj.getY() + obj.getHeight() + margin;

        if (!isNear)
            return null;

        // 2. 精確判定：計算距離哪個控制點最近
        PortDirection nearestPort = null;
        double minDistance = Double.MAX_VALUE;

        for (PortDirection dir : obj.getSupportedPorts()) {
            Point portPt = obj.getPort(dir);
            double dist = p.distance(portPt); // 使用 Java 內建的歐式距離計算
            if (dist < minDistance) {
                minDistance = dist;
                nearestPort = dir;
            }
        }
        return nearestPort;
    }

    /**
     * 處理 8 個方位的縮放邏輯
     * 根據拉動的控制點不同，動態調整 x, y, width, height
     */
    private void handleResize(MouseEvent e) {
        int nx = resizingObj.getX(), ny = resizingObj.getY();
        int nw = resizingObj.getWidth(), nh = resizingObj.getHeight();
        int oldRight = nx + nw, oldBottom = ny + nh;

        // 利用 Switch 對應不同方位的控制點行為
        switch (activePort) {
            case TOP -> {
                ny = e.getY();
                nh = oldBottom - ny;
            } // 上 (只改 y 和 height)
            case BOTTOM -> {
                nh = e.getY() - ny;
            } // 下 (只改 height)
            case LEFT -> {
                nx = e.getX();
                nw = oldRight - nx;
            } // 左 (只改 x 和 width)
            case RIGHT -> {
                nw = e.getX() - nx;
            } // 右 (只改 width)
            case TOP_LEFT -> {
                nx = e.getX();
                ny = e.getY();
                nw = oldRight - nx;
                nh = oldBottom - ny;
            } // 左上
            case TOP_RIGHT -> {
                ny = e.getY();
                nw = e.getX() - nx;
                nh = oldBottom - ny;
            } // 右上
            case BOTTOM_LEFT -> {
                nx = e.getX();
                nw = oldRight - nx;
                nh = e.getY() - ny;
            } // 左下
            case BOTTOM_RIGHT -> {
                nw = e.getX() - nx;
                nh = e.getY() - ny;
            } // 右下
        }

        // 防呆保護：防止圖形被縮放到變成負數或消失 (限制最小 20x20)
        if (nh < 20 && (activePort == PortDirection.TOP || activePort == PortDirection.TOP_LEFT || activePort == PortDirection.TOP_RIGHT))
            ny = oldBottom - 20;
        if (nw < 20 && (activePort == PortDirection.LEFT || activePort == PortDirection.TOP_LEFT || activePort == PortDirection.BOTTOM_LEFT))
            nx = oldRight - 20;

        resizingObj.setBounds(nx, ny, nw, nh);
    }

    // 更新圖形的深度 (Z-index)，依據陣列順序重新賦值
    private void updateAllDepths() {
        for (int i = 0; i < shapes.size(); i++) {
            shapes.get(i).setDepth(shapes.size() - 1 - i);
        }
    }

    // 判斷目前是否處於任何一種「連線模式」
    private boolean isLinkMode() {
        return currentMode.equals("Association") || currentMode.equals("Generalization")
                || currentMode.equals("Composition");
    }

    // 由上往下 (陣列尾端往前端) 找出被點擊的圖形，確保選到的是最上層的物件
    private BasicObject getObjectAt(int x, int y) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(new Point(x, y)))
                return shapes.get(i);
        }
        return null;
    }

    // 取得單例實例的方法 (Singleton Getter)
    public static Canvas getInstance() {
        if (instance == null)
            instance = new Canvas();
        return instance;
    }

    // 5. 視覺繪圖職責 (View)

    /**
     * 視覺繪圖引擎
     * 負責將 Model (shapes, lines) 的資料轉化為視覺呈現
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // 清空畫布

        // 1. 先畫連線 (讓圖形可以覆蓋在連線上方)
        for (ConnectionLine line : lines)
            line.draw(g);

        // 2. 再畫圖形 (多型的運用，Canvas 不需知道具體是方還是圓)
        for (BasicObject s : shapes)
            s.draw(g);

        // 3. 繪製互動過程中的暫時性視覺回饋
        // A. 拖曳中的連線預覽
        if (lineStartObj != null && tempLineEnd != null) {
            Point p1 = lineStartObj.getPort(lineStartPort);
            g.setColor(Color.GRAY);
            g.drawLine(p1.x, p1.y, tempLineEnd.x, tempLineEnd.y);
        }

        // B. 拖曳中的半透明框選範圍
        if (selectionBox != null) {
            g.setColor(new Color(100, 100, 255, 50)); // 半透明藍色填滿
            g.fillRect(selectionBox.x, selectionBox.y, selectionBox.width, selectionBox.height);
            g.setColor(Color.BLUE); // 藍色實線邊框
            g.drawRect(selectionBox.x, selectionBox.y, selectionBox.width, selectionBox.height);
        }
    }

    // 6. 外部指令 (API) 與模式操作

    // (工廠模式概念) 根據傳入的字串，在指定座標生成圖形
    public void createShapeAt(String shapeType, Point p) {
        if (shapeType.equals("Rect")) {
            addShape(new RectObject(p.x, p.y));
        } else if (shapeType.equals("Oval")) {
            addShape(new OvalObject(p.x, p.y));
        }
    }

    public String getCurrentMode() {
        return currentMode;
    }

    public void setCurrentMode(String mode) {
        this.currentMode = mode;
    }

    // 將新圖形加入畫布
    public void addShape(BasicObject shape) {
        shapes.add(shape);
        updateAllDepths();
        repaint(); // 修改資料後務必呼叫重繪
    }

    // 【組合模式】將選取的物件打包成 GroupObject
    public void group() {
        List<BasicObject> selectedList = new ArrayList<>();
        for (BasicObject s : shapes) {
            if (s.getIsSelected())
                selectedList.add(s);
        }
        if (selectedList.size() > 1) { // 至少選取兩個才可群組
            shapes.removeAll(selectedList); // 從畫布上移除散落物件
            shapes.add(new GroupObject(selectedList)); // 放回一個打包好的群組物件
            repaint();
        }
    }

    // 【組合模式】將 GroupObject 拆解回散落的 BasicObject
    public void ungroup() {
        int selectedCount = 0;
        BasicObject target = null;
        for (BasicObject s : shapes) {
            if (s.getIsSelected()) {
                selectedCount++;
                target = s;
            }
        }

        // 防呆：只能選取一個物件，且該物件必須是群組
        if (selectedCount == 1 && target instanceof GroupObject) {
            shapes.remove(target); // 移除群組大包裝
            shapes.addAll(((GroupObject) target).getChildren()); // 將裡面的小圖形倒出來加回畫布
            repaint();
        }
    }

    // 重新命名被選取的圖形
    public void renameSelectedObject(String newName) {
        for (BasicObject s : shapes) {
            if (s.getIsSelected())
                s.setName(newName);
        }
        repaint();
    }

    // 更改被選取圖形的填滿顏色
    public void changeSelectedObjectColor(Color color) {
        for (BasicObject s : shapes) {
            if (s.getIsSelected())
                s.setFillColor(color);
        }
        repaint();
    }
}