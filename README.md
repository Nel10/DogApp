# 🐾 DogApp 2.0 – DogApp Evoluciona

**Aplicación móvil nativa para la gestión y administración de citas veterinarias.**

DogApp es una aplicación móvil desarrollada para Android que facilita la administración de citas veterinarias, permitiendo registrar usuarios, iniciar sesión y gestionar la información de las mascotas mediante operaciones de consulta, creación, edición y eliminación de citas.

El proyecto corresponde a la evolución de DogApp, incorporando nuevas tecnologías, una arquitectura organizada y servicios en la nube para mejorar su funcionamiento y mantenimiento.

## 📌 Información del proyecto

| Elemento | Descripción |
|---|---|
| Nombre | DogApp 2.0 – DogApp Evoluciona |
| Tipo de proyecto | Aplicación móvil nativa Android |
| Área | Gestión de citas veterinarias |
| Lenguaje principal | Kotlin |
| Plataforma | Android |
| Arquitectura | MVVM + Repository |
| Inyección de dependencias | Dagger Hilt |
| Autenticación | Firebase Authentication |
| Base de datos | Cloud Firestore |
| API externa | Dog CEO API |
| Pruebas unitarias | JUnit y Mockito |
| Gestión del proyecto | Jira |
| Control de versiones | Git y GitHub |
| Estado | Finalizado - HU completadas |

## 🎯 Objetivo

Evolucionar la aplicación DogApp mediante el desarrollo de funcionalidades para la gestión de citas veterinarias, facilitando el registro de usuarios, el inicio de sesión y la administración de citas de mascotas. Se busca implementar una arquitectura MVVM con Repository, inyección de dependencias mediante Dagger Hilt, servicios de Firebase, consumo de una API externa y pruebas unitarias.

## ⚙️ Funcionalidades principales

| Historia de usuario | Funcionalidad |
|---|---|
| HU 0.1 | Pantalla inicial Splash con navegación automática. |
| HU 1.0 | Inicio de sesión y registro de usuarios. |
| HU 2.0 | Visualización del administrador y listado de citas. |
| HU 3.0 | Registro de nuevas citas veterinarias. |
| HU 4.0 | Consulta del detalle y eliminación de citas. |
| HU 5.0 | Edición de citas existentes. |

## 🛠️ Tecnologías y herramientas

- **Android Studio:** Entorno de desarrollo.
- **Kotlin:** Lenguaje de programación.
- **XML:** Diseño de interfaces.
- **MVVM:** Patrón de arquitectura.
- **Repository Pattern:** Organización del acceso a los datos.
- **Dagger Hilt:** Inyección de dependencias.
- **Firebase Authentication:** Autenticación y registro de usuarios.
- **Cloud Firestore:** Almacenamiento y gestión de información en la nube.
- **Dog CEO API:** Consulta de razas e imágenes de perros.
- **JUnit y Mockito:** Desarrollo de pruebas unitarias.
- **Git y GitHub:** Control de versiones y colaboración.
- **Jira:** Gestión y seguimiento de actividades.

## 🏗️ Arquitectura

El proyecto utiliza el patrón **MVVM (Model-View-ViewModel)** junto con **Repository**, con el propósito de separar las responsabilidades de la interfaz, la lógica de presentación y el acceso a los datos.

La estructura contempla los siguientes componentes:

- **View:** Fragments y layouts XML.
- **ViewModel:** Gestión del estado y lógica de presentación.
- **Model:** Entidades y modelos de datos.
- **Repository:** Centralización del acceso a los datos y comunicación con los servicios externos.
- **Dagger Hilt:** Administración e inyección de dependencias.
- **Firebase:** Servicios de autenticación y persistencia en la nube.
- **Dog CEO API:** Obtención de razas e imágenes de perros.

## 👥 Equipo de trabajo

| Integrante | Rol | Responsabilidades |
|---|---|---|
| Shannel Bejarano | Project Manager / Desarrolladora Android | Planificación y seguimiento en Jira, coordinación, documentación y desarrollo de HU 4.0 y HU 5.0. |
| Jorge Ramos | Desarrollador Android | Desarrollo de HU 2.0 – Home Administrador de Citas. |
| Sebastian Alonso | Desarrollador Android | Desarrollo de HU 3.0 – Nueva Cita. |
| Camilo Hurtado | Desarrollador Android / Integración | Revisión del repositorio anterior, configuración de Firebase y desarrollo de HU 0.1 y HU 1.0. |

El equipo trabaja de manera colaborativa en la implementación, integración y validación de las funcionalidades.

## 📂 Documentación del proyecto

En este espacio se centraliza la documentación académica y técnica correspondiente al desarrollo de DogApp 2.0.

**Documento principal:**

👉 [Consultar documentación de DogApp](https://docs.google.com/document/d/1KeVNY12mN5shdfntbVg_1KCyZqL4_BxnuD77WMkdSKE/edit?usp=sharing)

## 🔗 Recursos del proyecto

- **Repositorio GitHub:** [DogApp](https://github.com/Nel10/DogApp)
- **Tablero Jira:** [Seguimiento del proyecto](https://miniproyecto1.atlassian.net/jira/software/projects/DOGAPP/boards/133?filter=&groupBy=none&sprint=)
- **Dog CEO API:** [Documentación oficial](https://dog.ceo/dog-api/)
- **Firebase:** [Consola de Firebase](https://console.firebase.google.com/)
- **Android Developers:** [Documentación oficial](https://developer.android.com/)

## 🌿 Control de versiones y estrategia de ramas

El proyecto utiliza Git y GitHub para gestionar los cambios y facilitar el trabajo colaborativo.

Se establecen dos ramas principales:

| Rama | Propósito |
|---|---|
| `develop` | Rama de desarrollo e integración de funcionalidades. |
| `master` | Rama estable del proyecto. |

### Convención de commits

Los mensajes de los commits deben identificar la historia de usuario y el cambio realizado.

Ejemplos:

- `HU-01: Implementar login y registro`
- `HU-02: Crear listado de citas`
- `HU-03: Implementar registro de citas`
- `HU-04: Implementar detalle y eliminación de citas`
- `HU-05: Implementar edición de citas`

## 🚀 Instalación y ejecución

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/Nel10/DogApp.git
   ```

2. Abrir el proyecto desde Android Studio.
3. Configurar el proyecto de Firebase y agregar el archivo `google-services.json` correspondiente a la aplicación.
4. Verificar la configuración de las dependencias y sincronizar Gradle.
5. Conectar un dispositivo Android o iniciar un emulador.
6. Ejecutar la aplicación desde Android Studio.

**Nota:** El archivo `google-services.json` debe corresponder al proyecto Firebase configurado. No se deben publicar credenciales privadas ni información sensible en el repositorio.

## 📌 Estado del proyecto

DogApp 2.0 ha finalizado la etapa de desarrollo de las historias de usuario establecidas para el Miniproyecto 2. Las funcionalidades fueron implementadas e integradas en el repositorio del proyecto.

Se realizó el desarrollo de los módulos de autenticación, administración de citas, registro, consulta, edición y eliminación, junto con la integración de los servicios definidos para la aplicación.

El proyecto cuenta con su planificación y seguimiento en Jira, así como con el control de versiones mediante GitHub.

---

**DogApp 2.0 – DogApp Evoluciona 🐶**
