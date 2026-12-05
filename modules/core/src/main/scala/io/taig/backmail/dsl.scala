package io.taig.backmail

object dsl:
  def message(
      title: String,
      summary: Option[String] = None,
      label: Option[String] = None,
      footer: List[Template] = Nil
  )(body: Template*): Message = Message(title, summary, body = body.toList, label = label, footer = footer)

  def message(title: String, summary: String)(body: Template*): Message =
    message(title, summary = Some(summary))(body*)

  def block(
      element: Template.Block.Element,
      gutter: Template.Block.Gutter = gutter.none
  )(children: Template*): Template.Block = Template.Block(children = children.toList, gutter, element)

  def inline(element: Template.Inline.Element)(children: Value*): Template.Inline =
    Template.Inline(children = children.toList, element)

  object alert:
    def apply(
        gutter: Template.Block.Gutter = gutter.none,
        variant: Template.Block.Element.Alert.Variant = alert.variant.info
    )(children: Template*): Template.Block =
      block(element = Template.Block.Element.Alert(variant), gutter)(children*)

    def apply(children: Template*): Template.Block = alert()(children*)

    object variant:
      val info: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Info
      val error: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Error
      val warning: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Warning

  def button(href: Attribute, gutter: Template.Block.Gutter = gutter.none)(children: Template*): Template.Block =
    block(element = Template.Block.Element.Button(href), gutter)(children*)

  /** A code, secret unless it is marked `plain`, so that `DebugPrinter` masks it */
  def code(caption: Value, gutter: Template.Block.Gutter = gutter.medium, plain: Boolean = false)(
      value: String
  ): Template.Block =
    val element = Template.Block.Element.Code(List(caption), if plain then Value.Plain(value) else Value.Secret(value))
    block(element, gutter)()

  object definitions:
    def apply(gutter: Template.Block.Gutter = gutter.medium)(
        items: Template.Block.Element.Definitions.Item*
    ): Template.Block = block(element = Template.Block.Element.Definitions(items.toList), gutter)()
    def apply(items: Template.Block.Element.Definitions.Item*): Template.Block = definitions()(items*)

  def definition(label: Value)(value: Value*): Template.Block.Element.Definitions.Item =
    Template.Block.Element.Definitions.Item(label = List(label), value = value.toList)

  def divider(gutter: Template.Block.Gutter = gutter.medium): Template.Block =
    block(element = Template.Block.Element.Divider, gutter)()

  def headline(gutter: Template.Block.Gutter = gutter.medium, level: Template.Block.Element.Headline.Level = 1)(
      children: Template*
  ): Template.Block = block(element = Template.Block.Element.Headline(level), gutter)(children*)
  def headline(children: Template*): Template.Block = headline()(children*)

  def link(href: Attribute)(children: Value*): Template.Inline =
    `inline`(Template.Inline.Element.Link(href = href))(children*)

  object list:
    def apply(gutter: Template.Block.Gutter = gutter.medium)(items: Template*): Template.Block =
      block(element = Template.Block.Element.List, gutter)(items*)
    def apply(items: Template*): Template.Block = list()(items*)

  object paragraph:
    def apply(
        gutter: Template.Block.Gutter = gutter.medium,
        variant: Template.Block.Element.Paragraph.Variant = paragraph.variant.default
    )(children: Template*): Template.Block =
      block(element = Template.Block.Element.Paragraph(variant), gutter)(children*)
    def apply(truncated: Boolean)(children: Template*): Template.Block =
      paragraph(gutter = gutter.medium(enabled = !truncated))(children*)
    def apply(children: Template*): Template.Block = paragraph()(children*)

    object variant:
      val default: Template.Block.Element.Paragraph.Variant = Template.Block.Element.Paragraph.Variant.Default
      val note: Template.Block.Element.Paragraph.Variant = Template.Block.Element.Paragraph.Variant.Note

  def quote(label: Value, gutter: Template.Block.Gutter = gutter.medium)(text: Value*): Template.Block =
    block(element = Template.Block.Element.Quote(label = List(label), text = text.toList), gutter)()

  object section:
    def apply(gutter: Template.Block.Gutter = gutter.large)(children: Template*): Template.Block =
      block(element = Template.Block.Element.Section, gutter)(children*)
    def apply(truncated: Boolean)(children: Template*): Template.Block =
      section(gutter = gutter.large(enabled = !truncated))(children*)
    def apply(children: Template*): Template.Block = section(truncated = false)(children*)

  def strong(values: Value*): Template.Inline = `inline`(element = Template.Inline.Element.Strong)(values*)
  def strong(value: String): Template.Inline = strong(Value.Plain(value))

  def text(values: Value*): Template.Inline = `inline`(element = Template.Inline.Element.Text)(values*)
  def text(value: String): Template.Inline = text(Value.Plain(value))

  object gutter:
    val large: Template.Block.Gutter = Template.Block.Gutter.Large
    def large(enabled: Boolean): Template.Block.Gutter = if enabled then large else none

    val medium: Template.Block.Gutter = Template.Block.Gutter.Medium
    def medium(enabled: Boolean): Template.Block.Gutter = if enabled then medium else none

    val none: Template.Block.Gutter = Template.Block.Gutter.None

    val small: Template.Block.Gutter = Template.Block.Gutter.Small
    def small(enabled: Boolean): Template.Block.Gutter = if enabled then small else none

  def plain(value: String): Value = Value.Plain(value)
  def secret(value: String): Value = Value.Secret(value)

  def attr(values: Value*): Attribute = Attribute(values.toList)
  def attr(value: String): Attribute = attr(Value.Plain(value))

  implicit def stringToValue(value: String): Value = plain(value)
  implicit def valueToTemplate(value: Value): Template.Inline = text(value)
  implicit def stringToTemplate(value: String): Template.Inline = stringToValue.andThen(valueToTemplate).apply(value)
