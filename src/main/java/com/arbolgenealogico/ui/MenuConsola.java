package com.arbolgenealogico.ui;

import com.arbolgenealogico.model.IntegranteFamilia;
import com.arbolgenealogico.model.Vinculo;
import com.arbolgenealogico.model.TipoVinculo;
import com.arbolgenealogico.service.SistemaGenealogico;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class MenuConsola {
    private final SistemaGenealogico system;
    private final Scanner in;
    public MenuConsola(SistemaGenealogico system, Scanner in) { this.system=system; this.in=in; }
    public void ejecutar() {
        System.out.println("\n=== ÁRBOL GENEALÓGICO | SISTEMA FAMILIAR ===");
        boolean running=true;
        while(running) {
            mostrarMenu(); int option=leerEntero("Seleccione una opción: ");
            try {
                switch(option) {
                    case 1 -> agregarIntegrante(); case 2 -> System.out.print(system.getArbol().representar());
                    case 3 -> buscarIntegrante(); case 4 -> recorridosArbol(); case 5 -> metricasArbol();
                    case 6 -> actualizarIntegrante(); case 7 -> eliminarIntegrante(); case 8 -> agregarVinculo();
                    case 9 -> eliminarVinculo(); case 10 -> mostrarVinculos(); case 11 -> recorridosGrafo();
                    case 12 -> caminoMasCorto(); case 13 -> metricasGrafo(); case 0 -> running=false;
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException ex) { System.out.println("Operación no realizada: " + ex.getMessage()); }
            if(running) System.out.println();
        }
        System.out.println("Sistema finalizado.");
    }
    private void mostrarMenu() {
        System.out.println("\n1. Registrar integrante y ubicarlo en la línea familiar\n2. Visualizar árbol genealógico\n3. Buscar integrante\n4. Recorrer generaciones (profundidad / niveles)\n5. Consultar padre, hijos, nivel y altura\n6. Modificar datos de un integrante\n7. Eliminar integrante (solo si no tiene descendientes)\n8. Registrar vínculo familiar adicional\n9. Eliminar vínculo familiar\n10. Consultar vínculos de un integrante\n11. Explorar red familiar (BFS / DFS)\n12. Encontrar cadena de vínculos más corta\n13. Consultar conexiones y grado\n0. Salir");
    }
    private void agregarIntegrante() {
        String id=leer("ID nuevo: "), name=leer("Nombre completo: "); int year=leerEntero("Año de nacimiento: ");
        String parent=leer("ID del progenitor de la línea principal: ");
        system.agregarIntegrante(new IntegranteFamilia(id,name,year),parent); System.out.println("Integrante registrado en el árbol y en la red.");
    }
    private void buscarIntegrante() { IntegranteFamilia m=system.getArbol().buscar(leer("ID del integrante: ")); System.out.println(m==null?"No encontrado.":m); }
    private void recorridosArbol() {
        System.out.println("Profundidad (preorden): " + system.getArbol().recorridoProfundidad().stream().map(IntegranteFamilia::getId).collect(Collectors.joining(" -> ")));
        System.out.println("Por niveles: " + system.getArbol().recorridoAnchura().stream().map(IntegranteFamilia::getId).collect(Collectors.joining(" -> ")));
    }
    private void metricasArbol() {
        String id=leer("ID del integrante: "); IntegranteFamilia p=system.getArbol().padreDe(id);
        System.out.println("Padre de línea: " + (p==null?"Sin padre (raíz)":p));
        System.out.println("Hijos: " + system.getArbol().hijosDe(id));
        System.out.println("Nivel: " + system.getArbol().nivelDe(id)); System.out.println("Altura del subárbol: " + system.getArbol().alturaDe(id));
        System.out.println("Altura total del árbol: " + system.getArbol().altura());
    }
    private void actualizarIntegrante() { String id=leer("ID: "), name=leer("Nuevo nombre: "); int year=leerEntero("Nuevo año de nacimiento: "); system.actualizarIntegrante(id,name,year); System.out.println("Datos actualizados."); }
    private void eliminarIntegrante() { system.eliminarIntegrante(leer("ID del integrante a eliminar: ")); System.out.println("Integrante y sus vínculos adicionales eliminados."); }
    private void agregarVinculo() {
        String a=leer("ID del primer integrante: "), b=leer("ID del segundo integrante: ");
        TipoVinculo[] types=TipoVinculo.values(); for(int i=0;i<types.length;i++) System.out.println((i+1)+". "+types[i].getEtiqueta());
        int choice=leerEntero("Tipo de vínculo: "); if(choice<1||choice>types.length) throw new IllegalArgumentException("Tipo de vínculo inválido.");
        system.agregarVinculo(a,b,types[choice-1]); System.out.println("Vínculo creado en ambos sentidos.");
    }
    private void eliminarVinculo() { system.eliminarVinculo(leer("Primer ID: "),leer("Segundo ID: ")); System.out.println("Vínculo eliminado."); }
    private void mostrarVinculos() { String id=leer("ID: "); List<Vinculo> rs=system.vinculosDe(id); if(rs.isEmpty()) System.out.println("Sin vínculos adicionales."); else rs.forEach(r->System.out.println(r.idIntegrante()+" | "+r.type())); }
    private void recorridosGrafo() { String id=leer("ID inicial: "); System.out.println("BFS: "+system.getGrafo().recorridoAnchura(id)); System.out.println("DFS: "+system.getGrafo().recorridoProfundidad(id)); }
    private void caminoMasCorto() {
        String a=leer("ID de origen: "), b=leer("ID de destino: "); List<String> path=system.getGrafo().caminoMasCorto(a,b);
        System.out.println(path.isEmpty()?"No existe una cadena de vínculos entre esos integrantes.":"Camino mínimo ("+(path.size()-1)+" conexiones): "+String.join(" -> ",path));
    }
    private void metricasGrafo() { String id=leer("ID: "); System.out.println("Vínculos directos: "+system.getGrafo().adyacentes(id)); System.out.println("Grado: "+system.getGrafo().grado(id)); System.out.println("Vértices: "+system.getGrafo().cantidadVertices()+" | Conexiones: "+system.getGrafo().cantidadAristas()); }
    private String leer(String prompt) { System.out.print(prompt); return in.nextLine().trim(); }
    private int leerEntero(String prompt) { while(true) { String value=leer(prompt); try{return Integer.parseInt(value);}catch(NumberFormatException ex){System.out.println("Ingrese un número entero.");} } }
}
