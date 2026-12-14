# Diario de fallos

Una entrada por cada vez que la app de EZVIZ pierde una cámara.
Hora local, con la zona (Madrid). La sonda registra en UTC; convierto al comparar.

## Decisión sobre Idempotencia
- clave natural única (sitio, sonda, timestamp_utc, objetivo).
- Evidencia: el 25/10, dos sondas con ciclos coincidentes repitieron marcas de tiempo.
- Solape parcial: se insertan las filas nuevas y se ignoran las existentes.
- Política ante conflicto: DO NOTHING No queremos conflicto. Lo nuevo se añade, lo existente se ignora.
- Límite: no cubre dos sondas con un offset distinto; eso se resuelve evitando el arranque duplicado, no en la ingestión.

## Decisión sobre Historico
- Conservamos los datos históricos de pruebas en la carpeta datos, pero no los enviamos, estableceremos el punto de partida en estado-envio.txt

## Decisiones semana 4
- Lotes rechazados: se avanza, se registra y se guarda en datos/rechazados-AAAA-MM-DD.log.
- Histórico enviado desde el 2/11 (motivo: apagones del 31/10, 1/11 y 3/11 y el router mal medido hasta el 22/10); los ficheros anteriores se conservan sin enviar.
- Nombres de la clave: sitio = casa, sonda = movil-oneplus.
- Lotes de 250 con 60 s de tiempo máximo, porque con 1.000 el backend (que inserta de uno en uno) tardaba más de 10 s.
- Reintento ante no bytes: aparcado; los tres avisos fueron de la puesta al día y no se han repetido en ≈ 1.400 rondas.

## Decisiones semana 5
- Qué es “reciente”. Último ciclo completo con ≤ 5 min de antigüedad.
- Qué es un hueco. Si no hay ningún ciclo completo en los últimos 5 min, la causa es SONDA_SIN_DATOS.
- Dónde vive la hora. Vamos a implementar una regla con la hora que controle si hay datos recientes antes de evaluar el resto de reglas

## Decisiones semanas 5b y 6 (motor y /status)
- Límite de frescura inclusivo: un ciclo de hace exactamente 5 min cuenta como reciente (`isBefore(limite)`); fijado con los tests de 300 s (no opina) y 301 s (avisa).
- Prioridad del motor: `ReglaSondaSinDatos` → `ReglaProveedorInternet` → `ReglaSinProblemas` (los problemas primero, "todo bien" al final); si ninguna opina, `INDETERMINADO`. El orden vive solo en `MotorDiagnostico.estandar`.
- Mutación de `OrderBy` aceptada: quitar `OrderByTimestampUtcAsc` deja los tests en verde porque PostgreSQL lee por el índice de `uk_medicion`. Se mantiene el `OrderBy` (no es un contrato por casualidad) y el orden lo garantiza también `VentanaCiclos.completas` (`TreeMap`).
- Ventana de lectura de `/status`: 1 h (`VENTANA_LECTURA`), no 5 min; con 5 min un último ciclo de hace 37 min daría "ningún ciclo completo". La frescura sigue decidiendo con sus 5 min.

## Decisiones semana 7 (Vigía v0.1 en el servidor) · 9/12/2026
- Acceso del móvil al backend: por **Tailscale**, sin exponer nada a internet. El puerto se publica solo en la IP de Tailscale del servidor mediante `BACKEND_BIND` (por defecto `127.0.0.1`; el valor real vive en las variables del stack de Portainer, fuera del repo).
- Dentro del contenedor `SERVER_ADDRESS=0.0.0.0`: quien limita el acceso es el `ports:` del compose, no la app.
- Móvil en la tailnet con clave de autenticación y etiqueta `tag:sonda`, con una ACL que solo le deje llegar al puerto 8093 del servidor; sin cuenta personal en el móvil (previsto en S2, aún no hecho).
- El token de sonda sigue pendiente (semanas 9-10); baja la urgencia porque el riesgo queda limitado a los dispositivos de la tailnet.
- Puerto del host: 8093 (`${BACKEND_BIND:-127.0.0.1}:8093:8080`); el 8080 lo usa zigbee2mqtt. El puerto del contenedor sigue siendo 8080. La URL del móvil usará el 8093.
- Riesgo anotado: tras reiniciar el servidor, Docker podría arrancar antes de que `tailscale0` tenga su IP y fallar al enlazar el puerto; comprobarlo en el próximo reinicio.

