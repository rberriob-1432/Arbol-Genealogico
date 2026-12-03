# Árbol Genealógico

Aplicación de consola desarrollada en Java para administrar integrantes de una familia y explorar sus relaciones mediante estructuras de datos.

## Autor

**Raul B.**

## Descripción

El proyecto combina dos estructuras complementarias:

- **Árbol genealógico:** representa la línea principal de parentesco entre integrantes, desde una raíz y sus descendientes.
- **Grafo familiar:** representa vínculos adicionales entre integrantes, como pareja, hermanos, tío/sobrino, primos, padrino/ahijado y amistad familiar.

El sistema coordina ambas estructuras para mantener los integrantes registrados en el árbol y en la red de relaciones.

## Funcionalidades

Desde el menú interactivo de consola puedes:

1. Registrar integrantes y ubicarlos en la línea familiar.
2. Visualizar el árbol genealógico.
3. Buscar integrantes por identificador.
4. Recorrer el árbol en profundidad (DFS) y por niveles (BFS).
5. Consultar padre, hijos, nivel y altura.
6. Actualizar los datos de un integrante.
7. Eliminar integrantes que no tengan descendientes.
8. Registrar vínculos familiares adicionales.
9. Eliminar vínculos.
10. Consultar los vínculos de un integrante.
11. Explorar la red familiar mediante BFS y DFS.
12. Encontrar la cadena de vínculos más corta entre dos integrantes.
13. Consultar conexiones directas, grado, cantidad de vértices y aristas.

La aplicación inicia con datos ficticios de demostración.

## Tecnologías

- Java 21
- Apache Maven
- JUnit 5

## Estructura del proyecto

```text
src/
├── main/java/com/arbolgenealogico/
│   ├── graph/       # Grafo de vínculos familiares
│   ├── model/       # Integrante, vínculo y tipos de vínculo
│   ├── service/     # Coordinación y operaciones del sistema
│   ├── tree/        # Árbol genealógico y nodos
│   ├── ui/          # Menú interactivo de consola
│   └── Main.java    # Punto de entrada
└── test/java/com/arbolgenealogico/
    ├── graph/
    ├── model/
    ├── service/
    ├── tree/
    └── ui/
```

## Requisitos

- JDK 21 o superior.
- Maven 3.8 o superior.

Verifica las instalaciones:

```bash
java -version
mvn -version
```

## Ejecución

Clona el repositorio:

```bash
git clone https://github.com/rberriob-1432/Arbol-Genealogico.git
cd Arbol-Genealogico
```

Compila y ejecuta las pruebas:

```bash
mvn clean test
```

Inicia la aplicación:

```bash
mvn exec:java
```

También puedes generar el artefacto compilado con:

```bash
mvn clean package
```

## Estructuras y algoritmos

- **Árbol:** permite representar la jerarquía familiar, consultar niveles y alturas, y realizar recorridos DFS y BFS.
- **Grafo no dirigido:** modela vínculos adicionales entre integrantes.
- **BFS sobre el grafo:** se utiliza para encontrar una ruta con el menor número de conexiones entre dos integrantes.

## Licencia

Este proyecto se publica con fines académicos y de aprendizaje.
