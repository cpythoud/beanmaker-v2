package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.StrongTag;
import org.beanmaker.v2.codegen.html.TableTag;
import org.beanmaker.v2.codegen.html.Tag;
import org.beanmaker.v2.codegen.html.TbodyTag;
import org.beanmaker.v2.codegen.html.TdTag;
import org.beanmaker.v2.codegen.html.ThTag;
import org.beanmaker.v2.codegen.html.TrTag;

import java.util.List;

/**
 * Builds simple two-column tables (label, value) that display the data of a bean, one row per field.
 * <p>
 * The table has the ID {@code <beanName>_<id>} and the CSS classes {@code display-table display-table-<beanName>};
 * each row has the CSS classes {@code display-table-row display-table-row-<field>} and {@code even} or {@code odd}.
 * Labels and values are inserted as they are: they must already be escaped.
 */
public class HtmlTableHelper {

	/**
	 * The CSS class of the table, "display-table" by default.
	 */
	protected String tableCssClass = "display-table";
	/**
	 * The prefix of the CSS class of the table that is followed by the bean name; "display-table" by default.
	 */
	protected String beanTableCssClassPrefix = tableCssClass;

	/**
	 * The CSS class of the rows, "display-table-row" by default.
	 */
	protected String rowCssClass = "display-table-row";
	/**
	 * The prefix of the CSS class of a row that is followed by the field name; "display-table-row" by default.
	 */
	protected String beanRowCssClassPrefix = rowCssClass;

	/**
	 * Not used to build tables: see {@link Row#Row(String, String, String, boolean)}; false by default.
	 */
	protected boolean useStrongInsteadOfTh = false;

	/**
	 * Sets the CSS class of the table. The bean-specific prefix does not change.
	 * @param tableCssClass the CSS class.
	 */
	public void setTableCssClass(String tableCssClass) {
		this.tableCssClass = tableCssClass;
	}

	/**
	 * Sets the prefix of the CSS class of the table that is followed by the bean name.
	 * @param beanTableCssClassPrefix the prefix.
	 */
	public void setBeanTableCssClassPrefix(String beanTableCssClassPrefix) {
		this.beanTableCssClassPrefix = beanTableCssClassPrefix;
	}

	/**
	 * Sets the CSS class of the rows. The field-specific prefix does not change.
	 * @param rowCssClass the CSS class.
	 */
	public void setRowCssClass(String rowCssClass) {
		this.rowCssClass = rowCssClass;
	}

	/**
	 * Sets the prefix of the CSS class of a row that is followed by the field name.
	 * @param beanRowCssClassPrefix the prefix.
	 */
	public void setBeanRowCssClassPrefix(String beanRowCssClassPrefix) {
		this.beanRowCssClassPrefix = beanRowCssClassPrefix;
	}

	/**
	 * Records whether labels should be displayed in bold data cells instead of header cells. This setting is not used
	 * to build tables: it is set row by row.
	 * @param useStrongInsteadOfTh the setting.
	 */
	public void setUseStrongInsteadOfTh(boolean useStrongInsteadOfTh) {
		this.useStrongInsteadOfTh = useStrongInsteadOfTh;
	}

	/**
	 * {@return the CSS class of the table}
	 */
	public String getTableCssClass() {
		return tableCssClass;
	}

	/**
	 * {@return the prefix of the CSS class of the table that is followed by the bean name}
	 */
	public String getBeanTableCssClassPrefix() {
		return beanTableCssClassPrefix;
	}

	/**
	 * {@return the CSS class of the rows}
	 */
	public String getRowCssClass() {
		return rowCssClass;
	}

	/**
	 * {@return the prefix of the CSS class of a row that is followed by the field name}
	 */
	public String getBeanRowCssClassPrefix() {
		return beanRowCssClassPrefix;
	}

	/**
	 * {@return the setting recorded by setUseStrongInsteadOfTh()}
	 */
	public boolean shouldUseStrongInsteadOfTh() {
		return useStrongInsteadOfTh;
	}

