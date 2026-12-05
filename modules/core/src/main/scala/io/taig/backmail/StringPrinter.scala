package io.taig.backmail

import io.taig.backmail.Template.Block
import io.taig.backmail.Template.Inline
import io.taig.backmail.Template.Inline.Element

import scala.annotation.targetName

abstract class StringPrinter extends Printer:
  /** The label and the underlined title, then the body, then the footer under a `--` line */
  override def print(email: Message): String =
    val title = Option(print(email.title)).filter(_.nonEmpty).map(underline)
    val header = (email.label.map(print).filter(_.nonEmpty) ++ title).mkString("\n")
    val body = print(Spacing.resolve(email.body))
    val footer = Option(print(Spacing.resolve(email.footer))).filter(_.nonEmpty).map(value => s"--\n$value")
    (List(header, body) ++ footer).filter(_.nonEmpty).mkString("\n\n")

  /** A line of `=` under the title, as long as the title but no longer than 48 characters */
  final def underline(title: String): String =
    s"$title\n${"=" * math.min(title.codePointCount(0, title.length), 48)}"

  /** The lines of a value, whichever line breaks it uses, keeping empty ones */
  final def lines(value: String): List[String] = value.split("\r\n|\r|\n", -1).toList

  final def print(template: Template): String = template match
    case Block(_, element)         => print(element)
    case Inline(children, element) => print(element, children)

  final def print(element: Template.Block.Element): String = element match
    case Template.Block.Element.Alert(_, children) =>
      s"""***
         |${print(children)}
         |***""".stripMargin
    case Template.Block.Element.Button(href, children) => s"${print(children)}:\n${print(href)}"
    case Template.Block.Element.Code(caption, value)   =>
      val code = lines(print(value)).map(line => if line.isEmpty then line else s"    $line").mkString("\n")
      Option(print(caption)).filter(_.nonEmpty).fold(code)(caption => s"$caption:\n\n$code")
    case Template.Block.Element.Definitions(items) =>
      items.map(item => s"${print(item.label)}: ${print(item.value)}").mkString("\n")
    case Template.Block.Element.Divider                   => "---"
    case Template.Block.Element.Headline(level, children) => s"${"#" * level} ${print(children)}"
    case Template.Block.Element.List(items)               =>
      items.map(item => "- " + print(item).replaceAll("\n(?=.)", "\n  ")).mkString("\n")
    case Template.Block.Element.Paragraph(_, children) => print(children)
    case Template.Block.Element.Quote(label, text)     =>
      val quoted = lines(print(text)).map(line => if line.isEmpty then ">" else s"> $line")
      (Option(print(label)).filter(_.nonEmpty).map(_ + ":") ++: quoted).mkString("\n")
    case Template.Block.Element.Section(children) => print(children)

  final def print(element: Template.Inline.Element, children: List[Value]): String = element match
    case Element.Link(href) => s"${print(children)} (${print(href)})"
    case Element.Strong     => print(children)
    case Element.Text       => print(children)

  /** What goes between two templates of the same container: inline templates flow, a block has a line of its own */
  final def separator(template: Template, next: Template): String = (template, next) match
    case (Block(gutter, _), _)  => print(gutter)
    case (_: Inline, _: Block)  => "\n"
    case (_: Inline, _: Inline) => ""

  final def print(gutter: Template.Block.Gutter): String = gutter match
    case Template.Block.Gutter.None   => "\n"
    case Template.Block.Gutter.Small  => "\n"
    case Template.Block.Gutter.Medium => "\n\n"
    case Template.Block.Gutter.Large  => "\n\n\n"

  @targetName("printTemplates")
  final def print(children: List[Template]): String =
    val separators = children.zip(children.drop(1)).map(separator) :+ ""
    children.map(print).zip(separators).map(_ + _).mkString

  @targetName("printValues")
  final def print(children: List[Value]): String = children.map(print).mkString

  @targetName("printAttribute")
  final def print(attribute: Attribute): String = attribute.toList.map(print).mkString

  def print(value: Value): String
