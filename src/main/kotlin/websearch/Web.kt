package websearch

import org.jsoup.Jsoup
import org.jsoup.nodes.Document

class URL(val url: String) {
  override fun toString(): String {
    return url
  }

  override fun equals(other: Any?): Boolean = other is URL && url == other.url

  fun download(): WebPage = WebPage(Jsoup.connect(url).get())
}

class WebPage(val document: Document) {

  fun extractWords(): List<String> {
    val text = (document.text().filter { it !in listOf('.', ',') }).lowercase()
    return text.split(" ").filter { it.isNotBlank() }
  }

  fun extractLinks(): List<URL> {
    return document.getElementsByTag("a").mapNotNull { it.attr("href") }
      .filter { it.startsWith("https://") || it.startsWith("http://") }
      .map { URL(it) }
  }
}
