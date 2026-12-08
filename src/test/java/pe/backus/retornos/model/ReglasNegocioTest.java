package pe.backus.retornos.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de caja blanca sobre las reglas del dominio. */
class ReglasNegocioTest {

    private Existencia existencia(int saldo) {
        Existencia e = new Existencia();
        e.setSaldoDisponible(saldo); e.setUmbralCritico(500); e.setUmbralPreventivo(1000);
        return e;
    }

    @Test void semaforoRojoBajoCritico()      { assertEquals(Semaforo.ROJO, existencia(450).evaluarSemaforo()); }
    @Test void semaforoAmarilloEnCritico()    { assertEquals(Semaforo.AMARILLO, existencia(500).evaluarSemaforo()); }
    @Test void semaforoVerdeEnPreventivo()    { assertEquals(Semaforo.VERDE, existencia(1000).evaluarSemaforo()); }

    @Test void umbrales() {
        assertTrue(Existencia.umbralesValidos(0, 1));
        assertFalse(Existencia.umbralesValidos(800, 800));
        assertFalse(Existencia.umbralesValidos(-1, 10));
    }

    private Recepcion recepcion(int decl, int util, int danada, String obs) {
        Recepcion r = new Recepcion();
        r.setNumeroGuia("G-001"); r.setPlacaCamion("ABC-123");
        r.setCantidadDeclarada(decl); r.setCantidadUtil(util); r.setCantidadDanada(danada); r.setObservacion(obs);
        return r;
    }

    @Test void recepcionCuadradaEsValida()          { assertNull(recepcion(100, 95, 5, null).validar()); }
    @Test void diferenciaSinObservacionSeRechaza()  { assertNotNull(recepcion(100, 90, 5, "").validar()); }
    @Test void diferenciaConObservacionEsValida()   { assertNull(recepcion(100, 90, 5, "Faltaron 5 cajas").validar()); }
    @Test void cantidadNegativaSeRechaza()          { assertNotNull(recepcion(100, -1, 0, null).validar()); }

    @Test void despachoConCantidadCeroSeRechaza() {
        Despacho d = new Despacho(); d.setDestino("Planta Ate"); d.setCantidadSalida(0);
        assertNotNull(d.validar());
    }
}
