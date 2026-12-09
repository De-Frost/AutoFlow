# AutoFlow

**SC-403 Desarrollo de Aplicaciones Web y Patrones** 
/ Universidad Fidélitas 
/ Profesor: Allam Mauricio Fernández Rivera - Grupo 1

## 1. Descripción

AutoFlow reúne en una sola aplicación web las actividades de un taller automotriz: programar reservas, recibir vehículos, registrar diagnósticos, asignar trabajos a los mecánicos, controlar los repuestos y cobrar.

**Problema.** Cuando la información del taller se lleva de forma manual o en herramientas separadas, es difícil controlar cada vehículo y sus trabajos, programar citas sin conflictos de espacio y horario, y saber qué repuestos hay disponibles y cómo deben reflejarse en la factura.

**Solución.** Un sistema que acompaña al vehículo desde su reserva o llegada al taller hasta la factura final, y que da a cada tipo de usuario la información que necesita según sus funciones.

**Cliente potencial.** Talleres pequeños, medianos y centros automotrices que realizan mantenimiento, diagnóstico y reparación de vehículos.

## 2. Integrantes  

**Andrey Fabián Picado Arias**	- @AndreyKdo  
**José Adrián Arroyo Hidalgo**	- @jose-arroyo-dev  
**Sebastián Brenes Alvarado**	- @sbrenes26  
**Erick Eduardo Flores Muñoz**	- @De-Frost  

## 3. Flujo de Trabajo  

1.	La rama main es la versión estable y no se hacen commits directos sobre ella.
2.	Cada tarea se desarrolla en una rama propia, con nombre del modulo
3.	Los commits son pequeños, con mensajes descriptivos, y cada integrante los hace con su propia cuenta.
4.	Al terminar la tarea se abre un pull request hacia main. Mientras otro integrante revisa y aprueba el pull request.
5.	Los conflictos se resuelven en la rama de trabajo y no en main.

## 4. Usuarios de Prueba

