# PBL1 · S3.2 · Clientes de la tienda del campus

Repo base del taller **"Clase con operaciones"** (semana 3, sesión 2) de *Arquitectura e
Ingeniería de Software para Sistemas Transaccionales (PBL)*, Universidad Icesi. La guía del
taller está en DocuPBL, en la pestaña **Taller** de la sesión.

## Qué trae

- `sql/tienda.sql`: el esquema y los datos de la tienda del campus (`cliente`, `producto` y
  `pedido`).
- `AdminClientes.java`: el programa que vas a reemplazar. Funciona con pocos clientes y se cae
  al importar 300.
- `DataAccessException.java`: la excepción con la que tus clases reportan las fallas de datos.
- Para el reto: `Reportes.java`, con fugas a propósito, y en `src/test` las pruebas
  `FugasTest` y `ContadorDeConexiones`. `FugasTest` falla al principio: arreglarla es el reto.

Lo demás lo escribes tú siguiendo el paso a paso: `Cliente`, `ClienteCrud`, `AdminMain` y
`ClienteCrudTest`.

## Lo que necesitas

- Java 21 y Maven.
- PostgreSQL 17 en `localhost:5432`, con Docker o instalado.
- VS Code con la extensión [Database Client](https://marketplace.visualstudio.com/items?itemName=cweijan.vscode-database-client2) (no hace falta *Database Client JDBC*), u otro cliente de
  PostgreSQL.

## Preparar la base

El programa se conecta a `localhost:5432` con el usuario `pbl` (clave `pbl`) y usa dos bases:
`tienda` y `tienda_test`. Da igual si PostgreSQL corre en Docker o está instalado.

**1. Un PostgreSQL en el puerto 5432.** Con Docker (recomendado), un solo comando:

```bash
docker run --name pbl-tienda -e POSTGRES_USER=pbl -e POSTGRES_PASSWORD=pbl -p 5432:5432 -d postgres:17
```

Otro día se arranca con `docker start pbl-tienda`. Si prefieres PostgreSQL instalado, usa ese
servidor en el puerto 5432; su administrador es `postgres`.

**2. Crear las bases.** En VS Code, panel **Database** de la extensión, pulsa **+**, elige
**PostgreSQL** y conéctate a `localhost:5432`, base `postgres`, como administrador (`pbl`/`pbl` con
Docker, `postgres` si lo instalaste). Pulsa **Open Query** y ejecuta las sentencias una por una
(cursor en la línea y Ctrl+Enter, Cmd+Enter en macOS): `CREATE DATABASE` no puede ir junto con
otras sentencias en una transacción.

```sql
-- Solo si instalaste PostgreSQL. Con Docker no la ejecutes: pbl ya existe.
CREATE USER pbl WITH PASSWORD 'pbl';

CREATE DATABASE tienda OWNER pbl;
CREATE DATABASE tienda_test OWNER pbl;
```

Si ya preparaste estas bases en una sesión anterior, sáltate este paso.

**3. Cargar los datos.** Crea una conexión como `pbl` a `tienda`, pulsa **Open Query**, pega el
contenido de `sql/tienda.sql` y ejecútalo todo con Ctrl+Shift+Enter (Cmd+Shift+Enter en macOS);
repite con una conexión a `tienda_test`. Es el mismo script de abajo. Para volver a los datos
iniciales, ejecútalo otra vez: borra las tablas y las crea de nuevo.

<details>
<summary><code>sql/tienda.sql</code></summary>

```sql
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS cliente;

CREATE TABLE cliente (
    documento VARCHAR(20)  PRIMARY KEY,
    nombre    VARCHAR(80)  NOT NULL,
    email     VARCHAR(120)
);

CREATE TABLE producto (
    id     BIGINT        PRIMARY KEY,
    nombre VARCHAR(80)   NOT NULL,
    precio NUMERIC(10,2) NOT NULL CHECK (precio >= 0),
    stock  INT           NOT NULL CHECK (stock >= 0)
);

CREATE TABLE pedido (
    id                BIGSERIAL   PRIMARY KEY,
    producto_id       BIGINT      NOT NULL REFERENCES producto(id),
    cliente_documento VARCHAR(20) NOT NULL REFERENCES cliente(documento),
    cantidad          INT         NOT NULL CHECK (cantidad > 0),
    creado            TIMESTAMP   NOT NULL DEFAULT now()
);

INSERT INTO cliente (documento, nombre, email) VALUES
    ('1001', 'Ana',   'ana@correo.icesi.edu.co'),
    ('2002', 'Luis',  'luis@correo.icesi.edu.co'),
    ('3003', 'Sofía', 'sofia@correo.icesi.edu.co');

INSERT INTO producto (id, nombre, precio, stock) VALUES
    (1, 'Cuaderno argollado',           12000,  40),
    (2, 'Bolígrafo',                     2500, 100),
    (3, 'Termo de acero',               38000,  12),
    (4, 'Buso con capota',              89000,   8),
    (5, 'Gorra',                        25000,  15),
    (6, 'Libreta de dibujo',            18000,   0),
    (7, 'Camiseta edición aniversario', 45000,   5);

-- Luis ya compró 2 camisetas de la edición aniversario
INSERT INTO pedido (producto_id, cliente_documento, cantidad) VALUES
    (7, '2002', 2);
```

</details>

## Correr

```bash
mvn -q compile exec:java -Dexec.mainClass=co.edu.icesi.pbl.tienda.AdminClientes
mvn -q test -Dtest=FugasTest
```

En PowerShell, pon el parámetro entre comillas:
`mvn -q compile exec:java "-Dexec.mainClass=co.edu.icesi.pbl.tienda.AdminClientes"`.
