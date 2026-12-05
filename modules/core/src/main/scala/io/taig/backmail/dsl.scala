package io.taig.backmail

object dsl:
  /** The title, the summary and the label each take a string, a value, or a list of plain and secret values */
  def message(
      title: List[Value],
      summary: Option[List[Value]] = None,
      label: Option[List[Value]] = None,
      footer: List[Template] = Nil
  )(body: Template*): Message = Message(
    title = title,
    summary = summary,
    body = body.toList,
    label = label,
    footer = footer
  )

  object alert:
    def apply(
        gutter: Template.Block.Gutter = gutter.none,
        variant: Template.Block.Element.Alert.Variant = alert.variant.info
    )(children: Template*): Template.Block =
      Template.Block(gutter, Template.Block.Element.Alert(variant, children.toList))

    def apply(children: Template*): Template.Block = alert()(children*)

    object variant:
      val info: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Info
      val error: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Error
      val warning: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Warning

  def button(href: Attribute, gutter: Template.Block.Gutter = gutter.none)(
      children: Template.Inline*
  ): Template.Block = Template.Block(gutter, Template.Block.Element.Button(href, children.toList))

  /** A code, secret unless it is marked `plain`, so that `DebugPrinter` masks it */
  def code(caption: List[Value], gutter: Template.Block.Gutter = gutter.medium, plain: Boolean = false)(
      value: String
  ): Template.Block =
    val element = Template.Block.Element.Code(caption, if plain then Value.Plain(value) else Value.Secret(value))
    Template.Block(gutter, element)

  object definitions:
    def apply(gutter: Template.Block.Gutter = gutter.medium)(
        items: Template.Block.Element.Definitions.Item*
    ): Template.Block = Template.Block(gutter, Template.Block.Element.Definitions(items.toList))
    def apply(items: Template.Block.Element.Definitions.Item*): Template.Block = definitions()(items*)

  def definition(label: List[Value])(value: Value*): Template.Block.Element.Definitions.Item =
    Template.Block.Element.Definitions.Item(label = label, value = value.toList)

  def divider(gutter: Template.Block.Gutter = gutter.medium): Template.Block =
    Template.Block(gutter, Template.Block.Element.Divider)

  def headline(gutter: Template.Block.Gutter = gutter.medium, level: Template.Block.Element.Headline.Level = 1)(
      children: Template.Inline*
  ): Template.Block = Template.Block(gutter, Template.Block.Element.Headline(level, children.toList))
  def headline(children: Template.Inline*): Template.Block = headline()(children*)

  def link(href: Attribute)(children: Value*): Template.Inline =
    Template.Inline(children.toList, Template.Inline.Element.Link(href = href))

  object list:
    def apply(gutter: Template.Block.Gutter = gutter.medium)(items: Template*): Template.Block =
      Template.Block(gutter, Template.Block.Element.List(items.toList))
    def apply(items: Template*): Template.Block = list()(items*)

  object paragraph:
    def apply(
        gutter: Template.Block.Gutter = gutter.medium,
        variant: Template.Block.Element.Paragraph.Variant = paragraph.variant.default
    )(children: Template.Inline*): Template.Block =
      Template.Block(gutter, Template.Block.Element.Paragraph(variant, children.toList))
    def apply(children: Template.Inline*): Template.Block = paragraph()(children*)

    object variant:
      val default: Template.Block.Element.Paragraph.Variant = Template.Block.Element.Paragraph.Variant.Default
      val note: Template.Block.Element.Paragraph.Variant = Template.Block.Element.Paragraph.Variant.Note

  def quote(label: List[Value], gutter: Template.Block.Gutter = gutter.medium)(text: Value*): Template.Block =
    Template.Block(gutter, Template.Block.Element.Quote(label = label, text = text.toList))

  object section:
    def apply(gutter: Template.Block.Gutter = gutter.large)(children: Template*): Template.Block =
      Template.Block(gutter, Template.Block.Element.Section(children.toList))
    def apply(children: Template*): Template.Block = section()(children*)

  def strong(values: Value*): Template.Inline = Template.Inline(values.toList, Template.Inline.Element.Strong)
  def strong(value: String): Template.Inline = strong(Value.Plain(value))

  def text(values: Value*): Template.Inline = Template.Inline(values.toList, Template.Inline.Element.Text)
  def text(value: String): Template.Inline = text(Value.Plain(value))

  object gutter:
    val large: Template.Block.Gutter = Template.Block.Gutter.Large
    val medium: Template.Block.Gutter = Template.Block.Gutter.Medium
    val none: Template.Block.Gutter = Template.Block.Gutter.None
    val small: Template.Block.Gutter = Template.Block.Gutter.Small

  def plain(value: String): Value = Value.Plain(value)
  def secret(value: String): Value = Value.Secret(value)

  def attr(values: Value*): Attribute = Attribute(values.toList)
  def attr(value: String): Attribute = attr(Value.Plain(value))

  implicit def stringToValue(value: String): Value = plain(value)
  implicit def valueToTemplate(value: Value): Template.Inline = text(value)
  implicit def stringToTemplate(value: String): Template.Inline = stringToValue.andThen(valueToTemplate).apply(value)

  /** Lets a string or a single value stand where a list of values goes, such as a title or a caption */
  implicit def valueToValues(value: Value): List[Value] = List(value)
  implicit def stringToValues(value: String): List[Value] = List(plain(value))
