import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
public class SmokeTest {
    static void stroke(DrawPanel p, int y) {
        for (int id : new int[]{501,506,502})
            p.dispatchEvent(new MouseEvent(p,id,1,0,id==501?5:45,y,1,false));
    }
    static boolean ink(DrawPanel p, int y) {
        var image = new BufferedImage(60,60,BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        p.paint(g);
        g.dispose();
        return image.getRGB(25,y) != java.awt.Color.WHITE.getRGB();
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DrawPanel p = new DrawPanel();
            p.setSize(60,60);
            stroke(p,10); assert ink(p,10);
            p.undo(); assert !ink(p,10);
            p.redo(); assert ink(p,10);
            p.undo(); stroke(p,30); p.redo();
            assert ink(p,30) && !ink(p,10);
            p.clear(); assert !ink(p,30);
            System.out.println("PASS");
        });
    }
}
