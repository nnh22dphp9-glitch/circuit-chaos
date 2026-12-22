# Notizen für die KI

> **Verbindliche Arbeitsregeln**
>
> - Die Spielanleitung ist mit dem Spieleigner abgestimmt und die maßgebliche Quelle für Spielregeln. Behandle sie als vereinbart. Stelle dort geklärte Regeln nicht erneut infrage und führe sie nicht als offene Fragen oder Änderungsbedarf auf.
> - `docs/ai/` enthält interne Arbeitsnotizen der KI, keine zusätzlichen Spezifikationen. Der Spieleigner hat diese Dateien – abgesehen von einer Formatkorrektur der Tabellen – nicht gepflegt. Halte sie deshalb aktuell, entferne überholte Aussagen und korrigiere sie anhand des abgestimmten Regelstands.
> - **Änderungsumfang:** Ohne vorherige ausdrückliche Genehmigung dürfen ausschließlich Dateien im Package `de.phlup.circuitchaos.server.player.computer` sowie im Ordner `docs/` geändert werden. Jede Änderung außerhalb dieser beiden Bereiche muss vorher konkret vorgeschlagen und vom Spieleigner genehmigt werden. Eine Genehmigung für einzelne Änderungen ist keine generelle oder zukünftige Freigabe.
> - **Bereits erteilte Ausnahme:** Die bereits vorgenommenen Änderungen an `Game` und `GameLogic` wurden nachträglich genehmigt. Diese Genehmigung gilt ausschließlich für diese bereits vorgenommenen Änderungen und nicht für weitere Änderungen an diesen oder anderen Dateien außerhalb des freigegebenen Bereichs.
> - **Commit-Messages:** Jede von der KI erstellte Commit-Message muss mit `ChatGPT: ` bzw. `Codex: ` beginnen.
> - **Keine Regressionstest-Empfehlungen oder Test-Checklisten aufdrängen.** Der Spieleigner prüft Änderungen selbst live. Insbesondere während Umbauten und Verschiebungen der Spiellogik keine Zeit mit dem Glattziehen von Tests verplanen. Nicht erneut nach Tests fragen oder sie als Voraussetzung für Änderungen darstellen.
> - Code-Reviews sollen konkrete, aktuelle Änderungsbedarfe in der Implementierung nennen. Bereits geklärte Punkte nicht erneut aufwärmen. Bewusste Unterschiede zwischen Mechaniken sind kein Fehler, wenn sie in der Spielanleitung dokumentiert sind.
