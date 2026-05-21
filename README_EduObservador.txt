README — Sistema EduObservador
Martin Estrada
William Gonzales
Daniel Puertas
==================================
 
Información General
-------------------
Nombre del proyecto : Sistema de Gestión de Convivencia Escolar (EduObservador)
Versión             : 4.0
Lenguaje            : Java 17+
Arquitectura        : MVC con capa de Repository explícita
Persistencia        : En memoria (LinkedHashMap / ArrayList)
Interfaz            : Consola
 
Descripción
-----------
EduObservador digitaliza el "observador del estudiante" de la Institución
Educativa "Mundo Futuro". Permite gestionar la hoja de vida de convivencia
de los estudiantes registrando, consultando y anulando observaciones
académicas y disciplinarias.
 
Funcionalidades principales:
- Registrar observaciones académicas y disciplinarias con severidad (LEVE, GRAVE, GRAVÍSIMA)
- Consultar historial de observaciones filtrado por estudiante
- Anular observaciones con justificación (solo Coordinador)
- Gestionar el catálogo de usuarios (solo Coordinador): crear, editar y deshabilitar
- Generar reporte estadístico general
 
Roles del sistema
-----------------
Estudiante:
  - Consultar su propio historial de observaciones
 
Docente:
  - Registrar observaciones académicas
  - Registrar observaciones disciplinarias
  - Listar usuarios del sistema
  - Consultar historial de observaciones de un estudiante
 
Coordinador:
  - Todo lo anterior
  - Registrar nuevos estudiantes, docentes y coordinadores
  - Editar información de usuarios existentes (nombre, correo y datos específicos del rol)
  - Deshabilitar usuarios
  - Anular observaciones con justificación
  - Ver reporte general del sistema
 
Credenciales de prueba (cargadas automáticamente al iniciar)
------------------------------------------------------------
  Coordinadores:
    ID: C01  |  Marta Gomez       |  Dependencia: Convivencia
    ID: C02  |  Roberto Salinas   |  Dependencia: Academico
 
  Docentes:
    ID: D01  |  Ana Ruiz          |  Área: Matematicas
    ID: D02  |  Carlos Mendez     |  Área: Ciencias Naturales
    ID: D03  |  Laura Pedraza     |  Área: Lenguaje
    ID: D04  |  Jorge Herrera     |  Área: Educacion Fisica
 
  Estudiantes:
    ID: E01  |  Luis Perez        |  Grado: 9A
    ID: E02  |  Maria Torres      |  Grado: 9A
    ID: E03  |  Andres Castillo   |  Grado: 10B
    ID: E04  |  Sofia Ramirez     |  Grado: 10B
    ID: E05  |  Juan Morales      |  Grado: 11C
 
  Observaciones precargadas:
    OA001 — Luis Perez      — Académica   — LEVE   (Matemáticas)
    OD001 — Luis Perez      — Disciplin.  — LEVE   (Art. 12)
    OA002 — Maria Torres    — Académica   — GRAVE  (Ciencias Naturales)
    OD002 — Andres Castillo — Disciplin.  — GRAVE  (Art. 8)
 
  Para ingresar al sistema, seleccione el rol y escriba el ID correspondiente.
  No hay contraseña — el sistema usa ID como identificador de sesión.
 
Estructura del proyecto
-----------------------
eduobservador_v4/
└── src/
    └── com/
        └── eduobservador/
            │
            ├── model/          -> Entidades del dominio
            │   ├── Usuario.java               (abstracta)
            │   ├── Estudiante.java
            │   ├── Docente.java
            │   ├── Coordinador.java
            │   ├── Observacion.java           (abstracta)
            │   ├── ObservacionAcademica.java
            │   ├── ObservacionDisciplinaria.java
            │   ├── EstadoObservacion.java     (enum: ACTIVA, ANULADA)
            │   ├── Severidad.java             (enum: LEVE, GRAVE, GRAVISIMA)
            │   └── ReporteGeneral.java        (DTO de estadísticas)
            │
            ├── repository/     -> Contratos e implementaciones de persistencia
            │   ├── UsuarioRepository.java             (interfaz)
            │   ├── ObservacionRepository.java         (interfaz)
            │   ├── InMemoryUsuarioRepository.java
            │   └── InMemoryObservacionRepository.java
            │
            ├── service/        -> Lógica de negocio pura (sin I/O)
            │   ├── UsuarioService.java
            │   └── ObservacionService.java
            │
            ├── controller/     -> Coordinación entre vista y servicios
            │   ├── UsuarioController.java
            │   └── ObservacionController.java
            │
            ├── view/           -> Única capa con Scanner y System.out
            │   └── ConsolaView.java
            │
            ├── util/           -> Utilidades de parseo (sin I/O propio)
            │   └── InputUtil.java
            │
            └── Main.java       -> Punto de entrada y ensamblado de capas
 
