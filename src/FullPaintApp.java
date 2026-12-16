
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Stack;
import javax.imageio.ImageIO;

public class FullPaintApp extends JFrame {

    private DrawPanel drawPanel;
    private JButton clearButton, colorButton, saveButton, undoButton, redoButton;
    private JSlider brushSizeSlider;
    private JComboBox<String> toolSelector;
    private Color currentColor = Color.BLACK;

    public FullPaintApp() {
        setTitle("رسام متكامل");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        drawPanel = new DrawPanel();

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        colorButton = new JButton("اختر لون");
        colorButton.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "اختر لون", currentColor);
            if (chosen != null) {
                currentColor = chosen;
                drawPanel.setCurrentColor(currentColor);
            }
        });

        clearButton = new JButton("مسح الشاشة");
        clearButton.addActionListener(e -> drawPanel.clear());

        saveButton = new JButton("حفظ كصورة");
        saveButton.addActionListener(e -> drawPanel.saveImage());

        undoButton = new JButton("تراجع");
        undoButton.addActionListener(e -> drawPanel.undo());

        redoButton = new JButton("إعادة");
        redoButton.addActionListener(e -> drawPanel.redo());

        String[] tools = {"حر", "خط", "مستطيل", "دائرة", "نص"};
        toolSelector = new JComboBox<>(tools);
        toolSelector.addActionListener(e -> drawPanel.setTool(toolSelector.getSelectedItem().toString()));

        brushSizeSlider = new JSlider(1, 20, 5);
        brushSizeSlider.setMajorTickSpacing(5);
        brushSizeSlider.setPaintTicks(true);
        brushSizeSlider.setPaintLabels(true);
        brushSizeSlider.addChangeListener(e -> drawPanel.setBrushSize(brushSizeSlider.getValue()));

        controlPanel.add(colorButton);
        controlPanel.add(clearButton);
        controlPanel.add(saveButton);
        controlPanel.add(undoButton);
        controlPanel.add(redoButton);
        controlPanel.add(new JLabel("الأداة:"));
        controlPanel.add(toolSelector);
        controlPanel.add(new JLabel("حجم الفرشاة:"));
        controlPanel.add(brushSizeSlider);

        add(controlPanel, BorderLayout.NORTH);
        add(drawPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FullPaintApp::new);
    }
}

class DrawPanel extends JPanel {

    private java.util.List<ShapeObject> shapes = new ArrayList<>();
    private Stack<ShapeObject> undoStack = new Stack<>();
    private Stack<ShapeObject> redoStack = new Stack<>();
    private Color currentColor = Color.BLACK;
    private int brushSize = 5;
    private String currentTool = "حر";
    private Point startPoint = null;
    private ShapeObject tempShape = null;

    public DrawPanel() {
        setBackground(Color.WHITE);

        MouseAdapter mouseAdapter = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                startPoint = e.getPoint();
                if (currentTool.equals("حر")) {
                    tempShape = new ShapeObject("حر", currentColor, brushSize);
                    tempShape.addPoint(startPoint);
                    shapes.add(tempShape);
                    undoStack.push(tempShape);
                    redoStack.clear();
                } else if (currentTool.equals("نص")) {
                    String text = JOptionPane.showInputDialog("أدخل النص:");
                    if (text != null && !text.trim().isEmpty()) {
                        ShapeObject textShape = new ShapeObject("نص", currentColor, brushSize);
                        textShape.setText(startPoint, text.trim());
                        shapes.add(textShape);
                        undoStack.push(textShape);
                        redoStack.clear();
                        repaint();
                    }
                }
            }

            public void mouseDragged(MouseEvent e) {
                if (currentTool.equals("حر")) {
                    tempShape.addPoint(e.getPoint());
                    repaint();
                } else {
                    tempShape = new ShapeObject(currentTool, currentColor, brushSize);
                    tempShape.setStartEnd(startPoint, e.getPoint());
                    repaint();
                }
            }

            public void mouseReleased(MouseEvent e) {
                if (!currentTool.equals("حر") && !currentTool.equals("نص") && tempShape != null) {
                    tempShape.setStartEnd(startPoint, e.getPoint());
                    shapes.add(tempShape);
                    undoStack.push(tempShape);
                    redoStack.clear();
                    tempShape = null;
                    repaint();
                }
                tempShape = null;
                startPoint = null;
            }
        };

        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }

    public void setCurrentColor(Color color) {
        this.currentColor = color;
    }

    public void setBrushSize(int size) {
        this.brushSize = size;
    }

    public void setTool(String tool) {
        this.currentTool = tool;
    }

    public void clear() {
        tempShape = null;
        shapes.clear();
        undoStack.clear();
        redoStack.clear();
        repaint();
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            ShapeObject shape = undoStack.pop();
            shapes.remove(shape);
            redoStack.push(shape);
            repaint();
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            ShapeObject shape = redoStack.pop();
            shapes.add(shape);
            undoStack.push(shape);
            repaint();
        }
    }

    public void saveImage() {
        BufferedImage image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        paint(g2);
        g2.dispose();
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("اختر مكان الحفظ");
            int result = chooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                ImageIO.write(image, "png", new File(file.getAbsolutePath() + ".png"));
                JOptionPane.showMessageDialog(this, "تم حفظ الصورة بنجاح!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "حدث خطأ أثناء الحفظ: " + ex.getMessage());
        }
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (ShapeObject shape : shapes) {
            shape.draw(g);
        }
        if (tempShape != null) {
            tempShape.draw(g);
        }
    }
}

class ShapeObject {

    private String type;
    private Color color;
    private int size;
    private java.util.List<Point> points = new ArrayList<>();
    private Point start, end;
    private String text = null;

    public ShapeObject(String type, Color color, int size) {
        this.type = type;
        this.color = color;
        this.size = size;
    }

    public void addPoint(Point p) {
        points.add(p);
    }

    public void setStartEnd(Point s, Point e) {
        this.start = s;
        this.end = e;
    }

    public void setText(Point p, String text) {
        this.start = p;
        this.text = text;
    }

    public void draw(Graphics g) {
        g.setColor(color);
        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(size, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case "حر":
                for (int i = 1; i < points.size(); i++) {
                    Point p1 = points.get(i - 1);
                    Point p2 = points.get(i);
                    g.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
                break;
            case "خط":
                if (start != null && end != null) {
                    g.drawLine(start.x, start.y, end.x, end.y);
                }
                break;
            case "مستطيل":
                if (start != null && end != null) {
                    g.drawRect(Math.min(start.x, end.x), Math.min(start.y, end.y),
                            Math.abs(start.x - end.x), Math.abs(start.y - end.y));
                }
                break;
            case "دائرة":
                if (start != null && end != null) {
                    g.drawOval(Math.min(start.x, end.x), Math.min(start.y, end.y),
                            Math.abs(start.x - end.x), Math.abs(start.y - end.y));
                }
                break;
            case "نص":
                if (start != null && text != null) {
                    g.setFont(new Font("Arial", Font.PLAIN, size * 5));
                    g.drawString(text, start.x, start.y);
                }
                break;
        }
    }
}
