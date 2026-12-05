package io.taig.backmail

import io.taig.backmail.Template.Block
import io.taig.backmail.Template.Inline

/** A printer for HTML emails, to be completed with an application's markup
  *
  * Every `String` handed to the abstract methods is ready to be placed into HTML as it is: `content` is the HTML of an
  * element's children, all other values are escaped, safe to use in text and in quoted attributes. Secrets are printed
  * in full.
  */
abstract class HtmlPrinter extends Printer:
  final override def print(email: Message): String =
    page(escape(email.title), email.summary.map(escape), printTemplates(email.body))

  protected def page(title: String, summary: Option[String], content: String): String

  protected def alert(variant: Block.Element.Alert.Variant, gutter: Block.Gutter, content: String): String

  protected def button(href: String, gutter: Block.Gutter, content: String): String

  protected def headline(level: Block.Element.Headline.Level, gutter: Block.Gutter, content: String): String

  protected def paragraph(gutter: Block.Gutter, content: String): String

  protected def section(gutter: Block.Gutter, content: String): String

  protected def link(href: String, content: String): String

  protected def text(content: String): String

  private def printTemplates(templates: List[Template]): String = templates.map(printTemplate).mkString

  private def printTemplate(template: Template): String = template match
    case Block(children, gutter, element) =>
      val content = printTemplates(children)

      element match
        case Block.Element.Alert(variant)  => alert(variant, gutter, content)
        case Block.Element.Button(href)    => button(printValues(href.toList), gutter, content)
        case Block.Element.Headline(level) => headline(level, gutter, content)
        case Block.Element.Paragraph       => paragraph(gutter, content)
        case Block.Element.Section         => section(gutter, content)
    case Inline(children, element) =>
      val content = printValues(children)

      element match
        case Inline.Element.Link(href) => link(printValues(href.toList), content)
        case Inline.Element.Text       => text(content)

  private def printValues(values: List[Value]): String = values.map(printValue).mkString

  private def printValue(value: Value): String = value match
    case Value.Plain(value)  => escape(value)
    case Value.Secret(value) => escape(value)

  private def escape(value: String): String = value.flatMap:
    case '&'       => "&amp;"
    case '<'       => "&lt;"
    case '>'       => "&gt;"
    case '"'       => "&quot;"
    case '\''      => "&#39;"
    case character => character.toString
