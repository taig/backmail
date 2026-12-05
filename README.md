# Backmail

[![backmail-core Scala version support](https://index.scala-lang.org/taig/backmail/backmail-core/latest.svg)](https://index.scala-lang.org/taig/backmail/backmail-core)

> Email templating utilities

## Motivation

Creating beautiful transactional HTML emails is usually a horrible experience. So we tend to resort to the HTML templating feature of our transactional email providers. But this comes with a price: we are getting vendor-locked, argument substituion is wonky and i18n becomes an even more difficult challenge than it already is. This library provides the fundamental building blocks to manage HTML emails in the backend.

## Installation

```sbt
libraryDependencies ++=
  "io.taig" %% "backmail-core" % "x.y.z" ::
  Nil
```

## Usage

This library provides data structures to describe emails. The provided printers can then be used to turn the email descriptions into plaintext emails, HTML emails or debug messages that hide secret values.

### Define an email

```scala
import io.taig.backmail.dsl.*

val myMessage = message(
  title = "Confirm your email",
  label = Some("Welcome"),
  footer = List(paragraph(text("You receive this email because you signed up.")))
)(
  headline(text("Almost there")),
  paragraph(text(plain("Plaintext"), plain(" "), secret("Secret"))),
  paragraph(gutter = gutter.small)(text("Lorem ipsum dolor sit amet.")),
  paragraph(text("Lorem ipsum dolor sit amet.")),
  button(href = attr(plain("?token="), secret("foobar")), gutter = gutter.medium)(text("Confirm email")),
  code(caption = "Or enter this code")("123456"),
  paragraph(text("Lorem ipsum dolor sit amet."))
)
```

The `label` is a short line shown above the title, and the `footer` holds the templates that belong under the main content, such as why the recipient got the email. Both are optional, and so is the `summary`, the preview text an inbox shows next to the title. The title, the summary and the label take a string, a value, or a list of values, so the part of one that is a code or an address can be marked secret, `title = List(plain("Your code is "), secret("123456"))`, and the debug printer masks only that part. The same goes for the caption of a code, the label of a quote and the label of a definition.

### Elements

| Element | DSL | Plaintext |
|---|---|---|
| Alert | `alert(variant = alert.variant.warning)(text("…"))` | between two `***` lines |
| Button | `button(href = attr("https://…"))(text("Confirm"))` | `Confirm:`, then the link on a line of its own |
| Code | `code(caption = "Your code")("123456")` | `Your code:`, then the code indented on a line of its own |
| Definitions | `definitions(definition("Requested by")("Jane Doe"))` | `Requested by: Jane Doe` lines |
| Divider | `divider()` | `---` |
| Headline | `headline(level = 2)(text("…"))` | `## …`, one `#` per level |
| List | `list(text("One"), text("Two"))` | `- One` lines |
| Paragraph | `paragraph(text("…"))`, or `paragraph(variant = paragraph.variant.note)(…)` for a smaller, secondary one | the text |
| Quote | `quote(label = "Jane Doe wrote")("Hello,\nthank you!")` | `Jane Doe wrote:`, then each line as `> …` |
| Section | `section(…)` | its children |
| Link | `link(href = attr("https://…"))("Open")` | `Open (https://…)` |
| Strong | `strong("important")` | the text |
| Text | `text("…")` | the text |

An alert, a section and each item of a list hold any templates, blocks included. A paragraph, a headline and a button hold inline templates only (text, strong text and links), so a block inside one of them does not compile. Codes, definitions, dividers and quotes hold no templates.

All block elements take a `gutter`, the space between them and whatever follows them in the same container. The last element of a container has none, so the container's own gutter takes over, and neither do the items of a list. In plaintext, every block starts and ends its own line, and a gutter of `none` is a line break. A code is secret, so the debug printer masks it, unless it is marked plain with `code(caption = "Your order", plain = true)("A-42")`. A quote keeps its line breaks.

### Print as plaintext

An HTML email should always have a plaintext fallback. This printer is intended to provide this email variant. It prints the label and the title, underlined with `=`, then the body, then the footer below a `--` line. Headlines are marked with one `#` per level.

```scala
import io.taig.backmail.*
PlaintextPrinter.print(myMessage)

val res0: String = Welcome
Confirm your email
==================

# Almost there

Plaintext Secret

Lorem ipsum dolor sit amet.
Lorem ipsum dolor sit amet.

Confirm email:
?token=foobar

Or enter this code:

    123456

Lorem ipsum dolor sit amet.

--
You receive this email because you signed up.
```

### Print as debug message

Print the email as a plaintext message with hidden secret values so it is safe to log. Every secret becomes `******`, whatever its length, so the log tells neither a secret nor how long it is.

```scala
import io.taig.backmail.*
DebugPrinter.print(myMessage)

val res1: String = Welcome
Confirm your email
==================

# Almost there

Plaintext ******

Lorem ipsum dolor sit amet.
Lorem ipsum dolor sit amet.

Confirm email:
?token=******

Or enter this code:

    ******

Lorem ipsum dolor sit amet.

--
You receive this email because you signed up.
```

### Print as HTML

Now this is where things get interesting:

1. Start by picking an HTML email templating generator of your choice (e.g. [Maizzle](https://maizzle.com) (recommended) or [Bootstrap Email](https://bootstrapemail.com))
2. Create a template that includes each element you use, such as a headline, a button and paragraphs of text
3. Use the generated HTML to implement a printer on top of `HtmlPrinter`

`HtmlPrinter` walks the message and escapes its values, in text as well as in attributes such as `href`. Your printer supplies the page around the content and the markup of each element. A list hands you the HTML of each item, definitions the label and the value of each, and a quote its text with its line breaks replaced by `<br>`. The page receives the label and the footer as well, and `footer` is `None` when the message has none. Each element receives its gutter already resolved, `None` for the last one in a container, so a bottom margin never adds up with the margin of its parent. Everything it receives can be placed into your HTML as it is, so don't escape it again. Secrets are printed in full. Note that an `href` is escaped, but its URL scheme is not checked.

```scala
import io.taig.backmail.*
import io.taig.backmail.Template.Block.Element.Alert
import io.taig.backmail.Template.Block.Element.Headline
import io.taig.backmail.Template.Block.Element.Paragraph
import io.taig.backmail.Template.Block.Gutter

object MyHtmlPrinter extends HtmlPrinter:
  override def page(
      title: String,
      summary: Option[String],
      label: Option[String],
      content: String,
      footer: Option[String]
  ): String =
    val preview = summary.fold("")(value => s"""<div style="display: none">$value</div>""")
    val labelHtml = label.fold("")(value => s"""<p class="label">$value</p>""")
    val footerHtml = footer.fold("")(value => s"""<footer>$value</footer>""")
    s"""<!doctype html><html><head><meta charset="utf-8"><title>$title</title></head><body>$preview$labelHtml<h1>$title</h1>$content$footerHtml</body></html>"""

  override def alert(variant: Alert.Variant, gutter: Gutter, content: String): String =
    s"""<div class="alert-${variant.toString.toLowerCase}" style="${margin(gutter)}">$content</div>"""

  override def button(href: String, gutter: Gutter, content: String): String =
    s"""<div style="${margin(gutter)}"><a class="button" href="$href">$content</a></div>"""

  override def code(caption: String, gutter: Gutter, value: String): String =
    s"""<div style="${margin(gutter)}"><p>$caption</p><p class="code">$value</p></div>"""

  override def definitions(gutter: Gutter, items: List[(String, String)]): String =
    val rows = items.map((label, value) => s"<dt>$label</dt><dd>$value</dd>").mkString
    s"""<dl style="${margin(gutter)}">$rows</dl>"""

  override def divider(gutter: Gutter): String = s"""<hr style="${margin(gutter)}">"""

  override def headline(level: Headline.Level, gutter: Gutter, content: String): String =
    s"""<h$level style="${margin(gutter)}">$content</h$level>"""

  override def list(gutter: Gutter, items: List[String]): String =
    s"""<ul style="${margin(gutter)}">${items.map(item => s"<li>$item</li>").mkString}</ul>"""

  override def paragraph(variant: Paragraph.Variant, gutter: Gutter, content: String): String =
    s"""<p class="${variant.toString.toLowerCase}" style="${margin(gutter)}">$content</p>"""

  override def quote(label: String, gutter: Gutter, text: String): String =
    s"""<div style="${margin(gutter)}"><p>$label</p><blockquote>$text</blockquote></div>"""

  override def section(gutter: Gutter, content: String): String =
    s"""<div style="${margin(gutter)}">$content</div>"""

  override def link(href: String, content: String): String = s"""<a href="$href">$content</a>"""

  override def strong(content: String): String = s"<strong>$content</strong>"

  override def text(content: String): String = content

  def margin(gutter: Gutter): String = gutter match
    case Gutter.None   => "margin: 0"
    case Gutter.Small  => "margin: 0 0 8px"
    case Gutter.Medium => "margin: 0 0 16px"
    case Gutter.Large  => "margin: 0 0 32px"

MyHtmlPrinter.print(myMessage)
```

If you need full control over the output, you can still extend `Printer` and write one from scratch.

## Disclaimer

This library was created to meet my personal needs and may lack features that are important to you. Contributions welcome (-:
