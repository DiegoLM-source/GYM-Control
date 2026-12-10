# Gym Control

Aplicación académica de gestión de gimnasio con Angular, Spring Boot y MongoDB. Incluye cuentas con roles, operaciones administrativas y pagos de membresía en modo de prueba, sin cobros reales.

## Roles

| Rol | Acceso |
| --- | --- |
| Socio | Portal personal con planes, historial y comprobantes de pagos en modo de prueba, renovación/cancelación de membresía, avisos de vencimiento, rutina de entrenamiento y configuración de perfil/seguridad. |
| Trabajador | Consulta operativa de socios, planes, membresías y entrenadores; registro de asistencias. |
| Administrador | Gestión del gimnasio, registro de pagos, usuarios y permisos. |

El backend verifica los roles en cada solicitud. Las restricciones del menú y las rutas del navegador son complementarias, no sustituyen esa verificación.

Las contraseñas se almacenan con BCrypt. El login bloquea nuevos intentos durante 15 minutos después de cinco contraseñas incorrectas para el mismo correo; un acceso correcto reinicia el contador. Los endpoints validan sus datos en el servidor además de las restricciones de los formularios del navegador. La aplicación usa MongoDB, no SQL; sus consultas usan repositorios tipados de Spring Data y no construyen consultas concatenando entradas de usuario.

## Requisitos

- Java 25
- Node.js y npm
- MongoDB disponible en `localhost:27017` (o configurar `MONGODB_URI`)

## Inicio local en Windows

Abre PowerShell y configura una clave aleatoria para firmar los tokens y la primera cuenta administrativa. No guardes estas variables en el repositorio:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
$env:GYM_ADMIN_EMAIL = "admin@gym.local"
$env:GYM_ADMIN_PASSWORD = "CambiaEstaClave-123"
```

Inicia el backend en una terminal:

```powershell
Set-Location C:\gimnasio\backend
.\mvnw.cmd spring-boot:run
```

Inicia el frontend en otra terminal:

```powershell
Set-Location C:\gimnasio\frontend
npm install
npm start
```

Abre `http://localhost:4200`. El administrador inicial se crea desde `GYM_ADMIN_EMAIL` y `GYM_ADMIN_PASSWORD` si todavía no existe. El arranque falla si solo se configura una de esas variables o si el correo ya pertenece a un perfil de socio. Cambiar las variables no restablece la contraseña de una cuenta existente.

Variables opcionales del backend:

- `MONGODB_URI`: URI de conexión; por defecto `mongodb://localhost:27017/gimnasio_db`.
- `JWT_EXPIRATION_MS`: duración de sesión en milisegundos; por defecto una hora.
- `APP_CORS_ALLOWED_ORIGIN`: origen del frontend autorizado; por defecto `http://localhost:4200`.
- `GYM_ADMIN_NAME`: nombre de la cuenta inicial; por defecto `Administrador`.

La URL de la API del frontend está centralizada en [api-url.ts](./frontend/src/app/services/api-url.ts).

## Registro y pago en modo de prueba

1. El socio crea una cuenta en `/registro`; el servidor asigna el rol `SOCIO`, cifra la contraseña con BCrypt y devuelve un token de sesión.
2. El socio selecciona un plan activo. La membresía queda en `PENDIENTE_PAGO`, sin iniciar todavía su vigencia.
3. Al elegir **Pagar ahora**, el backend registra una operación de prueba por el precio contratado y activa la membresía. Este entorno no procesa cobros reales. Las fechas empiezan el día del registro.
4. Una renovación pagada antes del vencimiento queda programada para iniciar al día siguiente del periodo vigente. Si la membresía ya venció o fue cancelada, inicia el día del pago.
5. El socio puede cancelar una membresía inmediatamente. Los comprobantes son informativos, imprimibles y guardables como PDF desde el navegador; no acreditan un cobro real.
6. El portal muestra avisos al acercarse el vencimiento (desde siete días antes). Las rutinas son privadas por socio y contienen día, ejercicio, series, repeticiones y notas.
7. No se solicitan datos de tarjeta, no se conecta una pasarela y no se mueve dinero. No se envían notificaciones por correo.

El administrador crea cuentas de trabajadores y administradores desde **Usuarios**. Para un socio que ya tenga una ficha, el administrador puede habilitar su acceso desde esa misma pantalla; se usa el correo de la ficha y una contraseña inicial definida allí. El registro público nunca permite escoger un rol.

## Bases de datos existentes

No se convierten automáticamente los registros antiguos de membresías. Antes de usar una base existente, haz una copia de seguridad y revisa las membresías activas sin un pago asociado. El backend también crea índices únicos para `usuarios.correo`, `socios.documento` y `pagos.membresiaId`; resuelve duplicados antes del primer arranque para evitar que la inicialización falle.

## API principal

- `POST /api/auth/registro`, `POST /api/auth/login`, `GET /api/auth/me`
- `POST /api/usuarios/socios` (administrador): habilitar acceso a una ficha de socio existente
- `GET /api/planes/activos`
- `GET /api/mi-cuenta`, `GET /api/mi-cuenta/membresias`, `GET /api/mi-cuenta/pagos`
- `POST /api/mi-cuenta/inscripciones`
- `POST /api/mi-cuenta/membresias/{id}/pago-simulado`
- `POST /api/mi-cuenta/membresias/{id}/renovar`, `PATCH /api/mi-cuenta/membresias/{id}/cancelar`
- `GET/PUT/DELETE /api/mi-cuenta/rutina`
- Operaciones administrativas bajo `/api/socios`, `/api/planes`, `/api/membresias`, `/api/pagos`, `/api/asistencias`, `/api/entrenadores` y `/api/usuarios`

## Verificación

```powershell
Set-Location C:\gimnasio\frontend
npm run build
npm test -- --watch=false

Set-Location C:\gimnasio\backend
.\mvnw.cmd test
```

## Despliegue en Render

El archivo `render.yaml` define el backend Spring Boot y el frontend Angular. Conecta el repositorio GitHub a Render como un Blueprint y configura las variables marcadas como `sync: false` en el panel de Render:

- Backend: `MONGODB_URI`, `JWT_SECRET`, `APP_CORS_ALLOWED_ORIGIN`, `GYM_ADMIN_EMAIL` y `GYM_ADMIN_PASSWORD`.
- Frontend: `API_URL`, con la URL pública del backend terminada en `/api`.

Crea primero una base MongoDB Atlas, un usuario de base de datos con contraseña fuerte y permite la conexión de red desde Render. Genera `JWT_SECRET` como Base64 con al menos 32 bytes aleatorios; no reutilices una contraseña ni guardes estos valores en Git. Después de crear los servicios, configura `APP_CORS_ALLOWED_ORIGIN` con el origen HTTPS del frontend y `API_URL` con la URL HTTPS del backend. Mantén las variables sensibles solo en el gestor de variables de Render.
