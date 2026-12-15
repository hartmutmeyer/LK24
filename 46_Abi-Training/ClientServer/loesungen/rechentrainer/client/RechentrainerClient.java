import java.awt.EventQueue;
import java.io.OutputStreamWriter;
import java.net.Socket;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

public class RechentrainerClient extends JFrame {

	private JPanel contentPane;
	private JTextField tfServer;
	private JTextField tfName;
	private JTextField tfAufgabe;
	private JTextField tfLoesung;
	private JButton btnStarten;
	private JButton btnLoesungSenden;
	private Socket socket;
	private OutputStreamWriter out;

	public RechentrainerClient() {
		super("Rechentrainer Client");
		createGUI();
	}

	private void createGUI() {
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setBounds(100, 100, 384, 193);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblServer = new JLabel("Server: ");
		lblServer.setBounds(12, 12, 55, 15);
		contentPane.add(lblServer);

		JLabel lblName = new JLabel("Name: ");
		lblName.setBounds(12, 39, 55, 15);
		contentPane.add(lblName);

		JLabel lblAufgabe = new JLabel("Aufgabe: ");
		lblAufgabe.setBounds(12, 99, 55, 15);
		contentPane.add(lblAufgabe);

		JLabel lblLoesung = new JLabel("Lösung: ");
		lblLoesung.setBounds(12, 126, 55, 15);
		contentPane.add(lblLoesung);

		tfServer = new JTextField();
		tfServer.setText("localhost");
		tfServer.setBounds(85, 10, 114, 19);
		contentPane.add(tfServer);
		tfServer.setColumns(10);

		tfName = new JTextField();
		tfName.addActionListener(e -> verbinden());
		tfName.setBounds(85, 37, 114, 19);
		contentPane.add(tfName);
		tfName.setColumns(10);

		tfAufgabe = new JTextField();
		tfAufgabe.setEditable(false);
		tfAufgabe.setBounds(85, 97, 114, 19);
		contentPane.add(tfAufgabe);
		tfAufgabe.setColumns(10);

		tfLoesung = new JTextField();
		tfLoesung.addActionListener(e -> loesungSenden());
		tfLoesung.setBounds(85, 124, 114, 19);
		contentPane.add(tfLoesung);
		tfLoesung.setColumns(10);

		btnStarten = new JButton("starten");
		btnStarten.addActionListener(e -> verbinden());
		btnStarten.setBounds(238, 34, 121, 25);
		contentPane.add(btnStarten);

		btnLoesungSenden = new JButton("Lösung senden");
		btnLoesungSenden.setEnabled(false);
		btnLoesungSenden.addActionListener(e -> loesungSenden());
		btnLoesungSenden.setBounds(238, 121, 121, 25);
		contentPane.add(btnLoesungSenden);

		setResizable(false);
	}

	private void verbinden() {
		String host = tfServer.getText();
		String name = tfName.getText();
		if (name.isEmpty()) {
			zeigeMeldung("Bitte gib deinen Namen ein!");
			return;
		}
		try {
			socket = new Socket(host, 33333);
			out = new OutputStreamWriter(socket.getOutputStream(), "UTF-8");
			name += '$';
			out.write(name);
			out.flush();
			LeseThread thread = new LeseThread(this, socket);
			thread.start();
			setzeVerbindungsStatus(true);
		} catch (Exception e) {
			zeigeMeldung("Die Verbindung zum Server konnte nicht aufgebaut werden:\n" + e.getMessage());
		}
	}

	private void loesungSenden() {
		try {
			String loesung = tfLoesung.getText();
			loesung += '$';
			out.write(loesung);
			out.flush();
		} catch (Exception e) {
			zeigeMeldung(e.getMessage());
		}
	}

	public void zeigeAufgabe(String aufgabe) {
		EventQueue.invokeLater(() -> {
			tfAufgabe.setText(aufgabe);
			tfLoesung.setText("");
		});
	}

	public void zeigeMeldung(String nachricht) {
		EventQueue.invokeLater(() -> JOptionPane.showMessageDialog(this, nachricht));
	}

	public void setzeVerbindungsStatus(boolean verbunden) {
		EventQueue.invokeLater(() -> {
			btnStarten.setEnabled(!verbunden);
			btnLoesungSenden.setEnabled(verbunden);
			tfServer.setEditable(!verbunden);
			tfName.setEditable(!verbunden);
		});
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				RechentrainerClient frame = new RechentrainerClient();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
