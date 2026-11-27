# Producto de la unidad 3

Equipo 12, campus Juliaca. Curso: Desarrollo de aplicaciones distribuidas, semestre 2026-2.

Raymi Supreme es la tienda del equipo. Se venden prendas andinas de taller. El front es Angular. Detrás hay varios microservicios Spring Boot, cada uno con su MySQL. El cobro se hace con Mercado Pago.

## Qué queda armado

El cliente entra a http://localhost:4200. El front solo habla con el Gateway (`:7091`). Detrás están config (`:7071`), Eureka (`:7081`) y los servicios de acopio, inventario, catálogo, carrito, ventas, pagos y auth. El catálogo corre dos veces (`8094` y `8194`) para ver el balanceo.

El pedido nace `PENDIENTE`. En ese momento `ms-ventas` publica en el topic Kafka `pedidos`. El stock no se mueve. Cuando Mercado Pago aprueba, el pedido pasa a `PAGADO` y recién ahí `ms-inventario` descuenta.

## Piezas que se pueden mostrar

| Pieza | Qué hay en Raymi |
|---|---|
| Backend | Siete microservicios, cada uno con su MySQL. El Gateway enruta y exige JWT en lo que no es público. |
| Tienda | Angular 17. Catálogo sin login. Checkout, mis pedidos y el admin piden sesión. |
| Integración | Tienda → Gateway → servicio. Ventas llama por Feign a carrito, inventario y pagos. |
| Seguridad | Keycloak, Authorization Code + PKCE. Roles `CLIENTE`, `VENDEDORA`, `SUPER_ADMIN`. Sin token, el Gateway responde 401. |
| Límites | No es una sola aplicación. Cada servicio tiene su base. Se hablan por HTTP, no por repositorios compartidos. |
| Caché | No hay Redis. El catálogo se lee de MySQL en cada consulta. Con ~80 prendas y precios que el admin cambia, un caché en el medio dejaría un precio viejo. |
| Observabilidad | `/actuator/health`, Prometheus (`:19090`, 12 targets), Grafana (`:13000`, tablero Instancias) y Loki. |
| Paginación | El catálogo público devuelve la lista completa. En la demo cabe en una respuesta. No hay `Page` ni metadatos de página. |
| Auditoría | No hay una tabla genérica de auditoría. El rastro de la compra es el pedido (`fecha`, `estado`) y el pago (`monto`, `estado`, `referencia`, fecha). |
| Pruebas | Las de abajo, hechas contra el sistema local, no contra un mock. |
| Cómo levantarlo | `README.md` de la raíz y `levantar-stack-independiente.ps1`. Cada servicio queda en su ventana de PowerShell. |

La tienda no parte el build con `loadChildren`. Las rutas están en `app-routing.module.ts`. Checkout, mis pedidos y admin llevan guard. El token lo pone el interceptor.

## Pruebas

| Qué se probó | Qué se hizo | Qué salió |
|---|---|---|
| Catálogo | `GET /api/catalogo/public/productos` por el Gateway | 80 prendas, sin login |
| Sin token | `GET /api/v1/clientes/me` | 401 |
| Con token | El mismo GET con el token de `cliente1` en Keycloak | 200 y el cliente |
| Compra | Carrito, checkout, pedido | Pedido en `PENDIENTE` |
| Mercado Pago | `POST /api/v1/pagos/mercadopago/preferencia` | Llegó `initPoint`. El pedido de prueba se canceló después |
| Dos catálogos | Eureka | `MS-CATALOGO` con 2 instancias |
| Métricas | Prometheus, targets | 12/12 up |
| Kafka | Kafka UI `:8085` | Clúster `raymisupreme` online. El topic es `pedidos` |

Si el cobro no sale, el pedido se queda en `PENDIENTE` y el stock no cambia. Eso se comprobó en el código de `PedidoServiceImpl`: el descuento va después de la confirmación del pago.

## Qué se rompió y qué se corrigió

| Qué pasó | Qué se hizo | Cómo se ve |
|---|---|---|
| Yape directo respondía que el collector no contesta | El checkout abre Checkout Pro | `checkout.component.ts`, el aviso en pantalla |
| Mercado Pago rechazaba la preferencia: pedido sin ítems | El pedido tiene que salir del carrito, con prendas | El checkout arma el pedido antes de pedir la preferencia |
| El cliente no podía ver el pago de su pedido (403) | El Gateway dejó `GET /api/v1/pagos/pedido/**` para el usuario autenticado | `SecurityConfig` del Gateway |
| Al cerrar el IDE se morían los Maven | Script que abre cada servicio en su propia ventana | `levantar-stack-independiente.ps1` |
| Grafana salía en blanco | Hay que entrar y esperar el scrape de Prometheus | Tablero Instancias |
| Eureka mostraba el catálogo dos veces y Prometheus una | La copia `:8194` está registrada. El scrape sigue en `:8094` | Sigue así. No es un fallo del balanceo |

## Qué quedó fuera

No hay Redis. El catálogo se lee directo de MySQL: son unas 80 prendas y el precio lo cambia el admin. Tampoco hay paginación con número de página, ni una tabla aparte que anote cada cambio. Lo que queda registrado es el pedido y el pago.

## Para la sustentación

Lo que se abre en vivo:

- Tienda: http://localhost:4200
- Eureka: http://localhost:7081
- Gateway: http://localhost:7091/actuator/health
- Prometheus: http://localhost:19090/targets
- Kafka UI: http://localhost:8085
- Grafana: http://localhost:13000

Para bajar ventas y verlo salir de Eureka, el puerto es `8088`. Pagos es `8092`. El comando está en la consola del proyecto. Kafka no sale en Eureka: si se cae, se ve en Docker (`raymisupreme-kafka-dev`) o porque el `:9092` no responde. El pedido igual se guarda; en el log de ventas queda el aviso.
