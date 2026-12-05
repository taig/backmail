package io.taig.backmail

import io.taig.backmail.Template.Block

/** Turns the gutter each block declares into the gutter it gets
  *
  * A gutter is the space between a block and the next template in the same container. So the last template of a
  * container gets none, the container's own gutter takes over, and neither does an item of a list, whose spacing is the
  * list's own. Every printer resolves the body and the footer of a message before it prints them.
  */
object Spacing:
  /** @param templates
    *   the templates of one container, such as the body of a message
    */
  def resolve(templates: List[Template]): List[Template] =
    val last = templates.length - 1
    templates.zipWithIndex.map((template, index) => resolve(template, last = index == last))

  /** @param last
    *   whether nothing follows the template in its container, so that it gets no gutter
    */
  def resolve(template: Template, last: Boolean): Template = template match
    case Block(gutter, element)    => Block(if last then Block.Gutter.None else gutter, resolve(element))
    case template: Template.Inline => template

  /** Resolves the templates an element contains, each of its containers on its own */
  def resolve(element: Block.Element): Block.Element = element match
    case Block.Element.Alert(variant, children) => Block.Element.Alert(variant, resolve(children))
    case Block.Element.List(items)              => Block.Element.List(items.map(resolve(_, last = true)))
    case Block.Element.Section(children)        => Block.Element.Section(resolve(children))
    case element                                => element
