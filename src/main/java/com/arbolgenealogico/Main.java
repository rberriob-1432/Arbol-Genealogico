package com.arbolgenealogico;

import com.arbolgenealogico.service.DatosEjemplo;
import com.arbolgenealogico.ui.MenuConsola;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Datos de demostración ficticios cargados: 18 integrantes.");
        new MenuConsola(DatosEjemplo.crear(), new Scanner(System.in)).ejecutar();
    }
}
