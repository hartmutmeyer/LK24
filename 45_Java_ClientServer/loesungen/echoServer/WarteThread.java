import java.awt.EventQueue;
import java.net.ServerSocket;
import java.net.Socket;

public class WarteThread extends Thread {
	EchoServer main;

	public WarteThread(EchoServer main) {
		this.main = main;
	}

	@Override
	public void run() {
		try (ServerSocket serverSocket = new ServerSocket(22222)) {
			EventQueue.invokeLater(() -> main.tfStatus.setText("Warte auf Verbindung"));
			while (true) {
				Socket socket = serverSocket.accept();
				ClientThread clientThread = new ClientThread(main, socket);
				clientThread.start();
				synchronized (main) {
					main.anzahlVerbindungen++;
					int aktuelleAnzahl = main.anzahlVerbindungen;
					EventQueue.invokeLater(() -> main.tfStatus.setText("Anzahl Verbindungen: " + aktuelleAnzahl));
				}
			}
		} catch (Exception e) {
			String fehlermeldung = e.getMessage();
			EventQueue.invokeLater(() -> main.tfStatus.setText("Server Fehler: " + fehlermeldung));
		}
	}
}
