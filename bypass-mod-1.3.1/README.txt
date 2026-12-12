Bypass Mod (Fabric, Minecraft 1.21.11, Java 21)

Markiert Chunks, in denen eine Base sein kann - als Saeule von Oben bis zur Deepslate-Schicht:
  ROT    = Player Bypass: Chunk, in dem du einen Spieler gesehen hast (bleibt gespeichert)
  GRUEN  = Air Bypass: Chunks mit auffaellig vielen Hohlraeumen in der Tiefe (y -60 bis -9)

Tasten (in den Minecraft-Steuerungen aenderbar):
  B = Player Bypass an/aus,  N = Air Bypass an/aus,  O = alles loeschen
  V = Freecam (WASD, Leertaste hoch, Shift runter; dein Spieler steht still)
  G = Slow Swing an/aus (Schwung-Animation langsamer, nur Optik)

Einstellungen: config/bypass_mod.properties (nach dem ersten Start)
  topY / bottomY  Hoehe der Saeule (Standard 80 bis -8)
  airFrom / airTo  Bereich, in dem nach Luft gesucht wird
  airMin / airMax  wie viele Luftbloecke ein Chunk haben muss (zu viel = natuerliche Hoehle)
  maxMarks  maximal angezeigte Air-Chunks
  fill / fillAlpha  gefuellte, halbtransparente Chunk-Flaeche an/aus und Deckkraft;  playerColor / airColor  Farben als Hex (z.B. FF3B3B)
  strict  true = keine Fake-Basen: Air-Chunks muessen Baubloecke enthalten (proofMin) und nur echte Spieler aus der Spielerliste zaehlen
  freecamSpeed  Freecam-Tempo,  swingFactor  wie viel langsamer der Schwung ist (1 bis 6)

Hinweis: Es werden nur Daten genutzt, die der Server dem Client schickt. Blendet der Server den Untergrund aus,
findet der Air Bypass dort nichts.

Bauen: gradlew build  (oder GitHub Actions: Dateien ins Repository-Hauptverzeichnis hochladen)
