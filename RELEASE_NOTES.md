# Release Notes for Beanmaker

## v2.0 — 2024-07-02

- Move from `1.0-SNAPSHOT` to an actual version number.
- The libraries are now deployed in enough projects that they are no longer considered alpha or beta.
- Versioning is now required for projects that move at different speeds.

## v2.0.1 — 2024-07-23

- Add `removeFileExtension()` to the `Files` class.
- Update version management.

## v2.1 — 2024-08-01

- Introduce the possibility to initialize the database reference in DbBeans through an ad hoc class.
- In package `util`, add methods to read resource files as a string or as a list of strings.
- In package `util`, add the `Process` utility class to manage execution of external processes.
- In package `util`, add new methods to create `Date`, `Time`, and `Timestamp` objects.
- Remove custom logging framework.

## v2.2 — 2024-12-24

### Incompatible Changes

- Simplify data formatting by removing:
    - `BeanFormatter`
    - `BeanFormatterBase`
    - `BeanFormatterInterface`
    - `BeanFormatterInterfaceBase`
- Reengineer:
    - `LocalDbBeanFormatter`
    - `FormattedBeanData`
    - `FormattedBeanDataBase`

  These classes now pick up the slack from the removed formatter classes.

- Reengineer `BeanParameter` and `BeanParameterBase` to fully enforce the singleton approach:
    - `BeanParameter` becomes an enum.
    - `BeanParameterBase` is now an interface.

> **Important:** Because of the changes above, the code for all beans must be regenerated, and files that are no longer created by this version must be deleted from your codebase.

### Bug Fixes and Minor Changes

- Fix a bug in `SingleElements` from `runtime.dbutils` when retrieving elements in a `DBTransaction`.
- Fix a bug in code generation for labels that are not required: no per-language value should be reported as required if the field itself is not required.
- Fix a bug where an empty label was created for an optional label field instead of leaving the field empty.
    - This fix includes the addition of `cachedValuesExist()` to the `DbBeanEditor` interface, which will need to be implemented by client libraries/programs.
- Fix bug: CSV importer classes were not correctly referencing column names for boolean fields.
- In code generator, when reporting a field that is too long, add the length of the field as a second argument to the error message composing function.
- Add possibility to dynamically instantiate bean editors to the runtime.
- Add `BeanEditorInterface` to the runtime to allow client classes that mimic an editor to implement it without subclassing `DbBeanEditor`.

## v2.3 — 2026-05-25

### Incompatible Changes

- Remove leaked `FileItem` from `HttpRequestParameters` and replace it with the inner class `UploadedFile`.

- Revamp field validation with:
    - Introduction of `FieldValidationFunction` to replace complex generic arguments used in lists of validation functions.
    - Introduction of a warning level in bean validation logic.
    - Renamed validation checking functions to distinguish:
        - warnings,
        - errors that should short-circuit the validation logic,
        - errors that should be reported while letting the validation process continue.

- Introduce the notion of region to `DbBeanLanguage` for finer localization, for example `en-US` vs `en`.

- Add support for a hierarchy of languages in multilingual projects:
    - When a label value for a language + region is not available, the value for the raw language is substituted.
    - If this value is also unavailable, the value for the default language is then substituted.
    - This mimics how Java resource files work.

- Add support to use `id_label`, `id_name_label`, and `id_description_label` fields, if present, to determine the “name” of a bean.
    - This name is used in tiles and lists.

- Add support in `BeanParametersBase` to record database tables where the bean is referenced and to check the presence of such references.
    - This is used in the implementation of `okToDelete()` in master tables.
    - Because of this, all `BeanMasterTableViewBase` source files need to be regenerated.

- Change default error message container IDs to the following form:

  ```text
  error_message_<Bean name>_<Bean ID>
  ```

  This guarantees uniqueness when creating complex interfaces. Existing code might need to be changed if it relies on default generation of error message containers.

- Refactor `MoneyFormat` to better correspond to the standard Builder Pattern.
    - This could theoretically affect existing code.
    - `Money`, `MoneyFormat`, and related classes will be deprecated in version 2.4.
    - Consider replacing them with `DecimalValue` and related classes.

- Refactor `SingleElements` editor retrieval functions to accept arguments of type:

  ```java
  E extends DbBeanEditorInterface
  ```

  instead of:

  ```java
  E extends DbBeanEditor
  ```

  This change does not strictly introduce an incompatibility, but calling code should probably be recompiled.

- Completely revamp code management, with liberal use of:
    - `DbBeanWithUniqueCode`
    - `DbBeanEditorWithUniqueCode`

  Affected code will need to be regenerated and recompiled to take advantage of the new functionality.

- Make two functions in `BaseMasterTableView` private instead of protected:
    - `getTableCell()`
    - `getTableCellCssClasses()`

  `getTableCell()` functions should no longer be called, except for the one with a `MasterTableCellDefinition` argument.

  A few `getBasicTableCell()` functions have been added to keep displaying straightforward custom data simple.

> **Important:** All generated code from version 2.2 must be regenerated.
>
> In editable files, overloaded functions related to file handling, data validation, bean naming, and bean ordering should be reviewed.

### New Features

- Add two separate annotations to distinguish generated files that can be edited from those that should not be edited.
    - These replace the use of `javax.annotation.processing.Generated`.

- Add support for `ApplicationParameters` singleton.
    - This centralizes application parameters.
    - It allows data libraries built with Beanmaker to be used in more than one project/deliverable.

