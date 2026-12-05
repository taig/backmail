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
        |=======
        |
        |# Title
        |
        |Plaintext Secret
        |
        |Lorem ipusm dolar sit amet. Hyperlink (?token=foobar)
        |
        |Confirm email:
        |?token=foobar
        |
        |
        |***
        |Lorem ipsum dolar sit amet.
        |***""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print prints a whole message as a plain-text email"):
    val sample = message(
      title = "Your code for Park Veterinary Practice",
      label = Some("Claim a practice"),
      footer = List(
        paragraph(gutter = gutter.small)("You receive this email because this address belongs to the practice."),
        paragraph("Example Ltd., 1 Example Street, Berlin")
      )
    )(
      paragraph("Someone wants to claim this practice and had a code sent to this address:"),
      definitions(
        definition("Practice")("Park Veterinary Practice"),
        definition("Requested by")("Anna Becker (anna.becker@example.com)")
      ),
      code(caption = "Your code")("482913"),
      paragraph(variant = paragraph.variant.note)("It is valid for 24 hours."),
      paragraph(gutter = gutter.small)("The claim covers:"),
      list(text("the practice's profile"), text("its opening hours")),
      quote(label = "Anna Becker wrote")("Hello,\nwe took over in May."),
      button(href = attr("https://example.com/claims/k3J9"))("Open the request")
    )

    val expected =
      """Claim a practice
        |Your code for Park Veterinary Practice
        |======================================
        |
        |Someone wants to claim this practice and had a code sent to this address:
        |
        |Practice: Park Veterinary Practice
        |Requested by: Anna Becker (anna.becker@example.com)
        |
        |Your code:
        |
        |    482913
        |
        |It is valid for 24 hours.
        |
        |The claim covers:
        |- the practice's profile
        |- its opening hours
        |
        |Anna Becker wrote:
        |> Hello,
        |> we took over in May.
        |
        |Open the request:
        |https://example.com/claims/k3J9
        |
        |--
        |You receive this email because this address belongs to the practice.
        |Example Ltd., 1 Example Street, Berlin""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print underlines the title"):
    val sample = message(title = "Confirm your email")(paragraph("Body"))

    val expected =
      """Confirm your email
        |==================
        |
        |Body""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print underlines no more than 48 characters of a long title"):
    val title = "Your invitation to the organization Veterinary Clinics North"
    val sample = message(title = title)()
    assertEquals(obtained = PlaintextPrinter.print(sample), s"$title\n${"=" * 48}")

  test("print writes the link of a button out on a line of its own, under its label"):
    val sample = message(title = "")(button(href = attr("https://example.com/invitations/k3J9"))("View invitation"))

    val expected =
      """View invitation:
        |https://example.com/invitations/k3J9""".stripMargin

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
        |=======
        |
        |Body""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print sets the footer apart from the body by a -- line"):
    val sample = message(title = "Subject", footer = List(paragraph("Why you got this email")))(section("Body"))

    val expected =
      """Subject
        |=======
        |
        |Body
        |
        |--
        |Why you got this email""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print starts with the footer when there is nothing above it"):
    val sample = message(title = "", footer = List(text("Why you got this email")))()
    assertEquals(obtained = PlaintextPrinter.print(sample), "--\nWhy you got this email")

  test("print prints strong text as it is"):
    val sample = message(title = "")(paragraph("Please ", strong("do not"), " reply"))
    assertEquals(obtained = PlaintextPrinter.print(sample), "Please do not reply")

  test("print prints a note like a paragraph"):
    val sample = message(title = "")(paragraph(variant = paragraph.variant.note)("Note"), paragraph("Paragraph"))
    assertEquals(obtained = PlaintextPrinter.print(sample), "Note\n\nParagraph")

  test("print prints a divider as a rule"):
    val sample = message(title = "")(paragraph("Above"), divider(), paragraph("Below"))
    assertEquals(obtained = PlaintextPrinter.print(sample), "Above\n\n---\n\nBelow")

  test("print prints a list as - lines"):
    val sample = message(title = "")(
      list(text("One"), paragraph("Two"), text("Three\nand a half")),
      paragraph("Below")
    )

    val expected =
      """- One
        |- Two
        |- Three
        |  and a half
        |
        |Below""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print prints definitions as label: value lines"):
    val sample = message(title = "")(
      definitions(definition("Requested by")("Jane Doe"), definition("Email")(plain("jane"), secret("@example.com"))),
      paragraph("Below")
    )

    val expected =
      """Requested by: Jane Doe
        |Email: jane@example.com
        |
        |Below""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print prints the lines of a quote under its label and a colon"):
    val sample = message(title = "")(
      quote(label = "Jane Doe wrote")("First line\r\nsecond line\n\nafter a blank line"),
      paragraph("Below")
    )

    val expected =
      """Jane Doe wrote:
        |> First line
        |> second line
        |>
        |> after a blank line
        |
        |Below""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print indents a code on a line of its own, under its caption"):
    val sample = message(title = "")(code(caption = "Your code")("123456"), paragraph("Below"))

    val expected =
      """Your code:
        |
        |    123456
        |
        |Below""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print indents every line of a code, and a code without a caption"):
    val sample = message(title = "")(code(caption = "")("A-42\nB-7"))
    assertEquals(obtained = PlaintextPrinter.print(sample), "    A-42\n    B-7")

  test("print does not add the gutter of the last child to the gutter of its section"):
    val sample = message(title = "")(section(paragraph("One")), paragraph("Two"))
    assertEquals(obtained = PlaintextPrinter.print(sample), "One\n\n\nTwo")

  test("print keeps the gutter of the last child out of an alert"):
    val sample = message(title = "")(alert(paragraph("Inside")), paragraph("Below"))

    val expected =
      """***
        |Inside
        |***
        |Below""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)

  test("print starts the next block on a new line when there is no gutter"):
    val sample = message(title = "")(paragraph(gutter = gutter.none)("One"), paragraph("Two"))
    assertEquals(obtained = PlaintextPrinter.print(sample), "One\nTwo")

  test("print puts a block on a line of its own after text, and lets text flow"):
    val sample = message(title = "")(section(text("One"), strong(" Two"), paragraph("Three"), text("Four")))
    assertEquals(obtained = PlaintextPrinter.print(sample), "One Two\nThree\n\nFour")

  test("print leaves the blank lines of a list item empty"):
    val sample = message(title = "")(list(section(paragraph("First"), paragraph("Second")), text("Next")))

    val expected =
      """- First
        |
        |  Second
        |- Next""".stripMargin

    assertEquals(obtained = PlaintextPrinter.print(sample), expected)
