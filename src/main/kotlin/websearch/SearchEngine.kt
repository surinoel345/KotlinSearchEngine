package websearch

class SearchEngine (val map: Map<URL, WebPage>) {
  val index: MutableMap<String, List<SearchResult>> = mutableMapOf()

  fun compileIndex() {
    val pairs = map.flatMap { item -> item.value.extractWords().map { item.key to it} } .groupBy({ it.second })
    fun rank(urls: List<URL>) : List<SearchResult> = urls.groupingBy {it}
      .eachCount().map { SearchResult(it.key, it.value) }
      .sortedByDescending { it.numRefs }
    for ((word, urlPairs) in pairs) {
      val urls = urlPairs.map { it.first }
      index[word] = rank(urls)
    }
    // index.putAll(
    //        pairs.mapValues { (_, urlPairs) ->
    //            rank(urlPairs.map { it.first })
    //        }
  }

  fun searchFor(query:String): SearchResultsSummary {
    return SearchResultsSummary(query,index.get(query) ?: emptyList())
  }
}

class SearchResult (val url: URL, val numRefs: Int) {}

class SearchResultsSummary (val query:String, val results:List<SearchResult>) {
  override fun toString() = "Results for $query:\n" + results.joinToString("\n") { " ${it.url} - ${it.numRefs} references" }
}