- Add support for subcontainers in forms.
    - Form fields can be placed in one subcontainer.
    - Form buttons can be placed in another.
    - This helps take advantage of CSS frameworks that separate body and footer sections in modals.

- Introduce Bootstrap 5 `HtmlFormHelper`.

- Introduce direct support in `BeanMasterTableViewBase` for links to a detail view.
    - This removes the need for repetitive overloading of the `getEditCell()` function.

- Add `sortOnHeaderClick` boolean to master tables.
    - Toggles sorting of table lines when the user clicks a column header.
    - Enabled by default.
    - Allows disabling sorting on tables with drag-and-drop `item_order` rearrangement.

- Create `LocalLabelCache` to cache labels in multilingual master tables.
    - For large tables, this considerably reduces the number of database queries.
    - This is especially useful when safe labels are used.
    - The number of queries can go from thousands to barely a dozen.

- Add new parameter `extraFormRequestParameters` to `beanmaker2.js`.
    - This is a JavaScript array of parameters to look up in the dataset of the edit link.
    - These parameters are translated into request parameters with their corresponding values when the web form is posted.
    - This helps when extra information is required to initialize a new record/bean.

- Add function to check if a label is unique in context for a specific table field.

- Add `DbBeanHtmlSelector` to the runtime library as a helper class to generate HTML selects from a list of beans.

- Enhance robustness of CSV parsing classes and functions.
    - Avoid unnecessary exceptions when fields are empty.

- Add function to generate codes from label content.
    - Example: `"My Data"` becomes `my_data`.

- Make `DbBeanLocalization` in views no longer final.
    - This is most important for master tables.
    - It can now be reassigned in superclasses.

- Add function to help create select-based filters in tables when:
    - a small inventory of values/beans is present,
    - strict type filtering is preferable to string-based filtering.

- Introduce new `DecimalValue` class as an available data type for code generation.
    - This allows easy management of numeric values with decimals.
    - Values are stored as integers in the database to avoid rounding errors.
    - This class should be used instead of `Money` from now on.
    - `Money` will be deprecated in version 2.4 and later removed.

- Introduce a new servlet operation to display a MasterTable.
    - This allows a table to be downloaded from an Ajax request.
    - It also allows, among other things, displaying a loading indicator while downloading large tables.

- Introduce a new servlet operation to separate generation of:
    - the HTML form,
    - the buttons that control it.

  This should be useful when these elements need to be split, as in modals.

  Support has been added in:
    - the runtime,
    - `beanmaker2.js`,
    - the Bootstrap 5 implementation of `HtmlFormHelper`.

- Introduce two functions in `BaseMasterTableView`:
    - `showEditLink()`
    - `showDetailLink()`

  These determine, on a line-by-line basis, when to display edit and detail links.

  By default, the functions return the values of:
    - `showEditLinks`
    - `showDetailLinks`

  respectively. They are intended to be overloaded in superclasses.

- Introduce versioned beans.
    - This is a mechanism to preserve modification history for some data structures.

- Introduce transacted versions of:
    - `getSelection()`
    - `getSelectionCount()`
    - `getCount()`

  in `BeanBase`.

- In `BaseMasterTableView`, augment the granularity of helper functions used to compose action links in master tables.
    - This facilitates precise overloading of behavior in client applications.
    - It minimizes code copied from `BaseMasterTableView` into client code.
    - Some member variables were also given protected access for the same purpose.

- Augment language support to allow more control over field labels for multi-language form fields.
    - This allows more descriptive labels for non-technical users of applications created with Beanmaker.

### Bug Fixes

- Fix bug: drag and drop does not work for tables with an `item_order` linked to another field.
- Fix bug: cannot create more than one instance of `Beanmaker2` JavaScript object on the same page.
- Fix bug: null `String` saved as empty text instead of a SQL `NULL` value.
- Fix bug: `MoneyFormat` builder does not work correctly because the default format leaks into all builder format creation.
    - It also does not work at all if the builder is used to format strings.
- Fix bug: not losing the ID of a label during data validation.
    - This allows uniqueness tests on label content.
    - It makes sure orphaned labels are not created on every update.
- Fix bugs appearing in some `item_order` edge cases.

### Minor Changes

- Clean up code in master tables.
- Improve some exception messages.
- Add various small improvements and fixes.
- Add various utility functions.
- Replace manual composition of JSON strings with `org.json` library calls.

## v2.4.0 — 2026-12-10

### Incompatible Changes

- Java 21 is now required, both to build Beanmaker and to use its libraries (previously Java 17).

- The license changed from the Apache License 2.0 to the MIT License.

- The external libraries that Beanmaker depended on now live in this project as modules:

  | Former library | New module | New package |
  |---|---|---|
  | `org.dbbeans:dbbeans-sql-lib` | `org.beanmaker:beanmaker2-database-sql` | `org.beanmaker.v2.database.sql` |
  | `org.jcodegen:java-codegen` | `org.beanmaker:beanmaker2-codegen-java` | `org.beanmaker.v2.codegen.java` |
  | `org.jcodegen:html-codegen` | `org.beanmaker:beanmaker2-codegen-html` | `org.beanmaker.v2.codegen.html` |

  Update the Maven dependencies, the `requires` lines in `module-info.java` and the imports in your code.
  The old packages can be replaced in bulk, for example:

  ```bash
  find . -type f -name '*.java' -print0 | xargs -0 perl -pi -e 's/org\.dbbeans\.sql/org.beanmaker.v2.database.sql/g'
  find . -type f -name '*.java' -print0 | xargs -0 perl -pi -e 's/org\.jcodegen\.html/org.beanmaker.v2.codegen.html/g'
  ```

