import java.awt.EventQueue;
import java.io.InputStreamReader;

public class LeseThread extends Thread {

	ChatClient main;
	InputStreamReader in;

	public LeseThread(ChatClient main, InputStreamReader in) {
		this.main = main;
		this.in = in;
	}

	@Override
	public void run() {
		int zeichen;
		try {
			while ((zeichen = in.read()) != -1) {
				char c = (char) zeichen;
				System.out.println("Received: " + c);
				EventQueue.invokeLater(() -> main.taChat.append("" + c));
			}
		} catch (Exception e) {
			System.out.println("Client Lesethread: Verbindung wurde getrennt ...");
		}
		System.out.println("Client LeseThread beendet");
		EventQueue.invokeLater(() -> {
			main.btnVerbinden.setText("verbinden");
			main.btnVerbinden.setEnabled(true);
			main.tfServer.setEditable(true);
			main.tfNick.setEditable(true);
			main.tfNachricht.setEditable(false);
			main.btnSenden.setEnabled(false);
			main.verbindungsstatus = ChatClient.GETRENNT;
		});
	}
}
