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
