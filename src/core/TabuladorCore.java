
package core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

public final class TabuladorCore {
    private TabuladorCore() {}

    // f(x) y g(x)
    public static double fx(double x) { return 4*Math.pow(x,3) - 6*Math.pow(x,2) + 7*x - 2.3; }
    public static double gx(double x) { return x * Math.abs(Math.cos(x)) - 5; }

    // Valida parámetros
    public static void valida(double xi, double xf, double inc) {
        if (inc <= 0 || xi > xf) throw new IllegalArgumentException("inc > 0 y xi ≤ xf");
    }

    // Genera puntos (x,y)
    public static List<double[]> tabular(DoubleUnaryOperator f, double xi, double xf, double inc) {
        valida(xi, xf, inc);
        List<double[]> out = new ArrayList<>();
        for (double x = xi; x <= xf + 1e-12; x += inc) {
            out.add(new double[]{x, f.applyAsDouble(x)});
        }
        return out;
    }

    // Extremos
    public static record Extremos(double xmax, double ymax, double xmin, double ymin) {}

    public static Extremos extremos(DoubleUnaryOperator f, double xi, double xf, double inc) {
        valida(xi, xf, inc);
        double ymin = Double.POSITIVE_INFINITY, ymax = Double.NEGATIVE_INFINITY;
        double xmin = 0, xmax = 0;
        for (double x = xi; x <= xf + 1e-12; x += inc) {
            double y = f.applyAsDouble(x);
            if (y < ymin) { ymin = y; xmin = x; }
            if (y > ymax) { ymax = y; xmax = x; }
        }
        return new Extremos(xmax, ymax, xmin, ymin);
    }
}
