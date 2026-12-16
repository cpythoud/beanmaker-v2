package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.Strings;

import java.text.Collator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * An identifier and a name: an option of a drop-down list.
 * <p>
 * The identifier is the ID or the SID of a bean. By convention, the identifier {@code "0"} is the "no selection"
 * option ("please select..."), which is sorted before all the others; a list must contain at most one.
 */
public class IdNamePair implements Comparable<IdNamePair> {

	private final String idOrSid;
	private final String name;
	private final boolean disabled;

	/**
	 * Creates a pair.
	 * @param id the ID, zero or positive.
	 * @param name the name.
	 * @throws IllegalArgumentException if id is negative.
	 */
	public IdNamePair(int id, String name) {
		this(id, name, false);
	}

	/**
	 * Creates a pair.
	 * @param id the ID, zero or positive.
	 * @param name the name.
	 * @throws IllegalArgumentException if id is negative.
	 */
	public IdNamePair(long id, String name) {
		this(id, name, false);
	}

	/**
	 * Creates a pair.
	 * @param idOrSid the ID or the SID.
	 * @param name the name.
	 */
	public IdNamePair(String idOrSid, String name) {
		this(idOrSid, name, false);
	}
	
	/**
	 * Creates a pair.
	 * @param id the ID, zero or positive.
	 * @param name the name.
	 * @param disabled true if the option must be disabled.
	 * @throws IllegalArgumentException if id is negative.
	 */
	public IdNamePair(int id, String name, boolean disabled) {
		if (id < 0)
			throw new IllegalArgumentException("id must be zero or positive");
		
		this.idOrSid = Integer.toString(id);
		this.name = name;
		this.disabled = disabled;
	}
	
	/**
	 * Creates a pair.
	 * @param id the ID, zero or positive.
	 * @param name the name.
	 * @param disabled true if the option must be disabled.
	 * @throws IllegalArgumentException if id is negative.
	 */
	public IdNamePair(long id, String name, boolean disabled) {
		if (id < 0)
			throw new IllegalArgumentException("id must be zero or positive");
		
		this.idOrSid = Long.toString(id);
		this.name = name;
		this.disabled = disabled;
	}
	
	/**
	 * Creates a pair.
	 * @param idOrSid the ID or the SID.
	 * @param name the name.
	 * @param disabled true if the option must be disabled.
	 */
	public IdNamePair(String idOrSid, String name, boolean disabled) {
		this.idOrSid = idOrSid;
		this.name = name;
		this.disabled = disabled;
	}

	/**
	 * {@return the ID or the SID}
	 * @deprecated Use {@link #getIdOrSid()}, whose name says what it returns.
	 */
	@Deprecated
	public String getId() {
		return getIdOrSid();
	}
	
	/**
	 * {@return the ID or the SID}
	 */
	public String getIdOrSid() {
		return idOrSid;
	}
	
	/**
	 * {@return the name}
	 */
	public String getName() {
		return name;
	}

	/**
	 * {@return true if the option must be disabled}
	 */
	public boolean isDisabled() {
		return disabled;
	}

	/**
	 * Returns the identifier as a numeric ID.
	 * @return the ID.
	 * @throws IllegalStateException if the identifier is not a number, such as a SID.
	 */
	public long getIdAsLong() {
		if (idOrSid.equals("0"))
			return 0L;

		long id = Strings.getLongVal(idOrSid);
		if (id == 0)
			throw new IllegalStateException("SID " + idOrSid + " cannot be converted to an ID");

		return id;
	}

	// ! Assumes only one "please select ..." element with id "0", throws an IllegalStateException otherwise.
	/**
	 * Compares two pairs by name, with the "no selection" pair (identifier {@code "0"}) first. The names are compared
	 * with {@link String#compareTo(String)}, not with the rules of a language.
	 * @param idNamePair the other pair.
	 * @return a negative number, zero or a positive number if this pair is before, equal to, or after the other one.
	 * @throws IllegalStateException if both pairs are "no selection" pairs.
	 */
	@Override
	public int compareTo(IdNamePair idNamePair) {
		if (idOrSid.equals("0") && idNamePair.idOrSid.equals("0"))
			throw new IllegalStateException("More than one 'please select' field in IdNamePair collection.");

		if (idOrSid.equals("0"))
			return -1;
		if (idNamePair.idOrSid.equals("0"))
			return 1;

		return name.compareTo(idNamePair.name);
	}

	// * DbBeanLocalization & label name based functions

	/**
	 * Creates the pairs of a list of beans, named with {@link DbBeanInterface#getNameForIdNamePairsAndTitles}, in the
	 * order of the list.
	 * @param beans the beans.
	 * @param localization gives the language of the names.
	 * @param <T> the type of the beans.
	 * @return a new list of pairs.
	 */
	public static <T extends DbBeanInterface> List<IdNamePair> getPairs(
			List<T> beans,
			DbBeanLocalization localization)
	{
		return getPairs(beans, localization.getLanguage());
	}

