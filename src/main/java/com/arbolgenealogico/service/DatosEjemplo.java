
package com.arbolgenealogico.service;

import com.arbolgenealogico.model.IntegranteFamilia;
import com.arbolgenealogico.model.TipoVinculo;

/** Datos ficticios de demostración; los identificadores son estables y los nombres son ilustrativos. */
public final class DatosEjemplo {

    private DatosEjemplo() {
    }

    public static SistemaGenealogico crear() {
        SistemaGenealogico s = new SistemaGenealogico(
                new IntegranteFamilia("F01", "Alberto Rivera", 1932)
        );

        agregar(s, "F02", "Elena Morales", 1935, "F01");
        agregar(s, "F03", "Carlos Rivera", 1958, "F01");
        agregar(s, "F04", "Lucia Rivera", 1961, "F01");
        agregar(s, "F05", "Miguel Rivera", 1964, "F01");
        agregar(s, "F06", "Sofia Torres", 1960, "F03");
        agregar(s, "F07", "Daniel Rivera", 1982, "F03");
        agregar(s, "F08", "Valentina Rivera", 1985, "F03");
        agregar(s, "F09", "Andres Gomez", 1980, "F04");
        agregar(s, "F10", "Camila Gomez", 1987, "F04");
        agregar(s, "F11", "Laura Perez", 1984, "F05");
        agregar(s, "F12", "Mateo Rivera", 2007, "F07");
        agregar(s, "F13", "Isabella Rivera", 2010, "F07");
        agregar(s, "F14", "Samuel Rivera", 2012, "F08");
        agregar(s, "F15", "Juliana Gomez", 2011, "F09");
        agregar(s, "F16", "Nicolas Gomez", 2014, "F09");
        agregar(s, "F17", "Emma Rivera", 2016, "F12");
        agregar(s, "F18", "Gabriel Rivera", 2018, "F12");

        s.agregarVinculo("F03", "F04", TipoVinculo.HERMANOS);
        s.agregarVinculo("F04", "F06", TipoVinculo.TIO_SOBRINO);
        s.agregarVinculo("F03", "F05", TipoVinculo.HERMANOS);
        s.agregarVinculo("F04", "F05", TipoVinculo.HERMANOS);
        s.agregarVinculo("F06", "F07", TipoVinculo.HERMANOS);
        s.agregarVinculo("F06", "F08", TipoVinculo.HERMANOS);
        s.agregarVinculo("F07", "F08", TipoVinculo.HERMANOS);
        s.agregarVinculo("F09", "F10", TipoVinculo.HERMANOS);
        s.agregarVinculo("F12", "F13", TipoVinculo.HERMANOS);
        s.agregarVinculo("F15", "F16", TipoVinculo.HERMANOS);
        s.agregarVinculo("F17", "F18", TipoVinculo.HERMANOS);

        s.agregarVinculo("F07", "F09", TipoVinculo.PRIMOS);
        s.agregarVinculo("F08", "F10", TipoVinculo.PRIMOS);
        s.agregarVinculo("F06", "F09", TipoVinculo.PRIMOS);
        s.agregarVinculo("F11", "F06", TipoVinculo.PRIMOS);
        s.agregarVinculo("F10", "F11", TipoVinculo.PRIMOS);
        s.agregarVinculo("F12", "F14", TipoVinculo.PRIMOS);
        s.agregarVinculo("F08", "F12", TipoVinculo.TIO_SOBRINO);
        s.agregarVinculo("F13", "F14", TipoVinculo.PRIMOS);
        s.agregarVinculo("F13", "F15", TipoVinculo.PRIMOS);
        s.agregarVinculo("F17", "F13", TipoVinculo.TIO_SOBRINO);
        s.agregarVinculo("F18", "F14", TipoVinculo.PRIMOS);
        s.agregarVinculo("F17", "F15", TipoVinculo.AMISTAD_FAMILIAR);

        return s;
    }

    private static void agregar(
            SistemaGenealogico s,
            String id,
            String name,
            int year,
            String parent) {

        s.agregarIntegrante(
                new IntegranteFamilia(id, name, year),
                parent
        );
    }
}
