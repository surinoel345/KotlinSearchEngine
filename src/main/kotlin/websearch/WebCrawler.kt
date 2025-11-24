package websearch

class WebCrawler(val start: URL) {
  private val max:Int = 10

  val downloaded = mutableMapOf<URL, WebPage>()
  val failed = mutableSetOf<URL>()

  fun run() {

    val queue = mutableListOf(start)

    while (downloaded.size < max) {

      val current = queue.removeAt(0)

      if (current in downloaded || current in failed) continue

      try {
        downloaded[current] = current.download()

        for (link in current.download().extractLinks()) {
          if (link !in downloaded && link !in failed) queue.add(link)
        }

      } catch (e: Exception) {
        failed.add(current)
        println("Failed to download $current: ${e.message}")
      }

    }
  }

  fun dump(): Map<URL, WebPage> = downloaded

}

fun main() {
  val crawler = WebCrawler(URL("http://www.bbc.co.uk"))
  crawler.run()
  val searchEngine = SearchEngine(crawler.dump())
  searchEngine.compileIndex()
  println(searchEngine.searchFor("news"))
}