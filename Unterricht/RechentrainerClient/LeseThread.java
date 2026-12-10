import java.io.IOException;
import java.io.InputStreamReader;

import javax.swing.JOptionPane;

public class LeseThread extends Thread {

	private RechentrainerClient rechentrainerClient;
	private InputStreamReader in;

	public LeseThread(RechentrainerClient rechentrainerClient, InputStreamReader in) {
		this.rechentrainerClient = rechentrainerClient;
		this.in = in;
	}

	@Override
	public void run() {
		System.out.println("Der Thread wurde gestartet");
		int zeichen;
		char c;
		try {
			while ((zeichen = in.read()) != -1) {
				c = (char) zeichen;
				switch (c) {
					case '?' -> neueAufgabeEmpfangen();
					case '%' -> nachrichtEmpfangen();
					default -> System.out.println("PROTOKOLLFEHLER");
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void nachrichtEmpfangen() {
		System.out.println("Nachricht empfangen");
		int zeichen;
		String nachricht = "";
		char c;
		try {
			while ((zeichen = in.read()) != '$') {
				c = (char) zeichen;
				nachricht += c;
			}
			JOptionPane.showMessageDialog(rechentrainerClient, nachricht);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void neueAufgabeEmpfangen() {
		System.out.println("Neue Aufgabe");
		int zeichen;
		String neueAufgabe = "";
		char c;
		try {
			while ((zeichen = in.read()) != '$') {
				c = (char) zeichen;
				neueAufgabe += c;
			}
			rechentrainerClient.tfAufgabe.setText(neueAufgabe);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
