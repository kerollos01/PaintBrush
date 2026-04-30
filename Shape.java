import java.awt.*;
import java.util.ArrayList;

public class Shape {

    // Shape types
    public static final int LINE      = 0;
    public static final int RECTANGLE = 1;
    public static final int OVAL      = 2;
    public static final int FREEHAND  = 3;
    public static final int ERASER    = 4;

    // For regular shapes
    private int x1, y1, x2, y2;

    // For FreeHand / Eraser
    private ArrayList<int[]> points;

    private Color color;
    private int   type;
    private int   strokeSize;
    private boolean dotted;
    private boolean filled;

    // Constructor for Line, Rectangle, Oval
    public Shape(int x1, int y1, int x2, int y2,
                 Color color, int type,
                 int strokeSize, boolean dotted, boolean filled) {
        this.x1 = x1; this.y1 = y1;
        this.x2 = x2; this.y2 = y2;
        this.color      = color;
        this.type       = type;
        this.strokeSize = strokeSize;
        this.dotted     = dotted;
        this.filled     = filled;
        this.points     = null;
    }

    // Constructor for FreeHand / Eraser
    public Shape(ArrayList<int[]> points,
                 Color color, int type, int strokeSize) {
        this.points     = new ArrayList<>(points);
        this.color      = color;
        this.type       = type;
        this.strokeSize = strokeSize;
        this.dotted     = false;
        this.filled     = false;
    }

    // ─── Draw ────────────────────────────────────
    public void draw(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (type == FREEHAND || type == ERASER) {
            drawFreeHand(g2);
            return;
        }

        g2.setColor(type == ERASER ? Color.WHITE : color);
        g2.setStroke(buildStroke());

        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int w = Math.abs(x2 - x1);
        int h = Math.abs(y2 - y1);

        switch (type) {
            case LINE:
                g2.drawLine(x1, y1, x2, y2);
                break;
            case RECTANGLE:
                if (filled) g2.fillRect(x, y, w, h);
                else        g2.drawRect(x, y, w, h);
                break;
            case OVAL:
                if (filled) g2.fillOval(x, y, w, h);
                else        g2.drawOval(x, y, w, h);
                break;
        }
    }

    private void drawFreeHand(Graphics2D g2) {
        if (points == null || points.size() < 2) return;
        g2.setColor(type == ERASER ? Color.WHITE : color);
        g2.setStroke(new BasicStroke(strokeSize,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 1; i < points.size(); i++) {
            int[] p1 = points.get(i - 1);
            int[] p2 = points.get(i);
            g2.drawLine(p1[0], p1[1], p2[0], p2[1]);
        }
    }

    private Stroke buildStroke() {
        if (dotted) {
            return new BasicStroke(strokeSize,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10f, new float[]{8f, 8f}, 0f);
        }
        return new BasicStroke(strokeSize,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    // ─── Getters ─────────────────────────────────────────────────────────────
    public int   getType()       { return type; }
    public Color getColor()      { return color; }
    public int   getStrokeSize() { return strokeSize; }
    public boolean isDotted()    { return dotted; }
    public boolean isFilled()    { return filled; }
}