# beanmaker2-runtime: problems to check or fix

Found while documenting the runtime module (Javadoc and architecture document, December 2026). None of these
were changed: the Javadoc describes the current behavior. Unless stated otherwise, files are in
`beanmaker2-runtime/src/main/java/org/beanmaker/v2/runtime/`.

## Probably bugs

- [ ] Change of the secondary field of beans with an `item_order` (requires regeneration):
  - `itemOrderReassociateWith()` always throws an `IllegalCallerException`, because the generated override of
    `setItemOrderSecondaryFieldID()` calls `super`. Without this check, the gap in the old group would be closed
    twice (by `ItemOrderManager`, then by the generated `updateRecord()`). Remove both functions, in the generated
    code first: `setId<Field>()` followed by `updateDB()` does the same thing;
  - the generated `updateRecord()` gives wrong orders when the field changes from or to NULL, when it is set twice
    before `updateDB()`, or when `updateDB()` is called twice on the same editor. Replace the `oldId<Field>`
    variables with a function of `ItemOrderManager` that reads the old position in the transaction.
- [x] `DbBeanEditorWithItemOrder.java`: moves across secondary-field groups corrupted the order; now rejected.
- [x] `ItemOrderManager.java`: the transactions of the move operations were never rolled back on error.
- [ ] `DbBeanEditor.java`: `delete()` does not roll back its transaction when an exception is thrown.
- [ ] `DBUtil.java`:
  - `getVersionedFullCount()` counts the records of the table instead of the versioning view;
  - `copy(Timestamp)` drops the nanoseconds;
  - `getSelectionCount()` with a null where clause produces `WHERE null`.
- [ ] `dbutil/LabelHelper.java`:
  - `processParameters(String, List)` uses `String.replaceAll()`, so a `$` or `\` in a parameter value is
    interpreted as part of a regular expression replacement (use `Matcher.quoteReplacement()` or `replace()`);
  - `getJavascriptLabelMap()` does not escape quotes or backslashes in label texts.
- [ ] `util/DbBeanInventory.java`: `getOrderedList()` uses a `TreeMap`, so only one of the beans that share a
  key is kept.
- [ ] `Bootstrap5HTMLFormHelper.java`: `getSelectTag()` produces the CSS class `form-select null` when there are
  no extra classes.

## Inconsistent or surprising behavior

- [ ] `csv/DataEntry.java`, handling of missing columns and empty values:
  - a missing column gives 0 (`getBeanId()`) or null (`getLongValue()`), but an exception for
    `getStringValue()`, `getIntegerValue()`, `getBooleanValue()` and `getDecimalValue()`;
  - an empty value gives null for integers, booleans and decimal values, but an exception for
    `getBeanId()` and `getLongValue()`. In particular, a CSV import whose `id` column has an empty value fails
    instead of creating a new bean.
- [ ] `HttpRequestParameters.java`:
  - multipart requests drop empty values, normal requests keep them;
  - `getUploadedFile()` on a missing file wraps null;
  - `getSubmittedFormAndId()` turns SIDs into 0. `BeanMakerBaseServlet.getSubmittedFormAndId()` does the same.
- [ ] Form helpers:
  - `AbstractHtmlFormHelper.getSubmitButtonTag()` and `W3CssHtmlFormHelper`: `extraCssClasses` replaces the
    button classes instead of adding to them;
  - `AbstractHtmlFormHelper.getInputTag()`: the read-only handling of date and time inputs is inconsistent;
  - `Bootstrap3HTMLFormHelper.java`: `htmlFormAction` and `defaultEncoding` are unused; `inlineWithoutLabels`
    has no effect on the markup; the deprecated `getForm(String, long)` sets no CSS classes; the current
    filename in the file field is not escaped; `getTextLabelTag()` does not escape; `getFractionField()`
    replaces the `form-control` class;
  - `Bootstrap5HTMLFormHelper` has no horizontal forms.
- [ ] `BaseMasterTableView.java`: the deprecated `getTableCell(IdNamePair)` does not escape the name.
- [ ] `dbutil/LocalLabelCache.java`: `getIds()` returns a `HashSet`, so the order of a sorted cache is lost
  (`getKeys()` keeps it).
- [ ] `DbBeanLocalization.java`: `newInstance()`, `newInstanceWithPrefix()` and `newInstanceWithBeanClassName()`
  do not copy the current language; the new instance is in the default language.
- [ ] `Ids.java` (`getIdSet()`) and other code parse numbers with `Strings.getLongVal()`, which turns parse errors
  into 0.
- [ ] `DefaultBeanDuplicator.java`: `duplicateFile()` returns the same ID, so a duplicated bean shares its files
  with the original. Check that this is the intended default (the architecture document now says so).

## Cleanup

- [ ] Typos in code: the field `thShowDataToogleCssClass` (`BaseMasterTableView.java`) and the word "commited"
  in the exception message of `refreshFromDataBase()`.
- [ ] `csv/DataFile.java`: the comments say that `CSVFormat` is mutable, but Commons CSV documents it as
  immutable; the copies of the format are not needed.
- [ ] `PlatformMessage.java` is package-private, but its public methods are exposed through `ErrorMessage` and
  `WarningMessage`.
- [ ] `HtmlDefaultButtonsHelper.java` takes its texts from a `ResourceBundle` instead of labels.
- [ ] `LocalFileManager.java` (the runtime interface) is unused by generated code; consider deprecating it.
- [ ] Utility classes without a private constructor (Javadoc warns about their default constructor):
  `FieldEquality`, `Ids`, `ItemOrders`, `FormatCheckHelper`, `DBUtil`, `Names`, `HtmlHelper`,
  `util/Languages`.
- [ ] `Bootstrap5HTMLFormHelper` and `W3CssHtmlFormHelper`: `getFileField()` throws
  `UnsupportedOperationException`; applications that use them with *File* fields must implement it.