- In the SQL library, classes and interfaces were renamed to follow standard Java naming conventions, for example:
    - `DB` → `Db`, `DBAccess` → `DbAccess`, `DBTransaction` → `DbTransaction`
    - `DBFromDataSource` → `DbFromDataSource`, `DBFromJDBCDriver` → `DbFromJDBCDriver`
    - `DBQuerySetup`, `DBQueryProcess`, `DBQueryRetrieveData`, `DBQueries`, `DBQueriesNoReturn`, `DBUpdates`, `DBUtils`
      → `Db…` equivalents
    - `SQLRuntimeException` → `SqlRuntimeException`

  `DbUtils` is now `final`. Generated code must be regenerated, and the editable classes `<Bean>`, `<Bean>Editor`,
  `DbBeans` and `LocalFileManager` must be adjusted by hand.

- Remove the deprecated `DBQueries` class from the runtime.

- Move `SqlIdentifierPolicy`, `MySqlIdentifierPolicy` and `StrictSqlIdentifierPolicy` from `org.beanmaker.v2.runtime` to
  `org.beanmaker.v2.database.sql`.

- Remove obsolete classes from the HTML code generation library: `TagTreeFragmentCache`, `Style`, `StyleSheet`,
  `CompositeProperty` and `FormHelper`. `Tag`-related signatures now use wildcard generics (`Tag<?>`). Throughout the
  libraries, raw types were replaced with wildcard generics and unnecessary `final` modifiers were removed.

- Fix JPMS module names:
    - The console library was wrongly declared as `org.beanmaker.v2.util`, the same name as the util library.
      It is now `org.beanmaker.v2.console`.
    - The email libraries are renamed to follow the convention of the other libraries:
      `beanmaker.v2.email` → `org.beanmaker.v2.email` and `beanmaker.v2.email.smtp` → `org.beanmaker.v2.email.smtp`.

  Modular projects that use these libraries must update the `requires` lines in their `module-info.java`.
  Package names are unchanged.

- In code generation, `int` and `long` can no longer be assigned as field types (they are reserved for internal use).
  `Column.JAVA_TYPES` is renamed `SUPPORTED_JAVA_TYPES`.

- `Ids` is now `final`.

> **Important:** All generated code from version 2.3 must be regenerated.
>
> In editable files, references to the renamed SQL classes and to the former external libraries must be updated.

### New Features

- Introduce `DbExecutor`, a common interface for `DbAccess` and `DbTransaction`.
    - Runtime functions that previously came in pairs (one for `DbAccess`, one for `DbTransaction`) now take a single
      `DbExecutor` argument.
    - `DbTransaction` methods prefixed with `add…` are deprecated in favor of `process…` equivalents.
    - Add a `processUpdate()` variant that doesn't need a `DbQuerySetup`.

- Introduce `SecureQuery` to build parameterized SQL queries with table, field and field-list placeholders.
  Identifiers are validated against the identifier policy of the target database.
    - `DbQuery` (a sealed interface) represents a query as either a raw string or a `SecureQuery`.
    - `DbAccess`, `DbTransaction`, `DbExecutor` and `SingleElements` accept `SecureQuery` arguments.

- Introduce the `DbType` enum to identify the database type and its identifier policy.
  `Db` gains `getType()`, and `DbFromDataSource` and `DbFromJDBCDriver` accept a `DbType`.

- Add SID (secure ID) support throughout the runtime and generated code:
    - Form helpers, views, servlets, master tables and `Ids` accept an ID or a SID (`idOrSid`).
      Methods that only accept numeric IDs are deprecated.
    - `SidManager` centralizes SID creation, SID-to-ID resolution, creation of missing SIDs and resetting of all SIDs.
    - `SidRequiredException` signals that a SID is required.
    - `IdNamePair.getIdAsLong()` also handles SIDs.

- Add `getDatabaseFields()` and `getVersionedDatabaseFields()` to `DbBeanParameters` (implemented in generated
  parameter classes).

- In code generation, introduce management of reserved database fields (`ReservedDatabaseFieldManager`,
  `DefaultReservedDatabaseFieldManager`, `ReservedDatabaseFieldTypeMappings`). `DatabaseServer` implementations can use a
  custom field manager.

- Add date, time and timestamp accessors to CSV import classes (`BeanImportBase` and `DataEntry`).

- In `Processes`, add `run()`, which runs an external process with a timeout and returns a structured `Result`
  (exit code and output lines). Timed-out processes are terminated and reported with `ProcessTimeoutException`.

### Deprecations

- `XMLConfig` and `WebXMLConfig` in code generation.
- `Ids.getProtectionCodeFromParameterName()`, replaced by `getCodeFromParameterName()`.
- `DbTransaction` methods prefixed with `add…`.
- Methods in form helpers and related classes that only accept numeric IDs.

> **Note:** The deprecation of `Money`, `MoneyFormat` and related classes, announced in v2.3 for this version, is
> postponed to v2.5. New code should already use `DecimalValue` and related classes.

### Bug Fixes

- Fix `SqlIdentifierPolicy` implementations that validated table and column names as qualified identifiers and vice
  versa.
- Fix potential concurrency problems in `SidManager` by no longer sharing `SecureQuery` builders between calls.

## Unreleased (v2.5.0)

### Incompatible Changes

