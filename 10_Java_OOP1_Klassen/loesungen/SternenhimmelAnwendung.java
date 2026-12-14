import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;

import javax.swing.Timer;

import hilfe.HJFrame;

public class SternenhimmelAnwendung extends HJFrame {
	private final static int WIDTH = 800;
	private final static int HEIGHT = 600;
    private Stern s1, s2, s3, s4, s5;
    private int zeitZaehler = 0; // Zählt Aufrufe (1 Aufruf = 100 ms)

    public SternenhimmelAnwendung(final String title) {
        super(WIDTH, HEIGHT, Color.BLACK, Color.WHITE, title);
        s1 = new Stern(100, 80);
        s2 = new Stern(300, 150);
        s3 = new Stern(500, 60);
        s4 = new Stern(650, 220);
        s5 = new Stern(200, 280, true); // Blinkender Stern

        Timer timer = new Timer(100, this);
        timer.start();
    }

    @Override
    public void myPaint(Graphics g) {
        // Wolkensteuerung: 1200 ms (12 Takte) frei, 600 ms (6 Takte) verdeckt -> Zyklus = 18 Takte
        zeitZaehler = (zeitZaehler + 1) % 18;
        if (zeitZaehler < 12) {
            Stern.setWolkeDa(false);
        } else {
            Stern.setWolkeDa(true);
        }

        s1.bewegen(WIDTH);
        s1.zeichnen(g);
        s2.bewegen(WIDTH);
        s2.zeichnen(g);
        s3.bewegen(WIDTH);
        s3.zeichnen(g);
        s4.bewegen(WIDTH);
        s4.zeichnen(g);
        s5.bewegen(WIDTH);
        s5.zeichnen(g);
    }

    public static void main(String[] args) {
    	EventQueue.invokeLater(() -> {
			try {
				SternenhimmelAnwendung anwendung = new SternenhimmelAnwendung("Sternenhimmel");
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}

