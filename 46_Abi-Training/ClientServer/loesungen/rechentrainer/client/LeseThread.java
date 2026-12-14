import java.awt.EventQueue;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

import javax.swing.JOptionPane;

public class LeseThread extends Thread {
	Socket socket;
	InputStreamReader in;
	RechentrainerClient main;

	public LeseThread(RechentrainerClient main, Socket socket) {
		this.main = main;
		this.socket = socket;
	}

	@Override
	public void run() {
		try {
			in = new InputStreamReader(socket.getInputStream(), "UTF-8");
			int zeichen;
			char c;
			while ((zeichen = in.read()) != -1) {
				c = (char) zeichen;
				char empfangen = c;
				switch (c) {
					case '?' -> frage();
					case '%' -> meldung();
					default -> EventQueue.invokeLater(() ->
					JOptionPane.showMessageDialog(main, "Protokoll-Fehler - empfangen: " + empfangen));
				}
			}
		} catch (Exception e) {
			System.out.println("Exception im LeseThread: " + e.getMessage());
			e.printStackTrace();
		} finally {
			try {
				socket.close();
			} catch (IOException e) {
				// ignorieren
			}
			EventQueue.invokeLater(() -> {
				main.btnStarten.setEnabled(true);
				main.btnLoesungSenden.setEnabled(false);
				main.tfServer.setEditable(true);
				main.tfName.setEditable(true);
			});
		}
	}

	void frage() throws IOException {
		int zeichen;
		String text = "";
		while ((zeichen = in.read()) != '$' && zeichen != -1) {
			text += (char) zeichen;
		}
		String aufgabe = text;
		EventQueue.invokeLater(() -> {
			main.tfAufgabe.setText(aufgabe);
			main.tfLoesung.setText("");
		});
	}

	void meldung() throws IOException {
		int zeichen;
		String text = "";
		while ((zeichen = in.read()) != '$' && zeichen != -1) {
			text += (char) zeichen;
		}
		String nachricht = text;
		EventQueue.invokeLater(() -> JOptionPane.showMessageDialog(main, nachricht));
	}
}
