# Backmail

[![backmail Scala version support](https://index.scala-lang.org/taig/backmail/backmail/latest.svg)](https://index.scala-lang.org/taig/backmail/backmail)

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

val myMessage = message(title = "Title")(
  headline(text("Title")),
  paragraph(text(plain("Plaintext"), plain(" "), secret("Secret"))),
  paragraph(gutter = gutter.small)(text("Lorem ipsum dolor sit amet.")),
  paragraph(text("Lorem ipsum dolor sit amet.")),
  button(href = attr(plain("?token="), secret("foobar")), gutter = gutter.medium)(text("Confirm email")),
  paragraph(text("Lorem ipsum dolor sit amet."))
)
```

### Print as plaintext

An HTML email should always have a plaintext fallback. This printer is intended to provide this email variant.

```scala
import io.taig.backmail.*
PlaintextPrinter.print(myMessage)

val res0: String = Title

Plaintext Secret

Lorem ipsum dolor sit amet.
Lorem ipsum dolor sit amet.

Confirm email: ?token=foobar

Lorem ipsum dolor sit amet.
```

### Print as debug message

Print the email as a plaintext message with hidden secret values so it is safe to log.

```scala
import io.taig.backmail.*
DebugPrinter.print(myMessage)

val res1: String = Title

Plaintext ******

Lorem ipsum dolor sit amet.
Lorem ipsum dolor sit amet.

Confirm email: ?token=******

Lorem ipsum dolor sit amet.
```

### Print as HTML

Now this is where things get interesting:

1. Start by picking an HTML email templating generator of your choice (e.g. [Maizzle](https://maizzle.com) (recommended) or [Bootstrap Email](https://bootstrapemail.com))
2. Create a template that includes a headline, a button and paragraphs of text
3. Use the generated HTML to implement a printer on top of `HtmlPrinter`

`HtmlPrinter` walks the message and escapes its values, in text as well as in attributes such as `href`. Your printer supplies the page around the content and the markup of each element. Everything it receives can be placed into your HTML as it is, so don't escape it again. Secrets are printed in full. Note that an `href` is escaped, but its URL scheme is not checked.

```scala
import io.taig.backmail.*
import io.taig.backmail.Template.Block.Element.Alert
import io.taig.backmail.Template.Block.Element.Headline
import io.taig.backmail.Template.Block.Gutter

object MyHtmlPrinter extends HtmlPrinter:
  override protected def page(title: String, summary: Option[String], content: String): String =
    val preview = summary.fold("")(value => s"""<div style="display: none">$value</div>""")
    s"""<!doctype html><html><head><meta charset="utf-8"><title>$title</title></head><body>$preview$content</body></html>"""

  override protected def alert(variant: Alert.Variant, gutter: Gutter, content: String): String =
    s"""<div class="alert-${variant.toString.toLowerCase}" style="${margin(gutter)}">$content</div>"""

  override protected def button(href: String, gutter: Gutter, content: String): String =
    s"""<div style="${margin(gutter)}"><a class="button" href="$href">$content</a></div>"""

  override protected def headline(level: Headline.Level, gutter: Gutter, content: String): String =
    s"""<h$level style="${margin(gutter)}">$content</h$level>"""

  override protected def paragraph(gutter: Gutter, content: String): String =
    s"""<p style="${margin(gutter)}">$content</p>"""

  override protected def section(gutter: Gutter, content: String): String =
    s"""<div style="${margin(gutter)}">$content</div>"""

  override protected def link(href: String, content: String): String = s"""<a href="$href">$content</a>"""

  override protected def text(content: String): String = content

  private def margin(gutter: Gutter): String = gutter match
    case Gutter.None   => "margin: 0"
    case Gutter.Small  => "margin: 0 0 8px"
    case Gutter.Medium => "margin: 0 0 16px"
    case Gutter.Large  => "margin: 0 0 32px"

MyHtmlPrinter.print(myMessage)
```

If you need full control over the output, you can still extend `Printer` and write one from scratch.

## Disclaimer

This library was created to meet my personal needs and may lack features that are important to you. Contributions welcome (-:
