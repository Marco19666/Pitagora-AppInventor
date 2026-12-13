package com.pitagora.appinventor;

import android.webkit.WebView;
import android.view.View;
import com.google.appinventor.components.annotations.DesignerComponent;
import com.google.appinventor.components.annotations.SimpleEvent;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleObject;
import com.google.appinventor.components.common.ComponentCategory;
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;
import com.google.appinventor.components.runtime.WebViewer;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

@DesignerComponent(
    version = 2,
    description = "Estensione non visibile per il teorema di Pitagora. Visualizza automaticamente il triangolo in un WebViewer di App Inventor.",
    category = ComponentCategory.EXTENSION,
    nonVisible = true
)
@SimpleObject(external = true)
public class Pitagora extends AndroidNonvisibleComponent {
  private final Calculator calculator = new Calculator();
  private boolean configured = false;
  private String mode = "";
  private WebView webView;

  public Pitagora(ComponentContainer container) {
    super(container.$form());
  }

  @SimpleFunction(description = "Collega il componente WebViewer in cui visualizzare il triangolo e i risultati.")
  public void ImpostaWebViewer(WebViewer viewer) {
    if (viewer == null) {
      webView = null;
      QuandoErrore("WEBVIEWER_NON_VALIDO", "Il componente WebViewer non è valido.");
      return;
    }
    View view = viewer.getView();
    if (!(view instanceof WebView)) {
      webView = null;
      QuandoErrore("WEBVIEWER_NON_VALIDO", "Il componente indicato non è un WebViewer compatibile.");
      return;
    }
    webView = (WebView) view;
    aggiornaWebViewer();
  }

  @SimpleFunction(description = "Imposta i due cateti. Richiamare Calcola per ottenere ipotenusa, area e aggiornare il disegno.")
  public void ImpostaCateti(double a, double b) {
    configured = false;
    mode = "cateti";
    if (!isPositiveFinite(a) || !isPositiveFinite(b)) {
      QuandoErrore("MISURA_NON_VALIDA", "I due cateti devono essere numeri positivi.");
      return;
    }
    calculator.setCatheti(a, b);
    configured = true;
  }

  @SimpleFunction(description = "Imposta un cateto e l'ipotenusa. Il secondo cateto viene calcolato.")
  public void ImpostaCatetoIpotenusa(double a, double c) {
    configured = false;
    mode = "cateto_ipotenusa";
    if (!isPositiveFinite(a) || !isPositiveFinite(c)) {
      QuandoErrore("MISURA_NON_VALIDA", "Il cateto e l'ipotenusa devono essere numeri positivi.");
      return;
    }
    if (c <= a) {
      QuandoErrore("IPOTENUSA_NON_VALIDA", "L'ipotenusa deve essere maggiore del cateto conosciuto.");
      return;
    }
    calculator.setCathetusAndHypotenuse(a, c);
    configured = true;
  }

  @SimpleFunction(description = "Esegue il calcolo e aggiorna automaticamente il WebViewer collegato.")
  public void Calcola() {
    if (!configured) {
      QuandoErrore("DATI_MANCANTI", "Imposta prima le misure con uno dei blocchi disponibili.");
      return;
    }
    try {
      calculator.calculate(mode);
      aggiornaWebViewer();
      QuandoCalcoloCompletato();
    } catch (IllegalArgumentException ex) {
      QuandoErrore("CALCOLO_NON_VALIDO", ex.getMessage());
    }
  }

  @SimpleFunction(description = "Restituisce il cateto A.")
  public double OttieniCatetoA() { return calculator.getA(); }

  @SimpleFunction(description = "Restituisce il cateto B.")
  public double OttieniCatetoB() { return calculator.getB(); }

  @SimpleFunction(description = "Restituisce l'ipotenusa.")
  public double OttieniIpotenusa() { return calculator.getC(); }

  @SimpleFunction(description = "Restituisce l'area del triangolo rettangolo.")
  public double OttieniArea() { return calculator.getArea(); }

