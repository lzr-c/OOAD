import java.awt.*;
import javax.swing.*;

public class UMLEditor extends JFrame {

    public UMLEditor() {
        setTitle("Workflow Design Editor");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setupMenuBar();

        Toolbar toolbar = new Toolbar();
        getContentPane().add(toolbar, BorderLayout.WEST);

        Canvas canvas = Canvas.getInstance();
        getContentPane().add(canvas, BorderLayout.CENTER);
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu editMenu = new JMenu("Edit");

        // 1. Group 功能
        JMenuItem groupItem = new JMenuItem("Group");
        groupItem.addActionListener(e -> Canvas.getInstance().group());

        // 2. Ungroup 功能
        JMenuItem ungroupItem = new JMenuItem("Ungroup");
        ungroupItem.addActionListener(e -> Canvas.getInstance().ungroup());

        // 3. 修改名稱 (Use Case G)
        JMenuItem labelItem = new JMenuItem("Change Object Name");
        labelItem.addActionListener(e -> {
            String newName = JOptionPane.showInputDialog(this, "Enter new name:");
            if (newName != null && !newName.trim().isEmpty()) {
                Canvas.getInstance().renameSelectedObject(newName);
            }
        });

        // 4. 修改顏色 (Use Case G - 新增功能)
        JMenuItem colorItem = new JMenuItem("Change Background Color");
        colorItem.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(this, "Choose Background Color", Color.LIGHT_GRAY);
            if (newColor != null) {
                Canvas.getInstance().changeSelectedObjectColor(newColor);
            }
        });

        editMenu.add(groupItem);
        editMenu.add(ungroupItem);
        editMenu.addSeparator();
        editMenu.add(labelItem);
        editMenu.add(colorItem);

        menuBar.add(editMenu);
        setJMenuBar(menuBar);
    }

}