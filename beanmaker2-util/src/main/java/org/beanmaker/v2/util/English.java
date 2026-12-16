package org.beanmaker.v2.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class contains simple utility functions to manipulate strings in the context of the English language.
 * <p>
 * The functions are heuristics, made to derive class names from database table names. They handle regular nouns
 * (including the {@code -s}, {@code -ss}, {@code -x}, {@code -z}, {@code -sh}, {@code -ch}, consonant + {@code y}
 * and {@code -man} endings), a list of irregular and uncountable nouns, and nouns that are already singular when
 * singularizing ({@code address}, {@code status}, {@code analysis}). For names in snake_case, only the last word
 * is transformed ({@code user_addresses} becomes {@code user_address}). Other irregular nouns can still be
 * transformed incorrectly.
 * <p>
 * The code generator uses {@link #singularize(String)} to suggest a bean name for a table. The developer accepts or
 * replaces the suggestion, and once a bean has a name (for example, stored by Beanmaker CLI) the suggestion is no
 * longer used.
 */
public final class English {

    private static final Set<String> UNCOUNTABLE = Set.of(
            "data", "deer", "equipment", "feedback", "fish", "information", "metadata", "money", "news", "rice",
            "series", "sheep", "software", "species");

    private static final Map<String, String> IRREGULAR_PLURALS = new HashMap<>();
    private static final Map<String, String> IRREGULAR_SINGULARS = new HashMap<>();

    static {
        addIrregular("child", "children");
        addIrregular("foot", "feet");
        addIrregular("goose", "geese");
        addIrregular("louse", "lice");
        addIrregular("mouse", "mice");
        addIrregular("ox", "oxen");
        addIrregular("person", "people");
        addIrregular("tooth", "teeth");

        addIrregular("appendix", "appendices");
        addIrregular("index", "indices");
        addIrregular("matrix", "matrices");
        addIrregular("vertex", "vertices");

        addIrregular("analysis", "analyses");
        addIrregular("axis", "axes");
        addIrregular("crisis", "crises");
        addIrregular("diagnosis", "diagnoses");
        addIrregular("thesis", "theses");

        addIrregular("echo", "echoes");
        addIrregular("hero", "heroes");
        addIrregular("potato", "potatoes");
        addIrregular("tomato", "tomatoes");
        addIrregular("veto", "vetoes");

        addIrregular("quiz", "quizzes");

        addIrregular("calf", "calves");
        addIrregular("elf", "elves");
        addIrregular("half", "halves");
        addIrregular("knife", "knives");
        addIrregular("leaf", "leaves");
        addIrregular("life", "lives");
        addIrregular("loaf", "loaves");
        addIrregular("self", "selves");
        addIrregular("shelf", "shelves");
        addIrregular("thief", "thieves");
        addIrregular("wife", "wives");
        addIrregular("wolf", "wolves");

        // * Plurals in -s that the suffix rules below would transform incorrectly.
        for (String word: List.of(
                "auntie", "brownie", "calorie", "cookie", "hippie", "movie", "prairie", "rookie", "selfie", "zombie",
                "abuse", "excuse", "fuse", "use",
                "ache", "avalanche", "cache", "cliche", "niche",
                "german", "human", "roman", "shaman", "talisman"))
            addIrregular(word, word + "s");
        for (String word: List.of("alias", "atlas", "bias", "canvas", "gas"))
            addIrregular(word, word + "es");
    }

    private static void addIrregular(String singular, String plural) {
        IRREGULAR_PLURALS.put(singular, plural);
        IRREGULAR_SINGULARS.put(plural, singular);
    }

    private record Rule(Pattern pattern, String replacement) {
        Rule(String regex, String replacement) {
            this(Pattern.compile(regex), replacement);
        }
    }

    // * Applied in order: the first rule that matches the whole word is used.
    private static final List<Rule> PLURALIZATION_RULES = List.of(
            new Rule("(.+[^aeiou])y", "$1ies"),
            new Rule("(.*(s|x|z|sh|ch))", "$1es"),
            new Rule("(.*)man", "$1men"),
            new Rule("(.+)", "$1s"));

    private static final List<Rule> SINGULARIZATION_RULES = List.of(
            new Rule("(.*(ss|us|is))", "$1"),
            new Rule("(.*(ss|sh|ch|x|zz))es", "$1"),
            new Rule("(.*[^aeiou]us)es", "$1"),
            new Rule("(.+[^aeiou])ies", "$1y"),
            new Rule("(.*)men", "$1man"),
            new Rule("(.+)s", "$1"));

    private English() { }

    /**
     * Take a String representing the singular of an english noun and returns its plural form.
     * The function expect its input to be lowercase and will not work with all uppercase words. It might work with
     * capitalized words. In a snake_case name, only the last word is pluralized.
     * @param singular the lowercase English noun to be pluralized
     * @return plural of singular parameter
     * @throws IllegalArgumentException if {@code singular} is empty or {@code null}.
     */
    public static String pluralize(String singular) {
        return transform(singular, IRREGULAR_PLURALS, PLURALIZATION_RULES);
    }

    /**
     * Take a String representing the plural of an english noun and returns its singular form.
     * The function expect its input to be lowercase and will not work with all uppercase words. It might work with
     * capitalized words. In a snake_case name, only the last word is singularized. Nouns that are already singular
     * are usually returned unchanged.
     * @param plural the lowercase plural English noun whose singular we are interested in
     * @return singular of plural parameter
     * @throws IllegalArgumentException if {@code plural} is empty or {@code null}.
     */
    public static String singularize(String plural) {
        return transform(plural, IRREGULAR_SINGULARS, SINGULARIZATION_RULES);
    }

    private static String transform(String name, Map<String, String> irregulars, List<Rule> rules) {
        if (Strings.isEmpty(name))
            throw new IllegalArgumentException("Cannot convert empty or null String");

        int wordStart = name.lastIndexOf('_') + 1;
        String prefix = name.substring(0, wordStart);
        String word = name.substring(wordStart);

        return prefix + transformWord(word, irregulars, rules);
    }

    private static String transformWord(String word, Map<String, String> irregulars, List<Rule> rules) {
        if (word.isEmpty() || UNCOUNTABLE.contains(word))
            return word;

        String irregular = irregulars.get(word);
        if (irregular != null)
            return irregular;

        for (Rule rule: rules) {
            Matcher matcher = rule.pattern().matcher(word);
            if (matcher.matches()) {
                // ! Not replaceFirst(): it searches again with find(), whose match can stop before the end of the
                // ! word ("wish" would become "wisesh").
                StringBuilder result = new StringBuilder();
                matcher.appendReplacement(result, rule.replacement());
                return result.toString();
            }
        }

        return word;
    }

}
