# A Block wraps its Element

A Block is one shape, its Gutter beside the Element it wraps, rather than one Template case per kind of Block. Spacing resolves the Gutter of every Block in one place, whatever its Element, and a printer reads the Gutter the same way for each. Flattening Block into a case per Element would repeat the Gutter in each case and make Spacing handle each one. What differs between kinds of Block, children included, lives in the Element: only the Elements that hold Templates have children.