- admin / Admin1 (Administrador) Permisos: usuarios, repuestos, gestión de espacios, asignar mecánicos y todo lo del recepcionista y el mecánico  
- recepcion / Recep1 (Recepcionista) Permisos: Clientes, vehículos, reservas, disponibilidad de espacios, recepción, comprobantes, generar órdenes y facturación  
- mecanico1 / Meca1 (Mecánico) Permisos: Diagnósticos, sus órdenes asignadas, estado de la orden y consumo de repuestos  
- mecanico2 / Meca2 (Mecánico) Permisos: Diagnósticos, sus órdenes asignadas, estado de la orden y consumo de repuestos  
- cliente / Cliente1` (Cliente) (Ana Quesada Ramírez) Permisos: Sus vehículos y reservar en línea
  
## 5. Requsitos para ejecucion

### Requisitos

- JDK 21
- Netbeans con Maven
- MySQL 8

### Pasos para desplegar en local

1. Clonar el repositorio
2. Abrir MySQL Workbench y ejecutar completo el script "scriptBD/autoflow.sql"
3. Configurar la clave de MySQL con variables de entorno, desde una terminal de windows: setx DB_PASSWORD "su_clave"
4. Ejecutar el proyecto.
5. Abrir "http://localhost:8080".

### Pasos para desplegar en Nube

1. **Aiven:** crear un servicio MySQL gratuito y ejecutar "scriptBD/autoflow.sql" desde MySQL Workbench (conexión con SSL en "Require"). Aiven usa el modo `ANSI`, así que antes del script se ejecuta: SET SESSION sql_mode = 'ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION,NO_ZERO_DATE,NO_ZERO_IN_DATE,STRICT_ALL_TABLES';
   
2. **Render:** crear un **Web Service** desde este repositorio, rama "main", tipo **Docker**, con las variables:
   - DB_URL = jdbc:mysql://HOST:PUERTO/autoflow?sslMode=REQUIRED
   - DB_USERNAME = usuario de Aiven
   - DB_PASSWORD = contraseña de Aiven

## 6. Funcionalidades

### Roles y Permisos
- El administrador registra y edita usuarios con su rol; no se borran, se desactivan, y siempre queda al menos un administrador activo. Un usuario con rol Cliente se une a un cliente registrado. Cada rol entra solo a sus pantallas, y el menú muestra solo sus opciones.

### Recuperar Contraseña
- Desde el login, con el usuario y el correo registrado, el sistema genera una contraseña temporal (BCrypt) y la envía por correo. Si los datos no coinciden, no se revela si el usuario existe.

### Idiomas
- Todos los textos están en español, inglés y portugués, y se cambian desde el menú.

  
## 7. Documentación por historia

### Espacios y disponibilidad (HU-R01, HU-R02)

El administrador crea, edita y activa o desactiva elevadores y bahías; los códigos no se repiten. La agenda muestra por fecha las franjas de una hora (08:00 a 17:00, hora de Costa Rica) como Disponible, Reservado o No disponible. Desde una franja libre se abre el formulario de reserva con el espacio y la hora ya puestos. Al desactivar un espacio se conservan sus reservas y se bloquean las nuevas.

### Reservas (HU-R03, HU-R04, HU-R05, HU-R06)

Registro de reservas sin choques de horario ni fechas pasadas. Una reserva se puede modificar o cancelar con motivo mientras el vehículo no haya llegado al taller. El listado se filtra por fecha, estado y placa, y se pagina de 10 en 10.

### Reserva en línea del cliente (HU-R07)

El cliente elige su vehículo, fecha, hora y motivo; el sistema le asigna automáticamente el primer espacio libre y muestra la confirmación.

### Recepción de vehículos (HU-R08, HU-R09, HU-R10, HU-R11)

Con reserva, se busca por placa o cliente y se confirma la llegada; sin reserva, se elige el vehículo. En ambos casos se registra el estado inicial (kilometraje, combustible, daños visibles, falla reportada y objetos personales). Cada recepción tiene un comprobante imprimible.

### Clientes y vehículos (HU-R12, HU-R13)

Registro, búsqueda y edición de clientes, con la columna de su cuenta de usuario. Registro de vehículos por cliente; el cliente solo ve sus propios vehículos.

### Diagnóstico, orden de servicio y mecánicos (HU-R14, HU-R15, HU-R16, HU-R17)

El mecánico registra las fallas y los trabajos de cada vehículo recibido. Con el diagnóstico se genera la orden de servicio con sus servicios, cantidades y costos. El administrador asigna un mecánico activo, viendo su carga de trabajo. El mecánico ve solo sus órdenes y cambia su estado: Pendiente, En proceso o Finalizada. Una orden finalizada ya no se modifica.

### Repuestos y consumo (HU-R18, HU-R19)

Inventario de repuestos con código único, búsqueda y control de stock. El consumo de repuestos en una orden descuenta el inventario, guarda el precio en la orden y queda en el historial de movimientos.

### Facturación (HU-R20)

Lista las órdenes finalizadas sin factura y genera la factura con cliente, vehículo, servicios, repuestos y total.


## 8. Referencias y Anexos

- Aplicación desplegada: [Render](https://autoflow-2ope.onrender.com).
- Articulo Científico: [Articulo Cientifico](https://ufidelitas-my.sharepoint.com/:b:/r/personal/eflores80385_ufide_ac_cr/_layouts/15/onedrive.aspx?id=%2Fpersonal%2Feflores80385%5Fufide%5Fac%5Fcr%2FDocuments%2FProyecto%20%2D%20Desarrollo%20de%20Aplicaciones%20Web%20y%20Patrones%2FAvance%203%2FG1%5FSC403%5FVN%5FArticuloCientifico%2Epdf&parent=%2Fpersonal%2Feflores80385%5Fufide%5Fac%5Fcr%2FDocuments%2FProyecto%20%2D%20Desarrollo%20de%20Aplicaciones%20Web%20y%20Patrones%2FAvance%203&share=cQoF%5FPqSqDFvQaKCDQgwCuzXEgUD4LkJxFCrDKwWQO3%5F2i1jig).
- **Foto de fondo del taller:** Autor: Mike van Schoonderwalt. Fuente: [Pexels](https://www.pexels.com/photo/engine-parts-on-shelves-in-car-workshop-5506059/). Licencia: Pexels License (uso libre).
- **Prototipo de diseño:** [Figma del equipo](https://www.figma.com/design/NKskXx922kJ2be6voBBahP/Prototipo-Proyecto?node-id=0-1&p=f&t=VZqwgJYFBfDrvBXg-0).
- **Video Evidencia Avance2:** [Video](https://ufidelitas-my.sharepoint.com/:v:/r/personal/eflores80385_ufide_ac_cr/_layouts/15/stream.aspx?id=%2Fpersonal%2Feflores80385_ufide_ac_cr%2FDocuments%2FProyecto%20-%20Desarrollo%20de%20Aplicaciones%20Web%20y%20Patrones%2FAvance%202%2FEvidencia_Avance2_G1.mp4&nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&share=cQrsa1IIuxRbTI9gC-G6OwNfEgUC9Xup03wI-RCkj0Amgu7KCA).

