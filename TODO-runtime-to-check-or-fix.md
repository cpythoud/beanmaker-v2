# beanmaker2-runtime: problems to check or fix

Found while documenting the runtime module (Javadoc and architecture document, December 2026). None of these
were changed: the Javadoc describes the current behavior. Unless stated otherwise, files are in
`beanmaker2-runtime/src/main/java/org/beanmaker/v2/runtime/`.

## Probably bugs

- [x] `updateDB()` of beans with an `item_order` wrote back the item order loaded by the editor, even if it had changed
  in the database (requires regeneration); it is now only written when set with `setItemOrder()`.
- [x] Change of the secondary field of beans with an `item_order` (requires regeneration): wrong orders in several
  cases, and `itemOrderReassociateWith()` always threw an exception; the latter is removed.
- [x] `DbBeanEditorWithItemOrder.java`: moves across secondary-field groups corrupted the order; now rejected.
- [x] `ItemOrderManager.java`: the transactions of the move operations were never rolled back on error.
- [x] `DbBeanEditor.java`: `delete()` did not roll back its transaction when an exception was thrown.
- [x] `DBUtil.java`:
  - `getVersionedFullCount()` counted the records of the table instead of the versioning view;
  - `copy(Timestamp)` dropped the nanoseconds;
  - `getSelectionCount()` with a null where clause produced `WHERE null`; a null or blank clause is now rejected.
- [x] `dbutil/LabelHelper.java`:
  - `processParameters(String, List)` interpreted a `$` or `\` in a parameter value as part of a regular expression
    replacement, and replaced a `#2` inside the value of `#1`;
  - `getJavascriptLabelMap()` did not escape quotes, backslashes or line breaks in label texts.
- [x] `util/DbBeanInventory.java`: `getOrderedList()` only kept one of the beans that share a key. The class, which was
  never used by the library or by generated code, is also marked for removal.
- [x] `Bootstrap5HTMLFormHelper.java`: `getSelectTag()` produced the CSS class `form-select null` when there were no
  extra classes.

## Inconsistent or surprising behavior

- [x] `csv/DataEntry.java`, handling of missing columns and empty values (requires regeneration): a missing column is
  now always an error, and an empty value gives null, or 0 for IDs and item orders. Generated code read the references
  to beans, labels and files with `getLongValue()` instead of `getIdBean()`.
- [x] `HttpRequestParameters.java`:
  - multipart requests dropped empty values, normal requests kept them; both now keep them;
  - `getUploadedFile()` on a missing file wrapped null; it now throws an exception;
  - `getSubmittedFormAndId()` turned SIDs into 0, as did `BeanMakerBaseServlet.getSubmittedFormAndId()`. Both now reject
    them and, as they were never used by the library or by generated code, are marked for removal.
- [x] Form helpers:
  - `AbstractHtmlFormHelper.getSubmitButtonTag()` and `W3CssHtmlFormHelper`: `extraCssClasses` replaced the
    button classes; it is now added to them;
  - `AbstractHtmlFormHelper.getInputTag()`: in read-only forms, time inputs ignored the custom input type and kept
    the CSS class, the opposite of date inputs; they now work like date inputs;
  - `Bootstrap3HTMLFormHelper.java`: the current filename in the file field was not escaped; it now is. The class is
    deprecated, so its other problems will not be fixed: `htmlFormAction` and `defaultEncoding` are unused;
    `inlineWithoutLabels` has no effect on the markup; the deprecated `getForm(String, long)` sets no CSS classes;
    `getTextLabelTag()` does not escape; `getFractionField()` replaces the `form-control` class.
- [ ] `Bootstrap5HTMLFormHelper` has no horizontal forms (for later).
- [x] `BaseMasterTableView.java`: the deprecated `getTableCell(String, IdNamePair)` did not escape the name; it now
  does.
- [x] `dbutil/LocalLabelCache.java`: `getIds()` returned a `HashSet`, so the order of a sorted cache was lost; it now
  keeps it, like `getKeys()`.
- [x] `DbBeanLocalization.java`: `newInstance()`, `newInstanceWithPrefix()` and `newInstanceWithBeanClassName()`
  do not copy the current language; the new instance is in the default language. Left as is: the Javadoc says so, and
  nothing uses these functions (runtime, generated code, XnLab, Eldora).
- [x] `Ids.java` (`getIdSet()`) and other code parse numbers with `Strings.getLongVal()`, which turns parse errors
  into 0. `getIdSet()` already treated 0 as invalid, but accepted negative IDs; it now rejects them. The other code of
  the runtime is left as is: it handles 0, or documents it (`BeanMakerBaseServlet.getBeanId()` returns 0 for a missing
  or invalid ID). For generated code, see `TODO.md`.
- [x] `DefaultBeanDuplicator.java`: `duplicateFile()` returns the same ID, so a duplicated bean shares its files
  with the original. This is the intended default, as the architecture document says.
- [ ] Think about the deletion of Beanmaker files that are no longer referenced by a bean: nothing in the library deletes
  the file (record and content on disk) when a bean is deleted or its file is replaced or removed. As duplicated beans
  share their files, a file can only be deleted if no other bean references it.

## Cleanup

- [x] Typos in code: the field `thShowDataToogleCssClass` (`BaseMasterTableView.java`) is renamed
  `thShowDataToggleCssClass` (Eldora must adapt `CommonMasterTableView2.java` when it upgrades), and the word
  "commited" is corrected in the exception messages of `refreshFromDataBase()` and of the generated editors.
- [x] `csv/DataFile.java`: the comments said that `CSVFormat` is mutable, but Commons CSV documents it as
  immutable; the needless copies of the format and the comments are removed.
- [x] `PlatformMessage.java` was package-private, but its public methods are exposed through `ErrorMessage` and
  `WarningMessage`; it is now public (its constructors are not).
- [x] `HtmlDefaultButtonsHelper.java` takes its texts from a `ResourceBundle` instead of labels. It is a leftover of
  Beanmaker V1 that nothing uses in V2; it is now marked for removal.
- [x] `LocalFileManager.java` (the runtime interface) is unused by generated code. It is a leftover of Beanmaker V1
  that nothing uses in V2; it is now marked for removal.
- [x] Utility classes without a private constructor (Javadoc warned about their default constructor):
  `FieldEquality`, `Ids`, `ItemOrders`, `FormatCheckHelper`, `DBUtil`, `Names`, `HtmlHelper`,
  `util/Languages`. They now have one and are `final`, as well as `SourceFiles`, `ReservedDatabaseFieldTypeMappings`
  and `Tabs` in the code generation modules. `TableLocalOrderUtil` is left as is: it will be removed.
- [ ] `Bootstrap5HTMLFormHelper` and `W3CssHtmlFormHelper`: `getFileField()` throws
  `UnsupportedOperationException`; applications that use them with *File* fields must implement it.
