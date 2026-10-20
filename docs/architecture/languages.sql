CREATE TABLE `languages` (
  `id` smallint(5) unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(64) NOT NULL,
  `iso` varchar(3) NOT NULL,
  `region` varchar(4) DEFAULT NULL,
  `space_before_high_punctuation` tinyint(1) unsigned NOT NULL DEFAULT 0,
  `default_language` tinyint(1) unsigned NOT NULL DEFAULT 0,
  `active` tinyint(1) unsigned NOT NULL DEFAULT 1,
  `item_order` smallint(5) unsigned NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `name` (`name`) USING BTREE,
  UNIQUE KEY `iso` (`iso`,`region`) USING BTREE
)
