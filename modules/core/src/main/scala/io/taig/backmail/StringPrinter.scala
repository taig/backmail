package io.taig.backmail

import io.taig.backmail.Template.Block
import io.taig.backmail.Template.Inline
import io.taig.backmail.Template.Inline.Element

import scala.annotation.targetName

abstract class StringPrinter extends Printer:
  /** The label and the title, then the body, then the footer, set apart by a rule */
  override def print(email: Message): String =
    val header = (email.label.toList :+ email.title).filter(_.nonEmpty).mkString("\n")
    val body = stripTrailingGutter(print(email.body))
    val footer = Option(stripTrailingGutter(print(email.footer))).filter(_.nonEmpty).map(value => s"---\n\n$value")
    (List(header, body) ++ footer).filter(_.nonEmpty).mkString("\n\n")

  /** Drops the line breaks that the gutter of the last template leaves at the end */
  final def stripTrailingGutter(value: String): String = value.substring(0, value.lastIndexWhere(_ != '\n') + 1)

  final def print(template: Template): String = template match
    case Block(children, gutter, element) => print(element, gutter, children)
    case Inline(children, element)        => print(element, children)

  final def print(element: Template.Block.Element, gutter: Template.Block.Gutter, children: List[Template]): String =
    val tag = element match
      case Template.Block.Element.Alert(_) =>
        s"""***
           |${print(children)}
           |***""".stripMargin
      case Template.Block.Element.Button(href)         => s"${print(children)}: ${print(href)}"
      case Template.Block.Element.Code(caption, value) =>
        (print(caption) :: print(value) :: Nil).filter(_.nonEmpty).mkString("\n")
      case Template.Block.Element.Definitions(items) =>
        items.map(item => s"${print(item.label)}: ${print(item.value)}").mkString("\n")
      case Template.Block.Element.Divider         => "---"
      case Template.Block.Element.Headline(level) => s"${"#" * level} ${print(children)}"
      case Template.Block.Element.List            =>
        children.map(child => "- " + stripTrailingGutter(print(child)).replaceAll("\n(?=.)", "\n  ")).mkString("\n")
      case Template.Block.Element.Paragraph(_)       => print(children)
      case Template.Block.Element.Quote(label, text) =>
        val lines = print(text).split("\r\n|\r|\n", -1).toList.map(line => if line.isEmpty then ">" else s"> $line")
        (print(label) :: lines).filter(_.nonEmpty).mkString("\n")
      case Template.Block.Element.Section => print(children)

    tag + print(gutter)

  final def print(element: Template.Inline.Element, children: List[Value]): String = element match
    case Element.Link(href) => s"${print(children)} (${print(href)})"
    case Element.Strong     => print(children)
    case Element.Text       => print(children)

  final def print(gutter: Template.Block.Gutter): String = gutter match
    case Template.Block.Gutter.None   => ""
    case Template.Block.Gutter.Small  => "\n"
    case Template.Block.Gutter.Medium => "\n\n"
    case Template.Block.Gutter.Large  => "\n\n\n"

  @targetName("printTemplates")
  final def print(children: List[Template]): String = children.map(print).mkString

  @targetName("printValues")
  final def print(children: List[Value]): String = children.map(print).mkString

  @targetName("printAttribute")
  final def print(attribute: Attribute): String = attribute.toList.map(print).mkString

  def print(value: Value): String
