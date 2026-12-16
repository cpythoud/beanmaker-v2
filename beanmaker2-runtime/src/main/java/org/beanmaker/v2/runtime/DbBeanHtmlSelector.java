package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.OptionTag;
import org.beanmaker.v2.codegen.html.SelectTag;
import org.beanmaker.v2.codegen.html.Tag;

import org.beanmaker.v2.util.HTMLText;
import org.beanmaker.v2.util.Types;

import java.util.List;

/**
 * Builds a drop-down list ({@code <select>}) from a list of beans, named in a given language, with an optional
 * "no selection" option whose value is "0". The option texts are escaped.
 * <p>
 * Created with {@link #builder(List, DbBeanLanguage)}.
 */
public class DbBeanHtmlSelector {

    private final List<DbBeanInterface> beans;
    private final DbBeanLanguage language;
    private final boolean sortByName;
    private final long selectedId;
    private final String noSelectionText;
    private final DbBeanLabel noSelectionLabel;
    private final String selectHtmlId;
    private final String selectCssClasses;

    private DbBeanHtmlSelector(
            List<DbBeanInterface> beans,
            DbBeanLanguage language,
            boolean sortByName,
            long selectedId,
            String noSelectionText,
            DbBeanLabel noSelectionLabel,
            String selectHtmlId,
            String selectCssClasses)
    {
        this.beans = beans;
        this.language = language;
        this.sortByName = sortByName;
        this.selectedId = selectedId;
        this.noSelectionText = noSelectionText;
        this.noSelectionLabel = noSelectionLabel;
        this.selectHtmlId = selectHtmlId;
        this.selectCssClasses = selectCssClasses;
    }

    /**
     * Starts building a drop-down list.
     * @param beans the beans, in the order of the options unless they are sorted by name.
     * @param language the language of the names.
     * @param <B> the type of the beans.
     * @return the builder.
     */
    public static <B extends DbBeanInterface> Builder builder(List<B> beans, DbBeanLanguage language) {
        return new Builder(Types.getSubtypeList(beans), language);
    }

    /**
     * Builds a {@link DbBeanHtmlSelector}.
     */
    public static class Builder {
        private final List<DbBeanInterface> beans;
        private final DbBeanLanguage language;
        private boolean sortByName = false;
        private long selectedId = 0;
        private String noSelectionText;
        private DbBeanLabel noSelectionLabel;
        private String selectHtmlId;
        private String selectCssClasses;

        private Builder(List<DbBeanInterface> beans, DbBeanLanguage language) {
            this.beans = beans;
            this.language = language;
        }

        /**
         * Sorts the options by name, with the collation rules of the language.
         * @return this builder.
         */
        public Builder sortByName() {
            sortByName = true;
            return this;
        }

        /**
         * Sets the selected bean.
         * @param selectedId the ID of the selected bean; 0 by default, which selects the "no selection" option.
         * @return this builder.
         */
        public Builder selectedId(long selectedId) {
            this.selectedId = selectedId;
            return this;
        }

        /**
         * Adds a "no selection" option with a given text.
         * @param noSelectionText the text.
         * @return this builder.
         */
        public Builder noSelectionText(String noSelectionText) {
            this.noSelectionText = noSelectionText;
            return this;
        }

        /**
         * Adds a "no selection" option whose text is a label, in the language of the list.
         * @param noSelectionLabel the label.
         * @return this builder.
         */
        public Builder noSelectionLabel(DbBeanLabel noSelectionLabel) {
            this.noSelectionLabel = noSelectionLabel;
            return this;
        }

        /**
         * Sets the HTML ID of the list.
         * @param selectHtmlId the HTML ID.
         * @return this builder.
         */
        public Builder selectHtmlId(String selectHtmlId) {
            this.selectHtmlId = selectHtmlId;
            return this;
        }

        /**
         * Sets the CSS classes of the list.
         * @param selectCssClasses the CSS classes.
         * @return this builder.
         */
        public Builder selectCssClasses(String selectCssClasses) {
            this.selectCssClasses = selectCssClasses;
            return this;
        }

        /**
         * Creates the drop-down list.
         * @return the drop-down list.
         * @throws IllegalStateException if both a "no selection" text and a "no selection" label are set.
         */
        public DbBeanHtmlSelector build() {
            if (noSelectionText != null && noSelectionLabel != null)
                throw new IllegalStateException("Only one of noSelectionText or noSelectionLabel can be set");

            return new DbBeanHtmlSelector(beans, language, sortByName, selectedId, noSelectionText, noSelectionLabel,
                    selectHtmlId, selectCssClasses);
        }
    }

    /**
     * {@return the drop-down list, as a tag}
     */
    public Tag<?> getTag() {
        var tag = getSelectTag();
        addOptions(tag);
        return tag;
    }

    private SelectTag getSelectTag() {
        var tag = new SelectTag();
        if (selectHtmlId != null)
            tag.id(selectHtmlId);
        if (selectCssClasses != null)
            tag.cssClass(selectCssClasses);
        return tag;
    }

    private void addOptions(SelectTag tag) {
        String selectedOptionId = Long.toString(selectedId);
        for (var idNamePair : getIdNamePairs()) {
            var option = new OptionTag(HTMLText.escapeHTMLtext(idNamePair.getName()), idNamePair.getIdOrSid());
            if (selectedOptionId.equals(idNamePair.getIdOrSid()))
                option.selected();
            tag.child(option);
        }
    }

    private List<IdNamePair> getIdNamePairs() {
        return IdNamePair.getPairs(beans, language, getNoSelectionText(), sortByName);
    }

    private String getNoSelectionText() {
        if (noSelectionText != null)
            return noSelectionText;

        if (noSelectionLabel != null)
            return noSelectionLabel.get(language);

        return null;
    }

    /**
     * {@return the HTML code of the drop-down list}
     */
    @Override
    public String toString() {
        return getTag().toString();
    }

}
