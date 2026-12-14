import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;

import javax.swing.Timer;

import hilfe.HJFrame;

public class Gespenster extends HJFrame {
	// globale Variablen
	private static final int WIDTH = 500;
	private static final int HEIGHT = 500;
	private static final Color BACKGROUND = Color.BLACK;
	private static final Color FOREGROUND = Color.BLACK;
	private int zaehler = 0;

	public Gespenster(final String title) {
		super(WIDTH, HEIGHT, BACKGROUND, FOREGROUND, title);
		// eigene Initialisierung
		System.out.println("Im Konstruktor");
		Timer timer = new Timer(100, this);
		timer.start();
		System.out.println(zaehler++);
	}

	private void gespenst(Graphics g, int x, int y) {
		g.setColor(Color.YELLOW);
		g.fillOval(x,  y,  50, 50);  // Kopf
		g.setColor(Color.BLACK);
		g.fillOval(x + 10, y + 10, 10, 10); // linkes Auge
		g.fillOval(x + 30, y + 10, 10, 10); // rechtes Auge
		g.fillOval(x + 10, y + 30, 30, 10); // Mund
	}


	@Override
	public void myPaint(Graphics g) {
		// wird aufgerufen, wenn das Fenster neu gezeichnet wird
		gespenst(g, 10 + zaehler, 20);
		gespenst(g, 300, 150);
		gespenst(g, 70, 130);
		//System.out.println(zaehler++);
	}

	public static void main(final String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				Gespenster anwendung = new Gespenster("Aufgabe 2: Gespenster");
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}