- Data values are now escaped in the generated HTML. The runtime escapes `& < > " '` through overridable
  `escapeDataValue()` functions:
    - in form helpers (input values, textarea contents, option texts; `LegacyHTMLFormHelper` is unchanged),
    - in `DbBeanFormatter`, so in `FormattedBeanData` (strings, bean names, file names and links; not label values),
    - in `BaseMasterTableView` (option texts of drop-down lists, names in the deprecated `IdNamePair` cells).

  Code that passed pre-escaped values or raw HTML through these paths will now display escaped text, and
  `FormattedBeanData` used for non-HTML output will contain HTML entities. Override `escapeDataValue()` (for
  example in `LocalDbBeanFormatter`) to change the policy. No regeneration is needed.

- The HTML code generation library now escapes the quote character in attribute values.

- `Transactions.wrap()` and `extract()` no longer wrap unchecked exceptions (such as `SqlRuntimeException`) in a
  `RuntimeException`. Code that inspects `getCause()` must be adjusted.

- Util library clean-up. No regeneration is needed, but code that uses these classes must be recompiled:
    - The classes that only contain static functions are now `final` and cannot be instantiated: `Classes`, `Dates`,
      `Debug`, `Domains`, `EmailValidator`, `Emails`, `English`, `Exceptions`, `Files`, `HTMLText`,
      `HttpConnections`, `MemorySizes`, `MilliSeconds`, `MimeTypes`, `Processes`, `SVG`, `Sets`, `Strings`, `Types`,
      `Version`.
    - `Sets.union(Set, Set)` is now static, like the other functions of `Sets`.
    - `Types.createInstanceOf()` throws an `IllegalArgumentException` (class not found, or not of the expected type)
      or an `IllegalStateException` (no no-argument constructor, instantiation failed) instead of printing a
      message on `System.out` and returning `null`.
    - `Dates.getTimestampFromYYMD()`, so `DbBeanFormatter.convertStringToTimestamp()`, reads the digits after the
      seconds as a fraction of a second, as `Timestamp.toString()` prints it: `12:30:00.5` is now 500 ms, not 5 ms,
      and `12:30:00.123456` no longer adds 123 seconds. More than 9 digits are rejected, also by
      `Dates.isYYMDTimestampOK()` and `SimpleInputTimestampFormat`.
    - `Dates.getTimeFromString()` and `getTimeFromShortString()`, so `DbBeanFormatter.convertStringToTime()`, return
      a `Time` on January 1, 1970 with 0 milliseconds, like `Dates.getCurrentTime()`, instead of today's date with
      the current milliseconds. `getFirstDayOfMonth()` and `getLastDayOfMonth()` return midnight instead of the
      current time of day.
    - `Files.hasExtension()`, `getExtension()` and `removeFileExtension()` agree on what an extension is: the
      characters after the last dot of the name, if the dot is neither its first nor its last character, the
      directories of a path being ignored. `.bashrc`, `file.` and `dir.d/file` have no extension.
    - `DecimalValueParser` reports all format errors with a `NumberFormatException` (some were plain
      `IllegalArgumentException`s, a superclass), so `FormatCheckHelper.isNumber()` returns `false` for them
      instead of throwing. It rejects values without digits (`"."`) and signs in the integer part (`"--1"`).
    - `DecimalValue` has no negative zero any more (`DecimalValue.from(new BigDecimal("-0.001"), 2)` gave
      `-0.00`), accepts at most 18 decimals (`MAX_DECIMALS`), and `toLong()` throws an `ArithmeticException` on
      overflow instead of returning a wrong value. `DecimalValueFormat` rejects a decorator identical to the
      separator.
    - `Strings.capitalize("")` and `uncapitalize("")` return `""` instead of throwing;
      `Strings.occurrenceCount()` throws an `IllegalArgumentException` for an empty substring.
    - `HTMLText.linefeed2br()` keeps new lines at the end of the text, and converts `\r\n` and `\r` to one
      `<br/>` each.
    - `Domains.validate()` accepts domains with any number of labels (`mail.example.co.uk`) and rejects labels that
      start or end with a hyphen. `HttpConnections.joinCookies()` no longer ends with `"; "`.
    - `SimpleInputDurationFormat` rejects empty symbols, and numbers of more than 9 digits (which made `parse()`
      throw after `validate()` had accepted them).
    - `English.singularize()` and `pluralize()` handle more nouns correctly (`addresses`, `churches`, `cases`,
      `sizes`, `archives` and `movies` were singularized as `addresse`, `churche`, `cas`, `si`, `archife` and
      `movy`; `chef` and `human` were pluralized as `cheves` and `humen`), leave nouns that are already singular
      unchanged (`address`, `status`), and transform only the last word of a snake_case name (`company_people`
      gives `company_person`). The bean name suggested for a new table can therefore differ (`Address` instead of
      `Addresse`); existing beans keep the name stored in their configuration.

- The generated `MasterTableViewBase` classes no longer apply local orderings (see Deprecations): their
  `get<Bean>Inventory()` function returns the beans in their normal order, even if `setLocalOrderContext()` was
  called. Regenerate to avoid deprecation warnings. Code that still needs a local ordering must override
  `get<Bean>Inventory()` in the `MasterTableView` subclass and call `getBeansInLocalOrder()`.
- `DbUtils` can no longer be instantiated (its constructor is now private). It only has static methods, so this only
  affects code that called `new DbUtils()`, which must call the static methods directly. No regeneration is needed.
- The other classes that only contain static functions are now `final` and cannot be instantiated either: `DBUtil`,
  `FieldEquality`, `FormatCheckHelper`, `HtmlHelper`, `Ids`, `ItemOrders`, `Names`, `Beans` and `Languages` in the
  runtime, `SourceFiles` and `ReservedDatabaseFieldTypeMappings` in the code generator, and `Tabs` in the HTML code
  generation library. Code that calls their functions is not affected. No regeneration is needed.
