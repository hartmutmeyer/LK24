import java.awt.EventQueue;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class ClientThread extends Thread {
	ChatServer main;
	InputStreamReader in;
	OutputStreamWriter out;

	public ClientThread(ChatServer main, InputStreamReader in, OutputStreamWriter out) {
		this.main = main;
		this.in = in;
		this.out = out;
	}

	@Override
	public void run() {
		System.out.println("Thread gestartet: " + this);
		try {
			int zeichen;
			String text = "";
			while ((zeichen = in.read()) != -1) {
				System.out.println("Gelesen: " + (char) zeichen);
				if (zeichen == '\n') {
					text = text + (char) zeichen;
					System.out.print("Sende Text: " + text);
					synchronized (main.thread.outArray) {
						for (OutputStreamWriter empfaenger : main.thread.outArray) {
							empfaenger.write(text);
							empfaenger.flush();
							System.out.println("Gesendet an: " + empfaenger);
						}
					}
					text = "";
				} else {
					text = text + (char) zeichen;
				}
			}
		} catch (Exception e) {
			System.out.println("Client-Verbindung getrennt: " + e.getMessage());
		} finally {
			int anzahl;
			boolean entfernt;
			synchronized (main.thread.outArray) {
				entfernt = main.thread.outArray.remove(this.out);
				anzahl = main.thread.outArray.size();
			}
			System.out.println("Remove: " + this.out + " Erfolg: " + entfernt);
			EventQueue.invokeLater(() -> main.tfAnzahlClients.setText("" + anzahl));
			try {
				in.close();
				out.close();
			} catch (Exception e) {
				// ignorieren
			}
			System.out.println("Thread beendet: " + this);
		}
	}
}
