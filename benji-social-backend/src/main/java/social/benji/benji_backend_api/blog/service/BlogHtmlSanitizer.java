package social.benji.benji_backend_api.blog.service;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

/**
 * Sanitizes blog post HTML at the write boundary. Only administrators can
 * create or edit posts, but the stored body is rendered on public pages, so
 * scripts, event handlers, unsafe URLs, forms and inline styles are stripped
 * before persistence. Tag and attribute coverage mirrors the frontend
 * sanitizer in {@code features/blog/lib/html.ts}.
 */
@Component
public class BlogHtmlSanitizer {

    private static final Safelist BLOG_HTML = Safelist.relaxed()
            .addTags("hr", "s", "del", "ins", "mark", "figure", "figcaption",
                    "video", "audio", "source")
            .addAttributes("a", "target", "rel")
            .addAttributes("img", "loading")
            .addAttributes("video", "src", "controls", "poster", "preload", "width", "height")
            .addAttributes("audio", "src", "controls", "preload")
            .addAttributes("source", "src", "type")
            .addAttributes(":all", "dir", "lang")
            .addProtocols("a", "href", "tel")
            .addProtocols("video", "src", "http", "https")
            .addProtocols("audio", "src", "http", "https")
            .addProtocols("source", "src", "http", "https")
            .preserveRelativeLinks(true);

    private static final Document.OutputSettings OUTPUT_SETTINGS =
            new Document.OutputSettings().prettyPrint(false);

    /**
     * Base URI used only to resolve relative links during the protocol check.
     * With {@code preserveRelativeLinks(true)} the stored attribute stays
     * relative; it is never rewritten to this base.
     */
    private static final String RESOLUTION_BASE_URI = "https://benji.social/";

    /**
     * Extracts visible text from a stored body (HTML or legacy markdown/plain
     * text) for excerpts and reading-time estimation.
     */
    public String toPlainText(String content) {
        if (content == null || content.isBlank()) {
            return "";
        }
        return Jsoup.parse(content).text();
    }

    /**
     * Returns an allowlisted HTML fragment. Plain text passes through intact;
     * unsafe markup is dropped. {@code target="_blank"} links receive a safe
     * {@code rel} attribute.
     */
    public String sanitize(String html) {
        if (html == null || html.isBlank()) {
            return html;
        }
        String cleaned = Jsoup.clean(html, RESOLUTION_BASE_URI, BLOG_HTML, OUTPUT_SETTINGS);
        Document document = Jsoup.parseBodyFragment(cleaned);
        document.outputSettings().prettyPrint(false);
        for (Element link : document.select("a[target=_blank]")) {
            Set<String> rels = new LinkedHashSet<>();
            for (String rel : Arrays.asList(link.attr("rel").split("\\s+"))) {
                if (!rel.isBlank()) {
                    rels.add(rel);
                }
            }
            rels.add("noopener");
            rels.add("noreferrer");
            link.attr("rel", String.join(" ", rels));
        }
        return document.body().html();
    }
}