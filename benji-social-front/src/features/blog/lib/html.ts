import DOMPurify, { type Config } from "isomorphic-dompurify";

/**
 * Allowlist for blog post HTML. Only semantic content markup is kept:
 * scripts, forms, iframes, event handlers, inline styles and unsafe URLs are
 * stripped before rendering, so pasted HTML can be shown via
 * `dangerouslySetInnerHTML` without opening an XSS path.
 */
const SANITIZE_CONFIG: Config = {
  ALLOWED_TAGS: [
    "h1",
    "h2",
    "h3",
    "h4",
    "h5",
    "h6",
    "p",
    "br",
    "hr",
    "div",
    "span",
    "strong",
    "b",
    "em",
    "i",
    "u",
    "s",
    "strike",
    "del",
    "ins",
    "mark",
    "small",
    "sub",
    "sup",
    "blockquote",
    "pre",
    "code",
    "ul",
    "ol",
    "li",
    "a",
    "img",
    "figure",
    "figcaption",
    "cite",
    "q",
    "dl",
    "dt",
    "dd",
    "table",
    "colgroup",
    "col",
    "thead",
    "tbody",
    "tfoot",
    "tr",
    "th",
    "td",
    "caption",
    "video",
    "audio",
    "source",
  ],
  ALLOWED_ATTR: [
    "href",
    "target",
    "rel",
    "title",
    "src",
    "alt",
    "width",
    "height",
    "loading",
    "colspan",
    "rowspan",
    "scope",
    "controls",
    "poster",
    "preload",
    "type",
    "dir",
    "lang",
  ],
  ALLOW_DATA_ATTR: false,
  ALLOW_ARIA_ATTR: false,
  ALLOW_UNKNOWN_PROTOCOLS: false,
  FORBID_TAGS: [
    "script",
    "style",
    "iframe",
    "object",
    "embed",
    "form",
    "input",
    "button",
    "textarea",
    "select",
    "meta",
    "link",
    "base",
  ],
};

// Links that open a new tab must not expose the opener window.
DOMPurify.addHook("afterSanitizeAttributes", (node) => {
  if (node.tagName === "A" && node.getAttribute("target") === "_blank") {
    node.setAttribute("rel", "noopener noreferrer");
  }
});

/** Sanitizes blog post HTML for safe rendering. */
export function sanitizePostHtml(html: string): string {
  if (!html) {
    return "";
  }
  return DOMPurify.sanitize(html, SANITIZE_CONFIG);
}

/** True when the content includes at least one recognized HTML tag. */
export function hasHtmlTags(content: string): boolean {
  return /<\/?(?:a|b|blockquote|br|caption|cite|code|col|colgroup|dd|del|div|dl|dt|em|figcaption|figure|h[1-6]|hr|i|img|ins|li|mark|ol|p|pre|q|s|small|span|source|strike|strong|sub|sup|table|tbody|td|tfoot|th|thead|tr|u|ul|video|audio)\b[^>]*>/i.test(
    content,
  );
}

/**
 * Converts blog post HTML to a single-line plain-text preview (used by cards
 * when a post has no excerpt). Falls back to a regex strip during SSR where
 * DOMParser is not available.
 */
export function stripPostHtml(html: string | null | undefined): string {
  if (!html) {
    return "";
  }
  if (typeof DOMParser !== "undefined") {
    const doc = new DOMParser().parseFromString(html, "text/html");
    return (doc.body.textContent ?? "").replace(/\s+/g, " ").trim();
  }
  return html
    .replace(/<[^>]*>/g, " ")
    .replace(/&nbsp;/gi, " ")
    .replace(/&amp;/gi, "&")
    .replace(/&lt;/gi, "<")
    .replace(/&gt;/gi, ">")
    .replace(/&quot;/gi, '"')
    .replace(/&#39;|&apos;/gi, "'")
    .replace(/\s+/g, " ")
    .trim();
}