- `MasterTableCellDefinition.createBeanValueCellDefinition()` filters on the SID, instead of the zero-filled ID, for
  beans that use SIDs, to match the options of the bean filters (see Bug Fixes). Filters you wrote yourself for such
  a column must use the SID as the value of their options. Nothing changes for beans without SIDs. No regeneration is
  needed.
- `itemOrderMoveAfter()` and `itemOrderMoveBefore()` (drag and drop in tables of beans with an `item_order`) only
  write the `item_order` values. They no longer save the whole bean, so they do not validate it, do not call
  `preUpdateConversions()`, `preUpdateExtraDbActions()` and `updateExtraDbActions()`, and do not save other changes
  made in the editor. Code that relied on these hooks running after a drag and drop must override
  `itemOrderMoveAfter()` and `itemOrderMoveBefore()` in the editor. No regeneration is needed.
- Moving a bean after or before a bean with a different secondary field (an invoice line next to a line of another
  invoice) throws an `IllegalArgumentException`. It used to corrupt the order without changing the secondary field.
  Tables with drag and drop must only show beans that share the same secondary field. No regeneration is needed.
- `itemOrderReassociateWith()` (in `ItemOrderManager` and `DbBeanEditorWithItemOrderAndSecondaryField`) is removed: it
  always threw an exception. To move a bean to the end of the order of another secondary field, call the setter of the
  field, then `updateDB()`. `DbBeanEditorWithItemOrder.updateRecordForItemOrder()`, which was reserved for the library,
  is also removed. Generated code does not use these functions.
- Once regenerated, beans with an `item_order` no longer write it each time they are updated, but only when it is set
  with `setItemOrder()` (as CSV imports do) or when the secondary field changes. Code in an editor that assigns the
  `itemOrder` field directly must call `setItemOrder()` instead.
- `getVersionedCount()` of versioned beans (`DBUtil.getVersionedFullCount()`) now counts the records of the versioning
  view (latest versions only), as its name says, instead of those of the table. Code that needs the number of records
  with all versions must call `getCount()`. No regeneration is needed.
- `getSelectionCount()` and `getVersionedSelectionCount()` (in beans and in `DBUtil`) throw an
  `IllegalArgumentException` if the WHERE clause is null or blank. A null clause used to return 0, and an empty one
  caused an SQL error. To count all records, call `getCount()` or `getVersionedCount()`. No regeneration is needed.
- `LabelHelper.getJavascriptLabelMap()`, used by the generated `getJavascriptLabelFileContent()`, now escapes label
  names and texts. Texts that were escaped by hand for JavaScript in the database (such as `\"` or `\n`) must be
  replaced by the plain text, or the backslashes will be displayed. No regeneration is needed.
- CSV imports (`BeanImportBase` and `DataEntry`) treat missing columns and empty values consistently:
    - A missing column is always an error. `getBeanId()` returned 0 and `getLongValue()` returned null. This includes
      the `id` column: a file that only contains new beans must have one, which can be empty, unless the import class
      overrides `retrieveId()` (to return 0, or to find the bean in another way).
    - An empty value gives null in `getLongValue()`, and 0 in `getBeanId()` and `getIdBean()`. They used to throw an
      exception. Code that reads the ID of a bean, a label or a file with `getLongValue()` must call `getBeanId()` or
      `getIdBean()` instead, and check for 0 if the ID is mandatory.
    - `retrieveId()` uses the column that `getFieldToHeaderMap()` gives for the `id` field, instead of always `id`.

  No regeneration is needed for these changes, but see Bug Fixes.
- `HttpRequestParameters` keeps the empty values of multipart requests (forms with a file field), as it does for normal
  requests. For an empty form field, `hasParameter()` returned false and `getValue()` null; they now return true and an
  empty string, `getValues()` includes the empty values, and `getIntValue()` and `getLongValue()` throw a
  `NumberFormatException` instead of returning an empty optional. Check the code you wrote that reads the parameters of
  such forms. No regeneration is needed.
- `HttpRequestParameters.getUploadedFile()` throws an `IllegalArgumentException` if no file was uploaded with the file
  input, instead of returning an unusable object. Call `hasUploadedFile()` first, as generated code does. No
  regeneration is needed.
- `getSubmittedFormAndId()` (in `HttpRequestParameters` and `BeanMakerBaseServlet`, now deprecated) throws an exception
  if the submitted value is not a number. It used to convert a SID to 0, the ID of a new bean. Generated code does not
  use these functions.
- In form helpers, the `extraCssClasses` argument of `getSubmitButtonTag()` is added to the CSS classes of the button. In
  `AbstractHtmlFormHelper` and `W3CssHtmlFormHelper`, it used to replace them. To replace the classes, call
  `changeCssClasses()` on the button. No regeneration is needed.
- In read-only forms, time fields now follow the settings of the form helper in the same way as date fields: the input
  type set with `setInputTypeForTimeFields()` is used, and the CSS class set with `setCssClassForTimeFields()` is not
  added. It was the opposite. `LegacyHTMLFormHelper` is unchanged. No regeneration is needed.
- The misspelled field `thShowDataToogleCssClass` of `BaseMasterTableView` is renamed `thShowDataToggleCssClass`. Code
  that sets it no longer compiles and must use the new name. No regeneration is needed.

### New Features

