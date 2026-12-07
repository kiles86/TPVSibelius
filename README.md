# TPVSibelius

Aplicacion TPV para TPV Bar Sibelius, desarrollada en Java con interfaz Swing y
base de datos MySQL.

## Requisitos

- Java 25 o superior.
- MySQL 8.0.
- Impresora configurada en Windows para tickets.
- Permisos de escritura para las facturas y los informes PDF/XLSX.

## Ejecucion

La version lista para utilizarse esta en `Copiar en TPV/`.

1. Copia al TPV el JAR y el fichero `Iniciar TPVBar.bat` de esa carpeta.
2. Instala Java 25.
3. Instala MySQL y restaura la base de datos con `database/tpvbar.sql`.
4. Copia `tpvbar.properties.example` junto al `.bat`, renombralo a
   `tpvbar.properties` y completa el usuario y la contraseña.
5. Ejecuta `Iniciar TPVBar.bat`.

El lanzador usa `javaw.exe`, por lo que no mantiene abierta una consola. Los
errores se guardan temporalmente en `TPVBar.log` dentro de la carpeta temporal
de Windows.

Tambien puedes pasar los datos por variables de entorno:

- `DB_HOST`
- `DB_PORT`
- `DB_DATABASE`
- `DB_USER`
- `DB_PASSWORD`

## Base de datos

[database/tpvbar.sql](database/tpvbar.sql) crea la base `tpvbar`, sus tablas,
vistas y procedimientos sin incluir datos reales de clientes o ventas.

Importacion desde MySQL Workbench o linea de comandos:

```bat
mysql -u root -p < database\tpvbar.sql
```

## Compilar

Requiere JDK 25 y Maven:

```bat
set JAVA_HOME=C:\Program Files\Java\jdk-25.0.3
mvn clean package
```

El JAR ejecutable se genera en `target/TPVBar-1.0.jar`.

## Archivos locales

`tpvbar.properties` contiene la configuración de la instalación y está excluido
del repositorio mediante `.gitignore`. No publiques credenciales ni una copia
SQL que contenga datos personales o ventas reales.
