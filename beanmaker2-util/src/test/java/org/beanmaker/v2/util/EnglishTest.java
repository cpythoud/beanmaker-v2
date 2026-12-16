package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnglishTest {

    // * Pairs that must work in both directions: singularize(plural) == singular and pluralize(singular) == plural.
    @ParameterizedTest
    @CsvSource({
            // * regular plurals
            "user, users", "day, days", "key, keys", "file, files", "note, notes", "shoe, shoes",
            "price, prices", "device, devices", "service, services", "tie, ties", "pie, pies",
            // * consonant + y
            "category, categories", "company, companies",
            // * s, ss, x, z, sh, ch
            "address, addresses", "class, classes", "glass, glasses", "process, processes",
            "business, businesses", "church, churches", "search, searches", "coach, coaches",
            "branch, branches", "match, matches", "wish, wishes", "dish, dishes", "box, boxes",
            "tax, taxes", "suffix, suffixes", "prefix, prefixes", "buzz, buzzes",
            "status, statuses", "bus, buses", "bonus, bonuses", "campus, campuses",
            // * words ending in a silent e
            "case, cases", "base, bases", "database, databases", "purchase, purchases", "phase, phases",
            "house, houses", "cause, causes", "clause, clauses", "release, releases", "course, courses",
            "response, responses", "size, sizes", "prize, prizes",
            "archive, archives", "drive, drives", "objective, objectives", "curve, curves", "move, moves",
            // * f and fe
            "chef, chefs", "roof, roofs", "belief, beliefs", "safe, safes", "cafe, cafes",
            "knife, knives", "wife, wives", "life, lives", "leaf, leaves", "wolf, wolves", "half, halves",
            "shelf, shelves", "thief, thieves",
            // * man / men
            "man, men", "woman, women", "chairman, chairmen", "human, humans", "german, germans",
            // * irregular words
            "child, children", "person, people", "foot, feet", "goose, geese", "ox, oxen", "tooth, teeth",
            "mouse, mice", "index, indices", "matrix, matrices", "vertex, vertices", "appendix, appendices",
            "axis, axes", "analysis, analyses", "crisis, crises", "thesis, theses", "diagnosis, diagnoses",
            "hero, heroes", "potato, potatoes", "tomato, tomatoes", "echo, echoes", "veto, vetoes",
            "quiz, quizzes",
            // * plain s plurals that the suffix rules would get wrong
            "movie, movies", "cookie, cookies", "calorie, calories", "use, uses", "excuse, excuses",
            "alias, aliases", "gas, gases", "canvas, canvases", "cache, caches", "niche, niches",
            "ache, aches",
            // * uncountable words
            "information, information", "equipment, equipment", "sheep, sheep", "series, series",
            "species, species", "news, news", "data, data", "fish, fish", "money, money",
            // * table names in snake_case: only the last word changes
            "user_address, user_addresses", "company_person, company_people",
            "product_category, product_categories", "order_status, order_statuses",
            "user_information, user_information"
    })
    void singularAndPlural(String singular, String plural) {
        assertEquals(singular, English.singularize(plural));
        assertEquals(plural, English.pluralize(singular));
    }

    // * Table names are often singular already: singularize() leaves them unchanged.
    @ParameterizedTest
    @ValueSource(strings = { "address", "class", "status", "bus", "campus", "analysis", "user_address" })
    void singularizeKeepsSingularWords(String singular) {
        assertEquals(singular, English.singularize(singular));
    }

    @Test
    void emptyInput() {
        assertThrows(IllegalArgumentException.class, () -> English.singularize(null));
        assertThrows(IllegalArgumentException.class, () -> English.singularize(""));
        assertThrows(IllegalArgumentException.class, () -> English.singularize(" "));
        assertThrows(IllegalArgumentException.class, () -> English.pluralize(null));
        assertThrows(IllegalArgumentException.class, () -> English.pluralize(""));
        assertThrows(IllegalArgumentException.class, () -> English.pluralize(" "));
    }

}
