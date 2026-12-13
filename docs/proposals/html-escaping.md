# Proposal: HTML escaping in codegen-html and runtime

Status: decided and implemented 2026-12-13. codegen-html escapes only the quote character in attribute values (minimal variant of A); the runtime escapes data values through overridable escapeDataValue() hooks (B, with table data escaped in DbBeanFormatter and label values left raw in display); C done. This file is kept for the record and can be deleted.

## Findings

- `beanmaker2-codegen-html` writes attribute values and text bodies exactly as given:
  `ValueXMLAttribute` renders `name="value"` raw, and `XMLElement` appends `body` raw. Raw output is also
  how `HtmlCodeFragment` and `CData` are meant to be used.
- Input-side escaping in the runtime does not protect anything:
  - `BaseHTMLView.getParameter(ServletRequest, String)` is the only escaping code
    (`HTMLText.escapeEssentialHTMLtext`), and nothing in the runtime calls it.
  - `HttpRequestParameters.getValue()` returns raw values (normal and multipart requests), and the generated
    `setAllFields(HttpRequestParameters)` copies them into the editors as they are.
  - `escapeEssentialHTMLtext` escapes `& < >` but not `"`. So an escaped value can still break out of
    `value="…"`, e.g. with `" onfocus="…`.
  - Escaping on input would store `&lt;` etc. in the database, and corrupt CSV and JSON output.
- Concrete injection points with user data:
  - Attribute values: `InputTag.value(...)` for every text field in the form helpers (Bootstrap3/5, W3Css,
    Legacy).
  - Textarea bodies: `new TextareaTag(value)` (a value containing `</textarea><script>` breaks out).
  - Master table text cells built from bean data (`BaseMasterTableView`, `FormattedBeanData`).
  - Possibly `OptionTag` text in selects built from bean names.

## Proposal (escape at output, in layers)

- **A. codegen-html: always escape attribute values** (`& < > " '`) in `ValueXMLAttribute`.
  - Browsers decode entities in every attribute (`href`, `onclick`, …), so the meaning is preserved:
    `?a=1&b=2` becomes the correct `&amp;`.
  - Risk: double-escaping in application code that already escapes attribute values itself.
  - Minimal variant: escape only `"` → `&quot;`. A raw `"` inside a double-quoted attribute is always
    malformed, so this variant has nearly no compatibility risk.
- **B. runtime: escape data, not labels.**
  - Escape textarea contents, input values (if A is not adopted), and master-table text cells built from
    bean data, in the form helpers and in `BaseMasterTableView`.
  - Leave UI labels and tag bodies in general as raw text: applications deliberately put HTML in labels.
  - Add an `escape` helper in util that also handles `"` (and `'`).
  - Consider an overridable hook (e.g. `escapeDataValue(String)` in the helpers and table view) so an
    application can change or disable the policy.
- **C. Deprecate `BaseHTMLView.getParameter()`**: its input escaping would double-escape once output escaping
  is in place.

Mark as `/!\` in the release notes: applications that pre-escape values or rely on raw HTML in data cells
would see a visible change.

## Open question: where the policy belongs

Position under consideration: codegen-html is a low-level HTML generation library. Injection protection is a
policy choice that should be left to the application developer, not imposed by codegen-html.

Considerations:
- Keeping text bodies raw in codegen-html is consistent with its design (`HtmlCodeFragment`, `CData`, raw
  labels).
- Escaping `"` in attribute values is closer to correct serialization than to policy: output with an
  unescaped `"` is malformed whatever the trust level. Most low-level HTML builders escape attributes by
  default and offer a raw escape hatch.
- The runtime renders user data through generated forms and tables that the application developer does not
  write line by line. If the runtime leaves escaping to the developer, they must override the form helpers
  and table cell methods to add it. So layer B (in the runtime, with an overridable hook) may still be
  needed even if codegen-html stays policy-free.
- Whatever is chosen, the decision should be documented in `docs/architecture/runtime1.tex` (the HTML
  generation section currently has a warnbox describing the present, non-escaping behaviour).
