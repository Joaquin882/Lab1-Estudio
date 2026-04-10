object Main {
  def main(args: Array[String]): Unit = {
    val header = s"Reddit Post Parser\n${"=" * 40}"

    val subscriptions: Option[List[String]] = FileIO.readSubscriptions()
    // subscriptions.getOrElse(Nil) → List("url1", "url2")   ← extrae el List de adentro del Some
    val allPosts: List[(String, String)] = subscriptions.getOrElse(Nil).map { url =>
      println(s"Fetching posts from: $url")
      val posts = FileIO.downloadFeed(url)
      (url, posts.getOrElse("")) // Extraemos el string ya que es un Option[String], osea queda en ->
    }

    val output = allPosts
      .map { case (url, posts) => Formatters.formatSubscription(url, posts) }
      .mkString("\n")

    println(output)
  }
}
