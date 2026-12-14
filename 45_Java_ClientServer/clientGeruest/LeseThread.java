import java.awt.EventQueue;
import java.io.InputStreamReader;

public class LeseThread extends Thread {

	private Client main;
	private InputStreamReader in;

	public LeseThread(Client main, InputStreamReader in) {
		this.main = main;
		this.in = in;
	}

	@Override
	public void run() {
		int zeichen;
		try {
			while ((zeichen = in.read()) != -1) {
				// Hier werden die Daten vom Server gelesen und verarbeitet
				// (InputStream)
				// Was hier tatsächlich zu tun ist wird durch das Protokoll
				// definiert

				// Das ist eure eigentliche Arbeit!

			}
		} catch (Exception e) {
			System.out.println("Client LeseThread: Verbindung getrennt (" + e.getMessage() + ")");
		}
		try {
			main.socket.close();
		} catch (Exception e) {
			// ignorieren
		}
		EventQueue.invokeLater(() -> {
			main.tfStatus.setText("getrennt");
			main.tfServer.setEnabled(true);
			main.btnVerbinden.setEnabled(true);
			main.btnTrennen.setEnabled(false);
			main.btnSenden.setEnabled(false);
			main.verbunden = false;
		});
	}
}