	/**
	 * A row of the table: the label and the value of a field.
	 */
	public static class Row {

		private final String fieldName;
		private final String label;
		private final String value;
		private final boolean useStrongInsteadOfTh;

		/**
		 * Creates a row whose label is a header cell.
		 * @param fieldName the name of the field, used in the CSS class of the row.
		 * @param label the label, not escaped.
		 * @param value the value, not escaped.
		 */
		public Row(String fieldName, String label, String value) {
			this(fieldName, label, value, false);
		}

		/**
		 * Creates a row.
		 * @param fieldName the name of the field, used in the CSS class of the row.
		 * @param label the label, not escaped.
		 * @param value the value, not escaped.
		 * @param useStrongInsteadOfTh true to display the label in bold in a data cell instead of a header cell.
		 */
		public Row(String fieldName, String label, String value, boolean useStrongInsteadOfTh) {
			this.fieldName = fieldName;
			this.label = label;
			this.value = value;
			this.useStrongInsteadOfTh = useStrongInsteadOfTh;
		}
		
		private TrTag getCode(String rowCssClass, String beanRowCssClassPrefix, int index) {
			return new TrTag()
					.cssClass(getCssClasses(rowCssClass, beanRowCssClassPrefix, index))
					.child(getRowTitle())
					.child(new TdTag(value));
		}

		private Tag<?> getRowTitle() {
			if (useStrongInsteadOfTh)
				return new TdTag().child(new StrongTag(label));

			return new ThTag(label);
		}

		private String getCssClasses(String rowCssClass, String beanRowCssClassPrefix, int index) {
			return rowCssClass + " " + beanRowCssClassPrefix + "-" + fieldName
					+ (index % 2 == 0 ? " even" : " odd");
		}
	}

	/**
	 * Builds a table.
	 * @param beanName the name of the bean, used in the ID and the CSS classes of the table.
	 * @param id the ID of the bean, used in the ID of the table.
	 * @param rows the rows.
	 * @return the HTML code of the table.
	 */
	public String getTable(String beanName, long id, List<Row> rows) {
		return getTableCode(beanName, id, rows).toString();
	}

	/**
	 * Builds a table.
	 * @param beanName the name of the bean, used in the ID and the CSS classes of the table.
	 * @param id the ID of the bean, used in the ID of the table.
	 * @param rows the rows.
	 * @return the table.
	 */
	protected TableTag getTableCode(String beanName, long id, List<Row> rows) {
		TbodyTag body = new TbodyTag();

		int index = 0;
		for (Row row: rows)
			body.child(row.getCode(rowCssClass, beanRowCssClassPrefix, ++index));

		return new TableTag()
				.id(getTableId(beanName, id))
				.cssClass(getCssClasses(beanName))
				.child(body);
	}

	/**
	 * Returns the HTML ID of a table.
	 * @param beanName the name of the bean.
	 * @param id the ID of the bean.
	 * @return {@code <beanName>_<id>}.
	 */
	protected String getTableId(String beanName, long id) {
		return beanName + "_" + id;
	}

	/**
	 * Returns the CSS classes of a table.
	 * @param beanName the name of the bean.
	 * @return the table class and the bean-specific class.
	 */
	protected String getCssClasses(String beanName) {
		return tableCssClass + " " + beanTableCssClassPrefix + "-" + beanName;
	}

	/**
	 * Formats a label and a value as a line of plain text, separated by " : ".
	 * @param label the label.
	 * @param value the value.
	 * @return the line, ending with a new line.
	 */
	public static String getTextRow(String label, String value) {
		return getTextRow(label, value, " : ");
	}

	/**
	 * Formats a label and a value as a line of plain text.
	 * @param label the label.
	 * @param value the value.
	 * @param separator the separator between the label and the value.
	 * @return the line, ending with a new line.
	 */
	public static String getTextRow(String label, String value, String separator) {
		return label + separator + value + "\n";
	}
	
}
