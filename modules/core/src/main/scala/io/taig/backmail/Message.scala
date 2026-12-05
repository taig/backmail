package io.taig.backmail

final case class Message(
    title: String,
    summary: Option[String],
    body: List[Template],
    label: Option[String] = None,
    footer: List[Template] = Nil
)
