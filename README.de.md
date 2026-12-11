[English](README.md) · [Türkçe](README.tr.md) · [Deutsch](README.de.md) · [العربية](README.ar.md) · [Kurmancî](README.ku.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

# NextVoice — Individuelle Beteiligung und Daten zu menschenzentrierten Wirkungen

[Ablauf und Algorithmus (Englisch)](docs/WORKFLOW.md)

**NextLife-Modul.**

![NextVoice: Erfasst und verfolgt Rückmeldungen](assets/module-cover.webp)

## Rolle in NextLife

Sammelt individuelle Rückmeldungen und persönliche Erfahrungen und verfolgt sie weiter.

### Umfang und Schutzmaßnahmen

Menschen können ein Problem melden, Verbesserungen vorschlagen oder Erfahrungen schildern. Individuelle Rückmeldungen und Wirkungsmessungen bleiben getrennt.

## Zugehörige Module

- [NextResult](https://github.com/human-centered-computing/nextresult/blob/main/README.de.md) · Bewertet anhand von Rückmeldungen und weiteren Nachweisen, welchen Nutzen und welche Schäden Menschen erfahren.
- [NextAgora](https://github.com/human-centered-computing/nextagora/blob/main/README.de.md) · Offener Raum, um Ideen vor der Planung zu diskutieren, zu prüfen und zu verbessern.

## Vorhandene Dokumentation

> Dieses private Repository wurde anhand der Framework-Spezifikation eingerichtet. Implementierung, Veröffentlichung und Betriebsreife erfordern eine gesonderte Prüfung. Originalmaterial und Historie bleiben im Framework erhalten.
>
> [Quellspezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVoice/README.de.md) · [Planung und Analyse](https://github.com/human-centered-computing/nextroadmap/tree/main/NextVoice)

> **Lokalisierungsstandard:** Englisch ist die maßgebliche Standard- und Ausweichsprache; Deutsch, Türkisch und Arabisch sind obligatorische auswählbare Übersetzungen. Bestehende zusätzliche Sprachen können beibehalten werden. Siehe [HCC-Richtlinie](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

**Zweck:** NextVoice ist als NextLife-Anwendung konzipiert, in der Menschen nicht nur Probleme, Beschwerden, Ideen, Einwände und Lösungsvorschläge mitteilen, sondern auch **individuelle Erfahrungen und Messdaten zu den tatsächlichen Auswirkungen institutioneller Maßnahmen** bereitstellen.

**Implementierungsstatus:** Der erste Pilot ermöglicht authentifiziertes Feedback und die Nachverfolgung eigener Einträge. Die weiteren drei Wirkungspfade und Ergebnismessungen bleiben geplant. Vor einer Produktionsfreigabe ist eine unabhängige Prüfung erforderlich.

## Modulbeziehungen

![NextVoice: Erfasst und verfolgt Rückmeldungen. Autorisierte Wirkungsmessungen.](assets/module-relationships.de.svg)

## Repository und Modulabhängigkeiten

- **Eigenständiges Produkt-Repository:** [NextVoice](https://github.com/human-centered-computing/nextvoice)
- [Framework-Repository-Katalog](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.de.md)

**Verbundene Module und Repositories (Entwurfsreferenzen, kein Nachweis laufender Integrationen):**

- [NextForm](https://github.com/human-centered-computing/nextform) · [Framework-Spezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextForm/README.de.md)
- [NextTask](https://github.com/human-centered-computing/nexttask) · [Framework-Spezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.de.md)
- [NextProject](https://github.com/human-centered-computing/nextproject) · [Framework-Spezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.de.md)
- [NextResult](https://github.com/human-centered-computing/nextresult) · [Framework-Spezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.de.md)

## Zwei Kernfunktionen

1. **Beteiligung und Rückmeldung:** Bedürfnisse, Schwierigkeiten, Anliegen, Vorschläge, Einwände und Lösungswege einer einzelnen Person erfassen und die weitere Bearbeitung sichtbar machen.
2. **Menschenzentrierte Wirkungsmessung:** Unter rechtlich und ethisch zulässigen Bedingungen individuelle Erfahrungen **vor, während und nach** einer Maßnahme erheben: Zeitaufwand, Kosten, Zugänglichkeit, Sicherheit, Lebensqualität, Fairness, verbleibende Probleme, unerwartete Schäden und erneutes Auftreten.

**Nicht jede Messantwort ist eine neue Beschwerde.** Die Datentypen `feedback` und `outcome_measurement` erhalten unterschiedliche Zwecke und Zugriffsbeschränkungen.

## Abgrenzung zu NextVote und NextResult

| Zweck | Anwendung |
| --- | --- |
| Einzelne Person teilt ein Problem, eine Idee oder persönliche Erfahrung mit | **NextVoice** |
| Individuelle Rückmeldung zur Wirkung eines erledigten Vorhabens | **NextVoice** |
| Strukturierte **Sammelbefragung** einer definierten Gruppe | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.de.md), Befragungs-/Konsultationsmodus |
| Abstimmung oder formale Entscheidung einer berechtigten Personengruppe | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.de.md), Abstimmungsmodus |
| Gemeinsame Prüfung der Daten und der belegbaren menschlichen Wirkung | [NextResult](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.de.md) |

Eine Sammelbefragung ist nicht automatisch eine verbindliche Wahl. Wo Stimmgeheimnis vorgeschrieben ist, werden individuelle Stimmabgaben von identifizierbaren NextVoice-Daten getrennt.

<a name="feedback-outcomes"></a>

## Drei mögliche Ergebnisse einer Rückmeldung

Für jede Rückmeldung über NextVoice prüft die zuständige Stelle drei Wege und dokumentiert ihre Begründung:

1. **Information:** Eine Frage beantworten, vorhandene Informationen teilen oder auf die passende Anlaufstelle verweisen.
2. **Prozess:** Wenn eine Antwort allein nicht ausreicht, die zuständige Stelle und die nächsten Schritte festlegen. Bei Bedarf Aufgaben in [NextTask](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.de.md) zuweisen und verfolgen.
3. **Transformationsprojekt:** Wenn eine dauerhafte Veränderung nötig ist, den Bedarf in [NextProject](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.de.md) als Vorprojekt beschreiben und offene Fragen in NextAgora zur Diskussion stellen. Ein vollständiges Projekt erfordert die Freigabe durch zuständige Personen.

Eine Rückmeldung erzeugt nicht automatisch eine Aufgabe oder ein Projekt. Der dritte Weg ist unter [Von der Rückmeldung zum Nutzen für Menschen](https://github.com/human-centered-computing/nextlife/blob/main/README.de.md#feedback-outcomes) beschrieben.

Nach der Maßnahme können individuelle Erfahrungen erneut erhoben und unter zulässigen Bedingungen mit NextVote-Gruppendaten und institutionellen Nachweisen durch NextResult bewertet werden.

## Daten, Rechte und Mensch–KI-Zusammenarbeit

Vorgesehene Kategorien: Eingabe-ID und Typ, Anliegen/Indikator, Bezug zur Maßnahme, Messinstrument-Version, Ausgangs- und Nachbeobachtungszeitraum, Quellen, Zugangsbeschränkungen, Freiwilligkeit und Rechtsgrundlage. Datenschutz, Datenminimierung, Barrierefreiheit, Einspruch, Schutz sensibler Angaben und nachvollziehbare Nichtantworten sind verpflichtende Designanforderungen.

KI kann bei Übersetzung, Klassifikation, Zusammenfassung oder Qualitätsprüfung unterstützen. Menschen bestimmen Ziele, Indikatoren und Grenzen, prüfen Benachteiligungen und genehmigen Änderungen. Jede neue Version benötigt Tests, menschliche Freigabe und eine Rückrollmöglichkeit.

[NextResult-Bewertungsverfahren](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/EVALUATION_ALGORITHM.de.md) · [Partizipative Governance](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAgora/discussions/participatory-governance/README.de.md) · [NextLife](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.de.md)

## Erster Feedback-Pilot

Java 21 / Spring Boot 3.5.16, PostgreSQL 16 und versionierte Migration. NextID-Signatur, Aussteller, Ablaufzeit, Subjekt und Zielgruppe `nextvoice-api` werden geprüft. Angemeldete Personen dürfen senden; Listen und Details sind auf den Eigentümer begrenzt. Anonyme Anfragen werden abgewiesen, fremde Einträge liefern 404. Idempotenz verhindert doppelte Übermittlungen; widersprüchliche Wiederverwendung wird abgewiesen. Eingabegrenzen, Paginierung und no-store gelten; Inhalte und Tokens werden nicht protokolliert.

Die gemeinsame Oberfläche bietet Formular, echte Vorgangsnummer, persönliche Liste und Details in EN/TR/DE/AR mit arabischem RTL. Ältere lange Startseitentexte fallen auf Englisch zurück. Nur EMPFANGEN ist implementiert; Antworten, Aufgaben, Projekte, Anhänge und KI sind noch nicht integriert. Reale Daten bleiben außerhalb von Git und Images. Entwicklertests ersetzen keine unabhängige Abnahme oder Produktionsprüfung.

```bash
# Product tests / artifact
mvn -B -f backend/pom.xml verify
# Reproducible Java 21 build, including tests
docker build -t hcc/nextvoice:local .
# Harran institution configuration
cd ../nextconfig/harran.edu.tr/NextVoice
./run.sh up -d --build
# Prepared direct Docker command
docker compose --env-file .runtime/deployment.env -f docker-compose.yml up -d --build
```

## NV-P02 — positives Feedback und Institutionsziele

Anerkennung und Dank sind eigene Kategorien. Angemeldete Personen können eine aktive Einheit oder ein Programm wählen; ohne Auswahl gilt der zentrale Institutionspool. Gespeicherte Zielinformationen bleiben in Bestätigung und eigener Nachverfolgung erhalten. Dies ist qualitatives Feedback, kein Zufriedenheitswert.

Die Zielabfrage verwendet eine Dienstidentität mit ausschließlich `nextorg.routing.read` und Institutionsbereich; Benutzertokens werden nicht weitergeleitet. Keine Identitätsverwaltung oder Organisationsänderung ist erlaubt. Ein nicht erreichbares gewähltes Ziel wird niemals stillschweigend zentral umgeleitet. Zentrale Einreichung bleibt ohne NextOrg möglich.

Institutionseinstellungen und privates Dienstgeheimnis stammen aus NextConfig. Vor der Vorwärtsmigration V2 eine private Datenbanksicherung erstellen; angewandtes V1 nicht ändern. 18 Backendtests und 47 gemeinsame Frontendtests bestanden. Aktueller Bereitstellungsnachweis: NextRoadmap NV-P02. Antwort-, Aufgaben- und Projektprozesse bleiben spätere Stufen.

## NextVoiceCenter

`/nextvoicecenter` ist ein geschützter Arbeitsbereich dieses Produkts. Exakte `nextvoice.center.view/create/assign/respond/resolve`-Rechte und Institutionsbereich steuern Warteschlange, Erstellung für registrierte NextID-Benutzer, Zuweisung, sichtbare Antworten und Lösung. Der Server setzt `NEXTVOICE_CENTER` unveränderlich, trennt Ersteller und Inhaber und bewahrt Originalziel/Verlauf. Ein eigener schreibgeschützter Identitätsleser liefert nur begrenzte ID/Benutzername/Anzeigename-Daten.

Revisionen und Aktionsschlüssel verhindern Überschreiben/Duplikate. Gelöste Fälle können ohne künftigen Wiedereröffnungsprozess nicht geändert werden. Vor V3/V4 private Sicherung erstellen. NextTask-/Projektintegration und unabhängige Wirkungsnachweise bleiben spätere Arbeit.

### Center message recipients (2026-12-01)

The responsible selector prefers the current assignment, then the original submitted unit/program. Center may change it to an active NextOrg target. Direct response/resolution uses the user-visible message; forwarding uses a separate UNIT-addressed message. Owner history exposes routing status and target but redacts the unit-only body. Existing historical messages remain submitter-visible through migration V5. Unit messages are stored with the case/recipient snapshot; this does not send email or grant unit staff access.

### NextVoiceResponse / unit representatives

`/nextvoiceresponse` is a representative workspace of the NextVoice domain. Center manages registered NextID users under the exact `nextvoice.center.representatives` permission, plus Center view/institution scope. Active unit membership is a scoped resource authorization: it grants only that unit's currently assigned cases and support notes to Center, never institution-wide Center or identity-administrator access. Deactivation and reassignment are checked on each request. Support notes are CENTER-addressed and omitted from owner APIs. Other units' internal notes are not shown. Center retains user replies, assignment and final closure. V6 preserves membership state/version/audit and earlier case history. No email delivery is implied.

Run the existing NextVoice API/UI and NextLife portal Docker services; this workspace does not require a separate database or identity service. Reproducible local acceptance is provided by NextConfig `scripts/check-nextvoice-response.py`.
