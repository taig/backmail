package io.taig.backmail

import io.taig.backmail.Template.Block.Element.Alert
import io.taig.backmail.Template.Block.Element.Headline
import io.taig.backmail.Template.Block.Element.Paragraph
import io.taig.backmail.Template.Block.Gutter
import io.taig.backmail.dsl.*
import munit.FunSuite

final class HtmlPrinterTest extends FunSuite:
  object TestPrinter extends HtmlPrinter:
    override def page(
        title: String,
        summary: Option[String],
        label: Option[String],
        content: String,
        footer: Option[String]
    ): String =
      s"<title>$title</title>" +
        summary.fold("")(value => s"<summary>$value</summary>") +
        label.fold("")(value => s"<label>$value</label>") +
        s"<body>$content</body>" +
        footer.fold("")(value => s"<footer>$value</footer>")

    override def alert(variant: Alert.Variant, gutter: Gutter, content: String): String =
      s"""<alert variant="$variant" gutter="$gutter">$content</alert>"""

    override def button(href: String, gutter: Gutter, content: String): String =
      s"""<button href="$href" gutter="$gutter">$content</button>"""

    override def code(caption: String, gutter: Gutter, value: String): String =
      s"""<code caption="$caption" gutter="$gutter">$value</code>"""

    override def definitions(gutter: Gutter, items: List[(String, String)]): String =
      s"""<dl gutter="$gutter">${items.map((label, value) => s"<dt>$label</dt><dd>$value</dd>").mkString}</dl>"""

    override def divider(gutter: Gutter): String = s"""<hr gutter="$gutter">"""

    override def headline(level: Headline.Level, gutter: Gutter, content: String): String =
      s"""<h$level gutter="$gutter">$content</h$level>"""

    override def list(gutter: Gutter, items: List[String]): String =
      s"""<ul gutter="$gutter">${items.map(item => s"<li>$item</li>").mkString}</ul>"""

    override def paragraph(variant: Paragraph.Variant, gutter: Gutter, content: String): String =
      s"""<p variant="$variant" gutter="$gutter">$content</p>"""

    override def quote(label: String, gutter: Gutter, text: String): String =
      s"""<blockquote label="$label" gutter="$gutter">$text</blockquote>"""

    override def section(gutter: Gutter, content: String): String =
      s"""<section gutter="$gutter">$content</section>"""

    override def link(href: String, content: String): String = s"""<a href="$href">$content</a>"""

    override def strong(content: String): String = s"<strong>$content</strong>"

    override def text(content: String): String = s"<span>$content</span>"

  test("print"):
    val sample = message(title = "Subject", summary = Some("Summary"))(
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
        """<p variant="Default" gutter="Medium"><span>Plaintext</span><span> </span><span>Secret</span></p>""" +
        """<p variant="Default" gutter="Medium"><a href="?token=foobar">Hyperlink</a></p>""" +
        """<button href="?token=foobar" gutter="None"><span>Confirm email</span></button>""" +
        "</section>" +
        """<alert variant="Warning" gutter="None"><span>Lorem ipsum</span></alert>""" +
        "</body>"

    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands the label and the footer to the page"):
    val sample = message(
      title = "Subject",
      label = Some("Invitation"),
      footer = List(paragraph(gutter = gutter.none)(text("Why you got this email")))
    )(text("Body"))

    val expected =
      "<title>Subject</title>" +
        "<label>Invitation</label>" +
        "<body><span>Body</span></body>" +
        """<footer><p variant="Default" gutter="None"><span>Why you got this email</span></p></footer>"""

    assertEquals(obtained = TestPrinter.print(sample), expected)

  val unescaped = """<a b="c">&'"""

  val escaped = "&lt;a b=&quot;c&quot;&gt;&amp;&#39;"

  test("print escapes the title, the summary and the label"):
    val sample = message(title = unescaped, summary = Some(unescaped), label = Some(unescaped))()
    val expected = s"<title>$escaped</title><summary>$escaped</summary><label>$escaped</label><body></body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands a secret title, summary and label to the page in full, escaped"):
    val sample =
      message(title = secret(unescaped), summary = Some(secret(unescaped)), label = Some(secret(unescaped)))()
    val expected = s"<title>$escaped</title><summary>$escaped</summary><label>$escaped</label><body></body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands a title of plain and secret values to the page, escaped"):
    val sample = message(title = List(plain(unescaped), secret(unescaped)))()
    val expected = s"<title>$escaped$escaped</title><body></body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print escapes plain and secret values in the footer"):
    val sample = message(title = "", footer = List(text(plain(unescaped), secret(unescaped))))()
    val expected = s"<title></title><body></body><footer><span>$escaped$escaped</span></footer>"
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

  test("print hands strong text to the application, escaped"):
    val sample = message(title = "")(strong(plain(unescaped), secret(unescaped)))
    val expected = s"<title></title><body><strong>$escaped$escaped</strong></body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands the variant of a paragraph to the application"):
    val sample = message(title = "")(
      paragraph("Default"),
      paragraph(gutter = gutter.none, variant = paragraph.variant.note)("Note")
    )
    val expected =
      "<title></title><body>" +
        """<p variant="Default" gutter="Medium"><span>Default</span></p>""" +
        """<p variant="Note" gutter="None"><span>Note</span></p>""" +
        "</body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands a divider to the application"):
    val sample = message(title = "")(divider(), divider(gutter = gutter.large), text("Below"))
    val expected = """<title></title><body><hr gutter="Medium"><hr gutter="Large"><span>Below</span></body>"""
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands the items of a list to the application"):
    val sample = message(title = "")(list(gutter = gutter.small)(text("One"), strong(unescaped)), list(), text("Below"))
    val expected =
      "<title></title><body>" +
        s"""<ul gutter="Small"><li><span>One</span></li><li><strong>$escaped</strong></li></ul>""" +
        """<ul gutter="Medium"></ul>""" +
        "<span>Below</span>" +
        "</body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands the labels and values of definitions to the application, escaped"):
    val sample = message(title = "")(
      definitions(gutter = gutter.none)(
        definition("Requested by")("Jane Doe"),
        definition(unescaped)(plain(unescaped), secret(unescaped))
      )
    )
    val expected =
      "<title></title><body>" +
        """<dl gutter="None">""" +
        "<dt>Requested by</dt><dd>Jane Doe</dd>" +
        s"<dt>$escaped</dt><dd>$escaped$escaped</dd>" +
        "</dl>" +
        "</body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands the label and the text of a quote to the application, escaped, its line breaks kept"):
    val sample = message(title = "")(
      quote(label = unescaped)(plain(s"$unescaped\r\nsecond\n"), secret("third")),
      text("Below")
    )
    val expected =
      "<title></title><body>" +
        s"""<blockquote label="$escaped" gutter="Medium">$escaped<br>second<br>third</blockquote>""" +
        "<span>Below</span>" +
        "</body>"
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands the caption and the value of a code to the application, escaped and in full"):
    val sample = message(title = "")(code(caption = unescaped, gutter = gutter.large)(unescaped), text("Below"))
    val expected =
      s"""<title></title><body><code caption="$escaped" gutter="Large">$escaped</code><span>Below</span></body>"""
    assertEquals(obtained = TestPrinter.print(sample), expected)

  test("print hands no gutter to the last child of a container and to list items"):
    val sample = message(
      title = "",
      footer = List(paragraph("Footer"))
    )(section(paragraph("One"), paragraph("Two")), list(paragraph("Item")))
    val expected =
      "<title></title><body>" +
        """<section gutter="Large">""" +
        """<p variant="Default" gutter="Medium"><span>One</span></p>""" +
        """<p variant="Default" gutter="None"><span>Two</span></p>""" +
        "</section>" +
        """<ul gutter="None"><li><p variant="Default" gutter="None"><span>Item</span></p></li></ul>""" +
        "</body>" +
        """<footer><p variant="Default" gutter="None"><span>Footer</span></p></footer>"""
    assertEquals(obtained = TestPrinter.print(sample), expected)
