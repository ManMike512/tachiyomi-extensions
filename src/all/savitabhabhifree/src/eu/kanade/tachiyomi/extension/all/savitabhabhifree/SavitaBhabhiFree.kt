package eu.kanade.tachiyomi.extension.all.savitabhabhifree

import eu.kanade.tachiyomi.source.model.FilterList
import keiyoushi.annotation.Source
import keiyoushi.network.Fetch
import keiyoushi.network.get
import keiyoushi.source.KeiSource
import keiyoushi.source.model.MangasPage
import keiyoushi.source.model.Page
import keiyoushi.source.model.SChapter
import keiyoushi.source.model.SManga
import keiyoushi.source.model.SMangaUpdate
import keiyoushi.utils.asJsoup
import keiyoushi.utils.parseAs
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Response

@Source
abstract class SavitaBhabhiFree : KeiSource() {

    // The site only lists its comics by date
    override val supportsLatest = false

    override suspend fun getPopularMangaList(page: Int) = getComicList(page, "")

    override suspend fun getLatestMangaList(page: Int): MangasPage = throw UnsupportedOperationException()

    override suspend fun getSearchMangaList(page: Int, query: String, filters: FilterList) = getComicList(page, query)

    private suspend fun getComicList(page: Int, query: String): MangasPage {
        val response = getComics {
            addQueryParameter("per_page", "20")
            addQueryParameter("page", page.toString())
            if (query.isNotBlank()) addQueryParameter("search", query)
        }
        val totalPages = response.header("X-WP-TotalPages")!!.toInt()
        return MangasPage(response.parseAs<List<ComicDto>>().map { it.toSManga(baseUrl) }, page < totalPages)
    }

    override suspend fun getMangaByUrl(url: HttpUrl): SManga? {
        if (url.host.removePrefix("www.") != baseUrl.toHttpUrl().host.removePrefix("www.")) return null
        if (url.pathSegments[0] != "comic") return null
        val slug = url.pathSegments.getOrNull(1) ?: return null
        return getComic(slug)?.toSManga(baseUrl)?.apply { initialized = true }
    }

    override fun getMangaUrl(manga: SManga) = "$baseUrl/comic/${manga.url}/"

    override suspend fun getMangaUpdate(
        manga: SManga,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean,
    ): SMangaUpdate {
        val comic = getComic(manga.url)!!
        return SMangaUpdate(comic.toSManga(baseUrl), comic.toSChapters())
    }

    override fun getChapterUrl(chapter: SChapter) = "$baseUrl/comic/${chapter.url.substringBefore('/')}/"

    override suspend fun getPageList(chapter: SChapter): List<Page> {
        val language = if (chapter.url.endsWith("/hi")) "alt-lang" else "default-lang"
        return client.get(getChapterUrl(chapter), Fetch.DOCUMENT).asJsoup()
            .select("#unspliced-comic > .$language img")
            .mapIndexed { index, image -> Page(index, imageUrl = image.absUrl("src")) }
    }

    private suspend fun getComic(slug: String): ComicDto? = getComics { addQueryParameter("slug", slug) }
        .parseAs<List<ComicDto>>()
        .firstOrNull()

    private suspend fun getComics(query: HttpUrl.Builder.() -> Unit): Response {
        val url = "$baseUrl/wp-json/wp/v2/comic".toHttpUrl().newBuilder()
            .apply(query)
            .addQueryParameter("_embed", "wp:featuredmedia,wp:term")
            .addQueryParameter("_fields", "slug,title,excerpt,date_gmt,_links.wp:featuredmedia,_links.wp:term,_embedded")
            .build()
        return client.get(url, Fetch.XHR)
    }
}
