import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class SlingShotGame extends JFrame {

    public SlingShotGame() {
        this.setTitle("POV Slingshot Game");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(800, 600);
        this.add(new GamePanel());
        this.setVisible(true);
    }

    public static void main(String[] args) {
        new SlingShotGame();
    }
}
