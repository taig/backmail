package io.taig.backmail

/** @param title
  *   the subject of the email
  * @param summary
  *   the preview text an inbox shows next to the title
  * @param label
  *   a short line to show above the title
  */
final case class Message(
    title: List[Value],
    summary: Option[List[Value]],
    body: List[Template],
    label: Option[List[Value]] = None,
    footer: List[Template] = Nil
)