- `MasterTableCellDefinition.sumValue(DecimalValue)`, and `ListOf.decimalValues()` / `SetOf.decimalValues()` in
  `org.beanmaker.v2.runtime.dbutil`, the `DecimalValue` counterparts of the `Money` functions deprecated below.
- `IPv4Address.getBytes()`, `toString()`, `equals()` and `hashCode()`; `IsoWeek.equals()` and `hashCode()`.
- `MimeTypes` knows `avif`, `heic`, `heif`, `webp`, `woff2`, `mjs`, `wasm` and `md`.
- `SidManager.isSid()` tells whether an *ID or SID* string is a SID.
- `getItemOrder()` in `DataEntry` and `BeanImportBase` reads an `item_order` in a CSV import (0 if the value is empty).
- `PlatformMessage`, the parent class of `ErrorMessage` and `WarningMessage`, is now public: the same code can handle
  errors and warnings.

### Deprecations

- `BaseHTMLView.getParameter()`, which escaped values on input.
- `Money`, `MoneyFormat` and the functions that use them, as announced. They will be removed in a future version. Use
  `DecimalValue`, `DecimalValueFormat` (output) and `DecimalValueParser` (input) instead:

  | Deprecated | Replacement |
  |---|---|
  | `Money` | `DecimalValue` (`DecimalValue.from(long, decimals)`, `toLong()`, `toInt()`, `toBigDecimal()`); `Money.toDecimalValue()` converts |
  | `MoneyFormat` | `DecimalValueFormat` to print, `DecimalValueParser` to read (`isValOK()` → `FormatCheckHelper.isNumber()`) |
  | `Strings.convertMoneyAmountToCents()` | `DecimalValueParser.create(separator, decimals).parse(amount).toInt()` |
  | `DbBeanFormatter.formatMoney()` | `formatDecimalValue()` |
  | `DbBeanFormatter.getDefaultMoneyFormat()` | `getDefaultDecimalValueFormat()`, `getDefaultDecimalValueParser()` |
  | `DBUtil.getMoney()`, `setMoney()` | `getDecimalValue()`, `setDecimalValue()` |
  | `FieldEquality.areEqual(Money, Money)` | `areEqual(DecimalValue, DecimalValue)` |
  | `BeanDuplicator.duplicateMoney()` | `duplicateDecimalValue()` |
  | `MasterTableCellDefinition.createMoneyCellDefinition()`, `orderingValue(Money, int)`, `sumValue(Money)` | `createDecimalValueCellDefinition()`, `orderingValue(DecimalValue, int)`, `sumValue(DecimalValue)` |
  | `ListOf.monies()`, `SetOf.monies()` | `ListOf.decimalValues()`, `SetOf.decimalValues()` |
  | `BaseMasterTableView.getTableCell(String, Money…)` (already deprecated) | `getTableCell(MasterTableCellDefinition)` |

  The `Money` column type is still supported by the code generator, but the generated code now produces
  deprecation warnings. To migrate a column, set its type to `DecimalValue` with the same number of decimals (2 for
  the default `MoneyFormat`) and regenerate. The database is not affected: both types store the amount as an integer
  in the smallest unit. Then adapt the code you wrote that uses the field. Points to watch:
    - `DecimalValue.toString()` is a debugging representation. Format values with a `DecimalValueFormat` (the
      generated editors and `FormattedBeanData` already do).
    - `DecimalValue.compareTo()` and `equals()` require the same number of decimals; use `compareNumerically()` to
      compare values with different precision. `Money.compareTo()` ignored the format.
    - `DecimalValue` accepts negative values.
    - `DecimalValueParser` requires at least one decimal; `MoneyFormat` also accepted none.
    - `Money.getPercent()` has no equivalent: compute with `toBigDecimal()` and convert back with
      `DecimalValue.from(BigDecimal, decimals)`.

  Known `Money` bugs that will not be fixed: `getPercent()` returns 0 for any percentage under 50 and the full
  amount from 50 up; `getDoubleVal()` rounds to a whole number (1.50 becomes 2.0) and assumes 2 decimals, which also
  makes `sumValue(Money)` wrong; `Money(double, MoneyFormat)` always uses 2 decimals, whatever the format.
- Util functions that duplicate the JDK, or that have a better replacement in the library. They will be removed in a
  future version:

  | Deprecated | Replacement |
  |---|---|
  | `Strings.replace()` | `String.replace()` |
  | `Strings.regexReplace()` | `String.replaceAll()` |
  | `Strings.repeatString()` | `String.repeat()` |
  | `Strings.concatWithSeparator()` | `String.join()` |
  | `Strings.asListOfStrings()` | `list.stream().map(Object::toString).toList()` |
  | `Strings.toLetterList()` | `string.codePoints().mapToObj(Character::toString).toList()` |
  | `Strings.getFromResourceFile()` | `Files.readResourceFile()` (path from the class path root) |
  | `Types.implementsInterface()` | `interfaceClass.isInstance(object)` or `instanceof` |
  | `Classes` | `Types.createInstanceOf(className, Object.class)` |
  | `Emails.validate()` | `EmailValidator.validate()`, to which it now delegates |
  | `EmailValidator.validate(String, boolean, boolean)` | `validate(String, boolean)` (the third argument had no effect) |
  | `Weekdays` | `IsoWeek`: `getWeekCount(year)`, `new IsoWeek(year, week).getDay(dayOfWeek)` |

  `EmailValidator` itself is no longer deprecated: it is the e-mail validator of the library.
