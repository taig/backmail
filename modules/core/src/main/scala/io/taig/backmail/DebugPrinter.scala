package io.taig.backmail

/** Prints a message like `PlaintextPrinter`, but masks every secret, so that the result is safe to log
  *
  * Every secret becomes the same mask, whatever its length, so that a log tells neither the value nor how long it is.
  */
object DebugPrinter extends StringPrinter:
  val mask: String = "******"

  override def print(value: Value): String = value match
    case Value.Plain(value) => value
    case Value.Secret(_)    => mask
