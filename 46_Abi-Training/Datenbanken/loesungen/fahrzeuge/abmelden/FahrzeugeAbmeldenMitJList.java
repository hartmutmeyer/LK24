import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;

public class FahrzeugeAbmeldenMitJList extends JFrame {
	private Connection conn;
	private JTextField textFieldAbmeldedatum;
	private JList<String> listFahrzeuge;
	private DefaultListModel<String> fahrzeuge = new DefaultListModel<>();

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				FahrzeugeAbmeldenMitJList frame = new FahrzeugeAbmeldenMitJList("Fahrzeuge Abmelden");
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public FahrzeugeAbmeldenMitJList(String title) {
		super(title);
		setResizable(false);
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);

		JPanel panel = new JPanel();
		panel.setBackground(new Color(238, 238, 238));
		getContentPane().add(panel, BorderLayout.CENTER);
		panel.setLayout(null);

		JLabel lblFahrzeugliste = new JLabel("Fahrzeugliste:");
		lblFahrzeugliste.setBounds(12, 12, 120, 22);
		panel.add(lblFahrzeugliste);

		JScrollPane scrollPane = new JScrollPane();
		lblFahrzeugliste.setLabelFor(scrollPane);
		scrollPane.setBounds(12, 46, 422, 183);
		panel.add(scrollPane);

		listFahrzeuge = new JList<>(fahrzeuge);
		listFahrzeuge.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		scrollPane.setViewportView(listFahrzeuge);

		JLabel lblAbmeldedatum = new JLabel("Abmeldedatum:");
		lblAbmeldedatum.setBounds(12, 241, 120, 20);
		panel.add(lblAbmeldedatum);

		textFieldAbmeldedatum = new JTextField();
		lblAbmeldedatum.setLabelFor(textFieldAbmeldedatum);
		textFieldAbmeldedatum.setToolTipText("JJJJ-MM-TT  z.B. 2012-02-27");
		textFieldAbmeldedatum.setBounds(141, 242, 108, 19);
		panel.add(textFieldAbmeldedatum);
		textFieldAbmeldedatum.setColumns(10);

		JButton btnFahrzeugAbmelden = new JButton("Kfz abmelden");
		btnFahrzeugAbmelden.addActionListener(e -> fahrzeugAbmelden());
		btnFahrzeugAbmelden.setBounds(261, 239, 173, 25);
		panel.add(btnFahrzeugAbmelden);

		datenbankOeffnen();
		datenbankAngemeldeteFahrzeugeAnzeigen();
	}

	private void datenbankOeffnen() {
		try {
			conn = DriverManager.getConnection(
					"jdbc:mysql://localhost/fahrzeuge?serverTimezone=UTC&useSSL=false", "root", "root");
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
	}

	private void datenbankAngemeldeteFahrzeugeAnzeigen() {
		fahrzeuge.clear();
		String cmdSQL = "SELECT kfz_zeichen, vorname, nachname, geburtstag FROM fahrzeughalter WHERE abgemeldet IS NULL";
		System.out.println(cmdSQL);

		try (
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(cmdSQL)
				) {
			while (rs.next()) {
				fahrzeuge.addElement(rs.getString("kfz_zeichen") + ", "
						+ rs.getString("vorname") + " "
						+ rs.getString("nachname") + " ("
						+ rs.getString("geburtstag") + ")");
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
	}

	private void datenbankFahrzeugAbmelden(String kfzzeichen, String abmeldedatum) {
		int ergebnis = 0;
		String cmdSQL = """
				UPDATE fahrzeughalter
				SET abgemeldet = '%s'
				WHERE kfz_zeichen = '%s'
				  AND abgemeldet IS NULL
				""".formatted(abmeldedatum, kfzzeichen);
		System.out.println(cmdSQL);

		try (Statement stmt = conn.createStatement()) {
			ergebnis = stmt.executeUpdate(cmdSQL);
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}

		if (ergebnis == 1) {
			System.out.println("Das Fahrzeug mit dem KFZ-Zeichen " + kfzzeichen + " wurde abgemeldet.");
		} else {
			System.out.println("Es gibt kein angemeldetes Fahrzeug mit diesem KFZ-Zeichen!");
		}
	}

	private void fahrzeugAbmelden() {
		String abmeldedatum = textFieldAbmeldedatum.getText();
		if (!abmeldedatum.isEmpty() && !listFahrzeuge.isSelectionEmpty()) {
			int i = listFahrzeuge.getSelectedValue().indexOf(',');
			String kfzzeichen = listFahrzeuge.getSelectedValue().substring(0, i);
			datenbankFahrzeugAbmelden(kfzzeichen, abmeldedatum);
			datenbankAngemeldeteFahrzeugeAnzeigen();
		}
	}
}