- Local orderings of tables (one ordering of the same beans per context, stored in a separate table), which were of
  little use. They are no longer applied by the generated code (see Incompatible Changes) and will be removed in a
  future version, with no replacement: `TableLocalOrderUtil`, `TableLocalOrderContext`, `BeanWithLocalOrder`,
  `BaseMasterTableView.setLocalOrderContext()`, `setLocalOrderingTable()`, `getBeansInLocalOrder()` and the
  `localOrderContext` and `localOrderingTable` fields, and `BeanMakerBaseServlet.changeLocalOrder()`.
- The `DbTransaction` methods prefixed with `add…` (deprecated in v2.4) are now marked for removal. Use the
  `process…` equivalents (`addRecordCreation()` → `createRecord()`). Generated code does not use them.
- Moves by one position in an `item_order`, replaced by drag and drop, are marked for removal:
  `itemOrderMoveUp()` and `itemOrderMoveDown()` in `DbBeanEditorWithItemOrder` and `ItemOrderManager`,
  `ChangeOrderDirection.UP` and `DOWN`, `BeanMakerBaseServlet.singleStepItemOrderChangeFor()` and
  `getItemOrderDirectionChangeParameter()`, the ordering links of `BaseMasterTableView` (`showOrderingLinks`,
  `getMoveUpLink()`, `getMoveDownLink()`, `moveUpIcon`, `moveDownIcon`, `moveUpLabel()`, `moveDownLabel()`) and
  `BEANMAKER.ajaxItemOrderMoveOneStep()` in `beanmaker.js`. Use `itemOrderMoveAfter()` and `itemOrderMoveBefore()`.
- `DbBeanEditorWithItemOrder.isItemOrderRequired()`, which was never used, is marked for removal.
- `DbBeanEditorWithItemOrder.setItemOrderSecondaryFieldID()` and `ItemOrderManager.itemOrderRemove()`, which only code
  generated by previous versions uses, are marked for removal. Regenerate the beans whose `item_order` is relative to
  a secondary field.
- `DbBeanInventory` (in `org.beanmaker.v2.runtime.util`) is marked for removal. Use a `Set` of beans and
  `stream().sorted(…)`. Generated code does not use it.
- `HttpRequestParameters.getSubmittedFormAndId()` and `BeanMakerBaseServlet.getSubmittedFormAndId()`, with their records
  `SubmittedFormAndId` and `NameIDPair`, are marked for removal: they do not support SIDs. Use
  `BeanMakerBaseServlet.getBeanIdOrSid()` with the name of the field (`submitted<Bean>`).
- `HtmlDefaultButtonsHelper`, a leftover of Beanmaker V1 that the library does not use, is marked for removal. The buttons
  of a form are created by its view, with texts from labels (`composeButtons()` and `getStandaloneFormButtons()` in
  `BaseHTMLView`).
- The interface `org.beanmaker.v2.runtime.LocalFileManager`, a leftover of Beanmaker V1 that the library does not use, is
  marked for removal. The generated `LocalFileManager` classes, which have the same name, are not affected: use their
  static functions.
- `Bootstrap3HTMLFormHelper`. Use `Bootstrap5HTMLFormHelper`, or your own subclass of `AbstractHtmlFormHelper`. It is not
  planned for removal yet, because it is the only helper that supports file fields, horizontal forms, yes/no radio
  buttons, text labels and fractions. It is also still the default helper of `BaseHTMLView`: an application that never
  chose a helper uses it without any compiler warning. As the default will change in a future version, set
  `htmlFormHelper` explicitly in the constructor of your `HTMLView` classes.

### Bug Fixes

- `DecimalValueParser` lost the sign of negative values between -1 and 0 (`"-0.50"` was read as `0.50`).
- In lenient mode, `DecimalValueParser` did not round up when a 5 was followed by other digits (`"1.2350"` and
  `"1.2351"` gave `1.23` instead of `1.24`), and accepted a non-digit beyond the kept decimals (`"1.234x"`).
- Export the `org.beanmaker.v2.runtime.csv` package: generated `LocalCsvImport` classes could not be compiled in
  modular applications.
- `Transactions.wrap()` and `extract()` with an error processor called `commit()` after `rollback()`.
- Validation warnings were never sent to the client after a successful form submission, and
  `OperationsBaseServlet.getJsonOk()` sent error messages instead of warnings.
- Remove debugging output from `OperationsBaseServlet.newVersion()`.
- `Message.debugString()` removed characters from its output when the message had no recipient in an address
  field.
- `BasicSmtpServer` did not replace the placeholder of an embedded image whose name contains regular expression
  characters (such as `.` or `(`).
- `Dates.getMeaningfulTimeStamp()` (used to name labels) shared a `SimpleDateFormat` between threads and could
  return wrong values or throw under concurrent use.
- `Dates.plusDays()`, `minusDays()`, `plusWeeks()` and `minusWeeks()` added multiples of 24 hours and could return
  the wrong day across a daylight saving time change.
- `Dates.isShortTimeOK()` failed with a separator that is a regular expression such as `"\\."`. The error message of
  `getDateFromMDYY()` showed the wrong format, and `getTimestampFromYYMD()` had a French error message.
- `IPv4Address.isValid()` always returned `false`, so `valueOf()` always threw.
- `EmailValidator` accepted addresses ending with `@`; `Emails.validate()` rejected top-level domains of more than 6
  characters; `Emails.hasAssociatedMxRecords()` returned `false` for domains with more than three labels.
- `IsoWeek.getWeek()` used the calendar year instead of the week-based year (December 30, 2024 is in week 1 of
  2025).
- `Weekdays.getWeekCount()` was wrong for some years, and `getWeekday()` threw for days of week 1 that fall in the
  previous year.