## Decisiones semana 7 (continuación) · 10-13/12/2026
- Política de Tailscale (`grants`): la regla general usa `src: autogroup:member` y no `"*"`, que incluye a los dispositivos etiquetados; `tag:sonda` solo llega a `100.85.7.122` por `tcp:8093`; el bloque `tests` comprueba que acepta el 8093 y deniega 22, 9000 y 9443 (la política no se guarda si fallan).
- `BACKEND_URL` en `~/.vigia.env` lleva la ruta completa: `http://100.85.7.122:8093/api/heartbeats`. Sin la ruta, la sonda hace `POST` a `/` y el backend responde 404.
- Reenviar un histórico tras un fallo de envío: parar la sonda, corregir la causa, apartar los `rechazados-*.log` (sufijo `.por-404`) y rebobinar `datos/estado-envio.txt` a una marca anterior. Los `mediciones-*.log` originales no se tocan y el backend ignora los duplicados (`ON CONFLICT DO NOTHING`).
- Pendiente de corregir: `EnviadorLotes` debe tratar 404, 401, 403 y 405 como `REINTENTAR`; solo el 400 es `RECHAZADO`. El 10/12 un 404 por la URL incompleta marcó todo el histórico como rechazado y adelantó el estado.
- Avisador (`AvisadorEstado`, 13/12): avisa tras 2 observaciones seguidas de la misma causa; compara la **causa**, no la evidencia (cambia cada minuto); cualquier causa distinta de `SIN_PROBLEMAS` es un aviso (incluidas `INDETERMINADO` y `SONDA_SIN_DATOS`); la recuperación solo avisa si antes se avisó de algo; arrancar en `SIN_PROBLEMAS` no avisa.
- Workaround de AppArmor (desde el 26/11, sigue): PostgreSQL con `user: "999:999"` y `security_opt: apparmor=unconfined` en el compose, hasta que salga el parche del kernel o de Docker; comprobado el 9/12 que todavía no hay (`apt list --upgradable` solo con `bluez` y `libdrm`). Pasos para quitarlo en la documentación del proyecto.
- Puesta al día del 10/12: ≈ 259.000 filas (del 12/11 al 29/11) en 2-3 minutos, unas 50 veces más rápido que por el túnel SSH.

## Cómo anotar

- **Fecha y hora** en que lo noto, y desde dónde miro (casa, móvil con datos...).
- **Qué pasaba:** mensaje de la app, qué cámara, si fallan las dos.
- **Qué comprobé:** si hay luz en el sitio (si sé algo), si el resto de internet funciona, si otras cámaras responden.
- **Cuánto duró** y **cómo se resolvió** (volvió sola, reinicié algo, esperé).
- **Sospecha:** mi hipótesis, aunque sea dudosa.
- **Modo batería:** configuración de modo batería, por defecto partimos de "Ahorro de energía".

## Entradas reales

### 2026-10-12 · 21:30
- Qué pasaba:
- Qué comprobé:
- Duración / resolución:
- Sospecha:

## Fallos anteriores (de memoria, baja precisión)

- (anota los que recuerdes, sin hora exacta)

## Pruebas provocadas (no son fallos reales)

| Fecha y hora | Qué provoqué | Qué esperaba ver |
| 16:59:48Z, 18:59:48 | informamos conttraseña incorrecta | Nos retorna error: FATAL: password authentication failed for user "vigia" |
| 17:01:48Z, 19:01:48 | cerramos el tunel ssh | Nos retorna error: Connection to 127.0.0.1:5432 refused. Check that the hostname and port are correct and that the postmaster is accepting TCP/IP connections. |
| 17:02:48Z, 19:02:48 | informamos DB errónea | Nos retorna error: FATAL: database "vigiaaa" does not exist |
| 19:11:48Z, 21:11:48 | desconecté el cargador | Indicador de carga a 0 |
| 19:11:48Z, 21:11:48 | desconecté el cargador | Indicador de carga a 0 |
| 18:03Z, 19:03 (10/12) | desde el móvil de la sonda, `curl` al backend (8093) y al Portainer del servidor (9000) | El 8093 responde y el 9000 da timeout, porque la ACL de Tailscale cierra todo lo demás. Resultado: así fue |
| 18:28Z, 19:28 (10/12) | reinicié el móvil con Tailscale y el backend en el servidor | Arranca solo, una sola sonda y vuelve a enviar. Resultado: hueco de ≈ 1 min 45 s, una sola sonda, datos de nuevo en la base a las 18:30Z |
