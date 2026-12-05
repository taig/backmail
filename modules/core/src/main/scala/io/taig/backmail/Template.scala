package io.taig.backmail

sealed abstract class Template extends Product with Serializable

object Template:
  final case class Block(gutter: Template.Block.Gutter, element: Template.Block.Element) extends Template

  object Block:
    enum Element:
      case Alert(variant: Template.Block.Element.Alert.Variant, children: scala.List[Template])
      case Button(href: Attribute, children: scala.List[Template.Inline])

      /** A value to be typed or copied, such as a one-time code */
      case Code(caption: scala.List[Value], value: Value)
      case Definitions(items: scala.List[Template.Block.Element.Definitions.Item])
      case Divider
      case Headline(level: Template.Block.Element.Headline.Level, children: scala.List[Template.Inline])
      case List(items: scala.List[Template])
      case Paragraph(variant: Template.Block.Element.Paragraph.Variant, children: scala.List[Template.Inline])

      /** A text quoted as written, its line breaks kept */
      case Quote(label: scala.List[Value], text: scala.List[Value])
      case Section(children: scala.List[Template])

    object Element:
      object Alert:
        enum Variant:
          case Error
          case Info
          case Warning

      object Definitions:
        final case class Item(label: scala.List[Value], value: scala.List[Value])

      object Headline:
        type Level = 1 | 2 | 3 | 4 | 5 | 6

      object Paragraph:
        enum Variant:
          case Default

          /** A smaller paragraph, for secondary information */
          case Note

    enum Gutter:
      case Large
      case Medium
      case None
      case Small

  final case class Inline(children: List[Value], element: Template.Inline.Element) extends Template

  object Inline:
    enum Element:
      case Link(href: Attribute)
      case Strong
      case Text
