# Pitagora – estensione per MIT App Inventor

Estensione Java **non visibile** per il teorema di Pitagora. Il componente esegue i calcoli e può generare una pagina HTML/SVG da mostrare in un componente WebViewer già inserito nella schermata dell'app.

## Blocchi

- `ImpostaCateti(a, b)`: imposta i due cateti.
- `ImpostaCatetoIpotenusa(a, c)`: imposta un cateto e l'ipotenusa.
- `Calcola()`: calcola i valori e genera `QuandoCalcoloCompletato`.
- `OttieniCatetoA()`, `OttieniCatetoB()`, `OttieniIpotenusa()`, `OttieniArea()`: restituiscono i risultati.
- `GeneraHTML()`: restituisce HTML/SVG da passare a `WebViewer.LoadHtml`.
- `Azzera()`: cancella i valori.
- Evento `QuandoErrore(codice, messaggio)`: segnala dati non validi.

## Esempi

- `ImpostaCateti(3, 4)` seguito da `Calcola()`: ipotenusa 5, area 6.
- `ImpostaCatetoIpotenusa(3, 5)` seguito da `Calcola()`: cateto B 4, area 6.

## WebViewer

Inserire un componente WebViewer nella schermata. Nell'evento `QuandoCalcoloCompletato`, chiamare `WebViewer.LoadHtml(Pitagora.GeneraHTML())`. La pagina generata contiene il disegno SVG del triangolo e i risultati.

## Compilazione

GitHub Actions clona il template ufficiale MIT `mit-cml/extension-template`, copia i sorgenti Java ed esegue `ant extensions`. Il file AIX viene caricato come artifact `Pitagora-AIX` nella run del workflow.

Questa è la prima implementazione: il workflow e la compilazione vanno verificati nella prima esecuzione prima di considerare il file AIX pronto per l'uso.
