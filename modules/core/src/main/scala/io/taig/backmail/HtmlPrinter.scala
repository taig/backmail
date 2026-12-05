package io.taig.backmail

import io.taig.backmail.Template.Block
import io.taig.backmail.Template.Inline

/** A printer for HTML emails, to be completed with an application's markup
  *
  * Every `String` that `print` hands to the abstract methods is ready to be placed into HTML as it is: `content` is the
  * HTML of an element's children, all other values are escaped, safe to use in text and in quoted attributes. Secrets
  * are printed in full. Each block receives the gutter that `Spacing` resolves for it, so the last block of a container
  * and the items of a list receive none.
  */
abstract class HtmlPrinter extends Printer:
  final override def print(email: Message): String =
    page(
      printValues(email.title),
      email.summary.map(printValues),
      email.label.map(printValues),
      printTemplates(Spacing.resolve(email.body)),
      Option.when(email.footer.nonEmpty)(printTemplates(Spacing.resolve(email.footer)))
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

  def code(caption: String, gutter: Block.Gutter, value: String): String

  /** @param items
    *   the label and the value of each definition
    */
  def definitions(gutter: Block.Gutter, items: List[(String, String)]): String

  def divider(gutter: Block.Gutter): String

  def headline(level: Block.Element.Headline.Level, gutter: Block.Gutter, content: String): String

  /** @param items
    *   the HTML of each item
    */
  def list(gutter: Block.Gutter, items: List[String]): String

  def paragraph(variant: Block.Element.Paragraph.Variant, gutter: Block.Gutter, content: String): String

  /** @param text
    *   the quoted text, its line breaks replaced by `<br>`
    */
  def quote(label: String, gutter: Block.Gutter, text: String): String

  def section(gutter: Block.Gutter, content: String): String

  def link(href: String, content: String): String

  def strong(content: String): String

  def text(content: String): String

  final def printTemplates(templates: List[Template]): String = templates.map(printTemplate).mkString

  final def printTemplate(template: Template): String = template match
    case Block(gutter, element) =>
      element match
        case Block.Element.Alert(variant, children) => alert(variant, gutter, printTemplates(children))
        case Block.Element.Button(href, children) => button(printValues(href.toList), gutter, printTemplates(children))
        case Block.Element.Code(caption, value)   => code(printValues(caption), gutter, printValue(value))
        case Block.Element.Definitions(items)     =>
          definitions(gutter, items.map(item => (printValues(item.label), printValues(item.value))))
        case Block.Element.Divider                      => divider(gutter)
        case Block.Element.Headline(level, children)    => headline(level, gutter, printTemplates(children))
        case Block.Element.List(items)                  => list(gutter, items.map(printTemplate))
        case Block.Element.Paragraph(variant, children) => paragraph(variant, gutter, printTemplates(children))
        case Block.Element.Quote(label, text)           =>
          quote(printValues(label), gutter, printValues(text).replaceAll("\r\n|\r|\n", "<br>"))
        case Block.Element.Section(children) => section(gutter, printTemplates(children))
    case Inline(children, element) =>
      val content = printValues(children)

      element match
        case Inline.Element.Link(href) => link(printValues(href.toList), content)
        case Inline.Element.Strong     => strong(content)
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
