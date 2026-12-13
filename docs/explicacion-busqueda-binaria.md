# Búsqueda Binaria sobre la Respuesta: Explicación para la defensa (módulo Envíos, B)

Código: `src/main/kotlin/mercadito/envios/CapacidadMinima.kt`. Es la traducción y adaptación de `docs/referencia-cpp/BusquedaBinaria.cpp` (problema de distribución de ánforas).

---

## 1. El Problema

Dado un conjunto de $N$ paquetes con pesos $p_1, p_2, \dots, p_N$ en un orden estricto de despacho y un límite de $D$ días para entregarlos todos:
- Los paquetes deben cargarse en el camión siguiendo exactamente el orden dado.
- No se puede dividir un paquete en varios camiones ni en varios días.
- Queremos determinar la **capacidad mínima del camión** $C$ necesaria para despachar todos los paquetes en $\le D$ días.

---

## 2. Relación con el Algoritmo de Clase (`BusquedaBinaria.cpp`)

En la clase de Algorítmica II se resolvió el problema de distribución de ánforas de agua entre ciudades con distintas poblaciones (`BusquedaBinaria.cpp`). 

Ambos problemas utilizan la misma técnica y la misma plantilla algorítmica: **Búsqueda Binaria sobre el Espacio de Respuestas**.

| Aspecto | Ánforas (`BusquedaBinaria.cpp`) | Envíos (`CapacidadMinima.kt`) |
|---|---|---|
| **Elemento a repartir** | Población por ciudad | Pesos de paquetes en orden |
| **Recurso / Restricción** | Límite total de ánforas (`total_anforas`) | Límite máximo de días ($D$) |
| **Respuesta buscada** | Capacidad por ánfora `mid` | Capacidad del camión `mid` |
| **Evaluación** | `factibilidad(cantidad)` | `factibilidad(capacidad)` |
| **Búsqueda binaria** | `obtener_respuesta(A, B)` | `obtenerRespuesta(A, B)` |

En ambos códigos, la función `obtenerRespuesta` / `obtener_respuesta` realiza una búsqueda binaria entre los límites $A$ y $B$, llamando en cada iteración a `factibilidad(mid)`.

---

## 3. Monotonicidad de la Función de Factibilidad

Sea la función booleana $f(C) = \text{¿Es factible despachar todos los paquetes en } \le D \text{ días con capacidad } C?$.

1. **Propiedad de monotonicidad**: Si una capacidad $C$ es suficiente para despachar los paquetes en $\le D$ días ($f(C) = \text{true}$), entonces cualquier capacidad superior $C' > C$ también podrá despacharlos en $\le D$ días ($f(C') = \text{true}$), ya que un camión con más capacidad cargará igual número de paquetes por día o más.
2. **Forma del espacio de búsqueda**: Gracias a la monotonicidad, si evaluamos la factibilidad para todas las capacidades continuas entre $A$ y $B$, obtenemos una secuencia con la forma:
   $$\text{[false, false, ..., false, true, true, ..., true]}$$
3. **Punto de transición**: Nuestro objetivo es encontrar el primer índice donde el valor cambia de `false` a `true` (la capacidad mínima suficiente). La búsqueda binaria localiza este punto de inflexión en tiempo logarítmico.

---

## 4. Por qué los Límites son $A = \text{máx}$ y $B = \text{suma}$

- **Límite inferior $A = \max(\text{pesos})$**: Un camión con capacidad menor al peso del paquete más pesado ($C < \max(\text{pesos})$) nunca podrá llevar ese paquete, pues no se pueden dividir paquetes. Por ende, ninguna capacidad $< \max(\text{pesos})$ puede ser factible.
- **Límite superior $B = \sum \text{pesos}$**: Con una capacidad igual a la suma total de los pesos de todos los paquetes, se pueden despachar todos los paquetes en **1 solo día**. Ninguna solución requerirá más capacidad que esta.

---

## 5. Invariante del Algoritmo: "La respuesta óptima siempre está en $[izq, der]$"

Durante la ejecución del bucle `while (izq < der)`, se mantiene la siguiente propiedad:

1. **Inicialización**: Al principio $izq = A$ y $der = B$. Puesto que $A \le C^* \le B$, la solución óptima $C^*$ está en el rango $[izq, der]$.
2. **Mantenimiento**: En cada iteración se evalúa $mid = \lfloor (izq + der) / 2 \rfloor$:
   - Si `factibilidad(mid)` es `true`, $mid$ es realizable. La respuesta óptima $C^*$ no puede ser mayor que $mid$ (podría ser $mid$ o una capacidad menor). Se ajusta $der = mid$, preservando $C^* \in [izq, der]$.
   - Si `factibilidad(mid)` es `false`, $mid$ es insuficiente. Por monotonicidad, ninguna capacidad $\le mid$ será válida. Se ajusta $izq = mid + 1$, preservando $C^* \in [izq, der]$.
