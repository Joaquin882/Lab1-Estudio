import scala.io.Source
import org.json4s._
import org.json4s.jackson.JsonMethods._
import scala.io.Source
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object FileIO {
  case class SubscriptionJSON(name: String, url: String) // Defino la clase
  // Tipos
  type Subscription = (String, String)// (subredditName, url)
  type Post = (String, String, String, String) // (subreddit, title, selftext,)
  
  implicit val formats = org.json4s.DefaultFormats // Esto es “configuración” para que la librería sepa cómo convertir JSON → objetos.
  
  // Pure function to read subscriptions from a JSON file
  def readSubscriptions(): Option[List[String]] = {
    loadSubscription("subscriptions.json") match {
      case Some(subscription) => Some(subscription.map{ 
        case (_, url) => url})
        case _ => None
    }

  }
  // Lee un archivo, puede salir mal, entonces devuelve un Option
  def readFile(path: String): Option[String] = {
    try { 
      val source = Source.fromFile(path) // Source.fromFile devuelve la fuente y lo convierte a string
      val content = source.mkString
      source.close()
      Some(content) // Devuelvo el Contenido como Some ya que Option espera algo de tipo Some (valor válido)
    } catch {
      case _: Exception => None
    }
  }
  //  Carga una subscripción
  def loadSubscription(path: String): Option[List[Subscription]] = {
      readFile(path) match {
        case Some(content) => parserSubscriptions(content) // le paso el contenido del archivo
        case _ => None
      }
  }
  // Parsea las subs y las mete en una lista
  def parserSubscriptions(source: String): Option[List[Subscription]] = {
    try {
      val parsed = parse(source).extract[List[SubscriptionJSON]] // Convierte el String en algo interno (AST de JSON) y .extract[ tranforma a lista de subscripciones 
      Some(parsed.map(s => (s.name,s.url))) 
    } catch {
      case _ : Exception => None
    }
  }

  // Pure function to download JSON feed from a URL
  def downloadFeed(url: String): Option[String] = {
    try {
      val source = Source.fromURL(url)
      val content = source.mkString
      source.close()
      Some(content) // Retorno valor valido que espera Option
    } catch {
      case _: Exception => None  // Retorno valor no valido
    }
  }
  // A partir de cada URL que descargaron en el ejercicio 1, ahora tienen que obtener la lista de posts. 

  // Parsear el JSON del feed (downloadFeed)
  def parseFeed(json: String): Option[JValue] = {
    implicit val formats = DefaultFormats
    try {
      val parsed = parse(json) // Transforma string a arboles para poder navegar
      Some(parsed)
    } catch {
      case _: Exception => None 
    } 
  }
  // Navegar el JSON y obtener los posts crudos
  def extractPostList(json: JValue): List[JValue] = {
    (json \ "data" \ "children").children // Devuelve una lista de posts, metodo .children Convierte ese JValue en: List[JValue] para operar con map
  }
  // Extraer los campos de cada post, procesa un solo post
  def extractPostFields(postJson: JValue): Option[(String, String, String, Double)] = {
    implicit val formats = DefaultFormats
    try {
      val data = postJson \ "data"
      val subreddit = (data \ "subreddit").extract[String] 
      val title = (data \ "title").extract[String] // Extraemos el titulo del post
      val selftext = (data \ "selftext").extract[String] // Extraemos el selftext
      val author = (data \ "author").extract[String]
      val created_utc = (data \ "created_utc").extract[Double] // Extraemos el created_utc 
      Some((subreddit, title, selftext, created_utc))
    } catch {
      case _: Exception => None
    }
    
  }
  // Convertir la fecha a un formato estándar (canonicalización)
 def formatDate(timestamp: Double): String = {
  val instant = Instant.ofEpochSecond(timestamp.toLong)
  val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
  formatter.withZone(ZoneId.systemDefault()).format(instant)
}
  def toPost(data: (String, String, String, Double)): Post = {
    val (subreddit, title, selftext, created_utc) = data
    (subreddit, title, selftext, formatDate(created_utc))
  }
  // Procesar un feed completo: parse → extract lista → map extract → map build Post
  def processFeed(json: String): List[Post] = {
    parseFeed(json)
      .map(extractPostList) // Devuelve una List[JValue]
      .getOrElse(Nil) // 
      .flatMap(extractPostFields)
      .map(toPost)
  }

def getAllPosts(urls: List[String]): List[Post] = {
  urls.flatMap { url =>
    downloadFeed(url)
      .flatMap(processFeed)   // Option[String] → Option[List[Post]] sin el flatMap tendriamos listas anidadas. Option[List[List[Post]]]
      .getOrElse(Nil)         // List[Post]
  }
}
}