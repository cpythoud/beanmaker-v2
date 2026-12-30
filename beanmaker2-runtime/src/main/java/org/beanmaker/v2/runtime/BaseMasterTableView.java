package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.ATag;
import org.beanmaker.v2.codegen.html.CData;
import org.beanmaker.v2.codegen.html.HtmlCodeFragment;
import org.beanmaker.v2.codegen.html.InputTag;
import org.beanmaker.v2.codegen.html.OptionTag;
import org.beanmaker.v2.codegen.html.PTag;
import org.beanmaker.v2.codegen.html.SelectTag;
import org.beanmaker.v2.codegen.html.SpanTag;
import org.beanmaker.v2.codegen.html.TableTag;
import org.beanmaker.v2.codegen.html.Tag;
import org.beanmaker.v2.codegen.html.TbodyTag;
import org.beanmaker.v2.codegen.html.TdTag;
import org.beanmaker.v2.codegen.html.ThTag;
import org.beanmaker.v2.codegen.html.TheadTag;
import org.beanmaker.v2.codegen.html.TrTag;
import org.beanmaker.v2.codegen.html.util.CssClasses;

import org.beanmaker.v2.util.Money;
import org.beanmaker.v2.util.HTMLText;
import org.beanmaker.v2.util.Strings;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import java.text.DateFormat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The base class of the interactive HTML tables of beans, extended by the generated package-wide
 * {@code LocalMasterTableView} class and then by each {@code BeanMasterTableViewBase}.
 * <p>
 * A table has a header of two or three rows: a filter row (a text input or a drop-down list per column), an
 * optional super-title row and a title row (sortable titles). The body has one row per bean. The first column of
 * every row is the "operation" column: the link that removes all filters in the header, and the edit, detail and
 * ordering links in the body. A delete link can end each row.
 * <p>
 * The generated code provides the bean-specific parts: {@link #getFilterRow()}, {@link #getTitleRow()},
 * {@link #getData()}, {@link #getLineCount()} and {@link #addDataToLine(TrTag, DbBeanInterface)}. This class
 * provides everything else. The filtering, sorting, show more/less and reordering are done in the browser by
 * {@code cctable2.js}, which relies on the CSS classes and {@code data-} attributes set here: the CSS class names
 * are exposed as protected fields, so that subclasses can adapt them. Every cell of a column has the CSS class
 * {@code tb-<field>}, and every filter the name {@code tb-<field>}.
 * <p>
 * All the texts of a table are labels: {@code cct_no_data}, {@code cct_remove_filtering}, {@code cct_total},
 * {@code cct_shown}, {@code cct_filtered}, {@code cct_move_up}, {@code cct_move_down}, {@code cct_show_more},
 * {@code cct_show_less}, {@code cct_excel_export}, {@code tooltip_edit}, {@code tooltip_delete},
 * {@code tooltip_detail}, {@code yes} and {@code no}.
 */
public abstract class BaseMasterTableView extends BaseView implements MasterTableView {

    /**
     * The HTML ID of the table, also used as a prefix of the IDs of its elements.
     */
    protected String tableId;

    /**
     * The CSS class prefix of the icons; the icon name is appended to it. Glyphicons by default.
     */
    protected String iconLibrary = "glyphicons glyphicons-";
    /**
     * The CSS class prefix of the file type icons; the icon name is appended to it.
     */
    protected String filetypeIconLibrary = "filetypes filetypes-";

    /**
     * The CSS class of the table, "cctable" by default.
     */
    protected String tableCssClass = "cctable";
    /**
     * The CSS class of the header cells of the operation column, or null.
     */
    protected String thResetCssClass = null;
    /**
     * The CSS class of the body cells of the operation column, or null.
     */
    protected String tdResetCssClass = null;
    /**
     * The CSS class of the cells of the filter row, or null.
     */
    protected String thFilterCssClass = null;
    /**
     * Not used by this class.
     */
    protected String tdFilterCssClass = null;
    /**
     * The CSS class of the title cells, or null.
     */
    protected String thTitleCssClass = null;
    /**
     * The CSS class of the super-title cells, or null.
     */
    protected String thSuperTitleCssClass = null;
    /**
     * The CSS class of the cells that contain operation links.
     */
    protected String tdOperationCssClass = "tb-operation-group";

    /**
     * The CSS class of the filter row, or null.
     */
    protected String trFilterCssClass = null;
    /**
     * The CSS class of the title row, or null.
     */
    protected String trTitleCssClass = null;
    /**
     * The CSS class of the super-title row, or null.
     */
    protected String trSuperTitleCssClass = null;

    /**
     * The icon of the link that removes all filters.
     */
    protected String removeFilteringIcon = "remove-circle";
    /**
     * The CSS class of the filter inputs and drop-down lists.
     */
    protected String formElementFilterCssClass = "tb-filter";
    /**
     * The size of the filter text inputs, or 0 for the default size.
     */
    protected int inputTagSize = 0;
    /**
     * The CSS class of the link that removes all filters.
     */
    protected String removeFilteringLinkCssClass = "tb-nofilter";
    /**
     * {@return the content of the link that removes all filters: an icon with the label cct_remove_filtering as title}
     */
    protected Tag<?> removeFilteringHtmlTags() {
        return new SpanTag()
                .cssClass(iconLibrary + removeFilteringIcon)
                .title(dbBeanLocalization.getLabel("cct_remove_filtering"));
    }

    /**
     * True to display the ID of the beans in a column; false by default.
     */
    protected boolean displayId = false;
    /**
     * Not used by this class; false by default.
     */
    protected boolean displaySid = false;
    /**
     * Not used by this class; true by default.
     */
    protected boolean displayAllLanguages = true;
    /**
     * Not used by this class; false by default.
     */
    protected boolean useSafeLabels = false;

    /**
     * True if the columns are sorted when their title is clicked; true by default.
     */
    protected boolean sortOnHeaderClick = true;
    /**
     * The CSS class of the titles that sort their column when clicked.
     */
    protected String sortableOnHeaderClickCssClass = "tb-sort";

    /**
     * {@return the name of true in boolean filters and cells: the label yes}
     */
    protected String yesName() {
        return dbBeanLocalization.getLabel("yes");
    }
    /**
     * {@return the name of false in boolean filters and cells: the label no}
     */
    protected String noName() {
        return dbBeanLocalization.getLabel("no");
    }

    /**
     * The sort and filter value of true, "A" by default, so that true sorts before false.
     */
    protected String yesValue = "A";
    /**
     * The sort and filter value of false, "Z" by default.
     */
    protected String noValue = "Z";
    /**
     * {@return the content of a deprecated boolean cell for true: a check mark}
     */
    protected String yesDisplay() {
        return "✔";
    }
    /**
     * {@return the content of a deprecated boolean cell for false: nothing}
     */
    protected String noDisplay() {
        return "";
    }

    /**
     * The format of dates in deprecated date cells; the default format of the JVM locale if null.
     */
    protected DateFormat dateFormat = null;
    /**
     * The format of times in deprecated time cells; the default format of the JVM locale if null.
     */
    protected DateFormat timeFormat = null;
    /**
     * The format of timestamps in deprecated timestamp cells; the default format of the JVM locale if null.
     */
    protected DateFormat datetimeFormat = null;

    /**
     * The CSS class of deprecated boolean cells.
     */
    protected String booleanCenterValueCssClass = "center";

    /**
     * The number of digits of the zero-filled numbers used to sort and filter; 18 by default.
     */
    protected int zeroFilledMaxDigits = 18;

    /**
     * The number of columns that have a title, counted while the title row is created; used by the "no data" line.
     */
    protected int columnCount = 0;

    /**
     * {@return the message of an empty table: the label cct_no_data}
     */
    protected String noDataMessage() {
        return dbBeanLocalization.getLabel("cct_no_data");
    }

    /**
     * {@return the text after the total number of lines in the summary: the label cct_total}
     */
    protected String summaryTotalLabel() {
        return dbBeanLocalization.getLabel("cct_total");
    }
    /**
     * {@return the text after the number of lines shown in the summary: the label cct_shown}
     */
    protected String summaryShownLabel() {
        return dbBeanLocalization.getLabel("cct_shown");
    }
    /**
     * {@return the text after the number of lines filtered out in the summary: the label cct_filtered}
     */
    protected String summaryFilteredOutLabel() {
        return dbBeanLocalization.getLabel("cct_filtered");
    }

    /**
     * True if the rows have an HTML ID {@code <tableId>_row_<idOrSid>}; true by default.
     */
    protected boolean showBeanIdInRowId = true;
    /**
     * True if the IDs of rows and links contain the SID of the beans instead of their ID; false by default.
     */
    protected boolean useSids = false;

    /**
     * The icon of edit links.
     */
    protected String editIcon = "edit";
    /**
     * The icon of delete links.
     */
    protected String deleteIcon = "bin";
    /**
     * The icon of detail links.
     */
    protected String detailIcon = "new-window";
    /**
     * True to show edit and delete links; false by default.
     * @see #showEditLink(DbBeanInterface)
     */
    protected boolean showEditLinks = false;
    /**
     * True to show detail links; false by default.
     */
    protected boolean showDetailLinks = false;
    /**
     * Not used by this class.
     */
    protected String detailUrl = "#";

    /**
     * The tooltip of edit links: the label tooltip_edit.
     */
    protected String editTooltip = dbBeanLocalization.getLabel("tooltip_edit");
    /**
     * The tooltip of delete links: the label tooltip_delete.
     */
    protected String deleteTooltip = dbBeanLocalization.getLabel("tooltip_delete");
    /**
     * The tooltip of detail links: the label tooltip_detail.
     */
    protected String detailTooltip = dbBeanLocalization.getLabel("tooltip_detail");

    /**
     * Appended to the bean name in the HTML ID prefix of edit links; empty by default.
     */
    protected String editIdSuffix = "";
    /**
     * The prefix of the CSS class of edit links, followed by the bean name.
     */
    protected String editCssClassPrefix = "edit_";
    /**
     * Appended to the bean name in the HTML ID prefix of detail links.
     */
    protected String detailIdSuffix = "_detail";
    /**
     * The prefix of the CSS class of detail links, followed by the bean name.
     */
    protected String detailCssClassPrefix = "goto_detail_";
    /**
     * Appended to the bean name in the HTML ID prefix of delete links.
     */
    protected String deleteIdSuffix = "Del";
    /**
     * The prefix of the CSS class of delete links, followed by the bean name.
     */
    protected String deleteCssClassPrefix = "delete_";


    /**
     * {@return the tooltip of edit links}
     */
    protected String editLabel() {
        return editTooltip;
    }

    /**
     * {@return the tooltip of delete links}
     */
    protected String deleteLabel() {
        return deleteTooltip;
    }

    /**
     * {@return the tooltip of detail links}
     */
    protected String detailLabel() {
        return detailTooltip;
    }

    /**
     * {@return the tooltip of "move up" links: the label cct_move_up}
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected String moveUpLabel() {
        return dbBeanLocalization.getLabel("cct_move_up");
    }
    /**
     * {@return the tooltip of "move down" links: the label cct_move_down}
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected String moveDownLabel() {
        return dbBeanLocalization.getLabel("cct_move_down");
    }
    /**
     * The icon of "move up" links.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected String moveUpIcon = "chevron-up";
    /**
     * The icon of "move down" links.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected String moveDownIcon = "chevron-down";
    /**
     * True to show "move up" and "move down" links in tables of beans with an item order; false by default.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected boolean showOrderingLinks = false;

    /**
     * True if the table has "show more" and "show less" links, which show or hide the maskable columns; false by
     * default.
     */
    protected boolean doDataToggle = false;
    /**
     * True if the maskable columns are shown initially; false by default.
     */
    protected boolean showAllData = false;
    /**
     * {@return the tooltip of the "show more" link: the label cct_show_more}
     */
    protected String showMoreLabel() {
        return dbBeanLocalization.getLabel("cct_show_more");
    }
    /**
     * {@return the tooltip of the "show less" link: the label cct_show_less}
     */
    protected String showLessLabel() {
        return dbBeanLocalization.getLabel("cct_show_less");
    }
    /**
     * The icon of the "show more" link.
     */
    protected String showMoreIcon = "eye-plus";
    /**
     * The icon of the "show less" link.
     */
    protected String showLessIcon = "eye-minus";
    /**
     * The CSS class of a table whose maskable columns are shown.
     */
    protected String showMoreCssClass = "tb-show-more";
    /**
     * The CSS class of a table whose maskable columns are hidden.
     */
    protected String showLessCssClass = "tb-show-less";
    /**
     * The CSS class of the cells of maskable columns.
     */
    protected String maskableCssClass = "tb-maskable";
    /**
     * The CSS class of the "show more" and "show less" links.
     */
    protected String maskingLinkCssClass = "tb-masking-link";
    /**
     * The CSS class of the hidden one of the "show more" and "show less" links.
     */
    protected String maskedCssClass = "tb-masked";
    /**
     * The CSS class of the header cell that contains the "show more" and "show less" links, or null.
     */
    protected String thShowDataToogleCssClass = null;

    /**
     * True to allow reordering beans with an item order by drag and drop; false by default.
     */
    protected boolean enableDragNDrop = false;
    /**
     * The CSS class of a table body whose rows can be reordered by drag and drop.
     */
    protected String sortableCssClass = "tb-sortable";
    /**
     * The icon of the drag handle.
     */
    protected String dragNDropActiveIcon = "resize-vertical";
    /**
     * The CSS class of the drag handle.
     */
    protected String dragNDropDragElementCssClass = "tb-reorder";

    /**
     * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
     */
    @Deprecated(since = "2.5")
    protected TableLocalOrderContext localOrderContext = null;
    /**
     * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
     */
    @Deprecated(since = "2.5")
    protected String localOrderingTable = null;

    /**
     * The CSS class of the summation row.
     */
    protected String sumLineCssClass = "tb-summation-line";
    /**
     * The CSS class of the cells of the summation row.
     */
    protected String sumCellCssClass = "tb-summation-data";

    // ! Infrastructure exports Excel reste provisoirement en place, mais pas d'implémentation dans la première version
    /**
     * True to display an Excel export link in the title row; false by default. The export itself is not implemented by
     * the runtime.
     */
    protected boolean excelExportAvailable = false;
    /**
     * Appended to the table ID in the HTML ID of the Excel export link.
     */
    protected String excelExportIdSuffix = "excel";
    /**
     * The CSS class of the Excel export link.
     */
    protected String excelExportCssClass = "excel_export";
    /**
     * The file type icon of the Excel export link.
     */
    protected String excelExportIcon = "xlsx";
    /**
     * {@return the content of the Excel export link: an icon with the label cct_excel_export as title}
     */
    protected Tag<?> excelExportHtmlTags() {
        return new SpanTag()
                .cssClass(filetypeIconLibrary + excelExportIcon)
                .title(dbBeanLocalization.getLabel("cct_excel_export"));
    }

    /**
     * True once the Excel export link has been added to a title row, so that it appears only once.
     */
    protected boolean excelExportDownloadLinkAlreadyShown = false;
    /**
     * Parameters added as {@code data-} attributes to the Excel export link; set them in
     * {@link #initExcelExportExtraParameters()}.
     */
    protected Map<String, String> excelExportExtraParameters = new HashMap<>();

    /**
     * The time taken by the last rendering of the table, in milliseconds.
     */
    protected long masterTableRenderingTimeInMillis = 0;

    /**
     * Creates a table.
     * @param tableId the HTML ID of the table.
     * @param dbBeanLocalization the localization of the bean, which provides the labels.
     */
    public BaseMasterTableView(String tableId, DbBeanLocalization dbBeanLocalization) {
        super(dbBeanLocalization);
        this.tableId = tableId;
    }

    @Override
    public String getMasterTable() {
        return composeMasterTable();
    }

    /**
     * Renders the table: runs {@link #executePreRenderingExtraActions()}, resets the column count and the Excel export
     * state, calls {@link #initExcelExportExtraParameters()}, renders {@link #getMasterTableTag()}, then records the
     * rendering time and calls {@link #logMasterTableRenderingTime()}.
     * @return the HTML code of the table.
     */
    protected String composeMasterTable() {
        long startTime = System.nanoTime();
        executePreRenderingExtraActions();

        columnCount = 0;

        excelExportDownloadLinkAlreadyShown = false;
        initExcelExportExtraParameters();

        String table = getMasterTableTag().toString();
        masterTableRenderingTimeInMillis = (System.nanoTime() - startTime) / 1_000_000;
        logMasterTableRenderingTime();
        return table;
    }

    /**
     * Sets whether the maskable columns are shown initially.
     * @param showAllData true to show them.
     */
    public void setShowAllData(boolean showAllData) {
        this.showAllData = showAllData;
    }

    /**
     * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
     */
    @Deprecated(since = "2.5")
    public void setLocalOrderContext(TableLocalOrderContext localOrderContext) {
        this.localOrderContext = localOrderContext;
    }

    /**
     * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
     */
    @Deprecated(since = "2.5")
    public void setLocalOrderingTable(String localOrderingTable) {
        this.localOrderingTable = localOrderingTable;
    }

    /**
     * {@return the table, with its head and body, as a tag that can still be modified}
     */
    public TableTag getMasterTableTag() {
        return getTable().child(getHead()).child(getBody());
    }

    /**
     * {@return the empty table element, with its ID and CSS classes}
     */
    protected TableTag getTable() {
        String dataToggleCssClass;
        if (doDataToggle) {
            if (showAllData)
                dataToggleCssClass = " " + showMoreCssClass;
            else
                dataToggleCssClass = " " + showLessCssClass;
        } else {
            dataToggleCssClass = "";
        }

        return new TableTag()
                .cssClass(tableCssClass + dataToggleCssClass)
                .id(tableId);
    }

    /**
     * Creates the head of the table: the filter row and the title row. Override this function to use
     * {@link #getThreeLineHead()}, {@link #getNoFilterAndSuperTitleHead()} or {@link #getTitleOnlyHead()} instead.
     * @return the head.
     */
    protected TheadTag getHead() {
        TheadTag head = new TheadTag();

        head.child(getFilterRow());
        head.child(getTitleRow());

        return head;
    }

    /**
     * {@return the body of the table: the rows of getData(), or a "no data" row}
     */
    protected TbodyTag getBody() {
        TbodyTag body = new TbodyTag();

        if (enableDragNDrop)
            body.cssClass(sortableCssClass);

        int count = 0;
        for (TrTag tr: getData()) {
            body.child(tr);
            ++count;
        }
        if (count == 0)
            body.child(getNoDataAvailableLine());

        return body;
    }

    /**
     * {@return the rows of the table, one per bean; implemented by generated code}
     */
    protected abstract List<TrTag> getData();

    /**
     * {@return the number of beans in the table, displayed in the summary}
     */
    protected abstract long getLineCount();

    /**
     * {@return the row displayed when the table is empty, with the label cct_no_data}
     */
    protected TrTag getNoDataAvailableLine() {
        return getNoDataAvailableLine(noDataMessage());
    }

    /**
     * Creates the row displayed when the table is empty, spanning the columns counted so far.
     * @param message the message.
     * @return the row.
     */
    protected TrTag getNoDataAvailableLine(String message) {
        return getNoDataAvailableLine(message, columnCount);
    }

    /**
     * Creates the row displayed when the table is empty.
     * @param message the message.
     * @param columnCount the number of columns the message spans.
     * @return the row.
     */
    protected TrTag getNoDataAvailableLine(String message, int columnCount) {
        return new TrTag().child(
                new TdTag().cssClass(tdResetCssClass)
        ).child(
                new TdTag(message).colspan(columnCount)
        );
    }

    /**
     * {@return the filter row; generated code adds one filter cell per column to getDefaultStartOfFilterRow()}
     */
    protected TrTag getFilterRow() {
        return getDefaultStartOfFilterRow();
    }

    /**
     * {@return the title row; generated code adds one title cell per column to getDefaultStartOfTitleRow()}
     */
    protected TrTag getTitleRow() {
        return getDefaultStartOfTitleRow();
    }

    /**
     * {@return a filter row that only contains the cell with the link that removes all filters}
     */
    protected TrTag getDefaultStartOfFilterRow() {
        TrTag filterRow = new TrTag().child(getRemoveFilteringCellWithLink());

        if (trFilterCssClass != null)
            filterRow.cssClass(trFilterCssClass);

        return filterRow;
    }

    /**
     * {@return a title row that only contains the cell of the operation column, with the Excel export link if it is
     * available and not shown yet}
     */
    protected TrTag getDefaultStartOfTitleRow() {
        TrTag titleRow = new TrTag();

        if (excelExportDownloadLinkAlreadyShown || !excelExportAvailable)
            titleRow.child(getRemoveFilteringCell());
        else {
            titleRow.child(getDownloadExcelFileCellWithLink());
            excelExportDownloadLinkAlreadyShown = true;
        }

        if (trTitleCssClass != null)
            titleRow.cssClass(trTitleCssClass);

        return titleRow;
    }

    /**
     * {@return a summation row that only contains the cell of the operation column}
     */
    protected TrTag getDefaultStartOfSummationRow() {
        TrTag summationRow = new TrTag().cssClass(sumLineCssClass);

        summationRow.child(getTableCellForRemoveFilteringPlaceholder());

        return summationRow;
    }

    /**
     * {@return the header cell of the operation column, with the link that removes all filters}
     */
    protected ThTag getRemoveFilteringCellWithLink() {
        return getRemoveFilteringCell().child(
                new ATag().href("#")
                        .cssClass(removeFilteringLinkCssClass)
                        .child(removeFilteringHtmlTags())
        );
    }

    /**
     * {@return an empty header cell of the operation column}
     */
    protected ThTag getRemoveFilteringCell() {
        ThTag cell = new ThTag();

        if (thResetCssClass != null)
            cell.cssClass(thResetCssClass);

        return cell;
    }

    /**
     * {@return the header cell of the operation column, with the Excel export link}
     */
    protected ThTag getDownloadExcelFileCellWithLink() {
        return getRemoveFilteringCell().child(getDownloadExcelFileLink());
    }

    /**
     * {@return the Excel export link, with the extra parameters as data- attributes}
     */
    protected ATag getDownloadExcelFileLink() {
        ATag link = new ATag()
                .href("#")
                .id(tableId + "_" + excelExportIdSuffix)
                .cssClass(removeFilteringLinkCssClass + " " + excelExportCssClass)
                .child(excelExportHtmlTags());

        for (Map.Entry<String, String> parameter: excelExportExtraParameters.entrySet())
            link.data(parameter.getKey(), parameter.getValue());

        return link;
    }

    /**
     * {@return an empty cell of the filter row}
     */
    protected ThTag getTableFilterCell() {
        ThTag cell = new ThTag();

        if (thFilterCssClass != null)
            cell.cssClass(thFilterCssClass);

        return cell;
    }

    /**
     * Creates a filter cell with a text input.
     * @param name the name of the field.
     * @return the cell.
     */
    protected ThTag getStringFilterCell(String name) {
        return getTableFilterCell().child(getStringFilterTag(name));
    }

    /**
     * Creates the text input of a filter, named {@code tb-<name>}.
     * @param name the name of the field.
     * @return the input.
     */
    protected InputTag getStringFilterTag(String name) {
        var filterField = new InputTag(InputTag.InputType.TEXT)
                .name("tb-" + name)
                .cssClass(formElementFilterCssClass)
                .attribute("autocomplete", "off");

        if (inputTagSize > 0)
            filterField.size(inputTagSize);

        return filterField;
    }

    /**
     * Creates a filter cell with a yes/no drop-down list.
     * @param name the name of the field.
     * @return the cell.
     */
    protected ThTag getBooleanFilterCell(String name) {
        return getTableFilterCell().child(getBooleanFilterTag(name));
    }

    /**
     * Creates a yes/no drop-down list filter, named {@code tb-<name>}, whose values are {@link #yesValue} and
     * {@link #noValue}.
     * @param name the name of the field.
     * @return the drop-down list.
     */
    protected SelectTag getBooleanFilterTag(String name) {
        return new SelectTag()
                .name("tb-" + name)
                .cssClass(formElementFilterCssClass)
                .child(new OptionTag("", "").selected())
                .child(new OptionTag(yesName(), yesValue))
                .child(new OptionTag(noName(), noValue));
    }

    /**
     * Creates a filter cell with a drop-down list whose options are their own values.
     * @param name the name of the field.
     * @param values the options.
     * @return the cell.
     */
    protected ThTag getBasicSelectFilterCell(String name, List<String> values) {
        return getTableFilterCell().child(getBasicSelectFilterTag(name, values));
    }

    /**
     * Creates a drop-down list filter whose options are their own values (escaped), named {@code tb-<name>}.
     * @param name the name of the field.
     * @param values the options.
     * @return the drop-down list.
     */
    protected SelectTag getBasicSelectFilterTag(String name, List<String> values) {
        var select = new SelectTag().name("tb-" + name).cssClass(formElementFilterCssClass);

        select.child(new OptionTag("", "").selected());
        for (String value: values)
            select.child(new OptionTag(escapeDataValue(value)));

        return select;
    }

    /**
     * An option of a filter drop-down list.
     * @param name the displayed text.
     * @param value the value, compared with the filter values of the cells.
     */
    protected record FilterNameValuePair(String name, String value) { }

    /**
     * Creates a filter cell with a drop-down list of name/value options.
     * @param name the name of the field.
     * @param nameValuePairs the options.
     * @return the cell.
     */
    protected ThTag getPairBasedSelectFilterCell(String name, List<FilterNameValuePair> nameValuePairs) {
        return getTableFilterCell().child(getPairBasedSelectFilterTag(name, nameValuePairs));
    }

    /**
     * Creates a drop-down list filter of name/value options, named {@code tb-<name>}. The names are escaped.
     * @param name the name of the field.
     * @param nameValuePairs the options.
     * @return the drop-down list.
     */
    protected SelectTag getPairBasedSelectFilterTag(String name, List<FilterNameValuePair> nameValuePairs) {
        var select = new SelectTag().name("tb-" + name).cssClass(formElementFilterCssClass);

        select.child(new OptionTag("", "").selected());
        for (var pair: nameValuePairs)
            select.child(new OptionTag(escapeDataValue(pair.name()), pair.value()));

        return select;
    }

    /**
     * Creates a filter cell with a drop-down list of beans, whose values are their zero-filled IDs, or their SIDs.
     * @param name the name of the field.
     * @param pairs the options, identified by an ID or a SID.
     * @return the cell.
     * @throws IllegalArgumentException if an identifier is null, blank or negative, or has too many digits.
     * @see MasterTableCellDefinition#createBeanValueCellDefinition(String, DbBeanInterface, DbBeanLocalization, int)
     */
    protected ThTag getAdvancedSelectFilterCell(String name, List<IdNamePair> pairs) {
        SelectTag select = new SelectTag().name("tb-" + name).cssClass(formElementFilterCssClass);

        select.child(new OptionTag("", "").selected());
        for (IdNamePair pair: pairs)
            select.child(new OptionTag(
                    escapeDataValue(pair.getName()),
                    MasterTableCellDefinition.getBeanFilteringValue(pair.getIdOrSid(), zeroFilledMaxDigits)));

        return getTableFilterCell().child(select);
    }

    /**
     * Creates a filter cell with a drop-down list of beans, in the order of the list.
     * @param name the name of the field.
     * @param beans the beans.
     * @param <T> the type of the beans.
     * @return the cell.
     */
    protected <T extends DbBeanInterface> ThTag getBeanBasedSelectFilterCell(String name, List<T> beans) {
        return getAdvancedSelectFilterCell(name, IdNamePair.getPairs(beans, dbBeanLocalization));
    }

    /**
     * Creates a filter cell with a drop-down list of beans, sorted by name.
     * @param name the name of the field.
     * @param beans the beans.
     * @param <T> the type of the beans.
     * @return the cell.
     */
    protected <T extends DbBeanInterface> ThTag getBeanBasedSortedSelectFilterCell(String name, List<T> beans) {
        return getAdvancedSelectFilterCell(
                name,
                IdNamePair.getPairs(beans, dbBeanLocalization, null, true)
        );
    }

    /**
     * {@return an empty filter cell, for a column that cannot be filtered}
     */
    protected ThTag getEmptyFilterCell() {
        return new ThTag();
    }

    /**
     * Creates a title cell whose text is the label of the field.
     * @param name the name of the field.
     * @return the cell.
     */
    protected ThTag getTitleCell(String name) {
        return getTitleCell(name, getTitle(name));
    }

    /**
     * Creates a title cell whose text is the label of the field, with extra CSS classes.
     * @param name the name of the field.
     * @param extraCssClasses the CSS classes, or null.
     * @return the cell.
     */
    protected ThTag getStyledTitleCell(String name, String extraCssClasses) {
        return getStyledTitleCell(name, getTitle(name), extraCssClasses);
    }

    /**
     * Returns the title of a column.
     * @param name the name of the field.
     * @return the label with the same name.
     */
    protected String getTitle(String name) {
        return dbBeanLocalization.getLabel(name);
    }

    /**
     * Creates a title cell with a given text.
     * @param name the name of the field.
     * @param adhocTitle the text, not escaped.
     * @return the cell.
     */
    protected ThTag getTitleCell(String name, String adhocTitle) {
        return getStyledTitleCell(name, adhocTitle, null);
    }

    /**
     * Creates a title cell with a given content.
     * @param name the name of the field.
     * @param adhocTitle the content.
     * @return the cell.
     */
    protected ThTag getTitleCell(String name, Tag<?> adhocTitle) {
        return getStyledTitleCell(name, adhocTitle, null);
    }

    /**
     * Creates a title cell with a given text and extra CSS classes, and counts the column.
     * @param name the name of the field.
     * @param adhocTitle the text, not escaped.
     * @param extraCssClasses the CSS classes, or null.
     * @return the cell.
     */
    protected ThTag getStyledTitleCell(String name, String adhocTitle, String extraCssClasses) {
        ++columnCount;
        return new ThTag(adhocTitle)
                .cssClass(getTitleCellCssClasses(name, extraCssClasses))
                .attribute("data-sort-class", "tb-" + name);
    }

    /**
     * Creates a title cell with a given content and extra CSS classes, and counts the column.
     * @param name the name of the field.
     * @param adhocTitle the content.
     * @param extraCssClasses the CSS classes, or null.
     * @return the cell.
     */
    protected ThTag getStyledTitleCell(String name, Tag<?> adhocTitle, String extraCssClasses) {
        ++columnCount;
        return new ThTag()
                .cssClass(getTitleCellCssClasses(name, extraCssClasses))
                .attribute("data-sort-class", "tb-" + name)
                .child(adhocTitle);
    }

    /**
     * Returns the CSS classes of a title cell: {@code th-<name>}, the title cell class, the extra classes and, if
     * the columns are sortable, the sortable class.
     * @param name the name of the field.
     * @param extraCssClasses the CSS classes, or null.
     * @return the CSS classes.
     */
    protected String getTitleCellCssClasses(String name, String extraCssClasses) {
        var cssClasses = CssClasses.start("th-" + name).add(thTitleCssClass).add(extraCssClasses);
        if (sortOnHeaderClick)
            cssClasses.add(sortableOnHeaderClickCssClass);

        return cssClasses.get();
    }

    /**
     * Creates the row of a bean: the operation cell (edit and detail links), the ID if it is displayed, the data cells
     * ({@link #addDataToLine(TrTag, DbBeanInterface)}) and the delete cell if the bean may be deleted.
     * @param bean the bean.
     * @param <B> the type of the bean.
     * @return the row.
     */
    public <B extends DbBeanInterface> TrTag getTableLine(B bean) {
        TrTag line;
        if (showEditLink(bean) || showDetailLink(bean))
            line = getTrTag(bean);
        else
            line = getTableLineTag(bean);

        if (showEditLink(bean) || showDetailLink(bean))
            line.child(getEditCell(bean));
        if (displayId)
            line.child(getIdTableCell(bean));
        addDataToLine(line, bean);
        if (showDeleteLink(bean) && okToDelete(bean))
            line.child(getDeleteCell(bean));

        return line;
    }

    /**
     * Creates the row of a bean with an item order. Same as {@link #getTableLine(DbBeanInterface)}, with the drag
     * handle and the ordering links in the operation cell.
     * @param bean the bean.
     * @param <B> the type of the bean.
     * @return the row.
     */
    public <B extends DbBeanWithItemOrder> TrTag getItemOrderTableLine(B bean) {
        TrTag line;
        if (showEditLink(bean) || showOrderingLinks || enableDragNDrop || showDetailLink(bean))
            line = getTrTag(bean);
        else
            line = getTableLineTag(bean);

        if (showEditLink(bean) || showOrderingLinks || enableDragNDrop || showDetailLink(bean))
            line.child(getOperationCell(bean));
        if (displayId)
            line.child(getIdTableCell(bean));
        addDataToLine(line, bean);
        if (showDeleteLink(bean) && okToDelete(bean))
            line.child(getDeleteCell(bean));

        return line;
    }

    /**
     * Creates the operation cell of a bean, with its edit and detail links.
     * @param bean the bean.
     * @return the cell.
     */
    protected TdTag getEditCell(DbBeanInterface bean) {
        return getEditCell(bean, dbBeanLocalization.getBeanVarName(), editLabel(), detailLabel());
    }

    private TdTag getOperationCell(DbBeanWithItemOrder bean) {
        return getOperationCell(bean, dbBeanLocalization.getBeanVarName(), editLabel(), detailLabel());
    }

    /**
     * Creates the cell that displays the ID of a bean.
     * @param bean the bean.
     * @return the cell.
     */
    protected TdTag getIdTableCell(DbBeanInterface bean) {
        return getBasicTableCell("id", bean.getId());
    }

    /**
     * Adds the data cells of a bean to its row. Implemented by generated code.
     * @param line the row.
     * @param bean the bean.
     * @param <B> the type of the bean.
     */
    protected abstract <B extends DbBeanInterface> void addDataToLine(TrTag line, B bean);

    /**
     * Checks whether a bean may be deleted, to decide whether its row has a delete link.
     * @param bean the bean.
     * @param <B> the type of the bean.
     * @return true if the bean may be deleted.
     */
    protected abstract  <B extends DbBeanInterface> boolean okToDelete(B bean);

    /**
     * Creates the delete cell of a bean.
     * @param bean the bean.
     * @return the cell.
     */
    protected TdTag getDeleteCell(DbBeanInterface bean) {
        return getDeleteCell(bean, dbBeanLocalization.getBeanVarName(), deleteLabel());
    }

    /**
     * Creates a row that only contains the operation cell.
     * @param id the ID of the bean.
     * @return the row.
     * @deprecated Use {@link #getTableLineTag(DbBeanInterface)}, which supports SIDs.
     */
    @Deprecated
    protected TrTag getTableLine(long id) {
        TrTag line = getTrTag(id);

        line.child(getTableCellForRemoveFilteringPlaceholder());

        return line;
    }

    /**
     * Creates a row that only contains an empty operation cell.
     * @param bean the bean.
     * @return the row.
     */
    protected TrTag getTableLineTag(DbBeanInterface bean) {
        return getTrTag(bean).child(getTableCellForRemoveFilteringPlaceholder());
    }

    /**
     * Creates an empty row.
     * @param id the ID of the bean.
     * @return the row.
     * @deprecated Use {@link #getTrTag(DbBeanInterface)}, which supports SIDs.
     */
    @Deprecated
    protected TrTag getTrTag(long id) {
        TrTag line = new TrTag();

        if (showBeanIdInRowId)
            line.id(tableId + "_row_" + id);

        return line;
    }

    /**
     * Creates an empty row, with the ID {@code <tableId>_row_<idOrSid>} if {@link #showBeanIdInRowId}.
     * @param bean the bean.
     * @return the row.
     */
    protected TrTag getTrTag(DbBeanInterface bean) {
        TrTag line = new TrTag();

        if (showBeanIdInRowId) {
            if (useSids)
                line.id(tableId + "_row_" + bean.getSid());
            else
                line.id(tableId + "_row_" + bean.getId());
        }

        return line;
    }

    /**
     * Creates a row that only contains the operation cell.
     * @param code the code of the bean, used in the ID of the row.
     * @return the row.
     * @deprecated Use {@link #getTableLineTag(DbBeanInterface)}.
     */
    @Deprecated
    protected TrTag getTableLine(String code) {
        TrTag line = getTrTag(code);

        line.child(getTableCellForRemoveFilteringPlaceholder());

        return line;
    }

    /**
     * Creates an empty row.
     * @param code the code of the bean, used in the ID of the row.
     * @return the row.
     * @deprecated Use {@link #getTrTag(DbBeanInterface)}.
     */
    @Deprecated
    protected TrTag getTrTag(String code) {
        return new TrTag().id(tableId + "_row_" + code);
    }

    /**
     * {@return an empty body cell of the operation column}
     */
    protected TdTag getTableCellForRemoveFilteringPlaceholder() {
        TdTag cell = new TdTag();

        if (tdResetCssClass != null)
            cell.cssClass(tdResetCssClass);

        return cell;
    }

    /**
     * Creates a cell with a given content.
     * @param name the name of the field.
     * @param content the content.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Tag<?> content) {
        return getTableCell(name, content, null);
    }

    /**
     * Creates a cell with a given content.
     * @param name the name of the field.
     * @param content the content.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Tag<?> content, String extraCssClasses) {
        return new TdTag().child(content).cssClass(getTableCellCssClasses(name, extraCssClasses));
    }

    /**
     * Creates a cell with a given text.
     * @param name the name of the field.
     * @param value the text, not escaped.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, String value) {
        return getTableCell(name, value, null);
    }

    /**
     * Creates a date cell, formatted with {@link #dateFormat}.
     * @param name the name of the field.
     * @param value the date, can be null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Date value) {
        return getTableCell(name, value, null);
    }

    /**
     * Creates a date cell, formatted with {@link #dateFormat}.
     * @param name the name of the field.
     * @param value the date, can be null.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Date value, String extraCssClasses) {
        if (value == null)
            return getTableCell(name, "");

        if (dateFormat == null)
            dateFormat = DateFormat.getDateInstance();

        return getTableCell(name, dateFormat.format(value), extraCssClasses)
                .attribute("data-sort-value", value.toString());
    }

    /**
     * Creates a time cell, formatted with {@link #timeFormat}.
     * @param name the name of the field.
     * @param value the time, can be null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Time value) {
        return getTableCell(name, value, null);
    }

    /**
     * Creates a time cell, formatted with {@link #timeFormat}.
     * @param name the name of the field.
     * @param value the time, can be null.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Time value, String extraCssClasses) {
        if (value == null)
            return getTableCell(name, "");

        if (timeFormat == null)
            timeFormat = DateFormat.getTimeInstance();

        return getTableCell(name, timeFormat.format(value), extraCssClasses)
                .attribute("data-sort-value", value.toString());
    }

    /**
     * Creates a timestamp cell, formatted with {@link #datetimeFormat}.
     * @param name the name of the field.
     * @param value the timestamp, can be null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Timestamp value) {
        return getTableCell(name, value, null);
    }

    /**
     * Creates a timestamp cell, formatted with {@link #datetimeFormat}.
     * @param name the name of the field.
     * @param value the timestamp, can be null.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Timestamp value, String extraCssClasses) {
        if (value == null)
            return getTableCell(name, "");

        if (datetimeFormat == null)
            datetimeFormat = DateFormat.getDateTimeInstance();

        return getTableCell(name, datetimeFormat.format(value), extraCssClasses)
                .attribute("data-sort-value", value.toString());
    }

    /**
     * Creates a boolean cell.
     * @param name the name of the field.
     * @param value the value.
     * @return the cell.
     * @deprecated Use {@link #getBasicTableCell(String, boolean)} or {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, boolean value) {
        return getTableCell(name, value, null);
    }

    /**
     * Creates a boolean cell.
     * @param name the name of the field.
     * @param value the value.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, boolean value, String extraCssClasses) {
        if (value)
            return getTableBooleanCell(name, yesDisplay(), yesValue, extraCssClasses);

        return getTableBooleanCell(name, noDisplay(), noValue, extraCssClasses);
    }

    /**
     * Creates a boolean cell with a given text.
     * @param name the name of the field.
     * @param value the text.
     * @param sortnfilter the sort and filter value.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableBooleanCell(String name, String value, String sortnfilter) {
        return getTableBooleanCell(name, value, sortnfilter, null);
    }

    /**
     * Creates a boolean cell with a given text.
     * @param name the name of the field.
     * @param value the text.
     * @param sortnfilter the sort and filter value.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableBooleanCell(
            String name,
            String value,
            String sortnfilter,
            String extraCssClasses)
    {
        return decorateBooleanCell(new TdTag(value), name, sortnfilter, extraCssClasses);
    }

    /**
     * Creates a boolean cell with a given content.
     * @param name the name of the field.
     * @param value the content.
     * @param sortnfilter the sort and filter value.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableBooleanCell(String name, Tag<?> value, String sortnfilter) {
        return getTableBooleanCell(name, value, sortnfilter, null);
    }

    /**
     * Creates a boolean cell with a given content.
     * @param name the name of the field.
     * @param value the content.
     * @param sortnfilter the sort and filter value.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableBooleanCell(
            String name,
            Tag<?> value,
            String sortnfilter,
            String extraCssClasses)
    {
        return decorateBooleanCell(new TdTag().child(value), name, sortnfilter, extraCssClasses);
    }

    /**
     * Creates a boolean cell with a given content.
     * @param name the name of the field.
     * @param value the content.
     * @param sortnfilter the sort and filter value.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableBooleanCell(String name, HtmlCodeFragment value, String sortnfilter) {
        return getTableBooleanCell(name, value, sortnfilter, null);
    }

    /**
     * Creates a boolean cell with a given content.
     * @param name the name of the field.
     * @param value the content.
     * @param sortnfilter the sort and filter value.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableBooleanCell(
            String name,
            HtmlCodeFragment value,
            String sortnfilter,
            String extraCssClasses) {
        return decorateBooleanCell(new TdTag().addCodeFragment(value), name, sortnfilter, extraCssClasses);
    }

    private TdTag decorateBooleanCell(
            TdTag cell,
            String name,
            String sortnfilter,
            String extraCssClasses)
    {
        return cell
                .cssClass(booleanCenterValueCssClass + " " + getTableCellCssClasses(name, extraCssClasses))
                .attribute("data-filter-value", sortnfilter).attribute("data-sort-value", sortnfilter);
    }

    /**
     * Creates a number cell, sorted on the zero-filled value.
     * @param name the name of the field.
     * @param value the value.
     * @return the cell.
     * @deprecated Use {@link #getBasicTableCell(String, long)} or {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, long value) {
        return getTableCell(name, value, null);
    }

    /**
     * Creates a number cell, sorted on the zero-filled value.
     * @param name the name of the field.
     * @param value the value.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, long value, String extraCssClasses) {
        return getTableCell(name, Long.toString(value), extraCssClasses)
                .attribute("data-sort-value", Strings.zeroFill(value, zeroFilledMaxDigits));
    }

    /**
     * Creates a money cell, sorted on the zero-filled number of cents.
     * @param name the name of the field.
     * @param value the value.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)} with
     * {@link MasterTableCellDefinition#createDecimalValueCellDefinition(String, String,
     * org.beanmaker.v2.util.DecimalValue, int)}
     * instead.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Money value) {
        return getTableCell(name, value, null);
    }

    /**
     * Creates a money cell, sorted on the zero-filled number of cents.
     * @param name the name of the field.
     * @param value the value, not null.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)} with
     * {@link MasterTableCellDefinition#createDecimalValueCellDefinition(String, String,
     * org.beanmaker.v2.util.DecimalValue, int)}
     * instead.
     */
    @Deprecated
    protected TdTag getTableCell(String name, Money value, String extraCssClasses) {
        return getTableCell(name, value.toString(), extraCssClasses)
                .attribute("data-sort-value", Strings.zeroFill(value.getVal(), zeroFilledMaxDigits));
    }

    /**
     * Creates a cell with a given content.
     * @param name the name of the field.
     * @param content the content.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, HtmlCodeFragment content) {
        return getTableCell(name, content, null);
    }

    /**
     * Creates a cell with a given content.
     * @param name the name of the field.
     * @param content the content.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, HtmlCodeFragment content, String extraCssClasses) {
        return new TdTag().addCodeFragment(content).cssClass(getTableCellCssClasses(name, extraCssClasses));
    }

    /**
     * Creates a bean reference cell, filtered on the zero-filled ID or on the SID.
     * @param name the name of the field.
     * @param pair the ID or SID and the name of the bean; the name is escaped with {@link #escapeDataValue(String)}.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)} with
     * {@link MasterTableCellDefinition#createBeanValueCellDefinition(String, DbBeanInterface, DbBeanLocalization,
     * int)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, IdNamePair pair) {
        return getTableCell(name, pair, null);
    }

    /**
     * Creates a bean reference cell, filtered on the zero-filled ID or on the SID.
     * @param name the name of the field.
     * @param pair the ID or SID and the name of the bean; the name is escaped with {@link #escapeDataValue(String)}.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)} with
     * {@link MasterTableCellDefinition#createBeanValueCellDefinition(String, DbBeanInterface, DbBeanLocalization,
     * int)}.
     */
    @Deprecated
    protected TdTag getTableCell(String name, IdNamePair pair, String extraCssClasses) {
        return getTableCell(name, escapeDataValue(pair.getName()), extraCssClasses)
                .attribute(
                        "data-filter-value",
                        MasterTableCellDefinition.getBeanFilteringValue(pair.getIdOrSid(), zeroFilledMaxDigits));
    }

    /**
     * Creates a cell that contains a drop-down list of beans.
     * @param name the name of the field.
     * @param pairs the options; their identifiers must be numeric IDs.
     * @param idRow the ID of the bean of the row, used in the ID of the list.
     * @param idSelected the ID of the selected bean.
     * @param emptyChoice true to add an empty option.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)} with a tag cell definition.
     */
    @Deprecated
    protected TdTag getTableCell(
            String name,
            List<IdNamePair> pairs,
            long idRow,
            long idSelected,
            boolean emptyChoice)
    {
        return getTableCell(name, pairs, idRow, idSelected, emptyChoice, null);
    }

    /**
     * Creates a cell that contains a drop-down list of beans.
     * @param name the name of the field.
     * @param pairs the options; their identifiers must be numeric IDs.
     * @param idRow the ID of the bean of the row, used in the ID of the list.
     * @param idSelected the ID of the selected bean.
     * @param emptyChoice true to add an empty option.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the cell.
     * @deprecated Use {@link #getTableCell(MasterTableCellDefinition)} with a tag cell definition.
     */
    @Deprecated
    protected TdTag getTableCell(
            String name,
            List<IdNamePair> pairs,
            long idRow,
            long idSelected,
            boolean emptyChoice,
            String extraCssClasses)
    {
        SelectTag select =
                new SelectTag().id("tb-cell-select-" + name + "_" + idRow).cssClass("tb-cell-select-" + name);

        if (emptyChoice) {
            OptionTag emptyOption = new OptionTag("", "");
            if (idSelected == 0)
                emptyOption.selected();
            select.child(emptyOption);
        }

        String sortValue = null;
        for (IdNamePair pair: pairs) {
            OptionTag option = new OptionTag(
                    escapeDataValue(pair.getName()),
                    Strings.zeroFill(Long.parseLong(pair.getIdOrSid()), zeroFilledMaxDigits));
            if (pair.getIdOrSid().equals(Long.toString(idSelected))) {
                option.selected();
                sortValue = pair.getName();
            }
            select.child(option);
        }

        return getTableCell(name, select, extraCssClasses)
                .attribute("data-filter-value", Strings.zeroFill(idSelected, zeroFilledMaxDigits))
                .attribute("data-sort-value", sortValue == null ? "" : sortValue);
    }

    // ! Start reimplementation of getTableCell()

    /**
     * Creates a data cell from its definition: its CSS classes are {@code tb-<field>} and the extra classes, and its
     * sort, filter and sum values become the attributes {@code data-sort-value}, {@code data-filter-value} and
     * {@code data-sum-value}.
     * @param definition the definition of the cell.
     * @return the cell.
     */
    protected TdTag getTableCell(MasterTableCellDefinition definition) {
        TdTag cell = getTableCell(definition.fieldName(), definition.content(), definition.extraCssClasses());
        if (definition.orderingDefined())
            cell.attribute("data-sort-value", definition.orderingValue());
        if (definition.filteringDefined())
            cell.attribute("data-filter-value", definition.filteringValue());
        if (definition.sumDefined())
            cell.attribute("data-sum-value", definition.sumValue());
        return cell;
    }

    private TdTag getTableCell(String name, String value, String extraCssClasses) {
        return new TdTag(value).cssClass(getTableCellCssClasses(name, extraCssClasses));
    }

    private String getTableCellCssClasses(String name, String extraCssClasses) {
        return "tb-" + name + (extraCssClasses == null ? "" : " " + extraCssClasses);
    }

    /**
     * Creates a cell with a given text.
     * @param name the name of the field.
     * @param value the text, not escaped.
     * @return the cell.
     */
    protected TdTag getBasicTableCell(String name, String value) {
        return getTableCell(name, value, null);
    }

    /**
     * Creates a number cell, sorted on the zero-filled value.
     * @param name the name of the field.
     * @param value the value.
     * @return the cell.
     */
    protected TdTag getBasicTableCell(String name, int value) {
        return getTableCell(MasterTableCellDefinition.createIntegerCellDefinition(
                name,
                Integer.toString(value),
                value,
                zeroFilledMaxDigits
        ));
    }

    /**
     * Creates a number cell, sorted on the zero-filled value.
     * @param name the name of the field.
     * @param value the value.
     * @return the cell.
     */
    protected TdTag getBasicTableCell(String name, long value) {
        return getTableCell(MasterTableCellDefinition.createIntegerCellDefinition(
                name,
                Long.toString(value),
                value,
                zeroFilledMaxDigits
        ));
    }

    /**
     * Creates a boolean cell that displays the labels yes or no, sorted and filtered on {@link #yesValue} or
     * {@link #noValue}.
     * @param name the name of the field.
     * @param value the value.
     * @return the cell.
     */
    protected TdTag getBasicTableCell(String name, boolean value) {
        return getTableCell(MasterTableCellDefinition.createBooleanCellDefinition(
                name,
                value ? yesName() : noName(),
                value,
                yesValue,
                noValue
        ));
    }

    /**
     * Creates an empty data cell.
     * @param name the name of the field.
     * @return the cell.
     */
    protected TdTag getEmptyTableCell(String name) {
        return getTableCell(MasterTableCellDefinition.createEmptyCellDefinition(name));
    }

    /**
     * Creates an empty cell of the summation row, filled by the browser with the sum of the column.
     * @param name the name of the field.
     * @return the cell.
     */
    protected TdTag getSummationTableCell(String name) {
        return getTableCell(MasterTableCellDefinition.createEmptyCellDefinition(name).extraCssClasses(sumCellCssClass));
    }

    // ! End reimplementation of getTableCell()

    /**
     * {@return a head with a filter row, a super-title row and a title row}
     */
    protected TheadTag getThreeLineHead() {
        TheadTag head = new TheadTag();

        head.child(getFilterRow());
        head.child(getSuperTitleRow());
        head.child(getTitleRow());

        return head;
    }

    /**
     * {@return a head with a super-title row and a title row, without filters}
     */
    protected TheadTag getNoFilterAndSuperTitleHead() {
        TheadTag head = new TheadTag();

        head.child(getSuperTitleRow());
        head.child(getTitleRow());

        return head;
    }

    /**
     * {@return a head with a title row only}
     */
    protected TheadTag getTitleOnlyHead() {
        return new TheadTag().child(getTitleRow());
    }

    /**
     * {@return the super-title row; override it to add multi-column titles to getDefaultStartSuperTitleRow()}
     */
    protected TrTag getSuperTitleRow() {
        return getDefaultStartSuperTitleRow();
    }

    /**
     * {@return the start of a super-title row}
     * @deprecated Misspelled: use {@link #getDefaultStartSuperTitleRow()}.
     */
    @Deprecated
    protected TrTag getDefautStartSuperTitleRow() {  // ! Deprecated because of typo, any usage in client code should get fixed
        return getDefaultStartSuperTitleRow();
    }

    /**
     * {@return a super-title row that only contains the cell of the operation column, and the cell of the ID column if
     * it is displayed}
     */
    protected TrTag getDefaultStartSuperTitleRow() {
        TrTag row = new TrTag().child(new ThTag().cssClass(thResetCssClass));

        if (trSuperTitleCssClass != null)
            row.cssClass(trSuperTitleCssClass);

        if (displayId)
            row.child(new ThTag());

        return row;
    }

    /**
     * Creates a super-title cell that spans several columns.
     * @param text the text, not escaped.
     * @param colspan the number of columns.
     * @return the cell.
     */
    protected ThTag getMultiColTitle(String text, int colspan) {
        ThTag multiColTitle = new ThTag(text).colspan(colspan);

        if (thSuperTitleCssClass != null)
            multiColTitle.cssClass(thSuperTitleCssClass);

        return multiColTitle;
    }

    @Override
    public String getSummaryInfo() {
        return getSummaryInfoCode().toString();
    }

    /**
     * {@return the summary of the table, a paragraph with the total, shown and filtered-out counts, as a tag}
     */
    public Tag<?> getSummaryInfoCode() {
        long count = getLineCount();

        return new PTag().cssClass("cctable-summary")
                .child(getSummarySpan(count, "_total"))
                .child(new CData(summaryTotalLabel()))
                .child(getSummarySpan(count, "_shown"))
                .child(new CData(summaryShownLabel()))
                .child(getSummarySpan(0, "_filtered_out"))
                .child(new CData(summaryFilteredOutLabel()));
    }

    /**
     * Creates the element that contains a count of the summary, updated by the browser.
     * @param count the initial count.
     * @param idPostfix appended to the table ID to make the ID of the element.
     * @return the element.
     */
    protected SpanTag getSummarySpan(long count, String idPostfix) {
        return new SpanTag(Long.toString(count))
                .id(tableId + idPostfix);
    }

    /**
     * Creates the edit link of a bean.
     * @param bean the bean.
     * @param idPrefix the prefix of the HTML ID of the link, followed by the ID or SID of the bean.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     */
    protected ATag getEditLineLink(DbBeanInterface bean, String idPrefix, String cssClass, String tooltip) {
        return getEditLineLink(useSids ? bean.getSid() : bean.getId() + "", idPrefix, cssClass, tooltip);
    }

    /**
     * Creates the edit link of a bean.
     * @param idOrSid the ID or SID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     */
    protected ATag getEditLineLink(String idOrSid, String idPrefix, String cssClass, String tooltip) {
        return getOperationLink(idOrSid, idPrefix, cssClass, editIcon, tooltip);
    }

    /**
     * Creates the edit link of a bean.
     * @param id the ID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     * @deprecated Use {@link #getEditLineLink(String, String, String, String)}, which accepts SIDs.
     */
    @Deprecated
    protected ATag getEditLineLink(long id, String idPrefix, String cssClass, String tooltip) {
        return getOperationLink(id, idPrefix, cssClass, editIcon, tooltip);
    }

    /**
     * Creates the detail link of a bean.
     * @param bean the bean.
     * @param idPrefix the prefix of the HTML ID of the link, followed by the ID or SID of the bean.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     */
    protected ATag getGotoDetailLink(DbBeanInterface bean, String idPrefix, String cssClass, String tooltip) {
        return getGotoDetailLink(useSids ? bean.getSid() : bean.getId() + "", idPrefix, cssClass, tooltip);
    }

    /**
     * Creates the detail link of a bean.
     * @param idOrSid the ID or SID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     */
    protected ATag getGotoDetailLink(String idOrSid, String idPrefix, String cssClass, String tooltip) {
        return getOperationLink(idOrSid, idPrefix, cssClass, detailIcon, tooltip);
    }

    /**
     * Creates the detail link of a bean.
     * @param id the ID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     * @deprecated Use {@link #getGotoDetailLink(String, String, String, String)}, which accepts SIDs.
     */
    @Deprecated
    protected ATag getGotoDetailLink(long id, String idPrefix, String cssClass, String tooltip) {
        return getOperationLink(id, idPrefix, cssClass, detailIcon, tooltip);
    }

    /**
     * Creates the delete link of a bean.
     * @param bean the bean.
     * @param idPrefix the prefix of the HTML ID of the link, followed by the ID or SID of the bean.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     */
    protected ATag getDeleteLineLink(DbBeanInterface bean, String idPrefix, String cssClass, String tooltip) {
        return getDeleteLineLink(useSids ? bean.getSid() : bean.getId() + "", idPrefix, cssClass, tooltip);
    }

    /**
     * Creates the delete link of a bean.
     * @param idOrSid the ID or SID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     */
    protected ATag getDeleteLineLink(String idOrSid, String idPrefix, String cssClass, String tooltip) {
        return getOperationLink(idOrSid, idPrefix, cssClass, deleteIcon, tooltip);
    }

    /**
     * Creates the delete link of a bean.
     * @param id the ID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @param tooltip the tooltip.
     * @return the link.
     * @deprecated Use {@link #getDeleteLineLink(String, String, String, String)}, which accepts SIDs.
     */
    @Deprecated
    protected ATag getDeleteLineLink(long id, String idPrefix, String cssClass, String tooltip) {
        return getOperationLink(id, idPrefix, cssClass, deleteIcon, tooltip);
    }

    /**
     * Creates the "move up" link of a bean.
     * @param bean the bean.
     * @param idPrefix the prefix of the HTML ID of the link, followed by the ID or SID of the bean.
     * @param cssClass the CSS class of the link.
     * @return the link.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected ATag getMoveUpLink(DbBeanInterface bean, String idPrefix, String cssClass) {
        return getMoveUpLink(useSids ? bean.getSid() : bean.getId() + "", idPrefix, cssClass);
    }

    /**
     * Creates the "move up" link of a bean.
     * @param idOrSid the ID or SID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @return the link.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected ATag getMoveUpLink(String idOrSid, String idPrefix, String cssClass) {
        return getOperationLink(idOrSid, idPrefix, cssClass, moveUpIcon, moveUpLabel());
    }

    /**
     * Creates the "move up" link of a bean.
     * @param id the ID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @return the link.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected ATag getMoveUpLink(long id, String idPrefix, String cssClass) {
        return getOperationLink(id, idPrefix, cssClass, moveUpIcon, moveUpLabel());
    }

    /**
     * Creates the "move down" link of a bean.
     * @param bean the bean.
     * @param idPrefix the prefix of the HTML ID of the link, followed by the ID or SID of the bean.
     * @param cssClass the CSS class of the link.
     * @return the link.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected ATag getMoveDownLink(DbBeanInterface bean, String idPrefix, String cssClass) {
        return getMoveDownLink(useSids ? bean.getSid() : bean.getId() + "", idPrefix, cssClass);
    }

    /**
     * Creates the "move down" link of a bean.
     * @param idOrSid the ID or SID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @return the link.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected ATag getMoveDownLink(String idOrSid, String idPrefix, String cssClass) {
        return getOperationLink(idOrSid, idPrefix, cssClass, moveDownIcon, moveDownLabel());
    }

    /**
     * Creates the "move down" link of a bean.
     * @param id the ID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @return the link.
     * @deprecated Use drag and drop ({@link #enableDragNDrop}). Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected ATag getMoveDownLink(long id, String idPrefix, String cssClass) {
        return getOperationLink(id, idPrefix, cssClass, moveDownIcon, moveDownLabel());
    }

    /**
     * Creates an operation link: {@code <a id="<idPrefix>_<idOrSid>" class="tb-operation <cssClass>">} around an icon
     * whose title is the tooltip.
     * @param idOrSid the ID or SID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @param icon the name of the icon, appended to {@link #iconLibrary}.
     * @param tooltip the tooltip.
     * @return the link.
     */
    protected ATag getOperationLink(
            String idOrSid,
            String idPrefix,
            String cssClass,
            String icon,
            String tooltip)
    {
        return getOperFileLink(idOrSid, idPrefix, cssClass, iconLibrary + icon, tooltip);
    }

    /**
     * Creates an operation link.
     * @param id the ID of the bean.
     * @param idPrefix the prefix of the HTML ID of the link.
     * @param cssClass the CSS class of the link.
     * @param icon the name of the icon, appended to {@link #iconLibrary}.
     * @param tooltip the tooltip.
     * @return the link.
     * @deprecated Use {@link #getOperationLink(String, String, String, String, String)}, which accepts SIDs.
     */
    @Deprecated
    protected ATag getOperationLink(
            long id,
            String idPrefix,
            String cssClass,
            String icon,
            String tooltip)
    {
        return getOperFileLink(id, idPrefix, cssClass, iconLibrary + icon, tooltip);
    }

    private ATag getOperFileLink(
            String idOrString,
            String idPrefix,
            String cssClass,
            String icon,
            String tooltip)
    {
        return new ATag()
                .id(idPrefix + "_" + idOrString)
                .cssClass("tb-operation " + cssClass)
                .child(
                        new SpanTag()
                                .cssClass(icon)
                                .title(tooltip));
    }

    @Deprecated
    private ATag getOperFileLink(
            long id,
            String idPrefix,
            String cssClass,
            String icon,
            String tooltip)
    {
        return new ATag()
                .id(idPrefix + "_" + id)
                .cssClass("tb-operation " + cssClass)
                .child(
                        new SpanTag()
                                .cssClass(icon)
                                .title(tooltip));
    }

    /**
     * Creates the operation cell of a bean with an item order: the drag handle, the edit and detail links, and the
     * "move up" and "move down" links, except "up" for the first bean and "down" for the last.
     * @param bean the bean.
     * @param beanName the name of the bean, used in the IDs and CSS classes of the links.
     * @param editTooltip the tooltip of the edit link.
     * @param detailTooltip the tooltip of the detail link.
     * @return the cell.
     */
    protected TdTag getOperationCell(
            DbBeanWithItemOrder bean,
            String beanName,
            String editTooltip,
            String detailTooltip)
    {
        TdTag cell = getEditCell(bean, beanName, editTooltip, detailTooltip);

        if (showOrderingLinks) {
            if (!bean.isFirstInItemOrder())
                cell.child(getMoveUpLink(bean, beanName + "Up", "move_up_" + beanName));

            if (!bean.isLastInItemOrder())
                cell.child(getMoveDownLink(bean, beanName + "Down", "move_down_" + beanName));
        }

        return cell;
    }

    /**
     * Creates the operation cell of a bean: the drag handle if drag and drop is enabled, and the edit and detail links
     * if they are shown.
     * @param bean the bean.
     * @param beanName the name of the bean, used in the IDs and CSS classes of the links.
     * @param editTooltip the tooltip of the edit link.
     * @param detailTooltip the tooltip of the detail link.
     * @return the cell.
     */
    protected TdTag getEditCell(
            DbBeanInterface bean,
            String beanName,
            String editTooltip,
            String detailTooltip)
    {
        TdTag cell = new TdTag().cssClass(CssClasses.start(tdResetCssClass).add(tdOperationCssClass).get());

        if (enableDragNDrop)
            cell.child(new SpanTag().cssClass(iconLibrary + dragNDropActiveIcon + " " + dragNDropDragElementCssClass));

        if (showEditLink(bean))
            cell.child(getEditLineLink(bean, beanName + editIdSuffix, editCssClassPrefix + beanName, editTooltip));

        if (showDetailLink(bean))
            cell.child(
                    getGotoDetailLink(bean, beanName + detailIdSuffix, detailCssClassPrefix + beanName, detailTooltip)
            );

        return cell;
    }

    /**
     * Checks whether the row of a bean has an edit link. Override it to decide bean by bean.
     * @param bean the bean.
     * @return {@link #showEditLinks} by default.
     */
    protected boolean showEditLink(DbBeanInterface bean) {
        return showEditLinks;
    }

    /**
     * Checks whether the row of a bean has a delete link (if {@link #okToDelete(DbBeanInterface)} also agrees).
     * @param bean the bean.
     * @return the result of {@link #showEditLink(DbBeanInterface)} by default.
     */
    protected boolean showDeleteLink(DbBeanInterface bean) {
        return showEditLink(bean);
    }

    /**
     * Checks whether the row of a bean has a detail link. Override it to decide bean by bean.
     * @param bean the bean.
     * @return {@link #showDetailLinks} by default.
     */
    protected boolean showDetailLink(DbBeanInterface bean) {
        return showDetailLinks;
    }

    /**
     * Creates the delete cell of a bean.
     * @param bean the bean.
     * @param beanName the name of the bean, used in the ID and CSS class of the link.
     * @param tooltip the tooltip of the link.
     * @return the cell.
     */
    protected TdTag getDeleteCell(
            DbBeanInterface bean,
            String beanName,
            String tooltip)
    {
        return new TdTag()
                .cssClass(CssClasses.start(tdResetCssClass).add(tdOperationCssClass).get())
                .child(getDeleteLineLink(
                        bean,
                        beanName + deleteIdSuffix,
                        deleteCssClassPrefix + beanName,
                        tooltip));
    }

    /**
     * {@return the header cell with the "show more" and "show less" links}
     */
    protected ThTag showMoreLessCell() {
        ThTag cell = new ThTag().child(showMoreLink()).child(showLessLink());
        if (thShowDataToogleCssClass != null)
            cell.cssClass(thShowDataToogleCssClass);

        return cell;
    }

    /**
     * {@return the "show more" link, masked if all data is shown}
     */
    protected ATag showMoreLink() {
        SpanTag icon =
                new SpanTag()
                        .cssClass(iconLibrary + showMoreIcon)
                        .title(showMoreLabel());

        ATag link = new ATag().href("#").id(tableId + "-masking-link-show").child(icon);
        if (showAllData)
            link.cssClass(maskingLinkCssClass + " " + maskedCssClass);
        else
            link.cssClass(maskingLinkCssClass);

        return link;
    }

    /**
     * {@return the "show less" link, masked if the maskable columns are hidden}
     */
    protected ATag showLessLink() {
        SpanTag icon =
                new SpanTag()
                        .cssClass(iconLibrary + showLessIcon)
                        .title(showLessLabel());

        ATag link = new ATag().href("#").id(tableId + "-masking-link-hide").child(icon);
        if (showAllData)
            link.cssClass(maskingLinkCssClass);
        else
            link.cssClass(maskingLinkCssClass + " " + maskedCssClass);

        return link;
    }

    /**
     * Makes a header cell maskable: it is hidden when the table shows less data.
     * @param header the cell.
     * @return the cell.
     */
    protected ThTag getMaskableHeader(ThTag header) {
        return header.changeCssClasses(addShowMoreOrLessCssClasses(header));
    }

    /**
     * Makes a cell maskable: it is hidden when the table shows less data.
     * @param cell the cell.
     * @return the cell.
     */
    protected TdTag getMaskableCell(TdTag cell) {
        return cell.changeCssClasses(addShowMoreOrLessCssClasses(cell));
    }

    private String addShowMoreOrLessCssClasses(Tag<?> cell) {
        StringBuilder cssClasses = new StringBuilder();

        cssClasses.append(cell.getCssClasses());
        if (!cssClasses.isEmpty())
            cssClasses.append(" ");

        cssClasses.append(maskableCssClass);

        return cssClasses.toString();
    }

    /**
     * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
     */
    @Deprecated(since = "2.5")
    protected <B extends DbBeanInterface> List<B> getBeansInLocalOrder(List<B> beans) {
        if (localOrderContext == null)
            return beans;

        if (localOrderingTable == null)
            throw new IllegalStateException("Ordering table not specified");

        return TableLocalOrderUtil.getBeansInOrder(beans, localOrderContext, localOrderingTable);
    }

    /**
     * Hook to fill {@link #excelExportExtraParameters} before the table is rendered. Does nothing by default.
     */
    protected void initExcelExportExtraParameters() { }

    /**
     * Sets the sort value of a cell to a zero-filled number.
     * @param cell the cell.
     * @param value the number.
     * @return the cell.
     */
    protected TdTag adjustSorting(TdTag cell, int value) {
        return cell.attribute("data-sort-value", Strings.zeroFill(value, zeroFilledMaxDigits));
    }

    /**
     * Sets the sort value of a cell to a zero-filled number.
     * @param cell the cell.
     * @param value the number.
     * @return the cell.
     */
    protected TdTag adjustSorting(TdTag cell, long value) {
        return cell.attribute("data-sort-value", Strings.zeroFill(value, zeroFilledMaxDigits));
    }

    /**
     * Sets the sort value of a cell to a zero-filled number read from a string; an empty or invalid string sorts as 0.
     * @param cell the cell.
     * @param value the number, as a string.
     * @return the cell.
     */
    protected TdTag adjustSorting(TdTag cell, String value) {
        if (Strings.isEmpty(value))
            return adjustSorting(cell, 0);

        return adjustSorting(cell, Strings.getLongVal(value));
    }

    /**
     * Hook called before the table is rendered. Does nothing by default.
     */
    protected void executePreRenderingExtraActions() { }

    /**
     * Hook called after the table is rendered, to log {@link #getMasterTableRenderingTimeInMillis()}. Does nothing by
     * default.
     */
    protected void logMasterTableRenderingTime() { }

    /**
     * {@return the time taken by the last rendering of the table, in milliseconds}
     */
    public long getMasterTableRenderingTimeInMillis() {
        return masterTableRenderingTimeInMillis;
    }

    /**
     * Escapes a data value that is inserted in the table without going through the bean formatter, such as the
     * option texts of filter drop-down lists and the names of {@link IdNamePair}s. Other cell contents are escaped by
     * the formatter (see {@link DbBeanFormatter#escapeDataValue(String)}).
     * <p>
     * The default implementation escapes &amp;, &lt;, &gt;, " and ' (see {@link HTMLText#escapeHTMLtext(String)}).
     * Override it to change or disable the escaping policy.
     * @param value to be escaped, can be null.
     * @return the escaped value, or null if value is null.
     */
    protected String escapeDataValue(String value) {
        if (value == null)
            return null;

        return HTMLText.escapeHTMLtext(value);
    }

}
