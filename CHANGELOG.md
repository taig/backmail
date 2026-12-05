# Changelog

## 0.4.1

_2026-12-05_

- **Plain text reads like a hand-written text email**  
  `PlaintextPrinter` and `DebugPrinter` underline the title with `=` (at most
  48 characters), indent a code by four spaces on a line of its own under its
  caption, end a quote's and a button's label with a colon and print the
  button's link on the line below, and start the footer under a `--` line
  instead of a `---` rule. Definitions, lists, notes, dividers and headlines
  print as before.

## 0.4.0

_2026-12-05_

- **Add `HtmlPrinter`, which escapes every value**  
  Extend it with the page around the content and the markup of each element.
  Everything it hands you is escaped, in text as well as in attributes, and
  secrets are printed in full. It does not check the URL scheme of an `href`.
- **Messages with a label and a footer**  
  A `Message` gains an optional label, shown above the title, and a footer of
  templates that belong under the body. `PlaintextPrinter` and `DebugPrinter`
  now print the label and the title before the body, so drop a title you added
  to their output yourself. They print the footer below a rule and mark
  headlines with one `#` per level.
- **Add definitions, lists, quotes, codes, dividers, notes and strong text**  
  New block elements `Code`, `Definitions`, `Divider`, `List` and `Quote`, a
  `Note` variant of `Paragraph` and an inline `Strong`, each in the model, the
  DSL and every printer. A code is secret unless it is marked `plain`.
- **Breaking: titles and summaries hold values, so they can be secret**  
  `Message.title` is now a `List[Value]`, and `Message.summary` and the new
  `Message.label` are an `Option[List[Value]]`. The DSL takes a string, a value
  or a list of values for each, so
  `title = List(plain("Your code is "), secret("123456"))` masks only the digits
  in a debug message. `message(title, summary)` with a plain string as the
  summary is removed: pass `summary = Some("…")`.
- **Breaking: `DebugPrinter` masks every secret as `******`**  
  A secret used to become one star per character, so a log told how long it was.
- **Breaking: each block element holds its own children**  
  A `Block` is now its gutter and its element. An alert and a section hold any
  templates, a list holds one per item, and a paragraph, a headline and a button
  hold inline templates only, so a block inside one of them does not compile.
  `Paragraph` now takes its variant and its children, exhaustive matches on
  elements have new cases to cover, `StringPrinter` prints an element from the
  element alone, and `dsl.block` and `dsl.inline` are removed.
- **Breaking: a gutter is the space before the next sibling**  
  It used to be the space below a block, wherever the block sat. The new
  `Spacing` object gives the last template of a container none, and the items of
  a list none either. In plaintext every block starts and ends its own line, and
  a gutter of `none` is a line break. `paragraph(truncated)`,
  `section(truncated)` and the `gutter.small(enabled)`,
  `gutter.medium(enabled)` and `gutter.large(enabled)` helpers are removed.
- **Breaking: the DSL has no implicit conversions**  
  The builders accept strings and values directly, except for a message's
  `footer`, which takes templates. Code that relied on the conversions, such as
  passing a string where a `Value` or a `Template` is expected, has to wrap it
  with `plain` or `text`. The `String` overloads of `text` and `attr` are gone
  too, so `strings.map(text)` becomes `strings.map(text(_))`.
- Upgrade to scala 3.3.9
- Upgrade to sbt-scalajs 1.23.0
- Upgrade to sbt-scalajs-crossproject 1.4.0
- Upgrade to sbt 2.1.2
- Upgrade to sbt-houserules 0.12.3
- Upgrade to sbt-blowout-yaml-circe 0.3.0
- Upgrade to sbt-ci-release 1.12.1
- Upgrade to munit 1.3.6
- Split CI into one job per check

## 0.3.0

_2024-12-27_

- Add additional message dsl builder
- Rename Message.preheader to .summary
- Rethink Template structure for better composability
- Upgrade to munit 1.0.3
- Upgrade to sbt-houserules 0.11.1
- Upgrade to sbt-blowout 0.1.2
- Upgrade to sbt-ci-release 1.9.2
- Upgrade to sbt 1.10.7
- Add version badge

## 0.2.1

_2024-10-13_

- Add alert dsl helpers

## 0.2.0

_2024-10-13_

- Add `Alert` component
- Remove `circe` module
- Make opaque type method inline
- Upgrade to sbt-houserules 0.9.0
- Upgrade to scala 3.3.4
- Upgrade to sbt-scalajs 1.17.0
- Upgrade to sbt-ci-release 1.7.0
- Upgrade to circe 0.14.10
- Upgrade to munit 1.0.2

## 0.1.1

_2024-05-22_

- Add support for links
- Upgrade to munit 1.0.0
- Upgrade to sbt 1.10.0

## 0.1.0

_2024-03-20_

- Rename `Email` to `Message`
- Upgrade to sbt-scalajs 1.16.0

## 0.0.2

_2024-03-12_

- Fix circe codecs

## 0.0.1

_2024-03-12_

- Initial release
