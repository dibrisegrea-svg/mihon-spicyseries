package eu.kanade.tachiyomi.extension.es.spicyseries

import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.source.model.SChapter
import eu.kanade.tachiyomi.source.model.Page
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.network.GET
import okhttp3.Request
import okhttp3.Response
import org.jsoup.nodes.Element

class SpicySeries : HttpSource() {
    override val name = "SpicySeries"
    override val baseUrl = "https://spicyseries.com"
    override val lang = "es"
    override val supportsLatest = true

    // 🔥 Series populares
    override fun popularMangaRequest(page: Int): Request {
        return GET("$baseUrl/series?page=$page")
    }

    override fun popularMangaParse(response: Response): List<SManga> {
        val document = response.asJsoup()
        return document.select("div.series-card").map { element ->
            SManga.create().apply {
                title = element.select("h2.series-title").text()
                thumbnail_url = element.select("img").attr("src")
                url = element.select("a").attr("href")
            }
        }
    }

    // 🔥 Últimas actualizaciones
    override fun latestUpdatesRequest(page: Int): Request {
        return GET("$baseUrl/series?sort=latest&page=$page")
    }

    override fun latestUpdatesParse(response: Response): List<SManga> {
        val document = response.asJsoup()
        return document.select("div.series-card").map { element ->
            SManga.create().apply {
                title = element.select("h2.series-title").text()
                thumbnail_url = element.select("img").attr("src")
                url = element.select("a").attr("href")
            }
        }
    }

    // 🔍 Búsqueda
    override fun searchMangaRequest(page: Int, query: String, filters: FilterList): Request {
        return GET("$baseUrl/search?q=$query&page=$page")
    }

    override fun searchMangaParse(response: Response): List<SManga> {
        val document = response.asJsoup()
        return document.select("div.series-card").map { element ->
            SManga.create().apply {
                title = element.select("h2.series-title").text()
                thumbnail_url = element.select("img").attr("src")
                url = element.select("a").attr("href")
            }
        }
    }

    // 📖 Detalles de la serie
    override fun mangaDetailsParse(response: Response): SManga {
        val document = response.asJsoup()
        return SManga.create().apply {
            title = document.select("h1.series-title").text()
            author = document.select("span.author").text()
            genre = document.select("div.genres a").joinToString { it.text() }
            description = document.select("div.series-description").text()
            thumbnail_url = document.select("div.cover img").attr("src")
        }
    }

    // 📚 Lista de capítulos
    override fun chapterListParse(response: Response): List<SChapter> {
        val document = response.asJsoup()
        return document.select("a.chapter-link").map { element ->
            SChapter.create().apply {
                name = element.text()
                url = element.attr("href")
            }
        }
    }

    // 📄 Páginas de cada capítulo
    override fun pageListParse(response: Response): List<Page> {
        val document = response.asJsoup()
        return document.select("div.page img").mapIndexed { i, element ->
            Page(i, "", element.attr("src"))
        }
    }

    override fun imageUrlParse(response: Response): String {
        return response.request.url.toString()
    }
}
