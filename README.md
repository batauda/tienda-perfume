# Tienda de Perfumes (DSY1102 EFT)

JavaFX + MVC + DAO/Repository + MySQL.

## Cómo ejecutar
1. Encender MySQL (XAMPP o servicio local). Usuario `root` sin clave; se cambia en `ConexionBD.java`.
2. Abrir la carpeta en IntelliJ como proyecto Maven (JDK 17 o superior).
3. Ejecutar `MainApp`, o `mvn javafx:run`. La base `perfumeria` y sus tablas se crean solas (`schema.sql`).

## Estructura
- `model`: `Perfume` (abstracta) -> `PerfumeGamaAlta / Media / Baja`, interfaz `Descontable`, `PerfumeFactory`
- `dao`: `PerfumeDAO` (contrato), `PerfumeDAOImpl` (JDBC parametrizado), `ConexionBD`
- `repository`: `PerfumeRepository` (ObservableList + DAO)
- `controller`: `PrincipalController`, `FormularioController`
- `resources/view`: `principal.fxml`, `formulario.fxml`

## Git (cada integrante desde su cuenta)
```
git init
git add . && git commit -m "Estructura inicial del proyecto Maven"
git branch -M main
git remote add origin <URL_DEL_REPO_PUBLICO>
git push -u origin main

git checkout -b desarrollo
# trabajar y hacer commits frecuentes y descriptivos (mínimo 10 entre ambos)
git push -u origin desarrollo

git checkout main
git merge desarrollo
git push
```