- `Strings.zeroFill()` accepted a value with one digit too many; `Strings.quote()` duplicated characters outside the
  Basic Multilingual Plane (such as emojis); `Strings.getShortenedText()` shortened texts exactly as long as the
  limit; `Strings.splitIntoLines()` did not use the last column of a line, and threw for a word exactly as long as
  the limit; `Strings.getFloatVal(null)` threw instead of returning 0.
- `DecimalValueParser` failed with separators of more than one character, and its lenient mode rounded wrongly when
  parsing with a number of decimals other than the parser's default (`"1.0995"` with 2 decimals gave `2.00`) or with
  0 decimals. `DecimalValueFormat` garbled decorators of more than one character.
- `DurationData.format()` printed no space between the days and the minutes when there were no hours (`1d30m`).
- `SimpleInputDurationFormat` could throw a `StringIndexOutOfBoundsException` instead of rejecting the input.
- `MimeTypes.getType()` was case-sensitive (`REPORT.PDF` was `application/octet-stream`).
- `Files.downloadFile()` could write outside the destination directory when the server sent a file name containing
  `../`, misread unquoted file names and query strings, and did not close the connection on errors.
- `MultiPartPost.addBinaryFile()` sent `Content-Type: null` for unknown extensions.
- `DbTransaction` did not close its connection when turning auto-commit off failed in the constructor, and did not
  try to roll back before closing the connection when `commit()` failed. No regeneration is needed.
- `DbAccess.createRecord()` and `DbTransaction.createRecord()` failed with a driver-specific error when the database
  returned no generated key; they now throw a `SqlRuntimeException` that says so.
- `Codes.getVersionedId()` and `isVersionedBeanPresent()`, when called with a `DbTransaction`, did not select the
  latest version and threw an `IllegalStateException` when several versions had the code. No regeneration is needed.
- `BaseMasterTableView.getAdvancedSelectFilterCell()`, `getBeanBasedSelectFilterCell()`,
  `getBeanBasedSortedSelectFilterCell()` and the deprecated `getTableCell(String, IdNamePair)` threw a
  `NumberFormatException` for beans that use SIDs. No regeneration is needed.
- A failed move in an `item_order` left its transaction open, with its connection and row locks. It is now rolled
  back. No regeneration is needed.
- A bean with an `item_order` that no longer passed validation could not be moved by drag and drop. No regeneration
  is needed.
- Deleting several beans with an `item_order` in one transaction, or adding and deleting beans in the same
  transaction, could leave gaps or duplicates in the order. No regeneration is needed.
- Moving a bean before itself with `itemOrderMoveBefore()` decreased its `item_order`. No regeneration is needed.
- `DbBeanEditor.delete()` left its transaction open, with its connection and row locks, when the deletion failed (for
  example because the bean is referenced). It is now rolled back. No regeneration is needed.
- Changing the secondary field of a bean with an `item_order` could leave gaps or duplicates in the order: when the
  field was set twice before `updateDB()`, when `updateDB()` was called twice on the same editor, when the bean had
  been moved since the editor was loaded, or when the field changed from or to NULL. **Regeneration is needed** for the
  beans whose `item_order` is relative to a secondary field.
- Updating a bean with an `item_order` wrote back the position that it had when the editor was loaded. If it had
  changed since then (the bean or another one was moved or deleted), this left duplicates and gaps in the order.
  **Regeneration is needed** for all beans with an `item_order`.
- `DBUtil.copy(Timestamp)`, used by the getters and setters of generated beans and by bean duplication, dropped the
  digits beyond the milliseconds. No regeneration is needed.
- A `$` or `\` in the value of a positional label parameter (`#1` to `#9`) caused an exception or was altered, and a
  `#2` inside the value of `#1` was replaced by the second value. No regeneration is needed.
- `LabelHelper.getJavascriptLabelMap()` produced invalid JavaScript when a label text contained a double quote or a
  line break, and lost backslashes. No regeneration is needed.
- `DbBeanInventory.getOrderedList()` only kept one of the beans that have the same key. They are now all returned,
  ordered by ID. No regeneration is needed.
- `Bootstrap3HTMLFormHelper` did not escape the name of the current file in file fields, so the name of an uploaded file
  could inject HTML or JavaScript into the form. If your `LocalFileManager.getFilename()` escapes the name, it must no
  longer do so. No regeneration is needed.
- The deprecated `BaseMasterTableView.getTableCell(String, IdNamePair)` and its variant with extra CSS classes did not
  escape the name, which could inject HTML or JavaScript into the table. Code that passes an already escaped name, or
  HTML on purpose, must pass the plain name or use `getTableCell(MasterTableCellDefinition)`. No regeneration is needed.
- `LocalLabelCache.getIds()` lost the order of a sorted cache. The IDs are now in the order of their texts, like those of
  `getKeys()`. No regeneration is needed.
- `Ids.getIdSet(String, String, boolean)` accepted negative IDs. They are now invalid, like 0 and values that are not
  numbers. No regeneration is needed.
- `Bootstrap5HTMLFormHelper` added a CSS class named `null` to drop-down lists without extra CSS classes. No
  regeneration is needed.
- CSV imports failed when the `id` of a record was empty, instead of creating a new bean, and when a reference to a
  bean, a label or a file, or an `item_order`, was empty. An empty reference is now read as no reference, and an empty
  `item_order` puts new beans last and leaves the position of existing beans unchanged. **Regeneration is needed** for
  the references and the `item_order` (generated code throws a `NullPointerException` for empty values until then), but
  not for the `id`.
