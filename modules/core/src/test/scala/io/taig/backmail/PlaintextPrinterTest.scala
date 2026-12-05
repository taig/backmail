package io.taig.backmail

import io.taig.backmail.dsl.*
import munit.FunSuite

final class PlaintextPrinterTest extends FunSuite:
  val sample = message(title = "Subject")(
    section(
      headline(text("Title")),
      paragraph(plain("Plaintext"), plain(" "), secret("Secret")),
      paragraph(
        plain("Lorem ipusm dolar sit amet. "),
        link(href = attr(plain("?token="), secret("foobar")))("Hyperlink")
      ),
      button(href = attr(plain("?token="), secret("foobar")))(text("Confirm email"))
    ),
    alert(text("Lorem ipsum dolar sit amet."))
  )

  test("print"):
    val expected =
      """Subject
        |
        |# Title
        |
        |Plaintext Secret
        |
        |Lorem ipusm dolar sit amet. Hyperlink (?token=foobar)
        |
        |Confirm email: ?token=foobar
        |
        |
        |***
        |Lorem ipsum dolar sit amet.
        |***""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print marks the level of a headline"):
    val sample = message(title = "")(
      headline(level = 1)("One"),
      headline(level = 2)("Two"),
      headline(level = 3)("Three"),
      headline(level = 4)("Four"),
      headline(level = 5)("Five"),
      headline(gutter = gutter.none, level = 6)("Six")
    )

    val expected =
      """# One
        |
        |## Two
        |
        |### Three
        |
        |#### Four
        |
        |##### Five
        |
        |###### Six""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print puts the label above the title"):
    val sample = message(title = "Subject", label = Some("Invitation"))(text("Body"))

    val expected =
      """Invitation
        |Subject
        |
        |Body""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print sets the footer apart from the body"):
    val sample = message(title = "Subject", footer = List(paragraph("Why you got this email")))(section("Body"))

    val expected =
      """Subject
        |
        |Body
        |
        |---
        |
        |Why you got this email""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print starts with the footer when there is nothing above it"):
    val sample = message(title = "", footer = List(text("Why you got this email")))()
    assertEquals(obtained = PlaintextPrinter.print(sample), "---\n\nWhy you got this email")
