package io.taig.backmail

/** Builders for messages and templates
  *
  * Wherever a builder takes values, it takes strings as well, which become plain values. Wherever it takes templates,
  * it takes values and strings as well, which become text. A title, a caption or a label takes a string, a value, or a
  * list of plain and secret values.
  */
object dsl:
  def message(
      title: String | Value | List[Value],
      summary: Option[String | Value | List[Value]] = None,
      label: Option[String | Value | List[Value]] = None,
      footer: List[Template] = Nil
  )(body: (Template | Value | String)*): Message = Message(
    title = toValues(title),
    summary = summary.map(toValues),
    body = body.toList.map(toTemplate),
    label = label.map(toValues),
    footer = footer
  )

  object alert:
    def apply(
        gutter: Template.Block.Gutter = gutter.none,
        variant: Template.Block.Element.Alert.Variant = alert.variant.info
    )(children: (Template | Value | String)*): Template.Block =
      Template.Block(gutter, Template.Block.Element.Alert(variant, children.toList.map(toTemplate)))

    def apply(children: (Template | Value | String)*): Template.Block = alert()(children*)

    object variant:
      val info: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Info
      val error: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Error
      val warning: Template.Block.Element.Alert.Variant = Template.Block.Element.Alert.Variant.Warning

  def button(href: Attribute, gutter: Template.Block.Gutter = gutter.none)(
      children: (Template.Inline | Value | String)*
  ): Template.Block = Template.Block(gutter, Template.Block.Element.Button(href, children.toList.map(toInline)))

  /** A code, secret unless it is marked `plain`, so that `DebugPrinter` masks it */
  def code(
      caption: String | Value | List[Value],
      gutter: Template.Block.Gutter = gutter.medium,
      plain: Boolean = false
  )(value: String): Template.Block =
    val element =
      Template.Block.Element.Code(toValues(caption), if plain then Value.Plain(value) else Value.Secret(value))
    Template.Block(gutter, element)

  object definitions:
    def apply(gutter: Template.Block.Gutter = gutter.medium)(
        items: Template.Block.Element.Definitions.Item*
    ): Template.Block = Template.Block(gutter, Template.Block.Element.Definitions(items.toList))
    def apply(items: Template.Block.Element.Definitions.Item*): Template.Block = definitions()(items*)

  def definition(label: String | Value | List[Value])(
      value: (Value | String)*
  ): Template.Block.Element.Definitions.Item =
    Template.Block.Element.Definitions.Item(label = toValues(label), value = value.toList.map(toValue))

  def divider(gutter: Template.Block.Gutter = gutter.medium): Template.Block =
    Template.Block(gutter, Template.Block.Element.Divider)

  def headline(gutter: Template.Block.Gutter = gutter.medium, level: Template.Block.Element.Headline.Level = 1)(
      children: (Template.Inline | Value | String)*
  ): Template.Block = Template.Block(gutter, Template.Block.Element.Headline(level, children.toList.map(toInline)))
  def headline(children: (Template.Inline | Value | String)*): Template.Block = headline()(children*)

  def link(href: Attribute)(children: (Value | String)*): Template.Inline =
    Template.Inline(children.toList.map(toValue), Template.Inline.Element.Link(href = href))

  object list:
    def apply(gutter: Template.Block.Gutter = gutter.medium)(items: (Template | Value | String)*): Template.Block =
      Template.Block(gutter, Template.Block.Element.List(items.toList.map(toTemplate)))
    def apply(items: (Template | Value | String)*): Template.Block = list()(items*)

  object paragraph:
    def apply(
        gutter: Template.Block.Gutter = gutter.medium,
        variant: Template.Block.Element.Paragraph.Variant = paragraph.variant.default
    )(children: (Template.Inline | Value | String)*): Template.Block =
      Template.Block(gutter, Template.Block.Element.Paragraph(variant, children.toList.map(toInline)))
    def apply(children: (Template.Inline | Value | String)*): Template.Block = paragraph()(children*)

    object variant:
      val default: Template.Block.Element.Paragraph.Variant = Template.Block.Element.Paragraph.Variant.Default
      val note: Template.Block.Element.Paragraph.Variant = Template.Block.Element.Paragraph.Variant.Note

  def quote(label: String | Value | List[Value], gutter: Template.Block.Gutter = gutter.medium)(
      text: (Value | String)*
  ): Template.Block =
    Template.Block(gutter, Template.Block.Element.Quote(label = toValues(label), text = text.toList.map(toValue)))

  object section:
    def apply(gutter: Template.Block.Gutter = gutter.large)(children: (Template | Value | String)*): Template.Block =
      Template.Block(gutter, Template.Block.Element.Section(children.toList.map(toTemplate)))
    def apply(children: (Template | Value | String)*): Template.Block = section()(children*)

  def strong(values: (Value | String)*): Template.Inline =
    Template.Inline(values.toList.map(toValue), Template.Inline.Element.Strong)

  def text(values: (Value | String)*): Template.Inline =
    Template.Inline(values.toList.map(toValue), Template.Inline.Element.Text)

  object gutter:
    val large: Template.Block.Gutter = Template.Block.Gutter.Large
    val medium: Template.Block.Gutter = Template.Block.Gutter.Medium
    val none: Template.Block.Gutter = Template.Block.Gutter.None
    val small: Template.Block.Gutter = Template.Block.Gutter.Small

  def plain(value: String): Value = Value.Plain(value)
  def secret(value: String): Value = Value.Secret(value)

  def attr(values: (Value | String)*): Attribute = Attribute(values.toList.map(toValue))

  /** A string becomes a plain value */
  def toValue(value: Value | String): Value = value match
    case value: Value  => value
    case value: String => plain(value)

  /** A string or a single value becomes a list of one */
  def toValues(values: String | Value | List[Value]): List[Value] = values match
    case value: String                  => List(plain(value))
    case value: Value                   => List(value)
    case values: List[Value @unchecked] => values

  /** A value or a string becomes text */
  def toInline(template: Template.Inline | Value | String): Template.Inline = template match
    case template: Template.Inline => template
    case value: (Value | String)   => text(value)

  /** A value or a string becomes text */
  def toTemplate(template: Template | Value | String): Template = template match
    case template: Template      => template
    case value: (Value | String) => text(value)
