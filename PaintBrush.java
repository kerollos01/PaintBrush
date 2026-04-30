import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PaintBrush extends JFrame {

    private DrawingPanel drawingPanel;

    // ─── Constructor ─────────────────────────────────────────────────────────
    public PaintBrush() {
        setTitle("Paint Brush");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(30, 30, 40));

        drawingPanel = new DrawingPanel();

        JPanel sidebar = buildSidebar();
        sidebar.setPreferredSize(new Dimension(170, 0));

        add(sidebar,       BorderLayout.WEST);
        add(drawingPanel,  BorderLayout.CENTER);

        setVisible(true);
    }
    // ─── Sidebar ──────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(30, 30, 40));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));

        JLabel title = new JLabel("PAINT BRUSH");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(10));
        // ── Colors ────────────────────────────────────────
        sidebar.add(sectionLabel("□ Colors"));
        sidebar.add(Box.createVerticalStrut(4));

        Color[] colors = {
                Color.RED, Color.GREEN, Color.BLUE,
                Color.BLACK, Color.WHITE, Color.YELLOW,
                new Color(160, 0, 200), Color.ORANGE, Color.CYAN
        };
        JPanel colorGrid = new JPanel(new GridLayout(3, 3, 3, 3));
        colorGrid.setBackground(new Color(30, 30, 40));
        colorGrid.setMaximumSize(new Dimension(160, 120));

        for (Color c : colors) {
            JButton btn = colorSquareBtn(c);
            colorGrid.add(btn);
        }
        sidebar.add(colorGrid);
        sidebar.add(Box.createVerticalStrut(5));

        // Custom color
        JButton customColorBtn = sidebarButton("Custom Color...", new Color(60, 60, 70));
        customColorBtn.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(
                    this, "Choose a Color", Color.BLACK);
            if (chosen != null) drawingPanel.setCurrentColor(chosen);
        });
        sidebar.add(customColorBtn);
        sidebar.add(Box.createVerticalStrut(10));

        // ── Shapes ───────────────────────────────────
        sidebar.add(sectionLabel("□ Shapes"));
        sidebar.add(Box.createVerticalStrut(4));

        String[] shapeTools = {"Rectangle", "Oval", "Line"};
        for (String tool : shapeTools) {
            JButton btn = sidebarButton(tool, new Color(55, 55, 70));
            btn.addActionListener(e -> drawingPanel.setCurrentTool(tool));
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(3));
        }

        // Free Hand
        JButton freeHandBtn = sidebarButton("Free Hand", new Color(80, 0, 160));
        freeHandBtn.addActionListener(e -> drawingPanel.setCurrentTool("Free Hand"));
        sidebar.add(freeHandBtn);
        sidebar.add(Box.createVerticalStrut(3));

        // Eraser
        JButton eraserBtn = sidebarButton("Eraser", new Color(55, 55, 70));
        eraserBtn.addActionListener(e -> drawingPanel.setCurrentTool("Eraser"));
        sidebar.add(eraserBtn);
        sidebar.add(Box.createVerticalStrut(3));

        // Clear All
        JButton clearAllBtn = sidebarButton("Clear All", new Color(180, 30, 30));
        clearAllBtn.addActionListener(e -> drawingPanel.clearAll());
        sidebar.add(clearAllBtn);
        sidebar.add(Box.createVerticalStrut(10));

        // ── Options ──────────────────────────────────────────────
        sidebar.add(sectionLabel("□ Options"));
        sidebar.add(Box.createVerticalStrut(4));

        JCheckBox dottedCb = styledCheckbox("Dotted");
        dottedCb.addActionListener(e ->
                drawingPanel.setDotted(dottedCb.isSelected()));
        sidebar.add(dottedCb);

        JCheckBox filledCb = styledCheckbox("Filled");
        filledCb.addActionListener(e ->
                drawingPanel.setFilled(filledCb.isSelected()));
        sidebar.add(filledCb);
        sidebar.add(Box.createVerticalStrut(6));

        JLabel strokeLabel = new JLabel("Stroke: 2");
        strokeLabel.setForeground(Color.LIGHT_GRAY);
        strokeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        strokeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(strokeLabel);

        JSlider strokeSlider = new JSlider(1, 20, 2);
        strokeSlider.setBackground(new Color(30, 30, 40));
        strokeSlider.setMaximumSize(new Dimension(160, 30));
        strokeSlider.addChangeListener(e -> {
            int val = strokeSlider.getValue();
            strokeLabel.setText("Stroke: " + val);
            drawingPanel.setStrokeSize(val);
        });
        sidebar.add(strokeSlider);
        sidebar.add(Box.createVerticalStrut(10));

        // ── Bonus ──────────────────────────────────────────────
        sidebar.add(sectionLabel("□ Bonus"));
        sidebar.add(Box.createVerticalStrut(4));

        JButton undoBtn = sidebarButton("↩ Undo", new Color(30, 100, 180));
        undoBtn.addActionListener(e -> drawingPanel.undo());
        sidebar.add(undoBtn);
        sidebar.add(Box.createVerticalStrut(3));

        JButton saveBtn = sidebarButton("💾 Save", new Color(40, 140, 60));
        saveBtn.addActionListener(e -> drawingPanel.saveImage());
        sidebar.add(saveBtn);
        sidebar.add(Box.createVerticalStrut(3));

        JButton openBtn = sidebarButton("📂 Open", new Color(120, 60, 180));
        openBtn.addActionListener(e -> drawingPanel.openImage());
        sidebar.add(openBtn);

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    // ─── UI Helpers ───────────────────────────────────────────
    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.LIGHT_GRAY);
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton sidebarButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setMaximumSize(new Dimension(160, 28));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private JButton colorSquareBtn(Color c) {
        JButton btn = new JButton();
        btn.setBackground(c);
        btn.setPreferredSize(new Dimension(40, 35));
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> drawingPanel.setCurrentColor(c));
        return btn;
    }

    private JCheckBox styledCheckbox(String text) {
        JCheckBox cb = new JCheckBox(text);
        cb.setBackground(new Color(30, 30, 40));
        cb.setForeground(Color.LIGHT_GRAY);
        cb.setFont(new Font("Arial", Font.PLAIN, 11));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        return cb;
    }

    // ─── Main ─────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(PaintBrush::new);
    }
}