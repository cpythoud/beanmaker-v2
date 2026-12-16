/**
 * The Beanmaker runtime: the classes that generated code extends or uses, to read, edit, validate and display beans.
 * <br>
 * Read-only beans implement {@link org.beanmaker.v2.runtime.DbBeanInterface}, and editors extend
 * {@link org.beanmaker.v2.runtime.DbBeanEditor}, which saves, validates and deletes records. Each bean has
 * {@link org.beanmaker.v2.runtime.DbBeanParameters} (its table, fields and ordering) and a
 * {@link org.beanmaker.v2.runtime.DbBeanLocalization} (its language, label names and messages).
 * <br>
 * The HTML side has three parts:
 * <ul>
 *     <li>forms: {@link org.beanmaker.v2.runtime.BaseHTMLView} builds them with an
 *     {@link org.beanmaker.v2.runtime.HtmlFormHelper} (Bootstrap 3, Bootstrap 5 or W3.CSS), configured field by
 *     field with {@link org.beanmaker.v2.runtime.HFHParameters};</li>
 *     <li>tables: {@link org.beanmaker.v2.runtime.BaseMasterTableView}, filtered and sorted in the browser;</li>
 *     <li>servlets: {@link org.beanmaker.v2.runtime.OperationsBaseServlet} implements the client-server protocol
 *     (get a form, submit it, delete a bean, change its order, display a table).</li>
 * </ul>
 * Labels, languages and files belong to the application: the runtime only knows interfaces such as
 * {@link org.beanmaker.v2.runtime.DbBeanLanguage}, {@link org.beanmaker.v2.runtime.DbBeanLabel} and
 * {@link org.beanmaker.v2.runtime.DbBeanFile}, implemented through the generated {@code LabelManager} and
 * {@code LocalFileManager} classes.
 */
package org.beanmaker.v2.runtime;
