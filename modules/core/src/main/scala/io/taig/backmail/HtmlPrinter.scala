package io.taig.backmail

import io.taig.backmail.Template.Block
import io.taig.backmail.Template.Inline

/** A printer for HTML emails, to be completed with an application's markup
  *
  * Every `String` that `print` hands to the abstract methods is ready to be placed into HTML as it is: `content` is the
  * HTML of an element's children, all other values are escaped, safe to use in text and in quoted attributes. Secrets
  * are printed in full.
  */
abstract class HtmlPrinter extends Printer:
  final override def print(email: Message): String =
    page(
      escape(email.title),
      email.summary.map(escape),
      email.label.map(escape),
      printTemplates(email.body),
      Option.when(email.footer.nonEmpty)(printTemplates(email.footer))
    )

  /** @param label
    *   a short line to show above the title
    * @param footer
    *   the HTML of the templates that belong under the content, if there are any
    */
  def page(
      title: String,
      summary: Option[String],
      label: Option[String],
      content: String,
      footer: Option[String]
  ): String

  def alert(variant: Block.Element.Alert.Variant, gutter: Block.Gutter, content: String): String

  def button(href: String, gutter: Block.Gutter, content: String): String

  def headline(level: Block.Element.Headline.Level, gutter: Block.Gutter, content: String): String

  def paragraph(gutter: Block.Gutter, content: String): String

  def section(gutter: Block.Gutter, content: String): String

  def link(href: String, content: String): String

  def text(content: String): String

  final def printTemplates(templates: List[Template]): String = templates.map(printTemplate).mkString

  final def printTemplate(template: Template): String = template match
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

  final def printValues(values: List[Value]): String = values.map(printValue).mkString

  final def printValue(value: Value): String = value match
    case Value.Plain(value)  => escape(value)
    case Value.Secret(value) => escape(value)

  final def escape(value: String): String = value.flatMap:
    case '&'       => "&amp;"
    case '<'       => "&lt;"
    case '>'       => "&gt;"
    case '"'       => "&quot;"
    case '\''      => "&#39;"
    case character => character.toString
