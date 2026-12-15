# TODO

Work items for upcoming versions. Changes that are done and pending release go in the `Unreleased` section of
`RELEASE_NOTES.md`.

- Remove `Money`, `MoneyFormat` and the functions that use them (deprecated in v2.5), including the `Money` column
  type in the code generator.
- Remove the util functions deprecated in v2.5 (`Strings` JDK wrappers, `Classes`, `Weekdays`, `Emails.validate()`,
  `Types.implementsInterface()`, …).
- Replace `Strings.getIntVal()`/`getLongVal()` in generated code with conversions that do not turn every error into 0.
- Decide whether to fix `English.singularize()` ("addresses" gives "addresse"): it would rename generated classes.
- Complete the documentation for the SQL library.
- Deprecate `TableLocalOrderUtil` and the methods/fields in `BaseMasterTableView` that still refer to it.
- Move web architecture to Jakarta
- Modernize management of temporal data (includes `Dates`, the `SimpleInput*Format` classes and `MilliSeconds`
  in the util library)
- Create support for PostgreSQL
- Create support for SQLite
