# Un-Rapid-N

Sistema de gestión de pedidos y menú de comida rápida desarrollado como Examen Transversal para la asignatura de Desarrollo Orientado a Objetos (Duoc UC).

## Contexto del Proyecto
Este repositorio contiene la solución completa orientada a objetos, incluyendo los scripts de base de datos, el modelo entidad-relación normalizado y el código fuente en Java.

## Tabla de Contenidos
- [Modelo de Datos (MER)](#modelo-de-datos-mer)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Requisitos](#requisitos)
- [Instalación y Ejecución](#instalación-y-ejecución)
- [Autores](#autores)

## Modelo de Datos (MER)
El diseño de la base de datos normalizado se encuentra documentado en la siguiente imagen:

![Modelo Entidad-Relación](MER_Un_Rapidin.png)

## Estructura del Proyecto
- `src/main/`: Código fuente de la aplicación en Java.
- `scripts/`: Scripts SQL de creación y población de la base de datos.
- `MER_Un_Rapidin.png`: Diagrama del Modelo Entidad-Relación.
- `pom.xml`: Archivo de configuración de dependencias de Maven.

## Requisitos
- **Java JDK** (versión 11 o superior)
- **Apache Maven** para la gestión de dependencias
- **Git** para control de versiones
- Motor de base de datos compatible con los scripts entregados

## Instalación y Ejecución
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/pajaro4993/un-rapid-n.git

mvn clean compile

#### Commit 8: Funcionalidades principales
```bash
cat << 'EOF' >> README.md

## Funcionalidades Principales
- Gestión de categorías y tipos de comida.
- Administración del menú (precios base, ingredientes, extras y tomate).
- Control de estado de los productos y cálculo de pedidos.

## Autores
- **pajaro4993** - Desarrollo principal
- **montaldoignaciobug-droid (Ignacio)** - Colaborador y normalización del MER

---
*Proyecto desarrollado para fines académicos - Examen Transversal Duoc UC.*
