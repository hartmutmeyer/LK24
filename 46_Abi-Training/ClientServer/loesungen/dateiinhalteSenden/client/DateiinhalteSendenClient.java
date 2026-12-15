import java.awt.EventQueue;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

public class DateiinhalteSendenClient extends JFrame {

	private JPanel contentPane;
	private JLabel lblServer;
	private JTextField tfServer;
	private JButton btnVerbinden;
	private JButton btnTrennen;
	private JLabel lblStatus;
	private JTextField tfVerbindungsstatus;
	private JLabel lblEingabe;
	private JTextField tfEingabe;
	private JButton btnSenden;
	private JLabel lblAusgabe;
	private JTextArea taAusgabe;
	private JScrollPane scrollPane;
	private Socket sock;
	private InputStreamReader in;
	private OutputStreamWriter out;
	private boolean verbunden = false;

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				DateiinhalteSendenClient frame = new DateiinhalteSendenClient();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	public DateiinhalteSendenClient() {
		createGUI();
	}

	private void createGUI() {
		setTitle("Dateiinhalte Senden Client");
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		lblServer = new JLabel("Server:");
		lblServer.setBounds(12, 12, 55, 15);
		contentPane.add(lblServer);

		tfServer = new JTextField();
		tfServer.setBounds(69, 10, 141, 19);
		contentPane.add(tfServer);
		tfServer.setColumns(10);

		btnVerbinden = new JButton("Verbinden");
		btnVerbinden.addActionListener(e -> verbinden());
		btnVerbinden.setBounds(222, 7, 98, 25);
		contentPane.add(btnVerbinden);

		btnTrennen = new JButton("Trennen");
		btnTrennen.addActionListener(e -> trennen());
		btnTrennen.setEnabled(false);
		btnTrennen.setBounds(332, 7, 98, 25);
		contentPane.add(btnTrennen);

		lblStatus = new JLabel("Status:");
		lblStatus.setBounds(12, 41, 55, 15);
		contentPane.add(lblStatus);

		tfVerbindungsstatus = new JTextField("getrennt");
		tfVerbindungsstatus.setEditable(false);
		tfVerbindungsstatus.setBounds(69, 39, 141, 19);
		contentPane.add(tfVerbindungsstatus);
		tfVerbindungsstatus.setColumns(10);

		lblEingabe = new JLabel("Eingabe:");
		lblEingabe.setBounds(12, 68, 55, 15);
		contentPane.add(lblEingabe);

		tfEingabe = new JTextField();
		tfEingabe.addActionListener(e -> senden());
		tfEingabe.setEditable(false);
		tfEingabe.setBounds(69, 66, 141, 19);
		contentPane.add(tfEingabe);
		tfEingabe.setColumns(10);

		btnSenden = new JButton("Senden");
		btnSenden.addActionListener(e -> senden());
		btnSenden.setEnabled(false);
		btnSenden.setBounds(222, 63, 98, 25);
		contentPane.add(btnSenden);

		lblAusgabe = new JLabel("Ausgabe:");
		lblAusgabe.setBounds(12, 95, 55, 15);
		contentPane.add(lblAusgabe);

		scrollPane = new JScrollPane();
		scrollPane.setBounds(12, 122, 418, 133);
		contentPane.add(scrollPane);

		taAusgabe = new JTextArea();
		taAusgabe.setEditable(false);
		scrollPane.setViewportView(taAusgabe);

		setResizable(false);
	}

	private void verbinden() {
		if (!verbunden) {
			try {
				String server = tfServer.getText();
				sock = new Socket(server, 6666);
				in = new InputStreamReader(sock.getInputStream(), "UTF-8");
				out = new OutputStreamWriter(sock.getOutputStream(), "UTF-8");
				LeseThread thread = new LeseThread(this, in);
				thread.start();
				setzeVerbindungsStatus(true);
			} catch (IOException e) {
				tfVerbindungsstatus.setText("Fehler: " + e.getMessage());
			}
		}
	}

	private void trennen() {
		try {
			sock.close();
			setzeVerbindungsStatus(false);
		} catch (IOException e) {
			tfVerbindungsstatus.setText("Fehler: " + e.getMessage());
		}
	}

	private void senden() {
		if (verbunden) {
			try {
				String eingabe = tfEingabe.getText();
				out.write(eingabe);
				out.flush();
				tfEingabe.setText("");
			} catch (IOException e) {
				taAusgabe.append("Fehler: " + e.getMessage());
			}
		}
	}

	public void fuegeAusgabeHinzu(char zeichen) {
		EventQueue.invokeLater(() -> taAusgabe.append("" + zeichen));
	}

	public void setzeVerbindungsStatus(boolean status) {
		EventQueue.invokeLater(() -> {
			verbunden = status;
			btnVerbinden.setEnabled(!status);
			btnTrennen.setEnabled(status);
			tfEingabe.setEditable(status);
			btnSenden.setEnabled(status);
			tfVerbindungsstatus.setText(status ? "verbunden" : "getrennt");
			if (!status) {
				taAusgabe.setText("");
				tfEingabe.setText("");
			}
		});
	}
}
