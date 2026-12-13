package com.pitagora.appinventor;

final class Calculator {
  private double a;
  private double b;
  private double c;
  private double area;
  private boolean resultAvailable;

  void setCatheti(double first, double second) {
    a = first;
    b = second;
    resultAvailable = false;
  }

  void setCathetusAndHypotenuse(double knownCathetus, double hypotenuse) {
    a = knownCathetus;
    c = hypotenuse;
    resultAvailable = false;
  }

  void calculate(String mode) {
    if ("cateti".equals(mode)) {
      c = Math.sqrt(a * a + b * b);
    } else if ("cateto_ipotenusa".equals(mode)) {
      double difference = c * c - a * a;
      if (difference <= 0.0) {
        throw new IllegalArgumentException("Le misure non formano un triangolo rettangolo valido.");
      }
      b = Math.sqrt(difference);
    } else {
      throw new IllegalArgumentException("Modalità di calcolo non riconosciuta.");
    }

    area = (a * b) / 2.0;
    if (Double.isNaN(c) || Double.isInfinite(c) ||
        Double.isNaN(area) || Double.isInfinite(area)) {
      resultAvailable = false;
      throw new IllegalArgumentException("Risultato fuori dall'intervallo numerico supportato.");
    }
    resultAvailable = true;
  }

  double getA() { return a; }
  double getB() { return b; }
  double getC() { return c; }
  double getArea() { return area; }
  boolean hasResult() { return resultAvailable; }

  void reset() {
    a = 0.0;
    b = 0.0;
    c = 0.0;
    area = 0.0;
    resultAvailable = false;
  }
}
