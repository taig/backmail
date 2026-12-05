package io.taig.backmail

import io.taig.backmail.Template.Block
import io.taig.backmail.dsl.*
import munit.FunSuite

final class dslTest extends FunSuite:
  val href: Attribute = attr("https://example.com")

  test("paragraph, headline and button hold inline templates"):
    val children = List(text("One"), strong("Two"), link(href)("Three"))

    assertEquals(
      obtained = List(paragraph(children*), headline(children*), button(href)(children*)),
      expected = List(
        Block(gutter.medium, Block.Element.Paragraph(paragraph.variant.default, children)),
        Block(gutter.medium, Block.Element.Headline(level = 1, children)),
        Block(gutter.none, Block.Element.Button(href, children))
      )
    )

  test("paragraph, headline and button reject blocks"):
    assert(compileErrors("""paragraph(paragraph("Inner"))""").contains("Template.Block"))
    assert(compileErrors("""headline()(section(text("Inner")))""").contains("Template.Block"))
    assert(compileErrors("""button(href)(paragraph("Confirm"))""").contains("Template.Block"))

  test("message takes a string, a value or a list of values for its title"):
    assertEquals(obtained = message(title = "Hello")().title, expected = List(plain("Hello")))
    assertEquals(obtained = message(title = secret("Hello"))().title, expected = List(secret("Hello")))
    assertEquals(
      obtained = message(title = List(plain("Code "), secret("123")))().title,
      expected = List(plain("Code "), secret("123"))
    )

  test("a string or a value converts only where a builder takes it"):
    assert(compileErrors("""val values: List[Value] = "Hello"""").nonEmpty)
    assert(compileErrors("""val template: Template = secret("Hello")""").nonEmpty)
