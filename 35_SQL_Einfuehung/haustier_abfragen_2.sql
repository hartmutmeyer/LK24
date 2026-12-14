USE haustier;

# ==============================================================================
# Übung 2, Aufgabe 1: Tabellen verknüpfen
# ==============================================================================

# 1a) Zeige ohne Verwendung von JOIN oder WHERE eine Tabelle mit allen Besitzern
#     (Nachname und Vorname) und Tieren (Name und Tierart) an.
#     Ergebnis: Es entsteht das Kartesische Produkt (jede Zeile aus besitzer wird
#     mit jeder Zeile aus tier kombiniert -> 9 * 9 = 81 Zeilen).


# 1b) Zeige eine Liste mit allen Besitzern und den zu ihnen gehörenden Tieren an.
#     Es sollen alle Spalten aus besitzer und tier angezeigt werden.


# 1c) Zeige eine Tabelle mit allen Besitzern (Vor- und Nachname) und ihren Tieren
#     (Name und Tierart) an. Sortiere die Liste absteigend nach dem Namen der Tiere.


# 1d) Zeige eine Tabelle mit allen Besitzern (Nachname und Vorname) und ihren Tieren
#     (Name und Tierart) an. Sortiere die Liste in aufsteigender alphabetischer
#     Reihenfolge zunächst nach dem Nachnamen und dann nach dem Vornamen.


# 1e) Zeige eine Tabelle mit allen Besitzern (Vor- und Nachname) und ihren lebendigen
#     Tieren an (Name und Tierart). Sortiere die Liste nach der Tierart.


# 1f) Zeige alle Tiere von Mirco Sandelmann an (Name, Tierart und lebendig).


# 1g) Wähle alle Besitzer von Hunden aus. Zeige Vor- und Nachname der Besitzer sowie
#     Name, Geburtstag und Todestag des Hundes an.


# 1h) Liste alle Besitzer von Maja auf (Vor- und Nachname).


# 1i) Zähle die Anzahl der Besitzer von Blacky.


# 1j) Erstelle eine Liste, die angibt, wie viele Tiere jede einzelne Person besitzt
#     (Ausgabe: Anzahl, Vor- und Nachname). Sortiere die Liste in umgekehrter
#     alphabetischer Reihenfolge nach dem Nachnamen.


# 1k) Zeige alle Besitzer mit Vor- und Nachnamen an, die zwei oder mehr Tiere besitzen.


# 1l) Zähle die Anzahl der Besitzer, die einen Hund oder eine Katze besitzen.


# 1m) Liste die vollständigen Daten aller Besitzer auf, deren Telefonnummer nicht bekannt ist.


# 1n) Liste Straße, PLZ und Ort aller Besitzer auf. Dabei soll jede Adresse nur einmal
#     ausgegeben werden.



# ==============================================================================
# Übung 2, Aufgabe 2: LEFT JOIN und Unterabfragen
# ==============================================================================

# 2a) Liste die Personen, die momentan kein Tier besitzen, mit ihrem Vor- und Nachnamen auf.


# 2b) Liste die Tiere mit Namen auf, die keinen Besitzer haben.


# 2c) Liste alle Personen, die mit Anka Anderson zusammenwohnen (d.h. alle, die dieselbe
#     Straße haben), mit ihren vollständigen Daten auf. Anka selbst darf auch in der
#     Liste erscheinen.


# 2d) Liste alle Tiere mit Namen auf, die am selben Tag geboren wurden wie Maja.
#     Maja selbst soll nicht in der Liste erscheinen.


# 2e) Liste die Namen der Tiere auf, die am selben Tag geboren wurden wie Maja, sowie den
#     Vor- und Nachnamen ihrer Besitzer. Maja selbst soll nicht in der Liste erscheinen.


# 2f) Liste alle Tiere mit Namen und Tierart auf, die denselben Besitzer haben wie Hasso.
#     Hasso darf ebenfalls in der Liste erscheinen, aber kein Tier soll doppelt genannt werden.


