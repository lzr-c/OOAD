import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Toolbar extends JPanel {

    private String previousMode = "Select";

    public Toolbar() {
        setLayout(new GridLayout(0, 1, 0, 5));
        setPreferredSize(new Dimension(120, 0));
        setBackground(new Color(240, 240, 240));
        setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        String[] btnNames = { "Select", "Association", "Generalization", "Composition", "Rect", "Oval" };

        for (String name : btnNames) {
            JButton btn = new JButton(name);
            btn.setFocusPainted(false);
            btn.setBackground(Color.WHITE);
            btn.setOpaque(true);
            btn.setBorderPainted(true);

            // 針對 Rect 與 Oval 實作「按住拖曳、放開即生成」的邏輯
            if (name.equals("Rect") || name.equals("Oval")) {
                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        Canvas canvas = Canvas.getInstance();
                        if (canvas != null) {
                            previousMode = canvas.getCurrentMode();
                            canvas.setCurrentMode(name);
                            setButtonSelected(name);
                        }
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        Canvas canvas = Canvas.getInstance();
                        if (canvas != null) {
                            Point p = SwingUtilities.convertPoint(btn, e.getPoint(), canvas);
                            int cx = p.x;
                            int cy = p.y;
                            int cw = canvas.getWidth();
                            int ch = canvas.getHeight();

                            if (cx >= 0 && cy >= 0 && cx < cw && cy < ch) {
                                canvas.createShapeAt(name, p);
                            }

                            canvas.setCurrentMode(previousMode);
                            setButtonSelected(previousMode);
                        }
                    }
                });
            } else {
                // 其他按鈕維持原本的點擊切換邏輯
                btn.addActionListener(e -> {
                    Canvas canvas = Canvas.getInstance();
                    if (canvas != null) {
                        canvas.setCurrentMode(name);
                        setButtonSelected(name);
                    }
                });
            }

            add(btn);
        }

        // 初始狀態預設選中 Select
        setButtonSelected("Select");
    }

    // 統一管理按鈕顏色：選中變淺灰，未選中白底黑字
    private void setButtonSelected(String modeName) {
        for (Component c : getComponents()) {
            if (c instanceof JButton jButton) {
                if (jButton.getText().equals(modeName)) {
                    jButton.setBackground(new Color(180, 180, 180));
                    jButton.setForeground(Color.BLACK);
                } else {
                    jButton.setBackground(Color.WHITE);
                    jButton.setForeground(Color.BLACK);
                }
            }
        }
    }
}