3. **Terminación**: Cuando $izq == der$, el intervalo se colapsa a un único valor. Dado que la respuesta óptima siempre estuvo en el rango, dicho valor final $izq$ es la capacidad mínima exacta.

---

## 6. Por qué $der = mid$ y por qué el Ciclo Termina

### ¿Por qué $der = mid$ y no $mid - 1$?
Si `factibilidad(mid)` es `true`, $mid$ es una solución válida y **podría ser exactamente la respuesta óptima** que buscamos. Si hiciéramos $der = mid - 1$, descartaríamos $mid$ y podríamos perder la respuesta correcta.

### ¿Por qué no se produce un bucle infinito?
- Como $izq < der$, la división entera $mid = (izq + der) / 2$ satisface estrictamente $izq \le mid < der$.
- En el caso `factibilidad(mid) == true`, asignamos $der = mid$. Como $mid < der$, el límite superior $der$ disminuye en al menos 1 unidad.
- En el caso `factibilidad(mid) == false`, asignamos $izq = mid + 1$. Como $mid \ge izq$, el límite inferior $izq$ aumenta en al menos 1 unidad.
- En ambos casos la longitud del intervalo $der - izq$ disminuye estrictamente en cada iteración, garantizando que el ciclo `while (izq < der)` siempre termina.

---

## 7. Análisis de Complejidad

- **Espacio de búsqueda**: $B - A + 1 = \sum \text{pesos} - \max(\text{pesos}) + 1$.
- **Iteraciones de búsqueda binaria**: $\lceil \log_2(\sum \text{pesos} - \max(\text{pesos}) + 1) \rceil$.
- **Costo de cada iteración (`factibilidad`)**: $O(N)$, ya que realiza un único recorrido voraz sobre los $N$ paquetes acumulando cargas por día.
- **Complejidad Temporal Total**: **$O(N \cdot \log(\sum \text{pesos} - \max(\text{pesos})))$**.
- **Complejidad Espacial**: $O(1)$ auxiliar para el cálculo puro, u $O(N)$ por paso registrado si se colecta la traza completa de la animación (`pasos`).

---

## 8. Por qué NO se Pueden Ordenar los Paquetes

- El problema especifica que los paquetes deben entregarse en el **orden estricto de llegada / cola de envíos**.
- Si reordenáramos los paquetes (por ejemplo de menor a mayor), cambiaría qué paquetes se agrupan en cada día.
- **Ejemplo**: Con pesos `[100, 10, 20, 30, 40, 50, 60, 70, 80, 90]` y $D = 5$:
  - En el orden original, la capacidad mínima es **130 kg**.
  - Si reordenamos los paquetes como `[10, 20, 30, 40, 50, 60, 70, 80, 90, 100]` con $D = 5$, la capacidad mínima pasa a ser **150 kg**.
- Modificar el orden destruye la validez del modelo logístico real.

---

## 9. Tabla de Iteraciones del Ejemplo

Para los pesos $[10, 20, 30, 40, 50, 60, 70, 80, 90, 100]$ y $D = 5$ días ($A = 100, B = 550$):

| Iteración | $izq$ | $der$ | $mid$ | Días necesarios | ¿Factible? ($\le 5$) | Acción / Nuevo Rango |
|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| **1** | 100 | 550 | **325** | 2 | Sí | `der = 325` $\rightarrow$ [100, 325] |
| **2** | 100 | 325 | **212** | 3 | Sí | `der = 212` $\rightarrow$ [100, 212] |
| **3** | 100 | 212 | **156** | 5 | Sí | `der = 156` $\rightarrow$ [100, 156] |
| **4** | 100 | 156 | **128** | 6 | No | `izq = 129` $\rightarrow$ [129, 156] |
| **5** | 129 | 156 | **142** | 6 | No | `izq = 143` $\rightarrow$ [143, 156] |
| **6** | 143 | 156 | **149** | 6 | No | `izq = 150` $\rightarrow$ [150, 156] |
| **7** | 150 | 156 | **153** | 5 | Sí | `der = 153` $\rightarrow$ [150, 153] |
| **8** | 150 | 153 | **151** | 5 | Sí | `der = 151` $\rightarrow$ [150, 151] |
| **9** | 150 | 151 | **150** | 5 | Sí | `der = 150` $\rightarrow$ [150, 150] |

**Respuesta final**: $izq = der = 150$ kg.
