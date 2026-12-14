import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;

import javax.swing.Timer;

import hilfe.HJFrame;

public class AutorennenAnwendung extends HJFrame {
    private Auto a1, a2, a3, a4;

    public AutorennenAnwendung(final String title) {
        super(800, 500, Color.WHITE, Color.BLACK, title);
        a1 = new Auto(50, Color.RED);
        a2 = new Auto(150, Color.BLUE);
        a3 = new Auto(250, Color.GREEN);
        a4 = new Auto(350, Color.ORANGE);

        Timer timer = new Timer(100, this);
        timer.start();
    }

    @Override
    public void myPaint(Graphics g) {
        a1.fahren();
        a1.zeichnen(g);
        a2.fahren();
        a2.zeichnen(g);
        a3.fahren();
        a3.zeichnen(g);
        a4.fahren();
        a4.zeichnen(g);

        if (Auto.getSiegerNummer() != 0) {
            g.drawString("Der Sieger ist Auto " + Auto.getSiegerNummer(), 300, 480);
        }
    }

    public static void main(String[] args) {
    	EventQueue.invokeLater(() -> {
			try {
				AutorennenAnwendung anwendung = new AutorennenAnwendung("Autorennen");
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}

