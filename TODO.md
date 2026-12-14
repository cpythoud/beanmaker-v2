# TODO

Work items for upcoming versions. Changes that are done and pending release go in the `Unreleased` section of
`RELEASE_NOTES.md`.

- Remove `Money`, `MoneyFormat` and the functions that use them (deprecated in v2.5), including the `Money` column
  type in the code generator.
- Clean up the util library (deprecate, rename, make utility classes final, etc.).
- Complete the documentation for the SQL library.
- Deprecate `TableLocalOrderUtil` and the methods/fields in `BaseMasterTableView` that still refer to it.
- Move web architecture to Jakarta
- Modernize management of temporal data
- Create support for PostgreSQL
- Create support for SQLite