	/**
	 * Creates the pairs of a list of beans, in the order of the list, preceded by a "no selection" pair.
	 * @param beans the beans.
	 * @param localization gives the language of the names and resolves the label of the "no selection" pair.
	 * @param noSelectionLabelName the name of the label of the "no selection" pair.
	 * @param <T> the type of the beans.
	 * @return a new list of pairs.
	 */
	public static <T extends DbBeanInterface> List<IdNamePair> getPairs(
			List<T> beans,
			DbBeanLocalization localization,
			String noSelectionLabelName)
	{
		return getPairs(beans, localization.getLanguage(), localization.getLabel(noSelectionLabelName));
	}

	/**
	 * Creates the pairs of a list of beans, optionally sorted by name, preceded by a "no selection" pair.
	 * @param beans the beans.
	 * @param localization gives the language of the names and resolves the label of the "no selection" pair.
	 * @param noSelectionLabelName the name of the label of the "no selection" pair, or null for no such pair.
	 * @param sortOnName true to sort the pairs by name, with the collation rules of the language.
	 * @param <T> the type of the beans.
	 * @return a new list of pairs.
	 */
	public static <T extends DbBeanInterface> List<IdNamePair> getPairs(
			List<T> beans,
			DbBeanLocalization localization,
			String noSelectionLabelName,
			boolean sortOnName)
	{
		return getPairs(
                beans,
                localization.getLanguage(),
                noSelectionLabelName == null ? null : localization.getLabel(noSelectionLabelName),
                sortOnName
        );
	}

	/**
	 * Creates the pairs of a list of beans, in the order of the list.
	 * @param beans the beans.
	 * @param dbBeanLanguage the language of the names.
	 * @param <T> the type of the beans.
	 * @return a new list of pairs.
	 */
	public static <T extends DbBeanInterface> List<IdNamePair> getPairs(
			List<T> beans,
			DbBeanLanguage dbBeanLanguage)
	{
		return getPairs(beans, dbBeanLanguage, null);
	}

	/**
	 * Creates the pairs of a list of beans, in the order of the list, preceded by a "no selection" pair.
	 * @param beans the beans.
	 * @param dbBeanLanguage the language of the names.
	 * @param noSelectionText the text of the "no selection" pair, or null for no such pair.
	 * @param <T> the type of the beans.
	 * @return a new list of pairs.
	 */
	public static <T extends DbBeanInterface> List<IdNamePair> getPairs(
			List<T> beans,
			DbBeanLanguage dbBeanLanguage,
			String noSelectionText)
	{
		return getPairs(beans, dbBeanLanguage, noSelectionText, false);
	}

	/**
	 * Creates the pairs of a list of beans, optionally sorted by name, preceded by a "no selection" pair.
	 * @param beans the beans.
	 * @param dbBeanLanguage the language of the names, also used to sort them.
	 * @param noSelectionText the text of the "no selection" pair, or null for no such pair.
	 * @param sortOnName true to sort the pairs by name, with the collation rules of the language.
	 * @param <T> the type of the beans.
	 * @return a new list of pairs.
	 */
	public static <T extends DbBeanInterface> List<IdNamePair> getPairs(
			List<T> beans,
			DbBeanLanguage dbBeanLanguage,
			String noSelectionText,
			boolean sortOnName)
	{
		List<IdNamePair> pairs = new ArrayList<>();

		for (DbBeanInterface bean: beans)
			pairs.add(new IdNamePair(bean.getIdOrSid(), bean.getNameForIdNamePairsAndTitles(dbBeanLanguage)));

		if (sortOnName)
			pairs.sort(new IdNamePairLocalizedComparator(dbBeanLanguage));

		if (noSelectionText != null)
			pairs.addFirst(new IdNamePair("0", noSelectionText));

		return pairs;
	}

	static class IdNamePairLocalizedComparator implements Comparator<IdNamePair> {

		private final Collator collator;

		IdNamePairLocalizedComparator(DbBeanLanguage dbBeanLanguage) {
			collator = Collator.getInstance(dbBeanLanguage.getLocale());
		}

		@Override
		public int compare(IdNamePair pair1, IdNamePair pair2) {
			// ! Assumes only one "please select ..." element with id "0", throws an IllegalStateException otherwise.

			if (pair1 == pair2)
				return 0;

			if (pair1.idOrSid.equals("0") && pair2.idOrSid.equals("0"))
				throw new IllegalStateException("More than one 'please select' field in IdNamePair collection.");

			if (pair1.idOrSid.equals("0"))
				return -1;
			if (pair2.idOrSid.equals("0"))
				return 1;

			return collator.compare(pair1.name, pair2.name);
		}

	}

}
