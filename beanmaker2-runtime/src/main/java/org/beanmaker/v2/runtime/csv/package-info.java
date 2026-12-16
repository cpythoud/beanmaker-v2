/**
 * Import of CSV files into the tables of beans. A {@link org.beanmaker.v2.runtime.csv.DataFile} is parsed into
 * {@link org.beanmaker.v2.runtime.csv.DataEntries}, then the generated import class, built on
 * {@link org.beanmaker.v2.runtime.csv.BeanImportBase}, saves each record that its
 * {@link org.beanmaker.v2.runtime.csv.DataValidator} accepts, in a single transaction.
 */
package org.beanmaker.v2.runtime.csv;
