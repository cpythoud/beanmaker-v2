# TODO

Work items for upcoming versions. Changes that are done and pending release go in the `Unreleased` section of
`RELEASE_NOTES.md`.

- Remove `Money`, `MoneyFormat` and the functions that use them (deprecated in v2.5), including the `Money` column
  type in the code generator.
- Remove the util functions deprecated in v2.5 (`Strings` JDK wrappers, `Classes`, `Weekdays`, `Emails.validate()`,
  `Types.implementsInterface()`, …).
- Replace `Strings.getIntVal()`/`getLongVal()` in generated code with conversions that do not turn every error into 0.
- Remove the `DbTransaction.add…` methods (marked for removal in v2.5).
- Remove local table ordering (deprecated in v2.5): `TableLocalOrderUtil`, `TableLocalOrderContext`,
  `BeanWithLocalOrder`, the local order fields/functions of `BaseMasterTableView` and
  `BeanMakerBaseServlet.changeLocalOrder()`.
- Remove the moves of beans by one position in an `item_order` (marked for removal in v2.5): `itemOrderMoveUp()`,
  `itemOrderMoveDown()`, `ChangeOrderDirection.UP`/`DOWN`, the ordering links of `BaseMasterTableView` and the related
  functions of `BeanMakerBaseServlet` and `beanmaker.js`. Also remove
  `DbBeanEditorWithItemOrder.isItemOrderRequired()`.
- Remove `DbBeanEditorWithItemOrder.setItemOrderSecondaryFieldID()` and `ItemOrderManager.itemOrderRemove()` (marked for
  removal in v2.5): only code generated before v2.5 uses them.
- Remove `runtime.util.DbBeanInventory` (marked for removal in v2.5).
- Remove `getSubmittedFormAndId()` from `HttpRequestParameters` and `BeanMakerBaseServlet`, with the records
  `SubmittedFormAndId` and `NameIDPair` (marked for removal in v2.5).
- Remove `HtmlDefaultButtonsHelper` (marked for removal in v2.5).
- Remove the runtime interface `LocalFileManager` (marked for removal in v2.5), and the warning about it in
  `docs/architecture/runtime1.tex`. The generated classes of the same name stay.
- Make `Bootstrap5HTMLFormHelper` the default helper of `BaseHTMLView` once it supports file fields and horizontal forms.
  Then consider the removal of `Bootstrap3HTMLFormHelper` (deprecated in v2.5).
- Move web architecture to Jakarta
- Modernize management of temporal data (includes `Dates`, the `SimpleInput*Format` classes and `MilliSeconds`
  in the util library)
- Create support for PostgreSQL
- Create support for SQLite