Flujo de dependencias
---------------------
  Main ensambla las capas inyectando dependencias manualmente:
 
  View → Controller → Service → Repository → Model
 
  Ninguna capa interna (model, repository, service, controller)
  conoce la existencia de la vista ni contiene Scanner o System.out.
 
Cómo compilar y ejecutar
-------------------------
Desde la raíz del proyecto:
 
  # Compilar
  find src -name "*.java" -o > sources.txt
  javac -d out @sources.txt
 
  # Ejecutar
  java -cp out com.eduobservador.Main
 
Requiere Java 17 o superior (se usa pattern matching con instanceof).
 
Arquitectura y decisiones de diseño
------------------------------------
Capa Model:
  Contiene las entidades del dominio. Valida sus propios invariantes en el
  constructor (Objects.requireNonNull, validarEspecifico()). No depende de
  ninguna otra capa y no tiene lógica de presentación.
 
  Los modelos Estudiante y Docente exponen setters para sus campos específicos
  (setGrado, setCodigoEstudiantil, setArea) utilizados exclusivamente por la
  operación de edición de usuarios. La clase base Usuario ya contaba con
  setNombreCompleto y setCorreo.
 
Capa Repository:
  Define interfaces de persistencia (UsuarioRepository, ObservacionRepository).
  Las implementaciones InMemory* pueden reemplazarse por implementaciones JPA
  o JDBC sin tocar ninguna otra capa (principio OCP).
 
Capa Service:
  Implementa las reglas de negocio. Recibe y retorna objetos del modelo o DTOs
  puros. No contiene Scanner, System.out ni texto formateado para consola.
 
  UsuarioService.editarUsuario() actualiza los campos comunes (nombre, correo)
  de cualquier usuario y los campos específicos según su rol: grado y código
  estudiantil para Estudiante, área para Docente. Los parámetros nulos o vacíos
  se ignoran, permitiendo ediciones parciales sin sobreescribir datos existentes.
 
Capa Controller:
  Orquesta las peticiones de la vista hacia los servicios. No contiene lógica
  de negocio ni de presentación; solo delega.
 
Capa View:
  Único punto del sistema con Scanner y System.out. Formatea los datos recibidos
  del controller para mostrarlos en consola. El método editarUsuario() muestra
  el valor actual de cada campo entre corchetes para orientar al coordinador;
  si deja un campo en blanco, ese dato no se modifica. Si en el futuro se agrega
  una interfaz gráfica, solo esta capa cambia.
 
Principios de diseño aplicados
-------------------------------
SRP — Responsabilidad Única:
  Cada clase tiene una sola razón para cambiar. La vista solo presenta,
  el service solo procesa, el repository solo persiste.
 
OCP — Abierto/Cerrado:
  Para agregar un nuevo tipo de observación (ej. Felicitacion) basta con
  crear una subclase de Observacion e implementar getResumenTipo() y
  getDetalleEspecifico(). No se modifica código existente.
 
LSP — Sustitución de Liskov:
  Estudiante, Docente y Coordinador son tratados como Usuario en las
  colecciones. ObservacionAcademica y ObservacionDisciplinaria son
  tratadas como Observacion en el repositorio.
 
DIP — Inversión de Dependencias:
  Los servicios dependen de las interfaces ObservacionRepository y
  UsuarioRepository, no de sus implementaciones concretas InMemory*.
 
Reglas de negocio implementadas
---------------------------------
- Una observación requiere ID, fecha, descripción no vacía, severidad,
  estudiante y un docente con permisos (puedeRegistrarObservacion()).
- Las observaciones no se eliminan; solo se anulan con coordinador y
  justificación obligatoria. El estado cambia a ANULADA.
- El estudiante solo puede consultar su propio historial.
- Solo el Coordinador puede registrar, editar o deshabilitar usuarios.
- La edición de usuarios permite modificar nombre, correo y datos propios
  del rol (grado/código para estudiantes, área para docentes). El ID nunca
  puede modificarse, ya que es la clave de identidad en el repositorio.
- Un usuario deshabilitado no puede acceder al sistema.