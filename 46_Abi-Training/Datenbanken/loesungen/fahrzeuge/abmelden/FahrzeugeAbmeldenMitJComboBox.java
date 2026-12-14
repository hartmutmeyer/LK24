import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

public class FahrzeugeAbmeldenMitJComboBox extends JFrame {
	private Connection conn;
	private JTextField textFieldAbmeldedatum;
	private JComboBox<String> comboboxFahrzeuge;
	private DefaultComboBoxModel<String> fahrzeuge = new DefaultComboBoxModel<>();

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				FahrzeugeAbmeldenMitJComboBox frame = new FahrzeugeAbmeldenMitJComboBox("Fahrzeuge Abmelden");
				frame.setVisible(true);
			} catch (Exception e) {
				System.out.println(e.getMessage());
				e.printStackTrace();
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public FahrzeugeAbmeldenMitJComboBox(String title) {
		super(title);
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 165);

		JPanel panel = new JPanel();
		panel.setBackground(new Color(238, 238, 238));
		getContentPane().add(panel, BorderLayout.CENTER);
		panel.setLayout(null);

		JLabel lblFahrzeugliste = new JLabel("Fahrzeugliste:");
		lblFahrzeugliste.setBounds(12, 12, 98, 22);
		panel.add(lblFahrzeugliste);

		comboboxFahrzeuge = new JComboBox<>(fahrzeuge);
		comboboxFahrzeuge.setBounds(12, 46, 422, 22);
		panel.add(comboboxFahrzeuge);

		JLabel lblAbmeldedatum = new JLabel("Abmeldedatum:");
		lblAbmeldedatum.setBounds(12, 98, 98, 20);
		panel.add(lblAbmeldedatum);

		textFieldAbmeldedatum = new JTextField();
		lblAbmeldedatum.setLabelFor(textFieldAbmeldedatum);
		textFieldAbmeldedatum.setToolTipText("JJJJ-MM-TT  z.B. 2012-02-27");
		textFieldAbmeldedatum.setBounds(121, 99, 138, 19);
		panel.add(textFieldAbmeldedatum);
		textFieldAbmeldedatum.setColumns(10);

		JButton btnFahrzeugAbmelden = new JButton("Fahrzeug abmelden");
		btnFahrzeugAbmelden.addActionListener(e -> fahrzeugAbmelden());
		btnFahrzeugAbmelden.setBounds(289, 96, 145, 25);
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
		fahrzeuge.removeAllElements();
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
			JOptionPane.showMessageDialog(this,
					"Das Fahrzeug mit dem KFZ-Zeichen " + kfzzeichen + " wurde abgemeldet.");
		} else {
			JOptionPane.showMessageDialog(this, "Ungültiges Abmeldedatum!");
		}
	}

	private void fahrzeugAbmelden() {
		String abmeldedatum = textFieldAbmeldedatum.getText();
		if (!abmeldedatum.isEmpty() && comboboxFahrzeuge.getSelectedIndex() != -1) {
			// Bei JComboBox bietet sowohl JComboBox selbst als auch die Klasse des
			// Daten-Modells eine Methode an, die den ausgewählten Eintrag zurück liefert:
			// String wahl = (String) fahrzeuge.getSelectedItem();
			String wahl = (String) comboboxFahrzeuge.getSelectedItem();
			int i = wahl.indexOf(',');
			String kfzzeichen = wahl.substring(0, i);
			datenbankFahrzeugAbmelden(kfzzeichen, abmeldedatum);
			datenbankAngemeldeteFahrzeugeAnzeigen();
		}
	}
}
