# Pitagora – estensione per MIT App Inventor

Estensione Java **non visibile** per il teorema di Pitagora. Calcola i lati e l'area e visualizza automaticamente un disegno HTML/SVG nel componente WebViewer standard di App Inventor.

## Blocchi

- `ImpostaWebViewer(WebViewer)`: collega il WebViewer già inserito nella schermata.
- `ImpostaCateti(a, b)`: imposta i due cateti.
- `ImpostaCatetoIpotenusa(a, c)`: imposta un cateto e l'ipotenusa.
- `Calcola()`: calcola i valori e aggiorna automaticamente il WebViewer collegato; genera anche `QuandoCalcoloCompletato`.
- `OttieniCatetoA()`, `OttieniCatetoB()`, `OttieniIpotenusa()`, `OttieniArea()`: restituiscono i risultati.
- `Azzera()`: cancella i valori e aggiorna il WebViewer.
- Evento `QuandoErrore(codice, messaggio)`: segnala dati non validi.

## Utilizzo in App Inventor

1. Inserire un componente **WebViewer** nella schermata.
2. Chiamare una volta `Pitagora1.ImpostaWebViewer(WebViewer1)` (ad esempio in `Screen.Initialize`).
3. Chiamare `Pitagora1.ImpostaCateti(3, 4)`.
4. Chiamare `Pitagora1.Calcola()`.

Il triangolo e i risultati appariranno direttamente nel WebViewer. Non serve alcun blocco `LoadHtml`, né generare URL o file HTML nei blocchi: l'estensione usa il metodo nativo `loadDataWithBaseURL` della WebView Android interna al componente WebViewer.

## Esempi

- `ImpostaCateti(3, 4)` seguito da `Calcola()`: ipotenusa 5, area 6.
- `ImpostaCatetoIpotenusa(3, 5)` seguito da `Calcola()`: cateto B 4, area 6.

## Compilazione

GitHub Actions clona il template ufficiale MIT `mit-cml/extension-template`, copia i sorgenti Java ed esegue `ant extensions`. Il file AIX viene caricato come artifact `Pitagora-AIX` nella run del workflow.
