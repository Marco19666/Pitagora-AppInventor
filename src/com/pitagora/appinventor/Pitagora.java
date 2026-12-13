package com.pitagora.appinventor;

import com.google.appinventor.components.annotations.DesignerComponent;
import com.google.appinventor.components.annotations.SimpleEvent;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleObject;
import com.google.appinventor.components.common.ComponentCategory;
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

@DesignerComponent(
    version = 1,
    description = "Calcoli del teorema di Pitagora e generazione HTML per WebViewer.",
    category = ComponentCategory.EXTENSION,
    nonVisible = true
)
@SimpleObject(external = true)
public class Pitagora extends AndroidNonvisibleComponent {
  private final Calculator calculator = new Calculator();
  private boolean configured = false;
  private String mode = "";

  public Pitagora(ComponentContainer container) {
    super(container.$form());
  }

  @SimpleFunction(description = "Imposta i due cateti. Usa poi Calcola per ottenere ipotenusa e area.")
  public void ImpostaCateti(double a, double b) {
    configured = false;
    mode = "cateti";
    if (!isPositiveFinite(a) || !isPositiveFinite(b)) {
      Errore("MISURA_NON_VALIDA", "I due cateti devono essere numeri positivi.");
      return;
    }
    calculator.setCatheti(a, b);
    configured = true;
  }

  @SimpleFunction(description = "Imposta un cateto e l'ipotenusa. Il cateto mancante viene calcolato.")
  public void ImpostaCatetoIpotenusa(double a, double c) {
    configured = false;
    mode = "cateto_ipotenusa";
    if (!isPositiveFinite(a) || !isPositiveFinite(c)) {
      Errore("MISURA_NON_VALIDA", "Il cateto e l'ipotenusa devono essere numeri positivi.");
      return;
    }
    if (c <= a) {
      Errore("IPOTENUSA_NON_VALIDA", "L'ipotenusa deve essere maggiore del cateto conosciuto.");
      return;
    }
    calculator.setCathetusAndHypotenuse(a, c);
    configured = true;
  }

  @SimpleFunction(description = "Esegue il calcolo e genera l'evento QuandoCalcoloCompletato.")
  public void Calcola() {
    if (!configured) {
      Errore("DATI_MANCANTI", "Imposta prima le misure con uno dei blocchi disponibili.");
      return;
    }
    try {
      calculator.calculate(mode);
      QuandoCalcoloCompletato();
    } catch (IllegalArgumentException ex) {
      Errore("CALCOLO_NON_VALIDO", ex.getMessage());
    }
  }

  @SimpleFunction(description = "Restituisce il valore del cateto A.")
  public double OttieniCatetoA() {
    return calculator.getA();
  }

  @SimpleFunction(description = "Restituisce il valore del cateto B.")
  public double OttieniCatetoB() {
    return calculator.getB();
  }

  @SimpleFunction(description = "Restituisce il valore dell'ipotenusa.")
  public double OttieniIpotenusa() {
    return calculator.getC();
  }

  @SimpleFunction(description = "Restituisce l'area del triangolo rettangolo.")
  public double OttieniArea() {
    return calculator.getArea();
  }

  @SimpleFunction(description = "Azzera misure e risultati.")
  public void Azzera() {
    calculator.reset();
    configured = false;
    mode = "";
  }

  @SimpleFunction(description = "Restituisce una pagina HTML con il triangolo e i risultati, da passare a WebViewer.LoadHtml.")
  public String GeneraHTML() {
    if (!calculator.hasResult()) {
      return "<html><body style='font-family:sans-serif;text-align:center;padding:24px'>"
          + "<h2>Teorema di Pitagora</h2><p>Imposta le misure e richiama Calcola.</p></body></html>";
    }
    DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
    DecimalFormat df = new DecimalFormat("0.##", symbols);
    double a = calculator.getA();
    double b = calculator.getB();
    double c = calculator.getC();
    double max = Math.max(a, b);
    double base = 220.0 * b / max;
    double height = 150.0 * a / max;
    String labelA = df.format(a);
    String labelB = df.format(b);
    String labelC = df.format(c);
    String area = df.format(calculator.getArea());

    StringBuilder html = new StringBuilder();
    html.append("<!doctype html><html><head><meta name='viewport' content='width=device-width, initial-scale=1'>");
    html.append("<style>body{font-family:Arial,sans-serif;margin:0;padding:16px;background:#f5f7fb;color:#172033;text-align:center}");
    html.append(".card{max-width:520px;margin:auto;background:white;border-radius:18px;padding:16px;box-shadow:0 3px 14px #0001}");
    html.append("svg{width:100%;height:auto;max-height:270px}.result{font-size:24px;font-weight:bold;color:#16834a;margin:8px}");
    html.append(".muted{color:#64748b;font-size:14px}</style></head><body><div class='card'>");
    html.append("<h2>Teorema di Pitagora</h2><svg viewBox='0 0 320 210' role='img' aria-label='Triangolo rettangolo'>");
    html.append("<path d='M48 174 L48 ").append(174.0 - height).append(" L").append(48.0 + base).append(" 174 Z' fill='#2785d8' fill-opacity='.14' stroke='#2785d8' stroke-width='3'/>");
    html.append("<path d='M48 ").append(158.0).append(" h16 v16' fill='none' stroke='#172033' stroke-width='1.5'/>");
    html.append("<text x='14' y='").append(174.0 - height / 2).append("' font-size='13' fill='#172033'>A=").append(labelA).append("</text>");
    html.append("<text x='").append(48.0 + base / 2 - 15).append("' y='196' font-size='13' fill='#172033'>B=").append(labelB).append("</text>");
    html.append("<text x='").append(48.0 + base / 2 + 8).append("' y='").append(174.0 - height / 2 - 8).append("' font-size='13' fill='#2785d8'>C=").append(labelC).append("</text>");
    html.append("</svg><div class='result'>Area: ").append(area).append("</div>");
    html.append("<div class='muted'>Ipotenusa: ").append(labelC).append("</div>");
    html.append("</div></body></html>");
    return html.toString();
  }

  @SimpleEvent(description = "Si verifica quando il calcolo è completato.")
  public void QuandoCalcoloCompletato() {
    EventDispatcher.dispatchEvent(this, "QuandoCalcoloCompletato");
  }

  @SimpleEvent(description = "Si verifica quando i dati non sono validi o il calcolo non può essere eseguito.")
  public void Errore(String codice, String messaggio) {
    EventDispatcher.dispatchEvent(this, "Errore", codice, messaggio);
  }

  private boolean isPositiveFinite(double value) {
    return value > 0.0 && !Double.isNaN(value) && !Double.isInfinite(value);
  }
}
