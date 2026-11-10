CREATE TABLE `eld_core_files` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `code` varchar(64) COLLATE utf8_roman_ci NOT NULL,
  `filename` varchar(200) COLLATE utf8_roman_ci NOT NULL,
  `internal_filename` varchar(200) COLLATE utf8_roman_ci DEFAULT NULL,
  `alt_dir` varchar(200) COLLATE utf8_roman_ci DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
)
