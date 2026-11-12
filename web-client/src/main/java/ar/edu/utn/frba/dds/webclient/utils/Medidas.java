package ar.edu.utn.frba.dds.webclient.utils;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component("medidas")
public class Medidas {

  public String numero(Double valor) {
    return formatear(valor);
  }

  public static String formatear(Double valor) {
    if (valor == null) {
      return null;
    }
    DecimalFormat formato = new DecimalFormat("#,##0.##",
        DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR")));
    formato.setRoundingMode(RoundingMode.HALF_UP);
    return formato.format(valor);
  }
}
