package io.taig.backmail

import io.taig.backmail.dsl.*
import munit.FunSuite

final class SpacingTest extends FunSuite:
  test("resolve keeps the gutter between siblings"):
    val templates = List(paragraph(gutter = gutter.small)("One"), paragraph(gutter = gutter.large)("Two"), divider())
    val expected =
      List(paragraph(gutter = gutter.small)("One"), paragraph(gutter = gutter.large)("Two"), divider(gutter.none))
    assertEquals(obtained = Spacing.resolve(templates), expected)

  test("resolve takes the gutter of the last template in a container"):
    val templates = List(section(paragraph("One"), alert(paragraph("Two"))), paragraph("Below"))
    val expected = List(
      section(paragraph("One"), alert(gutter = gutter.none)(paragraph(gutter = gutter.none)("Two"))),
      paragraph(gutter = gutter.none)("Below")
    )
    assertEquals(obtained = Spacing.resolve(templates), expected)

  test("resolve takes the gutter of every list item"):
    val templates = List(list(paragraph("One"), section(paragraph("Two"), paragraph("Three"))))
    val expected = List(
      list(gutter = gutter.none)(
        paragraph(gutter = gutter.none)("One"),
        section(gutter = gutter.none)(paragraph("Two"), paragraph(gutter = gutter.none)("Three"))
      )
    )
    assertEquals(obtained = Spacing.resolve(templates), expected)

  test("resolve leaves inline templates as they are"):
    val templates = List(text("One"), strong("Two"), link(href = attr("https://example.com"))("Three"))
    assertEquals(obtained = Spacing.resolve(templates), templates)

  test("resolve of nothing is nothing"):
    assertEquals(obtained = Spacing.resolve(Nil), Nil)
