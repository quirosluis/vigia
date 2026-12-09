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