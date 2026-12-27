package eu.kanade.tachiyomi.extension.all.savitabhabhifree

import keiyoushi.source.model.SChapter
import keiyoushi.source.model.SManga
import keiyoushi.source.model.UpdateStrategy
import keiyoushi.utils.MarkdownDescription
import keiyoushi.utils.asJsoup
import keiyoushi.utils.tryParse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.jsoup.parser.Parser
import kotlin.time.Instant

@Serializable
class ComicDto(
    val slug: String,
    private val title: RenderedDto,
    private val excerpt: RenderedDto,
    @SerialName("date_gmt") private val dateGmt: String,
    @SerialName("_embedded") private val embedded: EmbeddedDto,
) {
    fun toSManga(baseUrl: String, episode: Int) = SManga(
        url = slug,
        title = "Episode $episode - ${Parser.unescapeEntities(title.rendered, false)}",
        thumbnailUrl = embedded.featuredMedia.firstOrNull()?.sourceUrl,
        status = SManga.Status.COMPLETED,
        contentRating = SManga.ContentRating.Adults,
        description = MarkdownDescription.Builder().description(excerpt.rendered.asJsoup(baseUrl).body()).build(),
        extraInfo = listOf(SManga.ExtraInfo("Characters", embedded.characters)),
        updateStrategy = UpdateStrategy.ONLY_FETCH_ONCE,
    )

    fun toSChapters(episode: Int) = listOf("en" to "English", "hi" to "Hindi").map { (language, name) ->
        SChapter(
            url = "$slug/$language",
            name = "Episode $episode - $name",
            number = episode.toDouble(),
            dateUpload = Instant.tryParse("${dateGmt}Z"),
            language = language,
        )
    }
}

@Serializable
class SlugDto(val slug: String)

@Serializable
class EmbeddedDto(
    @SerialName("wp:featuredmedia") val featuredMedia: List<MediaDto> = emptyList(),
    @SerialName("wp:term") private val terms: List<List<TermDto>> = emptyList(),
) {
    // The tags are only search keywords, so they aren't used as genres
    val characters get() = terms.flatten()
        .filter { it.taxonomy == "comic_characters" }
        .map { Parser.unescapeEntities(it.name, false) }
}

@Serializable
class MediaDto(@SerialName("source_url") val sourceUrl: String)

@Serializable
class TermDto(val name: String, val taxonomy: String)

@Serializable
class RenderedDto(val rendered: String)
