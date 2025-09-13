package implementaciones;
import java.util.function.DoubleUnaryOperator;


public class Tabula {
    
    public static String tabula(DoubleUnaryOperator f, double xi, double xf, double incx) {
        StringBuilder sb = new StringBuilder();
        double x = xi;
        double ymax = Double.NEGATIVE_INFINITY;
        double ymin = Double.POSITIVE_INFINITY;
        double xmax = xi, xmin = xi;
        
        sb.append(String.format("%-12s %-12s\n", "x", "y"));
        sb.append("-------------------------\n");
        
        while (x <= xf + 1e-9) { // tolerancia para decimales
            double y = f.applyAsDouble(x);
            sb.append(String.format("%-12.6f %-12.6f\n", x, y));
            
            if (y > ymax) {
                ymax = y;
                xmax = x;
            }
            if (y < ymin) {
                ymin = y;
                xmin = x;
            }
            x += incx;
        }
        
        sb.append("\nMáximo en (").append(String.format("%.6f", xmax))
          .append(", ").append(String.format("%.6f", ymax)).append(")\n");
        sb.append("Mínimo en (").append(String.format("%.6f", xmin))
          .append(", ").append(String.format("%.6f", ymin)).append(")\n");
        
        return sb.toString();
    }
    
}
