# Backmail

Describes transactional emails once, then prints them as HTML, as a plaintext fallback, or as a debug message that is safe to log.

## Language

### Content

**Message**:
An email: its title, optional summary and label, a body and an optional footer.
_Avoid_: Email (in code), mail

**Template**:
A piece of a Message's body or footer: either a Block or an Inline.
_Avoid_: Node, component

**Block**:
A Template that starts and ends its own line, such as a paragraph, a section or a button.
_Avoid_: Element (that is what kind of Block it is)

**Inline**:
A Template that flows with its neighbouring Inlines, such as text, strong text or a link.

**Element**:
What kind of Block or Inline a Template is, and the data that kind needs.

**Value**:
A piece of text in a Template, either Plain or Secret.

**Secret**:
A Value the debug printer masks, such as a token or a one-time code.

### Layout

**Container**:
Where Templates sit side by side: the body or the footer of a Message, the children of an Alert or a Section, or the items of a List. Spacing resolves the Gutters of each Container on its own.
_Avoid_: Parent, wrapper

**Gutter**:
The space between a Block and the next Template beside it in the same container. The last Template in a container has none.
_Avoid_: Margin, space below

**Spacing**:
The rule that turns the Gutter a Block declares into the Gutter it gets, from where it sits: last in its container or an item of a list means none.
_Avoid_: Layout, collapsing

### Output

**Printer**:
Turns a Message into one output: HTML, plaintext, or a debug message.
_Avoid_: Renderer, formatter
