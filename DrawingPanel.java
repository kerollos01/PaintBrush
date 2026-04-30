import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Stack;

public class DrawingPanel extends JPanel {

    // ─── Shape storage ──────────────────────────────
    private ArrayList<Shape> shapes    = new ArrayList<>();
    private Stack<ArrayList<Shape>> undoStack = new Stack<>();

    // ─── Current draw state ──────────────────────────────────────────
    private Shape   previewShape  = null;   // shape being dragged (not yet committed)
    private ArrayList<int[]> freePoints = new ArrayList<>();
    private int x1, y1;
    private boolean dragging = false;

    // ─── Tool state  ─────────────────────────────────────
    private Color   currentColor = Color.BLACK;
    private String  currentTool  = "Free Hand"; // Rectangle|Oval|Line|Free Hand|Eraser
    private int     strokeSize   = 2;
    private boolean isDotted     = false;
    private boolean isFilled     = false;

    // ─── Constructor ─────────────────────────────────────────
    public DrawingPanel() {
        setBackground(Color.WHITE);
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Save state for undo before starting new stroke
                undoStack.push(new ArrayList<>(shapes));

                x1 = e.getX();
                y1 = e.getY();
                dragging = true;

                if (isFreeType()) {
                    freePoints.clear();
                    freePoints.add(new int[]{x1, y1});
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragging = false;

                if (isFreeType()) {
                    if (freePoints.size() > 1) {
                        shapes.add(new Shape(freePoints, currentColor,
                                toolType(), strokeSize));
                    }
                    freePoints.clear();
                } else {
                    int x2 = e.getX(), y2 = e.getY();
                    shapes.add(new Shape(x1, y1, x2, y2,
                            currentColor, toolType(),
                            strokeSize, isDotted, isFilled));
                }

                previewShape = null;
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int x2 = e.getX(), y2 = e.getY();

                if (isFreeType()) {
                    freePoints.add(new int[]{x2, y2});
                } else {
                    previewShape = new Shape(x1, y1, x2, y2,
                            currentColor, toolType(),
                            strokeSize, isDotted, isFilled);
                }
                repaint();
            }
        });
    }

    // ─── Paint ─────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Draw all committed shapes
        for (Shape s : shapes) s.draw(g2);

        // Draw preview
        if (previewShape != null) previewShape.draw(g2);

        // Draw live free-hand/eraser preview
        if (dragging && isFreeType() && freePoints.size() > 1) {
            g2.setColor(currentTool.equals("Eraser") ? Color.WHITE : currentColor);
            g2.setStroke(new BasicStroke(strokeSize,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 1; i < freePoints.size(); i++) {
                int[] p1 = freePoints.get(i - 1);
                int[] p2 = freePoints.get(i);
                g2.drawLine(p1[0], p1[1], p2[0], p2[1]);
            }
        }
    }

    // ─── Actions ───────────────────────
    public void clearAll() {
        undoStack.push(new ArrayList<>(shapes));
        shapes.clear();
        repaint();
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            shapes = undoStack.pop();
            repaint();
        }
    }

    public void saveImage() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("drawing.png"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage img = new BufferedImage(
                        getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = img.createGraphics();
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                paintComponent(g2);
                g2.dispose();
                ImageIO.write(img, "png", fc.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Saved successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving: " + ex.getMessage());
            }
        }
    }

    public void openImage() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage img = ImageIO.read(fc.getSelectedFile());
                Graphics2D g2 = (Graphics2D) getGraphics();
                g2.drawImage(img, 0, 0, getWidth(), getHeight(), null);
                g2.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening: " + ex.getMessage());
            }
        }
    }

    // ─── Setters  ──────────────────────────────
    public void setCurrentColor(Color c)    { this.currentColor = c; }
    public void setCurrentTool(String t)    { this.currentTool  = t; }
    public void setStrokeSize(int s)        { this.strokeSize   = s; }
    public void setDotted(boolean d)        { this.isDotted     = d; }
    public void setFilled(boolean f)        { this.isFilled     = f; }

    // ─── Helpers ───────────────────────────────────────────
    private boolean isFreeType() {
        return currentTool.equals("Free Hand") || currentTool.equals("Eraser");
    }

    private int toolType() {
        switch (currentTool) {
            case "Line":      return Shape.LINE;
            case "Rectangle": return Shape.RECTANGLE;
            case "Oval":      return Shape.OVAL;
            case "Free Hand": return Shape.FREEHAND;
            case "Eraser":    return Shape.ERASER;
            default:          return Shape.FREEHAND;
        }
    }
}