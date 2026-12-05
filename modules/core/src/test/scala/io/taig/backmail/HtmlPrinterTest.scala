package io.taig.backmail

import io.taig.backmail.Template.Block.Element.Alert
import io.taig.backmail.Template.Block.Element.Headline
import io.taig.backmail.Template.Block.Gutter
import io.taig.backmail.dsl.*
import munit.FunSuite

final class HtmlPrinterTest extends FunSuite:
  object TestPrinter extends HtmlPrinter:
    override protected def page(title: String, summary: Option[String], content: String): String =
      s"<title>$title</title>${summary.fold("")(value => s"<summary>$value</summary>")}<body>$content</body>"

    override protected def alert(variant: Alert.Variant, gutter: Gutter, content: String): String =
      s"""<alert variant="$variant" gutter="$gutter">$content</alert>"""

    override protected def button(href: String, gutter: Gutter, content: String): String =
      s"""<button href="$href" gutter="$gutter">$content</button>"""

    override protected def headline(level: Headline.Level, gutter: Gutter, content: String): String =
      s"""<h$level gutter="$gutter">$content</h$level>"""

    override protected def paragraph(gutter: Gutter, content: String): String =
      s"""<p gutter="$gutter">$content</p>"""

    override protected def section(gutter: Gutter, content: String): String =
      s"""<section gutter="$gutter">$content</section>"""

    override protected def link(href: String, content: String): String = s"""<a href="$href">$content</a>"""

    override protected def text(content: String): String = s"<span>$content</span>"

  test("print"):
    val sample = message(title = "Subject", summary = "Summary")(
      section(
        headline(level = 2)(text("Title")),
        paragraph(plain("Plaintext"), plain(" "), secret("Secret")),
        paragraph(link(href = attr(plain("?token="), secret("foobar")))("Hyperlink")),
        button(href = attr(plain("?token="), secret("foobar")))(text("Confirm email"))
      ),
      alert(variant = alert.variant.warning)(text(plain("Lorem "), plain("ipsum")))
    )

    val expected =
      "<title>Subject</title>" +
        "<summary>Summary</summary>" +
        "<body>" +
        """<section gutter="Large">""" +
        """<h2 gutter="Medium"><span>Title</span></h2>""" +
        """<p gutter="Medium"><span>Plaintext</span><span> </span><span>Secret</span></p>""" +
        """<p gutter="Medium"><a href="?token=foobar">Hyperlink</a></p>""" +
        """<button href="?token=foobar" gutter="None"><span>Confirm email</span></button>""" +
        "</section>" +
        """<alert variant="Warning" gutter="None"><span>Lorem ipsum</span></alert>""" +
        "</body>"

    assertEquals(obtained = TestPrinter.print(sample), expected)

  val unescaped = """<a b="c">&'"""

  val escaped = "&lt;a b=&quot;c&quot;&gt;&amp;&#39;"

  test("print escapes the title and the summary"):
    val sample = message(title = unescaped, summary = unescaped)()
    val expected = s"<title>$escaped</title><summary>$escaped</summary><body></body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print escapes plain and secret values in text"):
    val sample = message(title = "")(text(plain(unescaped), secret(unescaped)))
    val expected = s"<title></title><body><span>$escaped$escaped</span></body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print escapes plain and secret values in attributes"):
    val href = attr(plain(unescaped), secret(unescaped))
    val sample = message(title = "")(button(href)(), link(href)())
    val expected =
      s"""<title></title><body><button href="$escaped$escaped" gutter="None"></button><a href="$escaped$escaped"></a></body>"""
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print escapes an entity that is already part of a value"):
    val sample = message(title = "&amp;")()
    val expected = "<title>&amp;amp;</title><body></body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)
