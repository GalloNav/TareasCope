package core;

import java.util.List;
import java.util.function.DoubleUnaryOperator;
import org.junit.Test;
import static org.junit.Assert.*;

public class TabuladorCoreTest {

    private static final double EPS = 1e-6;

    // ---------- fx ----------
    @Test
    public void testFx_enVariosPuntos() {
        double[][] casos = {
            {-3.0, -185.3},
            {-2.9, -170.616},
            {-2.0,  -72.3},
            { 0.0,   -2.3},
            { 1.0,    2.7}
        };
        for (double[] c : casos) {
            assertEquals("f(" + c[0] + ")", c[1], TabuladorCore.fx(c[0]), EPS);
        }
    }

    // ---------- gx ----------
    @Test
    public void testGx_enVariosPuntos() {
        double[][] casos = {
            {-3.0, -7.969977},
            {-2.5, -7.002859},
            {-2.0, -5.832294},
            { 2.0, -4.167706},
            { 2.5, -2.997141},
            { 3.0, -2.030023}
        };
        for (double[] c : casos) {
            assertEquals("g(" + c[0] + ")", c[1], TabuladorCore.gx(c[0]), EPS);
        }
    }

    // ---------- valida ----------
    @Test
    public void testValida_parametrosCorrectos_noLanza() {
        // no debe lanzar excepción
        TabuladorCore.valida(-3.0, -2.0, 0.1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValida_incrementoInvalido_lanza() {
        TabuladorCore.valida(0.0, 1.0, 0.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValida_rangoInvalido_lanza() {
        TabuladorCore.valida(1.0, 0.0, 0.1);
    }

    // ---------- tabular ----------
    @Test
    public void testTabular_fx_cantidadYBordes() {
        DoubleUnaryOperator f = TabuladorCore::fx;
        List<double[]> pts = TabuladorCore.tabular(f, -3.0, -2.0, 0.1);

        assertEquals("Cantidad de puntos", 11, pts.size());
        assertArrayEquals(new double[]{-3.0, -185.3}, pts.get(0), EPS);
        assertArrayEquals(new double[]{-2.0,  -72.3}, pts.get(pts.size()-1), EPS);
    }

    @Test
    public void testTabular_g_tramoSugerido() {
        DoubleUnaryOperator g = TabuladorCore::gx;
        List<double[]> pts = TabuladorCore.tabular(g, -3.0, -2.0, 0.1);

        assertEquals(11, pts.size());
        assertEquals(-7.969977, pts.get(0)[1], EPS);   // g(-3)
        assertEquals(-5.832294, pts.get(10)[1], EPS);  // g(-2)
    }

    // ---------- extremos ----------
    @Test
    public void testExtremos_fx_enTramoCreciente() {
        var ex = TabuladorCore.extremos(TabuladorCore::fx, -3.0, -2.0, 0.1);
        assertEquals(-2.0,   ex.xmax(), EPS);
        assertEquals(-72.3,  ex.ymax(), EPS);
        assertEquals(-3.0,   ex.xmin(), EPS);
        assertEquals(-185.3, ex.ymin(), EPS);
    }
}
