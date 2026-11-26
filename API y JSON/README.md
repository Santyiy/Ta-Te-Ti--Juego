# Trabajo práctico de APIs, JSON y redes en Java

## Respuestas teóricas

- **API REST.** Permite que distintas aplicaciones trabajen con recursos identificados por URL mediante métodos HTTP como `GET`. Cada petición incluye la información necesaria para procesarla. Una API que devuelve JSON entrega datos para que otro programa los use. Un servidor que devuelve HTML entrega un documento que el navegador muestra como página web.

- **Códigos HTTP.** `200 OK` indica que la petición se completó correctamente. `404 Not Found` indica que el servidor no encontró el recurso solicitado.

- **JSON y XML.** JSON es un formato de texto para intercambiar datos estructurados en objetos y arreglos. Se popularizó en las APIs web porque suele ser más compacto que XML, prescinde de etiquetas de apertura y cierre y se convierte fácilmente en estructuras de datos de distintos lenguajes.

- **Serialización.** Serializar un objeto Java es convertir sus datos a un formato que pueda viajar por la red, como JSON. Deserializar es leer los datos recibidos y reconstruir el objeto en el programa receptor.

- **Servidor local y remoto.** `localhost` apunta al mismo equipo. La IP local permite que otros equipos de la red del aula se conecten si el puerto está habilitado. Un servidor en la nube se ejecuta en infraestructura remota y puede recibir conexiones por Internet si su red lo permite.

## Compilación

Con JDK 11 o superior, ejecutá desde la carpeta del proyecto.

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac --release 11 -encoding UTF-8 -d out *.java
```

## Consumo de APIs

```powershell
java -cp out ConsumidorDeAPI
java -cp out ConsumidorDeAPI github
```

| API | Datos del JSON | Resultado de la prueba |
| --- | --- | --- |
| Open-Meteo | Hora local y temperatura estimada a 2 m en Buenos Aires | `200 OK`, `temperature_2m: 19.1` °C |
| GitHub | Nombre, lenguaje principal y estrellas del repositorio `open-meteo/open-meteo` | `200 OK`, `language: "Swift"` |

## Ejercicio 1. Chat TCP

Iniciá el servidor en una terminal y ejecutá el cliente en dos o más terminales adicionales. Elegí un apodo distinto para cada cliente.

```powershell
java -cp out ServidorChat
java -cp out ClienteChat
```

El servidor escucha en el puerto `5000`, mantiene una lista de conexiones activas y asigna un hilo a cada cliente. El cliente usa el hilo principal para enviar mensajes y otro para recibirlos. Con tres conexiones se verificaron la difusión de mensajes, la consulta privada de apodos con `/usuarios` y el aviso de desconexión con `salir`.

## Ejercicio 2. Sensores UDP

Iniciá el servidor y cada emisor en terminales separadas.

```powershell
java -cp out ServidorSensores
java -cp out EmisorSensor SENSOR_A
java -cp out EmisorSensor SENSOR_B
```

Cada emisor envía al puerto `6000` una temperatura aleatoria de 18.0 a 35.0 °C cada tres segundos, con una trama como `SENSOR_A:23.5`. El servidor procesa cada datagrama en su propio hilo y calcula el promedio de las últimas diez lecturas con un arreglo circular. Se probaron dos emisores y se verificó que, al enviar doce lecturas de 18 a 29 °C, el promedio final fuera de 24.50 °C.

Para conectarte desde otra computadora del aula, agregá la IP local del servidor al final del comando del cliente o del emisor.
