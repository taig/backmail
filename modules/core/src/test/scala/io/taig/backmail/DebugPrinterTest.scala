package io.taig.backmail

import io.taig.backmail.dsl.*
import munit.FunSuite

final class DebugPrinterTest extends FunSuite:
  val sample = message(title = "Subject")(
    section(
      headline(text("Title")),
      paragraph("Plaintext", " ", secret("Secret")),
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
        |=======
        |
        |# Title
        |
        |Plaintext ******
        |
        |Lorem ipusm dolar sit amet. Hyperlink (?token=******)
        |
        |Confirm email:
        |?token=******
        |
        |
        |***
        |Lorem ipsum dolar sit amet.
        |***""".stripMargin

    assertEquals(obtained = DebugPrinter.print(sample), expected)

  test("print prints the label, the title, the body and the footer"):
    val sample = message(
      title = "Subject",
      label = Some("Invitation"),
      footer = List(paragraph(plain("Sent to "), secret("mail@example.com")))
    )(paragraph("Body"))

    val expected =
      """Invitation
        |Subject
        |=======
        |
        |Body
        |
        |--
        |Sent to ******""".stripMargin

    assertEquals(obtained = DebugPrinter.print(sample), expected)

  test("print masks a code unless it is marked plain"):
    val sample = message(title = "")(
      code(caption = "Your code")("123456"),
      code(caption = "Your order", plain = true)("A-42")
    )

    val expected =
      """Your code:
        |
        |    ******
        |
        |Your order:
        |
        |    A-42""".stripMargin

    assertEquals(obtained = DebugPrinter.print(sample), expected)

  test("print masks secrets in definitions, lists, quotes, notes and strong text"):
    val sample = message(title = "")(
      definitions(definition("Email")(secret("jane@example.com"))),
      list(text(plain("Token "), secret("abc"))),
      quote(label = secret("Jane"))(plain("Call me at\n"), secret("555-0100")),
      divider(),
      paragraph(variant = paragraph.variant.note)(plain("Sent to "), strong(secret("Jane")))
    )

    val expected =
      """Email: ******
        |
        |- Token ******
        |
        |******:
        |> Call me at
        |> ******
        |
        |---
        |
        |Sent to ******""".stripMargin

    assertEquals(obtained = DebugPrinter.print(sample), expected)

  test("print masks a secret title and label, and underlines the mask"):
    val sample = message(title = secret("Your code is 123456"), label = Some(secret("Jane")))(paragraph("Body"))

    val expected =
      """******
        |******
        |======
        |
        |Body""".stripMargin

    assertEquals(obtained = DebugPrinter.print(sample), expected)

  test("print masks every secret the same, whatever its length"):
    val sample =
      message(title = "")(text(secret(""), plain(" "), secret("1"), plain(" "), secret("a much longer secret")))
    assertEquals(obtained = DebugPrinter.print(sample), "****** ****** ******")

  test("print masks only the secret part of a title, a label, a caption and a definition"):
    val sample = message(
      title = List(plain("Your code is "), secret("123456")),
      label = Some(List(plain("For "), secret("Jane")))
    )(
      code(caption = List(plain("Sent to "), secret("jane@example.com")))("123456"),
      definitions(definition(List(plain("Token for "), secret("Jane")))(plain("hidden"))),
      quote(label = List(secret("Jane"), plain(" wrote")))("Hello")
    )

    val expected =
      """For ******
        |Your code is ******
        |===================
        |
        |Sent to ******:
        |
        |    ******
        |
        |Token for ******: hidden
        |
        |****** wrote:
        |> Hello""".stripMargin

    assertEquals(obtained = DebugPrinter.print(sample), expected)
