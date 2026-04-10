# Estudio Lab 1 Sintaxis
### Caso 1: map() cuando la funcion de adentro es simple ejemplo:

```scala    
val nums = list(1,2,3)
nums.map(x => x mod 2 == 0) // nums = list(2)
```
- hay un solo parámetro (x)
- hacés algo directo
- Se usa =>

### Caso 2: con pattern matching
```scala
val lista = List(Some(1), None, Some(3))

lista.map {
  case Some(x) => x
  case None => 0
}
```
- necesitás distinguir casos (Some / None)
- no alcanza con un x => ...
- Usás case
#### Porque {} ? 
- Cuando usás case, Scala espera una función definida por patrones, y eso se escribe con llaves

## Sintaxis Básica
### 1. Types and type aliases

```scala
type Subscription = (String, String) // tuple alias — access with ._1, ._2
type Post = (String, String, String, String)
```
### 2. Option — the core pattern for this lab
```scala
Some(value)   // wrapping a successful result
None          // representing failure/absence
opt.map(x => ...)         // transform if Some, pass through None
opt.flatMap(x => ...)     // use when the inner function also returns Option
opt.getOrElse(default)    // extract with fallback
```
### 3. Pattern matching
```scala
option match {
  case Some(x) => doSomething(x)
  case None    => fallback
}

// In map/collect with case:
list.map {
  case (name, url) => url    // destructuring a tuple
}
```
### 4. Higher-order functions on collections
```scala
list.map(f)         // transform each element
list.filter(pred)   // keep elements that satisfy predicate
list.flatMap(f)     // map + flatten (used when f returns a List)
list.foldLeft(init)((acc, x) => ...)  // accumulate into a single value
list.groupBy(f)     // group elements by a key
list.sortBy(f)      // sort by a key
```
### 5. String interpolation
```scala
s"Hello $name"
s"${"=" * 40}"   // expressions inside ${}
```
### 6. Case classes
```scala
case class Post(title: String, selftext: String, date: String, score: Int)
// automatically gives equals, toString, pattern matching
```

---

### De dónde sale ```data.children```?
#### Cuando hacés un request al feed de Reddit (ej: /r/scala/.json), la respuesta es algo así:
```JSON
{
  "kind": "Listing",
  "data": {
    "after": "...",
    "children": [
      {
        "kind": "t3",
        "data": {
          "title": "Post 1",
          "score": 100
        }
      },
      {
        "kind": "t3",
        "data": {
          "title": "Post 2",
          "score": 200
        }
      }
    ]
  }
}
```
#### Traducción mental
```JSON
  root
  └── data
        └── children  ← LISTA DE POSTS
            └── cada elemento tiene:
                  └── data ← EL POST REAL
```

- data → metadata del feed
- children → lista de posts
- child.data → el post en sí

### 3. Cómo acceder en Scala (json4s)
#### Paso 1: ir a children
```scala
val children = (json \ "data" \ "children")
```
- Esto te da un JValue que es una lista
#### Paso 2: convertir a lista
```scala
val posts = children.children
```
- Ahora tenés List[JValue]
#### Paso 3: agarrar cada post
```scala
val children = (json \ "data" \ "children")
```
- Ahora cada elemento es el JSON de un post