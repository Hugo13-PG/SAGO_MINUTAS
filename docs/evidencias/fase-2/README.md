# Evidencias — Fase 2 (WP9)

**Fecha:** 2026-11-29
**Rama:** `feature/contrato-fase2`
**Servidor de evidencias:** local, `http://127.0.0.1:3010` (`node dist/server.js`, `NODE_ENV=test`)
**Fuente de verdad del contrato:** `backend/openapi.yaml` (versión `0.3.0-fase2`)

Este índice cubre lo que se puede demostrar **sin credenciales de Firebase**. Las evidencias que
exigen consolas autenticadas (Render, Firebase, Storage) se listan como pendientes y **no** se
inventaron capturas.

## 1. Índice

| Evidencia | Archivo | Qué demuestra | Estado |
|---|---|---|---|
| Contrato completo | `api/openapi.json` | 12 paths (3 de Fase 1 + 9 rutas con 14 operaciones de negocio) y 20 esquemas | ✅ |
| Health local | `api/health.json` | `200` con `{ "status": "ok" }` | ✅ |
| Minutas sin token | `api/minutas-sin-token-401.json` | `401 UNAUTHORIZED` | ✅ |
| Clientes sin token | `api/clientes-sin-token-401.json` | `401 UNAUTHORIZED` | ✅ |
| Usuarios sin token | `api/usuarios-sin-token-401.json` | `401 UNAUTHORIZED` | ✅ |
| Métricas sin token | `api/metricas-sin-token-401.json` | `401 UNAUTHORIZED` | ✅ |
| Swagger UI | `api/docs-headers.txt`, `api/docs-slash-headers.txt` | `/docs` → `301` a `/docs/`, que responde `200` | ✅ |
| CORS | `api/cors-headers.txt` | `Access-Control-Allow-Origin: http://localhost:5173` | ✅ |
| Tests | `tests.txt` | `npm test`: 5 archivos, **104/104** en verde | ✅ |
| `/docs` en producción | — | Swagger con los endpoints de Fase 2 en Render | ⏳ pendiente (requiere deploy y sesión) |
| Reglas activas | — | `firestore.rules` / `storage.rules` desplegadas | ⏳ pendiente (requiere Firebase CLI y autorización) |
| Subida real de foto | — | `fotoUrl` público servido desde Storage | ⏳ pendiente (requiere credenciales) |
| `migrar:apply` | — | Migración aplicada y respaldo generado | ⏳ pendiente (requiere credenciales) |

## 2. Respuestas capturadas

`GET http://127.0.0.1:3010/health` → `200`

```json
{"status":"ok","uptime":3.26,"timestamp":"2026-11-29T21:02:10.489Z"}
```

`GET /api/v1/minutas` (sin `Authorization`) → `401`

```json
{"error":{"code":"UNAUTHORIZED","message":"Token de autorizacion ausente"}}
```

Las rutas `/api/v1/clientes`, `/api/v1/usuarios` y `/api/v1/metricas/resumen` devuelven el mismo
cuerpo `401`.

`GET /openapi.json` → `200`

- `openapi: 3.0.3`, `info.version: 0.3.0-fase2`
- 12 paths y 20 esquemas, sin `$ref` roto
- Paths: `/health`, `/api/v1/auth/google`, `/api/v1/auth/me`, `/api/v1/minutas`,
  `/api/v1/minutas/{id}`, `/api/v1/minutas/{id}/estatus`, `/api/v1/minutas/{id}/foto`,
  `/api/v1/clientes`, `/api/v1/clientes/{id}`, `/api/v1/usuarios`, `/api/v1/usuarios/{uid}`,
  `/api/v1/metricas/resumen`

`GET /docs` → `301` con `Location: /docs/`; `GET /docs/` → `200 text/html` (Swagger UI).

`GET /health` con `Origin: http://localhost:5173` → `200` y
`Access-Control-Allow-Origin: http://localhost:5173`.

## 3. Cómo se generaron

```powershell
# 1. Compilar y arrancar sin credenciales
cd backend
npm.cmd run build
$env:PORT="3010"; $env:NODE_ENV="test"; node dist/server.js

# 2. Capturar (desde la raíz del repo)
$dir  = "docs\evidencias\fase-2\api"
$base = "http://127.0.0.1:3010"

curl.exe -s --noproxy "*" -o "$dir\health.json" "$base/health"
curl.exe -s --noproxy "*" -o "$dir\openapi.json" "$base/openapi.json"
curl.exe -s --noproxy "*" -o "$dir\minutas-sin-token-401.json"  "$base/api/v1/minutas"
curl.exe -s --noproxy "*" -o "$dir\clientes-sin-token-401.json" "$base/api/v1/clientes"
curl.exe -s --noproxy "*" -o "$dir\usuarios-sin-token-401.json" "$base/api/v1/usuarios"
curl.exe -s --noproxy "*" -o "$dir\metricas-sin-token-401.json" "$base/api/v1/metricas/resumen"
curl.exe -s --noproxy "*" -D "$dir\docs-headers.txt" -o NUL "$base/docs"
curl.exe -s --noproxy "*" -D "$dir\docs-slash-headers.txt" -o NUL "$base/docs/"
curl.exe -s --noproxy "*" -D "$dir\cors-headers.txt" -o NUL -H "Origin: http://localhost:5173" "$base/health"

# 3. Tests
npm.cmd test 2>&1 | Out-File -Encoding utf8 -Append docs\evidencias\fase-2\tests.txt
```

## 4. Seguridad

- No se capturó ningún Firebase ID token, llave de service account ni base64.
- La colección Postman mantiene `token` y `tokenOperador` vacíos.
- `.env`, `backend/.env`, `backend/backups/` y `*firebase-adminsdk*.json` siguen fuera de git.
- Las capturas de `openapi.json` no contienen credenciales: solo el contrato público.

## 5. Pendiente para cerrar la Fase 2

1. Desplegar WP6/WP7/WP8 (y el contrato de WP9) en Render y verificar `/docs/` en producción.
2. Compilar y desplegar `firestore.rules` y `storage.rules` con Firebase CLI.
3. Ejecutar `npm run migrar:apply` con respaldo previo.
4. QA con credenciales: subida real de foto, `fotoUrl` público, `409` en transición inválida y
   `403` con un token de operador.
5. Crear el tag `v0.3.0-fase2` cuando la Definition of Done esté completa.