  @SimpleFunction(description = "Azzera misure e risultati e aggiorna il WebViewer.")
  public void Azzera() {
    calculator.reset();
    configured = false;
    mode = "";
    aggiornaWebViewer();
  }

  private void aggiornaWebViewer() {
    if (webView == null) {
      return;
    }
    final String html = generaHTML();
    form.runOnUiThread(new Runnable() {
      @Override
      public void run() {
        if (webView != null) {
          webView.loadDataWithBaseURL("http://localhost/", html, "text/html", "UTF-8", null);
        }
      }
    });
  }

  private String generaHTML() {
    if (!calculator.hasResult()) {
      return "<!doctype html><html><head><meta name='viewport' content='width=device-width, initial-scale=1'></head>"
          + "<body style='font-family:Arial;text-align:center;padding:24px;background:#f4f6fa;color:#172033'>"
          + "<h2>Teorema di Pitagora</h2><p>Imposta le misure e richiama Calcola.</p></body></html>";
    }

    DecimalFormat df = new DecimalFormat("0.##", new DecimalFormatSymbols(Locale.US));
    double a = calculator.getA();
    double b = calculator.getB();
    double c = calculator.getC();
    double scale = Math.max(a, b);
    double base = 220.0 * b / scale;
    double height = 150.0 * a / scale;

    StringBuilder html = new StringBuilder();
    html.append("<!doctype html><html><head><meta name='viewport' content='width=device-width, initial-scale=1'>");
    html.append("<style>body{font-family:Arial,sans-serif;margin:0;padding:16px;background:#f4f6fa;color:#172033;text-align:center}");
    html.append(".card{max-width:520px;margin:auto;background:#fff;border-radius:18px;padding:16px;box-shadow:0 3px 14px #0001}");
    html.append("svg{width:100%;height:auto;max-height:270px}.area{font-size:24px;font-weight:bold;color:#16834a;margin:8px}");
    html.append(".muted{color:#64748b;font-size:14px}</style></head><body><div class='card'>");
    html.append("<h2>Teorema di Pitagora</h2><svg viewBox='0 0 320 210' role='img' aria-label='Triangolo rettangolo'>");
    html.append("<path d='M48 174 L48 ").append(174.0 - height).append(" L").append(48.0 + base).append(" 174 Z' fill='#2785d8' fill-opacity='.14' stroke='#2785d8' stroke-width='3'/>");
    html.append("<path d='M48 158 h16 v16' fill='none' stroke='#172033' stroke-width='1.5'/>");
    html.append("<text x='12' y='").append(174.0 - height / 2).append("' font-size='13' fill='#172033'>A=").append(df.format(a)).append("</text>");
    html.append("<text x='").append(48.0 + base / 2 - 15).append("' y='196' font-size='13' fill='#172033'>B=").append(df.format(b)).append("</text>");
    html.append("<text x='").append(48.0 + base / 2 + 8).append("' y='").append(174.0 - height / 2 - 8).append("' font-size='13' fill='#2785d8'>C=").append(df.format(c)).append("</text>");
    html.append("</svg><div class='area'>Area: ").append(df.format(calculator.getArea())).append("</div>");
    html.append("<div class='muted'>Ipotenusa: ").append(df.format(c)).append("</div>");
    html.append("</div></body></html>");
    return html.toString();
  }

  @SimpleEvent(description = "Si verifica quando il calcolo è completato.")
  public void QuandoCalcoloCompletato() {
    EventDispatcher.dispatchEvent(this, "QuandoCalcoloCompletato");
  }

  @SimpleEvent(description = "Si verifica quando le misure non sono valide o il calcolo non può essere eseguito.")
  public void QuandoErrore(String codice, String messaggio) {
    EventDispatcher.dispatchEvent(this, "QuandoErrore", codice, messaggio);
  }

  private boolean isPositiveFinite(double value) {
    return value > 0.0 && !Double.isNaN(value) && !Double.isInfinite(value);
  }
}
