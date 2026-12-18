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
- PostgreSQL 17, con Docker o instalado.

## Preparar la base

Con Docker:

```bash
docker run --name pbl-tienda -e POSTGRES_USER=pbl -e POSTGRES_PASSWORD=pbl -e POSTGRES_DB=tienda -p 5432:5432 -d postgres:17
docker exec pbl-tienda createdb -U pbl tienda_test
docker exec -i pbl-tienda psql -U pbl -d tienda < sql/tienda.sql
docker exec -i pbl-tienda psql -U pbl -d tienda_test < sql/tienda.sql
```

Con PostgreSQL instalado:

```bash
psql -U postgres -c "CREATE USER pbl WITH PASSWORD 'pbl'"
psql -U postgres -c "CREATE DATABASE tienda OWNER pbl"
psql -U postgres -c "CREATE DATABASE tienda_test OWNER pbl"
psql -U pbl -h localhost -d tienda -f sql/tienda.sql
psql -U pbl -h localhost -d tienda_test -f sql/tienda.sql
```

Para volver a los datos iniciales, ejecuta otra vez `sql/tienda.sql` sobre `tienda`.

## Correr

```bash
mvn -q compile exec:java -Dexec.mainClass=co.edu.icesi.pbl.tienda.AdminClientes
mvn -q test -Dtest=FugasTest
```

En PowerShell, pon el parámetro entre comillas:
`mvn -q compile exec:java "-Dexec.mainClass=co.edu.icesi.pbl.tienda.AdminClientes"`.
