CREATE TABLE `label_data` (
  `id_label` int(10) unsigned NOT NULL,
  `id_language` smallint(5) unsigned NOT NULL,
  `data` text NOT NULL,
  PRIMARY KEY (`id_label`,`id_language`) USING BTREE,
  KEY `id_language` (`id_language`) USING BTREE,
  CONSTRAINT `1` FOREIGN KEY (`id_label`) REFERENCES `labels` (`id`) ON DELETE CASCADE,
  CONSTRAINT `2` FOREIGN KEY (`id_language`) REFERENCES `languages` (`id`)
)
