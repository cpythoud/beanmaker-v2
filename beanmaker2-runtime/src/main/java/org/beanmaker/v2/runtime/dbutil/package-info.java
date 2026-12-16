/**
 * Database helpers for generated code and applications: look-ups of single beans
 * ({@link org.beanmaker.v2.runtime.dbutil.SingleElements}, {@link org.beanmaker.v2.runtime.dbutil.Codes}), result
 * set readers ({@link org.beanmaker.v2.runtime.dbutil.ListOf}, {@link org.beanmaker.v2.runtime.dbutil.SetOf}),
 * association tables, transactions ({@link org.beanmaker.v2.runtime.dbutil.Transactions}), and the helpers with
 * which an application implements its labels and languages ({@link org.beanmaker.v2.runtime.dbutil.LabelHelper},
 * {@link org.beanmaker.v2.runtime.dbutil.CascadingLabelHelper},
 * {@link org.beanmaker.v2.runtime.dbutil.LanguageHelper}, {@link org.beanmaker.v2.runtime.dbutil.LocalLabelCache}).
 * <br>
 * Table and field names are inserted into the SQL as is: they must come from code, never from user input.
 */
package org.beanmaker.v2.runtime.dbutil;
